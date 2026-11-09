package com.example.infusion_pos.sync

import android.content.Context
import android.util.Log
import com.example.infusion_pos.DatabaseHelper
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Offline-First / Queue & Sync Repository implementation using Firebase Firestore.
 * Synchronizes offline sales from local SQLite database (DatabaseHelper) to cloud.
 */
class POSRepository(
    private val context: Context,
    private val storeId: String = "STORE_MAIN_01",
    private val terminalId: String = "TERMINAL_01"
) {

    companion object {
        private val isSyncing = AtomicBoolean(false)
    }

    /**
     * Synchronizes all unsynced transactions directly with Firebase Firestore off the main thread.
     */
    suspend fun syncUnsyncedTransactions(): Result<Int> = withContext(Dispatchers.IO) {
        if (!isSyncing.compareAndSet(false, true)) {
            Log.d("AutoSync", "[POSRepository] Sync task already running in parallel. Skipping duplicate trigger.")
            return@withContext Result.success(0)
        }

        return@withContext try {
            val dbHelper = DatabaseHelper(context)
            val db = dbHelper.readableDatabase
            val cursor = db.rawQuery(
                "SELECT id, customer_name, items_summary, total, payment_method, timestamp, cashier_name, COALESCE(cloud_id, ''), COALESCE(gross_amount, total), COALESCE(fee_percentage, 0.0), COALESCE(fee_amount, 0.0), COALESCE(net_amount, total) FROM order_history WHERE is_synced = 0",
                null
            )

            val unsyncedList = mutableListOf<FirestoreOrder>()
            val localIds = mutableListOf<Int>()

            cursor.use {
                while (it.moveToNext()) {
                    val localId = it.getInt(0)
                    val customerName = it.getString(1) ?: ""
                    val itemsSummary = it.getString(2) ?: ""
                    val total = it.getDouble(3)
                    val paymentMethod = it.getString(4) ?: "Cash"
                    val timestampStr = it.getString(5) ?: ""
                    val cashierName = it.getString(6) ?: "Admin"
                    val rawCloudId = it.getString(7) ?: ""
                    val gross = if (it.getDouble(8) > 0) it.getDouble(8) else total
                    val feeCalc = com.example.infusion_pos.PaymentFeeCalculator.calculateFee(gross, paymentMethod)
                    val feePct = if (it.getDouble(9) > 0) it.getDouble(9) else feeCalc.feePercentage
                    val feeAmt = if (it.getDouble(10) > 0) it.getDouble(10) else feeCalc.feeAmount
                    val net = (gross - feeAmt).coerceAtLeast(0.0)

                    val cloudId = if (rawCloudId.isNotBlank()) rawCloudId else "SALE-$localId"

                    val dto = FirestoreOrder(
                        id = cloudId,
                        customerName = customerName,
                        itemsSummary = itemsSummary,
                        totalAmount = gross,
                        paymentMethod = paymentMethod,
                        cashierName = cashierName,
                        timestamp = System.currentTimeMillis(),
                        dateFormatted = timestampStr,
                        isVoided = false,
                        storeId = storeId,
                        terminalId = terminalId,
                        grossAmount = gross,
                        feePercentage = feePct,
                        feeAmount = feeAmt,
                        netAmount = net
                    )
                    unsyncedList.add(dto)
                    localIds.add(localId)
                }
            }

            if (unsyncedList.isEmpty()) {
                Log.d("AutoSync", "[POSRepository] Queue check: 0 unsynced transactions found.")
                return@withContext Result.success(0)
            }

            Log.d("AutoSync", "[POSRepository] Auto-sync starting: Found ${unsyncedList.size} unsynced transaction(s) in queue.")

            val firestore = FirebaseFirestore.getInstance()
            var syncedCount = 0

            for (i in unsyncedList.indices) {
                val entity = unsyncedList[i]
                val localId = localIds[i]

                val saleMap = hashMapOf(
                    "id" to entity.id,
                    "customerName" to entity.customerName,
                    "itemsSummary" to entity.itemsSummary,
                    "totalAmount" to entity.grossAmount,
                    "paymentMethod" to entity.paymentMethod,
                    "cashierName" to entity.cashierName,
                    "timestamp" to entity.timestamp,
                    "dateFormatted" to entity.dateFormatted,
                    "isVoided" to entity.isVoided,
                    "terminalId" to terminalId,
                    "storeId" to storeId,
                    "grossAmount" to entity.grossAmount,
                    "feePercentage" to entity.feePercentage,
                    "feeAmount" to entity.feeAmount,
                    "netAmount" to entity.netAmount
                )

                firestore.collection("stores")
                    .document(storeId)
                    .collection("transactions")
                    .document(entity.id)
                    .set(saleMap)
                    .await()

                dbHelper.writableDatabase.execSQL(
                    "UPDATE order_history SET is_synced = 1, cloud_id = ? WHERE id = ?",
                    arrayOf<Any>(entity.id, localId)
                )
                syncedCount++
                Log.d("AutoSync", "[POSRepository] Successfully synced sale document ${entity.id} (Local ID: $localId) to Firestore.")
            }

            Result.success(syncedCount)
        } catch (e: Exception) {
            Log.e("AutoSync", "[POSRepository] Error syncing transactions to Firestore", e)
            Result.failure(e)
        } finally {
            isSyncing.set(false)
        }
    }

    /**
     * Pushes user theme preference updates (themeAccent & themeMode) to Firestore Cloud.
     */
    fun syncUserThemeToCloud(username: String, accent: com.example.infusion_pos.ui.theme.PosAccentOption, mode: com.example.infusion_pos.ui.theme.PosModeOption) {
        val docId = "USER_${username.trim().lowercase(java.util.Locale.US)}"
        FirestoreSyncManager.saveUserThemeToCloud(docId, accent.name, mode.name, storeId)
    }

    /**
     * Subscribes a real-time snapshot listener on the user's document for instant theme sync across terminals.
     */
    fun observeUserThemeRealtime(
        username: String,
        onThemeUpdated: (accent: com.example.infusion_pos.ui.theme.PosAccentOption, mode: com.example.infusion_pos.ui.theme.PosModeOption) -> Unit
    ): com.google.firebase.firestore.ListenerRegistration {
        return FirestoreSyncManager.listenToActiveUserThemeRealtime(username, storeId, onThemeUpdated)
    }
}

