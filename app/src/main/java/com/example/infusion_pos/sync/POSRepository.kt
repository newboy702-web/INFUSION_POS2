package com.example.infusion_pos.sync

import android.content.Context
import android.util.Log
import com.example.infusion_pos.DatabaseHelper
import com.example.infusion_pos.shared.models.OrderHistoryItem
import com.example.infusion_pos.shared.sync.SupabaseSyncManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Offline-First / Queue & Sync Repository implementation using Supabase.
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
     * Synchronizes all unsynced transactions directly with Supabase off the main thread.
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

            val unsyncedList = mutableListOf<OrderHistoryItem>()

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

                    val item = OrderHistoryItem(
                        id = localId,
                        customerName = customerName,
                        itemsSummary = itemsSummary,
                        total = net,
                        paymentMethod = paymentMethod,
                        timestamp = timestampStr,
                        isVoided = false,
                        cashierName = cashierName,
                        isSynced = false,
                        cloudId = cloudId,
                        grossAmount = gross,
                        feePercentage = feePct,
                        feeAmount = feeAmt,
                        netAmount = net
                    )
                    unsyncedList.add(item)
                }
            }

            if (unsyncedList.isEmpty()) {
                Log.d("AutoSync", "[POSRepository] Queue check: 0 unsynced transactions found.")
                return@withContext Result.success(0)
            }

            Log.d("AutoSync", "[POSRepository] Auto-sync starting: Found ${unsyncedList.size} unsynced transaction(s) in queue.")

            var syncedCount = 0

            for (order in unsyncedList) {
                val ok = SupabaseSyncManager.pushOrder(order, storeId = storeId, terminalId = terminalId)
                if (ok) {
                    dbHelper.writableDatabase.execSQL(
                        "UPDATE order_history SET is_synced = 1, cloud_id = ? WHERE id = ?",
                        arrayOf<Any>(order.cloudId, order.id)
                    )
                    syncedCount++
                    Log.d("AutoSync", "[POSRepository] Successfully synced sale document ${order.cloudId} (Local ID: ${order.id}) to Supabase.")
                }
            }

            Result.success(syncedCount)
        } catch (e: Exception) {
            Log.e("AutoSync", "[POSRepository] Error syncing transactions to Supabase", e)
            Result.failure(e)
        } finally {
            isSyncing.set(false)
        }
    }

    fun syncUserThemeToCloud(username: String, accent: com.example.infusion_pos.ui.theme.PosAccentOption, mode: com.example.infusion_pos.ui.theme.PosModeOption) {
        val docId = "USER_${username.trim().lowercase(java.util.Locale.US)}"
        FirestoreSyncManager.saveUserThemeToCloud(docId, accent.name, mode.name, storeId)
    }

    fun observeUserThemeRealtime(
        username: String,
        onThemeUpdated: (accent: com.example.infusion_pos.ui.theme.PosAccentOption, mode: com.example.infusion_pos.ui.theme.PosModeOption) -> Unit
    ): ListenerRegistration {
        return FirestoreSyncManager.listenToActiveUserThemeRealtime(username, storeId, onThemeUpdated)
    }
}
