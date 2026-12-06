package com.example.infusion_pos.shared.sync

import com.example.infusion_pos.shared.models.CategoryItem
import com.example.infusion_pos.shared.models.OrderHistoryItem
import com.example.infusion_pos.shared.models.PendingOrder
import com.example.infusion_pos.shared.models.Product
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL
import java.nio.charset.StandardCharsets
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs

object DesktopFirestoreSync {
    private const val REAL_FIRESTORE_URL = "https://firestore.googleapis.com/v1/projects/infusion-pos/databases/(default)/documents"
    private const val REAL_API_KEY = "AIzaSyAJoIWx797BDFV_isY3vKcvwScQR44fRRs"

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

        val queryParams = "pageSize=300"
        val paramString = "$separator$queryParams"
        val keySeparator = "&"

        return if (effectiveUrl.contains("firestore.googleapis.com") && !effectiveKey.startsWith("Bearer", ignoreCase = true)) {
            "$effectiveUrl$cleanPath$paramString${keySeparator}key=$effectiveKey"
        } else {
            "$effectiveUrl$cleanPath$paramString"
        }
    }

    private fun splitFirestoreDocuments(jsonResponse: String): List<String> {
        if (jsonResponse.isBlank()) return emptyList()

        val docMarkerRegex = Regex("""(?=\s*\{\s*"name"\s*:\s*"(?:projects|databases|stores)/)|\{\s*"name"\s*:\s*"(?:projects|databases|stores)/""")
        val blocksByMarker = jsonResponse.split(docMarkerRegex).filter {
            it.contains("fields") || it.contains("stringValue") || it.contains("integerValue") || it.contains("doubleValue")
        }
        if (blocksByMarker.isNotEmpty()) {
            return blocksByMarker
        }

        val timeMarkerRegex = Regex("""(?=\s*"(?:createTime|updateTime)"\s*:)""")
        val blocksByTime = jsonResponse.split(timeMarkerRegex).filter {
            it.contains("fields") || it.contains("stringValue") || it.contains("integerValue") || it.contains("doubleValue")
        }
        if (blocksByTime.isNotEmpty()) {
            return blocksByTime
        }

        return jsonResponse.split(Regex("""(?=\s*\{\s*"id"\s*:)""")).filter { it.contains("id") || it.contains("name") }
    }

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

            val endpoints = listOf(
                buildUrl(baseUrl, apiKey, "/stores/$validStoreId/transactions/$saleId"),
                buildUrl(baseUrl, apiKey, "/stores/$validStoreId/orders/$saleId")
            )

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

            var success = false
            endpoints.forEach { urlString ->
                if (sendHttpRequest("PATCH", urlString, jsonBody, effectiveKey)) {
                    success = true
                }
            }
            success
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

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
    ): List<PendingOrder> = withContext(Dispatchers.IO) {
        val resultList = mutableListOf<PendingOrder>()
        try {
            val validStoreId = if (storeId.isBlank()) "STORE_MAIN_01" else storeId.trim()
            val effectiveKey = getEffectiveApiKey(apiKey)
            val urlString = buildUrl(baseUrl, apiKey, "/stores/$validStoreId/pending_orders")
            val jsonResponse = fetchHttpGet(urlString, effectiveKey) ?: return@withContext resultList

            val docBlocks = splitFirestoreDocuments(jsonResponse)
            docBlocks.forEach { docJson ->
                val idStr = extractStringField(docJson, "id") ?: extractDocName(docJson)
                val idInt = extractIntField(docJson, "id")
                    ?: extractDocNumber(docJson)
                    ?: abs(idStr.hashCode()).let { if (it == 0) 1 else it % 1000000 }

                val customerName = extractStringField(docJson, "customerName") ?: "Walk-in"
                val rawCart = extractStringField(docJson, "rawCart") ?: extractStringField(docJson, "cartData") ?: ""
                val total = extractDoubleField(docJson, "total") ?: extractDoubleField(docJson, "totalAmount") ?: 0.0
                val ts = extractStringField(docJson, "timestamp") ?: ""

                if (idInt > 0) {
                    resultList.add(PendingOrder(idInt, customerName, ts, rawCart, total))
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        resultList
    }

    suspend fun fetchOrdersFromFirestore(
        storeId: String = "STORE_MAIN_01",
        apiKey: String = REAL_API_KEY,
        baseUrl: String = REAL_FIRESTORE_URL
    ): List<OrderHistoryItem> = withContext(Dispatchers.IO) {
        val resultList = mutableListOf<OrderHistoryItem>()
        try {
            val validStoreId = if (storeId.isBlank()) "STORE_MAIN_01" else storeId.trim()
            val effectiveKey = getEffectiveApiKey(apiKey)

            val endpoints = listOf(
                buildUrl(baseUrl, apiKey, "/stores/$validStoreId/transactions"),
                buildUrl(baseUrl, apiKey, "/stores/$validStoreId/orders")
            )

            endpoints.forEach { urlString ->
                val jsonResponse = fetchHttpGet(urlString, effectiveKey)
                if (jsonResponse != null) {
                    val docBlocks = splitFirestoreDocuments(jsonResponse)
                    docBlocks.forEach { docJson ->
                        val cloudId = extractStringField(docJson, "id") ?: extractDocName(docJson)
                        val idInt = extractIntField(docJson, "id")
                            ?: extractDocNumber(docJson)
                            ?: (abs(cloudId.hashCode()) % 1000000 + 1)

                        val customerName = extractStringField(docJson, "customerName") ?: "Walk-in Customer"
                        val itemsSummary = extractStringField(docJson, "itemsSummary") ?: ""
                        val total = extractDoubleField(docJson, "totalAmount") ?: extractDoubleField(docJson, "total") ?: 0.0
                        val paymentMethod = extractStringField(docJson, "paymentMethod") ?: "Cash"

                        val rawTs = extractStringField(docJson, "dateFormatted") ?: extractStringField(docJson, "timestamp") ?: ""
                        val tsNum = extractIntField(docJson, "timestamp")?.toLong() ?: rawTs.toLongOrNull() ?: 0L
                        val dateFormatted = if (rawTs.isNotBlank() && !rawTs.all { it.isDigit() }) {
                            rawTs
                        } else if (tsNum > 0L) {
                            try { SimpleDateFormat("yyyy-MM-dd hh:mm a", Locale.US).format(Date(tsNum)) } catch (_: Exception) { rawTs }
                        } else {
                            rawTs
                        }

                        val isVoided = extractBooleanField(docJson, "isVoided")
                        val rawCashier = extractStringField(docJson, "cashierName") ?: "Admin"
                        val cashierName = cleanCashierName(rawCashier)
                        val grossAmount = extractDoubleField(docJson, "grossAmount") ?: total
                        val feeAmount = extractDoubleField(docJson, "feeAmount") ?: 0.0
                        val netAmount = extractDoubleField(docJson, "netAmount") ?: (grossAmount - feeAmount)

                        if (resultList.none { it.cloudId == cloudId || it.id == idInt }) {
                            resultList.add(
                                OrderHistoryItem(
                                    id = idInt,
                                    customerName = customerName,
                                    itemsSummary = itemsSummary,
                                    total = total,
                                    paymentMethod = paymentMethod,
                                    timestamp = dateFormatted,
                                    isVoided = isVoided,
                                    cashierName = cashierName,
                                    isSynced = true,
                                    cloudId = cloudId,
                                    grossAmount = grossAmount,
                                    feeAmount = feeAmount,
                                    netAmount = netAmount
                                )
                            )
                        }
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        resultList
    }

    suspend fun syncProductToFirestore(
        product: Product,
        storeId: String = "STORE_MAIN_01",
        apiKey: String = REAL_API_KEY,
        baseUrl: String = REAL_FIRESTORE_URL
    ): Boolean = withContext(Dispatchers.IO) {
        try {
            val validStoreId = if (storeId.isBlank()) "STORE_MAIN_01" else storeId.trim()
            val docId = "PROD_${product.id}"
            val effectiveKey = getEffectiveApiKey(apiKey)
            val urlString = buildUrl(baseUrl, apiKey, "/stores/$validStoreId/products/$docId")

            val jsonBody = """
                {
                  "fields": {
                    "id": { "integerValue": "${product.id}" },
                    "docId": { "stringValue": "$docId" },
                    "name": { "stringValue": "${escapeJson(product.name)}" },
                    "hotPrice": { "doubleValue": ${product.hotPrice} },
                    "icedPrice": { "doubleValue": ${product.icedPrice} },
                    "category": { "stringValue": "${escapeJson(product.category)}" },
                    "storeId": { "stringValue": "${escapeJson(validStoreId)}" },
                    "updatedAt": { "integerValue": "${System.currentTimeMillis()}" }
                  }
                }
            """.trimIndent()

            sendHttpRequest("PATCH", urlString, jsonBody, effectiveKey)
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    suspend fun deleteProductFromFirestore(
        productId: Int,
        storeId: String = "STORE_MAIN_01",
        apiKey: String = REAL_API_KEY,
        baseUrl: String = REAL_FIRESTORE_URL
    ): Boolean = withContext(Dispatchers.IO) {
        try {
            val validStoreId = if (storeId.isBlank()) "STORE_MAIN_01" else storeId.trim()
            val docId = "PROD_$productId"
            val effectiveKey = getEffectiveApiKey(apiKey)
            val urlString = buildUrl(baseUrl, apiKey, "/stores/$validStoreId/products/$docId")
            sendHttpRequest("DELETE", urlString, null, effectiveKey)
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    suspend fun fetchProductsFromFirestore(
        storeId: String = "STORE_MAIN_01",
        apiKey: String = REAL_API_KEY,
        baseUrl: String = REAL_FIRESTORE_URL
    ): List<Product> = withContext(Dispatchers.IO) {
        val resultList = mutableListOf<Product>()
        try {
            val validStoreId = if (storeId.isBlank()) "STORE_MAIN_01" else storeId.trim()
            val effectiveKey = getEffectiveApiKey(apiKey)
            val urlString = buildUrl(baseUrl, apiKey, "/stores/$validStoreId/products")
            val jsonResponse = fetchHttpGet(urlString, effectiveKey) ?: return@withContext resultList

            val docBlocks = splitFirestoreDocuments(jsonResponse)
            docBlocks.forEach { docJson ->
                val id = extractIntField(docJson, "id") ?: extractDocNumber(docJson) ?: 0
                val name = (extractStringField(docJson, "name")
                    ?: extractStringField(docJson, "productName")
                    ?: extractStringField(docJson, "title")
                    ?: "").trim()

                val category = (extractStringField(docJson, "category")
                    ?: extractStringField(docJson, "categoryName")
                    ?: extractStringField(docJson, "cat")
                    ?: "Classic Coffee").trim()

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

                if (name.isNotBlank() && !name.startsWith("PROD_") && !name.startsWith("CAT_") && !name.startsWith("projects/") && !name.startsWith("databases/") && !name.startsWith("stores/")) {
                    val isDuplicate = resultList.any { it.name.trim().equals(name.trim(), ignoreCase = true) }
                    if (!isDuplicate) {
                        val realId = if (id > 0) id else (extractDocNumber(docJson) ?: ((resultList.maxOfOrNull { it.id } ?: 0) + 1))
                        resultList.add(Product(realId, name, category, hotPrice, icedPrice))
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        resultList
    }

    suspend fun syncCategoryToFirestore(
        category: CategoryItem,
        storeId: String = "STORE_MAIN_01",
        apiKey: String = REAL_API_KEY,
        baseUrl: String = REAL_FIRESTORE_URL
    ): Boolean = withContext(Dispatchers.IO) {
        try {
            val validStoreId = if (storeId.isBlank()) "STORE_MAIN_01" else storeId.trim()
            val docId = "CAT_${category.id}"
            val effectiveKey = getEffectiveApiKey(apiKey)
            val urlString = buildUrl(baseUrl, apiKey, "/stores/$validStoreId/categories/$docId")

            val jsonBody = """
                {
                  "fields": {
                    "id": { "integerValue": "${category.id}" },
                    "docId": { "stringValue": "$docId" },
                    "name": { "stringValue": "${escapeJson(category.name)}" },
                    "sortOrder": { "integerValue": "${category.id}" },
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

    suspend fun deleteCategoryFromFirestore(
        categoryId: Int,
        storeId: String = "STORE_MAIN_01",
        apiKey: String = REAL_API_KEY,
        baseUrl: String = REAL_FIRESTORE_URL
    ): Boolean = withContext(Dispatchers.IO) {
        try {
            val validStoreId = if (storeId.isBlank()) "STORE_MAIN_01" else storeId.trim()
            val docId = "CAT_$categoryId"
            val effectiveKey = getEffectiveApiKey(apiKey)
            val urlString = buildUrl(baseUrl, apiKey, "/stores/$validStoreId/categories/$docId")
            sendHttpRequest("DELETE", urlString, null, effectiveKey)
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    suspend fun fetchCategoriesFromFirestore(
        storeId: String = "STORE_MAIN_01",
        apiKey: String = REAL_API_KEY,
        baseUrl: String = REAL_FIRESTORE_URL
    ): List<CategoryItem> = withContext(Dispatchers.IO) {
        val resultList = mutableListOf<CategoryItem>()
        try {
            val validStoreId = if (storeId.isBlank()) "STORE_MAIN_01" else storeId.trim()
            val effectiveKey = getEffectiveApiKey(apiKey)
            val urlString = buildUrl(baseUrl, apiKey, "/stores/$validStoreId/categories")
            val jsonResponse = fetchHttpGet(urlString, effectiveKey) ?: return@withContext resultList

            val docBlocks = splitFirestoreDocuments(jsonResponse)
            docBlocks.forEach { docJson ->
                val id = extractIntField(docJson, "id") ?: extractDocNumber(docJson) ?: 0
                val name = (extractStringField(docJson, "name")
                    ?: extractStringField(docJson, "categoryName")
                    ?: extractStringField(docJson, "title")
                    ?: "").trim()

                if (name.isNotBlank() && !name.startsWith("CAT_") && !name.startsWith("PROD_") && !name.startsWith("projects/") && !name.startsWith("databases/") && !name.startsWith("stores/")) {
                    val isDuplicate = resultList.any { it.name.trim().equals(name.trim(), ignoreCase = true) }
                    if (!isDuplicate) {
                        val realId = if (id > 0) id else (extractDocNumber(docJson) ?: ((resultList.maxOfOrNull { it.id } ?: 0) + 1))
                        resultList.add(CategoryItem(realId, name))
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        resultList
    }

    private fun fetchHttpGet(urlString: String, apiKey: String = ""): String? {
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

            if (apiKey.isNotBlank()) {
                if (apiKey.startsWith("Bearer ", ignoreCase = true)) {
                    conn.setRequestProperty("Authorization", apiKey)
                } else if (!urlString.contains("key=")) {
                    conn.setRequestProperty("X-Api-Key", apiKey)
                }
            }

            val code = conn.responseCode
            if (code in 200..299) {
                conn.inputStream.bufferedReader(StandardCharsets.UTF_8).use { it.readText() }
            } else if (code == 400 && urlString.contains("pageSize=")) {
                val cleanUrl = urlString.replace(Regex("""[?&]pageSize=\d+"""), "")
                fetchHttpGet(cleanUrl, apiKey)
            } else {
                val err = conn.errorStream?.bufferedReader(StandardCharsets.UTF_8)?.use { it.readText() }
                println("HTTP GET Error ($code) for $urlString: $err")
                null
            }
        } catch (e: Exception) {
            println("HTTP GET Exception for $urlString: ${e.message}")
            e.printStackTrace()
            null
        } finally {
            conn?.disconnect()
        }
    }

    private fun sendHttpRequest(method: String, urlString: String, jsonBody: String?, apiKey: String = ""): Boolean {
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
                setHttpMethod(conn, "PATCH")
                conn.setRequestProperty("X-HTTP-Method-Override", "PATCH")
            } else {
                conn.requestMethod = method
            }

            if (apiKey.isNotBlank()) {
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
                println("HTTP $method Error ($code) for $urlString: $err")
            } else {
                println("HTTP $method Success ($code) for $urlString")
            }
            code in 200..299
        } catch (e: Exception) {
            println("HTTP $method Exception for $urlString: ${e.message}")
            e.printStackTrace()
            false
        } finally {
            conn?.disconnect()
        }
    }

    private fun setHttpMethod(conn: HttpURLConnection, method: String) {
        try {
            conn.requestMethod = method
        } catch (_: Exception) {
            try {
                val methodField = HttpURLConnection::class.java.getDeclaredField("method")
                methodField.isAccessible = true
                methodField.set(conn, method)
            } catch (ex: Exception) {
                ex.printStackTrace()
            }
        }
    }

    private fun extractStringField(docJson: String, fieldName: String): String? {
        val fieldsJson = if (docJson.contains("\"fields\"")) {
            docJson.substringAfter("\"fields\"")
        } else {
            docJson
        }

        val firestorePattern = Regex("""(?s)"$fieldName"\s*:\s*\{\s*"stringValue"\s*:\s*"([^"]*)"""")
        val matchFs = firestorePattern.find(fieldsJson)?.groupValues?.get(1)
        if (!matchFs.isNullOrBlank() && !matchFs.startsWith("projects/") && !matchFs.startsWith("databases/") && !matchFs.startsWith("stores/")) {
            return matchFs
        }

        val stdPattern = Regex("""(?s)"$fieldName"\s*:\s*"([^"]*)"""")
        val matches = stdPattern.findAll(fieldsJson)
        for (m in matches) {
            val str = m.groupValues.getOrNull(1) ?: ""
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

        val firestorePattern = Regex("""(?s)"$fieldName"\s*:\s*\{\s*"(?:integerValue|doubleValue|stringValue)"\s*:\s*"?([\d.]+)"?""", RegexOption.IGNORE_CASE)
        val matchFs = firestorePattern.find(fieldsJson)?.groupValues?.get(1)?.toDoubleOrNull()?.toInt()
        if (matchFs != null && matchFs > 0) return matchFs

        val stdPattern = Regex("""(?s)"$fieldName"\s*:\s*"?(\d+)"?""", RegexOption.IGNORE_CASE)
        val matches = stdPattern.findAll(fieldsJson)
        for (m in matches) {
            val num = m.groupValues.getOrNull(1)?.toIntOrNull()
            if (num != null && num > 0) return num
        }
        return null
    }

    private fun extractDoubleField(docJson: String, fieldName: String): Double? {
        val fieldsJson = if (docJson.contains("\"fields\"")) {
            docJson.substringAfter("\"fields\"")
        } else {
            docJson
        }

        val firestorePattern = Regex("""(?s)"$fieldName"\s*:\s*\{\s*"(?:doubleValue|integerValue|stringValue)"\s*:\s*"?([\d.]+)"?""", RegexOption.IGNORE_CASE)
        val matchFs = firestorePattern.find(fieldsJson)?.groupValues?.get(1)?.toDoubleOrNull()
        if (matchFs != null && matchFs > 0.0) return matchFs

        val stdPattern = Regex("""(?s)"$fieldName"\s*:\s*"?([\d.]+)"?""", RegexOption.IGNORE_CASE)
        val matches = stdPattern.findAll(fieldsJson)
        for (m in matches) {
            val dbl = m.groupValues.getOrNull(1)?.toDoubleOrNull()
            if (dbl != null && dbl > 0.0) return dbl
        }

        return matchFs
    }

    private fun extractBooleanField(docJson: String, fieldName: String): Boolean {
        val fieldsJson = if (docJson.contains("\"fields\"")) {
            docJson.substringAfter("\"fields\"")
        } else {
            docJson
        }

        val firestorePattern = Regex("""(?s)"$fieldName"\s*:\s*\{\s*"booleanValue"\s*:\s*(true|false)""")
        val match = firestorePattern.find(fieldsJson)?.groupValues?.get(1)?.toBoolean()
        if (match != null) return match

        val stdPattern = Regex("""(?s)"$fieldName"\s*:\s*(true|false)""")
        return stdPattern.find(fieldsJson)?.groupValues?.get(1)?.toBoolean() ?: false
    }

    private fun extractDocName(docJson: String): String {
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
}
