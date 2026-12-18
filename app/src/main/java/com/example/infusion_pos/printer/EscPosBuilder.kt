package com.example.infusion_pos.printer

import com.example.infusion_pos.OrderHistoryItem
import java.io.ByteArrayOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class EscPosBuilder(private val paperWidth: PrinterPaperWidth = PrinterPaperWidth.WIDTH_58MM) {

    private val output = ByteArrayOutputStream()
    private val maxChars: Int = paperWidth.maxChars

    enum class Alignment(val code: Byte) {
        LEFT(0x00),
        CENTER(0x01),
        RIGHT(0x02)
    }

    init {
        initPrinter()
    }

    fun initPrinter(): EscPosBuilder {
        output.write(byteArrayOf(0x1B, 0x40)) // ESC @ (Initialize)
        return this
    }

    fun setAlign(alignment: Alignment): EscPosBuilder {
        output.write(byteArrayOf(0x1B, 0x61, alignment.code)) // ESC a n
        return this
    }

    fun setBold(enabled: Boolean): EscPosBuilder {
        val code: Byte = if (enabled) 0x01 else 0x00
        output.write(byteArrayOf(0x1B, 0x45, code)) // ESC E n
        return this
    }

    fun setTextSize(doubleWidth: Boolean = false, doubleHeight: Boolean = false): EscPosBuilder {
        var size = 0
        if (doubleWidth) size = size or 0x10
        if (doubleHeight) size = size or 0x01
        output.write(byteArrayOf(0x1D, 0x21, size.toByte())) // GS ! n
        return this
    }

    fun line(text: String = ""): EscPosBuilder {
        val bytes = (text + "\n").toByteArray(Charsets.UTF_8)
        output.write(bytes)
        return this
    }

    fun twoColumnRow(left: String, right: String): EscPosBuilder {
        val availableLeftWidth = (maxChars - right.length - 1).coerceAtLeast(1)
        val trimmedLeft = if (left.length > availableLeftWidth) {
            left.substring(0, availableLeftWidth)
        } else {
            left
        }
        val spaceCount = maxChars - trimmedLeft.length - right.length
        val spaces = " ".repeat(spaceCount.coerceAtLeast(1))
        line("$trimmedLeft$spaces$right")
        return this
    }

    fun divider(char: Char = '-'): EscPosBuilder {
        line(char.toString().repeat(maxChars))
        return this
    }

    fun feed(lines: Int = 3): EscPosBuilder {
        output.write(byteArrayOf(0x1B, 0x64, lines.toByte())) // ESC d n
        return this
    }

    fun cutPaper(): EscPosBuilder {
        output.write(byteArrayOf(0x1D, 0x56, 0x42, 0x00)) // GS V B 0 (Full/Partial Cut)
        return this
    }

    fun addQrCode(data: String, moduleSize: Int = 6): EscPosBuilder {
        if (data.isBlank()) return this
        val dataBytes = data.toByteArray(Charsets.UTF_8)
        val pL = (dataBytes.size + 3) % 256
        val pH = (dataBytes.size + 3) / 256

        // Function 165: Select QR code model (Model 2)
        output.write(byteArrayOf(0x1D, 0x28, 0x6B, 0x04, 0x00, 0x31, 0x41, 0x32, 0x00))
        // Function 167: Set QR code size (module size 1-16)
        output.write(byteArrayOf(0x1D, 0x28, 0x6B, 0x03, 0x00, 0x31, 0x43, moduleSize.coerceIn(1, 16).toByte()))
        // Function 169: Set error correction level (Level M = 0x31)
        output.write(byteArrayOf(0x1D, 0x28, 0x6B, 0x03, 0x00, 0x31, 0x45, 0x31))
        // Function 180: Store data in QR code symbol storage area
        output.write(byteArrayOf(0x1D, 0x28, 0x6B, pL.toByte(), pH.toByte(), 0x31, 0x50, 0x30))
        output.write(dataBytes)
        // Function 181: Print QR code symbol
        output.write(byteArrayOf(0x1D, 0x28, 0x6B, 0x03, 0x00, 0x31, 0x51, 0x30))
        return this
    }

    fun build(): ByteArray {
        return output.toByteArray()
    }

    companion object {
        fun buildTestReceipt(
            paperWidth: PrinterPaperWidth,
            terminalId: String,
            storeName: String = "Infusion Café",
            storeAddress: String = "",
            footerNote: String = "Thank you for your visit!\nPlease come again.",
            showQr: Boolean = true,
            qrData: String = "https://www.facebook.com/share/1Cb89qP1vg/?mibextid=wwXIfr"
        ): ByteArray {
            val builder = EscPosBuilder(paperWidth)
            val nowStr = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date())

            builder.setAlign(Alignment.CENTER)
                .setBold(true)
                .setTextSize(doubleWidth = true, doubleHeight = true)
                .line(storeName.ifBlank { "Infusion Café" })
                .setTextSize(doubleWidth = false, doubleHeight = false)

            if (storeAddress.isNotBlank()) {
                storeAddress.split("\n").forEach { lineStr ->
                    if (lineStr.isNotBlank()) builder.line(lineStr.trim())
                }
            }

            builder.line("Dual Thermal Printer Test")
                .divider('=')
                .setAlign(Alignment.LEFT)
                .setBold(false)
                .twoColumnRow("Terminal:", terminalId)
                .twoColumnRow("Paper Width:", "${paperWidth.mm}mm")
                .twoColumnRow("Date / Time:", nowStr)
                .divider('-')
                .setAlign(Alignment.CENTER)
                .setBold(true)
                .line("✅ PRINTER CONNECTION WORKING!")
                .setBold(false)
                .line("ESC/POS Format Validated")
                .divider('-')

            if (footerNote.isNotBlank()) {
                footerNote.split("\n").forEach { lineStr ->
                    if (lineStr.isNotBlank()) builder.line(lineStr.trim())
                }
            }

            if (showQr && qrData.isNotBlank()) {
                builder.line()
                    .addQrCode(qrData, moduleSize = if (paperWidth == PrinterPaperWidth.WIDTH_80MM) 7 else 5)
                    .setBold(true)
                    .line("Scan QR for Info / Page")
                    .setBold(false)
                    .line(qrData.take(builder.maxChars))
            }

            builder.feed(3)
                .cutPaper()

            return builder.build()
        }

        fun buildOrderReceipt(
            order: OrderHistoryItem,
            paperWidth: PrinterPaperWidth,
            storeName: String = "Infusion Café",
            terminalId: String = "TERMINAL_01",
            storeAddress: String = "",
            footerNote: String = "Thank you for your visit!\nPlease come again.",
            showQr: Boolean = true,
            qrData: String = "https://www.facebook.com/share/1Cb89qP1vg/?mibextid=wwXIfr"
        ): ByteArray {
            val builder = EscPosBuilder(paperWidth)

            builder.setAlign(Alignment.CENTER)
                .setBold(true)
                .setTextSize(doubleWidth = true, doubleHeight = true)
                .line(storeName.ifBlank { "Infusion Café" })
                .setTextSize(doubleWidth = false, doubleHeight = false)

            if (storeAddress.isNotBlank()) {
                storeAddress.split("\n").forEach { lineStr ->
                    if (lineStr.isNotBlank()) builder.line(lineStr.trim())
                }
            }

            builder.line("Official Receipt")
                .divider('=')
                .setAlign(Alignment.LEFT)
                .setBold(false)
                .twoColumnRow("Order ID:", "#${order.id}")
                .twoColumnRow("Customer:", order.customerName)
                .twoColumnRow("Cashier:", order.cashierName)
                .twoColumnRow("Terminal:", terminalId)
                .twoColumnRow("Date:", order.timestamp)
                .divider('-')
                .setBold(true)
                .twoColumnRow("ITEMS", "PRICE")
                .setBold(false)
                .divider('-')

            // Parse items summary (e.g. "Latte (Hot) x 2 - ₱200.00; Cappuccino x 1 - ₱100.00")
            val items = order.itemsSummary.split(";").map { it.trim() }.filter { it.isNotBlank() }
            if (items.isNotEmpty()) {
                for (item in items) {
                    val parts = item.split(" - ₱")
                    if (parts.size == 2) {
                        builder.twoColumnRow(parts[0], "₱${parts[1]}")
                    } else {
                        builder.line(item)
                    }
                }
            } else {
                builder.line(order.itemsSummary)
            }

            builder.divider('-')
                .twoColumnRow("Gross Amount:", "₱${String.format(Locale.US, "%.2f", order.grossAmount)}")

            if (order.feeAmount > 0) {
                builder.twoColumnRow("Service / Fee:", "₱${String.format(Locale.US, "%.2f", order.feeAmount)}")
            }

            builder.setBold(true)
                .twoColumnRow("TOTAL DUE:", "₱${String.format(Locale.US, "%.2f", order.total)}")
                .setBold(false)
                .twoColumnRow("Payment Method:", order.paymentMethod)

            if (order.isVoided) {
                builder.divider('*')
                    .setAlign(Alignment.CENTER)
                    .setBold(true)
                    .line("*** TRANSACTION VOIDED ***")
                    .setBold(false)
            }

            builder.divider('=')
                .setAlign(Alignment.CENTER)

            if (footerNote.isNotBlank()) {
                footerNote.split("\n").forEach { lineStr ->
                    if (lineStr.isNotBlank()) builder.line(lineStr.trim())
                }
            } else {
                builder.line("Thank you for your visit!")
                    .line("Please come again.")
            }

            if (showQr && qrData.isNotBlank()) {
                builder.line()
                    .addQrCode(qrData, moduleSize = if (paperWidth == PrinterPaperWidth.WIDTH_80MM) 7 else 5)
                    .setBold(true)
                    .line("Scan QR for Info / Page")
                    .setBold(false)
                    .line(qrData.take(builder.maxChars))
            }

            builder.feed(3)
                .cutPaper()

            return builder.build()
        }
    }
}
