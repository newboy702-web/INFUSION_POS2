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
import org.json.JSONObject
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.InetAddress

object OrderBroadcastManager {
    private const val PORT = 9876
    private const val TAG = "OrderBroadcast"
    private var listeningJob: Job? = null
    private var multicastLock: WifiManager.MulticastLock? = null

    fun sendOrderBroadcast(
        context: Context,
        pendingOrder: FirestorePendingOrder,
        deviceId: String,
        stationName: String
    ) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val json = JSONObject().apply {
                    put("event", "NEW_PENDING_ORDER")
                    put("id", pendingOrder.id)
                    put("docId", pendingOrder.docId)
                    put("customerName", pendingOrder.customerName)
                    put("cartData", pendingOrder.cartData)
                    put("rawCart", pendingOrder.rawCart)
                    put("total", pendingOrder.total)
                    put("timestamp", pendingOrder.timestamp)
                    put("cashierName", pendingOrder.cashierName)
                    put("stationName", stationName)
                    put("deviceId", deviceId)
                }

                val payload = json.toString().toByteArray(Charsets.UTF_8)

                acquireMulticastLock(context)

                DatagramSocket().use { socket ->
                    socket.broadcast = true
                    val broadcastAddr = InetAddress.getByName("255.255.255.255")
                    val packet = DatagramPacket(payload, payload.size, broadcastAddr, PORT)
                    socket.send(packet)
                    Log.d(TAG, "Sent UDP broadcast order #${pendingOrder.id} from $stationName ($deviceId)")
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error sending UDP order broadcast", e)
            }
        }
    }

    fun startListening(
        context: Context,
        currentDeviceId: String,
        onNewOrderReceived: (FirestorePendingOrder) -> Unit
    ) {
        stopListening()
        acquireMulticastLock(context)

        listeningJob = CoroutineScope(Dispatchers.IO).launch {
            var socket: DatagramSocket? = null
            try {
                socket = DatagramSocket(PORT).apply {
                    reuseAddress = true
                    soTimeout = 3000
                }
                Log.d(TAG, "Started UDP order listener on port $PORT...")

                val buffer = ByteArray(4096)
                while (isActive) {
                    try {
                        val packet = DatagramPacket(buffer, buffer.size)
                        socket.receive(packet)
                        val message = String(packet.data, 0, packet.length, Charsets.UTF_8)
                        val json = JSONObject(message)

                        if (json.optString("event") == "NEW_PENDING_ORDER") {
                            val senderDeviceId = json.optString("deviceId")
                            if (senderDeviceId.isNotBlank() && senderDeviceId == currentDeviceId) {
                                // Ignore self-generated broadcast packets
                                continue
                            }

                            val order = FirestorePendingOrder(
                                id = json.optInt("id", 0),
                                docId = json.optString("docId", ""),
                                customerName = json.optString("customerName", ""),
                                cartData = json.optString("cartData", ""),
                                rawCart = json.optString("rawCart", ""),
                                total = json.optDouble("total", 0.0),
                                timestamp = json.optString("timestamp", ""),
                                cashierName = json.optString("cashierName", "Admin"),
                                createdByDeviceId = senderDeviceId,
                                stationName = json.optString("stationName", "")
                            )

                            Log.d(TAG, "Received UDP pending order #${order.id} from ${order.stationName} (${order.cashierName})")
                            withContext(Dispatchers.Main) {
                                onNewOrderReceived(order)
                            }
                        }
                    } catch (_: java.net.SocketTimeoutException) {
                        // Expected timeout tick
                    } catch (e: Exception) {
                        if (isActive) Log.w(TAG, "Error receiving packet", e)
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "UDP Listener socket error", e)
            } finally {
                socket?.close()
            }
        }
    }

    fun stopListening() {
        listeningJob?.cancel()
        listeningJob = null
        releaseMulticastLock()
    }

    private fun acquireMulticastLock(context: Context) {
        try {
            if (multicastLock == null || multicastLock?.isHeld == false) {
                val wifiManager = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager
                multicastLock = wifiManager.createMulticastLock("InfusionPosMulticastLock").apply {
                    setReferenceCounted(false)
                    acquire()
                }
            }
        } catch (e: Exception) {
            Log.w(TAG, "Could not acquire multicast lock", e)
        }
    }

    private fun releaseMulticastLock() {
        try {
            multicastLock?.let {
                if (it.isHeld) it.release()
            }
            multicastLock = null
        } catch (_: Exception) {}
    }
}
