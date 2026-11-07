package com.example.infusion_pos.sync

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Query

// ==========================================
// DATA TRANSFER OBJECTS (DTOs)
// ==========================================

data class SyncTransactionDto(
    val id: String,
    val timestamp: Long,
    val totalAmount: Double,
    val itemsPayloadJson: String,
    val cashierName: String,
    val paymentMethod: String
)

data class SyncTransactionRequest(
    val terminalId: String,
    val transactions: List<SyncTransactionDto>
)

data class SyncTransactionResponse(
    val success: Boolean,
    val syncedIds: List<String>,
    val message: String? = null
)

data class AggregatedSalesSummaryDto(
    val totalSales: Double,
    val totalTransactionsCount: Int,
    val syncedAtTimestamp: Long,
    val periodSummary: String,
    val recentTransactions: List<SyncTransactionDto>
)

// ==========================================
// RETROFIT API INTERFACES
// ==========================================

/**
 * Network layer interface for POS terminal cloud synchronization.
 */
interface PosApiService {

    @POST("api/v1/sync/transactions")
    suspend fun uploadTransactions(
        @Header("Authorization") authToken: String,
        @Body request: SyncTransactionRequest
    ): Response<SyncTransactionResponse>
}

/**
 * Network layer interface for Monitoring App (Admin Reader).
 */
interface MonitoringApiService {

    @GET("api/v1/admin/sales-summary")
    suspend fun fetchAggregatedSalesSummary(
        @Header("Authorization") authToken: String,
        @Query("storeId") storeId: String? = null
    ): Response<AggregatedSalesSummaryDto>
}
