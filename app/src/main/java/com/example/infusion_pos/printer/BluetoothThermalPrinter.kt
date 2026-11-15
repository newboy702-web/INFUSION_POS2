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
            adapter.cancelDiscovery()

            val socket = device.createRfcommSocketToServiceRecord(SPP_UUID)
            socket.connect()
            bluetoothSocket = socket
            outputStream = socket.outputStream
            socket.isConnected && outputStream != null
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
