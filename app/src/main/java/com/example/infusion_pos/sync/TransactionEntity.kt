package com.example.infusion_pos.sync

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

/**
 * Room Database Entity representing a sales transaction recorded on the POS terminal.
 */
@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey
    val id: String, // Unique UUID for the sale
    val timestamp: Long, // Epoch millisecond timestamp when sale occurred
    val totalAmount: Double, // Total price of sale (Gross Amount)
    val itemsPayloadJson: String, // Serialized JSON payload containing item names, quantities, and prices
    val cashierName: String = "Admin",
    val paymentMethod: String = "Cash",
    val isSynced: Boolean = false, // Flag indicating if record has been uploaded to cloud backend
    val grossAmount: Double = totalAmount,
    val feeRate: Double = 0.0, // Fee rate e.g. 0.0 (Cash), 0.01 (QR - 1%), 0.03 (Card - 3%)
    val feePercentage: Double = feeRate * 100.0, // Fee percentage e.g. 0.0, 1.0, 3.0
    val feeAmount: Double = 0.0,
    val netAmount: Double = totalAmount
)

/**
 * Data Access Object for local sale persistence and unsynced query handling.
 */
@Dao
interface TransactionDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: TransactionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(transactions: List<TransactionEntity>)

    @Query("SELECT * FROM transactions WHERE isSynced = 0 ORDER BY timestamp ASC")
    suspend fun getUnsyncedTransactions(): List<TransactionEntity>

    @Query("UPDATE transactions SET isSynced = 1 WHERE id IN (:ids)")
    suspend fun markAsSynced(ids: List<String>)

    @Query("SELECT * FROM transactions ORDER BY timestamp DESC")
    fun getAllTransactionsFlow(): Flow<List<TransactionEntity>>

    @Query("SELECT COUNT(*) FROM transactions WHERE isSynced = 0")
    fun getUnsyncedCountFlow(): Flow<Int>
}

/**
 * Local Room Database definition for POS offline storage.
 */
@Database(entities = [TransactionEntity::class], version = 1, exportSchema = false)
abstract class PosDatabase : RoomDatabase() {
    abstract fun transactionDao(): TransactionDao
}
