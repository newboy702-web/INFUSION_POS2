package com.example.infusion_pos.shared.sync

import com.example.infusion_pos.shared.models.CategoryItem
import com.example.infusion_pos.shared.models.OrderHistoryItem
import com.example.infusion_pos.shared.models.PendingOrder
import com.example.infusion_pos.shared.models.Product
import com.example.infusion_pos.shared.models.RawMaterialItem
import com.example.infusion_pos.shared.models.RecipeBOMItem
import com.example.infusion_pos.shared.models.User
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicInteger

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

/**
 * Pure JVM/Android-compatible Firestore WebChannel real-time stream client.
 * Subscribes to store subcollections over Google's Listen/channel endpoint so changes from
 * Android devices (Product Management, Category Management, Inventory, Orders, Pending Tabs, BOM, Users)
 * are pushed to the Desktop POS in real time without polling-quota burn.
 */
object DesktopFirestoreRealtime {

    private const val TARGET_PRODUCTS = 1
    private const val TARGET_CATEGORIES = 2
    private const val TARGET_INVENTORY = 3
    private const val TARGET_PENDING = 4
    private const val TARGET_BOM = 5
    private const val TARGET_TRANSACTIONS = 6
    private const val TARGET_USERS = 7

    private val collectionsByTarget = mapOf(
        TARGET_PRODUCTS to "products",
        TARGET_CATEGORIES to "categories",
        TARGET_INVENTORY to "inventory",
        TARGET_PENDING to "pending_orders",
        TARGET_BOM to "recipe_bom",
        TARGET_TRANSACTIONS to "transactions",
        TARGET_USERS to "users"
    )

    private val targetByCollection = collectionsByTarget.entries.associate { (k, v) -> v to k }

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
        val validStoreId = if (storeId.isBlank()) "STORE_MAIN_01" else storeId.trim()
        val effectiveBaseUrl = DesktopFirestoreSync.getEffectiveBaseUrl(baseUrl)
        if (!effectiveBaseUrl.contains("firestore.googleapis.com")) {
            statusText = "Custom API polling mode"
            isConnected = false
            withContext(Dispatchers.Main) {
                callbacks.onStatusChanged(false, null)
            }
            return@withContext
        }

        val effectiveKey = DesktopFirestoreSync.getEffectiveApiKey(apiKey)
        val dbResource = extractDatabaseResource(effectiveBaseUrl)
        val channelBase = "https://firestore.googleapis.com/google.firestore.v1.Firestore/Listen/channel"

        val productDocs = ConcurrentHashMap<String, ParsedProductDoc>()
        val categoryDocs = ConcurrentHashMap<String, ParsedCategoryDoc>()
        val inventoryDocs = ConcurrentHashMap<String, RawMaterialItem>()
        val pendingDocs = ConcurrentHashMap<String, PendingOrder>()
        val bomDocs = ConcurrentHashMap<String, RecipeBOMItem>()
        val orderDocs = ConcurrentHashMap<String, OrderHistoryItem>()
        val userDocs = ConcurrentHashMap<String, User>()

        val resumeTokens = ConcurrentHashMap<Int, String>()
        val currentTargets = ConcurrentHashMap.newKeySet<Int>()
        val dirtyTargets = ConcurrentHashMap.newKeySet<Int>()

        var backoffMs = 2_000L
        val ridCounter = AtomicInteger(1)

