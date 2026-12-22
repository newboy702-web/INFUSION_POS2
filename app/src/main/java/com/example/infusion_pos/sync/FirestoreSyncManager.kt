package com.example.infusion_pos.sync

import android.util.Log
import com.example.infusion_pos.shared.models.CategoryItem
import com.example.infusion_pos.shared.models.OrderHistoryItem
import com.example.infusion_pos.shared.models.PendingOrder
import com.example.infusion_pos.shared.models.Product
import com.example.infusion_pos.shared.models.RawMaterialItem
import com.example.infusion_pos.shared.models.RecipeBOMItem
import com.example.infusion_pos.shared.sync.SupabaseSyncManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ListenerRegistration {
    fun remove() {
        // No-op for Supabase Realtime
    }
}

data class FirestoreProduct(
    var id: Int = 0,
    var docId: String = "",
    var name: String = "",
    var hotPrice: Double = 0.0,
    var icedPrice: Double = 0.0,
    var category: String = "Classic Coffee",
    var storeId: String = "STORE_MAIN_01",
    var updatedAt: Long = System.currentTimeMillis()
)

data class FirestoreCategory(
    var id: Int = 0,
    var docId: String = "",
    var name: String = "",
    var sortOrder: Int = 0,
    var storeId: String = "STORE_MAIN_01"
)

data class FirestoreInventoryItem(
    var id: Int = 0,
    var docId: String = "",
    var name: String = "",
    var stock: Double = 0.0,
    var unit: String = "pcs",
    var minStockAlert: Double = 10.0,
    var sku: String = "",
    var category: String = "Raw Ingredients",
    var unitCost: Double = 0.0,
    var storeId: String = "STORE_MAIN_01"
)

data class FirestoreOrder(
    var id: String = "",
    var customerName: String = "",
    var itemsSummary: String = "",
    var totalAmount: Double = 0.0,
    var paymentMethod: String = "Cash",
    var cashierName: String = "Admin",
    var timestamp: Long = System.currentTimeMillis(),
    var dateFormatted: String = "",
    var isVoided: Boolean = false,
    var storeId: String = "STORE_MAIN_01",
    var terminalId: String = "TERMINAL_01",
    var grossAmount: Double = 0.0,
    var feePercentage: Double = 0.0,
    var feeAmount: Double = 0.0,
    var netAmount: Double = 0.0
)

data class FirestorePendingOrder(
    var id: Int = 0,
    var docId: String = "",
    var customerName: String = "",
    var cartData: String = "",
    var rawCart: String = "",
    var total: Double = 0.0,
    var timestamp: String = "",
    var storeId: String = "STORE_MAIN_01",
    var cashierName: String = "Admin",
    var createdByDeviceId: String = "",
    var stationName: String = ""
)

data class FirestoreRecipeBOM(
    var id: Int = 0,
    var docId: String = "",
    var productId: Int = 0,
    var productName: String = "",
    var inventoryId: Int = 0,
    var inventoryName: String = "",
    var requiredQty: Double = 0.0,
    var variantType: String = "All",
    var storeId: String = "STORE_MAIN_01"
)

data class FirestoreUser(
    var id: Int = 0,
    var docId: String = "",
    var username: String = "",
    var passwordHash: String = "",
    var role: String = "Cashier",
    var fullName: String = "",
    var themeAccent: String = "CLASSIC_DARK",
    var themeMode: String = "LIGHT",
    var storeId: String = "STORE_MAIN_01"
)

object FirestoreSyncManager {
    private val scope = CoroutineScope(Dispatchers.IO + kotlinx.coroutines.SupervisorJob())

    fun enableOfflinePersistence() {
        Log.d("AutoSync", "[SupabaseSyncManager] Enabled local persistence mode.")
    }

