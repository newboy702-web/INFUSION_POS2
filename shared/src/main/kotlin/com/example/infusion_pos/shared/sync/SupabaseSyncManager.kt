package com.example.infusion_pos.shared.sync

import com.example.infusion_pos.shared.models.CategoryItem
import com.example.infusion_pos.shared.models.OrderHistoryItem
import com.example.infusion_pos.shared.models.PendingOrder
import com.example.infusion_pos.shared.models.Product
import com.example.infusion_pos.shared.models.RawMaterialItem
import com.example.infusion_pos.shared.models.RecipeBOMItem
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.realtime.Realtime
import io.github.jan.supabase.realtime.channel
import io.github.jan.supabase.realtime.postgresChangeFlow
import io.github.jan.supabase.realtime.PostgresAction
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.concurrent.Volatile

data class SupabaseSyncResult(
    val categories: List<SupabaseCategoryDto> = emptyList(),
    val products: List<SupabaseProductDto> = emptyList(),
    val inventory: List<SupabaseInventoryItemDto> = emptyList(),
    val bomList: List<SupabaseBomRecipeDto> = emptyList(),
    val orders: List<SupabaseOrderDto> = emptyList(),
    val orderItems: List<SupabaseOrderItemDto> = emptyList(),
    val error: String? = null
)

object SupabaseSyncManager {
    const val DEFAULT_SUPABASE_URL = "https://qmjmwvbzmzfhrobqptgd.supabase.co"
    const val DEFAULT_PUBLISHABLE_KEY = "sb_publishable_-fORzPnl0BSv2pqD_GKTKQ_y89zgtQa"

    @Volatile
    var activeUrl: String = DEFAULT_SUPABASE_URL
        private set

    @Volatile
    var activeApiKey: String = DEFAULT_PUBLISHABLE_KEY
        private set

    @Volatile
    var lastSyncError: String? = null
        private set

    @Volatile
    var lastCloudSyncAt: String = "1970-01-01T00:00:00Z"
        private set

    private var client: SupabaseClient? = null
    private var currentUrl: String = ""
    private var currentKey: String = ""
    private val scope = CoroutineScope(Dispatchers.Default + SupervisorJob())

    fun configure(url: String, apiKey: String) {
        val effUrl = getEffectiveUrl(url)
        val effKey = getEffectiveKey(apiKey)
        if (effUrl.isNotBlank()) activeUrl = effUrl
        if (effKey.isNotBlank()) activeApiKey = effKey
    }

    fun getEffectiveUrl(url: String): String {
        val trimmed = url.trim().trimEnd('/')
        return when {
            trimmed.isNotBlank() && !trimmed.contains("firestore") && !trimmed.contains("api.infusioncafe.com") -> trimmed
            activeUrl.isNotBlank() -> activeUrl
            else -> DEFAULT_SUPABASE_URL
        }
    }

    fun getEffectiveKey(key: String): String {
        val trimmed = key.trim()
        return when {
            trimmed.isNotBlank() && !trimmed.startsWith("Bearer", ignoreCase = true) && !trimmed.startsWith("AIza") -> trimmed
            activeApiKey.isNotBlank() -> activeApiKey
            else -> DEFAULT_PUBLISHABLE_KEY
        }
    }

    suspend fun testConnection(url: String = activeUrl, apiKey: String = activeApiKey): Result<String> = withContext(Dispatchers.IO) {
        try {
            val sb = getClient(url, apiKey)
            val catQuery = sb.from("categories").select()
            val cats = catQuery.decodeList<SupabaseCategoryDto>()
            lastSyncError = null
            Result.success("Connected successfully to Supabase! (${cats.size} category records found)")
        } catch (e: Throwable) {
            val err = e.message ?: "Failed to connect to Supabase"
            lastSyncError = err
            Result.failure(e)
        }
    }

    @Synchronized
    fun getClient(url: String = activeUrl, apiKey: String = activeApiKey): SupabaseClient {
        val effectiveUrl = getEffectiveUrl(url)
        val effectiveKey = getEffectiveKey(apiKey)
        activeUrl = effectiveUrl
        activeApiKey = effectiveKey
        if (client == null || currentUrl != effectiveUrl || currentKey != effectiveKey) {
            currentUrl = effectiveUrl
            currentKey = effectiveKey
            client = createSupabaseClient(
                supabaseUrl = effectiveUrl,
                supabaseKey = effectiveKey
            ) {
                install(Postgrest)
                install(Realtime)
            }
        }
        return client!!
    }

