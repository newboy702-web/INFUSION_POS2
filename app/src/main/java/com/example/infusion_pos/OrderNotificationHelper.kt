package com.example.infusion_pos

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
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
                enableLights(true)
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

            val intent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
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
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setCategory(NotificationCompat.CATEGORY_MESSAGE)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent)
                .setVibrate(longArrayOf(0, 150, 100, 200))
                .build()

            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val notificationId = if (orderId > 0) orderId else (System.currentTimeMillis() % 10000).toInt()
            manager.notify(notificationId, notification)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