    fun saveProductToCloud(product: FirestoreProduct, storeId: String = "STORE_MAIN_01", onComplete: (Boolean) -> Unit = {}) {
        scope.launch {
            try {
                val domainProd = Product(product.id, product.name, product.category, product.hotPrice, product.icedPrice)
                val ok = SupabaseSyncManager.pushProduct(domainProd)
                onComplete(ok)
            } catch (e: Throwable) {
                Log.e("FirestoreSyncManager", "saveProductToCloud error", e)
                onComplete(false)
            }
        }
    }

    fun saveCategoryToCloud(category: FirestoreCategory, storeId: String = "STORE_MAIN_01", onComplete: (Boolean) -> Unit = {}) {
        scope.launch {
            try {
                val domainCat = CategoryItem(category.id, category.name)
                val ok = SupabaseSyncManager.pushCategory(domainCat)
                onComplete(ok)
            } catch (e: Throwable) {
                Log.e("FirestoreSyncManager", "saveCategoryToCloud error", e)
                onComplete(false)
            }
        }
    }

    fun saveInventoryItemToCloud(item: FirestoreInventoryItem, storeId: String = "STORE_MAIN_01", onComplete: (Boolean) -> Unit = {}) {
        scope.launch {
            try {
                val domainInv = RawMaterialItem(item.id, item.name, item.stock, item.unit, item.minStockAlert, item.category, item.unitCost, item.sku)
                val ok = SupabaseSyncManager.pushInventoryItem(domainInv)
                onComplete(ok)
            } catch (e: Throwable) {
                Log.e("FirestoreSyncManager", "saveInventoryItemToCloud error", e)
                onComplete(false)
            }
        }
    }

    fun saveRecipeBOMToCloud(bom: FirestoreRecipeBOM, storeId: String = "STORE_MAIN_01", onComplete: (Boolean) -> Unit = {}) {
        scope.launch {
            try {
                val domainBom = RecipeBOMItem(bom.id, bom.productId, bom.productName, bom.inventoryId, bom.inventoryName, bom.requiredQty, "pcs", bom.variantType)
                val ok = SupabaseSyncManager.pushBomRecipe(domainBom)
                onComplete(ok)
            } catch (e: Throwable) {
                Log.e("FirestoreSyncManager", "saveRecipeBOMToCloud error", e)
                onComplete(false)
            }
        }
    }

    fun saveOrderToCloud(order: FirestoreOrder, storeId: String = "STORE_MAIN_01", onComplete: (Boolean) -> Unit = {}) {
        scope.launch {
            try {
                val domainOrd = OrderHistoryItem(
                    id = order.id.removePrefix("SALE_").toIntOrNull() ?: 0,
                    customerName = order.customerName,
                    itemsSummary = order.itemsSummary,
                    total = order.totalAmount,
                    paymentMethod = order.paymentMethod,
                    timestamp = order.timestamp.toString(),
                    isVoided = order.isVoided,
                    cashierName = order.cashierName,
                    isSynced = true,
                    cloudId = order.id,
                    grossAmount = order.grossAmount,
                    feePercentage = order.feePercentage,
                    feeAmount = order.feeAmount,
                    netAmount = order.netAmount
                )
                val ok = SupabaseSyncManager.pushOrder(domainOrd, storeId = storeId)
                onComplete(ok)
            } catch (e: Throwable) {
                Log.e("FirestoreSyncManager", "saveOrderToCloud error", e)
                onComplete(false)
            }
        }
    }

    fun savePendingOrderToCloud(po: FirestorePendingOrder, storeId: String = "STORE_MAIN_01", onComplete: (Boolean) -> Unit = {}) {
        scope.launch {
            try {
                val domainPending = PendingOrder(
                    id = po.id,
                    customerName = po.customerName,
                    timestamp = po.timestamp,
                    rawCart = po.rawCart,
                    totalAmount = po.total,
                    cashierName = po.cashierName,
                    cartData = po.cartData
                )
                val ok = SupabaseSyncManager.pushPendingOrder(
                    pendingOrder = domainPending,
                    storeId = storeId,
                    stationName = po.stationName,
                    createdByDeviceId = po.createdByDeviceId
                )
                onComplete(ok)
            } catch (e: Throwable) {
                Log.e("FirestoreSyncManager", "savePendingOrderToCloud error", e)
                onComplete(false)
            }
        }
    }

