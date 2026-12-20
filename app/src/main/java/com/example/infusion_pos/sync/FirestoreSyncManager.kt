package com.example.infusion_pos.sync

import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreSettings
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.PersistentCacheSettings
import java.util.Locale

// ==========================================
// FIRESTORE DTO DATA MODELS (with default constructors for .toObject())
// ==========================================

@IgnoreExtraProperties
data class FirestoreProduct(
    var id: Int = 0,
    var docId: String = "",
    var name: String = "",
    var hotPrice: Double = 0.0,
    var icedPrice: Double = 0.0,
    var category: String = "Classic Coffee",
    var storeId: String = "STORE_MAIN_01",
    var updatedAt: Long = System.currentTimeMillis(),
)

@IgnoreExtraProperties
data class FirestoreCategory(
    var id: Int = 0,
    var docId: String = "",
    var name: String = "",
    var sortOrder: Int = 0,
    var storeId: String = "STORE_MAIN_01"
)

@IgnoreExtraProperties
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

@IgnoreExtraProperties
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

@IgnoreExtraProperties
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

@IgnoreExtraProperties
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

@IgnoreExtraProperties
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

// ==========================================
// REAL-TIME FIRESTORE SYNC MANAGER
// ==========================================

object FirestoreSyncManager {

    private var isPersistenceConfigured = false

    /**
     * 1. Enables Firestore Offline Persistence so POS terminal handles internet drops gracefully.
     */
    fun enableOfflinePersistence() {
        if (isPersistenceConfigured) return
        try {
            val firestore = FirebaseFirestore.getInstance()
            val settings = FirebaseFirestoreSettings.Builder()
                .setLocalCacheSettings(
                    PersistentCacheSettings.newBuilder()
                        .setSizeBytes(FirebaseFirestoreSettings.CACHE_SIZE_UNLIMITED)
                        .build()
                )
                .build()
            firestore.firestoreSettings = settings
            isPersistenceConfigured = true
            Log.d("AutoSync", "[FirestoreSyncManager] Enabled Firestore offline cache persistence.")
        } catch (_: Throwable) {
            isPersistenceConfigured = true
        }
    }

    // ==========================================
    // REAL-TIME SNAPSHOT LISTENERS (PUSH UPDATES INSTANTLY TO ALL DEVICES)
    // ==========================================

