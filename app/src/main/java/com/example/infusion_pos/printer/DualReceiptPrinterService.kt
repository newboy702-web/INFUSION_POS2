package com.example.infusion_pos.printer

import android.Manifest
import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothManager
import android.content.Context
import android.content.pm.PackageManager
import android.net.wifi.WifiManager
import android.os.Build
import androidx.core.content.ContextCompat
import com.example.infusion_pos.AppPreferencesManager
import com.example.infusion_pos.OrderHistoryItem
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import java.net.Inet4Address
import java.net.InetSocketAddress
import java.net.NetworkInterface
import java.net.Socket

data class PairedBluetoothDevice(
    val name: String,
    val address: String
)

data class DiscoveredWifiPrinter(
    val ipAddress: String,
    val port: Int = 9100,
    val displayName: String = "Wi-Fi Printer ($ipAddress:$port)"
)

object DualReceiptPrinterService {

    data class PrintResult(
        val success: Boolean,
        val usedConnectionType: PrinterConnectionType?,
        val errorMessage: String? = null
    )

    fun hasBluetoothPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.BLUETOOTH_CONNECT
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun isBluetoothSupported(context: Context): Boolean {
        val bluetoothManager = context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
        @Suppress("DEPRECATION")
        val bluetoothAdapter = bluetoothManager?.adapter ?: BluetoothAdapter.getDefaultAdapter()
        return bluetoothAdapter != null
    }

    fun isBluetoothEnabled(context: Context): Boolean {
        return try {
            val bluetoothManager = context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
            @Suppress("DEPRECATION")
            val bluetoothAdapter = bluetoothManager?.adapter ?: BluetoothAdapter.getDefaultAdapter()
            bluetoothAdapter != null && bluetoothAdapter.isEnabled
        } catch (_: Exception) {
            false
        }
    }

