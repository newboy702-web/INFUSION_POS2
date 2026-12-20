package com.example.infusion_pos.printer

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color as AndroidColor
import androidx.core.content.ContextCompat
import com.example.infusion_pos.OrderHistoryItem
import com.example.infusion_pos.R
import java.io.ByteArrayOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class EscPosBuilder(
    private val paperWidth: PrinterPaperWidth = PrinterPaperWidth.WIDTH_58MM,
    private val leftMarginOffset: Int = if (paperWidth == PrinterPaperWidth.WIDTH_58MM) -1 else 0
) {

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
        val cleanText = sanitize(text)
        val bytes = (cleanText + "\n").toByteArray(Charsets.ISO_8859_1)
        output.write(bytes)
        return this
    }

    fun centerLine(text: String, doubleWidth: Boolean = false): EscPosBuilder {
        val clean = sanitize(text)
        val effectiveCharWidth = if (doubleWidth) clean.length * 2 else clean.length
        if (effectiveCharWidth >= maxChars) {
            line(clean)
        } else {
            val basePadding = (maxChars - effectiveCharWidth) / 2
            val padSpaces = (basePadding + leftMarginOffset).coerceAtLeast(0)
            val padded = " ".repeat(padSpaces) + clean
            line(padded)
        }
        return this
    }

    fun twoColumnRow(left: String, right: String): EscPosBuilder {
        val cleanLeft = sanitize(left)
        val cleanRight = sanitize(right)

        val availableLeftWidth = (maxChars - cleanRight.length - 1).coerceAtLeast(1)
        val trimmedLeft = if (cleanLeft.length > availableLeftWidth) {
            cleanLeft.substring(0, availableLeftWidth)
        } else {
            cleanLeft
        }
        val spaceCount = maxChars - trimmedLeft.length - cleanRight.length
        val spaces = " ".repeat(spaceCount.coerceAtLeast(1))
        line("$trimmedLeft$spaces$cleanRight")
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

    fun printLogo(context: Context, targetWidthPx: Int = 184): EscPosBuilder {
        try {
            val drawable = ContextCompat.getDrawable(context, R.drawable.shop_logo)
                ?: ContextCompat.getDrawable(context, R.drawable.infusion_cafe_logo)

            if (drawable != null) {
                val intrinsicW = if (drawable.intrinsicWidth > 0) drawable.intrinsicWidth else 180
                val intrinsicH = if (drawable.intrinsicHeight > 0) drawable.intrinsicHeight else 90
                val bitmap = Bitmap.createBitmap(intrinsicW, intrinsicH, Bitmap.Config.ARGB_8888)
                val canvas = Canvas(bitmap)
                canvas.drawColor(AndroidColor.WHITE)
                drawable.setBounds(0, 0, canvas.width, canvas.height)
                drawable.draw(canvas)

                printBitmap(bitmap, targetWidthPx)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return this
    }

    fun printBitmap(bitmap: Bitmap, targetWidthPx: Int = 184): EscPosBuilder {
        try {
            val aspectRatio = bitmap.height.toFloat() / bitmap.width.toFloat()
            val targetHeightPx = (targetWidthPx * aspectRatio).toInt().coerceAtLeast(1)

            val widthBytes = (targetWidthPx + 7) / 8
            val actualWidthPx = widthBytes * 8

            val scaledBitmap = Bitmap.createScaledBitmap(bitmap, actualWidthPx, targetHeightPx, true)

            val bwBytes = ByteArray(widthBytes * targetHeightPx)
            var byteIdx = 0

            for (y in 0 until targetHeightPx) {
                for (xByte in 0 until widthBytes) {
                    var b = 0
                    for (bit in 0 until 8) {
                        val x = xByte * 8 + bit
                        val pixel = if (x < actualWidthPx) scaledBitmap.getPixel(x, y) else 0xFFFFFFFF.toInt()
                        val red = (pixel shr 16) and 0xFF
                        val green = (pixel shr 8) and 0xFF
                        val blue = pixel and 0xFF
                        val luminance = (0.299 * red + 0.587 * green + 0.114 * blue)
                        if (luminance < 160) {
                            b = b or (1 shl (7 - bit))
                        }
                    }
                    bwBytes[byteIdx++] = b.toByte()
                }
            }

            val xL = (widthBytes and 0xFF).toByte()
            val xH = ((widthBytes shr 8) and 0xFF).toByte()
            val yL = (targetHeightPx and 0xFF).toByte()
            val yH = ((targetHeightPx shr 8) and 0xFF).toByte()

            setAlign(Alignment.CENTER)
            output.write(byteArrayOf(0x1D, 0x76, 0x30, 0x00, xL, xH, yL, yH))
            output.write(bwBytes)
            output.write(byteArrayOf(0x0A))
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return this
    }

    fun build(): ByteArray {
        return output.toByteArray()
    }

    private fun sanitize(input: String): String {
        if (input.isEmpty()) return ""
        return input
            .replace("₱", "Php ")
            .replace("é", "e")
            .replace("É", "E")
            .replace("ñ", "n")
            .replace("Ñ", "N")
            .replace("’", "'")
            .replace("“", "\"")
            .replace("”", "\"")
            .replace("–", "-")
            .replace("—", "-")
    }

    data class ParsedReceiptItem(
        val qty: Int,
        val name: String,
        val variant: String,
        val priceStr: String? = null
    )

    companion object {
        private fun format32ColumnItemRow(
            qty: Int,
            name: String,
            variant: String,
            totalPrice: Double?,
            maxChars: Int
        ): String {
            val prefix = "${qty}x "
            val totalStr = if (totalPrice != null) String.format(Locale.US, "%.2f", totalPrice) else ""

            val cleanVariant = variant
                .replace(Regex("""(?i)/Single|Single/|^Single$|^Default$"""), "")
                .trim()

            val shortVariant = when {
                cleanVariant.equals("Iced", ignoreCase = true) || cleanVariant.equals("Iced/Single", ignoreCase = true) -> "I"
                cleanVariant.equals("Hot", ignoreCase = true) || cleanVariant.equals("Hot/Single", ignoreCase = true) -> "H"
                cleanVariant.isNotBlank() -> cleanVariant.take(4)
                else -> ""
            }

            val variantTag = if (shortVariant.isNotBlank()) " ($shortVariant)" else ""

            if (totalStr.isBlank()) {
                val fullText = "$prefix$name$variantTag"
                return if (fullText.length > maxChars) fullText.take(maxChars) else fullText
            }

            val maxNameAndVariantLen = (maxChars - prefix.length - 1 - totalStr.length).coerceAtLeast(1)

            var nameAndVariant = "$name$variantTag"
            if (nameAndVariant.length > maxNameAndVariantLen) {
                if (name.length <= maxNameAndVariantLen) {
                    nameAndVariant = name
                } else {
                    val availableForRawName = (maxNameAndVariantLen - variantTag.length).coerceAtLeast(1)
                    nameAndVariant = if (availableForRawName > 3) {
                        "${name.take(availableForRawName - 1)}.$variantTag"
                    } else {
                        "${name.take(maxNameAndVariantLen - 1)}."
                    }
                }
            }

            val leftPart = "$prefix$nameAndVariant"
            val spaceCount = (maxChars - leftPart.length - totalStr.length).coerceAtLeast(1)
            val spaces = " ".repeat(spaceCount)
            return "$leftPart$spaces$totalStr"
        }

        fun parseReceiptItems(summary: String): Pair<List<ParsedReceiptItem>, List<String>> {
            val items = mutableListOf<ParsedReceiptItem>()
            val notes = mutableListOf<String>()
            if (summary.isBlank()) return Pair(items, notes)

            var cleanSummary = summary
            val bracketRegex = Regex("\\[(.*)]")
            for (match in bracketRegex.findAll(summary)) {
                val note = match.groupValues[1].trim()
                if (note.isNotBlank()) {
                    notes.add(note)
                }
            }
            cleanSummary = cleanSummary.replace(bracketRegex, "").trim()

            val delimiter = if (cleanSummary.contains(";")) ";" else ","
            val rawItems = cleanSummary.split(delimiter)

            val itemRegex = Regex("""^(.*?)(?:\s*\((.*?)\))?\s*x(\d+)$""", RegexOption.IGNORE_CASE)

            for (raw in rawItems) {
                val trimmed = raw.trim()
                if (trimmed.isBlank()) continue

                var pricePart: String? = null
                var mainPart = trimmed
                if (trimmed.contains(" - ₱") || trimmed.contains(" - Php") || trimmed.contains(" - P")) {
                    val priceSplit = trimmed.split(Regex("""\s*-\s*(?:₱|Php|P)\s*"""))
                    if (priceSplit.size >= 2) {
                        mainPart = priceSplit[0].trim()
                        pricePart = priceSplit[1].trim()
                    }
                }

                val match = itemRegex.find(mainPart)
                if (match != null) {
                    val name = match.groupValues[1].trim()
                    var variant = match.groupValues[2].trim()
                    val qty = match.groupValues[3].toIntOrNull() ?: 1

                    variant = variant
                        .replace(Regex("""(?i)/Single|Single/|^Single$"""), "")
                        .trim()

                    items.add(ParsedReceiptItem(qty = qty, name = name, variant = variant, priceStr = pricePart))
                } else {
                    items.add(ParsedReceiptItem(qty = 1, name = mainPart, variant = "", priceStr = pricePart))
                }
            }

            return Pair(items, notes)
        }

        fun buildTestReceipt(context: Context? = null, paperWidth: PrinterPaperWidth, terminalId: String): ByteArray {
            val builder = EscPosBuilder(paperWidth)
            val nowStr = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date())

            builder.divider('=')

            if (context != null) {
                builder.printLogo(context, targetWidthPx = if (paperWidth == PrinterPaperWidth.WIDTH_80MM) 240 else 184)
            }

            builder.setTextSize(doubleWidth = true, doubleHeight = true)
                .setAlign(Alignment.CENTER)
                .setBold(true)
                .centerLine("INFUSION CAFE", doubleWidth = true)
                .setTextSize(doubleWidth = false, doubleHeight = false)
                .centerLine("Dual Thermal Printer Test")
                .setAlign(Alignment.LEFT)
                .setBold(false)
                .divider('-')
                .twoColumnRow("Terminal:", terminalId)
                .twoColumnRow("Paper Width:", "${paperWidth.mm}mm")
                .twoColumnRow("Date / Time:", nowStr)
                .divider('-')
                .setTextSize(doubleWidth = false, doubleHeight = false)
                .setAlign(Alignment.CENTER)
                .setBold(true)
                .centerLine("PRINTER CONNECTION WORKING!")
                .setBold(false)
                .centerLine("ESC/POS Format Validated")
                .setAlign(Alignment.LEFT)
                .divider('=')
                .feed(3)
                .cutPaper()

            return builder.build()
        }

        fun buildOrderReceipt(
            context: Context? = null,
            order: OrderHistoryItem,
            paperWidth: PrinterPaperWidth,
            storeName: String = "INFUSION CAFE",
            storeAddress: String = "",
            footerNote: String = "",
            qrData: String = "",
            terminalId: String = "TERMINAL_01"
        ): ByteArray {
            val builder = EscPosBuilder(paperWidth)

            val cleanStoreName = if (storeName.equals("Infusion Café", ignoreCase = true) || storeName.isBlank()) "INFUSION CAFE" else storeName.uppercase(Locale.US)
            val cleanCashier = order.cashierName.replace(Regex("""\s*\([^)]*\)"""), "").ifBlank { "Staff" }
            val cleanAddress = storeAddress.trim()

            // Header Section
            builder.divider('=')

            if (context != null) {
                builder.printLogo(context, targetWidthPx = if (paperWidth == PrinterPaperWidth.WIDTH_80MM) 240 else 184)
            }

            builder.setTextSize(doubleWidth = true, doubleHeight = true)
                .setAlign(Alignment.CENTER)
                .setBold(true)
                .centerLine(cleanStoreName, doubleWidth = true)
                .setTextSize(doubleWidth = false, doubleHeight = false)

            if (cleanAddress.isNotBlank()) {
                builder.centerLine(cleanAddress)
            }

            builder.setAlign(Alignment.LEFT)
                .setBold(false)
                .divider('-')

            // Metadata Section: Date/Time + Order ID & Terminal
            val formattedDateStr = try {
                val inputFormat = SimpleDateFormat("yyyy-MM-dd hh:mm a", Locale.US)
                val date = inputFormat.parse(order.timestamp)
                if (date != null) {
                    SimpleDateFormat("MM/dd/yy hh:mma", Locale.US).format(date)
                } else order.timestamp
            } catch (_: Exception) {
                order.timestamp
            }

            val orderNumStr = String.format(Locale.US, "#%04d", order.id)
            val termCode = if (terminalId.contains("_")) "T${terminalId.substringAfter("_")}" else terminalId
            val rightMeta = "$orderNumStr $termCode"

            builder.twoColumnRow(formattedDateStr, rightMeta)
                .line("Cashier: $cleanCashier")
                .divider('-')

            // Items Section (32-column strict 1-line per item)
            val (parsedItems, notes) = parseReceiptItems(order.itemsSummary)

            if (parsedItems.isNotEmpty()) {
                for (item in parsedItems) {
                    val itemPriceVal = item.priceStr?.replace("Php", "")?.replace("₱", "")?.replace("P", "")?.trim()?.toDoubleOrNull()
                        ?: if (parsedItems.size == 1) order.grossAmount else null

                    val lineText = format32ColumnItemRow(
                        qty = item.qty,
                        name = item.name,
                        variant = item.variant,
                        totalPrice = itemPriceVal,
                        maxChars = builder.maxChars
                    )
                    builder.line(lineText)
                }
            } else {
                builder.line(order.itemsSummary)
            }

            if (notes.isNotEmpty()) {
                builder.divider('-')
                for (note in notes) {
                    builder.line("Note: $note")
                }
            }

            // Subtotal, Discount & TOTAL Section
            builder.divider('-')
                .twoColumnRow("Subtotal", String.format(Locale.US, "%.2f", order.grossAmount))

            if (order.feeAmount > 0) {
                val feeLabel = if (order.feePercentage > 0) "SC/PWD (${order.feePercentage.toInt()}%)" else "Service / Fee"
                builder.twoColumnRow(feeLabel, "-${String.format(Locale.US, "%.2f", order.feeAmount)}")
            }

            builder.setBold(true)
                .twoColumnRow("TOTAL", "P${String.format(Locale.US, "%.2f", order.total)}")
                .setBold(false)
                .divider('=')

            // Payment Line Section
            val payMethod = order.paymentMethod.ifBlank { "Cash" }
            val paidAmtStr = String.format(Locale.US, "%.2f", order.total)
            val chgStr = "0.00"
            val payRow = "$payMethod      Paid $paidAmtStr  Chg $chgStr"
            builder.line(payRow)
                .divider('-')

            // Footer Section
            builder.setAlign(Alignment.CENTER)

            if (footerNote.isNotBlank()) {
                val noteLines = footerNote.split("\n", "\\n")
                for (noteLine in noteLines) {
                    if (noteLine.isNotBlank()) builder.centerLine(noteLine.trim())
                }
            } else {
                builder.centerLine("Thank you for your visit!")
                    .centerLine("Please come again.")
            }

            if (qrData.isNotBlank()) {
                builder.feed(1)
                    .centerLine(qrData.trim())
            }

            builder.divider('=')
                .setAlign(Alignment.LEFT)
                .feed(3)
                .cutPaper()

            return builder.build()
        }
    }
}
