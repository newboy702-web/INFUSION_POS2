package com.example.infusion_pos

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.net.Uri
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.documentfile.provider.DocumentFile
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AutoBackupWorker(
    private val appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    companion object {
        const val TAG = "InfusionPOS_AutoBackup"
        const val CHANNEL_ID = "auto_backup_notification_channel"
        const val NOTIFICATION_ID = 2001
    }

    sealed class BackupResult {
        data class Success(val excelName: String, val pdfName: String) : BackupResult()
        data class Error(val reason: String) : BackupResult()
    }

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        Log.d(TAG, "==================================================")
        Log.d(TAG, "⏰ AutoBackupWorker: Scheduled background job execution started.")

        val prefs = AppPreferencesManager(appContext)

        if (!prefs.isAutoBackupEnabled()) {
            Log.d(TAG, "Auto backup is disabled in settings. Aborting worker task.")
            return@withContext Result.success()
        }

        val folderUriString = prefs.getAutoBackupFolderUri()
        if (folderUriString.isNullOrBlank()) {
            val errorMsg = "No target backup folder configured in settings."
            Log.e(TAG, "❌ Auto backup failed: $errorMsg")
            prefs.setLastBackupStatus("Failed: No target folder configured")
            sendNotification("Backup Failed", errorMsg)
            return@withContext Result.failure()
        }

        val uri = Uri.parse(folderUriString)
        Log.d(TAG, "Attempting backup write to target URI: $uri")

        // Verify persistable URI permission grant state
        val persistedUris = appContext.contentResolver.persistedUriPermissions
        val hasPersistedWrite = persistedUris.any { it.uri == uri && it.isWritePermission }
        if (!hasPersistedWrite) {
            Log.w(TAG, "⚠️ Warning: Target URI $uri was not found in persistedUriPermissions list. Attempting direct access...")
        }

        val dbHelper = DatabaseHelper(appContext)
        val backupResult = performAutoBackup(appContext, dbHelper, uri)

        val currentTimestamp = System.currentTimeMillis()
        prefs.setLastBackupTimestamp(currentTimestamp)

        when (backupResult) {
            is BackupResult.Success -> {
                val successStatus = "Success: ${backupResult.excelName}"
                Log.i(TAG, "✅ Auto Backup Succeeded! Created: ${backupResult.excelName} and ${backupResult.pdfName}")
                prefs.setLastBackupStatus("Success (${SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.US).format(Date(currentTimestamp))})")
                sendNotification(
                    "Automatic Backup Complete",
                    "Exported Excel & PDF backups to target folder successfully."
                )

                // Reschedule for next period
                AutoBackupScheduler.scheduleBackup(appContext)

                Log.d(TAG, "==================================================")
                Result.success()
            }
            is BackupResult.Error -> {
                val failureReason = backupResult.reason
                Log.e(TAG, "❌ Auto Backup Failed: $failureReason")
                prefs.setLastBackupStatus("Failed: $failureReason")
                sendNotification(
                    "Automatic Backup Failed",
                    "Reason: $failureReason. Please check target folder in Settings."
                )

                // Reschedule for next period even if failed so future scheduled runs aren't lost
                AutoBackupScheduler.scheduleBackup(appContext)

                Log.d(TAG, "==================================================")
                Result.failure()
            }
        }
    }

    private fun performAutoBackup(context: Context, dbHelper: DatabaseHelper, uri: Uri): BackupResult {
        return try {
            val pickedDir = DocumentFile.fromTreeUri(context, uri)
            if (pickedDir == null || !pickedDir.exists()) {
                return BackupResult.Error("Target folder is unreachable or deleted")
            }
            if (!pickedDir.canWrite()) {
                return BackupResult.Error("Folder write permission lost or revoked")
            }

            val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
            val excelFileName = "InfusionCafe_AutoBackup_$timestamp.xlsx"
            val pdfFileName = "InfusionCafe_AutoBackup_$timestamp.pdf"

            var excelCreated = false
            var pdfCreated = false

            // 1. Export Excel
            val excelFile = pickedDir.createFile(
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                excelFileName
            )
            excelFile?.uri?.let { u ->
                context.contentResolver.openOutputStream(u)?.use { out ->
                    dbHelper.exportDatabaseToExcel(out)
                    excelCreated = true
                }
            }

            // 2. Export PDF
            val pdfFile = pickedDir.createFile("application/pdf", pdfFileName)
            pdfFile?.uri?.let { u ->
                context.contentResolver.openOutputStream(u)?.use { out ->
                    dbHelper.exportDatabaseToPdf(out)
                    pdfCreated = true
                }
            }

            if (excelCreated && pdfCreated) {
                BackupResult.Success(excelFileName, pdfFileName)
            } else {
                BackupResult.Error("Could not write backup files to folder")
            }
        } catch (e: SecurityException) {
            Log.e(TAG, "SecurityException accessing storage URI: ${e.message}", e)
            BackupResult.Error("Security permission denied for target folder")
        } catch (e: Exception) {
            Log.e(TAG, "Exception creating backup files: ${e.message}", e)
            BackupResult.Error(e.localizedMessage ?: "Unknown storage error")
        }
    }

    private fun sendNotification(title: String, message: String) {
        try {
            val notificationManager = appContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    "Automatic Backup System",
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply {
                    description = "Notifications for Infusion POS background automatic backups"
                }
                notificationManager.createNotificationChannel(channel)
            }

            val builder = NotificationCompat.Builder(appContext, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_launcher_foreground)
                .setContentTitle(title)
                .setContentText(message)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setAutoCancel(true)

            notificationManager.notify(NOTIFICATION_ID, builder.build())
        } catch (e: Exception) {
            Log.e(TAG, "Failed to display backup status notification: ${e.message}")
        }
    }
}
