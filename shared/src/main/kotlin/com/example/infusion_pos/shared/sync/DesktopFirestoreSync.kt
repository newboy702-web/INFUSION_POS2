package com.example.infusion_pos.shared.sync

import com.example.infusion_pos.shared.models.CategoryItem
import com.example.infusion_pos.shared.models.OrderHistoryItem
import com.example.infusion_pos.shared.models.PendingOrder
import com.example.infusion_pos.shared.models.Product
import com.example.infusion_pos.shared.models.RawMaterialItem
import com.example.infusion_pos.shared.models.RecipeBOMItem
import com.example.infusion_pos.shared.models.User

object DesktopFirestoreSync {
    const val REAL_SUPABASE_URL = SupabaseSyncManager.DEFAULT_SUPABASE_URL
    const val REAL_API_KEY = SupabaseSyncManager.DEFAULT_PUBLISHABLE_KEY

    val lastSyncError: String?
        get() = SupabaseSyncManager.lastSyncError

    fun isQuotaBackedOff(): Boolean = false

    fun clearQuotaBackoff() {
        // No-op
    }

    fun getEffectiveBaseUrl(baseUrl: String): String = SupabaseSyncManager.getEffectiveUrl(baseUrl)

    fun getEffectiveApiKey(apiKey: String): String = SupabaseSyncManager.getEffectiveKey(apiKey)

    fun cleanCashierName(rawName: String): String {
        if (rawName.isBlank()) return "Admin"
        val baseName = rawName.substringBefore("(").trim()
        val matches = Regex("""\((TERMINAL_[^\)]+)\)""", RegexOption.IGNORE_CASE)
            .findAll(rawName)
            .map { it.groupValues[1].trim() }
            .distinct()
            .toList()
        return if (matches.isNotEmpty()) {
            "$baseName (${matches.joinToString(", ")})"
        } else {
            baseName.ifBlank { rawName }
        }
    }

    suspend fun syncCategoryToFirestore(
        category: CategoryItem,
        storeId: String = "STORE_MAIN_01",
        apiKey: String = REAL_API_KEY,
        baseUrl: String = REAL_SUPABASE_URL,
        oldName: String? = null
    ): Boolean = SupabaseSyncManager.pushCategory(category, url = baseUrl, apiKey = apiKey)

    suspend fun syncProductToFirestore(
        product: Product,
        storeId: String = "STORE_MAIN_01",
        apiKey: String = REAL_API_KEY,
        baseUrl: String = REAL_SUPABASE_URL,
        oldDocId: String? = null,
        oldName: String? = null
    ): Boolean = SupabaseSyncManager.pushProduct(product, url = baseUrl, apiKey = apiKey)

    suspend fun syncInventoryItemToFirestore(
        item: RawMaterialItem,
        storeId: String = "STORE_MAIN_01",
        apiKey: String = REAL_API_KEY,
        baseUrl: String = REAL_SUPABASE_URL
    ): Boolean = SupabaseSyncManager.pushInventoryItem(item, url = baseUrl, apiKey = apiKey)

    suspend fun syncRecipeBOMToFirestore(
        bom: RecipeBOMItem,
        storeId: String = "STORE_MAIN_01",
        apiKey: String = REAL_API_KEY,
        baseUrl: String = REAL_SUPABASE_URL
    ): Boolean = SupabaseSyncManager.pushBomRecipe(bom, url = baseUrl, apiKey = apiKey)

    suspend fun syncOrderToFirestore(
        order: OrderHistoryItem,
        storeId: String = "STORE_MAIN_01",
        terminalId: String = "TERMINAL_POS_01",
        apiKey: String = REAL_API_KEY,
        baseUrl: String = REAL_SUPABASE_URL
    ): Boolean = SupabaseSyncManager.pushOrder(order, storeId = storeId, terminalId = terminalId, url = baseUrl, apiKey = apiKey)

    suspend fun syncPendingOrderToFirestore(
        order: PendingOrder,
        cashierName: String = "Admin",
        storeId: String = "STORE_MAIN_01",
        apiKey: String = REAL_API_KEY,
        baseUrl: String = REAL_SUPABASE_URL,
        terminalId: String = "TERMINAL_POS_01",
        stationName: String = "Main POS"
    ): Boolean = SupabaseSyncManager.pushPendingOrder(
        pendingOrder = order,
        storeId = storeId,
        terminalId = terminalId,
        stationName = stationName,
        url = baseUrl,
        apiKey = apiKey
    )

    suspend fun syncUserToFirestore(
        user: User,
        storeId: String = "STORE_MAIN_01",
        apiKey: String = REAL_API_KEY,
        baseUrl: String = REAL_SUPABASE_URL
    ): Boolean = true

