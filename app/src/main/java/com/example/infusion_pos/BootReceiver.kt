package com.example.infusion_pos

import android.app.AlarmManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.example.infusion_pos.sync.OrderBackgroundService

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action
        Log.d(AutoBackupWorker.TAG, "🔄 BootReceiver triggered with intent action: $action")

        if (action == Intent.ACTION_BOOT_COMPLETED ||
            action == Intent.ACTION_MY_PACKAGE_REPLACED ||
            action == "android.intent.action.QUICKBOOT_POWERON" ||
            (action == AlarmManager.ACTION_SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED)
        ) {
            Log.d(AutoBackupWorker.TAG, "Re-registering auto backup schedule following system boot / app update / permission change.")
            AutoBackupScheduler.scheduleBackup(context)

            val prefsManager = AppPreferencesManager(context)
            if (prefsManager.isBackgroundSyncEnabled()) {
                Log.d(AutoBackupWorker.TAG, "Starting OrderBackgroundService after system boot.")
                OrderBackgroundService.startService(context)
            }
        }
    }
}