    /**
     * Replaces one-time .get() queries with real-time addSnapshotListener for Products.
     */
    fun listenToProductsRealtime(
        storeId: String = "STORE_MAIN_01",
        onProductsUpdated: (List<FirestoreProduct>) -> Unit
    ): ListenerRegistration {
        enableOfflinePersistence()
        val validStoreId = sanitizeStoreId(storeId)
        val firestore = FirebaseFirestore.getInstance()

        Log.d("AutoSync", "[EventListener] Subscribing real-time listener for products (Store: $validStoreId)")
        return firestore.collection("stores")
            .document(validStoreId)
            .collection("products")
            .addSnapshotListener { snapshots, error ->
                if (error != null) {
                    Log.e("AutoSync", "[EventListener] Error listening to products realtime", error)
                    return@addSnapshotListener
                }
                if (snapshots == null) return@addSnapshotListener

                Log.d("AutoSync", "[EventListener] Products snapshot received: ${snapshots.documents.size} items.")
                val bestByKey = linkedMapOf<String, FirestoreProduct>()
                val parsedItems = mutableListOf<FirestoreProduct>()
                for (doc in snapshots.documents) {
                    try {
                        var item = doc.toObject(FirestoreProduct::class.java)
                        val nameFromDoc = (doc.getString("name")
                            ?: doc.getString("product_name")
                            ?: doc.getString("productName")
                            ?: doc.getString("title")
                            ?: "").trim()

                        val categoryFromDoc = (doc.getString("category")
                            ?: doc.getString("category_name")
                            ?: doc.getString("categoryName")
                            ?: doc.getString("cat")
                            ?: "Classic Coffee").trim()

                        val hotPriceFromDoc = doc.getDouble("hotPrice")
                            ?: doc.getDouble("hot_price")
                            ?: doc.getDouble("priceHot")
                            ?: doc.getDouble("price_hot")
                            ?: doc.getDouble("price")
                            ?: doc.getDouble("unitPrice")
                            ?: 0.0

                        val icedPriceFromDoc = doc.getDouble("icedPrice")
                            ?: doc.getDouble("iced_price")
                            ?: doc.getDouble("priceIced")
                            ?: doc.getDouble("price_iced")
                            ?: doc.getDouble("price")
                            ?: 0.0

                        if (item == null) {
                            if (nameFromDoc.isBlank()) continue
                            item = FirestoreProduct(
                                id = doc.id.removePrefix("PROD_").toIntOrNull() ?: 0,
                                docId = doc.id,
                                name = nameFromDoc,
                                hotPrice = hotPriceFromDoc,
                                icedPrice = icedPriceFromDoc,
                                category = categoryFromDoc.ifBlank { "Classic Coffee" },
                                storeId = validStoreId
                            )
                        } else {
                            if (item.name.isBlank() && nameFromDoc.isNotBlank()) item.name = nameFromDoc
                            if (item.category.isBlank() && categoryFromDoc.isNotBlank()) item.category = categoryFromDoc
                            if (item.hotPrice == 0.0 && hotPriceFromDoc > 0.0) item.hotPrice = hotPriceFromDoc
                            if (item.icedPrice == 0.0 && icedPriceFromDoc > 0.0) item.icedPrice = icedPriceFromDoc
                        }

                        item.name = item.name.trim()
                        if (item.name.isBlank() || (item.name.startsWith("PROD_") && !item.name.contains(" ")) || (item.name.startsWith("CAT_") && !item.name.contains(" "))) continue
                        item.docId = doc.id
                        if (item.id <= 0) {
                            item.id = doc.id.removePrefix("PROD_").toIntOrNull()
                                ?: (kotlin.math.abs(item.name.lowercase(Locale.US).hashCode()) % 1000000 + 1)
                        }
                        parsedItems.add(item)

                        val key = item.name.lowercase(Locale.US)
                        val existing = bestByKey[key]
                        if (existing == null) {
                            bestByKey[key] = item
                        } else {
                            val isCanonical = item.docId == "PROD_${item.id}"
                            val existingCanonical = existing.docId == "PROD_${existing.id}"
                            val replace = when {
                                item.updatedAt != existing.updatedAt -> item.updatedAt > existing.updatedAt
                                isCanonical && !existingCanonical -> true
                                !isCanonical && existingCanonical -> false
                                else -> item.id < existing.id
                            }
                            if (replace) {
                                bestByKey[key] = item
                            }
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }

                val list = bestByKey.values.sortedBy { it.name }.toMutableList()
                onProductsUpdated(list)
            }
    }

    /**
     * Replaces one-time .get() queries with real-time addSnapshotListener for Categories.
     */
    fun listenToCategoriesRealtime(
        storeId: String = "STORE_MAIN_01",
        onCategoriesUpdated: (List<FirestoreCategory>) -> Unit
    ): ListenerRegistration {
        enableOfflinePersistence()
        val validStoreId = sanitizeStoreId(storeId)
        val firestore = FirebaseFirestore.getInstance()

        Log.d("AutoSync", "[EventListener] Subscribing real-time listener for categories (Store: $validStoreId)")
        return firestore.collection("stores")
            .document(validStoreId)
            .collection("categories")
            .addSnapshotListener { snapshots, error ->
                if (error != null) {
                    Log.e("AutoSync", "[EventListener] Error listening to categories realtime", error)
                    return@addSnapshotListener
                }
                if (snapshots == null) return@addSnapshotListener

                Log.d("AutoSync", "[EventListener] Categories snapshot received: ${snapshots.documents.size} items.")
                val list = mutableListOf<FirestoreCategory>()
                for (doc in snapshots.documents) {
                    try {
                        var item = doc.toObject(FirestoreCategory::class.java)
                        val nameFromDoc = (doc.getString("name")
                            ?: doc.getString("category_name")
                            ?: doc.getString("categoryName")
                            ?: "").trim()
                        val sortOrderFromDoc = doc.getLong("sortOrder")?.toInt()
                            ?: doc.getLong("sort_order")?.toInt()
                            ?: doc.getLong("order")?.toInt()
                            ?: 0

                        if (item == null) {
                            if (nameFromDoc.isBlank()) continue
                            item = FirestoreCategory(
                                id = doc.id.removePrefix("CAT_").toIntOrNull() ?: 0,
                                docId = doc.id,
                                name = nameFromDoc,
                                sortOrder = sortOrderFromDoc,
                                storeId = validStoreId
                            )
                        } else {
                            if (item.name.isBlank() && nameFromDoc.isNotBlank()) item.name = nameFromDoc
                            if (item.sortOrder == 0 && sortOrderFromDoc > 0) item.sortOrder = sortOrderFromDoc
                        }

                        if (item.name.isBlank() || item.name.startsWith("CAT_") || item.name.startsWith("PROD_")) continue
                        if (item.docId.isBlank()) item.docId = doc.id
                        if (item.id <= 0) {
                            item.id = item.docId.removePrefix("CAT_").toIntOrNull()
                                ?: (kotlin.math.abs(item.name.hashCode()) % 1000000 + 1)
                        }
                        list.add(item)
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
                list.sortBy { it.sortOrder }
                onCategoriesUpdated(list)
            }
    }

    /**
     * Replaces one-time .get() queries with real-time addSnapshotListener for Inventory Items.
     */
    fun listenToInventoryRealtime(
        storeId: String = "STORE_MAIN_01",
        onInventoryUpdated: (List<FirestoreInventoryItem>) -> Unit
    ): ListenerRegistration {
        enableOfflinePersistence()
        val validStoreId = sanitizeStoreId(storeId)
        val firestore = FirebaseFirestore.getInstance()

        Log.d("AutoSync", "[EventListener] Subscribing real-time listener for inventory (Store: $validStoreId)")
        return firestore.collection("stores")
            .document(validStoreId)
            .collection("inventory")
            .addSnapshotListener { snapshots, error ->
                if (error != null) {
                    Log.e("AutoSync", "[EventListener] Error listening to inventory realtime", error)
                    return@addSnapshotListener
                }
                if (snapshots == null) return@addSnapshotListener

                Log.d("AutoSync", "[EventListener] Inventory snapshot received: ${snapshots.documents.size} items.")
                val list = mutableListOf<FirestoreInventoryItem>()
                for (doc in snapshots.documents) {
                    try {
                        var item = doc.toObject(FirestoreInventoryItem::class.java)
                        val nameFromDoc = (doc.getString("name")
                            ?: doc.getString("inventory_name")
                            ?: doc.getString("material_name")
                            ?: "").trim()
                        val stockFromDoc = doc.getDouble("stock")
                            ?: doc.getDouble("stock_quantity")
                            ?: doc.getDouble("quantity")
                            ?: 0.0

                        if (item == null) {
                            if (nameFromDoc.isBlank()) continue
                            item = FirestoreInventoryItem(
                                id = doc.id.removePrefix("INV_").toIntOrNull() ?: 0,
                                docId = doc.id,
                                name = nameFromDoc,
                                stock = stockFromDoc,
                                storeId = validStoreId
                            )
                        } else {
                            if (item.name.isBlank() && nameFromDoc.isNotBlank()) item.name = nameFromDoc
                            if (item.stock == 0.0 && stockFromDoc > 0.0) item.stock = stockFromDoc
                        }

                        if (item.docId.isBlank()) item.docId = doc.id
                        list.add(item)
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
                list.sortBy { it.name }
                onInventoryUpdated(list)
            }
    }

    /**
     * Replaces one-time .get() queries with real-time addSnapshotListener for Orders / Transactions (Limited to recent 50 sales to minimize quota usage).
     */
    fun listenToOrdersRealtime(
        storeId: String = "STORE_MAIN_01",
        onOrdersUpdated: (List<FirestoreOrder>) -> Unit
    ): ListenerRegistration {
        enableOfflinePersistence()
        val validStoreId = sanitizeStoreId(storeId)
        val firestore = FirebaseFirestore.getInstance()

        Log.d("AutoSync", "[EventListener] Subscribing real-time listener for orders/transactions (Store: $validStoreId)")
        return firestore.collection("stores")
            .document(validStoreId)
            .collection("transactions")
            .limit(50)
            .addSnapshotListener { snapshots, error ->
                if (error != null) {
                    Log.e("AutoSync", "[EventListener] Error listening to orders realtime", error)
                    return@addSnapshotListener
                }
                if (snapshots == null) return@addSnapshotListener

                Log.d("AutoSync", "[EventListener] Orders snapshot received: ${snapshots.documents.size} items.")
                val list = mutableListOf<FirestoreOrder>()
                for (doc in snapshots.documents) {
                    try {
                        var item: FirestoreOrder? = null
                        try {
                            item = doc.toObject(FirestoreOrder::class.java)
                        } catch (e: Exception) {
                            Log.w("AutoSync", "Direct toObject failed for order ${doc.id}: ${e.message}")
                        }

                        val idFromDoc = doc.getString("id") ?: doc.id
                        val customerFromDoc = doc.getString("customerName") ?: doc.getString("customer_name") ?: "Walk-in Customer"
                        val summaryFromDoc = doc.getString("itemsSummary") ?: doc.getString("items_summary") ?: ""
                        val totalFromDoc = doc.getDouble("totalAmount") ?: doc.getDouble("total_amount") ?: doc.getDouble("total") ?: 0.0
                        val paymentFromDoc = doc.getString("paymentMethod") ?: doc.getString("payment_method") ?: "Cash"
                        val cashierFromDoc = doc.getString("cashierName") ?: doc.getString("cashier_name") ?: "Admin"
                        val timestampFromDoc = doc.getLong("timestamp") ?: doc.getString("timestamp")?.toLongOrNull() ?: System.currentTimeMillis()
                        val isVoidedFromDoc = doc.getBoolean("isVoided") ?: doc.getBoolean("is_voided") ?: false
                        val grossFromDoc = doc.getDouble("grossAmount") ?: doc.getDouble("gross_amount") ?: totalFromDoc
                        val feePctFromDoc = doc.getDouble("feePercentage") ?: doc.getDouble("fee_percentage") ?: 0.0
                        val feeAmtFromDoc = doc.getDouble("feeAmount") ?: doc.getDouble("fee_amount") ?: 0.0
                        val netFromDoc = doc.getDouble("netAmount") ?: doc.getDouble("net_amount") ?: (grossFromDoc - feeAmtFromDoc)

                        if (item == null) {
                            item = FirestoreOrder(
                                id = idFromDoc,
                                customerName = customerFromDoc,
                                itemsSummary = summaryFromDoc,
                                totalAmount = totalFromDoc,
                                paymentMethod = paymentFromDoc,
                                cashierName = cashierFromDoc,
                                timestamp = timestampFromDoc,
                                isVoided = isVoidedFromDoc,
                                storeId = validStoreId,
                                grossAmount = grossFromDoc,
                                feePercentage = feePctFromDoc,
                                feeAmount = feeAmtFromDoc,
                                netAmount = netFromDoc
                            )
                        } else {
                            if (item.id.isBlank()) item.id = idFromDoc
                            if (item.customerName.isBlank()) item.customerName = customerFromDoc
                            if (item.itemsSummary.isBlank()) item.itemsSummary = summaryFromDoc
                            if (item.totalAmount == 0.0 && totalFromDoc > 0.0) item.totalAmount = totalFromDoc
                            if (item.grossAmount == 0.0) item.grossAmount = if (grossFromDoc > 0) grossFromDoc else item.totalAmount
                        }
                        if (item.id.isBlank()) item.id = doc.id
                        list.add(item)
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
                list.sortByDescending { it.timestamp }
                onOrdersUpdated(list)
            }
    }

    /**
     * Replaces one-time .get() queries with real-time addSnapshotListener for Pending / Open Orders.
     */
    fun listenToPendingOrdersRealtime(
        storeId: String = "STORE_MAIN_01",
        onPendingOrdersUpdated: (List<FirestorePendingOrder>) -> Unit
    ): ListenerRegistration {
        enableOfflinePersistence()
        val validStoreId = sanitizeStoreId(storeId)
        val firestore = FirebaseFirestore.getInstance()

        Log.d("AutoSync", "[EventListener] Subscribing real-time listener for pending orders (Store: $validStoreId)")
        return firestore.collection("stores")
            .document(validStoreId)
            .collection("pending_orders")
            .addSnapshotListener { snapshots, error ->
                if (error != null) {
                    Log.e("AutoSync", "[EventListener] Error listening to pending orders realtime", error)
                    return@addSnapshotListener
                }
                if (snapshots == null) return@addSnapshotListener

                Log.d("AutoSync", "[EventListener] Pending orders snapshot received: ${snapshots.documents.size} items.")
                val list = mutableListOf<FirestorePendingOrder>()
                for (doc in snapshots.documents) {
                    try {
                        var item: FirestorePendingOrder? = null
                        try {
                            item = doc.toObject(FirestorePendingOrder::class.java)
                        } catch (e: Exception) {
                            Log.w("AutoSync", "Direct toObject failed for pending order ${doc.id}: ${e.message}")
                        }

                        val idFromDoc = doc.getLong("id")?.toInt()
                            ?: doc.getString("id")?.removePrefix("PENDING_")?.toIntOrNull()
                            ?: doc.id.removePrefix("PENDING_").toIntOrNull()
                            ?: (kotlin.math.abs(doc.id.hashCode()) % 1000000 + 1)

                        val customerFromDoc = (doc.getString("customerName")
                            ?: doc.getString("customer_name")
                            ?: doc.getString("customer")
                            ?: "Walk-in Customer").trim()

                        val cartDataFromDoc = doc.getString("cartData")
                            ?: doc.getString("cart_data")
                            ?: doc.getString("cart")
                            ?: ""

                        val rawCartFromDoc = doc.getString("rawCart")
                            ?: doc.getString("raw_cart")
                            ?: ""

                        val totalFromDoc = doc.getDouble("total")
                            ?: doc.getDouble("totalAmount")
                            ?: doc.getDouble("total_amount")
                            ?: doc.getLong("total")?.toDouble()
                            ?: 0.0

                        val timestampFromDoc = doc.getString("timestamp")
                            ?: doc.getLong("timestamp")?.toString()
                            ?: ""

                        val cashierFromDoc = doc.getString("cashierName")
                            ?: doc.getString("cashier_name")
                            ?: doc.getString("cashier")
                            ?: "Admin"

                        val createdByDeviceFromDoc = doc.getString("createdByDeviceId")
                            ?: doc.getString("created_by_device_id")
                            ?: doc.getString("deviceId")
                            ?: ""

                        val stationFromDoc = doc.getString("stationName")
                            ?: doc.getString("station_name")
                            ?: doc.getString("station")
                            ?: ""

                        val storeFromDoc = doc.getString("storeId")
                            ?: doc.getString("store_id")
                            ?: validStoreId

                        if (item == null) {
                            item = FirestorePendingOrder(
                                id = idFromDoc,
                                docId = doc.id,
                                customerName = customerFromDoc,
                                cartData = cartDataFromDoc,
                                rawCart = rawCartFromDoc,
                                total = totalFromDoc,
                                timestamp = timestampFromDoc,
                                storeId = storeFromDoc,
                                cashierName = cashierFromDoc,
                                createdByDeviceId = createdByDeviceFromDoc,
                                stationName = stationFromDoc
                            )
                        } else {
                            if (item.id <= 0) item.id = idFromDoc
                            if (item.docId.isBlank()) item.docId = doc.id
                            if (item.customerName.isBlank() && customerFromDoc.isNotBlank()) item.customerName = customerFromDoc
                            if (item.cartData.isBlank() && cartDataFromDoc.isNotBlank()) item.cartData = cartDataFromDoc
                            if (item.rawCart.isBlank() && rawCartFromDoc.isNotBlank()) item.rawCart = rawCartFromDoc
                            if (item.total == 0.0 && totalFromDoc > 0.0) item.total = totalFromDoc
                            if (item.cashierName.isBlank() && cashierFromDoc.isNotBlank()) item.cashierName = cashierFromDoc
                            if (item.createdByDeviceId.isBlank() && createdByDeviceFromDoc.isNotBlank()) item.createdByDeviceId = createdByDeviceFromDoc
                            if (item.stationName.isBlank() && stationFromDoc.isNotBlank()) item.stationName = stationFromDoc
                        }
                        if (item.id > 0) {
                            list.add(item)
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
                list.sortByDescending { it.id }
                onPendingOrdersUpdated(list)
            }
    }

    /**
     * Replaces one-time .get() queries with real-time addSnapshotListener for Recipe & Packaging BOM Mappings.
     */
    fun listenToRecipeBOMRealtime(
        storeId: String = "STORE_MAIN_01",
        onRecipeBOMUpdated: (List<FirestoreRecipeBOM>) -> Unit
    ): ListenerRegistration {
        enableOfflinePersistence()
        val validStoreId = sanitizeStoreId(storeId)
        val firestore = FirebaseFirestore.getInstance()

        Log.d("AutoSync", "[EventListener] Subscribing real-time listener for recipe BOM (Store: $validStoreId)")
        return firestore.collection("stores")
            .document(validStoreId)
            .collection("recipe_bom")
            .addSnapshotListener { snapshots, error ->
                if (error != null) {
                    Log.e("AutoSync", "[EventListener] Error listening to recipe BOM realtime", error)
                    return@addSnapshotListener
                }
                if (snapshots == null) return@addSnapshotListener

                Log.d("AutoSync", "[EventListener] Recipe BOM snapshot received: ${snapshots.documents.size} items.")
                val list = mutableListOf<FirestoreRecipeBOM>()
                for (doc in snapshots.documents) {
                    try {
                        val item = doc.toObject(FirestoreRecipeBOM::class.java)
                        if (item != null) {
                            if (item.docId.isBlank()) item.docId = doc.id
                            list.add(item)
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
                onRecipeBOMUpdated(list)
            }
    }

    // ==========================================
    // ON-DEMAND STATIC DATA FETCHERS (PREVENTS QUOTA EXHAUSTION)
    // ==========================================

    fun fetchStaticDataOnceFromCloud(
        storeId: String = "STORE_MAIN_01",
        onProductsUpdated: (List<FirestoreProduct>) -> Unit = {},
        onCategoriesUpdated: (List<FirestoreCategory>) -> Unit = {},
        onInventoryUpdated: (List<FirestoreInventoryItem>) -> Unit = {}
    ) {
        enableOfflinePersistence()
        val validStoreId = sanitizeStoreId(storeId)
        val firestore = FirebaseFirestore.getInstance()

        firestore.collection("stores").document(validStoreId).collection("products").get()
            .addOnSuccessListener { snapshots ->
                if (snapshots == null) return@addOnSuccessListener
                val bestByKey = linkedMapOf<String, FirestoreProduct>()
                for (doc in snapshots.documents) {
                    try {
                        var item = doc.toObject(FirestoreProduct::class.java)
                        val nameFromDoc = (doc.getString("name") ?: doc.getString("product_name") ?: "").trim()
                        val categoryFromDoc = (doc.getString("category") ?: doc.getString("category_name") ?: "Classic Coffee").trim()
                        val hotPriceFromDoc = doc.getDouble("hotPrice") ?: doc.getDouble("hot_price") ?: 0.0
                        val icedPriceFromDoc = doc.getDouble("icedPrice") ?: doc.getDouble("iced_price") ?: 0.0

                        if (item == null) {
                            if (nameFromDoc.isBlank()) continue
                            item = FirestoreProduct(
                                id = doc.id.removePrefix("PROD_").toIntOrNull() ?: 0,
                                docId = doc.id,
                                name = nameFromDoc,
                                hotPrice = hotPriceFromDoc,
                                icedPrice = icedPriceFromDoc,
                                category = categoryFromDoc.ifBlank { "Classic Coffee" },
                                storeId = validStoreId
                            )
                        } else {
                            if (item.name.isBlank() && nameFromDoc.isNotBlank()) item.name = nameFromDoc
                            if (item.category.isBlank() && categoryFromDoc.isNotBlank()) item.category = categoryFromDoc
                            if (item.hotPrice == 0.0 && hotPriceFromDoc > 0.0) item.hotPrice = hotPriceFromDoc
                            if (item.icedPrice == 0.0 && icedPriceFromDoc > 0.0) item.icedPrice = icedPriceFromDoc
                        }

                        if (item.name.isBlank() || item.name.startsWith("PROD_")) continue
                        item.docId = doc.id
                        if (item.id <= 0) {
                            item.id = doc.id.removePrefix("PROD_").toIntOrNull() ?: (kotlin.math.abs(item.name.lowercase(Locale.US).hashCode()) % 1000000 + 1)
                        }
                        bestByKey[item.name.lowercase(Locale.US)] = item
                    } catch (_: Exception) {}
                }
                onProductsUpdated(bestByKey.values.sortedBy { it.name })
            }

        firestore.collection("stores").document(validStoreId).collection("categories").get()
            .addOnSuccessListener { snapshots ->
                if (snapshots == null) return@addOnSuccessListener
                val list = mutableListOf<FirestoreCategory>()
                for (doc in snapshots.documents) {
                    try {
                        var item = doc.toObject(FirestoreCategory::class.java)
                        val nameFromDoc = (doc.getString("name") ?: doc.getString("category_name") ?: "").trim()
                        val sortOrderFromDoc = doc.getLong("sortOrder")?.toInt() ?: doc.getLong("sort_order")?.toInt() ?: 0

                        if (item == null) {
                            if (nameFromDoc.isBlank()) continue
                            item = FirestoreCategory(
                                id = doc.id.removePrefix("CAT_").toIntOrNull() ?: 0,
                                docId = doc.id,
                                name = nameFromDoc,
                                sortOrder = sortOrderFromDoc,
                                storeId = validStoreId
                            )
                        }
                        if (item.name.isBlank() || item.name.startsWith("CAT_")) continue
                        item.docId = doc.id
                        list.add(item)
                    } catch (_: Exception) {}
                }
                onCategoriesUpdated(list.sortedBy { it.sortOrder })
            }

        firestore.collection("stores").document(validStoreId).collection("inventory").get()
            .addOnSuccessListener { snapshots ->
                if (snapshots == null) return@addOnSuccessListener
                val list = mutableListOf<FirestoreInventoryItem>()
                for (doc in snapshots.documents) {
                    try {
                        var item = doc.toObject(FirestoreInventoryItem::class.java)
                        val nameFromDoc = (doc.getString("name") ?: doc.getString("inventory_name") ?: "").trim()
                        val stockFromDoc = doc.getDouble("stock") ?: doc.getDouble("stock_quantity") ?: 0.0

                        if (item == null) {
                            if (nameFromDoc.isBlank()) continue
                            item = FirestoreInventoryItem(
                                id = doc.id.removePrefix("INV_").toIntOrNull() ?: 0,
                                docId = doc.id,
                                name = nameFromDoc,
                                stock = stockFromDoc,
                                storeId = validStoreId
                            )
                        }
                        if (item.name.isBlank()) continue
                        item.docId = doc.id
                        list.add(item)
                    } catch (_: Exception) {}
                }
                onInventoryUpdated(list.sortedBy { it.name })
            }
    }

    // ==========================================
    // SANITIZATION & SECURITY HELPERS
    // ==========================================

    private fun sanitizeStoreId(storeId: String): String {
        val clean = storeId.trim().uppercase(Locale.US)
        return if (clean.isBlank() || clean.contains("/") || clean.contains("..")) {
            "STORE_MAIN_01"
        } else {
            clean
        }
    }

    private fun sanitizeDocId(docId: String, fallbackPrefix: String, id: Any): String {
        val clean = docId.trim()
        return if (clean.isBlank() || clean.contains("/") || clean.contains("..")) {
            "${fallbackPrefix}_${id}"
        } else {
            clean
        }
    }

    // ==========================================
    // SAVE / SYNC WRITERS (PUSHES CHANGES IMMEDIATELY)
    // ==========================================

    fun saveProductToCloud(product: FirestoreProduct, storeId: String = "STORE_MAIN_01") {
        enableOfflinePersistence()
        val validStoreId = sanitizeStoreId(storeId)
        val docRef = sanitizeDocId(product.docId, "PROD", product.id)
        product.storeId = validStoreId

        val payload = hashMapOf<String, Any?>(
            "id" to product.id,
            "docId" to docRef,
            "doc_id" to docRef,
            "name" to product.name,
            "product_name" to product.name,
            "hotPrice" to product.hotPrice,
            "hot_price" to product.hotPrice,
            "icedPrice" to product.icedPrice,
            "iced_price" to product.icedPrice,
            "category" to product.category,
            "category_name" to product.category,
            "storeId" to validStoreId,
            "store_id" to validStoreId,
            "updatedAt" to System.currentTimeMillis()
        )

        Log.d("AutoSync", "[Writer] Auto-saving product '$docRef' ('${product.name}') to Cloud Store $validStoreId...")
        FirebaseFirestore.getInstance().collection("stores")
            .document(validStoreId)
            .collection("products")
            .document(docRef)
            .set(payload)
            .addOnSuccessListener { Log.d("AutoSync", "[Writer] Successfully saved product '$docRef'") }
            .addOnFailureListener { e -> Log.e("AutoSync", "[Writer] Failed to save product '$docRef'", e) }
    }

    fun saveCategoryToCloud(category: FirestoreCategory, storeId: String = "STORE_MAIN_01") {
        enableOfflinePersistence()
        val validStoreId = sanitizeStoreId(storeId)
        val docRef = sanitizeDocId(category.docId, "CAT", category.id)
        category.storeId = validStoreId

        val payload = hashMapOf<String, Any?>(
            "id" to category.id,
            "docId" to docRef,
            "doc_id" to docRef,
            "name" to category.name,
            "category_name" to category.name,
            "sortOrder" to category.sortOrder,
            "sort_order" to category.sortOrder,
            "storeId" to validStoreId,
            "store_id" to validStoreId,
            "updatedAt" to System.currentTimeMillis()
        )

        Log.d("AutoSync", "[Writer] Auto-saving category '$docRef' ('${category.name}') to Cloud Store $validStoreId...")
        FirebaseFirestore.getInstance().collection("stores")
            .document(validStoreId)
            .collection("categories")
            .document(docRef)
            .set(payload)
            .addOnSuccessListener { Log.d("AutoSync", "[Writer] Successfully saved category '$docRef'") }
            .addOnFailureListener { e -> Log.e("AutoSync", "[Writer] Failed to save category '$docRef'", e) }
    }

    fun saveInventoryItemToCloud(item: FirestoreInventoryItem, storeId: String = "STORE_MAIN_01") {
        enableOfflinePersistence()
        val validStoreId = sanitizeStoreId(storeId)
        val docRef = sanitizeDocId(item.docId, "INV", item.id)
        item.storeId = validStoreId

        val payload = hashMapOf<String, Any?>(
            "id" to item.id,
            "docId" to docRef,
            "doc_id" to docRef,
            "name" to item.name,
            "inventory_name" to item.name,
            "stock" to item.stock,
            "stock_quantity" to item.stock,
            "unit" to item.unit,
            "minStockAlert" to item.minStockAlert,
            "min_stock_alert" to item.minStockAlert,
            "sku" to item.sku,
            "category" to item.category,
            "unitCost" to item.unitCost,
            "unit_cost" to item.unitCost,
            "storeId" to validStoreId,
            "store_id" to validStoreId,
            "updatedAt" to System.currentTimeMillis()
        )

        Log.d("AutoSync", "[Writer] Auto-saving inventory '$docRef' ('${item.name}') to Cloud Store $validStoreId...")
        FirebaseFirestore.getInstance().collection("stores")
            .document(validStoreId)
            .collection("inventory")
            .document(docRef)
            .set(payload)
            .addOnSuccessListener { Log.d("AutoSync", "[Writer] Successfully saved inventory '$docRef'") }
            .addOnFailureListener { e -> Log.e("AutoSync", "[Writer] Failed to save inventory '$docRef'", e) }
    }

    fun saveOrderToCloud(order: FirestoreOrder, storeId: String = "STORE_MAIN_01") {
        enableOfflinePersistence()
        val validStoreId = sanitizeStoreId(storeId)
        val docRef = sanitizeDocId(order.id, "SALE", System.currentTimeMillis())
        order.storeId = validStoreId

        val payload = hashMapOf<String, Any?>(
            "id" to docRef,
            "customerName" to order.customerName,
            "customer_name" to order.customerName,
            "itemsSummary" to order.itemsSummary,
            "items_summary" to order.itemsSummary,
            "totalAmount" to order.totalAmount,
            "total_amount" to order.totalAmount,
            "total" to order.totalAmount,
            "paymentMethod" to order.paymentMethod,
            "payment_method" to order.paymentMethod,
            "cashierName" to order.cashierName,
            "cashier_name" to order.cashierName,
            "timestamp" to order.timestamp,
            "dateFormatted" to order.dateFormatted,
            "date_formatted" to order.dateFormatted,
            "isVoided" to order.isVoided,
            "is_voided" to order.isVoided,
            "storeId" to validStoreId,
            "store_id" to validStoreId,
            "terminalId" to order.terminalId,
            "terminal_id" to order.terminalId,
            "grossAmount" to order.grossAmount,
            "gross_amount" to order.grossAmount,
            "feePercentage" to order.feePercentage,
            "fee_percentage" to order.feePercentage,
            "feeAmount" to order.feeAmount,
            "fee_amount" to order.feeAmount,
            "netAmount" to order.netAmount,
            "net_amount" to order.netAmount,
            "updatedAt" to System.currentTimeMillis()
        )

        Log.d("AutoSync", "[Writer] Auto-saving transaction '$docRef' (Amount: ₱${order.totalAmount}) to Cloud Store $validStoreId...")
        FirebaseFirestore.getInstance().collection("stores")
            .document(validStoreId)
            .collection("transactions")
            .document(docRef)
            .set(payload)
            .addOnSuccessListener { Log.d("AutoSync", "[Writer] Successfully saved order '$docRef'") }
            .addOnFailureListener { e -> Log.e("AutoSync", "[Writer] Failed to save order '$docRef'", e) }
    }

    fun voidOrderInCloud(docId: String, storeId: String = "STORE_MAIN_01") {
        enableOfflinePersistence()
        val validStoreId = sanitizeStoreId(storeId)
        val validDocId = if (docId.startsWith("SALE_")) docId else "SALE_$docId"
        FirebaseFirestore.getInstance().collection("stores")
            .document(validStoreId)
            .collection("transactions")
            .document(validDocId)
            .update("isVoided", true, "is_voided", true)
            .addOnSuccessListener { Log.d("AutoSync", "[Writer] Successfully voided order '$validDocId'") }
            .addOnFailureListener { e -> Log.e("AutoSync", "[Writer] Failed to void order '$validDocId'", e) }
    }

    fun unvoidOrderInCloud(docId: String, storeId: String = "STORE_MAIN_01") {
        enableOfflinePersistence()
        val validStoreId = sanitizeStoreId(storeId)
        val validDocId = if (docId.startsWith("SALE_")) docId else "SALE_$docId"
        FirebaseFirestore.getInstance().collection("stores")
            .document(validStoreId)
            .collection("transactions")
            .document(validDocId)
            .update("isVoided", false, "is_voided", false)
            .addOnSuccessListener { Log.d("AutoSync", "[Writer] Successfully unvoided order '$validDocId'") }
            .addOnFailureListener { e -> Log.e("AutoSync", "[Writer] Failed to unvoid order '$validDocId'", e) }
    }

    fun savePendingOrderToCloud(pendingOrder: FirestorePendingOrder, storeId: String = "STORE_MAIN_01") {
        enableOfflinePersistence()
        val validStoreId = sanitizeStoreId(storeId)
        val docRef = sanitizeDocId(pendingOrder.docId, "PENDING", pendingOrder.id)
        pendingOrder.storeId = validStoreId

        val payload = hashMapOf<String, Any?>(
            "id" to pendingOrder.id,
            "docId" to docRef,
            "doc_id" to docRef,
            "customerName" to pendingOrder.customerName,
            "customer_name" to pendingOrder.customerName,
            "cartData" to pendingOrder.cartData,
            "cart_data" to pendingOrder.cartData,
            "rawCart" to pendingOrder.rawCart,
            "raw_cart" to pendingOrder.rawCart,
            "total" to pendingOrder.total,
            "totalAmount" to pendingOrder.total,
            "total_amount" to pendingOrder.total,
            "timestamp" to pendingOrder.timestamp,
            "storeId" to validStoreId,
            "store_id" to validStoreId,
            "cashierName" to pendingOrder.cashierName,
            "cashier_name" to pendingOrder.cashierName,
            "createdByDeviceId" to pendingOrder.createdByDeviceId,
            "created_by_device_id" to pendingOrder.createdByDeviceId,
            "stationName" to pendingOrder.stationName,
            "station_name" to pendingOrder.stationName,
            "updatedAt" to System.currentTimeMillis()
        )

        Log.d("AutoSync", "[Writer] Auto-saving pending order '$docRef' to Cloud Store $validStoreId...")
        FirebaseFirestore.getInstance().collection("stores")
            .document(validStoreId)
            .collection("pending_orders")
            .document(docRef)
            .set(payload)
            .addOnSuccessListener { Log.d("AutoSync", "[Writer] Successfully saved pending order '$docRef' to Cloud.") }
            .addOnFailureListener { e -> Log.e("AutoSync", "[Writer] Failed to save pending order '$docRef' to Cloud", e) }
    }

    fun saveRecipeBOMToCloud(bom: FirestoreRecipeBOM, storeId: String = "STORE_MAIN_01") {
        enableOfflinePersistence()
        val validStoreId = sanitizeStoreId(storeId)
        val docRef = sanitizeDocId(bom.docId, "BOM", bom.id)
        bom.storeId = validStoreId
        Log.d("AutoSync", "[Writer] Auto-saving recipe BOM '$docRef' to Cloud Store $validStoreId...")
        FirebaseFirestore.getInstance().collection("stores")
            .document(validStoreId)
            .collection("recipe_bom")
            .document(docRef)
            .set(bom)
            .addOnSuccessListener { Log.d("AutoSync", "[Writer] Successfully saved recipe BOM '$docRef'") }
            .addOnFailureListener { e -> Log.e("AutoSync", "[Writer] Failed to save recipe BOM '$docRef'", e) }
    }

    // ==========================================
    // DELETE WRITERS (PUSHES DELETIONS IMMEDIATELY)
    // ==========================================

    fun deleteProductFromCloud(docId: String, storeId: String = "STORE_MAIN_01") {
        enableOfflinePersistence()
        Log.d("AutoSync", "[Writer] Auto-deleting product '$docId' from Cloud Store $storeId...")
        FirebaseFirestore.getInstance().collection("stores")
            .document(storeId)
            .collection("products")
            .document(docId)
            .delete()
    }

    fun deleteProductByMatchFromCloud(
        docId: String = "",
        id: Int = 0,
        name: String = "",
        storeId: String = "STORE_MAIN_01"
    ) {
        enableOfflinePersistence()
        val firestore = FirebaseFirestore.getInstance()
        val col = firestore.collection("stores").document(storeId).collection("products")

        if (docId.isNotBlank()) {
            col.document(docId).delete()
        }

        col.get()
            .addOnSuccessListener { snapshots ->
                if (snapshots != null) {
                    for (doc in snapshots.documents) {
                        val item = doc.toObject(FirestoreProduct::class.java)
                        val docIdVal = item?.id ?: doc.getLong("id")?.toInt() ?: 0
                        val docName = item?.name ?: doc.getString("name") ?: ""

                        val isIdMatch = (id > 0) && (docIdVal == id)
                        val isNameMatch = name.isNotBlank() && docName.equals(name, ignoreCase = true)

                        if (doc.id == docId || isIdMatch || isNameMatch) {
                            col.document(doc.id).delete()
                            Log.d("AutoSync", "[Writer] Deleted matching product document ${doc.id} ('$docName') from cloud.")
                        }
                    }
                }
            }
            .addOnFailureListener { e ->
                Log.e("AutoSync", "[Writer] Error querying product for deletion", e)
            }
    }

    fun deleteCategoryFromCloud(docId: String, storeId: String = "STORE_MAIN_01") {
        enableOfflinePersistence()
        Log.d("AutoSync", "[Writer] Auto-deleting category '$docId' from Cloud Store $storeId...")
        FirebaseFirestore.getInstance().collection("stores")
            .document(storeId)
            .collection("categories")
            .document(docId)
            .delete()
    }

    fun deleteCategoryByMatchFromCloud(
        docId: String = "",
        id: Int = 0,
        name: String = "",
        storeId: String = "STORE_MAIN_01"
    ) {
        enableOfflinePersistence()
        val firestore = FirebaseFirestore.getInstance()
        val col = firestore.collection("stores").document(storeId).collection("categories")

        if (docId.isNotBlank()) {
            col.document(docId).delete()
        }

        col.get()
            .addOnSuccessListener { snapshots ->
                if (snapshots != null) {
                    for (doc in snapshots.documents) {
                        val item = doc.toObject(FirestoreCategory::class.java)
                        val docIdVal = item?.id ?: doc.getLong("id")?.toInt() ?: 0
                        val docName = item?.name ?: doc.getString("name") ?: ""

                        val isIdMatch = id > 0 && docIdVal == id
                        val isNameMatch = name.isNotBlank() && docName.equals(name, ignoreCase = true)

                        if (doc.id == docId || isIdMatch || isNameMatch) {
                            col.document(doc.id).delete()
                            Log.d("AutoSync", "[Writer] Deleted matching category document ${doc.id} ('$docName') from cloud.")
                        }
                    }
                }
            }
            .addOnFailureListener { e ->
                Log.e("AutoSync", "[Writer] Error querying category for deletion", e)
            }
    }

    fun deleteInventoryItemFromCloud(docId: String, storeId: String = "STORE_MAIN_01") {
        enableOfflinePersistence()
        Log.d("AutoSync", "[Writer] Auto-deleting inventory '$docId' from Cloud Store $storeId...")
        FirebaseFirestore.getInstance().collection("stores")
            .document(storeId)
            .collection("inventory")
            .document(docId)
            .delete()
    }

    fun deleteInventoryItemByMatchFromCloud(
        docId: String = "",
        id: Int = 0,
        name: String = "",
        sku: String = "",
        storeId: String = "STORE_MAIN_01"
    ) {
        enableOfflinePersistence()
        val firestore = FirebaseFirestore.getInstance()
        val col = firestore.collection("stores").document(storeId).collection("inventory")

        if (docId.isNotBlank()) {
            col.document(docId).delete()
        }

        col.get()
            .addOnSuccessListener { snapshots ->
                if (snapshots != null) {
                    for (doc in snapshots.documents) {
                        val item = doc.toObject(FirestoreInventoryItem::class.java)
                        val docIdVal = item?.id ?: doc.getLong("id")?.toInt() ?: 0
                        val docName = item?.name ?: doc.getString("name") ?: ""
                        val docSku = item?.sku ?: doc.getString("sku") ?: ""

                        val isIdMatch = id > 0 && docIdVal == id
                        val isNameMatch = name.isNotBlank() && docName.equals(name, ignoreCase = true)
                        val isSkuMatch = sku.isNotBlank() && docSku.equals(sku, ignoreCase = true)

                        if (doc.id == docId || isIdMatch || isNameMatch || isSkuMatch) {
                            col.document(doc.id).delete()
                            Log.d("AutoSync", "[Writer] Deleted matching inventory document ${doc.id} ('$docName') from cloud.")
                        }
                    }
                }
            }
            .addOnFailureListener { e ->
                Log.e("AutoSync", "[Writer] Error querying inventory for deletion", e)
            }
    }

    fun deletePendingOrderFromCloud(docId: String, storeId: String = "STORE_MAIN_01") {
        enableOfflinePersistence()
        Log.d("AutoSync", "[Writer] Auto-deleting pending order '$docId' from Cloud Store $storeId...")
        FirebaseFirestore.getInstance().collection("stores")
            .document(storeId)
            .collection("pending_orders")
            .document(docId)
            .delete()
    }

    fun deleteRecipeBOMFromCloud(docId: String, storeId: String = "STORE_MAIN_01") {
        enableOfflinePersistence()
        Log.d("AutoSync", "[Writer] Auto-deleting recipe BOM '$docId' from Cloud Store $storeId...")
        FirebaseFirestore.getInstance().collection("stores")
            .document(storeId)
            .collection("recipe_bom")
            .document(docId)
            .delete()
    }

    fun deleteRecipeBOMByMatchFromCloud(
        docId: String,
        productId: Int,
        productName: String = "",
        inventoryId: Int = 0,
        inventoryName: String = "",
        variantType: String = "All",
        storeId: String = "STORE_MAIN_01"
    ) {
        enableOfflinePersistence()
        val firestore = FirebaseFirestore.getInstance()
        val col = firestore.collection("stores").document(storeId).collection("recipe_bom")

        if (docId.isNotBlank()) {
            col.document(docId).delete()
        }

        col.get()
            .addOnSuccessListener { snapshots ->
                if (snapshots != null) {
                    for (doc in snapshots.documents) {
                        val item = doc.toObject(FirestoreRecipeBOM::class.java)
                        val docPId = item?.productId ?: doc.getLong("productId")?.toInt() ?: doc.getLong("product_id")?.toInt() ?: 0
                        val docPName = item?.productName ?: doc.getString("productName") ?: ""
                        val docIName = item?.inventoryName ?: doc.getString("inventoryName") ?: ""
                        val docIId = item?.inventoryId ?: doc.getLong("inventoryId")?.toInt() ?: doc.getLong("inventory_id")?.toInt() ?: 0
                        val docVType = item?.variantType ?: doc.getString("variantType") ?: "All"

                        val isProductMatch = (productId > 0 && docPId == productId) ||
                                (productName.isNotBlank() && docPName.equals(productName, ignoreCase = true))

                        val isInventoryMatch = (inventoryId > 0 && docIId == inventoryId) ||
                                (inventoryName.isNotBlank() && docIName.equals(inventoryName, ignoreCase = true))

                        val isVariantMatch = variantType == "All" || docVType == "All" || docVType.equals(variantType, ignoreCase = true)

                        if (doc.id == docId || (isProductMatch && isInventoryMatch && isVariantMatch)) {
                            col.document(doc.id).delete()
                            Log.d("AutoSync", "[Writer] Deleted matching recipe BOM document ${doc.id} from cloud.")
                        }
                    }
                }
            }
            .addOnFailureListener { e ->
                Log.e("AutoSync", "[Writer] Error querying recipe BOM for deletion", e)
            }
    }

    fun deleteRecipeBOMForProductFromCloud(
        productId: Int,
        productName: String = "",
        storeId: String = "STORE_MAIN_01"
    ) {
        enableOfflinePersistence()
        val firestore = FirebaseFirestore.getInstance()
        val col = firestore.collection("stores").document(storeId).collection("recipe_bom")

        col.get()
            .addOnSuccessListener { snapshots ->
                if (snapshots != null) {
                    for (doc in snapshots.documents) {
                        val item = doc.toObject(FirestoreRecipeBOM::class.java)
                        val docPId = item?.productId ?: doc.getLong("productId")?.toInt() ?: doc.getLong("product_id")?.toInt() ?: 0
                        val docPName = item?.productName ?: doc.getString("productName") ?: ""

                        val isProductMatch = (productId > 0 && docPId == productId) ||
                                (productName.isNotBlank() && docPName.equals(productName, ignoreCase = true))

                        if (isProductMatch) {
                            col.document(doc.id).delete()
                            Log.d("AutoSync", "[Writer] Deleted product '$productName' ($productId) recipe BOM document ${doc.id} from cloud.")
                        }
                    }
                }
            }
            .addOnFailureListener { e ->
                Log.e("AutoSync", "[Writer] Error querying product recipe BOM for deletion", e)
            }
    }

    fun listenToUsersRealtime(
        storeId: String = "STORE_MAIN_01",
        onUsersUpdated: (List<FirestoreUser>) -> Unit
    ): ListenerRegistration {
        enableOfflinePersistence()
        val firestore = FirebaseFirestore.getInstance()

        Log.d("AutoSync", "[EventListener] Subscribing real-time listener for users (Store: $storeId)")
        return firestore.collection("stores")
            .document(storeId)
            .collection("users")
            .addSnapshotListener { snapshots, error ->
                if (error != null) {
                    Log.e("AutoSync", "[EventListener] Error listening to users realtime", error)
                    return@addSnapshotListener
                }
                if (snapshots == null) return@addSnapshotListener

                Log.d("AutoSync", "[EventListener] Users snapshot received: ${snapshots.documents.size} items.")
                val list = mutableListOf<FirestoreUser>()
                for (doc in snapshots.documents) {
                    try {
                        val item = doc.toObject(FirestoreUser::class.java)
                        if (item != null) {
                            if (item.docId.isBlank()) item.docId = doc.id
                            list.add(item)
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
                list.sortBy { it.username }
                onUsersUpdated(list)
            }
    }

    /**
     * Listens in real-time to theme preference changes for a specific active user document in Firestore.
     * When theme updates occur on another terminal, this snapshot listener fires instantly.
     */
    fun listenToActiveUserThemeRealtime(
        username: String,
        storeId: String = "STORE_MAIN_01",
        onThemeUpdated: (accent: com.example.infusion_pos.ui.theme.PosAccentOption, mode: com.example.infusion_pos.ui.theme.PosModeOption) -> Unit
    ): ListenerRegistration {
        enableOfflinePersistence()
        val firestore = FirebaseFirestore.getInstance()
        val docId = "USER_${username.trim().lowercase(Locale.US)}"

        Log.d("AutoSync", "[EventListener] Subscribing real-time theme listener for active user '$username' ($docId)")
        return firestore.collection("stores")
            .document(storeId)
            .collection("users")
            .document(docId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("AutoSync", "[EventListener] Error listening to user theme realtime", error)
                    return@addSnapshotListener
                }
                if (snapshot == null || !snapshot.exists()) return@addSnapshotListener

                val accentStr = snapshot.getString("themeAccent")
                val modeStr = snapshot.getString("themeMode")

                val accent = com.example.infusion_pos.ui.theme.parsePosAccentOption(accentStr)
                val mode = com.example.infusion_pos.ui.theme.parsePosModeOption(modeStr)

                onThemeUpdated(accent, mode)
            }
    }

    fun saveUserToCloud(user: FirestoreUser, storeId: String = "STORE_MAIN_01") {
        enableOfflinePersistence()
        val docRef = user.docId.ifBlank { "USER_${user.username.trim().lowercase(Locale.US)}" }
        Log.d("AutoSync", "[Writer] Auto-saving user '$docRef' ('${user.username}') to Cloud Store $storeId...")
        FirebaseFirestore.getInstance().collection("stores")
            .document(storeId)
            .collection("users")
            .document(docRef)
            .set(user)
    }

    /**
     * Pushes user theme preference updates (themeAccent and themeMode) immediately to Firestore Cloud.
     */
    fun saveUserThemeToCloud(
        docId: String,
        themeAccent: String,
        themeMode: String,
        storeId: String = "STORE_MAIN_01"
    ) {
        enableOfflinePersistence()
        val userDocId = if (docId.isNotBlank()) docId else return
        Log.d("AutoSync", "[Writer] Updating real-time theme for user '$userDocId' -> Accent: $themeAccent, Mode: $themeMode in Store $storeId")
        FirebaseFirestore.getInstance().collection("stores")
            .document(storeId)
            .collection("users")
            .document(userDocId)
            .update(
                mapOf(
                    "themeAccent" to themeAccent,
                    "themeMode" to themeMode
                )
            )
            .addOnFailureListener { e ->
                Log.w("AutoSync", "[Writer] User doc '$userDocId' update failed, attempting set/merge", e)
            }
    }

    fun deleteUserFromCloud(docId: String, storeId: String = "STORE_MAIN_01") {
        enableOfflinePersistence()
        Log.d("AutoSync", "[Writer] Auto-deleting user '$docId' from Cloud Store $storeId...")
        FirebaseFirestore.getInstance().collection("stores")
            .document(storeId)
            .collection("users")
            .document(docId)
            .delete()
    }

    fun deleteUserByMatchFromCloud(
        docId: String = "",
        id: Int = 0,
        username: String = "",
        storeId: String = "STORE_MAIN_01"
    ) {
        enableOfflinePersistence()
        val firestore = FirebaseFirestore.getInstance()
        val col = firestore.collection("stores").document(storeId).collection("users")

        if (docId.isNotBlank()) {
            col.document(docId).delete()
        }

        col.get()
            .addOnSuccessListener { snapshots ->
                if (snapshots != null) {
                    for (doc in snapshots.documents) {
                        val item = doc.toObject(FirestoreUser::class.java)
                        val docIdVal = item?.id ?: doc.getLong("id")?.toInt() ?: 0
                        val docUname = item?.username ?: doc.getString("username") ?: ""

                        val isIdMatch = (id > 0) && (docIdVal == id)
                        val isNameMatch = username.isNotBlank() && docUname.equals(username, ignoreCase = true)

                        if (doc.id == docId || isIdMatch || isNameMatch) {
                            col.document(doc.id).delete()
                            Log.d("AutoSync", "[Writer] Deleted matching user document ${doc.id} ('$docUname') from cloud.")
                        }
                    }
                }
            }
            .addOnFailureListener { e ->
                Log.e("AutoSync", "[Writer] Error querying user for deletion", e)
            }
    }
}