    suspend fun saveUserThemeToFirestore(
        username: String,
        themeAccent: String,
        themeMode: String,
        storeId: String = "STORE_MAIN_01",
        apiKey: String = REAL_API_KEY,
        baseUrl: String = REAL_SUPABASE_URL
    ): Boolean = true

    suspend fun deleteCategoryFromFirestore(
        catId: String = "",
        categoryId: Int = 0,
        categoryName: String = "",
        storeId: String = "STORE_MAIN_01",
        apiKey: String = REAL_API_KEY,
        baseUrl: String = REAL_SUPABASE_URL
    ): Boolean {
        val id = if (categoryId > 0) categoryId else (catId.removePrefix("CAT_").toIntOrNull() ?: 0)
        return SupabaseSyncManager.pushCategory(CategoryItem(id, categoryName), isDeleted = true, url = baseUrl, apiKey = apiKey)
    }

    suspend fun deleteCategoryFromFirestore(
        categoryId: Int,
        storeId: String = "STORE_MAIN_01",
        apiKey: String = REAL_API_KEY,
        baseUrl: String = REAL_SUPABASE_URL,
        categoryName: String = ""
    ): Boolean = deleteCategoryFromFirestore(catId = "", categoryId = categoryId, categoryName = categoryName, storeId = storeId, apiKey = apiKey, baseUrl = baseUrl)

    suspend fun deleteProductFromFirestore(
        productId: String = "",
        prodId: Int = 0,
        productName: String = "",
        storeId: String = "STORE_MAIN_01",
        apiKey: String = REAL_API_KEY,
        baseUrl: String = REAL_SUPABASE_URL
    ): Boolean {
        val id = if (prodId > 0) prodId else (productId.toIntOrNull() ?: productId.removePrefix("PROD_").toIntOrNull() ?: 0)
        return SupabaseSyncManager.pushProduct(Product(id, productName, "", 0.0, 0.0), isDeleted = true, url = baseUrl, apiKey = apiKey)
    }

    suspend fun deleteProductFromFirestore(
        productId: Int,
        storeId: String = "STORE_MAIN_01",
        apiKey: String = REAL_API_KEY,
        baseUrl: String = REAL_SUPABASE_URL,
        productName: String = ""
    ): Boolean = deleteProductFromFirestore(productId = "", prodId = productId, storeId = storeId, apiKey = apiKey, baseUrl = baseUrl, productName = productName)

    suspend fun deleteInventoryItemFromFirestore(
        matId: String = "",
        inventoryId: Int = 0,
        storeId: String = "STORE_MAIN_01",
        apiKey: String = REAL_API_KEY,
        baseUrl: String = REAL_SUPABASE_URL
    ): Boolean {
        val id = if (inventoryId > 0) inventoryId else (matId.removePrefix("INV_").toIntOrNull() ?: 0)
        return SupabaseSyncManager.pushInventoryItem(RawMaterialItem(id, "", 0.0, ""), isDeleted = true, url = baseUrl, apiKey = apiKey)
    }

    suspend fun deleteInventoryItemFromFirestore(
        inventoryId: Int,
        storeId: String = "STORE_MAIN_01",
        apiKey: String = REAL_API_KEY,
        baseUrl: String = REAL_SUPABASE_URL
    ): Boolean = deleteInventoryItemFromFirestore(matId = "", inventoryId = inventoryId, storeId = storeId, apiKey = apiKey, baseUrl = baseUrl)

    suspend fun deleteRecipeBOMFromFirestore(
        bomId: String = "",
        bId: Int = 0,
        storeId: String = "STORE_MAIN_01",
        apiKey: String = REAL_API_KEY,
        baseUrl: String = REAL_SUPABASE_URL
    ): Boolean {
        val id = if (bId > 0) bId else (bomId.removePrefix("BOM_").toIntOrNull() ?: 0)
        return SupabaseSyncManager.pushBomRecipe(RecipeBOMItem(id, 0, "", 0, "", 0.0, ""), isDeleted = true, url = baseUrl, apiKey = apiKey)
    }

    suspend fun deleteRecipeBOMFromFirestore(
        bId: Int,
        storeId: String = "STORE_MAIN_01",
        apiKey: String = REAL_API_KEY,
        baseUrl: String = REAL_SUPABASE_URL
    ): Boolean = deleteRecipeBOMFromFirestore(bomId = "", bId = bId, storeId = storeId, apiKey = apiKey, baseUrl = baseUrl)