        suspend fun emitTargetUpdate(targetId: Int) {
            when (targetId) {
                TARGET_PRODUCTS -> {
                    DesktopFirestoreSync.observedProductDocs.clear()
                    DesktopFirestoreSync.observedProductDocs.putAll(productDocs)
                    val list = DesktopFirestoreSync.deduplicateProducts(productDocs.values)
                    withContext(Dispatchers.Main) { callbacks.onProductsUpdated(list) }
                }
                TARGET_CATEGORIES -> {
                    DesktopFirestoreSync.observedCategoryDocs.clear()
                    DesktopFirestoreSync.observedCategoryDocs.putAll(categoryDocs)
                    val list = DesktopFirestoreSync.deduplicateCategories(categoryDocs.values)
                    withContext(Dispatchers.Main) { callbacks.onCategoriesUpdated(list) }
                }
                TARGET_INVENTORY -> {
                    val list = inventoryDocs.values
                        .distinctBy { it.name.trim().lowercase() }
                        .sortedBy { it.name.lowercase() }
                    withContext(Dispatchers.Main) { callbacks.onInventoryUpdated(list) }
                }
                TARGET_PENDING -> {
                    val list = pendingDocs.values
                        .distinctBy { it.id }
                        .sortedByDescending { it.id }
                    withContext(Dispatchers.Main) { callbacks.onPendingOrdersUpdated(list) }
                }
                TARGET_BOM -> {
                    val list = bomDocs.values.distinctBy { it.id }
                    withContext(Dispatchers.Main) { callbacks.onRecipeBomUpdated(list) }
                }
                TARGET_TRANSACTIONS -> {
                    val list = orderDocs.values.distinctBy { it.cloudId.ifBlank { it.id.toString() } }
                    withContext(Dispatchers.Main) { callbacks.onOrdersUpdated(list) }
                }
                TARGET_USERS -> {
                    val list = userDocs.values
                        .distinctBy { it.username.trim().lowercase() }
                        .sortedBy { it.username.lowercase() }
                    withContext(Dispatchers.Main) { callbacks.onUsersUpdated(list) }
                }
            }
        }

