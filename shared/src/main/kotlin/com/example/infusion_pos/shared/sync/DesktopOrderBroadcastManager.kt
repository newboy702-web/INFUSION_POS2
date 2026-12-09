package com.example.infusion_pos.shared.sync

import com.example.infusion_pos.shared.models.PendingOrder
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.InetAddress

object DesktopOrderBroadcastManager {
    private const val PORT = 9876
    private var listeningJob: Job? = null

    fun sendOrderBroadcast(
        pendingOrder: PendingOrder,
        deviceId: String = "DESKTOP_POS_01",
        stationName: String = "Windows POS"
    ) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val escape = { str: String ->
                    str.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n")
                }

                val jsonPayload = """
                    {
                      "event": "NEW_PENDING_ORDER",
                      "id": ${pendingOrder.id},
                      "docId": "PENDING_${pendingOrder.id}",
                      "customerName": "${escape(pendingOrder.customerName)}",
                      "cartData": "${escape(pendingOrder.rawCart)}",
                      "rawCart": "${escape(pendingOrder.rawCart)}",
                      "total": ${pendingOrder.totalAmount},
                      "timestamp": "${escape(pendingOrder.timestamp)}",
                      "cashierName": "Admin",
                      "stationName": "${escape(stationName)}",
                      "deviceId": "${escape(deviceId)}"
                    }
                """.trimIndent()

                val payload = jsonPayload.toByteArray(Charsets.UTF_8)

                DatagramSocket().use { socket ->
                    socket.broadcast = true
                    val broadcastAddr = InetAddress.getByName("255.255.255.255")
                    val packet = DatagramPacket(payload, payload.size, broadcastAddr, PORT)
                    socket.send(packet)
                    println("Desktop UDP Broadcast sent for pending order #${pendingOrder.id}")
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun startListening(
        currentDeviceId: String = "DESKTOP_POS_01",
        onNewOrderReceived: (PendingOrder) -> Unit
    ) {
        stopListening()

        listeningJob = CoroutineScope(Dispatchers.IO).launch {
            var socket: DatagramSocket? = null
            try {
                socket = DatagramSocket(PORT).apply {
                    reuseAddress = true
                    soTimeout = 3000
                }
                println("Started Desktop UDP order listener on port $PORT...")

                val buffer = ByteArray(8192)
                while (isActive) {
                    try {
                        val packet = DatagramPacket(buffer, buffer.size)
                        socket.receive(packet)
                        val message = String(packet.data, 0, packet.length, Charsets.UTF_8)

                        if (message.contains("\"event\"") && message.contains("NEW_PENDING_ORDER")) {
                            val senderDeviceId = extractJsonString(message, "deviceId")
                            if (senderDeviceId.isNotBlank() && senderDeviceId == currentDeviceId) {
                                continue
                            }

                            val id = extractJsonInt(message, "id") ?: 0
                            val customerName = extractJsonString(message, "customerName").ifBlank { "Guest" }
                            val ts = extractJsonString(message, "timestamp")
                            val rawCart = extractJsonString(message, "rawCart").ifBlank { extractJsonString(message, "cartData") }
                            val total = extractJsonDouble(message, "total") ?: 0.0

                            if (id > 0) {
                                val order = PendingOrder(
                                    id = id,
                                    customerName = customerName,
                                    timestamp = ts,
                                    rawCart = rawCart,
                                    totalAmount = total
                                )
                                withContext(Dispatchers.Main) {
                                    onNewOrderReceived(order)
                                }
                            }
                        }
                    } catch (_: java.net.SocketTimeoutException) {
                        // Regular timeout tick
                    } catch (e: Exception) {
                        if (isActive) e.printStackTrace()
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                socket?.close()
            }
        }
    }

    fun stopListening() {
        listeningJob?.cancel()
        listeningJob = null
    }

    private fun extractJsonString(json: String, key: String): String {
        val pattern = Regex("""(?s)"$key"\s*:\s*"([^"]*)"""")
        return pattern.find(json)?.groupValues?.get(1) ?: ""
    }

    private fun extractJsonInt(json: String, key: String): Int? {
        val pattern = Regex("""(?s)"$key"\s*:\s*"?(\d+)"?""")
        return pattern.find(json)?.groupValues?.get(1)?.toIntOrNull()
    }

    private fun extractJsonDouble(json: String, key: String): Double? {
        val pattern = Regex("""(?s)"$key"\s*:\s*"?([\d.]+)"?""")
        return pattern.find(json)?.groupValues?.get(1)?.toDoubleOrNull()
    }
}
