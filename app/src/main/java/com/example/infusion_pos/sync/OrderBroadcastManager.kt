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
                    val targets = mutableListOf<InetAddress>()
                    try {
                        targets.add(InetAddress.getByName("255.255.255.255"))
                    } catch (_: Exception) {}
                    try {
                        targets.add(getWifiBroadcastAddress(context))
                    } catch (_: Exception) {}

                    for (target in targets.distinct()) {
                        try {
                            val packet = DatagramPacket(payload, payload.size, target, PORT)
                            socket.send(packet)
                        } catch (e: Exception) {
                            Log.w(TAG, "Error sending broadcast packet to $target", e)
                        }
                    }
                    Log.d(TAG, "Sent UDP broadcast order #${pendingOrder.id} from $stationName ($deviceId)")
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error sending UDP order broadcast", e)
            }
        }
    }

    private fun getWifiBroadcastAddress(context: Context): InetAddress {
        try {
            val wifiManager = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager
            val dhcp = wifiManager.dhcpInfo
            if (dhcp != null && dhcp.ipAddress != 0) {
                val broadcast = (dhcp.ipAddress and dhcp.netmask) or dhcp.netmask.inv()
                val quads = ByteArray(4)
                for (k in 0..3) {
                    quads[k] = (broadcast shr (k * 8) and 0xFF).toByte()
                }
                return InetAddress.getByAddress(quads)
            }
        } catch (e: Exception) {
            Log.w(TAG, "Error calculating Wi-Fi subnet broadcast address", e)
        }
        return InetAddress.getByName("255.255.255.255")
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

                        val event = json.optString("event")
                        if (event == "DISCOVER_HOST") {
                            val hostIp = LocalWifiSyncManager.getLocalWifiIpAddress(context)
                            val replyJson = JSONObject().apply {
                                put("event", "HOST_ANNOUNCE")
                                put("hostIp", hostIp)
                                put("port", 8765)
                                put("deviceName", "Host Primary Server")
                            }
                            val replyPayload = replyJson.toString().toByteArray(Charsets.UTF_8)
                            val replyPacket = DatagramPacket(replyPayload, replyPayload.size, packet.address, packet.port)
                            socket.send(replyPacket)
                            Log.d(TAG, "[Auto-Discovery] Replied to DISCOVER_HOST from ${packet.address.hostAddress} with Host IP $hostIp:8765")
                            continue
                        }

                        if (event == "NEW_PENDING_ORDER") {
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
            if (multicastLock == null) {
                val wifiManager = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager
                multicastLock = wifiManager.createMulticastLock("InfusionPosMulticastLock").apply {
                    setReferenceCounted(true)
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
