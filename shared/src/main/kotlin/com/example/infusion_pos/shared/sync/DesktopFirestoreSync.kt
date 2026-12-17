package com.example.infusion_pos.shared.sync

import com.example.infusion_pos.shared.models.CategoryItem
import com.example.infusion_pos.shared.models.OrderHistoryItem
import com.example.infusion_pos.shared.models.PendingOrder
import com.example.infusion_pos.shared.models.Product
import com.example.infusion_pos.shared.models.RawMaterialItem
import com.example.infusion_pos.shared.models.RecipeBOMItem
import com.example.infusion_pos.shared.models.User
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import java.text.SimpleDateFormat
import java.time.Instant
import java.util.Date
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.abs

internal data class ParsedProductDoc(
    val docId: String,
    val product: Product,
    val updatedAt: Long
)

internal data class ParsedCategoryDoc(
    val docId: String,
    val category: CategoryItem,
    val updatedAt: Long
)

object DesktopFirestoreSync {
    private const val REAL_FIRESTORE_URL = "https://firestore.googleapis.com/v1/projects/infusion-pos/databases/(default)/documents"
    private const val REAL_API_KEY = "AIzaSyAJoIWx797BDFV_isY3vKcvwScQR44fRRs"

    internal val observedProductDocs = ConcurrentHashMap<String, ParsedProductDoc>()
    internal val observedCategoryDocs = ConcurrentHashMap<String, ParsedCategoryDoc>()

    @Volatile
    var lastSyncError: String? = null
        private set

    @Volatile
    var quotaBackoffUntilMs: Long = 0L
        private set

    fun isQuotaBackedOff(): Boolean = System.currentTimeMillis() < quotaBackoffUntilMs

    fun clearQuotaBackoff() {
        quotaBackoffUntilMs = 0L
        lastSyncError = null
    }

    private fun recordHttpFailure(code: Int, errBody: String?) {
        val bodyText = errBody.orEmpty()
        if (code == 429 || bodyText.contains("RESOURCE_EXHAUSTED", ignoreCase = true) || bodyText.contains("Quota exceeded", ignoreCase = true)) {
            lastSyncError = "Firestore quota exceeded (HTTP 429). Background sync paused for 10 min."
            quotaBackoffUntilMs = System.currentTimeMillis() + 10L * 60L * 1000L
        } else {
            lastSyncError = "Cloud HTTP $code"
        }
    }

    fun getEffectiveBaseUrl(baseUrl: String): String {
        val trimmed = baseUrl.trim().trimEnd('/')
        return if (trimmed.isBlank() || !trimmed.startsWith("http") || trimmed.contains("api.infusioncafe.com")) {
            REAL_FIRESTORE_URL
        } else {
            trimmed
        }
    }

    fun getEffectiveApiKey(apiKey: String): String {
        val trimmed = apiKey.trim()
        return if (trimmed.isBlank() || trimmed.startsWith("Bearer", ignoreCase = true)) {
            REAL_API_KEY
        } else {
            trimmed
        }
    }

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

    private fun buildUrl(baseUrl: String, apiKey: String, path: String): String {
        val effectiveUrl = getEffectiveBaseUrl(baseUrl)
        val effectiveKey = getEffectiveApiKey(apiKey)
        val cleanPath = if (path.startsWith("/")) path else "/$path"
        val separator = if (cleanPath.contains("?")) "&" else "?"

        return if (effectiveUrl.contains("firestore.googleapis.com") && !effectiveKey.startsWith("Bearer", ignoreCase = true)) {
            "$effectiveUrl$cleanPath${separator}key=$effectiveKey"
        } else {
            "$effectiveUrl$cleanPath"
        }
    }