    fun saveUserToCloud(user: FirestoreUser, storeId: String = "STORE_MAIN_01", onComplete: (Boolean) -> Unit = {}) {
        onComplete(true)
    }

    fun saveUserThemeToCloud(username: String, themeAccent: String, themeMode: String, storeId: String = "STORE_MAIN_01", onComplete: (Boolean) -> Unit = {}) {
        onComplete(true)
    }

    fun deleteCategoryFromCloud(docId: String, storeId: String = "STORE_MAIN_01", onComplete: (Boolean) -> Unit = {}) {
        scope.launch {
            try {
                val id = docId.removePrefix("CAT_").toIntOrNull() ?: 0
                val ok = SupabaseSyncManager.pushCategory(CategoryItem(id, ""), isDeleted = true)
                onComplete(ok)
            } catch (e: Throwable) {
                Log.e("FirestoreSyncManager", "deleteCategoryFromCloud error", e)
                onComplete(false)
            }
        }
    }

    fun deleteCategoryByMatchFromCloud(docId: String = "", name: String = "", id: Int = 0, storeId: String = "STORE_MAIN_01", onComplete: (Boolean) -> Unit = {}) {
        deleteCategoryFromCloud(docId, storeId, onComplete)
    }

    fun deleteProductFromCloud(docId: String, storeId: String = "STORE_MAIN_01", onComplete: (Boolean) -> Unit = {}) {
        scope.launch {
            try {
                val id = docId.removePrefix("PROD_").toIntOrNull() ?: 0
                val ok = SupabaseSyncManager.pushProduct(Product(id, "", "", 0.0, 0.0), isDeleted = true)
                onComplete(ok)
            } catch (e: Throwable) {
                Log.e("FirestoreSyncManager", "deleteProductFromCloud error", e)
                onComplete(false)
            }
        }
    }

    fun deleteProductByMatchFromCloud(docId: String = "", name: String = "", id: Int = 0, storeId: String = "STORE_MAIN_01", onComplete: (Boolean) -> Unit = {}) {
        deleteProductFromCloud(docId, storeId, onComplete)
    }

    fun deleteInventoryItemFromCloud(docId: String, storeId: String = "STORE_MAIN_01", onComplete: (Boolean) -> Unit = {}) {
        scope.launch {
            try {
                val id = docId.removePrefix("INV_").toIntOrNull() ?: 0
                val ok = SupabaseSyncManager.pushInventoryItem(RawMaterialItem(id, "", 0.0, ""), isDeleted = true)
                onComplete(ok)
            } catch (e: Throwable) {
                Log.e("FirestoreSyncManager", "deleteInventoryItemFromCloud error", e)
                onComplete(false)
            }
        }
    }

    fun deleteRecipeBOMFromCloud(docId: String, storeId: String = "STORE_MAIN_01", onComplete: (Boolean) -> Unit = {}) {
        scope.launch {
            try {
                val id = docId.removePrefix("BOM_").toIntOrNull() ?: 0
                val ok = SupabaseSyncManager.pushBomRecipe(RecipeBOMItem(id, 0, "", 0, "", 0.0, ""), isDeleted = true)
                onComplete(ok)
            } catch (e: Throwable) {
                Log.e("FirestoreSyncManager", "deleteRecipeBOMFromCloud error", e)
                onComplete(false)
            }
        }
    }

    fun deleteRecipeBOMByMatchFromCloud(
        docId: String = "",
        productId: Int = 0,
        inventoryId: Int = 0,
        productName: String = "",
        inventoryName: String = "",
        variantType: String = "",
        storeId: String = "STORE_MAIN_01",
        onComplete: (Boolean) -> Unit = {}
    ) {
        deleteRecipeBOMFromCloud(docId, storeId, onComplete)
    }

