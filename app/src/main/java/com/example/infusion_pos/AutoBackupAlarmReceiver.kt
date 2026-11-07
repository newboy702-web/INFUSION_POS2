package com.example.infusion_pos

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager

class AutoBackupAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        Log.d(
            AutoBackupWorker.TAG,
            "⚡ AutoBackupAlarmReceiver: Exact alarm triggered! Enqueuing immediate backup execution in WorkManager."
        )

        val workConstraints = Constraints.Builder()
            .setRequiresStorageNotLow(true)
            .build()

        val immediateWorkRequest = OneTimeWorkRequestBuilder<AutoBackupWorker>()
            .setConstraints(workConstraints)
            .addTag(AutoBackupScheduler.WORK_TAG)
            .build()

        WorkManager.getInstance(context).enqueueUniqueWork(
            AutoBackupScheduler.UNIQUE_WORK_NAME,
            ExistingWorkPolicy.REPLACE,
            immediateWorkRequest
        )
    }
}
