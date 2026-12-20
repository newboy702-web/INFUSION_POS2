package com.example.infusion_pos.sync

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import android.util.Log
import androidx.core.app.NotificationCompat
import com.example.infusion_pos.AppPreferencesManager
import com.example.infusion_pos.DatabaseHelper
import com.example.infusion_pos.MainActivity
import com.example.infusion_pos.OrderNotificationHelper
import com.example.infusion_pos.R
import com.google.firebase.firestore.ListenerRegistration

class OrderBackgroundService : Service() {

    private var wakeLock: PowerManager.WakeLock? = null
    private var pendingOrderListener: ListenerRegistration? = null
    private var orderListener: ListenerRegistration? = null
    private lateinit var dbHelper: DatabaseHelper
    private lateinit var prefsManager: AppPreferencesManager

    companion object {
        private const val TAG = "OrderBackgroundService"
        private const val NOTIFICATION_ID = 9001
        const val CHANNEL_ID = "channel_bg_order_service"
        const val CHANNEL_NAME = "Background Order Sync Service"

        fun startService(context: Context) {
            try {
                val intent = Intent(context, OrderBackgroundService::class.java)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    context.startForegroundService(intent)
                } else {
                    context.startService(intent)
                }
            } catch (e: Exception) {
                Log.e(TAG, "Failed to start OrderBackgroundService", e)
            }
        }

        fun stopService(context: Context) {
            try {
                val intent = Intent(context, OrderBackgroundService::class.java)
                context.stopService(intent)
            } catch (e: Exception) {
                Log.e(TAG, "Failed to stop OrderBackgroundService", e)
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        Log.d(TAG, "OrderBackgroundService onCreate")
        dbHelper = DatabaseHelper(applicationContext)
        prefsManager = AppPreferencesManager(applicationContext)
        acquireWakeLock()
        createNotificationChannel()
        val notification = buildForegroundNotification()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(NOTIFICATION_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC)
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
        startListening()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        Log.d(TAG, "OrderBackgroundService onStartCommand")
        startListening()
        return START_NOT_STICKY
    }

    override fun onTaskRemoved(rootIntent: Intent?) {
        Log.d(TAG, "OrderBackgroundService onTaskRemoved called")
        try {
            pendingOrderListener?.remove()
            pendingOrderListener = null
            orderListener?.remove()
            orderListener = null
            OrderBroadcastManager.stopListening()
            if (wakeLock?.isHeld == true) {
                wakeLock?.release()
                Log.d(TAG, "WakeLock released in onTaskRemoved.")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed cleanup in onTaskRemoved", e)
        }
        stopSelf()
        super.onTaskRemoved(rootIntent)
    }

    private fun acquireWakeLock() {
        try {
            val pm = getSystemService(Context.POWER_SERVICE) as? PowerManager
            if (pm != null && (wakeLock == null || wakeLock?.isHeld == false)) {
                wakeLock = pm.newWakeLock(
                    PowerManager.PARTIAL_WAKE_LOCK,
                    "INFUSION_POS:OrderBackgroundServiceWakeLock"
                ).apply {
                    setReferenceCounted(false)
                    acquire(24 * 60 * 60 * 1000L) // Holds CPU active for background sync
                }
                Log.d(TAG, "Partial WakeLock acquired for background sync.")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to acquire WakeLock", e)
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Keeps real-time Firestore order sync active in the background when app is closed or screen is off"
                setShowBadge(false)
            }
            val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    private fun buildForegroundNotification(): Notification {
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        } else {
            PendingIntent.FLAG_UPDATE_CURRENT
        }
        val pendingIntent = PendingIntent.getActivity(this, 0, intent, flags)

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.notifications)
            .setContentTitle("INFUSION POS Service Active")
            .setContentText("Listening for incoming orders & sync in background")
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .setOngoing(true)
            .setContentIntent(pendingIntent)
            .build()
    }

    private fun startListening() {
        val storeId = prefsManager.getStoreId().ifBlank { "STORE_MAIN_01" }
        val currentDeviceId = prefsManager.getDeviceId()

        if (prefsManager.isCloudSyncEnabled() && pendingOrderListener == null) {
            Log.d(TAG, "Starting Firestore pending order listener in background service for storeId=$storeId")
            pendingOrderListener = FirestoreSyncManager.listenToPendingOrdersRealtime(storeId) { cloudPendingOrders ->
                dbHelper.syncPendingOrdersFromCloud(cloudPendingOrders)
                for (po in cloudPendingOrders) {
                    if (po.createdByDeviceId.isNotBlank() && po.createdByDeviceId != currentDeviceId) {
                        Log.d(TAG, "Background order alert received! Order #${po.id} from station: ${po.stationName}")
                        OrderNotificationHelper.showPendingOrderNotification(
                            context = applicationContext,
                            orderId = po.id,
                            customerName = po.customerName,
                            cashierName = po.cashierName,
                            stationName = po.stationName,
                            total = po.total
                        )
                    }
                }
            }
        }

        if (prefsManager.isUdpBroadcastEnabled()) {
            OrderBroadcastManager.startListening(applicationContext, currentDeviceId) { order ->
                dbHelper.insertOrUpdatePendingOrder(order)
                OrderNotificationHelper.showPendingOrderNotification(
                    context = applicationContext,
                    orderId = order.id,
                    customerName = order.customerName,
                    cashierName = order.cashierName,
                    stationName = order.stationName,
                    total = order.total
                )
            }
        }
    }

    override fun onDestroy() {
        Log.d(TAG, "OrderBackgroundService onDestroy")
        pendingOrderListener?.remove()
        pendingOrderListener = null
        orderListener?.remove()
        orderListener = null
        OrderBroadcastManager.stopListening()
        try {
            if (wakeLock?.isHeld == true) {
                wakeLock?.release()
                Log.d(TAG, "WakeLock released.")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to release WakeLock", e)
        }
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
