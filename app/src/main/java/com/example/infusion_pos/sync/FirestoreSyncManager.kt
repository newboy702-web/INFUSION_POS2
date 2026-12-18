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
    var isDeleted: Boolean = false,
    var deletedAt: Long = 0L,
    var storeId: String = "STORE_MAIN_01",
    var updatedAt: Long = System.currentTimeMillis(),
)

@IgnoreExtraProperties
data class FirestoreCategory(
    var id: Int = 0,
    var docId: String = "",
    var name: String = "",
    var sortOrder: Int = 0,
    var isDeleted: Boolean = false,
    var deletedAt: Long = 0L,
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
    var isDeleted: Boolean = false,
    var deletedAt: Long = 0L,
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
    var isDeleted: Boolean = false,
    var deletedAt: Long = 0L,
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
                        val item = doc.toObject(FirestoreProduct::class.java)
                        if (item != null) {
                            item.name = item.name.trim()
                            val lowerName = item.name.lowercase(Locale.US)
                            if (lowerName.contains("turkish coffee") || item.name.contains("قهوة") || item.name.contains("تركي")) {
                                Log.d("AutoSync", "Purging Turkish Coffee document '${doc.id}' from Cloud Firestore server...")
                                try { doc.reference.delete() } catch (_: Exception) {}
                                continue
                            }
                            if (item.name.isBlank() || item.name.startsWith("PROD_") || item.name.startsWith("CAT_")) continue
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
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }

                // Clean up any duplicate cloud product documents sharing the same product name
                val winningDocIds = bestByKey.values.mapTo(HashSet()) { it.docId }
                for (dup in parsedItems) {
                    if (dup.docId.isNotBlank() && dup.docId !in winningDocIds) {
                        Log.d("AutoSync", "[Dedup] Removing duplicate cloud product '${dup.docId}' ('${dup.name}')")
                        firestore.collection("stores")
                            .document(validStoreId)
                            .collection("products")
                            .document(dup.docId)
                            .delete()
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
                        val item = doc.toObject(FirestoreCategory::class.java)
                        if (item != null) {
                            if (item.docId.isBlank()) item.docId = doc.id
                            if (item.id <= 0) {
                                item.id = item.docId.removePrefix("CAT_").toIntOrNull()
                                    ?: (kotlin.math.abs(item.name.hashCode()) % 1000000 + 1)
                            }
                            list.add(item)
                        }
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
                        val item = doc.toObject(FirestoreInventoryItem::class.java)
                        if (item != null) {
                            if (item.docId.isBlank()) item.docId = doc.id
                            list.add(item)
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
                list.sortBy { it.name }
                onInventoryUpdated(list)
            }
    }

    /**
     * Replaces one-time .get() queries with real-time addSnapshotListener for Orders / Transactions.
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
                            Log.w("AutoSync", "Direct toObject failed for order ${doc.id}, using fallback parser: ${e.message}")
                        }

                        if (item == null) {
                            val docIdStr = doc.getString("id") ?: doc.id
                            val custName = doc.getString("customerName") ?: "Walk-in Customer"
                            val summary = doc.getString("itemsSummary") ?: ""
                            val totalVal = doc.getDouble("totalAmount") ?: doc.getDouble("total") ?: doc.getLong("totalAmount")?.toDouble() ?: 0.0
                            val pay = doc.getString("paymentMethod") ?: "Cash"
                            val cash = doc.getString("cashierName") ?: "Admin"
                            val tsVal = doc.getLong("timestamp") ?: doc.getString("timestamp")?.toLongOrNull() ?: System.currentTimeMillis()
                            val dateFmt = doc.getString("dateFormatted") ?: ""
                            val voided = doc.getBoolean("isVoided") ?: false
                            val store = doc.getString("storeId") ?: validStoreId
                            val term = doc.getString("terminalId") ?: "TERMINAL_POS_01"
                            val grossVal = doc.getDouble("grossAmount") ?: totalVal
                            val feePctVal = doc.getDouble("feePercentage") ?: 0.0
                            val feeAmtVal = doc.getDouble("feeAmount") ?: 0.0
                            val netVal = doc.getDouble("netAmount") ?: (grossVal - feeAmtVal)

                            item = FirestoreOrder(
                                id = docIdStr,
                                customerName = custName,
                                itemsSummary = summary,
                                totalAmount = totalVal,
                                paymentMethod = pay,
                                cashierName = cash,
                                timestamp = tsVal,
                                dateFormatted = dateFmt,
                                isVoided = voided,
                                storeId = store,
                                terminalId = term,
                                grossAmount = grossVal,
                                feePercentage = feePctVal,
                                feeAmount = feeAmtVal,
                                netAmount = netVal
                            )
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
                        val item = doc.toObject(FirestorePendingOrder::class.java)
                        if (item != null) {
                            if (item.docId.isBlank()) item.docId = doc.id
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
    // SANITIZATION & SECURITY HELPERS
    // ==========================================

    private fun sanitizeStoreId(storeId: String): String {
        val clean = storeId.trim()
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
        Log.d("AutoSync", "[Writer] Auto-saving product '$docRef' ('${product.name}') to Cloud Store $validStoreId...")
        FirebaseFirestore.getInstance().collection("stores")
            .document(validStoreId)
            .collection("products")
            .document(docRef)
            .set(product)
            .addOnSuccessListener { Log.d("AutoSync", "[Writer] Successfully saved product '$docRef'") }
            .addOnFailureListener { e -> Log.e("AutoSync", "[Writer] Failed to save product '$docRef'", e) }
    }

    fun saveCategoryToCloud(category: FirestoreCategory, storeId: String = "STORE_MAIN_01") {
        enableOfflinePersistence()
        val validStoreId = sanitizeStoreId(storeId)
        val docRef = sanitizeDocId(category.docId, "CAT", category.id)
        category.storeId = validStoreId
        Log.d("AutoSync", "[Writer] Auto-saving category '$docRef' ('${category.name}') to Cloud Store $validStoreId...")
        FirebaseFirestore.getInstance().collection("stores")
            .document(validStoreId)
            .collection("categories")
            .document(docRef)
            .set(category)
            .addOnSuccessListener { Log.d("AutoSync", "[Writer] Successfully saved category '$docRef'") }
            .addOnFailureListener { e -> Log.e("AutoSync", "[Writer] Failed to save category '$docRef'", e) }
    }

    fun saveInventoryItemToCloud(item: FirestoreInventoryItem, storeId: String = "STORE_MAIN_01") {
        enableOfflinePersistence()
        val validStoreId = sanitizeStoreId(storeId)
        val docRef = sanitizeDocId(item.docId, "INV", item.id)
        item.storeId = validStoreId
        Log.d("AutoSync", "[Writer] Auto-saving inventory '$docRef' ('${item.name}') to Cloud Store $validStoreId...")
        FirebaseFirestore.getInstance().collection("stores")
            .document(validStoreId)
            .collection("inventory")
            .document(docRef)
            .set(item)
            .addOnSuccessListener { Log.d("AutoSync", "[Writer] Successfully saved inventory '$docRef'") }
            .addOnFailureListener { e -> Log.e("AutoSync", "[Writer] Failed to save inventory '$docRef'", e) }
    }

    fun saveOrderToCloud(order: FirestoreOrder, storeId: String = "STORE_MAIN_01") {
        enableOfflinePersistence()
        val validStoreId = sanitizeStoreId(storeId)
        val docRef = sanitizeDocId(order.id, "SALE", System.currentTimeMillis())
        order.storeId = validStoreId
        Log.d("AutoSync", "[Writer] Auto-saving transaction '$docRef' (Amount: ₱${order.totalAmount}) to Cloud Store $validStoreId...")
        FirebaseFirestore.getInstance().collection("stores")
            .document(validStoreId)
            .collection("transactions")
            .document(docRef)
            .set(order)
            .addOnSuccessListener { Log.d("AutoSync", "[Writer] Successfully saved order '$docRef'") }
            .addOnFailureListener { e -> Log.e("AutoSync", "[Writer] Failed to save order '$docRef'", e) }
    }

    fun savePendingOrderToCloud(pendingOrder: FirestorePendingOrder, storeId: String = "STORE_MAIN_01") {
        enableOfflinePersistence()
        val validStoreId = sanitizeStoreId(storeId)
        val docRef = sanitizeDocId(pendingOrder.docId, "PENDING", pendingOrder.id)
        pendingOrder.storeId = validStoreId
        Log.d("AutoSync", "[Writer] Auto-saving pending order '$docRef' to Cloud Store $validStoreId...")
        FirebaseFirestore.getInstance().collection("stores")
            .document(validStoreId)
            .collection("pending_orders")
            .document(docRef)
            .set(pendingOrder)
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

    // ==========================================
    // RECYCLE BIN 2-WAY SYNC FUNCTIONS (SOFT DELETE, RESTORE & PURGE)
    // ==========================================

    fun softDeleteProductInCloud(docId: String = "", id: Int = 0, name: String = "", storeId: String = "STORE_MAIN_01") {
        enableOfflinePersistence()
        val firestore = FirebaseFirestore.getInstance()
        val validStoreId = sanitizeStoreId(storeId)
        val col = firestore.collection("stores").document(validStoreId).collection("products")

        col.get().addOnSuccessListener { snapshots ->
            if (snapshots != null) {
                for (doc in snapshots.documents) {
                    val item = doc.toObject(FirestoreProduct::class.java)
                    val docIdVal = item?.id ?: doc.getLong("id")?.toInt() ?: 0
                    val docName = item?.name ?: doc.getString("name") ?: ""
                    if (doc.id == docId || (id > 0 && docIdVal == id) || (name.isNotBlank() && docName.equals(name, ignoreCase = true))) {
                        col.document(doc.id).update("isDeleted", true, "deletedAt", System.currentTimeMillis())
                    }
                }
            }
        }
    }

    fun restoreProductInCloud(docId: String = "", id: Int = 0, name: String = "", storeId: String = "STORE_MAIN_01") {
        enableOfflinePersistence()
        val firestore = FirebaseFirestore.getInstance()
        val validStoreId = sanitizeStoreId(storeId)
        val col = firestore.collection("stores").document(validStoreId).collection("products")

        col.get().addOnSuccessListener { snapshots ->
            if (snapshots != null) {
                for (doc in snapshots.documents) {
                    val item = doc.toObject(FirestoreProduct::class.java)
                    val docIdVal = item?.id ?: doc.getLong("id")?.toInt() ?: 0
                    val docName = item?.name ?: doc.getString("name") ?: ""
                    if (doc.id == docId || (id > 0 && docIdVal == id) || (name.isNotBlank() && docName.equals(name, ignoreCase = true))) {
                        col.document(doc.id).update("isDeleted", false, "deletedAt", 0L)
                    }
                }
            }
        }
    }

    fun purgeProductFromCloud(docId: String = "", id: Int = 0, name: String = "", storeId: String = "STORE_MAIN_01") {
        deleteProductByMatchFromCloud(docId, id, name, storeId)
    }

    fun softDeleteCategoryInCloud(docId: String = "", id: Int = 0, name: String = "", storeId: String = "STORE_MAIN_01") {
        enableOfflinePersistence()
        val firestore = FirebaseFirestore.getInstance()
        val validStoreId = sanitizeStoreId(storeId)
        val col = firestore.collection("stores").document(validStoreId).collection("categories")

        col.get().addOnSuccessListener { snapshots ->
            if (snapshots != null) {
                for (doc in snapshots.documents) {
                    val item = doc.toObject(FirestoreCategory::class.java)
                    val docIdVal = item?.id ?: doc.getLong("id")?.toInt() ?: 0
                    val docName = item?.name ?: doc.getString("name") ?: ""
                    if (doc.id == docId || (id > 0 && docIdVal == id) || (name.isNotBlank() && docName.equals(name, ignoreCase = true))) {
                        col.document(doc.id).update("isDeleted", true, "deletedAt", System.currentTimeMillis())
                    }
                }
            }
        }
    }

    fun restoreCategoryInCloud(docId: String = "", id: Int = 0, name: String = "", storeId: String = "STORE_MAIN_01") {
        enableOfflinePersistence()
        val firestore = FirebaseFirestore.getInstance()
        val validStoreId = sanitizeStoreId(storeId)
        val col = firestore.collection("stores").document(validStoreId).collection("categories")

        col.get().addOnSuccessListener { snapshots ->
            if (snapshots != null) {
                for (doc in snapshots.documents) {
                    val item = doc.toObject(FirestoreCategory::class.java)
                    val docIdVal = item?.id ?: doc.getLong("id")?.toInt() ?: 0
                    val docName = item?.name ?: doc.getString("name") ?: ""
                    if (doc.id == docId || (id > 0 && docIdVal == id) || (name.isNotBlank() && docName.equals(name, ignoreCase = true))) {
                        col.document(doc.id).update("isDeleted", false, "deletedAt", 0L)
                    }
                }
            }
        }
    }

    fun purgeCategoryFromCloud(docId: String = "", id: Int = 0, name: String = "", storeId: String = "STORE_MAIN_01") {
        deleteCategoryByMatchFromCloud(docId, id, name, storeId)
    }

    fun softDeleteInventoryInCloud(docId: String = "", id: Int = 0, name: String = "", storeId: String = "STORE_MAIN_01") {
        enableOfflinePersistence()
        val firestore = FirebaseFirestore.getInstance()
        val validStoreId = sanitizeStoreId(storeId)
        val col = firestore.collection("stores").document(validStoreId).collection("inventory")

        col.get().addOnSuccessListener { snapshots ->
            if (snapshots != null) {
                for (doc in snapshots.documents) {
                    val item = doc.toObject(FirestoreInventoryItem::class.java)
                    val docIdVal = item?.id ?: doc.getLong("id")?.toInt() ?: 0
                    val docName = item?.name ?: doc.getString("name") ?: ""
                    if (doc.id == docId || (id > 0 && docIdVal == id) || (name.isNotBlank() && docName.equals(name, ignoreCase = true))) {
                        col.document(doc.id).update("isDeleted", true, "deletedAt", System.currentTimeMillis())
                    }
                }
            }
        }
    }

    fun restoreInventoryInCloud(docId: String = "", id: Int = 0, name: String = "", storeId: String = "STORE_MAIN_01") {
        enableOfflinePersistence()
        val firestore = FirebaseFirestore.getInstance()
        val validStoreId = sanitizeStoreId(storeId)
        val col = firestore.collection("stores").document(validStoreId).collection("inventory")

        col.get().addOnSuccessListener { snapshots ->
            if (snapshots != null) {
                for (doc in snapshots.documents) {
                    val item = doc.toObject(FirestoreInventoryItem::class.java)
                    val docIdVal = item?.id ?: doc.getLong("id")?.toInt() ?: 0
                    val docName = item?.name ?: doc.getString("name") ?: ""
                    if (doc.id == docId || (id > 0 && docIdVal == id) || (name.isNotBlank() && docName.equals(name, ignoreCase = true))) {
                        col.document(doc.id).update("isDeleted", false, "deletedAt", 0L)
                    }
                }
            }
        }
    }

    fun purgeInventoryFromCloud(docId: String = "", id: Int = 0, name: String = "", storeId: String = "STORE_MAIN_01") {
        deleteInventoryItemByMatchFromCloud(docId, id, name, "", storeId)
    }

    fun softDeleteOrderInCloud(docId: String, storeId: String = "STORE_MAIN_01") {
        enableOfflinePersistence()
        val validStoreId = sanitizeStoreId(storeId)
        FirebaseFirestore.getInstance().collection("stores")
            .document(validStoreId)
            .collection("transactions")
            .document(docId)
            .update("isDeleted", true, "deletedAt", System.currentTimeMillis())
    }

    fun restoreOrderInCloud(docId: String, storeId: String = "STORE_MAIN_01") {
        enableOfflinePersistence()
        val validStoreId = sanitizeStoreId(storeId)
        FirebaseFirestore.getInstance().collection("stores")
            .document(validStoreId)
            .collection("transactions")
            .document(docId)
            .update("isDeleted", false, "deletedAt", 0L)
    }

    fun purgeOrderFromCloud(docId: String, storeId: String = "STORE_MAIN_01") {
        enableOfflinePersistence()
        val validStoreId = sanitizeStoreId(storeId)
        FirebaseFirestore.getInstance().collection("stores")
            .document(validStoreId)
            .collection("transactions")
            .document(docId)
            .delete()
    }

    fun voidOrderInCloud(docId: String, storeId: String = "STORE_MAIN_01") {
        enableOfflinePersistence()
        val validStoreId = sanitizeStoreId(storeId)
        FirebaseFirestore.getInstance().collection("stores")
            .document(validStoreId)
            .collection("transactions")
            .document(docId)
            .update("isVoided", true)
    }

    fun unvoidOrderInCloud(docId: String, storeId: String = "STORE_MAIN_01") {
        enableOfflinePersistence()
        val validStoreId = sanitizeStoreId(storeId)
        FirebaseFirestore.getInstance().collection("stores")
            .document(validStoreId)
            .collection("transactions")
            .document(docId)
            .update("isVoided", false)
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
