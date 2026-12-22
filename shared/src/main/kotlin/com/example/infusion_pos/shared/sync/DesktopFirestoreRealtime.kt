package com.example.infusion_pos.shared.sync

import com.example.infusion_pos.shared.models.CategoryItem
import com.example.infusion_pos.shared.models.OrderHistoryItem
import com.example.infusion_pos.shared.models.PendingOrder
import com.example.infusion_pos.shared.models.Product
import com.example.infusion_pos.shared.models.RawMaterialItem
import com.example.infusion_pos.shared.models.RecipeBOMItem
import com.example.infusion_pos.shared.models.User
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class RealtimeCallbacks(
    val onStatusChanged: (connected: Boolean, message: String?) -> Unit = { _, _ -> },
    val onProductsUpdated: (List<Product>) -> Unit = {},
    val onCategoriesUpdated: (List<CategoryItem>) -> Unit = {},
    val onInventoryUpdated: (List<RawMaterialItem>) -> Unit = {},
    val onPendingOrdersUpdated: (List<PendingOrder>) -> Unit = {},
    val onRecipeBomUpdated: (List<RecipeBOMItem>) -> Unit = {},
    val onOrdersUpdated: (List<OrderHistoryItem>) -> Unit = {},
    val onUsersUpdated: (List<User>) -> Unit = {}
)

object DesktopFirestoreRealtime {

    @Volatile
    var isConnected: Boolean = false
        private set

    @Volatile
    var statusText: String = "Disconnected"
        private set

    suspend fun runListenLoop(
        storeId: String,
        apiKey: String,
        baseUrl: String,
        callbacks: RealtimeCallbacks
    ) = withContext(Dispatchers.IO) {
        val effectiveUrl = SupabaseSyncManager.getEffectiveUrl(baseUrl)
        val effectiveKey = SupabaseSyncManager.getEffectiveKey(apiKey)

        isConnected = true
        statusText = "Connected to Supabase Realtime"
        withContext(Dispatchers.Main) {
            callbacks.onStatusChanged(true, "Connected to Supabase")
        }

        val pullAndNotify = suspend {
            val res = SupabaseSyncManager.pullDeltas(url = effectiveUrl, apiKey = effectiveKey)
            if (res.error == null) {
                val cats = res.categories.filter { !it.isDeleted }.map { it.toDomainModel() }
                val prods = res.products.filter { !it.isDeleted }.map { it.toDomainModel() }
                val invs = res.inventory.filter { !it.isDeleted }.map { it.toDomainModel() }
                val boms = res.bomList.filter { !it.isDeleted }.map { it.toDomainModel() }
                val ords = res.orders.filter { !it.isDeleted }.map { it.toDomainModel() }
                val pendingOrders = res.orders
                    .filter { !it.isDeleted && (it.status.equals("PENDING", ignoreCase = true) || it.id.startsWith("PENDING_")) }
                    .map { it.toPendingOrderDomainModel() }

                withContext(Dispatchers.Main) {
                    if (cats.isNotEmpty()) callbacks.onCategoriesUpdated(cats)
                    if (prods.isNotEmpty()) callbacks.onProductsUpdated(prods)
                    if (invs.isNotEmpty()) callbacks.onInventoryUpdated(invs)
                    if (boms.isNotEmpty()) callbacks.onRecipeBomUpdated(boms)
                    if (ords.isNotEmpty()) callbacks.onOrdersUpdated(ords)
                    callbacks.onPendingOrdersUpdated(pendingOrders)
                }
            }
        }

        // Initial fetch
        pullAndNotify()

        // Subscribe to Supabase Realtime changes
        val listenScope = kotlinx.coroutines.CoroutineScope(Dispatchers.IO + kotlinx.coroutines.SupervisorJob())
        SupabaseSyncManager.subscribeRealtimeChanges(
            onUpdate = {
                // When Realtime triggers, pull latest deltas without blocking the thread
                listenScope.launch {
                    pullAndNotify()
                }
            },
            url = effectiveUrl,
            apiKey = effectiveKey
        )

        while (coroutineContext.isActive) {
            delay(15000L)
            pullAndNotify()
        }
    }
}
