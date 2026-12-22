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
        // No-op for Supabase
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
        baseUrl: String = REAL_SUPABASE_URL
    ): Boolean = SupabaseSyncManager.pushCategory(category, url = baseUrl, apiKey = apiKey)

    suspend fun syncProductToFirestore(
        product: Product,
        storeId: String = "STORE_MAIN_01",
        apiKey: String = REAL_API_KEY,
        baseUrl: String = REAL_SUPABASE_URL,
        oldDocId: String? = null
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
    ): Boolean = true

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
        catId: String,
        storeId: String = "STORE_MAIN_01",
        apiKey: String = REAL_API_KEY,
        baseUrl: String = REAL_SUPABASE_URL
    ): Boolean {
        val id = catId.removePrefix("CAT_").toIntOrNull() ?: 0
        return SupabaseSyncManager.pushCategory(CategoryItem(id, ""), isDeleted = true, url = baseUrl, apiKey = apiKey)
    }

    suspend fun deleteProductFromFirestore(
        productId: String,
        storeId: String = "STORE_MAIN_01",
        apiKey: String = REAL_API_KEY,
        baseUrl: String = REAL_SUPABASE_URL
    ): Boolean {
        val id = productId.removePrefix("PROD_").toIntOrNull() ?: 0
        return SupabaseSyncManager.pushProduct(Product(id, "", "", 0.0, 0.0), isDeleted = true, url = baseUrl, apiKey = apiKey)
    }

    suspend fun deleteInventoryItemFromFirestore(
        matId: String,
        storeId: String = "STORE_MAIN_01",
        apiKey: String = REAL_API_KEY,
        baseUrl: String = REAL_SUPABASE_URL
    ): Boolean {
        val id = matId.removePrefix("INV_").toIntOrNull() ?: 0
        return SupabaseSyncManager.pushInventoryItem(RawMaterialItem(id, "", 0.0, ""), isDeleted = true, url = baseUrl, apiKey = apiKey)
    }

    suspend fun deleteRecipeBOMFromFirestore(
        bomId: String,
        storeId: String = "STORE_MAIN_01",
        apiKey: String = REAL_API_KEY,
        baseUrl: String = REAL_SUPABASE_URL
    ): Boolean {
        val id = bomId.removePrefix("BOM_").toIntOrNull() ?: 0
        return SupabaseSyncManager.pushBomRecipe(RecipeBOMItem(id, 0, "", 0, "", 0.0, ""), isDeleted = true, url = baseUrl, apiKey = apiKey)
    }

    suspend fun deletePendingOrderFromFirestore(
        orderId: String,
        storeId: String = "STORE_MAIN_01",
        apiKey: String = REAL_API_KEY,
        baseUrl: String = REAL_SUPABASE_URL
    ): Boolean = true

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
    ): List<PendingOrder>? = emptyList()

    suspend fun fetchUsersFromFirestore(
        storeId: String = "STORE_MAIN_01",
        apiKey: String = REAL_API_KEY,
        baseUrl: String = REAL_SUPABASE_URL
    ): List<User>? = emptyList()
}
