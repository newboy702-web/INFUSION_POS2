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

    fun build(): ByteArray {
        return output.toByteArray()
    }

    companion object {
        fun buildTestReceipt(paperWidth: PrinterPaperWidth, terminalId: String): ByteArray {
            val builder = EscPosBuilder(paperWidth)
            val nowStr = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date())

            builder.setAlign(Alignment.CENTER)
                .setBold(true)
                .setTextSize(doubleWidth = true, doubleHeight = true)
                .line("INFUSION CAFÉ")
                .setTextSize(doubleWidth = false, doubleHeight = false)
                .line("Dual Thermal Printer Test")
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
                .feed(3)
                .cutPaper()

            return builder.build()
        }

        fun buildOrderReceipt(
            order: OrderHistoryItem,
            paperWidth: PrinterPaperWidth,
            storeName: String = "Infusion Café",
            terminalId: String = "TERMINAL_01"
        ): ByteArray {
            val builder = EscPosBuilder(paperWidth)

            builder.setAlign(Alignment.CENTER)
                .setBold(true)
                .setTextSize(doubleWidth = true, doubleHeight = true)
                .line(storeName)
                .setTextSize(doubleWidth = false, doubleHeight = false)
                .line("Official Receipt")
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
                .line("Thank you for your visit!")
                .line("Please come again.")
                .feed(3)
                .cutPaper()

            return builder.build()
        }
    }
}
