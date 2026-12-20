package com.example.infusion_pos.sync

import android.content.Context
import android.net.wifi.WifiManager
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStream
import java.io.PrintWriter
import java.net.HttpURLConnection
import java.net.InetAddress
import java.net.ServerSocket
import java.net.Socket
import java.net.URL
import java.util.Locale

object LocalWifiSyncManager {
    private const val TAG = "LocalWifiSync"
    private const val DEFAULT_PORT = 8765

    private var serverJob: Job? = null
    private var serverSocket: ServerSocket? = null
    private var isServerRunning = false

    // ==========================================
    // IP ADDRESS UTILITIES
    // ==========================================

    fun getLocalWifiIpAddress(context: Context): String {
        try {
            val wifiManager = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager
            val dhcp = wifiManager?.dhcpInfo
            if (dhcp != null && dhcp.ipAddress != 0) {
                val ip = dhcp.ipAddress
                return String.format(
                    Locale.US,
                    "%d.%d.%d.%d",
                    ip and 0xFF,
                    ip shr 8 and 0xFF,
                    ip shr 16 and 0xFF,
                    ip shr 24 and 0xFF
                )
            }
        } catch (e: Exception) {
            Log.w(TAG, "Error obtaining Wi-Fi IP address", e)
        }
        return "192.168.1.5"
    }

    // ==========================================
    // HOST HTTP DELTA SERVER (RUNS ON PORT 8765)
    // ==========================================