    suspend fun pushAllLocalDataToSupabase(
        categories: List<CategoryItem>,
        inventory: List<RawMaterialItem>,
        products: List<Product>,
        bomList: List<RecipeBOMItem>,
        orders: List<OrderHistoryItem>,
        url: String = activeUrl,
        apiKey: String = activeApiKey
    ): Boolean = withContext(Dispatchers.IO) {
        try {
            val sb = getClient(url, apiKey)

            // FK Order: categories -> inventory_items -> products -> bom_recipes -> orders -> order_items
            if (categories.isNotEmpty()) {
                val catDtos = categories.map { it.toSupabaseDto() }
                sb.from("categories").upsert(catDtos)
            }

            if (inventory.isNotEmpty()) {
                val invDtos = inventory.map { it.toSupabaseDto() }
                sb.from("inventory_items").upsert(invDtos)
            }

            if (products.isNotEmpty()) {
                val prodDtos = products.map { it.toSupabaseDto() }
                sb.from("products").upsert(prodDtos)
            }

            if (bomList.isNotEmpty()) {
                val bomDtos = bomList.map { it.toSupabaseDto() }
                sb.from("bom_recipes").upsert(bomDtos)
            }

            if (orders.isNotEmpty()) {
                val orderDtos = orders.map { it.toSupabaseDto() }
                sb.from("orders").upsert(orderDtos)

                val allOrderItems = orders.flatMap { extractOrderItems(it) }
                if (allOrderItems.isNotEmpty()) {
                    sb.from("order_items").upsert(allOrderItems)
                }
            }

            lastSyncError = null
            lastCloudSyncAt = getNowIsoTimestamp()
            true
        } catch (e: Throwable) {
            lastSyncError = e.message ?: "Supabase push failed"
            false
        }
    }

    suspend fun pushCategory(category: CategoryItem, isDeleted: Boolean = false, url: String = activeUrl, apiKey: String = activeApiKey): Boolean = withContext(Dispatchers.IO) {
        try {
            val sb = getClient(url, apiKey)
            sb.from("categories").upsert(category.toSupabaseDto(isDeleted))
            lastSyncError = null
            true
        } catch (e: Throwable) {
            lastSyncError = e.message
            false
        }
    }

    suspend fun pushProduct(product: Product, isDeleted: Boolean = false, url: String = activeUrl, apiKey: String = activeApiKey): Boolean = withContext(Dispatchers.IO) {
        try {
            val sb = getClient(url, apiKey)
            sb.from("products").upsert(product.toSupabaseDto(isDeleted))
            lastSyncError = null
            true
        } catch (e: Throwable) {
            lastSyncError = e.message
            false
        }
    }

    suspend fun pushInventoryItem(item: RawMaterialItem, isDeleted: Boolean = false, url: String = activeUrl, apiKey: String = activeApiKey): Boolean = withContext(Dispatchers.IO) {
        try {
            val sb = getClient(url, apiKey)
            sb.from("inventory_items").upsert(item.toSupabaseDto(isDeleted))
            lastSyncError = null
            true
        } catch (e: Throwable) {
            lastSyncError = e.message
            false
        }
    }

    suspend fun pushBomRecipe(bom: RecipeBOMItem, isDeleted: Boolean = false, url: String = activeUrl, apiKey: String = activeApiKey): Boolean = withContext(Dispatchers.IO) {
        try {
            val sb = getClient(url, apiKey)
            sb.from("bom_recipes").upsert(bom.toSupabaseDto(isDeleted))
            lastSyncError = null
            true
        } catch (e: Throwable) {
            lastSyncError = e.message
            false
        }
    }

    suspend fun pushOrder(order: OrderHistoryItem, storeId: String = "STORE_MAIN_01", terminalId: String = "TERMINAL_01", isDeleted: Boolean = false, url: String = activeUrl, apiKey: String = activeApiKey): Boolean = withContext(Dispatchers.IO) {
        try {
            val sb = getClient(url, apiKey)
            try {
                val orderDto = order.toSupabaseDto(storeId, terminalId, isDeleted)
                sb.from("orders").upsert(orderDto)
                println("[SupabaseSync] Successfully pushed order ${orderDto.id} to $url")
            } catch (e: Throwable) {
                println("[SupabaseSync] Full order upsert failed, attempting core fallback: ${e.message}")
                val coreDto = order.toCoreSupabaseDto(storeId, terminalId, isDeleted)
                sb.from("orders").upsert(coreDto)
                println("[SupabaseSync] Successfully pushed core order ${coreDto.id} to $url")
            }
            val items = extractOrderItems(order)
            if (items.isNotEmpty()) {
                try {
                    sb.from("order_items").upsert(items)
                } catch (e: Throwable) {
                    println("[SupabaseSync] order_items upsert skipped: ${e.message}")
                }
            }
            lastSyncError = null
            true
        } catch (e: Throwable) {
            println("[SupabaseSync] pushOrder failed: ${e.message}")
            lastSyncError = e.message
            false
        }
    }