    suspend fun deletePendingOrderFromFirestore(
        orderId: String = "",
        pId: Int = 0,
        storeId: String = "STORE_MAIN_01",
        apiKey: String = REAL_API_KEY,
        baseUrl: String = REAL_SUPABASE_URL
    ): Boolean {
        val id = if (pId > 0) pId else (orderId.removePrefix("PENDING_").toIntOrNull() ?: 0)
        val dummyPending = PendingOrder(
            id = id,
            customerName = "",
            timestamp = "",
            rawCart = "",
            totalAmount = 0.0
        )
        return SupabaseSyncManager.pushPendingOrder(
            pendingOrder = dummyPending,
            storeId = storeId,
            isDeleted = true,
            url = baseUrl,
            apiKey = apiKey
        )
    }

    suspend fun deletePendingOrderFromFirestore(
        pId: Int,
        storeId: String = "STORE_MAIN_01",
        apiKey: String = REAL_API_KEY,
        baseUrl: String = REAL_SUPABASE_URL
    ): Boolean = deletePendingOrderFromFirestore(orderId = "", pId = pId, storeId = storeId, apiKey = apiKey, baseUrl = baseUrl)

    suspend fun deleteUserFromFirestore(
        username: String,
        storeId: String = "STORE_MAIN_01",
        apiKey: String = REAL_API_KEY,
        baseUrl: String = REAL_SUPABASE_URL
    ): Boolean = true

    suspend fun fetchCategoriesFromFirestore(
        storeId: String = "STORE_MAIN_01",
        apiKey: String = REAL_API_KEY,
        baseUrl: String = REAL_SUPABASE_URL
    ): List<CategoryItem>? {
        val res = SupabaseSyncManager.pullDeltas(url = baseUrl, apiKey = apiKey)
        return if (res.error == null) res.categories.filter { !it.isDeleted }.map { it.toDomainModel() } else null
    }

    suspend fun fetchProductsFromFirestore(
        storeId: String = "STORE_MAIN_01",
        apiKey: String = REAL_API_KEY,
        baseUrl: String = REAL_SUPABASE_URL
    ): List<Product>? {
        val res = SupabaseSyncManager.pullDeltas(url = baseUrl, apiKey = apiKey)
        return if (res.error == null) res.products.filter { !it.isDeleted }.map { it.toDomainModel() } else null
    }

    suspend fun fetchInventoryFromFirestore(
        storeId: String = "STORE_MAIN_01",
        apiKey: String = REAL_API_KEY,
        baseUrl: String = REAL_SUPABASE_URL
    ): List<RawMaterialItem>? {
        val res = SupabaseSyncManager.pullDeltas(url = baseUrl, apiKey = apiKey)
        return if (res.error == null) res.inventory.filter { !it.isDeleted }.map { it.toDomainModel() } else null
    }

    suspend fun fetchRecipeBOMFromFirestore(
        storeId: String = "STORE_MAIN_01",
        apiKey: String = REAL_API_KEY,
        baseUrl: String = REAL_SUPABASE_URL
    ): List<RecipeBOMItem>? {
        val res = SupabaseSyncManager.pullDeltas(url = baseUrl, apiKey = apiKey)
        return if (res.error == null) res.bomList.filter { !it.isDeleted }.map { it.toDomainModel() } else null
    }

    suspend fun fetchOrdersFromFirestore(
        storeId: String = "STORE_MAIN_01",
        apiKey: String = REAL_API_KEY,
        baseUrl: String = REAL_SUPABASE_URL
    ): List<OrderHistoryItem>? {
        val res = SupabaseSyncManager.pullDeltas(url = baseUrl, apiKey = apiKey)
        return if (res.error == null) res.orders.filter { !it.isDeleted }.map { it.toDomainModel() } else null
    }

    suspend fun fetchPendingOrdersFromFirestore(
        storeId: String = "STORE_MAIN_01",
        apiKey: String = REAL_API_KEY,
        baseUrl: String = REAL_SUPABASE_URL
    ): List<PendingOrder>? {
        val res = SupabaseSyncManager.pullDeltas(url = baseUrl, apiKey = apiKey)
        return if (res.error == null) {
            res.orders
                .filter { !it.isDeleted && (it.status.equals("PENDING", ignoreCase = true) || it.id.startsWith("PENDING_")) }
                .map { it.toPendingOrderDomainModel() }
        } else null
    }

    suspend fun fetchUsersFromFirestore(
        storeId: String = "STORE_MAIN_01",
        apiKey: String = REAL_API_KEY,
        baseUrl: String = REAL_SUPABASE_URL
    ): List<User>? = emptyList()
}
