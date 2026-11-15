package com.example.infusion_pos.printer

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.OutputStream
import java.net.InetSocketAddress
import java.net.Socket

class WifiThermalPrinter(
    private val ipAddress: String,
    private val port: Int = 9100,
    private val timeoutMs: Int = 3000
) : ThermalPrinter {
    private var socket: Socket? = null
    private var outputStream: OutputStream? = null

    override suspend fun connect(): Boolean = withContext(Dispatchers.IO) {
        if (ipAddress.isBlank()) return@withContext false
        try {
            val sock = Socket()
            sock.connect(InetSocketAddress(ipAddress, port), timeoutMs)
            sock.soTimeout = timeoutMs
            socket = sock
            outputStream = sock.getOutputStream()
            sock.isConnected && outputStream != null
        } catch (e: Exception) {
            e.printStackTrace()
            disconnectInternal()
            false
        }
    }

    override suspend fun printReceipt(receiptBytes: ByteArray): Boolean = withContext(Dispatchers.IO) {
        try {
            val stream = outputStream ?: return@withContext false
            stream.write(receiptBytes)
            stream.flush()
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    override suspend fun disconnect() = withContext(Dispatchers.IO) {
        disconnectInternal()
    }

    private fun disconnectInternal() {
        try {
            outputStream?.close()
        } catch (_: Exception) {}
        try {
            socket?.close()
        } catch (_: Exception) {}
        outputStream = null
        socket = null
    }
}