    suspend fun pushPendingOrder(
        pendingOrder: PendingOrder,
        storeId: String = "STORE_MAIN_01",
        terminalId: String = "TERMINAL_01",
        stationName: String = "Main POS",
        createdByDeviceId: String = "",
        isDeleted: Boolean = false,
        url: String = activeUrl,
        apiKey: String = activeApiKey
    ): Boolean = withContext(Dispatchers.IO) {
        try {
            val sb = getClient(url, apiKey)
            var pushedId = ""
            try {
                val dto = pendingOrder.toSupabaseDto(
                    storeId = storeId,
                    terminalId = terminalId,
                    stationName = stationName,
                    createdByDeviceId = createdByDeviceId,
                    isDeleted = isDeleted
                )
                pushedId = dto.id
                sb.from("orders").upsert(dto)
                println("[SupabaseSync] Successfully pushed pending order $pushedId to $url")
            } catch (e: Throwable) {
                println("[SupabaseSync] Full pending order upsert failed, attempting core fallback: ${e.message}")
                val coreDto = pendingOrder.toCoreSupabaseDto(
                    storeId = storeId,
                    terminalId = terminalId,
                    isDeleted = isDeleted
                )
                pushedId = coreDto.id
                sb.from("orders").upsert(coreDto)
                println("[SupabaseSync] Successfully pushed core pending order $pushedId to $url")
            }
            val items = extractPendingOrderItems(pendingOrder)
            if (items.isNotEmpty()) {
                try {
                    sb.from("order_items").upsert(items)
                } catch (e: Throwable) {
                    println("[SupabaseSync] pending order_items upsert skipped: ${e.message}")
                }
            }
            lastSyncError = null
            true
        } catch (e: Throwable) {
            println("[SupabaseSync] pushPendingOrder failed: ${e.message}")
            lastSyncError = e.message
            false
        }
    }

    suspend fun pushPendingDeltas(
        categories: List<CategoryItem> = emptyList(),
        inventory: List<RawMaterialItem> = emptyList(),
        products: List<Product> = emptyList(),
        bomList: List<RecipeBOMItem> = emptyList(),
        orders: List<OrderHistoryItem> = emptyList(),
        deletedCategories: List<CategoryItem> = emptyList(),
        deletedInventory: List<RawMaterialItem> = emptyList(),
        deletedProducts: List<Product> = emptyList(),
        deletedBomList: List<RecipeBOMItem> = emptyList(),
        deletedOrders: List<OrderHistoryItem> = emptyList(),
        url: String = activeUrl,
        apiKey: String = activeApiKey
    ): Boolean = withContext(Dispatchers.IO) {
        try {
            val sb = getClient(url, apiKey)

            // Categories
            val activeCatDtos = categories.map { it.toSupabaseDto(isDeleted = false) }
            val deletedCatDtos = deletedCategories.map { it.toSupabaseDto(isDeleted = true) }
            val allCats = activeCatDtos + deletedCatDtos
            if (allCats.isNotEmpty()) sb.from("categories").upsert(allCats)

            // Inventory
            val activeInvDtos = inventory.map { it.toSupabaseDto(isDeleted = false) }
            val deletedInvDtos = deletedInventory.map { it.toSupabaseDto(isDeleted = true) }
            val allInv = activeInvDtos + deletedInvDtos
            if (allInv.isNotEmpty()) sb.from("inventory_items").upsert(allInv)

            // Products
            val activeProdDtos = products.map { it.toSupabaseDto(isDeleted = false) }
            val deletedProdDtos = deletedProducts.map { it.toSupabaseDto(isDeleted = true) }
            val allProds = activeProdDtos + deletedProdDtos
            if (allProds.isNotEmpty()) sb.from("products").upsert(allProds)

            // BOM Recipes
            val activeBomDtos = bomList.map { it.toSupabaseDto(isDeleted = false) }
            val deletedBomDtos = deletedBomList.map { it.toSupabaseDto(isDeleted = true) }
            val allBom = activeBomDtos + deletedBomDtos
            if (allBom.isNotEmpty()) sb.from("bom_recipes").upsert(allBom)

            // Orders (push pending where isSynced == false or isDeleted == true)
            val pendingOrders = orders.filter { !it.isSynced }
            val activeOrderDtos = pendingOrders.map { it.toSupabaseDto(isDeleted = false) }
            val deletedOrderDtos = deletedOrders.map { it.toSupabaseDto(isDeleted = true) }
            val allOrders = activeOrderDtos + deletedOrderDtos
            if (allOrders.isNotEmpty()) {
                sb.from("orders").upsert(allOrders)
                val itemsToPush = pendingOrders.flatMap { extractOrderItems(it) }
                if (itemsToPush.isNotEmpty()) sb.from("order_items").upsert(itemsToPush)
            }

            lastSyncError = null
            lastCloudSyncAt = getNowIsoTimestamp()
            true
        } catch (e: Throwable) {
            lastSyncError = e.message ?: "Push pending deltas failed"
            false
        }
    }

