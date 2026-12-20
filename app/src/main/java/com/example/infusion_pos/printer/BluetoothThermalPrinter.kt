package com.example.infusion_pos.printer

import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothSocket
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.OutputStream
import java.util.UUID

class BluetoothThermalPrinter(
    private val macAddress: String
) : ThermalPrinter {

    companion object {
        val SPP_UUID: UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB")
    }

    private var bluetoothSocket: BluetoothSocket? = null
    private var outputStream: OutputStream? = null

    @SuppressLint("MissingPermission")
    override suspend fun connect(): Boolean = withContext(Dispatchers.IO) {
        if (macAddress.isBlank()) return@withContext false
        try {
            @Suppress("DEPRECATION")
            val adapter = BluetoothAdapter.getDefaultAdapter() ?: return@withContext false
            if (!adapter.isEnabled) return@withContext false

            val device: BluetoothDevice = adapter.getRemoteDevice(macAddress)
            try {
                adapter.cancelDiscovery()
            } catch (_: Exception) {}

            var socket: BluetoothSocket? = null

            // Fallback 1: Standard SPP UUID RFCOMM socket
            try {
                socket = device.createRfcommSocketToServiceRecord(SPP_UUID)
                socket.connect()
            } catch (e1: Exception) {
                e1.printStackTrace()
                try { socket?.close() } catch (_: Exception) {}
                socket = null
            }

            // Fallback 2: Insecure SPP RFCOMM socket
            if (socket == null || !socket.isConnected) {
                try {
                    socket = device.createInsecureRfcommSocketToServiceRecord(SPP_UUID)
                    socket.connect()
                } catch (e2: Exception) {
                    e2.printStackTrace()
                    try { socket?.close() } catch (_: Exception) {}
                    socket = null
                }
            }

            // Fallback 3: Reflection on hidden createRfcommSocket(1)
            if (socket == null || !socket.isConnected) {
                try {
                    val method = device.javaClass.getMethod("createRfcommSocket", Int::class.javaPrimitiveType)
                    socket = method.invoke(device, 1) as? BluetoothSocket
                    socket?.connect()
                } catch (e3: Exception) {
                    e3.printStackTrace()
                    try { socket?.close() } catch (_: Exception) {}
                    socket = null
                }
            }

            if (socket != null && socket.isConnected) {
                bluetoothSocket = socket
                outputStream = socket.outputStream
                true
            } else {
                disconnectInternal()
                false
            }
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
            bluetoothSocket?.close()
        } catch (_: Exception) {}
        outputStream = null
        bluetoothSocket = null
    }
}
