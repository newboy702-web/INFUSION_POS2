package com.example.infusion_pos.sync

import android.content.Context
import android.util.Log
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.infusion_pos.AppPreferencesManager
import java.util.concurrent.TimeUnit

/**
 * WorkManager SyncWorker for background transaction synchronization.
 * Triggers when NetworkType.CONNECTED is available.
 */
class SyncWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        Log.d("AutoSync", "[SyncWorker] WorkManager background auto-sync execution started.")
        return try {
            val prefs = AppPreferencesManager(applicationContext)
            if (!prefs.isCloudSyncEnabled()) {
                Log.d("AutoSync", "[SyncWorker] Cloud sync is disabled in preferences. Skipping auto-sync worker.")
                return Result.success()
            }

            val storeId = prefs.getStoreId().ifBlank { "STORE_MAIN_01" }
            val terminalId = prefs.getTerminalId().ifBlank { "TERMINAL_01" }

            val repository = POSRepository(
                context = applicationContext,
                storeId = storeId,
                terminalId = terminalId
            )

            // Perform transaction sync from SQLite to Firebase Firestore
            val syncResult = repository.syncUnsyncedTransactions()

            if (syncResult.isSuccess) {
                val syncedCount = syncResult.getOrDefault(0)
                Log.d("AutoSync", "[SyncWorker] Background auto-sync completed successfully! Synced $syncedCount transaction(s).")
                Result.success()
            } else {
                Log.w("AutoSync", "[SyncWorker] Background auto-sync failed due to network error. WorkManager will retry with backoff.")
                Result.retry()
            }
        } catch (e: Exception) {
            Log.e("AutoSync", "[SyncWorker] Background auto-sync encountered exception", e)
            Result.retry()
        }
    }
}

/**
 * Helper object to schedule background sync work using WorkManager.
 */
object SyncScheduler {

    private const val PERIODIC_SYNC_WORK_NAME = "POS_PERIODIC_TRANSACTION_SYNC"
    private const val IMMEDIATE_SYNC_WORK_NAME = "POS_IMMEDIATE_TRANSACTION_SYNC"

    /**
     * Schedules periodic background sync when internet connectivity is restored.
     */
    fun schedulePeriodicSync(context: Context) {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val periodicSyncRequest = PeriodicWorkRequestBuilder<SyncWorker>(15, TimeUnit.MINUTES)
            .setConstraints(constraints)
            .build()

        Log.d("AutoSync", "[SyncScheduler] Enqueuing periodic background sync (15 min interval).")
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            PERIODIC_SYNC_WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            periodicSyncRequest
        )
    }

    /**
     * Schedules an immediate one-time sync task when network becomes available.
     */
    fun scheduleImmediateSync(context: Context) {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val immediateSyncRequest = OneTimeWorkRequestBuilder<SyncWorker>()
            .setConstraints(constraints)
            .build()

        Log.d("AutoSync", "[SyncScheduler] Enqueuing immediate auto-sync request.")
        WorkManager.getInstance(context).enqueueUniqueWork(
            IMMEDIATE_SYNC_WORK_NAME,
            ExistingWorkPolicy.REPLACE,
            immediateSyncRequest
        )
    }
}
