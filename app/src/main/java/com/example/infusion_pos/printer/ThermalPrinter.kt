package com.example.infusion_pos.printer

interface ThermalPrinter {
    suspend fun connect(): Boolean
    suspend fun disconnect()
    suspend fun printReceipt(receiptBytes: ByteArray): Boolean
}

enum class PrinterConnectionType {
    WIFI,
    BLUETOOTH
}

enum class PrinterPaperWidth(val mm: Int, val maxChars: Int) {
    WIDTH_58MM(58, 32),
    WIDTH_80MM(80, 48)
}