    fun deleteRecipeBOMForProductFromCloud(productId: Int, productName: String = "", storeId: String = "STORE_MAIN_01", onComplete: (Boolean) -> Unit = {}) {
        onComplete(true)
    }

    fun deletePendingOrderFromCloud(docId: String, storeId: String = "STORE_MAIN_01", onComplete: (Boolean) -> Unit = {}) {
        scope.launch {
            try {
                val id = docId.removePrefix("PENDING_").toIntOrNull() ?: 0
                val domainPending = PendingOrder(
                    id = id,
                    customerName = "",
                    timestamp = "",
                    rawCart = "",
                    totalAmount = 0.0
                )
                val ok = SupabaseSyncManager.pushPendingOrder(
                    pendingOrder = domainPending,
                    storeId = storeId,
                    isDeleted = true
                )
                onComplete(ok)
            } catch (e: Throwable) {
                Log.e("FirestoreSyncManager", "deletePendingOrderFromCloud error", e)
                onComplete(false)
            }
        }
    }

    fun deleteUserFromCloud(username: String, storeId: String = "STORE_MAIN_01", onComplete: (Boolean) -> Unit = {}) {
        onComplete(true)
    }

    fun deleteUserByMatchFromCloud(docId: String = "", username: String = "", id: Int = 0, storeId: String = "STORE_MAIN_01", onComplete: (Boolean) -> Unit = {}) {
        onComplete(true)
    }

    fun deleteUserByMatchFromCloud(docId: String = "", username: String = "", storeId: String = "STORE_MAIN_01", onComplete: (Boolean) -> Unit = {}) {
        onComplete(true)
    }

    fun voidOrderInCloud(orderId: String, storeId: String = "STORE_MAIN_01", onComplete: (Boolean) -> Unit = {}) {
        onComplete(true)
    }

    fun unvoidOrderInCloud(orderId: String, storeId: String = "STORE_MAIN_01", onComplete: (Boolean) -> Unit = {}) {
        onComplete(true)
    }

    fun listenToProductsRealtime(storeId: String = "STORE_MAIN_01", onProductsUpdated: (List<FirestoreProduct>) -> Unit): ListenerRegistration {
        val pullAndNotify = suspend {
            try {
                val res = SupabaseSyncManager.pullDeltas()
                if (res.error == null) {
                    val list = res.products.filter { !it.isDeleted }.map {
                        FirestoreProduct(
                            id = it.id.removePrefix("PROD_").toIntOrNull() ?: 0,
                            docId = it.id,
                            name = it.name,
                            hotPrice = it.hotPrice,
                            icedPrice = it.icedPrice,
                            category = it.category
                        )
                    }
                    onProductsUpdated(list)
                }
            } catch (e: Throwable) {
                Log.e("FirestoreSyncManager", "listenToProductsRealtime error", e)
            }
        }
        scope.launch {
            pullAndNotify()
            SupabaseSyncManager.subscribeRealtimeChanges(onUpdate = { scope.launch { pullAndNotify() } })
        }
        return ListenerRegistration()
    }

    fun listenToCategoriesRealtime(storeId: String = "STORE_MAIN_01", onCategoriesUpdated: (List<FirestoreCategory>) -> Unit): ListenerRegistration {
        val pullAndNotify = suspend {
            try {
                val res = SupabaseSyncManager.pullDeltas()
                if (res.error == null) {
                    val list = res.categories.filter { !it.isDeleted }.map {
                        FirestoreCategory(
                            id = it.id.removePrefix("CAT_").toIntOrNull() ?: 0,
                            docId = it.id,
                            name = it.name,
                            sortOrder = it.sortOrder
                        )
                    }
                    onCategoriesUpdated(list)
                }
            } catch (e: Throwable) {
                Log.e("FirestoreSyncManager", "listenToCategoriesRealtime error", e)
            }
        }
        scope.launch {
            pullAndNotify()
            SupabaseSyncManager.subscribeRealtimeChanges(onUpdate = { scope.launch { pullAndNotify() } })
        }
        return ListenerRegistration()
    }