    suspend fun pullDeltas(
        lastSyncAt: String = lastCloudSyncAt,
        url: String = activeUrl,
        apiKey: String = activeApiKey
    ): SupabaseSyncResult = withContext(Dispatchers.IO) {
        try {
            val sb = getClient(url, apiKey)

            val catQuery = sb.from("categories").select()
            val cats = catQuery.decodeList<SupabaseCategoryDto>()

            val prodQuery = sb.from("products").select()
            val prods = prodQuery.decodeList<SupabaseProductDto>()

            val invQuery = sb.from("inventory_items").select()
            val invs = invQuery.decodeList<SupabaseInventoryItemDto>()

            val bomQuery = sb.from("bom_recipes").select()
            val boms = bomQuery.decodeList<SupabaseBomRecipeDto>()

            val ordQuery = sb.from("orders").select()
            val ords = ordQuery.decodeList<SupabaseOrderDto>()

            var ordItems = emptyList<SupabaseOrderItemDto>()
            try {
                val ordItemQuery = sb.from("order_items").select()
                ordItems = ordItemQuery.decodeList<SupabaseOrderItemDto>()
            } catch (e: Throwable) {
                println("[SupabaseSync] order_items select skipped: ${e.message}")
            }

            lastSyncError = null
            lastCloudSyncAt = getNowIsoTimestamp()

            println("[SupabaseSync] pullDeltas complete: fetched ${ords.size} orders, ${prods.size} products from $url")

            SupabaseSyncResult(
                categories = cats,
                products = prods,
                inventory = invs,
                bomList = boms,
                orders = ords,
                orderItems = ordItems
            )
        } catch (e: Throwable) {
            println("[SupabaseSync] pullDeltas failed: ${e.message}")
            lastSyncError = e.message ?: "Pull deltas failed"
            SupabaseSyncResult(error = lastSyncError)
        }
    }

    private val realtimeCallbacks = java.util.concurrent.CopyOnWriteArrayList<() -> Unit>()

    @Volatile
    private var isRealtimeSubscribed = false

    @Synchronized
    fun subscribeRealtimeChanges(
        onUpdate: () -> Unit,
        url: String = activeUrl,
        apiKey: String = activeApiKey
    ) {
        realtimeCallbacks.add(onUpdate)

        if (!isRealtimeSubscribed) {
            isRealtimeSubscribed = true
            try {
                val sb = getClient(url, apiKey)
                scope.launch {
                    try {
                        val channel = sb.channel("public-pos-sync-global")
                        val changeFlow = channel.postgresChangeFlow<PostgresAction>(schema = "public")
                        changeFlow.onEach { action ->
                            println("[SupabaseSync] Realtime Postgres Action received: $action")
                            for (cb in realtimeCallbacks) {
                                try {
                                    cb()
                                } catch (e: Throwable) {
                                    println("[SupabaseSync] Realtime update callback error: ${e.message}")
                                }
                            }
                        }.launchIn(this)
                        channel.subscribe()
                        println("[SupabaseSync] Subscribed successfully to public-pos-sync-global channel")
                    } catch (e: Throwable) {
                        isRealtimeSubscribed = false
                        println("[SupabaseSync] Realtime subscription failed: ${e.message}")
                        lastSyncError = "Realtime subscription failed: ${e.message}"
                    }
                }
            } catch (e: Throwable) {
                isRealtimeSubscribed = false
                println("[SupabaseSync] Realtime init error: ${e.message}")
                lastSyncError = "Realtime init error: ${e.message}"
            }
        }
    }

    private fun getNowIsoTimestamp(): String {
        return try {
            val now = System.currentTimeMillis()
            val sdf = java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", java.util.Locale.US)
            sdf.timeZone = java.util.TimeZone.getTimeZone("UTC")
            sdf.format(java.util.Date(now))
        } catch (_: Exception) {
            "1970-01-01T00:00:00Z"
        }
    }
}