    @SuppressLint("MissingPermission")
    fun getPairedBluetoothDevices(context: Context): List<PairedBluetoothDevice> {
        val list = mutableListOf<PairedBluetoothDevice>()
        if (!hasBluetoothPermission(context)) {
            return list
        }
        try {
            val bluetoothManager = context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
            @Suppress("DEPRECATION")
            val bluetoothAdapter = bluetoothManager?.adapter ?: BluetoothAdapter.getDefaultAdapter()
            if (bluetoothAdapter != null && bluetoothAdapter.isEnabled) {
                val bonded = bluetoothAdapter.bondedDevices
                if (bonded != null) {
                    for (dev in bonded) {
                        val name = try { dev.name } catch (_: Exception) { null } ?: "Thermal Printer (${dev.address})"
                        list.add(PairedBluetoothDevice(name, dev.address))
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return list
    }

    suspend fun scanLocalNetworkForPrinters(context: Context): List<DiscoveredWifiPrinter> = withContext(Dispatchers.IO) {
        val discovered = mutableListOf<DiscoveredWifiPrinter>()
        val wifiManager = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager
        @Suppress("DEPRECATION")
        val dhcpInfo = wifiManager?.dhcpInfo

        val subnetPrefix = if (dhcpInfo != null && dhcpInfo.ipAddress != 0) {
            val ip = dhcpInfo.ipAddress
            "${ip and 0xFF}.${ip shr 8 and 0xFF}.${ip shr 16 and 0xFF}."
        } else {
            getLocalSubnetPrefix() ?: "192.168.1."
        }

        val portsToTest = listOf(9100, 9101, 631)
        val jobs = mutableListOf<Deferred<DiscoveredWifiPrinter?>>()

        coroutineScope {
            for (i in 1..254) {
                val targetIp = "$subnetPrefix$i"
                for (port in portsToTest) {
                    jobs.add(async(Dispatchers.IO) {
                        if (testTcpPort(targetIp, port, timeoutMs = 350)) {
                            DiscoveredWifiPrinter(
                                ipAddress = targetIp,
                                port = port,
                                displayName = "Network Thermal Printer ($targetIp:$port)"
                            )
                        } else null
                    })
                }
            }
            val results = jobs.awaitAll().filterNotNull()
            discovered.addAll(results.distinctBy { "${it.ipAddress}:${it.port}" })
        }

        discovered
    }

    private fun testTcpPort(ip: String, port: Int, timeoutMs: Int): Boolean {
        return try {
            val socket = Socket()
            socket.connect(InetSocketAddress(ip, port), timeoutMs)
            socket.close()
            true
        } catch (_: Exception) {
            false
        }
    }

    private fun getLocalSubnetPrefix(): String? {
        try {
            val interfaces = NetworkInterface.getNetworkInterfaces()
            while (interfaces.hasMoreElements()) {
                val intf = interfaces.nextElement()
                if (intf.isLoopback || !intf.isUp) continue
                val addrs = intf.inetAddresses
                while (addrs.hasMoreElements()) {
                    val addr = addrs.nextElement()
                    if (!addr.isLoopbackAddress && addr is Inet4Address) {
                        val host = addr.hostAddress ?: continue
                        val parts = host.split(".")
                        if (parts.size == 4) {
                            return "${parts[0]}.${parts[1]}.${parts[2]}."
                        }
                    }
                }
            }
        } catch (_: Exception) {}
        return null
    }

    suspend fun printReceipt(
        context: Context,
        prefsManager: AppPreferencesManager,
        receiptBytes: ByteArray
    ): PrintResult = withContext(Dispatchers.IO) {
        val primaryType = if (prefsManager.getPrinterConnectionType() == "BLUETOOTH") {
            PrinterConnectionType.BLUETOOTH
        } else {
            PrinterConnectionType.WIFI
        }

        val isAutoFallback = prefsManager.isPrinterAutoFallbackEnabled()

        // 1. Attempt Primary Connection
        val primaryPrinter = createPrinter(primaryType, prefsManager)
        if (primaryPrinter != null && primaryPrinter.connect()) {
            val printed = primaryPrinter.printReceipt(receiptBytes)
            primaryPrinter.disconnect()
            if (printed) {
                return@withContext PrintResult(success = true, usedConnectionType = primaryType)
            }
        }

        // 2. Attempt Secondary Connection if Auto-Fallback is enabled
        if (isAutoFallback) {
            val secondaryType = if (primaryType == PrinterConnectionType.WIFI) {
                PrinterConnectionType.BLUETOOTH
            } else {
                PrinterConnectionType.WIFI
            }

            val secondaryPrinter = createPrinter(secondaryType, prefsManager)
            if (secondaryPrinter != null && secondaryPrinter.connect()) {
                val printed = secondaryPrinter.printReceipt(receiptBytes)
                secondaryPrinter.disconnect()
                if (printed) {
                    return@withContext PrintResult(success = true, usedConnectionType = secondaryType)
                }
            }
        }

        val err = "Failed to connect or print via ${primaryType.name}" +
                (if (isAutoFallback) " and fallback secondary connection." else ".")
        PrintResult(success = false, usedConnectionType = null, errorMessage = err)
    }

    suspend fun printTestReceipt(
        context: Context,
        prefsManager: AppPreferencesManager
    ): PrintResult {
        val paperWidth = if (prefsManager.getPrinterPaperWidth() == "80mm") {
            PrinterPaperWidth.WIDTH_80MM
        } else {
            PrinterPaperWidth.WIDTH_58MM
        }
        val terminalId = prefsManager.getTerminalId()
        val storeName = prefsManager.getReceiptStoreName()
        val storeAddress = prefsManager.getReceiptStoreAddress()
        val footerNote = prefsManager.getReceiptFooterNote()
        val qrEnabled = prefsManager.isReceiptQrEnabled()
        val qrData = if (qrEnabled) prefsManager.getReceiptQrData() else ""
        val feedLines = prefsManager.getPrinterFeedLines()

        val bytes = EscPosBuilder.buildTestReceipt(
            context = context,
            paperWidth = paperWidth,
            terminalId = terminalId,
            storeName = storeName,
            storeAddress = storeAddress,
            footerNote = footerNote,
            qrData = qrData,
            feedLines = feedLines
        )
        return printReceipt(context, prefsManager, bytes)
    }

    suspend fun printOrderReceipt(
        context: Context,
        prefsManager: AppPreferencesManager,
        order: OrderHistoryItem
    ): PrintResult {
        val paperWidth = if (prefsManager.getPrinterPaperWidth() == "80mm") {
            PrinterPaperWidth.WIDTH_80MM
        } else {
            PrinterPaperWidth.WIDTH_58MM
        }
        val terminalId = prefsManager.getTerminalId()
        val storeName = prefsManager.getReceiptStoreName()
        val storeAddress = prefsManager.getReceiptStoreAddress()
        val footerNote = prefsManager.getReceiptFooterNote()
        val qrEnabled = prefsManager.isReceiptQrEnabled()
        val qrData = if (qrEnabled) prefsManager.getReceiptQrData() else ""
        val feedLines = prefsManager.getPrinterFeedLines()

        val bytes = EscPosBuilder.buildOrderReceipt(
            context = context,
            order = order,
            paperWidth = paperWidth,
            storeName = storeName,
            storeAddress = storeAddress,
            footerNote = footerNote,
            qrData = qrData,
            terminalId = terminalId,
            feedLines = feedLines
        )
        return printReceipt(context, prefsManager, bytes)
    }

    private fun createPrinter(
        type: PrinterConnectionType,
        prefsManager: AppPreferencesManager
    ): ThermalPrinter? {
        return when (type) {
            PrinterConnectionType.WIFI -> {
                val ip = prefsManager.getPrinterIpAddress()
                val port = prefsManager.getPrinterPort()
                if (ip.isNotBlank()) WifiThermalPrinter(ip, port) else null
            }
            PrinterConnectionType.BLUETOOTH -> {
                val mac = prefsManager.getPrinterBluetoothMac()
                if (mac.isNotBlank()) BluetoothThermalPrinter(mac) else null
            }
        }
    }
}