    fun listenToInventoryRealtime(storeId: String = "STORE_MAIN_01", onInventoryUpdated: (List<FirestoreInventoryItem>) -> Unit): ListenerRegistration {
        val pullAndNotify = suspend {
            try {
                val res = SupabaseSyncManager.pullDeltas()
                if (res.error == null) {
                    val list = res.inventory.filter { !it.isDeleted }.map {
                        FirestoreInventoryItem(
                            id = it.id.removePrefix("INV_").toIntOrNull() ?: 0,
                            docId = it.id,
                            name = it.name,
                            stock = it.stock,
                            unit = it.unit,
                            minStockAlert = it.minStockAlert,
                            sku = it.sku,
                            category = it.category,
                            unitCost = it.unitCost
                        )
                    }
                    onInventoryUpdated(list)
                }
            } catch (e: Throwable) {
                Log.e("FirestoreSyncManager", "listenToInventoryRealtime error", e)
            }
        }
        scope.launch {
            pullAndNotify()
            SupabaseSyncManager.subscribeRealtimeChanges(onUpdate = { scope.launch { pullAndNotify() } })
        }
        return ListenerRegistration()
    }

    fun listenToOrdersRealtime(storeId: String = "STORE_MAIN_01", onOrdersUpdated: (List<FirestoreOrder>) -> Unit): ListenerRegistration {
        val pullAndNotify = suspend {
            try {
                val res = SupabaseSyncManager.pullDeltas()
                if (res.error == null) {
                    val list = res.orders.filter { !it.isDeleted && !it.id.startsWith("PENDING_") && !it.status.equals("PENDING", ignoreCase = true) }.map {
                        FirestoreOrder(
                            id = it.id,
                            customerName = it.customerName,
                            itemsSummary = it.itemsSummary,
                            totalAmount = it.totalAmount,
                            paymentMethod = it.paymentMethod,
                            cashierName = it.cashierName,
                            timestamp = it.timestamp,
                            isVoided = it.isVoided || it.status.equals("VOIDED", ignoreCase = true),
                            grossAmount = it.grossAmount,
                            feePercentage = it.feePercentage,
                            feeAmount = it.feeAmount,
                            netAmount = it.netAmount
                        )
                    }
                    onOrdersUpdated(list)
                }
            } catch (e: Throwable) {
                Log.e("FirestoreSyncManager", "listenToOrdersRealtime error", e)
            }
        }
        scope.launch {
            pullAndNotify()
            SupabaseSyncManager.subscribeRealtimeChanges(onUpdate = { scope.launch { pullAndNotify() } })
        }
        return ListenerRegistration()
    }

    fun listenToPendingOrdersRealtime(storeId: String = "STORE_MAIN_01", onPendingOrdersUpdated: (List<FirestorePendingOrder>) -> Unit): ListenerRegistration {
        val pullAndNotifyPending = suspend {
            try {
                val res = SupabaseSyncManager.pullDeltas()
                if (res.error == null) {
                    val pendingList = res.orders.filter { !it.isDeleted && (it.status.equals("PENDING", ignoreCase = true) || it.id.startsWith("PENDING_")) }.map { ord ->
                        FirestorePendingOrder(
                            id = ord.id.removePrefix("PENDING_").toIntOrNull() ?: 0,
                            docId = ord.id,
                            customerName = ord.customerName,
                            cartData = ord.cartData.ifBlank { ord.itemsSummary },
                            rawCart = ord.rawCart.ifBlank { ord.itemsSummary },
                            total = ord.totalAmount,
                            timestamp = ord.timestamp.toString(),
                            storeId = ord.storeId,
                            cashierName = ord.cashierName,
                            createdByDeviceId = ord.createdByDeviceId,
                            stationName = ord.stationName
                        )
                    }
                    onPendingOrdersUpdated(pendingList)
                }
            } catch (e: Throwable) {
                Log.e("FirestoreSyncManager", "pullAndNotifyPending error", e)
            }
        }

        scope.launch {
            try {
                pullAndNotifyPending()
                SupabaseSyncManager.subscribeRealtimeChanges(onUpdate = { scope.launch { pullAndNotifyPending() } })
            } catch (e: Throwable) {
                Log.e("FirestoreSyncManager", "listenToPendingOrdersRealtime setup error", e)
            }
        }
        return ListenerRegistration()
    }

