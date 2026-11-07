package com.example.infusion_pos

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

object AutoBackupScheduler {
    const val UNIQUE_WORK_NAME = "InfusionPOS_ScheduledAutoBackupWork"
    const val WORK_TAG = "InfusionPOS_AutoBackupTag"
    private const val ALARM_REQUEST_CODE = 9001

    fun scheduleBackup(context: Context) {
        val prefs = AppPreferencesManager(context)

        if (!prefs.isAutoBackupEnabled()) {
            Log.d(AutoBackupWorker.TAG, "Auto backup is disabled in settings. Cancelling active schedules.")
            cancelBackup(context)
            return
        }

        val folderUri = prefs.getAutoBackupFolderUri()
        if (folderUri.isNullOrBlank()) {
            Log.w(AutoBackupWorker.TAG, "Auto backup enabled, but target folder URI is not set. Skipping schedule registration.")
            return
        }

        val freq = prefs.getBackupFrequency()
        val dayOfWeek = prefs.getBackupDayOfWeek()
        val dayOfMonth = prefs.getBackupDayOfMonth()
        val hour = prefs.getBackupTimeHour()
        val minute = prefs.getBackupTimeMinute()

        val nextRunMillis = calculateNextBackupMillis(freq, dayOfWeek, dayOfMonth, hour, minute)
        val nowMillis = System.currentTimeMillis()
        val initialDelayMs = maxOf(0L, nextRunMillis - nowMillis)

        val dateFormatted = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date(nextRunMillis))
        Log.d(
            AutoBackupWorker.TAG,
            "📅 Scheduling auto backup. Target: $dateFormatted (Delay: ${initialDelayMs / 1000}s / ${initialDelayMs / (1000 * 60)}m)"
        )

        // 1. WorkManager Schedule
        val workConstraints = Constraints.Builder()
            .setRequiresStorageNotLow(true)
            .build()

        val workRequest = OneTimeWorkRequestBuilder<AutoBackupWorker>()
            .setInitialDelay(initialDelayMs, TimeUnit.MILLISECONDS)
            .setConstraints(workConstraints)
            .addTag(WORK_TAG)
            .build()

        WorkManager.getInstance(context).enqueueUniqueWork(
            UNIQUE_WORK_NAME,
            ExistingWorkPolicy.REPLACE,
            workRequest
        )

        // 2. Exact Alarm Backup Schedule (for precise time triggering)
        scheduleExactAlarmIfPermitted(context, nextRunMillis)
    }

    fun cancelBackup(context: Context) {
        try {
            WorkManager.getInstance(context).cancelUniqueWork(UNIQUE_WORK_NAME)
            Log.d(AutoBackupWorker.TAG, "Cancelled WorkManager unique job: $UNIQUE_WORK_NAME")

            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            val intent = Intent(context, AutoBackupAlarmReceiver::class.java)
            val flags = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            val pendingIntent = PendingIntent.getBroadcast(context, ALARM_REQUEST_CODE, intent, flags)
            alarmManager.cancel(pendingIntent)
            Log.d(AutoBackupWorker.TAG, "Cancelled exact AlarmManager alarm.")
        } catch (e: Exception) {
            Log.e(AutoBackupWorker.TAG, "Error cancelling backup schedules: ${e.message}", e)
        }
    }

    fun calculateNextBackupMillis(
        frequency: String,
        dayOfWeek: String,
        dayOfMonth: String,
        hourStr: String,
        minuteStr: String
    ): Long {
        val now = Calendar.getInstance()
        val target = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hourStr.toIntOrNull()?.coerceIn(0, 23) ?: 22)
            set(Calendar.MINUTE, minuteStr.toIntOrNull()?.coerceIn(0, 59) ?: 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        when (frequency) {
            "Daily" -> {
                if (target.before(now) || target == now) {
                    target.add(Calendar.DAY_OF_YEAR, 1)
                }
            }
            "Weekly" -> {
                val targetDayInt = when (dayOfWeek.trim()) {
                    "Sunday" -> Calendar.SUNDAY
                    "Monday" -> Calendar.MONDAY
                    "Tuesday" -> Calendar.TUESDAY
                    "Wednesday" -> Calendar.WEDNESDAY
                    "Thursday" -> Calendar.THURSDAY
                    "Friday" -> Calendar.FRIDAY
                    "Saturday" -> Calendar.SATURDAY
                    else -> Calendar.MONDAY
                }
                target.set(Calendar.DAY_OF_WEEK, targetDayInt)
                if (target.before(now) || target == now) {
                    target.add(Calendar.WEEK_OF_YEAR, 1)
                }
            }
            "Monthly" -> {
                val dayNum = when (dayOfMonth.trim()) {
                    "1st" -> 1
                    "5th" -> 5
                    "10th" -> 10
                    "15th" -> 15
                    "20th" -> 20
                    "25th" -> 25
                    "Last Day" -> -1
                    else -> 1
                }

                if (dayNum == -1) {
                    target.set(Calendar.DAY_OF_MONTH, target.getActualMaximum(Calendar.DAY_OF_MONTH))
                } else {
                    val maxDayInMonth = target.getActualMaximum(Calendar.DAY_OF_MONTH)
                    target.set(Calendar.DAY_OF_MONTH, dayNum.coerceAtMost(maxDayInMonth))
                }

                if (target.before(now) || target == now) {
                    target.add(Calendar.MONTH, 1)
                    if (dayNum == -1) {
                        target.set(Calendar.DAY_OF_MONTH, target.getActualMaximum(Calendar.DAY_OF_MONTH))
                    } else {
                        val maxDayInMonth = target.getActualMaximum(Calendar.DAY_OF_MONTH)
                        target.set(Calendar.DAY_OF_MONTH, dayNum.coerceAtMost(maxDayInMonth))
                    }
                }
            }
        }
        return target.timeInMillis
    }

    private fun scheduleExactAlarmIfPermitted(context: Context, triggerAtMillis: Long) {
        try {
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            val canScheduleExact = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                alarmManager.canScheduleExactAlarms()
            } else {
                true
            }

            val intent = Intent(context, AutoBackupAlarmReceiver::class.java)
            val flags = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            val pendingIntent = PendingIntent.getBroadcast(context, ALARM_REQUEST_CODE, intent, flags)

            if (canScheduleExact) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
                Log.d(AutoBackupWorker.TAG, "⏰ Exact alarm scheduled with AlarmManager for $triggerAtMillis")
            } else {
                Log.w(AutoBackupWorker.TAG, "⚠️ Exact alarm permission restricted. WorkManager will trigger at next available window.")
            }
        } catch (e: Exception) {
            Log.e(AutoBackupWorker.TAG, "Failed to register exact alarm: ${e.message}", e)
        }
    }
}
