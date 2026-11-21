package com.example.infusion_pos

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.os.Build
import android.os.PowerManager
import androidx.core.app.NotificationCompat
import java.util.Locale

object OrderNotificationHelper {
    const val CHANNEL_ID = "channel_pending_order_alerts"
    const val CHANNEL_NAME = "Pending Order Alerts"

    fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Real-time alerts when new pending orders or open tabs are saved by other stations"
                enableVibration(true)
                vibrationPattern = longArrayOf(0, 300, 150, 400, 150, 500)
                enableLights(true)
                lightColor = 0xFF00FF88.toInt()
                lockscreenVisibility = NotificationCompat.VISIBILITY_PUBLIC

                val defaultSoundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
                val audioAttributes = AudioAttributes.Builder()
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .setUsage(AudioAttributes.USAGE_NOTIFICATION_EVENT)
                    .build()
                setSound(defaultSoundUri, audioAttributes)
            }
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    fun showPendingOrderNotification(
        context: Context,
        orderId: Int,
        customerName: String,
        cashierName: String,
        stationName: String,
        total: Double
    ) {
        try {
            createNotificationChannel(context)

            // Acquire temporary screen wake lock to turn screen on if device display is off
            try {
                val powerManager = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
                if (powerManager != null && !powerManager.isInteractive) {
                    @Suppress("DEPRECATION")
                    val wakeLock = powerManager.newWakeLock(
                        PowerManager.FULL_WAKE_LOCK or
                                PowerManager.ACQUIRE_CAUSES_WAKEUP or
                                PowerManager.ON_AFTER_RELEASE,
                        "INFUSION_POS:ScreenOffNotificationWakeLock"
                    )
                    wakeLock.acquire(4000L)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }

            val intent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
                putExtra("TARGET_SCREEN", "PENDING")
            }

            val pendingIntentFlags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            } else {
                PendingIntent.FLAG_UPDATE_CURRENT
            }

            val pendingIntent = PendingIntent.getActivity(
                context,
                orderId,
                intent,
                pendingIntentFlags
            )

            val displayUser = cashierName.ifBlank { "Cashier" }
            val stationInfo = if (stationName.isNotBlank()) " ($stationName)" else ""
            val titleText = "🔔 New Pending Order from $displayUser$stationInfo"
            val customerText = customerName.ifBlank { "Order #$orderId" }
            val formattedTotal = String.format(Locale.US, "₱%.2f", total)
            val bodyText = "$customerText • Total: $formattedTotal"

            val notification = NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.notifications)
                .setContentTitle(titleText)
                .setContentText(bodyText)
                .setPriority(NotificationCompat.PRIORITY_MAX)
                .setCategory(NotificationCompat.CATEGORY_ALARM)
                .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
                .setDefaults(NotificationCompat.DEFAULT_ALL)
                .setFullScreenIntent(pendingIntent, true)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent)
                .setVibrate(longArrayOf(0, 300, 150, 400, 150, 500))
                .build()

            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val notificationId = if (orderId > 0) orderId else (System.currentTimeMillis() % 10000).toInt()
            manager.notify(notificationId, notification)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