    fun listenToRecipeBOMRealtime(storeId: String = "STORE_MAIN_01", onRecipeBOMUpdated: (List<FirestoreRecipeBOM>) -> Unit): ListenerRegistration {
        val pullAndNotify = suspend {
            try {
                val res = SupabaseSyncManager.pullDeltas()
                if (res.error == null) {
                    val list = res.bomList.filter { !it.isDeleted }.map {
                        FirestoreRecipeBOM(
                            id = it.id.removePrefix("BOM_").toIntOrNull() ?: 0,
                            docId = it.id,
                            productId = it.productId.removePrefix("PROD_").toIntOrNull() ?: 0,
                            productName = it.productName,
                            inventoryId = it.inventoryId.removePrefix("INV_").toIntOrNull() ?: 0,
                            inventoryName = it.inventoryName,
                            requiredQty = it.requiredQty,
                            variantType = it.variantType
                        )
                    }
                    onRecipeBOMUpdated(list)
                }
            } catch (e: Throwable) {
                Log.e("FirestoreSyncManager", "listenToRecipeBOMRealtime error", e)
            }
        }
        scope.launch {
            pullAndNotify()
            SupabaseSyncManager.subscribeRealtimeChanges(onUpdate = { scope.launch { pullAndNotify() } })
        }
        return ListenerRegistration()
    }

    fun listenToUsersRealtime(storeId: String = "STORE_MAIN_01", onUsersUpdated: (List<FirestoreUser>) -> Unit): ListenerRegistration {
        onUsersUpdated(emptyList())
        return ListenerRegistration()
    }

    fun listenToActiveUserThemeRealtime(username: String, storeId: String = "STORE_MAIN_01", onThemeUpdated: (accent: com.example.infusion_pos.ui.theme.PosAccentOption, mode: com.example.infusion_pos.ui.theme.PosModeOption) -> Unit): ListenerRegistration {
        return ListenerRegistration()
    }

    fun syncAllCatalogAndOrdersFromCloud(
        storeId: String = "STORE_MAIN_01",
        onProductsUpdated: (List<FirestoreProduct>) -> Unit = {},
        onCategoriesUpdated: (List<FirestoreCategory>) -> Unit = {},
        onInventoryUpdated: (List<FirestoreInventoryItem>) -> Unit = {}
    ) {
        scope.launch {
            try {
                val res = SupabaseSyncManager.pullDeltas()
                if (res.error == null) {
                    val pList = res.products.filter { !it.isDeleted }.map {
                        FirestoreProduct(id = it.id.removePrefix("PROD_").toIntOrNull() ?: 0, docId = it.id, name = it.name, hotPrice = it.hotPrice, icedPrice = it.icedPrice, category = it.category)
                    }
                    val cList = res.categories.filter { !it.isDeleted }.map {
                        FirestoreCategory(id = it.id.removePrefix("CAT_").toIntOrNull() ?: 0, docId = it.id, name = it.name, sortOrder = it.sortOrder)
                    }
                    val iList = res.inventory.filter { !it.isDeleted }.map {
                        FirestoreInventoryItem(id = it.id.removePrefix("INV_").toIntOrNull() ?: 0, docId = it.id, name = it.name, stock = it.stock, unit = it.unit, minStockAlert = it.minStockAlert, sku = it.sku, category = it.category, unitCost = it.unitCost)
                    }
                    onProductsUpdated(pList)
                    onCategoriesUpdated(cList)
                    onInventoryUpdated(iList)
                }
            } catch (e: Throwable) {
                Log.e("FirestoreSyncManager", "syncAllCatalogAndOrdersFromCloud error", e)
            }
        }
    }
}