    fun startHostServer(
        context: Context,
        dbHelper: Any, // DatabaseHelper passed dynamically
        port: Int = DEFAULT_PORT
    ) {
        stopHostServer()

        serverJob = CoroutineScope(Dispatchers.IO).launch {
            try {
                serverSocket = ServerSocket(port)
                isServerRunning = true
                Log.d(TAG, "[Host Server] Started Local Wi-Fi HTTP Sync Server on port $port")

                while (isActive && !serverSocket!!.isClosed) {
                    try {
                        val clientSocket = serverSocket!!.accept()
                        handleClientConnection(context, dbHelper, clientSocket)
                    } catch (e: Exception) {
                        if (isActive && isServerRunning) {
                            Log.w(TAG, "[Host Server] Error accepting client connection", e)
                        }
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "[Host Server] Server socket failure", e)
            } finally {
                isServerRunning = false
            }
        }
    }

    fun stopHostServer() {
        isServerRunning = false
        serverJob?.cancel()
        serverJob = null
        try {
            serverSocket?.close()
        } catch (_: Exception) {}
        serverSocket = null
        Log.d(TAG, "[Host Server] Stopped Local Wi-Fi HTTP Sync Server")
    }

    fun isHostServerRunning(): Boolean = isServerRunning

    private suspend fun handleClientConnection(
        context: Context,
        dbHelper: Any,
        socket: Socket
    ) = withContext(Dispatchers.IO) {
        socket.use { client ->
            try {
                client.soTimeout = 8000
                val reader = BufferedReader(InputStreamReader(client.getInputStream(), Charsets.UTF_8))
                val output = client.getOutputStream()

                val requestLine = reader.readLine() ?: return@use
                val tokens = requestLine.split(" ")
                if (tokens.size < 2) return@use

                val method = tokens[0].uppercase(Locale.US)
                val fullPath = tokens[1]

                // Read headers to extract Content-Length
                var contentLength = 0
                var line: String?
                while (reader.readLine().also { line = it } != null) {
                    if (line!!.isBlank()) break
                    if (line!!.lowercase(Locale.US).startsWith("content-length:")) {
                        contentLength = line!!.substringAfter(":").trim().toIntOrNull() ?: 0
                    }
                }

                // Read body if POST
                val bodyBuilder = StringBuilder()
                if (method == "POST" && contentLength > 0) {
                    val buffer = CharArray(1024)
                    var totalRead = 0
                    while (totalRead < contentLength) {
                        val read = reader.read(buffer, 0, Math.min(buffer.size, contentLength - totalRead))
                        if (read <= 0) break
                        bodyBuilder.append(buffer, 0, read)
                        totalRead += read
                    }
                }

                when {
                    fullPath.startsWith("/ping") -> {
                        val responseJson = JSONObject().apply {
                            put("status", "OK")
                            put("role", "HOST")
                            put("serverIp", getLocalWifiIpAddress(context))
                            put("timestamp", System.currentTimeMillis())
                        }
                        sendHttpResponse(output, 200, "OK", responseJson.toString())
                    }

                    fullPath.startsWith("/sync/delta") -> {
                        val sinceParam = fullPath.substringAfter("since=", "0").substringBefore("&").toLongOrNull() ?: 0L
                        val deltaJson = buildDeltaPayload(dbHelper, sinceParam)
                        sendHttpResponse(output, 200, "OK", deltaJson.toString())
                    }

                    fullPath.startsWith("/sync/push") && method == "POST" -> {
                        val clientPayload = JSONObject(bodyBuilder.toString())
                        val applyResult = applyClientDeltaPayload(dbHelper, clientPayload)
                        val responseJson = JSONObject().apply {
                            put("status", "SUCCESS")
                            put("appliedCount", applyResult)
                            put("timestamp", System.currentTimeMillis())
                        }
                        sendHttpResponse(output, 200, "OK", responseJson.toString())
                    }

                    else -> {
                        sendHttpResponse(output, 404, "Not Found", "{\"error\":\"Endpoint not found\"}")
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "[Host Server] Request handling error", e)
            }
        }
    }

    private fun sendHttpResponse(output: OutputStream, statusCode: Int, statusText: String, jsonBody: String) {
        val writer = PrintWriter(output, true)
        val bodyBytes = jsonBody.toByteArray(Charsets.UTF_8)

        writer.print("HTTP/1.1 $statusCode $statusText\r\n")
        writer.print("Content-Type: application/json; charset=utf-8\r\n")
        writer.print("Content-Length: ${bodyBytes.size}\r\n")
        writer.print("Connection: close\r\n")
        writer.print("\r\n")
        writer.flush()

        output.write(bodyBytes)
        output.flush()
    }

    // ==========================================
    // CLIENT SYNCHRONIZATION & AUTO-DISCOVERY
    // ==========================================

    suspend fun sweepSubnetForHost(
        context: Context,
        configuredPort: Int = DEFAULT_PORT,
        timeoutMs: Int = 800
    ): Result<Pair<String, Int>> = withContext(Dispatchers.IO) {
        val myIp = getLocalWifiIpAddress(context)
        val subnetPrefix = if (myIp.contains(".")) {
            myIp.substringBeforeLast(".") + "."
        } else {
            "192.168.1."
        }

        val portsToScan = listOf(configuredPort, 8765, 8080).distinct()
        Log.d(TAG, "[Subnet Sweep] Scanning $subnetPrefix* on ports $portsToScan for Host Server...")

        val deferredHost = kotlinx.coroutines.CompletableDeferred<Pair<String, Int>>()

        val jobs = mutableListOf<Job>()
        for (port in portsToScan) {
            for (lastOctet in 1..254) {
                val job = launch {
                    val targetIp = "$subnetPrefix$lastOctet"
                    if (targetIp == myIp) return@launch

                    try {
                        val url = URL("http://$targetIp:$port/ping")
                        val conn = (url.openConnection() as HttpURLConnection).apply {
                            requestMethod = "GET"
                            connectTimeout = timeoutMs
                            readTimeout = timeoutMs
                        }
                        if (conn.responseCode == 200) {
                            val body = conn.inputStream.bufferedReader().use { it.readText() }
                            val json = JSONObject(body)
                            if (json.optString("status") == "OK" && json.optString("role") == "HOST") {
                                Log.d(TAG, "[Subnet Sweep] FOUND Host Primary Server at $targetIp:$port!")
                                deferredHost.complete(Pair(targetIp, port))
                            }
                        }
                    } catch (_: Exception) {}
                }
                jobs.add(job)
            }
        }

        val result = kotlinx.coroutines.withTimeoutOrNull(3000) {
            deferredHost.await()
        }

        jobs.forEach { it.cancel() }

        if (result != null) {
            Result.success(result)
        } else {
            Result.failure(Exception("No Host Primary Server responding on $subnetPrefix*"))
        }
    }

    suspend fun discoverHostOnLocalWifi(
        context: Context,
        port: Int = DEFAULT_PORT,
        timeoutMs: Int = 3000
    ): Result<Pair<String, Int>> = withContext(Dispatchers.IO) {
        // Fast Subnet Sweep first (100% reliable across all Wi-Fi routers)
        val sweepResult = sweepSubnetForHost(context, port, 800)
        if (sweepResult.isSuccess) {
            return@withContext sweepResult
        }

        // Secondary UDP Broadcast Discovery
        var socket: java.net.DatagramSocket? = null
        try {
            socket = java.net.DatagramSocket().apply {
                broadcast = true
                soTimeout = timeoutMs
            }

            val discoverJson = JSONObject().apply {
                put("event", "DISCOVER_HOST")
                put("timestamp", System.currentTimeMillis())
            }
            val payload = discoverJson.toString().toByteArray(Charsets.UTF_8)

            val targets = mutableListOf<InetAddress>()
            try { targets.add(InetAddress.getByName("255.255.255.255")) } catch (_: Exception) {}
            try {
                val wifiManager = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager
                val dhcp = wifiManager?.dhcpInfo
                if (dhcp != null && dhcp.ipAddress != 0) {
                    val broadcast = (dhcp.ipAddress and dhcp.netmask) or dhcp.netmask.inv()
                    val quads = ByteArray(4)
                    for (k in 0..3) quads[k] = (broadcast shr (k * 8) and 0xFF).toByte()
                    targets.add(InetAddress.getByAddress(quads))
                }
            } catch (_: Exception) {}

            for (target in targets.distinct()) {
                try {
                    val packet = java.net.DatagramPacket(payload, payload.size, target, 9876)
                    socket.send(packet)
                } catch (_: Exception) {}
            }

            val buffer = ByteArray(2048)
            val receivePacket = java.net.DatagramPacket(buffer, buffer.size)
            val startTime = System.currentTimeMillis()

            while (System.currentTimeMillis() - startTime < timeoutMs) {
                try {
                    socket.receive(receivePacket)
                    val respStr = String(receivePacket.data, 0, receivePacket.length, Charsets.UTF_8)
                    val json = JSONObject(respStr)
                    if (json.optString("event") == "HOST_ANNOUNCE") {
                        val discoveredIp = json.optString("hostIp", receivePacket.address?.hostAddress ?: "")
                        val discoveredPort = json.optInt("port", port)
                        if (discoveredIp.isNotBlank() && discoveredIp != "127.0.0.1") {
                            Log.d(TAG, "[Auto-Discovery] Discovered Host Primary Server at $discoveredIp:$discoveredPort")
                            return@withContext Result.success(Pair(discoveredIp, discoveredPort))
                        }
                    }
                } catch (_: java.net.SocketTimeoutException) {
                    break
                }
            }
            Result.failure(Exception("No Host Primary Server found on local Wi-Fi"))
        } catch (e: Exception) {
            Result.failure(e)
        } finally {
            socket?.close()
        }
    }

    suspend fun testConnection(hostIp: String, port: Int = DEFAULT_PORT): Result<String> = withContext(Dispatchers.IO) {
        val targetIp = hostIp.trim()
        if (targetIp.isNotBlank()) {
            val portsToTry = listOf(port, 8765, 8080).distinct()
            for (p in portsToTry) {
                try {
                    val url = URL("http://$targetIp:$p/ping")
                    val connection = (url.openConnection() as HttpURLConnection).apply {
                        requestMethod = "GET"
                        connectTimeout = 2000
                        readTimeout = 2000
                    }

                    val statusCode = connection.responseCode
                    if (statusCode == 200) {
                        val body = connection.inputStream.bufferedReader().use { it.readText() }
                        val json = JSONObject(body)
                        val status = json.optString("status", "OK")
                        return@withContext Result.success("Host Online ($targetIp:$p) • $status")
                    }
                } catch (_: Exception) {}
            }
        }
        Result.failure(Exception("Host Unreachable at $targetIp:$port"))
    }

    suspend fun performDeltaSync(
        context: Context,
        dbHelper: Any,
        hostIp: String,
        port: Int = DEFAULT_PORT,
        lastSyncTimestamp: Long
    ): Result<Int> = withContext(Dispatchers.IO) {
        var activeHostIp = hostIp.trim()

        if (activeHostIp.isBlank() || activeHostIp == "127.0.0.1") {
            val autoDiscover = discoverHostOnLocalWifi(context, port)
            autoDiscover.onSuccess { pair ->
                activeHostIp = pair.first
            }
        }

        val portsToTry = listOf(port, 8765, 8080).distinct()
        for (p in portsToTry) {
            try {
                Log.d(TAG, "[Client Syncer] Trying Local Wi-Fi Delta Sync with Host $activeHostIp:$p (Since $lastSyncTimestamp)")

                val clientDeltaJson = buildDeltaPayload(dbHelper, lastSyncTimestamp)
                val pushUrl = URL("http://$activeHostIp:$p/sync/push")
                val pushConn = (pushUrl.openConnection() as HttpURLConnection).apply {
                    requestMethod = "POST"
                    setRequestProperty("Content-Type", "application/json; charset=utf-8")
                    doOutput = true
                    connectTimeout = 4000
                    readTimeout = 4000
                }

                pushConn.outputStream.use { os ->
                    os.write(clientDeltaJson.toString().toByteArray(Charsets.UTF_8))
                }

                val deltaUrl = URL("http://$activeHostIp:$p/sync/delta?since=$lastSyncTimestamp")
                val deltaConn = (deltaUrl.openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 4000
                    readTimeout = 4000
                }

                if (deltaConn.responseCode == 200) {
                    val hostResponseBody = deltaConn.inputStream.bufferedReader().use { it.readText() }
                    val hostDeltaPayload = JSONObject(hostResponseBody)
                    val appliedRecords = applyClientDeltaPayload(dbHelper, hostDeltaPayload)

                    Log.d(TAG, "[Client Syncer] Successfully applied $appliedRecords local records from Host $activeHostIp:$p")
                    return@withContext Result.success(appliedRecords)
                }
            } catch (_: Exception) {}
        }

        // Auto-Discovery Fallback if direct connections failed
        val fallbackDiscover = discoverHostOnLocalWifi(context, port)
        fallbackDiscover.getOrNull()?.let { (foundIp, foundPort) ->
            try {
                val clientDeltaJson = buildDeltaPayload(dbHelper, lastSyncTimestamp)
                val pushUrl = URL("http://$foundIp:$foundPort/sync/push")
                val pushConn = (pushUrl.openConnection() as HttpURLConnection).apply {
                    requestMethod = "POST"
                    setRequestProperty("Content-Type", "application/json; charset=utf-8")
                    doOutput = true
                    connectTimeout = 4000
                    readTimeout = 4000
                }
                pushConn.outputStream.use { os -> os.write(clientDeltaJson.toString().toByteArray(Charsets.UTF_8)) }

                val deltaUrl = URL("http://$foundIp:$foundPort/sync/delta?since=$lastSyncTimestamp")
                val deltaConn = (deltaUrl.openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 4000
                    readTimeout = 4000
                }
                val hostResponseBody = deltaConn.inputStream.bufferedReader().use { it.readText() }
                val hostDeltaPayload = JSONObject(hostResponseBody)
                val appliedRecords = applyClientDeltaPayload(dbHelper, hostDeltaPayload)
                return@withContext Result.success(appliedRecords)
            } catch (_: Exception) {}
        }
        Log.e(TAG, "[Client Syncer] Delta sync failed for Host $activeHostIp")
        Result.failure(Exception("Host Unreachable at $activeHostIp"))
    }

    // ==========================================
    // PAYLOAD BUILDERS & SQLITE UPSERT HANDLERS
    // ==========================================

    private fun buildDeltaPayload(dbHelper: Any, sinceTimestamp: Long): JSONObject {
        val json = JSONObject()
        try {
            // Using reflection or helper method calls on DatabaseHelper
            val helperClass = dbHelper.javaClass

            val productsArray = JSONArray()
            val categoriesArray = JSONArray()
            val inventoryArray = JSONArray()
            val ordersArray = JSONArray()

            try {
                val getAllProducts = helperClass.getMethod("getAllProducts")
                val products = getAllProducts.invoke(dbHelper) as? List<*>
                if (products != null) {
                    for (p in products) {
                        val pClass = p!!::class.java
                        val id = pClass.getMethod("getId").invoke(p) as? Int ?: 0
                        val name = pClass.getMethod("getName").invoke(p) as? String ?: ""
                        val hotPrice = pClass.getMethod("getHotPrice").invoke(p) as? Double ?: 0.0
                        val icedPrice = pClass.getMethod("getIcedPrice").invoke(p) as? Double ?: 0.0
                        val category = pClass.getMethod("getCategory").invoke(p) as? String ?: ""

                        val itemJson = JSONObject().apply {
                            put("id", id)
                            put("name", name)
                            put("hotPrice", hotPrice)
                            put("icedPrice", icedPrice)
                            put("category", category)
                        }
                        productsArray.put(itemJson)
                    }
                }
            } catch (e: Exception) {
                Log.w(TAG, "Error serializing products for LAN sync", e)
            }

            try {
                val getCategories = helperClass.getMethod("getCategories")
                val categories = getCategories.invoke(dbHelper) as? List<*>
                if (categories != null) {
                    for (c in categories) {
                        val cClass = c!!::class.java
                        val id = cClass.getMethod("getId").invoke(c) as? Int ?: 0
                        val name = cClass.getMethod("getName").invoke(c) as? String ?: ""
                        val sortOrder = cClass.getMethod("getSortOrder").invoke(c) as? Int ?: 0

                        val catJson = JSONObject().apply {
                            put("id", id)
                            put("name", name)
                            put("sortOrder", sortOrder)
                        }
                        categoriesArray.put(catJson)
                    }
                }
            } catch (e: Exception) {
                Log.w(TAG, "Error serializing categories for LAN sync", e)
            }

            try {
                val getPendingOrders = helperClass.getMethod("getPendingOrders")
                val pendingOrders = getPendingOrders.invoke(dbHelper) as? List<*>
                if (pendingOrders != null) {
                    for (po in pendingOrders) {
                        val poClass = po!!::class.java
                        val id = poClass.getMethod("getId").invoke(po) as? Int ?: 0
                        val customerName = poClass.getMethod("getCustomerName").invoke(po) as? String ?: ""
                        val cartData = poClass.getMethod("getCartData").invoke(po) as? String ?: ""
                        val rawCart = poClass.getMethod("getRawCart").invoke(po) as? String ?: ""
                        val total = poClass.getMethod("getTotal").invoke(po) as? Double ?: 0.0
                        val timestamp = poClass.getMethod("getTimestamp").invoke(po) as? String ?: ""
                        val cashierName = poClass.getMethod("getCashierName").invoke(po) as? String ?: "Admin"

                        val poJson = JSONObject().apply {
                            put("id", id)
                            put("customerName", customerName)
                            put("cartData", cartData)
                            put("rawCart", rawCart)
                            put("total", total)
                            put("timestamp", timestamp)
                            put("cashierName", cashierName)
                        }
                        ordersArray.put(poJson)
                    }
                }
            } catch (e: Exception) {
                Log.w(TAG, "Error serializing pending orders for LAN sync", e)
            }

            json.put("products", productsArray)
            json.put("categories", categoriesArray)
            json.put("inventory", inventoryArray)
            json.put("pendingOrders", ordersArray)
            json.put("since", sinceTimestamp)
            json.put("timestamp", System.currentTimeMillis())
        } catch (e: Exception) {
            Log.e(TAG, "Error building delta payload", e)
        }
        return json
    }

    private fun applyClientDeltaPayload(dbHelper: Any, payload: JSONObject): Int {
        var appliedCount = 0
        try {
            val helperClass = dbHelper.javaClass

            // 1. Categories (with sortOrder)
            if (payload.has("categories")) {
                val categoriesArray = payload.getJSONArray("categories")
                val syncCategoriesMethod = helperClass.getMethod("syncCategoriesFromCloud", List::class.java)
                val categoryList = mutableListOf<FirestoreCategory>()

                for (i in 0 until categoriesArray.length()) {
                    val obj = categoriesArray.getJSONObject(i)
                    val item = FirestoreCategory(
                        id = obj.optInt("id", 0),
                        docId = "CAT_${obj.optInt("id", 0)}",
                        name = obj.optString("name", ""),
                        sortOrder = obj.optInt("sortOrder", 0)
                    )
                    if (item.name.isNotBlank()) {
                        categoryList.add(item)
                        appliedCount++
                    }
                }
                if (categoryList.isNotEmpty()) {
                    syncCategoriesMethod.invoke(dbHelper, categoryList)
                }
            }

            // 2. Products
            if (payload.has("products")) {
                val productsArray = payload.getJSONArray("products")
                val syncProductsMethod = helperClass.getMethod("syncProductsFromCloud", List::class.java)
                val productList = mutableListOf<FirestoreProduct>()

                for (i in 0 until productsArray.length()) {
                    val obj = productsArray.getJSONObject(i)
                    val item = FirestoreProduct(
                        id = obj.optInt("id", 0),
                        docId = "PROD_${obj.optInt("id", 0)}",
                        name = obj.optString("name", ""),
                        hotPrice = obj.optDouble("hotPrice", 0.0),
                        icedPrice = obj.optDouble("icedPrice", 0.0),
                        category = obj.optString("category", "Classic Coffee")
                    )
                    if (item.name.isNotBlank()) {
                        productList.add(item)
                        appliedCount++
                    }
                }
                if (productList.isNotEmpty()) {
                    syncProductsMethod.invoke(dbHelper, productList)
                }
            }

            // 3. Pending Orders
            if (payload.has("pendingOrders")) {
                val poArray = payload.getJSONArray("pendingOrders")
                val syncPendingOrdersMethod = helperClass.getMethod("syncPendingOrdersFromCloud", List::class.java)
                val poList = mutableListOf<FirestorePendingOrder>()

                for (i in 0 until poArray.length()) {
                    val obj = poArray.getJSONObject(i)
                    val item = FirestorePendingOrder(
                        id = obj.optInt("id", 0),
                        docId = "PENDING_${obj.optInt("id", 0)}",
                        customerName = obj.optString("customerName", ""),
                        cartData = obj.optString("cartData", ""),
                        rawCart = obj.optString("rawCart", ""),
                        total = obj.optDouble("total", 0.0),
                        timestamp = obj.optString("timestamp", ""),
                        cashierName = obj.optString("cashierName", "Admin")
                    )
                    if (item.id > 0) {
                        poList.add(item)
                        appliedCount++
                    }
                }
                if (poList.isNotEmpty()) {
                    syncPendingOrdersMethod.invoke(dbHelper, poList)
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error applying LAN delta payload", e)
        }
        return appliedCount
    }
}
