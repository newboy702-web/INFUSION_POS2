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

    fun printQrCode(qrData: String, targetWidthPx: Int = 184): EscPosBuilder {
        val cleanData = qrData.trim()
        if (cleanData.isBlank()) return this

        val qrBitmap = generateQrCodeBitmap(cleanData, targetWidthPx)
        if (qrBitmap != null) {
            printBitmap(qrBitmap, targetWidthPx)
        } else {
            try {
                val bytes = cleanData.toByteArray(Charsets.ISO_8859_1)
                val numDataBytes = bytes.size + 3
                val pL = (numDataBytes and 0xFF).toByte()
                val pH = ((numDataBytes shr 8) and 0xFF).toByte()

                setAlign(Alignment.CENTER)
                output.write(byteArrayOf(0x1D, 0x28, 0x6B, 0x04, 0x00, 0x31, 0x41, 0x32, 0x00))
                output.write(byteArrayOf(0x1D, 0x28, 0x6B, 0x03, 0x00, 0x31, 0x43, 0x04))
                output.write(byteArrayOf(0x1D, 0x28, 0x6B, 0x03, 0x00, 0x31, 0x45, 0x31))
                output.write(byteArrayOf(0x1D, 0x28, 0x6B, pL, pH, 0x31, 0x50, 0x30))
                output.write(bytes)
                output.write(byteArrayOf(0x1D, 0x28, 0x6B, 0x03, 0x00, 0x31, 0x51, 0x30))
                output.write(byteArrayOf(0x0A))
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        return this
    }

    private fun generateQrCodeBitmap(text: String, sizePx: Int = 184): Bitmap? {
        if (text.isBlank()) return null
        return try {
            val hints = java.util.EnumMap<com.google.zxing.EncodeHintType, Any>(com.google.zxing.EncodeHintType::class.java)
            hints[com.google.zxing.EncodeHintType.MARGIN] = 1
            hints[com.google.zxing.EncodeHintType.ERROR_CORRECTION] = com.google.zxing.qrcode.decoder.ErrorCorrectionLevel.M
            val bitMatrix = com.google.zxing.qrcode.QRCodeWriter().encode(
                text,
                com.google.zxing.BarcodeFormat.QR_CODE,
                sizePx,
                sizePx,
                hints
            )
            val width = bitMatrix.width
            val height = bitMatrix.height
            val pixels = IntArray(width * height)
            for (y in 0 until height) {
                val offset = y * width
                for (x in 0 until width) {
                    pixels[offset + x] = if (bitMatrix.get(x, y)) AndroidColor.BLACK else AndroidColor.WHITE
                }
            }
            val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            bitmap.setPixels(pixels, 0, width, 0, 0, width, height)
            bitmap
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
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
                cleanVariant.contains("Iced", ignoreCase = true) || cleanVariant.equals("I", ignoreCase = true) -> "I"
                cleanVariant.contains("Hot", ignoreCase = true) || cleanVariant.equals("H", ignoreCase = true) -> "H"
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
                val availableForRawName = (maxNameAndVariantLen - variantTag.length).coerceAtLeast(1)
                nameAndVariant = if (availableForRawName > 1) {
                    "${name.take(availableForRawName)}$variantTag"
                } else {
                    name.take(maxNameAndVariantLen)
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

        fun buildTestReceipt(
            context: Context? = null,
            paperWidth: PrinterPaperWidth,
            terminalId: String = "TERMINAL_01",
            storeName: String = "INFUSION CAFE",
            storeAddress: String = "Dumangas, Iloilo",
            footerNote: String = "Thank you for your visit!\nPlease come again.",
            qrData: String = "https://www.facebook.com/share/1Cb89qP1vg/?mibextid=wwXIfr",
            feedLines: Int = 4
        ): ByteArray {
            val nowStr = SimpleDateFormat("yyyy-MM-dd hh:mm a", Locale.US).format(Date())
            val sampleOrder = OrderHistoryItem(
                id = 1,
                customerName = "Test Order",
                itemsSummary = "1x Almond Latte (Hot) - ₱100.00, 1x Biscoff Latte (Iced) - ₱130.00, 1x Cafe con Leche (Hot) - ₱100.00, 1x Caramel Macchiato (Iced) - ₱120.00, 1x Americano (Hot) - ₱60.00 [Test Print Sample]",
                total = 504.90,
                paymentMethod = "Cash",
                timestamp = nowStr,
                isVoided = false,
                cashierName = "Admin",
                grossAmount = 510.00,
                feePercentage = 1.0,
                feeAmount = 5.10,
                netAmount = 504.90
            )

            return buildOrderReceipt(
                context = context,
                order = sampleOrder,
                paperWidth = paperWidth,
                storeName = storeName,
                storeAddress = storeAddress,
                footerNote = footerNote,
                qrData = qrData,
                terminalId = terminalId,
                feedLines = feedLines
            )
        }

        fun buildOrderReceipt(
            context: Context? = null,
            order: OrderHistoryItem,
            paperWidth: PrinterPaperWidth,
            storeName: String = "INFUSION CAFE",
            storeAddress: String = "",
            footerNote: String = "",
            qrData: String = "",
            terminalId: String = "TERMINAL_01",
            feedLines: Int = 4
        ): ByteArray {
            val builder = EscPosBuilder(paperWidth)

            val cleanCashier = order.cashierName.replace(Regex("""\s*\([^)]*\)"""), "").ifBlank { "Staff" }
            val cleanAddress = storeAddress.trim()

            // 1. Header Section: Centered Logo Bitmap at top, followed optionally by store address if non-empty, then '---' divider
            if (context != null) {
                builder.printLogo(context, targetWidthPx = if (paperWidth == PrinterPaperWidth.WIDTH_80MM) 240 else 184)
            } else {
                val cleanStoreName = if (storeName.equals("Infusion Café", ignoreCase = true) || storeName.isBlank()) "INFUSION CAFE" else storeName.uppercase(Locale.US)
                builder.setAlign(Alignment.CENTER)
                    .setBold(true)
                    .centerLine(cleanStoreName)
                    .setBold(false)
            }

            if (cleanAddress.isNotBlank()) {
                builder.setAlign(Alignment.CENTER)
                    .setTextSize(doubleWidth = false, doubleHeight = false)
                    .centerLine(cleanAddress)
            }

            builder.setAlign(Alignment.LEFT)
                .setBold(false)
                .divider('-')

            // 2. Order Metadata: Format neatly across 3 lines
            val (dateStr, timeStr) = try {
                val dateObj = SimpleDateFormat("yyyy-MM-dd hh:mm a", Locale.US).parse(order.timestamp)
                    ?: SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).parse(order.timestamp)
                    ?: SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).parse(order.timestamp)
                if (dateObj != null) {
                    Pair(
                        SimpleDateFormat("MM/dd/yy", Locale.US).format(dateObj),
                        SimpleDateFormat("hh:mm a", Locale.US).format(dateObj)
                    )
                } else {
                    val now = Date()
                    Pair(
                        SimpleDateFormat("MM/dd/yy", Locale.US).format(now),
                        SimpleDateFormat("hh:mm a", Locale.US).format(now)
                    )
                }
            } catch (_: Exception) {
                val now = Date()
                Pair(
                    SimpleDateFormat("MM/dd/yy", Locale.US).format(now),
                    SimpleDateFormat("hh:mm a", Locale.US).format(now)
                )
            }

            val dateLeft = "Date: $dateStr"
            val timeRight = "Time: $timeStr"

            val orderNumStr = String.format(Locale.US, "Order: #%04d", order.id)
            val termCode = when {
                terminalId.startsWith("T", ignoreCase = true) && !terminalId.contains("_") -> terminalId.uppercase(Locale.US)
                terminalId.contains("_") -> "T${terminalId.substringAfter("_")}"
                terminalId.length >= 2 -> "T${terminalId.takeLast(2)}"
                else -> "T01"
            }
            val termRight = "Terminal: $termCode"

            builder.twoColumnRow(dateLeft, timeRight)
                .twoColumnRow(orderNumStr, termRight)
                .line("Cashier: $cleanCashier")
                .divider('-')

            // 3. Items Section (32-column strict 1-line per item with right-aligned prices)
            val (parsedItems, notes) = parseReceiptItems(order.itemsSummary)

            val subtotalVal = if (order.grossAmount > 0) order.grossAmount else order.total
            val discountAmt = order.feeAmount
            val finalTotalVal = (subtotalVal - discountAmt).coerceAtLeast(0.0)

            val productMap = if (context != null) {
                try {
                    val dbHelper = com.example.infusion_pos.DatabaseHelper(context)
                    dbHelper.getAllProducts().associateBy { it.name.trim().lowercase(Locale.US) }
                } catch (_: Exception) {
                    emptyMap()
                }
            } else {
                emptyMap()
            }

            if (parsedItems.isNotEmpty()) {
                val itemsWithNoPriceCount = parsedItems.count { it.priceStr == null }
                for (item in parsedItems) {
                    var itemPriceVal = item.priceStr?.replace("Php", "")?.replace("₱", "")?.replace("P", "")?.replace(",", "")?.trim()?.toDoubleOrNull()

                    if (itemPriceVal == null && productMap.isNotEmpty()) {
                        val matchedProd = productMap[item.name.trim().lowercase(Locale.US)]
                        if (matchedProd != null) {
                            val vUpper = item.variant.uppercase(Locale.US)
                            val unitPrice = when {
                                (vUpper.contains("HOT") || vUpper.contains("H")) && matchedProd.hotPrice > 0 -> matchedProd.hotPrice
                                (vUpper.contains("ICED") || vUpper.contains("I")) && matchedProd.icedPrice > 0 -> matchedProd.icedPrice
                                matchedProd.hotPrice > 0 -> matchedProd.hotPrice
                                else -> matchedProd.icedPrice
                            }
                            if (unitPrice > 0) {
                                itemPriceVal = unitPrice * item.qty
                            }
                        }
                    }

                    if (itemPriceVal == null && itemsWithNoPriceCount == 1) {
                        itemPriceVal = subtotalVal
                    }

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

            // 4. Subtotal, Discount & TOTAL Section
            builder.divider('-')
                .twoColumnRow("Subtotal", String.format(Locale.US, "%.2f", subtotalVal))

            if (discountAmt > 0) {
                val discountLabel = if (order.feePercentage > 0) {
                    val pctStr = if (order.feePercentage % 1.0 == 0.0) "${order.feePercentage.toInt()}%" else String.format(Locale.US, "%.1f%%", order.feePercentage)
                    "Discount ($pctStr)"
                } else {
                    "Discount"
                }
                builder.twoColumnRow(discountLabel, "-${String.format(Locale.US, "%.2f", discountAmt)}")
            }

            builder.setBold(true)
                .twoColumnRow("TOTAL", "P${String.format(Locale.US, "%.2f", finalTotalVal)}")
                .setBold(false)
                .divider('=')

            // 5. Payment & Footer Section
            val payMethod = order.paymentMethod.ifBlank { "Cash" }
            val paidAmtStr = "P${String.format(Locale.US, "%.2f", finalTotalVal)}"
            val chgStr = "P0.00"

            builder.line("Payment: $payMethod")
                .twoColumnRow("Paid: $paidAmtStr", "Change: $chgStr")
                .divider('-')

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
                val targetQrWidth = if (paperWidth == PrinterPaperWidth.WIDTH_80MM) 240 else 184
                builder.feed(1)
                    .printQrCode(qrData.trim(), targetWidthPx = targetQrWidth)
                    .centerLine("Scan QR Code")
            }

            builder.divider('=')
                .setAlign(Alignment.LEFT)
                .feed(feedLines.coerceIn(2, 10))
                .cutPaper()

            return builder.build()
        }
    }
}
