package com.example.infusion_pos.sync

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import com.example.infusion_pos.shared.sync.SupabaseSyncManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// ==========================================
// MONITORING VIEWMODEL
// ==========================================

sealed interface MonitoringUiState {
    data object Loading : MonitoringUiState
    data class Success(val summary: AggregatedSalesSummaryDto) : MonitoringUiState
    data class Error(val message: String) : MonitoringUiState
}

/**
 * ViewModel for the Admin Monitoring Phone App.
 * Connects directly to Supabase for real-time live sales monitoring.
 */
class MonitoringViewModel(
    private val targetStoreId: String = "STORE_MAIN_01"
) : ViewModel() {

    var uiState: MonitoringUiState by mutableStateOf(MonitoringUiState.Loading)
        private set

    fun startLiveMonitoring(storeId: String = targetStoreId) {
        uiState = MonitoringUiState.Loading

        val pullOrders = suspend {
            val res = SupabaseSyncManager.pullDeltas()
            val err = res.error
            if (err != null) {
                uiState = MonitoringUiState.Error(err)
            } else {
                var totalSales = 0.0
                val transactionsList = res.orders.filter { !it.isDeleted }.map { ord ->
                    totalSales += ord.totalAmount
                    SyncTransactionDto(
                        id = ord.id,
                        timestamp = ord.timestamp,
                        totalAmount = ord.totalAmount,
                        itemsPayloadJson = ord.itemsSummary,
                        cashierName = ord.cashierName,
                        paymentMethod = ord.paymentMethod
                    )
                }.sortedByDescending { it.timestamp }

                val summary = AggregatedSalesSummaryDto(
                    totalSales = totalSales,
                    totalTransactionsCount = transactionsList.size,
                    syncedAtTimestamp = System.currentTimeMillis(),
                    periodSummary = "Live Realtime Supabase Stream",
                    recentTransactions = transactionsList
                )

                uiState = MonitoringUiState.Success(summary)
            }
        }

        val monitoringScope = CoroutineScope(Dispatchers.IO + SupervisorJob())
        monitoringScope.launch {
            pullOrders()
            SupabaseSyncManager.subscribeRealtimeChanges(
                onUpdate = {
                    monitoringScope.launch {
                        pullOrders()
                    }
                }
            )
        }
    }
}

// ==========================================
// MONITORING DASHBOARD UI COMPOSABLE
// ==========================================

/**
 * Compose UI Dashboard screen for Admin Monitoring Phone.
 */
@Composable
fun MonitoringDashboardScreen(
    modifier: Modifier = Modifier,
    viewModel: MonitoringViewModel = remember { MonitoringViewModel() }
) {
    LaunchedEffect(Unit) {
        viewModel.startLiveMonitoring()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Cloud Sales Monitor",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Live Synced POS Transactions",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            OutlinedButton(onClick = { viewModel.startLiveMonitoring() }) {
                Text("Refresh")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        when (val state = viewModel.uiState) {
            is MonitoringUiState.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            is MonitoringUiState.Error -> {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = state.message,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }

            is MonitoringUiState.Success -> {
                val summary = state.summary

                // Total Sales KPI Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(text = "Total Synced Sales", fontSize = 13.sp, color = MaterialTheme.colorScheme.onPrimaryContainer)
                        Text(
                            text = String.format(Locale.US, "₱%.2f", summary.totalSales),
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Transactions Count: ${summary.totalTransactionsCount} | Period: ${summary.periodSummary}",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Recent Synced Transactions",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(vertical = 4.dp)
                )

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    summary.recentTransactions.forEach { tx ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(text = tx.id, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    Text(
                                        text = String.format(Locale.US, "₱%.2f", tx.totalAmount),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "Cashier: ${tx.cashierName} (${tx.paymentMethod})",
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    val dateStr = remember(tx.timestamp) {
                                        SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date(tx.timestamp))
                                    }
                                    Text(text = dateStr, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