    /**
     * Fetches ALL documents in a Firestore collection across all pages (pageSize=300 + nextPageToken).
     * Returns null if the initial HTTP request fails (e.g. offline), or a List (possibly empty) on HTTP 200.
     */
    private fun fetchAllFirestoreDocuments(
        baseUrl: String,
        apiKey: String,
        collectionPath: String
    ): List<String>? {
        val allDocs = mutableListOf<String>()
        val effectiveKey = getEffectiveApiKey(apiKey)
        var pageToken: String? = null
        var pageCount = 0

        do {
            val queryPath = buildString {
                append(collectionPath)
                append(if (collectionPath.contains("?")) "&" else "?")
                append("pageSize=300")
                if (!pageToken.isNullOrBlank()) {
                    append("&pageToken=")
                    append(URLEncoder.encode(pageToken, StandardCharsets.UTF_8.name()))
                }
            }
            val urlString = buildUrl(baseUrl, apiKey, queryPath)
            val jsonResponse = fetchHttpGet(urlString, effectiveKey)
            if (jsonResponse == null) {
                return if (pageCount == 0) null else allDocs
            }
            allDocs.addAll(splitFirestoreDocuments(jsonResponse))
            pageToken = Regex("""(?s)"nextPageToken"\s*:\s*"([^"]+)"""")
                .find(jsonResponse)
                ?.groupValues
                ?.getOrNull(1)
            pageCount++
        } while (!pageToken.isNullOrBlank() && pageCount < 50)

        return allDocs
    }

    private fun splitFirestoreDocuments(jsonResponse: String): List<String> {
        if (jsonResponse.isBlank()) return emptyList()
        val documents = mutableListOf<String>()

        var searchIndex = 0
        while (searchIndex < jsonResponse.length) {
            val namePos = jsonResponse.indexOf("\"name\"", searchIndex)
            if (namePos == -1) break

            val openBracePos = jsonResponse.lastIndexOf('{', namePos)
            if (openBracePos == -1) {
                searchIndex = namePos + 6
                continue
            }

            var depth = 0
            var closeBracePos = -1
            var inString = false
            var escape = false

            for (i in openBracePos until jsonResponse.length) {
                val c = jsonResponse[i]
                if (escape) {
                    escape = false
                    continue
                }
                if (c == '\\') {
                    escape = true
                    continue
                }
                if (c == '"') {
                    inString = !inString
                    continue
                }
                if (!inString) {
                    if (c == '{') depth++
                    if (c == '}') {
                        depth--
                        if (depth == 0) {
                            closeBracePos = i
                            break
                        }
                    }
                }
            }

            if (closeBracePos > openBracePos) {
                val docBlock = jsonResponse.substring(openBracePos, closeBracePos + 1)
                if (docBlock.contains("fields") || docBlock.contains("stringValue") || docBlock.contains("integerValue") || docBlock.contains("doubleValue")) {
                    documents.add(docBlock)
                }
                searchIndex = closeBracePos + 1
            } else {
                searchIndex = namePos + 6
            }
        }

        return documents
    }

    // ==========================================
    // 1. ORDERS / TRANSACTIONS SYNC
    // ==========================================

    suspend fun syncOrderToFirestore(
        order: OrderHistoryItem,
        storeId: String = "STORE_MAIN_01",
        terminalId: String = "TERMINAL_POS_01",
        apiKey: String = REAL_API_KEY,
        baseUrl: String = REAL_FIRESTORE_URL
    ): Boolean = withContext(Dispatchers.IO) {
        try {
            val validStoreId = if (storeId.isBlank()) "STORE_MAIN_01" else storeId.trim()
            val saleId = if (order.cloudId.isNotBlank()) order.cloudId else "SALE_${order.id}"
            val effectiveKey = getEffectiveApiKey(apiKey)

            val parsedTs = try {
                if (order.timestamp.isNotBlank()) {
                    SimpleDateFormat("yyyy-MM-dd hh:mm a", Locale.US).parse(order.timestamp)?.time ?: System.currentTimeMillis()
                } else System.currentTimeMillis()
            } catch (_: Exception) {
                System.currentTimeMillis()
            }

            val urlString = buildUrl(baseUrl, apiKey, "/stores/$validStoreId/transactions/$saleId")

            val jsonBody = """
                {
                  "fields": {
                    "id": { "stringValue": "$saleId" },
                    "docId": { "stringValue": "$saleId" },
                    "customerName": { "stringValue": "${escapeJson(order.customerName)}" },
                    "itemsSummary": { "stringValue": "${escapeJson(order.itemsSummary)}" },
                    "totalAmount": { "doubleValue": ${order.grossAmount} },
                    "total": { "doubleValue": ${order.grossAmount} },
                    "paymentMethod": { "stringValue": "${escapeJson(order.paymentMethod)}" },
                    "cashierName": { "stringValue": "${escapeJson(cleanCashierName(order.cashierName))}" },
                    "timestamp": { "integerValue": "$parsedTs" },
                    "dateFormatted": { "stringValue": "${escapeJson(order.timestamp)}" },
                    "isVoided": { "booleanValue": ${order.isVoided} },
                    "storeId": { "stringValue": "${escapeJson(validStoreId)}" },
                    "terminalId": { "stringValue": "${escapeJson(terminalId)}" },
                    "grossAmount": { "doubleValue": ${order.grossAmount} },
                    "feePercentage": { "doubleValue": ${order.feePercentage} },
                    "feeAmount": { "doubleValue": ${order.feeAmount} },
                    "netAmount": { "doubleValue": ${order.netAmount} }
                  }
                }
            """.trimIndent()

            sendHttpRequest("PATCH", urlString, jsonBody, effectiveKey)
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    suspend fun fetchOrdersFromFirestore(
        storeId: String = "STORE_MAIN_01",
        apiKey: String = REAL_API_KEY,
        baseUrl: String = REAL_FIRESTORE_URL
    ): List<OrderHistoryItem>? = withContext(Dispatchers.IO) {
        val resultList = mutableListOf<OrderHistoryItem>()
        try {
            val validStoreId = if (storeId.isBlank()) "STORE_MAIN_01" else storeId.trim()
            val collectionPaths = listOf(
                "/stores/$validStoreId/transactions"
            )

            var anyEndpointSucceeded = false
            collectionPaths.forEach { path ->
                val docBlocks = fetchAllFirestoreDocuments(baseUrl, apiKey, path)
                if (docBlocks != null) {
                    anyEndpointSucceeded = true
                    docBlocks.forEach { docJson ->
                        val item = parseOrderDoc(docJson)
                        if (resultList.none { it.cloudId == item.cloudId || it.id == item.id }) {
                            resultList.add(item)
                        }
                    }
                }
            }
            if (!anyEndpointSucceeded) return@withContext null
        } catch (e: Exception) {
            e.printStackTrace()
            return@withContext null
        }
        resultList
    }

    // ==========================================
    // 2. PENDING ORDERS SYNC
    // ==========================================

    suspend fun syncPendingOrderToFirestore(
        pending: PendingOrder,
        cashierName: String = "Admin",
        storeId: String = "STORE_MAIN_01",
        apiKey: String = REAL_API_KEY,
        baseUrl: String = REAL_FIRESTORE_URL
    ): Boolean = withContext(Dispatchers.IO) {
        try {
            val validStoreId = if (storeId.isBlank()) "STORE_MAIN_01" else storeId.trim()
            val docId = "PENDING_${pending.id}"
            val effectiveKey = getEffectiveApiKey(apiKey)
            val urlString = buildUrl(baseUrl, apiKey, "/stores/$validStoreId/pending_orders/$docId")

            val jsonBody = """
                {
                  "fields": {
                    "id": { "integerValue": "${pending.id}" },
                    "docId": { "stringValue": "$docId" },
                    "customerName": { "stringValue": "${escapeJson(pending.customerName)}" },
                    "cartData": { "stringValue": "${escapeJson(pending.rawCart)}" },
                    "rawCart": { "stringValue": "${escapeJson(pending.rawCart)}" },
                    "total": { "doubleValue": ${pending.totalAmount} },
                    "timestamp": { "stringValue": "${escapeJson(pending.timestamp)}" },
                    "storeId": { "stringValue": "${escapeJson(validStoreId)}" },
                    "cashierName": { "stringValue": "${escapeJson(cleanCashierName(cashierName))}" }
                  }
                }
            """.trimIndent()

            sendHttpRequest("PATCH", urlString, jsonBody, effectiveKey)
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    suspend fun deletePendingOrderFromFirestore(
        pendingId: Int,
        storeId: String = "STORE_MAIN_01",
        apiKey: String = REAL_API_KEY,
        baseUrl: String = REAL_FIRESTORE_URL
    ): Boolean = withContext(Dispatchers.IO) {
        try {
            val validStoreId = if (storeId.isBlank()) "STORE_MAIN_01" else storeId.trim()
            val docId = "PENDING_$pendingId"
            val effectiveKey = getEffectiveApiKey(apiKey)
            val urlString = buildUrl(baseUrl, apiKey, "/stores/$validStoreId/pending_orders/$docId")
            sendHttpRequest("DELETE", urlString, null, effectiveKey)
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    suspend fun fetchPendingOrdersFromFirestore(
        storeId: String = "STORE_MAIN_01",
        apiKey: String = REAL_API_KEY,
        baseUrl: String = REAL_FIRESTORE_URL
    ): List<PendingOrder>? = withContext(Dispatchers.IO) {
        val resultList = mutableListOf<PendingOrder>()
        try {
            val validStoreId = if (storeId.isBlank()) "STORE_MAIN_01" else storeId.trim()
            val docBlocks = fetchAllFirestoreDocuments(baseUrl, apiKey, "/stores/$validStoreId/pending_orders")
                ?: return@withContext null

            docBlocks.forEach { docJson ->
                parsePendingOrderDoc(docJson)?.let { po ->
                    if (resultList.none { it.id == po.id }) {
                        resultList.add(po)
                    }
                }
            }
            resultList.sortByDescending { it.id }
            resultList
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    // ==========================================
    // 3. PRODUCTS SYNC
    // ==========================================

    suspend fun syncProductToFirestore(
        product: Product,
        storeId: String = "STORE_MAIN_01",
        apiKey: String = REAL_API_KEY,
        baseUrl: String = REAL_FIRESTORE_URL,
        oldName: String = ""
    ): Boolean = withContext(Dispatchers.IO) {
        try {
            val validStoreId = if (storeId.isBlank()) "STORE_MAIN_01" else storeId.trim()
            val canonicalDocId = "PROD_${product.id}"
            val effectiveKey = getEffectiveApiKey(apiKey)
            val nowTs = System.currentTimeMillis()

            val targetDocIds = linkedSetOf(canonicalDocId)
            observedProductDocs.values.forEach { observed ->
                val sameId = observed.product.id == product.id
                val sameName = observed.product.name.trim().equals(product.name.trim(), ignoreCase = true)
                val sameOldName = oldName.isNotBlank() && observed.product.name.trim().equals(oldName.trim(), ignoreCase = true)
                if (sameId || sameName || sameOldName) {
                    if (observed.docId.isNotBlank()) {
                        targetDocIds.add(observed.docId)
                    }
                }
            }

            var anySuccess = false
            targetDocIds.forEach { targetDocId ->
                val docNumericId = targetDocId.removePrefix("PROD_").toIntOrNull()?.takeIf { it > 0 } ?: product.id
                val urlString = buildUrl(baseUrl, apiKey, "/stores/$validStoreId/products/$targetDocId")
                val jsonBody = """
                    {
                      "fields": {
                        "id": { "integerValue": "${if (targetDocId == canonicalDocId) product.id else docNumericId}" },
                        "docId": { "stringValue": "$targetDocId" },
                        "name": { "stringValue": "${escapeJson(product.name)}" },
                        "hotPrice": { "doubleValue": ${product.hotPrice} },
                        "icedPrice": { "doubleValue": ${product.icedPrice} },
                        "category": { "stringValue": "${escapeJson(product.category)}" },
                        "storeId": { "stringValue": "${escapeJson(validStoreId)}" },
                        "updatedAt": { "integerValue": "$nowTs" }
                      }
                    }
                """.trimIndent()
                val ok = sendHttpRequest("PATCH", urlString, jsonBody, effectiveKey)
                if (ok) {
                    anySuccess = true
                    observedProductDocs[targetDocId] = ParsedProductDoc(
                        docId = targetDocId,
                        product = product.copy(id = if (targetDocId == canonicalDocId) product.id else docNumericId),
                        updatedAt = nowTs
                    )
                }
            }
            anySuccess
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    suspend fun deleteProductFromFirestore(
        productId: Int,
        storeId: String = "STORE_MAIN_01",
        apiKey: String = REAL_API_KEY,
        baseUrl: String = REAL_FIRESTORE_URL,
        productName: String = ""
    ): Boolean = withContext(Dispatchers.IO) {
        try {
            val validStoreId = if (storeId.isBlank()) "STORE_MAIN_01" else storeId.trim()
            val effectiveKey = getEffectiveApiKey(apiKey)

            val targetDocIds = linkedSetOf("PROD_$productId")
            observedProductDocs.values.forEach { observed ->
                val sameId = productId > 0 && observed.product.id == productId
                val sameName = productName.isNotBlank() && observed.product.name.trim().equals(productName.trim(), ignoreCase = true)
                if ((sameId || sameName) && observed.docId.isNotBlank()) {
                    targetDocIds.add(observed.docId)
                }
            }

            var allOk = true
            targetDocIds.forEach { targetDocId ->
                val urlString = buildUrl(baseUrl, apiKey, "/stores/$validStoreId/products/$targetDocId")
                val ok = sendHttpRequest("DELETE", urlString, null, effectiveKey)
                if (ok) {
                    observedProductDocs.remove(targetDocId)
                } else {
                    allOk = false
                }
            }
            allOk
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    suspend fun fetchProductsFromFirestore(
        storeId: String = "STORE_MAIN_01",
        apiKey: String = REAL_API_KEY,
        baseUrl: String = REAL_FIRESTORE_URL
    ): List<Product>? = withContext(Dispatchers.IO) {
        try {
            val validStoreId = if (storeId.isBlank()) "STORE_MAIN_01" else storeId.trim()
            val docBlocks = fetchAllFirestoreDocuments(baseUrl, apiKey, "/stores/$validStoreId/products")
                ?: return@withContext null

            val parsedDocs = docBlocks.mapNotNull { parseProductDoc(it) }
            observedProductDocs.clear()
            parsedDocs.forEach { observedProductDocs[it.docId] = it }
            deduplicateProducts(parsedDocs)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    // ==========================================
    // 4. CATEGORIES SYNC
    // ==========================================

    suspend fun syncCategoryToFirestore(
        category: CategoryItem,
        storeId: String = "STORE_MAIN_01",
        apiKey: String = REAL_API_KEY,
        baseUrl: String = REAL_FIRESTORE_URL,
        oldName: String = ""
    ): Boolean = withContext(Dispatchers.IO) {
        try {
            val validStoreId = if (storeId.isBlank()) "STORE_MAIN_01" else storeId.trim()
            val canonicalDocId = "CAT_${category.id}"
            val effectiveKey = getEffectiveApiKey(apiKey)
            val nowTs = System.currentTimeMillis()

            val targetDocIds = linkedSetOf(canonicalDocId)
            observedCategoryDocs.values.forEach { observed ->
                val sameId = observed.category.id == category.id
                val sameName = observed.category.name.trim().equals(category.name.trim(), ignoreCase = true)
                val sameOldName = oldName.isNotBlank() && observed.category.name.trim().equals(oldName.trim(), ignoreCase = true)
                if ((sameId || sameName || sameOldName) && observed.docId.isNotBlank()) {
                    targetDocIds.add(observed.docId)
                }
            }

            var anySuccess = false
            targetDocIds.forEach { targetDocId ->
                val docNumericId = targetDocId.removePrefix("CAT_").toIntOrNull()?.takeIf { it > 0 } ?: category.id
                val urlString = buildUrl(baseUrl, apiKey, "/stores/$validStoreId/categories/$targetDocId")
                val jsonBody = """
                    {
                      "fields": {
                        "id": { "integerValue": "${if (targetDocId == canonicalDocId) category.id else docNumericId}" },
                        "docId": { "stringValue": "$targetDocId" },
                        "name": { "stringValue": "${escapeJson(category.name)}" },
                        "sortOrder": { "integerValue": "${category.sortOrder}" },
                        "storeId": { "stringValue": "${escapeJson(validStoreId)}" },
                        "updatedAt": { "integerValue": "$nowTs" }
                      }
                    }
                """.trimIndent()
                val ok = sendHttpRequest("PATCH", urlString, jsonBody, effectiveKey)
                if (ok) {
                    anySuccess = true
                    observedCategoryDocs[targetDocId] = ParsedCategoryDoc(
                        docId = targetDocId,
                        category = category.copy(id = if (targetDocId == canonicalDocId) category.id else docNumericId),
                        updatedAt = nowTs
                    )
                }
            }
            anySuccess
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    suspend fun deleteCategoryFromFirestore(
        categoryId: Int,
        storeId: String = "STORE_MAIN_01",
        apiKey: String = REAL_API_KEY,
        baseUrl: String = REAL_FIRESTORE_URL,
        categoryName: String = ""
    ): Boolean = withContext(Dispatchers.IO) {
        try {
            val validStoreId = if (storeId.isBlank()) "STORE_MAIN_01" else storeId.trim()
            val effectiveKey = getEffectiveApiKey(apiKey)

            val targetDocIds = linkedSetOf("CAT_$categoryId")
            observedCategoryDocs.values.forEach { observed ->
                val sameId = categoryId > 0 && observed.category.id == categoryId
                val sameName = categoryName.isNotBlank() && observed.category.name.trim().equals(categoryName.trim(), ignoreCase = true)
                if ((sameId || sameName) && observed.docId.isNotBlank()) {
                    targetDocIds.add(observed.docId)
                }
            }

            var allOk = true
            targetDocIds.forEach { targetDocId ->
                val urlString = buildUrl(baseUrl, apiKey, "/stores/$validStoreId/categories/$targetDocId")
                val ok = sendHttpRequest("DELETE", urlString, null, effectiveKey)
                if (ok) {
                    observedCategoryDocs.remove(targetDocId)
                } else {
                    allOk = false
                }
            }
            allOk
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    suspend fun fetchCategoriesFromFirestore(
        storeId: String = "STORE_MAIN_01",
        apiKey: String = REAL_API_KEY,
        baseUrl: String = REAL_FIRESTORE_URL
    ): List<CategoryItem>? = withContext(Dispatchers.IO) {
        try {
            val validStoreId = if (storeId.isBlank()) "STORE_MAIN_01" else storeId.trim()
            val docBlocks = fetchAllFirestoreDocuments(baseUrl, apiKey, "/stores/$validStoreId/categories")
                ?: return@withContext null

            val parsedDocs = docBlocks.mapNotNull { parseCategoryDoc(it) }
            observedCategoryDocs.clear()
            parsedDocs.forEach { observedCategoryDocs[it.docId] = it }
            deduplicateCategories(parsedDocs)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    // ==========================================
    // 5. INVENTORY MATERIALS SYNC
    // ==========================================

    suspend fun syncInventoryItemToFirestore(
        item: RawMaterialItem,
        storeId: String = "STORE_MAIN_01",
        apiKey: String = REAL_API_KEY,
        baseUrl: String = REAL_FIRESTORE_URL
    ): Boolean = withContext(Dispatchers.IO) {
        try {
            val validStoreId = if (storeId.isBlank()) "STORE_MAIN_01" else storeId.trim()
            val docId = "INV_${item.id}"
            val effectiveKey = getEffectiveApiKey(apiKey)
            val urlString = buildUrl(baseUrl, apiKey, "/stores/$validStoreId/inventory/$docId")

            val jsonBody = """
                {
                  "fields": {
                    "id": { "integerValue": "${item.id}" },
                    "docId": { "stringValue": "$docId" },
                    "name": { "stringValue": "${escapeJson(item.name)}" },
                    "stock": { "doubleValue": ${item.stockQty} },
                    "unit": { "stringValue": "${escapeJson(item.unit)}" },
                    "minStockAlert": { "doubleValue": ${item.minStockAlert} },
                    "sku": { "stringValue": "${escapeJson(item.sku)}" },
                    "category": { "stringValue": "${escapeJson(item.category)}" },
                    "unitCost": { "doubleValue": ${item.costPrice} },
                    "storeId": { "stringValue": "${escapeJson(validStoreId)}" }
                  }
                }
            """.trimIndent()

            sendHttpRequest("PATCH", urlString, jsonBody, effectiveKey)
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    suspend fun deleteInventoryItemFromFirestore(
        itemId: Int,
        storeId: String = "STORE_MAIN_01",
        apiKey: String = REAL_API_KEY,
        baseUrl: String = REAL_FIRESTORE_URL
    ): Boolean = withContext(Dispatchers.IO) {
        try {
            val validStoreId = if (storeId.isBlank()) "STORE_MAIN_01" else storeId.trim()
            val docId = "INV_$itemId"
            val effectiveKey = getEffectiveApiKey(apiKey)
            val urlString = buildUrl(baseUrl, apiKey, "/stores/$validStoreId/inventory/$docId")
            sendHttpRequest("DELETE", urlString, null, effectiveKey)
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    suspend fun fetchInventoryFromFirestore(
        storeId: String = "STORE_MAIN_01",
        apiKey: String = REAL_API_KEY,
        baseUrl: String = REAL_FIRESTORE_URL
    ): List<RawMaterialItem>? = withContext(Dispatchers.IO) {
        val resultList = mutableListOf<RawMaterialItem>()
        try {
            val validStoreId = if (storeId.isBlank()) "STORE_MAIN_01" else storeId.trim()
            val docBlocks = fetchAllFirestoreDocuments(baseUrl, apiKey, "/stores/$validStoreId/inventory")
                ?: return@withContext null

            docBlocks.forEach { docJson ->
                parseInventoryDoc(docJson)?.let { item ->
                    val isDuplicate = resultList.any { it.id == item.id || it.name.trim().equals(item.name, ignoreCase = true) }
                    if (!isDuplicate) {
                        resultList.add(item)
                    }
                }
            }
            resultList.sortBy { it.name }
            resultList
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    // ==========================================
    // 6. RECIPE & PACKAGING BOM SYNC
    // ==========================================

    suspend fun syncRecipeBOMToFirestore(
        bom: RecipeBOMItem,
        storeId: String = "STORE_MAIN_01",
        apiKey: String = REAL_API_KEY,
        baseUrl: String = REAL_FIRESTORE_URL
    ): Boolean = withContext(Dispatchers.IO) {
        try {
            val validStoreId = if (storeId.isBlank()) "STORE_MAIN_01" else storeId.trim()
            val docId = "BOM_${bom.id}"
            val effectiveKey = getEffectiveApiKey(apiKey)
            val urlString = buildUrl(baseUrl, apiKey, "/stores/$validStoreId/recipe_bom/$docId")

            val jsonBody = """
                {
                  "fields": {
                    "id": { "integerValue": "${bom.id}" },
                    "docId": { "stringValue": "$docId" },
                    "productId": { "integerValue": "${bom.productId}" },
                    "productName": { "stringValue": "${escapeJson(bom.productName)}" },
                    "inventoryId": { "integerValue": "${bom.inventoryId}" },
                    "inventoryName": { "stringValue": "${escapeJson(bom.inventoryName)}" },
                    "requiredQty": { "doubleValue": ${bom.requiredQty} },
                    "variantType": { "stringValue": "${escapeJson(bom.variantType)}" },
                    "storeId": { "stringValue": "${escapeJson(validStoreId)}" }
                  }
                }
            """.trimIndent()

            sendHttpRequest("PATCH", urlString, jsonBody, effectiveKey)
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    suspend fun deleteRecipeBOMFromFirestore(
        bomId: Int,
        storeId: String = "STORE_MAIN_01",
        apiKey: String = REAL_API_KEY,
        baseUrl: String = REAL_FIRESTORE_URL
    ): Boolean = withContext(Dispatchers.IO) {
        try {
            val validStoreId = if (storeId.isBlank()) "STORE_MAIN_01" else storeId.trim()
            val docId = "BOM_$bomId"
            val effectiveKey = getEffectiveApiKey(apiKey)
            val urlString = buildUrl(baseUrl, apiKey, "/stores/$validStoreId/recipe_bom/$docId")
            sendHttpRequest("DELETE", urlString, null, effectiveKey)
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    suspend fun fetchRecipeBOMFromFirestore(
        storeId: String = "STORE_MAIN_01",
        apiKey: String = REAL_API_KEY,
        baseUrl: String = REAL_FIRESTORE_URL
    ): List<RecipeBOMItem>? = withContext(Dispatchers.IO) {
        val resultList = mutableListOf<RecipeBOMItem>()
        try {
            val validStoreId = if (storeId.isBlank()) "STORE_MAIN_01" else storeId.trim()
            val docBlocks = fetchAllFirestoreDocuments(baseUrl, apiKey, "/stores/$validStoreId/recipe_bom")
                ?: return@withContext null

            docBlocks.forEach { docJson ->
                parseRecipeBomDoc(docJson)?.let { bom ->
                    val realId = if (bom.id > 0) bom.id else ((resultList.maxOfOrNull { it.id } ?: 0) + 1)
                    resultList.add(bom.copy(id = realId))
                }
            }
            resultList
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    // ==========================================
    // 7. USERS & THEME PREFERENCES SYNC
    // ==========================================

    suspend fun syncUserToFirestore(
        user: User,
        storeId: String = "STORE_MAIN_01",
        apiKey: String = REAL_API_KEY,
        baseUrl: String = REAL_FIRESTORE_URL
    ): Boolean = withContext(Dispatchers.IO) {
        try {
            val validStoreId = if (storeId.isBlank()) "STORE_MAIN_01" else storeId.trim()
            val docId = "USER_${user.username.trim().lowercase(Locale.US)}"
            val effectiveKey = getEffectiveApiKey(apiKey)
            val urlString = buildUrl(baseUrl, apiKey, "/stores/$validStoreId/users/$docId")

            val jsonBody = """
                {
                  "fields": {
                    "id": { "integerValue": "${user.id}" },
                    "docId": { "stringValue": "$docId" },
                    "username": { "stringValue": "${escapeJson(user.username.trim())}" },
                    "passwordHash": { "stringValue": "${escapeJson(user.passwordHash)}" },
                    "role": { "stringValue": "${escapeJson(user.role)}" },
                    "fullName": { "stringValue": "${escapeJson(user.fullName)}" },
                    "themeAccent": { "stringValue": "${escapeJson(user.themeAccent)}" },
                    "themeMode": { "stringValue": "${escapeJson(user.themeMode)}" },
                    "storeId": { "stringValue": "${escapeJson(validStoreId)}" }
                  }
                }
            """.trimIndent()

            sendHttpRequest("PATCH", urlString, jsonBody, effectiveKey)
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    suspend fun saveUserThemeToFirestore(
        username: String,
        themeAccent: String,
        themeMode: String,
        storeId: String = "STORE_MAIN_01",
        apiKey: String = REAL_API_KEY,
        baseUrl: String = REAL_FIRESTORE_URL
    ): Boolean = withContext(Dispatchers.IO) {
        try {
            if (username.isBlank()) return@withContext false
            val validStoreId = if (storeId.isBlank()) "STORE_MAIN_01" else storeId.trim()
            val docId = "USER_${username.trim().lowercase(Locale.US)}"
            val effectiveKey = getEffectiveApiKey(apiKey)
            val urlString = buildUrl(
                baseUrl,
                apiKey,
                "/stores/$validStoreId/users/$docId?updateMask.fieldPaths=themeAccent&updateMask.fieldPaths=themeMode"
            )

            val jsonBody = """
                {
                  "fields": {
                    "themeAccent": { "stringValue": "${escapeJson(themeAccent)}" },
                    "themeMode": { "stringValue": "${escapeJson(themeMode)}" }
                  }
                }
            """.trimIndent()

            sendHttpRequest("PATCH", urlString, jsonBody, effectiveKey)
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    suspend fun deleteUserFromFirestore(
        username: String,
        storeId: String = "STORE_MAIN_01",
        apiKey: String = REAL_API_KEY,
        baseUrl: String = REAL_FIRESTORE_URL
    ): Boolean = withContext(Dispatchers.IO) {
        try {
            if (username.isBlank()) return@withContext false
            val validStoreId = if (storeId.isBlank()) "STORE_MAIN_01" else storeId.trim()
            val docId = "USER_${username.trim().lowercase(Locale.US)}"
            val effectiveKey = getEffectiveApiKey(apiKey)
            val urlString = buildUrl(baseUrl, apiKey, "/stores/$validStoreId/users/$docId")
            sendHttpRequest("DELETE", urlString, null, effectiveKey)
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    suspend fun fetchUsersFromFirestore(
        storeId: String = "STORE_MAIN_01",
        apiKey: String = REAL_API_KEY,
        baseUrl: String = REAL_FIRESTORE_URL
    ): List<User>? = withContext(Dispatchers.IO) {
        val resultList = mutableListOf<User>()
        try {
            val validStoreId = if (storeId.isBlank()) "STORE_MAIN_01" else storeId.trim()
            val docBlocks = fetchAllFirestoreDocuments(baseUrl, apiKey, "/stores/$validStoreId/users")
                ?: return@withContext null

            docBlocks.forEach { docJson ->
                parseUserDoc(docJson)?.let { u ->
                    if (resultList.none { it.username.equals(u.username, ignoreCase = true) }) {
                        resultList.add(u)
                    }
                }
            }
            resultList.sortBy { it.username }
            resultList
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    // ==========================================
    // HTTP & JSON PARSING HELPERS
    // ==========================================

    @Volatile
    private var cachedJava11Client: Any? = null

    private fun getJava11HttpClient(): Any? {
        cachedJava11Client?.let { return it }
        return try {
            val httpClientClass = Class.forName("java.net.http.HttpClient")
            val newBuilderMethod = httpClientClass.getMethod("newBuilder")
            val builder = newBuilderMethod.invoke(null)
            val builderClass = builder.javaClass
            builderClass.getMethod("connectTimeout", java.time.Duration::class.java)
                .invoke(builder, java.time.Duration.ofSeconds(10))
            val client = builderClass.getMethod("build").invoke(builder)
            cachedJava11Client = client
            client
        } catch (_: Throwable) {
            null
        }
    }

    private fun sendViaJava11HttpClient(
        method: String,
        urlString: String,
        jsonBody: String?,
        apiKey: String
    ): Pair<Int, String>? {
        return try {
            val client = getJava11HttpClient() ?: return null
            val httpClientClass = Class.forName("java.net.http.HttpClient")
            val httpRequestClass = Class.forName("java.net.http.HttpRequest")
            val requestBuilderClass = Class.forName("java.net.http.HttpRequest\$Builder")
            val bodyPublisherClass = Class.forName("java.net.http.HttpRequest\$BodyPublisher")
            val bodyPublishersClass = Class.forName("java.net.http.HttpRequest\$BodyPublishers")
            val bodyHandlerClass = Class.forName("java.net.http.HttpResponse\$BodyHandler")
            val bodyHandlersClass = Class.forName("java.net.http.HttpResponse\$BodyHandlers")
            val httpResponseClass = Class.forName("java.net.http.HttpResponse")

            val builder = httpRequestClass
                .getMethod("newBuilder", java.net.URI::class.java)
                .invoke(null, java.net.URI.create(urlString))

            requestBuilderClass.getMethod("timeout", java.time.Duration::class.java)
                .invoke(builder, java.time.Duration.ofSeconds(12))
            requestBuilderClass.getMethod("header", String::class.java, String::class.java)
                .invoke(builder, "User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) InfusionPOS-Desktop/1.0")
            requestBuilderClass.getMethod("header", String::class.java, String::class.java)
                .invoke(builder, "Accept", "application/json")

            if (apiKey.isNotBlank() && !urlString.contains("firestore.googleapis.com")) {
                if (apiKey.startsWith("Bearer ", ignoreCase = true)) {
                    requestBuilderClass.getMethod("header", String::class.java, String::class.java)
                        .invoke(builder, "Authorization", apiKey)
                } else if (!urlString.contains("key=")) {
                    requestBuilderClass.getMethod("header", String::class.java, String::class.java)
                        .invoke(builder, "X-Api-Key", apiKey)
                }
            }

            val publisher = if (jsonBody != null) {
                requestBuilderClass.getMethod("header", String::class.java, String::class.java)
                    .invoke(builder, "Content-Type", "application/json; charset=UTF-8")
                bodyPublishersClass
                    .getMethod("ofString", String::class.java, java.nio.charset.Charset::class.java)
                    .invoke(null, jsonBody, StandardCharsets.UTF_8)
            } else {
                bodyPublishersClass.getMethod("noBody").invoke(null)
            }

            requestBuilderClass
                .getMethod("method", String::class.java, bodyPublisherClass)
                .invoke(builder, method.uppercase(Locale.US), publisher)

            val request = requestBuilderClass.getMethod("build").invoke(builder)
            val bodyHandler = bodyHandlersClass
                .getMethod("ofString", java.nio.charset.Charset::class.java)
                .invoke(null, StandardCharsets.UTF_8)

            val response = httpClientClass
                .getMethod("send", httpRequestClass, bodyHandlerClass)
                .invoke(client, request, bodyHandler)

            val statusCode = httpResponseClass.getMethod("statusCode").invoke(response) as Int
            val body = httpResponseClass.getMethod("body").invoke(response) as? String ?: ""
            Pair(statusCode, body)
        } catch (e: Throwable) {
            println("Java11 HttpClient $method fallback for $urlString: ${e.message}")
            null
        }
    }

    private fun fetchHttpGet(urlString: String, apiKey: String = ""): String? {
        val java11Result = sendViaJava11HttpClient("GET", urlString, null, apiKey)
        if (java11Result != null) {
            val (code, body) = java11Result
            return if (code in 200..299) {
                lastSyncError = null
                quotaBackoffUntilMs = 0L
                body
            } else {
                recordHttpFailure(code, body)
                println("HTTP GET Error ($code) for $urlString: $body")
                null
            }
        }

        var conn: HttpURLConnection? = null
        return try {
            val url = URL(urlString)
            conn = url.openConnection() as HttpURLConnection
            conn.requestMethod = "GET"
            conn.connectTimeout = 10000
            conn.readTimeout = 10000
            conn.useCaches = false

            conn.setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) InfusionPOS-Desktop/1.0")
            conn.setRequestProperty("Accept", "application/json")

            if (apiKey.isNotBlank() && !urlString.contains("firestore.googleapis.com")) {
                if (apiKey.startsWith("Bearer ", ignoreCase = true)) {
                    conn.setRequestProperty("Authorization", apiKey)
                } else if (!urlString.contains("key=")) {
                    conn.setRequestProperty("X-Api-Key", apiKey)
                }
            }

            val code = conn.responseCode
            if (code in 200..299) {
                lastSyncError = null
                quotaBackoffUntilMs = 0L
                conn.inputStream.bufferedReader(StandardCharsets.UTF_8).use { it.readText() }
            } else {
                val err = conn.errorStream?.bufferedReader(StandardCharsets.UTF_8)?.use { it.readText() }
                recordHttpFailure(code, err)
                println("HTTP GET Error ($code) for $urlString: $err")
                null
            }
        } catch (e: Exception) {
            lastSyncError = "Network error: ${e.message ?: "Connection failed"}"
            println("HTTP GET Exception for $urlString: ${e.message}")
            e.printStackTrace()
            null
        } finally {
            conn?.disconnect()
        }
    }

    private fun sendHttpRequest(method: String, urlString: String, jsonBody: String?, apiKey: String = ""): Boolean {
        val java11Result = sendViaJava11HttpClient(method, urlString, jsonBody, apiKey)
        if (java11Result != null) {
            val (code, body) = java11Result
            return if (code in 200..299) {
                lastSyncError = null
                quotaBackoffUntilMs = 0L
                println("HTTP $method Success ($code) for $urlString")
                true
            } else {
                recordHttpFailure(code, body)
                println("HTTP $method Error ($code) for $urlString: $body")
                false
            }
        }

        var conn: HttpURLConnection? = null
        return try {
            val url = URL(urlString)
            conn = url.openConnection() as HttpURLConnection
            conn.connectTimeout = 10000
            conn.readTimeout = 10000
            conn.useCaches = false

            conn.setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) InfusionPOS-Desktop/1.0")
            conn.setRequestProperty("Accept", "application/json")

            if (method.equals("PATCH", ignoreCase = true)) {
                conn.requestMethod = "POST"
                conn.setRequestProperty("X-HTTP-Method-Override", "PATCH")
            } else {
                conn.requestMethod = method
            }

            if (apiKey.isNotBlank() && !urlString.contains("firestore.googleapis.com")) {
                if (apiKey.startsWith("Bearer ", ignoreCase = true)) {
                    conn.setRequestProperty("Authorization", apiKey)
                } else if (!urlString.contains("key=")) {
                    conn.setRequestProperty("X-Api-Key", apiKey)
                }
            }

            if (jsonBody != null) {
                conn.doOutput = true
                conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                val input = jsonBody.toByteArray(StandardCharsets.UTF_8)
                conn.outputStream.use { os ->
                    os.write(input, 0, input.size)
                }
            }

            val code = conn.responseCode
            if (code !in 200..299) {
                val err = conn.errorStream?.bufferedReader(StandardCharsets.UTF_8)?.use { it.readText() }
                recordHttpFailure(code, err)
                println("HTTP $method Error ($code) for $urlString: $err")
            } else {
                lastSyncError = null
                quotaBackoffUntilMs = 0L
                println("HTTP $method Success ($code) for $urlString")
            }
            code in 200..299
        } catch (e: Exception) {
            lastSyncError = "Network error: ${e.message ?: "Connection failed"}"
            println("HTTP $method Exception for $urlString: ${e.message}")
            e.printStackTrace()
            false
        } finally {
            conn?.disconnect()
        }
    }

    private val regexCache = java.util.concurrent.ConcurrentHashMap<String, Regex>()

    private fun getRegex(pattern: String, ignoreCase: Boolean = false): Regex {
        val key = "$pattern|$ignoreCase"
        return regexCache.computeIfAbsent(key) {
            if (ignoreCase) Regex(pattern, RegexOption.IGNORE_CASE) else Regex(pattern)
        }
    }

    private fun extractStringField(docJson: String, fieldName: String): String? {
        val fieldsJson = if (docJson.contains("\"fields\"")) {
            docJson.substringAfter("\"fields\"")
        } else {
            docJson
        }

        val firestorePattern = getRegex("""(?s)"$fieldName"\s*:\s*\{\s*"stringValue"\s*:\s*"((?:[^"\\]|\\.)*)"""")
        val matchFs = firestorePattern.find(fieldsJson)?.groupValues?.get(1)?.let { unescapeJson(it) }
        if (!matchFs.isNullOrBlank() && !matchFs.startsWith("projects/") && !matchFs.startsWith("databases/") && !matchFs.startsWith("stores/")) {
            return matchFs
        }

        val stdPattern = getRegex("""(?s)"$fieldName"\s*:\s*"((?:[^"\\]|\\.)*)"""")
        val matches = stdPattern.findAll(fieldsJson)
        for (m in matches) {
            val str = unescapeJson(m.groupValues.getOrNull(1) ?: "")
            if (str.isNotBlank() && !str.startsWith("projects/") && !str.startsWith("databases/") && !str.startsWith("stores/")) {
                return str
            }
        }
        return null
    }

    private fun extractIntField(docJson: String, fieldName: String): Int? {
        val fieldsJson = if (docJson.contains("\"fields\"")) {
            docJson.substringAfter("\"fields\"")
        } else {
            docJson
        }

        val firestorePattern = getRegex("""(?s)"$fieldName"\s*:\s*\{\s*"(?:integerValue|doubleValue|stringValue)"\s*:\s*"?([\d.]+)"?""", ignoreCase = true)
        val matchFs = firestorePattern.find(fieldsJson)?.groupValues?.get(1)?.toDoubleOrNull()?.toInt()
        if (matchFs != null && matchFs > 0) return matchFs

        val stdPattern = getRegex("""(?s)"$fieldName"\s*:\s*"?(\d+)"?""", ignoreCase = true)
        val matches = stdPattern.findAll(fieldsJson)
        for (m in matches) {
            val num = m.groupValues.getOrNull(1)?.toIntOrNull()
            if (num != null && num > 0) return num
        }
        return null
    }

    private fun extractIntFieldAllowZero(docJson: String, fieldName: String): Int? {
        val fieldsJson = if (docJson.contains("\"fields\"")) {
            docJson.substringAfter("\"fields\"")
        } else {
            docJson
        }

        val firestorePattern = getRegex("""(?s)"$fieldName"\s*:\s*\{\s*"(?:integerValue|doubleValue|stringValue)"\s*:\s*"?(-?[\d.]+)"?""", ignoreCase = true)
        val matchFs = firestorePattern.find(fieldsJson)?.groupValues?.get(1)?.toDoubleOrNull()?.toInt()
        if (matchFs != null) return matchFs

        val stdPattern = getRegex("""(?s)"$fieldName"\s*:\s*"?(-?\d+)"?""", ignoreCase = true)
        return stdPattern.find(fieldsJson)?.groupValues?.get(1)?.toIntOrNull()
    }

    private fun extractLongField(docJson: String, fieldName: String): Long? {
        val fieldsJson = if (docJson.contains("\"fields\"")) {
            docJson.substringAfter("\"fields\"")
        } else {
            docJson
        }

        val firestorePattern = getRegex("""(?s)"$fieldName"\s*:\s*\{\s*"(?:integerValue|doubleValue|stringValue)"\s*:\s*"?(\d+)"?""", ignoreCase = true)
        val matchFs = firestorePattern.find(fieldsJson)?.groupValues?.get(1)?.toLongOrNull()
        if (matchFs != null && matchFs > 0L) return matchFs

        val stdPattern = getRegex("""(?s)"$fieldName"\s*:\s*"?(\d+)"?""", ignoreCase = true)
        return stdPattern.find(fieldsJson)?.groupValues?.get(1)?.toLongOrNull()
    }

    private fun extractDoubleField(docJson: String, fieldName: String): Double? {
        val fieldsJson = if (docJson.contains("\"fields\"")) {
            docJson.substringAfter("\"fields\"")
        } else {
            docJson
        }

        val firestorePattern = getRegex("""(?s)"$fieldName"\s*:\s*\{\s*"(?:doubleValue|integerValue|stringValue)"\s*:\s*"?([\d.]+)"?""", ignoreCase = true)
        val matchFs = firestorePattern.find(fieldsJson)?.groupValues?.get(1)?.toDoubleOrNull()
        if (matchFs != null) return matchFs

        val stdPattern = getRegex("""(?s)"$fieldName"\s*:\s*"?([\d.]+)"?""", ignoreCase = true)
        return stdPattern.find(fieldsJson)?.groupValues?.get(1)?.toDoubleOrNull()
    }

    private fun extractBooleanField(docJson: String, fieldName: String): Boolean {
        val fieldsJson = if (docJson.contains("\"fields\"")) {
            docJson.substringAfter("\"fields\"")
        } else {
            docJson
        }

        val firestorePattern = getRegex("""(?s)"$fieldName"\s*:\s*\{\s*"booleanValue"\s*:\s*(true|false)""")
        val match = firestorePattern.find(fieldsJson)?.groupValues?.get(1)?.toBoolean()
        if (match != null) return match

        val stdPattern = getRegex("""(?s)"$fieldName"\s*:\s*(true|false)""")
        return stdPattern.find(fieldsJson)?.groupValues?.get(1)?.toBoolean() ?: false
    }

    internal fun parseOrderDoc(docJson: String): OrderHistoryItem {
        val cloudId = extractStringField(docJson, "id") ?: extractDocName(docJson)
        val idInt = extractIntField(docJson, "id")
            ?: extractDocNumber(docJson)
            ?: (abs(cloudId.hashCode()) % 1000000 + 1)

        val customerName = extractStringField(docJson, "customerName") ?: "Walk-in Customer"
        val itemsSummary = extractStringField(docJson, "itemsSummary") ?: ""
        val total = extractDoubleField(docJson, "totalAmount") ?: extractDoubleField(docJson, "total") ?: 0.0
        val paymentMethod = extractStringField(docJson, "paymentMethod") ?: "Cash"

        val rawTs = extractStringField(docJson, "dateFormatted") ?: extractStringField(docJson, "timestamp") ?: ""
        val tsNum = extractLongField(docJson, "timestamp") ?: rawTs.toLongOrNull() ?: 0L
        val dateFormatted = if (rawTs.isNotBlank() && !rawTs.all { it.isDigit() }) {
            rawTs
        } else if (tsNum > 0L) {
            try { SimpleDateFormat("yyyy-MM-dd hh:mm a", Locale.US).format(Date(tsNum)) } catch (_: Exception) { rawTs }
        } else {
            rawTs
        }

        val isVoided = extractBooleanField(docJson, "isVoided")
        val rawCashier = extractStringField(docJson, "cashierName") ?: "Admin"
        val terminalId = extractStringField(docJson, "terminalId") ?: ""
        val cleanedCashier = cleanCashierName(rawCashier)
        val displayCashier = if (terminalId.isNotBlank() && !cleanedCashier.contains(terminalId)) {
            "$cleanedCashier ($terminalId)"
        } else {
            cleanedCashier
        }
        val grossAmount = extractDoubleField(docJson, "grossAmount") ?: total
        val feePercentage = extractDoubleField(docJson, "feePercentage") ?: 0.0
        val feeAmount = extractDoubleField(docJson, "feeAmount") ?: 0.0
        val netAmount = extractDoubleField(docJson, "netAmount") ?: (grossAmount - feeAmount).coerceAtLeast(0.0)

        return OrderHistoryItem(
            id = idInt,
            customerName = customerName,
            itemsSummary = itemsSummary,
            total = total,
            paymentMethod = paymentMethod,
            timestamp = dateFormatted,
            isVoided = isVoided,
            cashierName = displayCashier,
            isSynced = true,
            cloudId = cloudId,
            grossAmount = grossAmount,
            feePercentage = feePercentage,
            feeAmount = feeAmount,
            netAmount = netAmount
        )
    }

    internal fun parsePendingOrderDoc(docJson: String): PendingOrder? {
        val rawId = extractIntFieldAllowZero(docJson, "id") ?: extractIntField(docJson, "id")
        val docNum = extractDocNumber(docJson)
        val docName = extractDocName(docJson)
        val idStr = extractStringField(docJson, "id") ?: docName

        val idInt = when {
            rawId != null && rawId > 0 -> rawId
            rawId != null && rawId < 0 -> abs(rawId)
            docNum != null && docNum > 0 -> docNum
            idStr.isNotBlank() -> abs(idStr.hashCode()).let { if (it == 0) 1 else it % 1000000 }
            else -> abs(docJson.hashCode()).let { if (it == 0) 1 else it % 1000000 }
        }

        val customerName = extractStringField(docJson, "customerName")
            ?: extractStringField(docJson, "customer_name")
            ?: "Walk-in"
        val rawCart = extractStringField(docJson, "rawCart")
            ?: extractStringField(docJson, "raw_cart")
            ?: ""
        val cartDataStr = extractStringField(docJson, "cartData")
            ?: extractStringField(docJson, "cart_data")
            ?: rawCart
        val total = extractDoubleField(docJson, "total")
            ?: extractDoubleField(docJson, "totalAmount")
            ?: extractDoubleField(docJson, "total_amount")
            ?: 0.0
        val ts = extractStringField(docJson, "timestamp")
            ?: extractStringField(docJson, "dateFormatted")
            ?: ""
        val cashierName = cleanCashierName(
            extractStringField(docJson, "cashierName")
                ?: extractStringField(docJson, "cashier_name")
                ?: "Admin"
        )

        return if (idInt > 0) {
            PendingOrder(
                id = idInt,
                customerName = customerName,
                timestamp = ts,
                rawCart = rawCart,
                totalAmount = total,
                cashierName = cashierName,
                cartData = cartDataStr
            )
        } else null
    }

    internal fun parseProductDoc(docJson: String): ParsedProductDoc? {
        val docId = extractDocName(docJson).ifBlank {
            extractStringField(docJson, "docId") ?: ""
        }
        val id = extractIntField(docJson, "id") ?: extractDocNumber(docJson) ?: 0
        var name = (extractStringField(docJson, "name")
            ?: extractStringField(docJson, "product_name")
            ?: extractStringField(docJson, "productName")
            ?: extractStringField(docJson, "title")
            ?: "").trim()

        var category = (extractStringField(docJson, "category")
            ?: extractStringField(docJson, "category_name")
            ?: extractStringField(docJson, "categoryName")
            ?: extractStringField(docJson, "cat")
            ?: "Classic Coffee").trim()

        if (name.contains("قهوة") || name.contains("تركي") || name == "قهوة تركي") {
            name = "Turkish Coffee"
            if (category == "Non-Coffee" || category.isBlank()) {
                category = "Classic Coffee"
            }
        }

        val hotPrice = extractDoubleField(docJson, "hotPrice")
            ?: extractDoubleField(docJson, "hot_price")
            ?: extractDoubleField(docJson, "priceHot")
            ?: extractDoubleField(docJson, "price_hot")
            ?: extractDoubleField(docJson, "price")
            ?: extractDoubleField(docJson, "unitPrice")
            ?: extractDoubleField(docJson, "unit_price")
            ?: extractDoubleField(docJson, "cost")
            ?: 0.0

        val icedPrice = extractDoubleField(docJson, "icedPrice")
            ?: extractDoubleField(docJson, "iced_price")
            ?: extractDoubleField(docJson, "priceIced")
            ?: extractDoubleField(docJson, "price_iced")
            ?: extractDoubleField(docJson, "price")
            ?: hotPrice

        if (name.isBlank() || name.startsWith("PROD_") || name.startsWith("CAT_") || name.startsWith("projects/") || name.startsWith("databases/") || name.startsWith("stores/")) {
            return null
        }

        val realId = if (id > 0) id else (extractDocNumber(docJson) ?: (abs(name.lowercase(Locale.US).hashCode()) % 100000 + 1))
        val effectiveDocId = docId.ifBlank { "PROD_$realId" }
        val updatedAt = extractLongField(docJson, "updatedAt") ?: extractUpdateTimeMillis(docJson)
        return ParsedProductDoc(
            docId = effectiveDocId,
            product = Product(realId, name, category, hotPrice, icedPrice),
            updatedAt = updatedAt
        )
    }

    internal fun deduplicateProducts(docs: Collection<ParsedProductDoc>): List<Product> {
        val bestByKey = linkedMapOf<String, ParsedProductDoc>()
        for (doc in docs) {
            val key = doc.product.name.trim().lowercase(Locale.US)
            val existing = bestByKey[key]
            if (existing == null) {
                bestByKey[key] = doc
            } else {
                val replace = when {
                    doc.updatedAt != existing.updatedAt -> doc.updatedAt > existing.updatedAt
                    doc.docId == "PROD_${doc.product.id}" && existing.docId != "PROD_${existing.product.id}" -> true
                    else -> doc.product.id < existing.product.id
                }
                if (replace) {
                    bestByKey[key] = doc
                }
            }
        }
        return bestByKey.values.map { it.product }
    }

    internal fun parseCategoryDoc(docJson: String): ParsedCategoryDoc? {
        val docId = extractDocName(docJson).ifBlank {
            extractStringField(docJson, "docId") ?: ""
        }
        val id = extractIntField(docJson, "id") ?: extractDocNumber(docJson) ?: 0
        val name = (extractStringField(docJson, "name")
            ?: extractStringField(docJson, "categoryName")
            ?: extractStringField(docJson, "title")
            ?: "").trim()

        if (name.isBlank() || name.startsWith("CAT_") || name.startsWith("PROD_") || name.startsWith("projects/") || name.startsWith("databases/") || name.startsWith("stores/")) {
            return null
        }

        val realId = if (id > 0) id else (extractDocNumber(docJson) ?: (abs(name.lowercase(Locale.US).hashCode()) % 100000 + 1))
        val sortOrder = extractIntFieldAllowZero(docJson, "sortOrder") ?: realId
        val effectiveDocId = docId.ifBlank { "CAT_$realId" }
        val updatedAt = extractLongField(docJson, "updatedAt") ?: extractUpdateTimeMillis(docJson)
        return ParsedCategoryDoc(
            docId = effectiveDocId,
            category = CategoryItem(realId, name, sortOrder),
            updatedAt = updatedAt
        )
    }

    internal fun deduplicateCategories(docs: Collection<ParsedCategoryDoc>): List<CategoryItem> {
        val bestByKey = linkedMapOf<String, ParsedCategoryDoc>()
        for (doc in docs) {
            val key = doc.category.name.trim().lowercase(Locale.US)
            val existing = bestByKey[key]
            if (existing == null) {
                bestByKey[key] = doc
            } else {
                val replace = when {
                    doc.updatedAt != existing.updatedAt -> doc.updatedAt > existing.updatedAt
                    doc.docId == "CAT_${doc.category.id}" && existing.docId != "CAT_${existing.category.id}" -> true
                    else -> doc.category.sortOrder < existing.category.sortOrder
                }
                if (replace) {
                    bestByKey[key] = doc
                }
            }
        }
        return bestByKey.values
            .map { it.category }
            .sortedWith(compareBy<CategoryItem> { it.sortOrder }.thenBy { it.name })
    }

    internal fun parseInventoryDoc(docJson: String): RawMaterialItem? {
        val id = extractIntField(docJson, "id") ?: extractDocNumber(docJson) ?: 0
        val name = (extractStringField(docJson, "name") ?: "").trim()
        if (name.isBlank() || name.startsWith("INV_") || name.startsWith("projects/")) return null

        val realId = if (id > 0) id else (abs(name.lowercase(Locale.US).hashCode()) % 100000 + 1)
        val stock = extractDoubleField(docJson, "stock") ?: 0.0
        val unit = extractStringField(docJson, "unit") ?: "pcs"
        val minStockAlert = extractDoubleField(docJson, "minStockAlert") ?: 10.0
        val sku = extractStringField(docJson, "sku") ?: ""
        val category = extractStringField(docJson, "category") ?: "Raw Ingredients"
        val unitCost = extractDoubleField(docJson, "unitCost") ?: 0.0

        return RawMaterialItem(
            id = realId,
            name = name,
            stockQty = stock,
            unit = unit,
            minStockAlert = minStockAlert,
            category = category,
            costPrice = unitCost,
            sku = sku
        )
    }

    internal fun parseRecipeBomDoc(docJson: String): RecipeBOMItem? {
        val id = extractIntField(docJson, "id") ?: extractDocNumber(docJson) ?: 0
        val productId = extractIntField(docJson, "productId") ?: extractIntField(docJson, "product_id") ?: 0
        val productName = (extractStringField(docJson, "productName") ?: "").trim()
        val inventoryId = extractIntField(docJson, "inventoryId") ?: extractIntField(docJson, "inventory_id") ?: 0
        val inventoryName = (extractStringField(docJson, "inventoryName") ?: "").trim()
        val requiredQty = extractDoubleField(docJson, "requiredQty") ?: extractDoubleField(docJson, "required_qty") ?: 0.0
        val variantType = extractStringField(docJson, "variantType") ?: extractStringField(docJson, "variant_type") ?: "All"

        if ((productId <= 0 && productName.isBlank()) || (inventoryId <= 0 && inventoryName.isBlank())) {
            return null
        }
        val realId = if (id > 0) id else (abs("${productId}_${inventoryId}_${variantType}".hashCode()) % 100000 + 1)
        return RecipeBOMItem(
            id = realId,
            productId = productId,
            productName = productName,
            inventoryId = inventoryId,
            inventoryName = inventoryName,
            requiredQty = requiredQty,
            unit = "",
            variantType = variantType
        )
    }

    internal fun parseUserDoc(docJson: String): User? {
        val id = extractIntField(docJson, "id") ?: extractDocNumber(docJson) ?: 0
        val username = (extractStringField(docJson, "username") ?: "").trim()
        if (username.isBlank() || username.startsWith("USER_") || username.startsWith("projects/")) return null

        val realId = if (id > 0) id else (abs(username.lowercase(Locale.US).hashCode()) % 100000 + 1)
        val passwordHash = extractStringField(docJson, "passwordHash") ?: ""
        val role = extractStringField(docJson, "role") ?: "Cashier"
        val fullName = extractStringField(docJson, "fullName") ?: username
        val themeAccent = extractStringField(docJson, "themeAccent") ?: "CLASSIC_DARK"
        val themeMode = extractStringField(docJson, "themeMode") ?: "LIGHT"

        return User(
            id = realId,
            username = username,
            role = role,
            fullName = fullName,
            themeAccent = themeAccent,
            themeMode = themeMode,
            passwordHash = passwordHash
        )
    }

    private fun extractUpdateTimeMillis(docJson: String): Long {
        val tsStr = Regex("""(?s)"updateTime"\s*:\s*"([^"]+)"""").find(docJson)?.groupValues?.get(1) ?: return 0L
        return try {
            Instant.parse(tsStr).toEpochMilli()
        } catch (_: Exception) {
            0L
        }
    }

    internal fun extractDocName(docJson: String): String {
        val pattern = Regex("""(?s)"name"\s*:\s*"[^"]*?/([^/"]+)"""")
        return pattern.find(docJson)?.groupValues?.get(1) ?: ""
    }

    private fun extractDocNumber(docJson: String): Int? {
        val name = extractDocName(docJson)
        val pattern = Regex("""(\d+)""")
        return pattern.find(name)?.groupValues?.get(1)?.toIntOrNull()
    }

    private fun escapeJson(str: String): String {
        return str.replace("\\", "\\\\")
            .replace("\"", "\\\"")
            .replace("\n", "\\n")
            .replace("\r", "\\r")
            .replace("\t", "\\t")
    }

    private fun unescapeJson(str: String): String {
        return str.replace("\\\"", "\"")
            .replace("\\n", "\n")
            .replace("\\r", "\r")
            .replace("\\t", "\t")
            .replace("\\\\", "\\")
    }
}