        suspend fun processListenEvent(eventObj: String): Boolean {
            var shouldResetSession = false

            if (eventObj.contains("\"documentChange\"")) {
                val docObj = extractNamedJsonObject(eventObj, "document")
                if (docObj != null) {
                    val docName = extractFullDocName(docObj)
                    val (col, docId) = parseCollectionAndDocId(docName)
                    val targetId = targetByCollection[col]
                    if (col != null && docId != null && targetId != null) {
                        val hasTargetIds = eventObj.contains("\"targetIds\"")
                        val hasRemovedIds = eventObj.contains("\"removedTargetIds\"") && !hasTargetIds
                        if (hasRemovedIds) {
                            when (targetId) {
                                TARGET_PRODUCTS -> productDocs.remove(docId)
                                TARGET_CATEGORIES -> categoryDocs.remove(docId)
                                TARGET_INVENTORY -> inventoryDocs.remove(docId)
                                TARGET_PENDING -> pendingDocs.remove(docId)
                                TARGET_BOM -> bomDocs.remove(docId)
                                TARGET_TRANSACTIONS -> orderDocs.remove(docId)
                                TARGET_USERS -> userDocs.remove(docId)
                            }
                            dirtyTargets.add(targetId)
                        } else {
                            when (targetId) {
                                TARGET_PRODUCTS -> DesktopFirestoreSync.parseProductDoc(docObj)?.let { productDocs[docId] = it }
                                TARGET_CATEGORIES -> DesktopFirestoreSync.parseCategoryDoc(docObj)?.let { categoryDocs[docId] = it }
                                TARGET_INVENTORY -> DesktopFirestoreSync.parseInventoryDoc(docObj)?.let { inventoryDocs[docId] = it }
                                TARGET_PENDING -> DesktopFirestoreSync.parsePendingOrderDoc(docObj)?.let { pendingDocs[docId] = it }
                                TARGET_BOM -> DesktopFirestoreSync.parseRecipeBomDoc(docObj)?.let { bomDocs[docId] = it }
                                TARGET_TRANSACTIONS -> orderDocs[docId] = DesktopFirestoreSync.parseOrderDoc(docObj)
                                TARGET_USERS -> DesktopFirestoreSync.parseUserDoc(docObj)?.let { userDocs[docId] = it }
                            }
                            dirtyTargets.add(targetId)
                        }
                    }
                }
            } else if (eventObj.contains("\"documentDelete\"") || eventObj.contains("\"documentRemove\"")) {
                val docPath = Regex("""(?s)"document"\s*:\s*"([^"]+)"""").find(eventObj)?.groupValues?.get(1) ?: ""
                val (col, docId) = parseCollectionAndDocId(docPath)
                val targetId = targetByCollection[col]
                if (col != null && docId != null && targetId != null) {
                    when (targetId) {
                        TARGET_PRODUCTS -> productDocs.remove(docId)
                        TARGET_CATEGORIES -> categoryDocs.remove(docId)
                        TARGET_INVENTORY -> inventoryDocs.remove(docId)
                        TARGET_PENDING -> pendingDocs.remove(docId)
                        TARGET_BOM -> bomDocs.remove(docId)
                        TARGET_TRANSACTIONS -> orderDocs.remove(docId)
                        TARGET_USERS -> userDocs.remove(docId)
                    }
                    dirtyTargets.add(targetId)
                }
            } else if (eventObj.contains("\"targetChange\"")) {
                val changeType = Regex("""(?s)"targetChangeType"\s*:\s*"([^"]+)"""").find(eventObj)?.groupValues?.get(1) ?: ""
                val targetIdsBlock = Regex("""(?s)"targetIds"\s*:\s*\[([^\]]*)]""").find(eventObj)?.groupValues?.get(1)
                val targetIds = targetIdsBlock
                    ?.split(",")
                    ?.mapNotNull { it.trim().toIntOrNull() }
                    ?.ifEmpty { null }
                    ?: collectionsByTarget.keys.toList()
                val token = Regex("""(?s)"resumeToken"\s*:\s*"([^"]+)"""").find(eventObj)?.groupValues?.get(1)

                if (!token.isNullOrBlank()) {
                    targetIds.forEach { tid -> resumeTokens[tid] = token }
                }

                when (changeType) {
                    "CURRENT" -> {
                        targetIds.forEach { tid ->
                            currentTargets.add(tid)
                            dirtyTargets.add(tid)
                        }
                    }
                    "RESET", "REMOVE" -> {
                        targetIds.forEach { tid ->
                            resumeTokens.remove(tid)
                            currentTargets.remove(tid)
                        }
                        shouldResetSession = true
                    }
                }

                if (eventObj.contains("\"cause\"")) {
                    val causeCode = Regex("""(?s)"code"\s*:\s*(\d+)""").find(eventObj)?.groupValues?.get(1)?.toIntOrNull()
                    val causeMsg = Regex("""(?s)"message"\s*:\s*"([^"]+)"""").find(eventObj)?.groupValues?.get(1)
                    if (causeCode != null && causeCode != 0) {
                        statusText = causeMsg ?: "Firestore stream error ($causeCode)"
                        withContext(Dispatchers.Main) {
                            callbacks.onStatusChanged(false, statusText)
                        }
                        shouldResetSession = true
                    }
                }
            }

            return shouldResetSession
        }

        while (currentCoroutineContext().isActive) {
            var activeConn: HttpURLConnection? = null
            try {
                val handshake = openSession(
                    channelBase = channelBase,
                    dbResource = dbResource,
                    storeId = validStoreId,
                    apiKey = effectiveKey,
                    rid = ridCounter.getAndIncrement(),
                    resumeTokens = resumeTokens
                )

                if (handshake == null) {
                    isConnected = false
                    statusText = "Reconnecting..."
                    withContext(Dispatchers.Main) {
                        callbacks.onStatusChanged(false, DesktopFirestoreSync.lastSyncError)
                    }
                    delay(backoffMs)
                    backoffMs = (backoffMs * 2).coerceAtMost(30_000L)
                    continue
                }

                val (gsessionId, sid) = handshake
                var lastAid = 0L
                backoffMs = 2_000L
                isConnected = true
                statusText = "Live (Firestore Real-Time)"
                withContext(Dispatchers.Main) {
                    callbacks.onStatusChanged(true, null)
                }

                while (currentCoroutineContext().isActive) {
                    val zx = (System.currentTimeMillis() % 1_000_000L).toString()
                    val getUrl = buildString {
                        append(channelBase)
                        append("?gsessionid=").append(urlEnc(gsessionId))
                        append("&VER=8")
                        append("&database=").append(urlEnc(dbResource))
                        append("&RID=rpc")
                        append("&SID=").append(urlEnc(sid))
                        append("&CI=0")
                        append("&AID=").append(lastAid)
                        append("&TYPE=xmlhttp")
                        append("&zx=").append(zx)
                        append("&t=1")
                        append("&key=").append(urlEnc(effectiveKey))
                    }

                    val conn = (URL(getUrl).openConnection() as HttpURLConnection).apply {
                        requestMethod = "GET"
                        connectTimeout = 15_000
                        readTimeout = 90_000
                        useCaches = false
                        setRequestProperty("Accept", "*/*")
                        setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) InfusionPOS-Desktop/1.0")
                    }
                    activeConn = conn

                    val code = conn.responseCode
                    if (code !in 200..299) {
                        val err = conn.errorStream?.bufferedReader(StandardCharsets.UTF_8)?.use { it.readText() }
                        if (code == 429 || (err?.contains("RESOURCE_EXHAUSTED", ignoreCase = true) == true)) {
                            statusText = "Quota exceeded (HTTP 429)"
                            withContext(Dispatchers.Main) { callbacks.onStatusChanged(false, statusText) }
                            delay(60_000L)
                        }
                        break
                    }

                    var forceReconnect = false
                    BufferedReader(InputStreamReader(conn.inputStream, StandardCharsets.UTF_8)).use { reader ->
                        while (currentCoroutineContext().isActive) {
                            val lenLine = reader.readLine()?.trim() ?: break
                            if (lenLine.isEmpty()) continue
                            val charCount = lenLine.toIntOrNull() ?: continue
                            if (charCount <= 0) continue

                            val buf = CharArray(charCount)
                            var offset = 0
                            while (offset < charCount && currentCoroutineContext().isActive) {
                                val readCount = reader.read(buf, offset, charCount - offset)
                                if (readCount <= 0) break
                                offset += readCount
                            }
                            if (offset == 0) break

                            val frameJson = String(buf, 0, offset)
                            val maxAidInFrame = extractMaxAid(frameJson)
                            if (maxAidInFrame > lastAid) {
                                lastAid = maxAidInFrame
                            }

                            val eventObjects = extractTopLevelObjects(frameJson)
                            for (obj in eventObjects) {
                                if (processListenEvent(obj)) {
                                    forceReconnect = true
                                }
                            }

                            val readyDirty = dirtyTargets.filter { it in currentTargets }
                            if (readyDirty.isNotEmpty()) {
                                readyDirty.forEach { tid ->
                                    dirtyTargets.remove(tid)
                                    emitTargetUpdate(tid)
                                }
                            }

                            if (forceReconnect) break
                        }
                    }

                    conn.disconnect()
                    activeConn = null
                    if (forceReconnect) {
                        productDocs.clear()
                        categoryDocs.clear()
                        inventoryDocs.clear()
                        pendingDocs.clear()
                        bomDocs.clear()
                        orderDocs.clear()
                        userDocs.clear()
                        break
                    }
                }
            } catch (ce: CancellationException) {
                activeConn?.disconnect()
                isConnected = false
                statusText = "Disconnected"
                throw ce
            } catch (e: Exception) {
                activeConn?.disconnect()
                isConnected = false
                statusText = "Stream interrupted: ${e.message ?: "Network error"}"
                withContext(Dispatchers.Main) {
                    callbacks.onStatusChanged(false, statusText)
                }
                delay(backoffMs)
                backoffMs = (backoffMs * 2).coerceAtMost(30_000L)
            } finally {
                activeConn?.disconnect()
            }
        }
        isConnected = false
        statusText = "Disconnected"
    }

    private fun openSession(
        channelBase: String,
        dbResource: String,
        storeId: String,
        apiKey: String,
        rid: Int,
        resumeTokens: Map<Int, String>
    ): Pair<String, String>? {
        var conn: HttpURLConnection? = null
        return try {
            val formBuilder = StringBuilder()
            val entries = collectionsByTarget.entries.toList()
            formBuilder.append("count=").append(entries.size).append("&ofs=0")

            entries.forEachIndexed { idx, (targetId, collectionName) ->
                val tokenPart = resumeTokens[targetId]?.takeIf { it.isNotBlank() }?.let {
                    ""","resumeToken":"$it""""
                } ?: ""
                val reqJson = """{"database":"$dbResource","addTarget":{"query":{"parent":"$dbResource/documents/stores/$storeId","structuredQuery":{"from":[{"collectionId":"$collectionName"}]}},"targetId":$targetId$tokenPart}}"""
                formBuilder.append("&req").append(idx).append("___data__=").append(urlEnc(reqJson))
            }

            val postUrl = "$channelBase?database=${urlEnc(dbResource)}&VER=8&RID=$rid&CVER=22&X-HTTP-Session-Id=gsessionid&key=${urlEnc(apiKey)}"
            val bodyBytes = formBuilder.toString().toByteArray(StandardCharsets.UTF_8)

            conn = (URL(postUrl).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 15_000
                readTimeout = 15_000
                doOutput = true
                useCaches = false
                setRequestProperty("Content-Type", "application/x-www-form-urlencoded; charset=UTF-8")
                setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) InfusionPOS-Desktop/1.0")
            }
            conn.outputStream.use { it.write(bodyBytes) }

            val code = conn.responseCode
            if (code !in 200..299) {
                return null
            }

            val gsession = conn.getHeaderField("X-HTTP-Session-Id")?.trim().orEmpty()
            val respText = conn.inputStream.bufferedReader(StandardCharsets.UTF_8).use { it.readText() }
            val sid = Regex("""\["c","([^"]+)"""").find(respText)?.groupValues?.get(1).orEmpty()
            if (gsession.isBlank() || sid.isBlank()) null else Pair(gsession, sid)
        } catch (_: Exception) {
            null
        } finally {
            conn?.disconnect()
        }
    }

    private fun extractDatabaseResource(effectiveBaseUrl: String): String {
        val m = Regex("""(projects/[^/]+/databases/[^/]+)""").find(effectiveBaseUrl)
        return m?.groupValues?.get(1) ?: "projects/infusion-pos/databases/(default)"
    }

    private fun extractMaxAid(frameJson: String): Long {
        var maxAid = 0L
        val m = Regex("""\[(\d+)\s*,\s*\[""").findAll(frameJson)
        for (match in m) {
            val v = match.groupValues[1].toLongOrNull() ?: 0L
            if (v > maxAid) maxAid = v
        }
        return maxAid
    }

    private fun extractTopLevelObjects(json: String): List<String> {
        val result = mutableListOf<String>()
        var i = 0
        var inString = false
        var escape = false
        var braceDepth = 0
        var objStart = -1

        while (i < json.length) {
            val c = json[i]
            if (escape) {
                escape = false
            } else if (c == '\\') {
                escape = true
            } else if (c == '"') {
                inString = !inString
            } else if (!inString) {
                if (c == '{') {
                    if (braceDepth == 0) objStart = i
                    braceDepth++
                } else if (c == '}') {
                    braceDepth--
                    if (braceDepth == 0 && objStart >= 0) {
                        result.add(json.substring(objStart, i + 1))
                        objStart = -1
                    }
                }
            }
            i++
        }
        return result
    }

    private fun extractNamedJsonObject(container: String, fieldName: String): String? {
        val keyIdx = container.indexOf("\"$fieldName\"")
        if (keyIdx == -1) return null
        val colonIdx = container.indexOf(':', keyIdx + fieldName.length + 2)
        if (colonIdx == -1) return null
        val startBrace = container.indexOf('{', colonIdx)
        if (startBrace == -1) return null

        var depth = 0
        var inString = false
        var escape = false
        for (i in startBrace until container.length) {
            val c = container[i]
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
                else if (c == '}') {
                    depth--
                    if (depth == 0) return container.substring(startBrace, i + 1)
                }
            }
        }
        return null
    }

    private fun extractFullDocName(docObj: String): String {
        return Regex("""(?s)"name"\s*:\s*"([^"]+)"""").find(docObj)?.groupValues?.get(1) ?: ""
    }

    private fun parseCollectionAndDocId(docPath: String): Pair<String?, String?> {
        if (docPath.isBlank()) return Pair(null, null)
        val parts = docPath.trimEnd('/').split('/')
        if (parts.size < 2) return Pair(null, null)
        val docId = parts.last()
        val col = parts[parts.size - 2]
        return Pair(col, docId)
    }

    private fun urlEnc(s: String): String = URLEncoder.encode(s, StandardCharsets.UTF_8.name())
}
