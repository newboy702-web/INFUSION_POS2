package com.example.infusion_pos

import android.Manifest
import android.app.AlarmManager
import android.app.DatePickerDialog
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.TimePickerDialog
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.infusion_pos.shared.theme.OneUiTokens
import com.example.infusion_pos.ui.theme.PosAccentOption
import android.net.Uri
import android.os.Build
import android.os.Bundle
import kotlin.math.roundToInt
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.FileProvider
import androidx.activity.ComponentActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.withContext
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import android.net.ConnectivityManager
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.zIndex
import androidx.compose.ui.window.Dialog
import androidx.core.database.sqlite.transaction
import androidx.core.net.toUri
import androidx.documentfile.provider.DocumentFile
import com.example.infusion_pos.ui.theme.*
import androidx.glance.appwidget.updateAll
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds
import java.io.OutputStream
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.abs
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.widget.Toast
import org.apache.poi.ss.usermodel.FillPatternType
import org.apache.poi.ss.usermodel.HorizontalAlignment
import org.apache.poi.ss.usermodel.IndexedColors
import org.apache.poi.xssf.usermodel.XSSFWorkbook

fun getCategoryTilePastelColor(categoryName: String, primaryAccent: Color = PaletteDarkSlate, isDarkTheme: Boolean = false): Color {
    val index = abs(categoryName.hashCode())
    val r = primaryAccent.red
    val g = primaryAccent.green
    val b = primaryAccent.blue

    return if (isDarkTheme) {
        // Dark Mode: Rich Dark Harmonized Tinted Tile Backgrounds
        val darkVariations = listOf(
            Color(r * 0.35f + 0.12f, g * 0.35f + 0.12f, b * 0.35f + 0.12f),
            Color(r * 0.28f + 0.12f, g * 0.38f + 0.12f, b * 0.38f + 0.12f),
            Color(r * 0.38f + 0.12f, g * 0.28f + 0.12f, b * 0.35f + 0.12f),
            Color(r * 0.30f + 0.12f, g * 0.35f + 0.12f, b * 0.28f + 0.12f),
            Color(r * 0.29f + 0.12f, g * 0.29f + 0.12f, b * 0.36f + 0.12f),
            Color(r * 0.36f + 0.12f, g * 0.29f + 0.12f, b * 0.29f + 0.12f),
            Color(r * 0.31f + 0.12f, g * 0.36f + 0.12f, b * 0.31f + 0.12f),
            Color(r * 0.28f + 0.12f, g * 0.35f + 0.12f, b * 0.38f + 0.12f)
        )
        darkVariations[index % darkVariations.size]
    } else {
        // Light Mode: Soft Light Harmonized Pastel Tile Backgrounds
        val lightVariations = listOf(
            Color(r + (1f - r) * 0.88f, g + (1f - g) * 0.88f, b + (1f - b) * 0.88f),
            Color(r + (1f - r) * 0.82f, g + (1f - g) * 0.86f, b + (1f - b) * 0.90f),
            Color(r + (1f - r) * 0.90f, g + (1f - g) * 0.82f, b + (1f - b) * 0.86f),
            Color(r + (1f - r) * 0.85f, g + (1f - g) * 0.88f, b + (1f - b) * 0.82f),
            Color(r + (1f - r) * 0.84f, g + (1f - g) * 0.84f, b + (1f - b) * 0.88f),
            Color(r + (1f - r) * 0.88f, g + (1f - g) * 0.84f, b + (1f - b) * 0.84f),
            Color(r + (1f - r) * 0.86f, g + (1f - g) * 0.88f, b + (1f - b) * 0.86f),
            Color(r + (1f - r) * 0.82f, g + (1f - g) * 0.88f, b + (1f - b) * 0.90f)
        )
        lightVariations[index % lightVariations.size]
    }
}

// 1. DATA MODELS
data class Product(
    val id: Int,
    val name: String,
    val hotPrice: Double,
    val icedPrice: Double,
    val category: String
)

data class CartItem(
    val id: Int,
    val name: String,
    val variant: String,
    var qty: Int,
    val price: Double
) {
    val subtotal: Double get() = qty * price
}

val CartItemListSaver = Saver<SnapshotStateList<CartItem>, ArrayList<Bundle>>(
    save = { cartList ->
        val savedList = ArrayList<Bundle>()
        for ((id, name, variant, qty, price) in cartList) {
            val bundle = Bundle().apply {
                putInt("id", id)
                putString("name", name)
                putString("variant", variant)
                putInt("qty", qty)
                putDouble("price", price)
            }
            savedList.add(bundle)
        }
        savedList
    },
    restore = { bundleList ->
        val restoredList = mutableStateListOf<CartItem>()
        for (bundle in bundleList) {
            restoredList.add(
                CartItem(
                    id = bundle.getInt("id"),
                    name = bundle.getString("name") ?: "",
                    variant = bundle.getString("variant") ?: "Hot",
                    qty = bundle.getInt("qty", 1),
                    price = bundle.getDouble("price", 0.0)
                )
            )
        }
        restoredList
    }
)

data class PendingOrder(
    val id: Int,
    val customerName: String,
    val cartData: String,
    val rawCart: String,
    val total: Double,
    val timestamp: String,
    val cashierName: String = "Admin"
)

object PaymentFeeCalculator {
    data class FeeCalculationResult(
        val grossAmount: Double,
        val feeRate: Double,       // 0.0, 0.01 (1%), 0.03 (3%)
        val feePercentage: Double, // 0.0, 1.0 (1%), 3.0 (3%)
        val feeAmount: Double,     // Fee in ₱
        val netAmount: Double      // Gross - Fee
    )

    fun calculateFee(grossAmount: Double, paymentMethod: String): FeeCalculationResult {
        if (grossAmount <= 0.0) {
            return FeeCalculationResult(0.0, 0.0, 0.0, 0.0, 0.0)
        }

        val cleanMethod = paymentMethod.trim()

        val feeRate = when {
            cleanMethod.equals("Cash", ignoreCase = true) ||
            (cleanMethod.contains("Cash", ignoreCase = true) && !cleanMethod.startsWith("Split", ignoreCase = true)) -> 0.0

            cleanMethod.contains("QR", ignoreCase = true) ||
            cleanMethod.contains("GCash", ignoreCase = true) ||
            cleanMethod.contains("Maya", ignoreCase = true) ||
            cleanMethod.contains("E-Wallet", ignoreCase = true) ||
            cleanMethod.contains("Wallet", ignoreCase = true) -> 0.01 // 1%

            cleanMethod.contains("Card", ignoreCase = true) ||
            cleanMethod.contains("Credit", ignoreCase = true) ||
            cleanMethod.contains("Debit", ignoreCase = true) ||
            cleanMethod.contains("Visa", ignoreCase = true) ||
            cleanMethod.contains("Mastercard", ignoreCase = true) -> 0.03 // 3%

            cleanMethod.startsWith("Split", ignoreCase = true) -> {
                val qrMatch = Regex("""(?:GCash|Maya|QR|E-Wallet):\s*₱?([\d.]+)""").find(cleanMethod)
                val cardMatch = Regex("""Card:\s*₱?([\d.]+)""").find(cleanMethod)

                val qrVal = qrMatch?.groupValues?.get(1)?.toDoubleOrNull() ?: 0.0
                val cardVal = cardMatch?.groupValues?.get(1)?.toDoubleOrNull() ?: 0.0

                val qrFee = qrVal * 0.01
                val cardFee = cardVal * 0.03
                val totalFee = qrFee + cardFee

                if (grossAmount > 0.0) totalFee / grossAmount else 0.0
            }
            else -> 0.0
        }

        val feeAmt = kotlin.math.round(grossAmount * feeRate * 100.0) / 100.0
        val netAmt = kotlin.math.max(0.0, kotlin.math.round((grossAmount - feeAmt) * 100.0) / 100.0)
        val feePct = kotlin.math.round(feeRate * 100.0 * 100.0) / 100.0

        return FeeCalculationResult(
            grossAmount = grossAmount,
            feeRate = feeRate,
            feePercentage = feePct,
            feeAmount = feeAmt,
            netAmount = netAmt
        )
    }
}

data class OrderHistoryItem(
    val id: Int,
    val customerName: String,
    val itemsSummary: String,
    val total: Double,
    val paymentMethod: String,
    val timestamp: String,
    val isVoided: Boolean = false,
    val cashierName: String = "Admin",
    val isSynced: Boolean = false,
    val cloudId: String = "",
    val grossAmount: Double = total,
    val feePercentage: Double = 0.0,
    val feeAmount: Double = 0.0,
    val netAmount: Double = ((if (grossAmount > 0) grossAmount else total) - feeAmount).coerceAtLeast(0.0)
)

data class RawMaterialItem(
    val id: Int,
    val name: String,
    val stock: Double,
    val unit: String,
    val minStockAlert: Double = 10.0,
    val sku: String = "",
    val category: String = "Raw Ingredients",
    val unitCost: Double = 0.0
)

data class User(
    val id: Int,
    val username: String,
    val role: String,
    val fullName: String,
    val themeAccent: PosAccentOption = PosAccentOption.CLASSIC_DARK,
    val themeMode: PosModeOption = PosModeOption.LIGHT
)

val UserSaver = Saver<User?, Bundle>(
    save = { user ->
        if (user == null) null
        else Bundle().apply {
            putInt("id", user.id)
            putString("username", user.username)
            putString("role", user.role)
            putString("fullName", user.fullName)
            putString("themeAccent", user.themeAccent.name)
            putString("themeMode", user.themeMode.name)
        }
    },
    restore = { bundle ->
        if (bundle.containsKey("id")) {
            val accentName = bundle.getString("themeAccent")
            val modeName = bundle.getString("themeMode")
            val accent = parsePosAccentOption(accentName)
            val mode = parsePosModeOption(modeName)
            User(
                id = bundle.getInt("id"),
                username = bundle.getString("username") ?: "",
                role = bundle.getString("role") ?: "Cashier",
                fullName = bundle.getString("fullName") ?: "",
                themeAccent = accent,
                themeMode = mode
            )
        } else null
    }
)

data class RecipeBOMItem(
    val id: Int,
    val productId: Int,
    val productName: String,
    val inventoryId: Int,
    val inventoryName: String,
    val requiredQty: Double,
    val unit: String,
    val variantType: String = "All"
)

data class BomImportResult(
    val importedCount: Int,
    val updatedCount: Int,
    val skippedCount: Int,
    val errorMessages: List<String>
)

data class CategoryItem(
    val id: Int,
    val name: String,
    val sortOrder: Int
)

fun parseTimestampToMillis(rawTimestamp: String): Long {
    if (rawTimestamp.isBlank()) return 0L
    val formats = listOf(
        SimpleDateFormat("yyyy-MM-dd hh:mm a", Locale.US),
        SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US),
        SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US),
        SimpleDateFormat("yyyy-MM-dd", Locale.US)
    )
    for (sdf in formats) {
        try {
            val date = sdf.parse(rawTimestamp)
            if (date != null) return date.time
        } catch (_: Exception) {}
    }
    return 0L
}

fun extractQueueNumber(name: String): Int? {
    val regex = Regex("""(?:Customer\s*|#)(\d+)""", RegexOption.IGNORE_CASE)
    val match = regex.find(name)
    return match?.groupValues?.get(1)?.toIntOrNull()
}

fun getNextDailyCustomerNumber(dbHelper: DatabaseHelper): Int {
    val todayDateStr = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    val historyItems = dbHelper.getOrderHistory().filter { it.timestamp.startsWith(todayDateStr) }
    val pendingOrders = dbHelper.getPendingOrders().filter { it.timestamp.startsWith(todayDateStr) }

    var maxNum = 0

    for (item in historyItems) {
        val num = extractQueueNumber(item.customerName)
        if (num != null && num > maxNum) {
            maxNum = num
        }
    }

    for (order in pendingOrders) {
        val num = extractQueueNumber(order.customerName)
        if (num != null && num > maxNum) {
            maxNum = num
        }
    }

    return maxNum + 1
}

fun getCategoryPrefix(category: String): String {
    return when (category.trim()) {
        "Raw Ingredients" -> "RAW-"
        "Coffee Beans & Tea" -> "COF-"
        "Syrups & Flavors" -> "SYR-"
        "Dairy & Milk" -> "DRY-"
        "Powders & Mixes" -> "POW-"
        "Base / Sauces" -> "BAS-"
        "Packaging & Disposables" -> "PKG-"
        "Cleaning & Store Supplies" -> "CLN-"
        else -> {
            val clean = category.trim()
            if (clean.isBlank()) "SKU-"
            else {
                val words = clean.split(" ").filter { it.isNotBlank() }
                if (words.size >= 3) {
                    "${words[0][0]}${words[1][0]}${words[2][0]}-".uppercase(Locale.US)
                } else if (words.isNotEmpty() && words[0].length >= 3) {
                    "${words[0].substring(0, 3)}-".uppercase(Locale.US)
                } else {
                    "${clean.take(3).uppercase(Locale.US)}-"
                }
            }
        }
    }
}

fun getNextSequentialSku(materials: List<RawMaterialItem>, category: String = "Raw Ingredients"): String {
    val prefix = getCategoryPrefix(category)
    val regex = Regex("""${Regex.escape(prefix)}(\d+)""", RegexOption.IGNORE_CASE)
    var maxNum = 0

    for (mat in materials) {
        val match = regex.find(mat.sku)
        if (match != null) {
            val num = match.groupValues[1].toIntOrNull() ?: 0
            if (num > maxNum) maxNum = num
        }
    }

    val nextNum = maxNum + 1
    val formattedNum = String.format(Locale.US, "%03d", nextNum)
    return "$prefix$formattedNum"
}

fun getSmartQuickCashAmounts(finalDue: Double): List<Double> {
    if (finalDue <= 0.0) return listOf(20.0, 50.0, 100.0, 500.0, 1000.0)

    val list = mutableListOf<Double>()
    // 1. Always start with exact total due
    list.add(finalDue)

    // 2. Standard Philippine currency bill/common amounts up to 1000
    val standardDenominations = listOf(
        20.0, 50.0, 100.0, 150.0, 200.0, 250.0, 300.0, 400.0, 500.0, 600.0, 700.0, 800.0, 900.0, 1000.0
    )

    for (bill in standardDenominations) {
        if (bill > finalDue + 0.01 && !list.contains(bill)) {
            list.add(bill)
        }
    }

    // 3. Dynamic smart bill recommendations for 1000+ transactions
    val ceil100 = kotlin.math.ceil(finalDue / 100.0) * 100.0
    val ceil500 = kotlin.math.ceil(finalDue / 500.0) * 500.0
    val ceil1000 = kotlin.math.ceil(finalDue / 1000.0) * 1000.0
    val next1000 = kotlin.math.ceil((finalDue + 1.0) / 1000.0) * 1000.0
    val next2000 = kotlin.math.ceil((finalDue + 1.0) / 2000.0) * 2000.0
    val next5000 = kotlin.math.ceil((finalDue + 1.0) / 5000.0) * 5000.0
    val next10000 = kotlin.math.ceil((finalDue + 1.0) / 10000.0) * 10000.0

    val dynamicCandidates = listOf(
        ceil100,
        ceil500,
        ceil1000,
        ceil1000 + 500.0,
        next1000,
        next1000 + 500.0,
        next1000 + 1000.0,
        next2000,
        next5000,
        next10000
    )

    for (candidate in dynamicCandidates) {
        if (candidate > finalDue + 0.01 && !list.contains(candidate)) {
            list.add(candidate)
        }
    }

    // 4. Exact amount first, followed by ascending bill choices
    val exact = list.first()
    val sortedRemaining = list.drop(1).distinct().filter { it > finalDue + 0.01 }.sorted()

    val result = mutableListOf(exact)
    result.addAll(sortedRemaining)

    // Return exact amount plus up to 7 quick cash bill options
    return result.take(8)
}

const val LOW_STOCK_NOTIFICATION_ID = 8888

fun sendLowStockNotification(context: Context, lowStockItems: List<RawMaterialItem>, force: Boolean = false) {
    val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
    val prefs = AppPreferencesManager(context)

    if (!prefs.isLowStockAlertsEnabled()) {
        manager.cancel(LOW_STOCK_NOTIFICATION_ID)
        return
    }

    if (lowStockItems.isEmpty()) {
        manager.cancel(LOW_STOCK_NOTIFICATION_ID)
        prefs.setLastLowStockFingerprint("")
        return
    }

    val currentFingerprint = lowStockItems.map { "${it.name}_${it.stock.toInt()}" }.sorted().joinToString(",")
    val lastFingerprint = prefs.getLastLowStockFingerprint()
    val lastTime = prefs.getLastLowStockNotifiedTime()
    val now = System.currentTimeMillis()
    val hoursPassed = (now - lastTime) / (1000 * 60 * 60)

    if (!force && currentFingerprint == lastFingerprint && hoursPassed < 12) {
        android.util.Log.d("LowStock", "[LowStockAlert] Skipping duplicate notification (already notified $hoursPassed hrs ago).")
        return
    }

    prefs.setLastLowStockFingerprint(currentFingerprint)
    prefs.setLastLowStockNotifiedTime(now)

    val channel = NotificationChannel(
        "low_stock_channel",
        "Low Stock Inventory Alerts",
        NotificationManager.IMPORTANCE_HIGH
    ).apply {
        description = "Notifications for critically low inventory items"
    }
    manager.createNotificationChannel(channel)

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        if (androidx.core.content.ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            return
        }
    }

    val count = lowStockItems.size
    val titleText = if (count == 1) "⚠️ Low Stock Alert" else "⚠️ Low Stock Alert ($count items)"
    val contentText = if (count == 1) {
        val item = lowStockItems.first()
        "'${item.name}' is critically low (${item.stock} ${item.unit} remaining)!"
    } else {
        "$count items are running critically low on stock!"
    }

    val intent = Intent(context, MainActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        putExtra("TARGET_SCREEN", "INVENTORY")
    }

    val pendingIntentFlags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    } else {
        PendingIntent.FLAG_UPDATE_CURRENT
    }

    val pendingIntent = PendingIntent.getActivity(
        context,
        LOW_STOCK_NOTIFICATION_ID,
        intent,
        pendingIntentFlags
    )

    val builder = NotificationCompat.Builder(context, "low_stock_channel")
        .setSmallIcon(R.drawable.inventory)
        .setContentTitle(titleText)
        .setContentText(contentText)
        .setPriority(NotificationCompat.PRIORITY_HIGH)
        .setAutoCancel(true)
        .setContentIntent(pendingIntent)

    if (count == 1) {
        val item = lowStockItems.first()
        builder.setStyle(
            NotificationCompat.BigTextStyle()
                .bigText("Item '${item.name}' is running critically low (${item.stock} ${item.unit} remaining). Please reorder soon!")
        )
    } else {
        val inboxStyle = NotificationCompat.InboxStyle()
            .setBigContentTitle("⚠️ Low Stock Alert ($count items)")
            .setSummaryText("Low stock inventory")

        lowStockItems.take(6).forEach { item ->
            inboxStyle.addLine("• ${item.name}: ${item.stock} ${item.unit} remaining")
        }
        if (count > 6) {
            inboxStyle.addLine("...and ${count - 6} more item(s)")
        }
        builder.setStyle(inboxStyle)
    }

    val notificationManager = NotificationManagerCompat.from(context)
    try {
        notificationManager.notify(LOW_STOCK_NOTIFICATION_ID, builder.build())
    } catch (e: Exception) {
        e.printStackTrace()
    }
}

fun sendLowStockNotification(context: Context, itemName: String, stockRemaining: Double, unit: String) {
    sendLowStockNotification(context, listOf(RawMaterialItem(0, itemName, stockRemaining, unit)))
}

fun getPrimaryColorForTheme(context: Context): Int {
    return try {
        val prefs = AppPreferencesManager(context)
        val accent = prefs.getThemeAccent()
        if (accent == PosAccentOption.CUSTOM) {
            val hex = prefs.getCustomAccentColorHex()
            android.graphics.Color.parseColor(if (hex.startsWith("#")) hex else "#$hex")
        } else {
            when (accent) {
                PosAccentOption.CLASSIC_DARK -> 0xFF2E3B40.toInt()
                PosAccentOption.OCEAN_BLUE -> 0xFF2B6CB0.toInt()
                PosAccentOption.EMERALD_GREEN -> 0xFF2F855A.toInt()
                PosAccentOption.WARM_AMBER -> 0xFFDD6B20.toInt()
                PosAccentOption.KHAKI, PosAccentOption.CRIMSON_RED -> 0xFF8C7A6B.toInt()
                PosAccentOption.ROYAL_PURPLE -> 0xFF6B46C1.toInt()
                else -> 0xFF2E3B40.toInt()
            }
        }
    } catch (_: Exception) {
        0xFF2E3B40.toInt()
    }
}

fun showDatePicker(context: Context, initialDateStr: String, onDateSelected: (String) -> Unit) {
    val cal = Calendar.getInstance()
    if (initialDateStr.isNotBlank()) {
        try {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val parsed = sdf.parse(initialDateStr)
            if (parsed != null) cal.time = parsed
        } catch (_: Exception) {}
    }

    val primaryColor = getPrimaryColorForTheme(context)
    val dialog = DatePickerDialog(
        context,
        R.style.Theme_INFUSION_POS_PickerDialog,
        { _, year, month, dayOfMonth ->
            val formatted = String.format(Locale.US, "%04d-%02d-%02d", year, month + 1, dayOfMonth)
            onDateSelected(formatted)
        },
        cal.get(Calendar.YEAR),
        cal.get(Calendar.MONTH),
        cal.get(Calendar.DAY_OF_MONTH)
    )

    dialog.setOnShowListener {
        dialog.getButton(DatePickerDialog.BUTTON_POSITIVE)?.setTextColor(primaryColor)
        dialog.getButton(DatePickerDialog.BUTTON_NEGATIVE)?.setTextColor(primaryColor)
        try {
            val headerId = context.resources.getIdentifier("date_picker_header", "id", "android")
            if (headerId != 0) {
                dialog.findViewById<android.view.View>(headerId)?.setBackgroundColor(primaryColor)
            }
        } catch (_: Exception) {}
    }

    dialog.show()
}

fun showTimePicker(context: Context, currentHourStr: String, currentMinStr: String, onTimeSelected: (String, String) -> Unit) {
    val initialHour = currentHourStr.toIntOrNull() ?: 22
    val initialMin = currentMinStr.toIntOrNull() ?: 0

    val primaryColor = getPrimaryColorForTheme(context)
    val dialog = TimePickerDialog(
        context,
        R.style.Theme_INFUSION_POS_PickerDialog,
        { _, hourOfDay, minute ->
            val hStr = String.format(Locale.US, "%02d", hourOfDay)
            val mStr = String.format(Locale.US, "%02d", minute)
            onTimeSelected(hStr, mStr)
        },
        initialHour,
        initialMin,
        false
    )

    dialog.setOnShowListener {
        dialog.getButton(TimePickerDialog.BUTTON_POSITIVE)?.setTextColor(primaryColor)
        dialog.getButton(TimePickerDialog.BUTTON_NEGATIVE)?.setTextColor(primaryColor)
        try {
            val headerId = context.resources.getIdentifier("time_header", "id", "android")
            if (headerId != 0) {
                dialog.findViewById<android.view.View>(headerId)?.setBackgroundColor(primaryColor)
            }
        } catch (_: Exception) {}
    }

    dialog.show()
}

@Suppress("unused")
fun performAutoBackup(context: Context, dbHelper: DatabaseHelper, folderUriString: String?): Boolean {
    if (folderUriString.isNullOrBlank()) return false
    return try {
        val uri = folderUriString.toUri()
        val pickedDir = DocumentFile.fromTreeUri(context, uri) ?: return false
        if (!pickedDir.canWrite()) return false

        val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())

        val excelFile = pickedDir.createFile("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", "InfusionCafe_AutoBackup_$timestamp.xlsx")
        excelFile?.uri?.let { u ->
            context.contentResolver.openOutputStream(u)?.use { out ->
                dbHelper.exportDatabaseToExcel(out)
            }
        }

        val pdfFile = pickedDir.createFile("application/pdf", "InfusionCafe_AutoBackup_$timestamp.pdf")
        pdfFile?.uri?.let { u ->
            context.contentResolver.openOutputStream(u)?.use { out ->
                dbHelper.exportDatabaseToPdf(out)
            }
        }
        true
    } catch (e: Exception) {
        e.printStackTrace()
        false
    }
}

// 2. DATABASE HELPER
class DatabaseHelper(private val context: Context) : SQLiteOpenHelper(context, "cafe_pos_bom.db", null, 15) {
    private val prefsManager by lazy { AppPreferencesManager(context) }

    private fun ensureColumnsExist(db: SQLiteDatabase) {
        try {
            val orderCols = mutableSetOf<String>()
            db.rawQuery("PRAGMA table_info(order_history)", null).use { cursor ->
                val idx = cursor.getColumnIndex("name")
                while (cursor.moveToNext()) {
                    if (idx >= 0) orderCols.add(cursor.getString(idx))
                }
            }
            if (!orderCols.contains("payment_method")) {
                try { db.execSQL("ALTER TABLE order_history ADD COLUMN payment_method TEXT NOT NULL DEFAULT 'Cash'") } catch (_: Exception) {}
            }
            if (!orderCols.contains("is_voided")) {
                try { db.execSQL("ALTER TABLE order_history ADD COLUMN is_voided INTEGER NOT NULL DEFAULT 0") } catch (_: Exception) {}
            }
            if (!orderCols.contains("cashier_name")) {
                try { db.execSQL("ALTER TABLE order_history ADD COLUMN cashier_name TEXT NOT NULL DEFAULT 'Admin'") } catch (_: Exception) {}
            }
            if (!orderCols.contains("is_synced")) {
                try { db.execSQL("ALTER TABLE order_history ADD COLUMN is_synced INTEGER NOT NULL DEFAULT 0") } catch (_: Exception) {}
            }
            if (!orderCols.contains("cloud_id")) {
                try { db.execSQL("ALTER TABLE order_history ADD COLUMN cloud_id TEXT NOT NULL DEFAULT ''") } catch (_: Exception) {}
            }
            if (!orderCols.contains("gross_amount")) {
                try { db.execSQL("ALTER TABLE order_history ADD COLUMN gross_amount REAL NOT NULL DEFAULT 0.0") } catch (_: Exception) {}
            }
            if (!orderCols.contains("fee_percentage")) {
                try { db.execSQL("ALTER TABLE order_history ADD COLUMN fee_percentage REAL NOT NULL DEFAULT 0.0") } catch (_: Exception) {}
            }
            if (!orderCols.contains("fee_amount")) {
                try { db.execSQL("ALTER TABLE order_history ADD COLUMN fee_amount REAL NOT NULL DEFAULT 0.0") } catch (_: Exception) {}
            }
            if (!orderCols.contains("net_amount")) {
                try { db.execSQL("ALTER TABLE order_history ADD COLUMN net_amount REAL NOT NULL DEFAULT 0.0") } catch (_: Exception) {}
            }
            try {
                db.execSQL("UPDATE order_history SET gross_amount = total WHERE (gross_amount = 0.0 OR gross_amount IS NULL) AND total > 0.0")
                val cursor = db.rawQuery("SELECT id, total, payment_method FROM order_history WHERE total > 0.0 AND (gross_amount = 0.0 OR net_amount = 0.0)", null)
                cursor.use {
                    while (it.moveToNext()) {
                        val recId = it.getInt(0)
                        val recTotal = it.getDouble(1)
                        val recMethod = it.getString(2) ?: "Cash"
                        val calc = PaymentFeeCalculator.calculateFee(recTotal, recMethod)
                        db.execSQL(
                            "UPDATE order_history SET gross_amount = ?, fee_percentage = ?, fee_amount = ?, net_amount = ? WHERE id = ?",
                            arrayOf<Any>(calc.grossAmount, calc.feePercentage, calc.feeAmount, calc.netAmount, recId)
                        )
                    }
                }
            } catch (_: Exception) {}

            val invCols = mutableSetOf<String>()
            db.rawQuery("PRAGMA table_info(inventory_materials)", null).use { cursor ->
                val idx = cursor.getColumnIndex("name")
                while (cursor.moveToNext()) {
                    if (idx >= 0) invCols.add(cursor.getString(idx))
                }
            }
            if (!invCols.contains("min_stock_alert")) {
                try { db.execSQL("ALTER TABLE inventory_materials ADD COLUMN min_stock_alert REAL NOT NULL DEFAULT 10.0") } catch (_: Exception) {}
            }
            if (!invCols.contains("sku")) {
                try { db.execSQL("ALTER TABLE inventory_materials ADD COLUMN sku TEXT NOT NULL DEFAULT ''") } catch (_: Exception) {}
            }
            if (!invCols.contains("category")) {
                try { db.execSQL("ALTER TABLE inventory_materials ADD COLUMN category TEXT NOT NULL DEFAULT 'Raw Ingredients'") } catch (_: Exception) {}
            }
            if (!invCols.contains("unit_cost")) {
                try { db.execSQL("ALTER TABLE inventory_materials ADD COLUMN unit_cost REAL NOT NULL DEFAULT 0.0") } catch (_: Exception) {}
            }

            val bomCols = mutableSetOf<String>()
            db.rawQuery("PRAGMA table_info(recipe_bom)", null).use { cursor ->
                val idx = cursor.getColumnIndex("name")
                while (cursor.moveToNext()) {
                    if (idx >= 0) bomCols.add(cursor.getString(idx))
                }
            }
            if (!bomCols.contains("variant_type")) {
                try { db.execSQL("ALTER TABLE recipe_bom ADD COLUMN variant_type TEXT NOT NULL DEFAULT 'All'") } catch (_: Exception) {}
            }
            if (!bomCols.contains("cloud_id")) {
                try { db.execSQL("ALTER TABLE recipe_bom ADD COLUMN cloud_id TEXT NOT NULL DEFAULT ''") } catch (_: Exception) {}
            }

            val catCols = mutableSetOf<String>()
            db.rawQuery("PRAGMA table_info(categories)", null).use { cursor ->
                val idx = cursor.getColumnIndex("name")
                while (cursor.moveToNext()) {
                    if (idx >= 0) catCols.add(cursor.getString(idx))
                }
            }
            if (!catCols.contains("sort_order")) {
                try { db.execSQL("ALTER TABLE categories ADD COLUMN sort_order INTEGER NOT NULL DEFAULT 0") } catch (_: Exception) {}
            }

            val pendingCols = mutableSetOf<String>()
            db.rawQuery("PRAGMA table_info(pending_orders)", null).use { cursor ->
                val idx = cursor.getColumnIndex("name")
                while (cursor.moveToNext()) {
                    if (idx >= 0) pendingCols.add(cursor.getString(idx))
                }
            }
            if (!pendingCols.contains("cashier_name")) {
                try { db.execSQL("ALTER TABLE pending_orders ADD COLUMN cashier_name TEXT NOT NULL DEFAULT 'Admin'") } catch (_: Exception) {}
            }

            val userCols = mutableSetOf<String>()
            db.rawQuery("PRAGMA table_info(users)", null).use { cursor ->
                val idx = cursor.getColumnIndex("name")
                while (cursor.moveToNext()) {
                    if (idx >= 0) userCols.add(cursor.getString(idx))
                }
            }
            if (!userCols.contains("theme_accent")) {
                try { db.execSQL("ALTER TABLE users ADD COLUMN theme_accent TEXT NOT NULL DEFAULT 'CLASSIC_DARK'") } catch (_: Exception) {}
            }
            if (!userCols.contains("theme_mode")) {
                try { db.execSQL("ALTER TABLE users ADD COLUMN theme_mode TEXT NOT NULL DEFAULT 'LIGHT'") } catch (_: Exception) {}
            }

            listOf("products", "categories", "inventory_materials", "order_history").forEach { tableName ->
                val cols = mutableSetOf<String>()
                db.rawQuery("PRAGMA table_info($tableName)", null).use { cursor ->
                    val idx = cursor.getColumnIndex("name")
                    while (cursor.moveToNext()) {
                        if (idx >= 0) cols.add(cursor.getString(idx))
                    }
                }
                if (!cols.contains("is_deleted")) {
                    try { db.execSQL("ALTER TABLE $tableName ADD COLUMN is_deleted INTEGER NOT NULL DEFAULT 0") } catch (_: Exception) {}
                }
                if (!cols.contains("deleted_at")) {
                    try { db.execSQL("ALTER TABLE $tableName ADD COLUMN deleted_at TEXT") } catch (_: Exception) {}
                }
            }

            ensureIndexesExist(db)
        } catch (_: Exception) {}
    }

    private fun ensureIndexesExist(db: SQLiteDatabase) {
        try {
            db.execSQL("CREATE INDEX IF NOT EXISTS idx_order_history_timestamp ON order_history(timestamp)")
            db.execSQL("CREATE INDEX IF NOT EXISTS idx_order_history_is_synced ON order_history(is_synced)")
            db.execSQL("CREATE INDEX IF NOT EXISTS idx_order_history_cloud_id ON order_history(cloud_id)")
            db.execSQL("CREATE INDEX IF NOT EXISTS idx_pending_orders_timestamp ON pending_orders(timestamp)")
            db.execSQL("CREATE INDEX IF NOT EXISTS idx_pending_orders_cloud_id ON pending_orders(cloud_id)")
            db.execSQL("CREATE INDEX IF NOT EXISTS idx_recipe_bom_product_id ON recipe_bom(product_id)")
            db.execSQL("CREATE INDEX IF NOT EXISTS idx_recipe_bom_inventory_id ON recipe_bom(inventory_id)")
            db.execSQL("CREATE INDEX IF NOT EXISTS idx_products_category ON products(category)")
            db.execSQL("CREATE INDEX IF NOT EXISTS idx_inventory_materials_name ON inventory_materials(name)")
        } catch (_: Exception) {}
    }

    fun getPendingOrdersCount(): Int {
        var count = 0
        try {
            val db = readableDatabase
            db.rawQuery("SELECT COUNT(*) FROM pending_orders", null).use { cursor ->
                if (cursor.moveToFirst()) {
                    count = cursor.getInt(0)
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return count
    }

    init {
        com.example.infusion_pos.sync.FirestoreSyncManager.enableOfflinePersistence()
        try {
            val db = writableDatabase
            ensureColumnsExist(db)
            ensureIndexesExist(db)
            val cursor = db.rawQuery("SELECT COUNT(*) FROM inventory_materials WHERE sku LIKE 'SKU-%' OR sku LIKE '%-101' OR sku = '' OR sku IS NULL", null)
            cursor.use {
                if (it.moveToFirst() && it.getInt(0) > 0) {
                    migrateSkusToCategoryPrefixes(db)
                }
            }
        } catch (_: Exception) {}
    }
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("CREATE TABLE IF NOT EXISTS categories (id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT UNIQUE NOT NULL, sort_order INTEGER NOT NULL DEFAULT 0)")
        db.execSQL("CREATE TABLE IF NOT EXISTS products (id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL, hot_price REAL NOT NULL DEFAULT 0.0, iced_price REAL NOT NULL DEFAULT 0.0, category TEXT NOT NULL)")
        db.execSQL("CREATE TABLE IF NOT EXISTS inventory_materials (id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT UNIQUE NOT NULL, stock REAL NOT NULL DEFAULT 0.0, unit TEXT NOT NULL, min_stock_alert REAL NOT NULL DEFAULT 10.0, sku TEXT NOT NULL DEFAULT '', category TEXT NOT NULL DEFAULT 'Raw Ingredients', unit_cost REAL NOT NULL DEFAULT 0.0)")
        db.execSQL("CREATE TABLE IF NOT EXISTS recipe_bom (id INTEGER PRIMARY KEY AUTOINCREMENT, product_id INTEGER NOT NULL, inventory_id INTEGER NOT NULL, required_qty REAL NOT NULL, variant_type TEXT NOT NULL DEFAULT 'All')")
        db.execSQL("CREATE TABLE IF NOT EXISTS pending_orders (id INTEGER PRIMARY KEY AUTOINCREMENT, customer_name TEXT NOT NULL, cart_data TEXT NOT NULL, raw_cart TEXT NOT NULL, total REAL NOT NULL, timestamp DATETIME DEFAULT CURRENT_TIMESTAMP, cashier_name TEXT NOT NULL DEFAULT 'Admin')")
        db.execSQL("CREATE TABLE IF NOT EXISTS order_history (id INTEGER PRIMARY KEY AUTOINCREMENT, customer_name TEXT NOT NULL, items_summary TEXT NOT NULL, total REAL NOT NULL, payment_method TEXT NOT NULL DEFAULT 'Cash', timestamp DATETIME DEFAULT CURRENT_TIMESTAMP, is_voided INTEGER NOT NULL DEFAULT 0, cashier_name TEXT NOT NULL DEFAULT 'Admin', is_synced INTEGER NOT NULL DEFAULT 0, cloud_id TEXT NOT NULL DEFAULT '', gross_amount REAL NOT NULL DEFAULT 0.0, fee_percentage REAL NOT NULL DEFAULT 0.0, fee_amount REAL NOT NULL DEFAULT 0.0, net_amount REAL NOT NULL DEFAULT 0.0)")
        db.execSQL("CREATE TABLE IF NOT EXISTS users (id INTEGER PRIMARY KEY AUTOINCREMENT, username TEXT UNIQUE NOT NULL, password_hash TEXT NOT NULL, role TEXT NOT NULL, full_name TEXT NOT NULL, theme_accent TEXT NOT NULL DEFAULT 'CLASSIC_DARK', theme_mode TEXT NOT NULL DEFAULT 'LIGHT')")

        // Default Admin Account
        val defaultAdminHash = org.mindrot.jbcrypt.BCrypt.hashpw("1234", org.mindrot.jbcrypt.BCrypt.gensalt())
        db.execSQL(
            "INSERT OR IGNORE INTO users (username, password_hash, role, full_name) VALUES (?, ?, ?, ?)",
            arrayOf<Any>("admin", defaultAdminHash, "Admin", "Administrator")
        )

        val categories = listOf(
            "Classic Coffee",
            "Non-Coffee",
            "Signature Infusions",
            "Botanical Brews",
            "All-Day Breakfast",
            "Pasta Specials",
            "Mains & Sandwiches",
            "Savory Snacks",
            "Add-on Extras"
        )
        for ((index, cat) in categories.withIndex()) {
            db.execSQL("INSERT OR IGNORE INTO categories (name, sort_order) VALUES (?, ?)", arrayOf<Any>(cat, index + 1))
        }

        val fullMenuProducts = listOf(
            arrayOf<Any>("Americano", 85.0, 95.0, "Classic Coffee"),
            arrayOf<Any>("Cappuccino", 100.0, 0.0, "Classic Coffee"),
            arrayOf<Any>("Latte", 100.0, 115.0, "Classic Coffee"),
            arrayOf<Any>("Vanilla Latte", 100.0, 120.0, "Classic Coffee"),
            arrayOf<Any>("Oreo Latte", 0.0, 120.0, "Classic Coffee"),
            arrayOf<Any>("Biscoff Latte", 110.0, 130.0, "Classic Coffee"),
            arrayOf<Any>("Almond Latte", 100.0, 120.0, "Classic Coffee"),
            arrayOf<Any>("Salted Caramel Latte", 110.0, 130.0, "Classic Coffee"),
            arrayOf<Any>("Caramel Macchiato", 100.0, 120.0, "Classic Coffee"),
            arrayOf<Any>("Café con Leche", 100.0, 120.0, "Classic Coffee"),
            arrayOf<Any>("Mocha", 100.0, 120.0, "Classic Coffee"),
            arrayOf<Any>("Peppermint Mocha", 110.0, 130.0, "Classic Coffee"),

            arrayOf<Any>("Matcha Latte", 110.0, 130.0, "Non-Coffee"),
            arrayOf<Any>("Strawberry & Matcha", 0.0, 130.0, "Non-Coffee"),
            arrayOf<Any>("Strawberry Blink", 0.0, 130.0, "Non-Coffee"),
            arrayOf<Any>("Signature Chocolate", 110.0, 130.0, "Non-Coffee"),

            arrayOf<Any>("Strawberry & Kiwi", 0.0, 80.0, "Signature Infusions"),
            arrayOf<Any>("Lychee & Cherry", 0.0, 80.0, "Signature Infusions"),
            arrayOf<Any>("Honey Ginger & Mango", 0.0, 80.0, "Signature Infusions"),
            arrayOf<Any>("Cucumber & Lime", 0.0, 80.0, "Signature Infusions"),
            arrayOf<Any>("Lemon & Passion Fruit", 0.0, 80.0, "Signature Infusions"),

            arrayOf<Any>("Summer Blossoms", 60.0, 75.0, "Botanical Brews"),
            arrayOf<Any>("Lavender Haze", 60.0, 75.0, "Botanical Brews"),
            arrayOf<Any>("Midnight Meadow", 60.0, 75.0, "Botanical Brews"),
            arrayOf<Any>("Imperial Leaf", 60.0, 75.0, "Botanical Brews"),
            arrayOf<Any>("Velvet Petal", 60.0, 75.0, "Botanical Brews"),
            arrayOf<Any>("Scarlet Sip", 60.0, 75.0, "Botanical Brews"),

            arrayOf<Any>("Pomodoro", 0.0, 140.0, "Pasta Specials"),
            arrayOf<Any>("Carbonara", 0.0, 150.0, "Pasta Specials"),
            arrayOf<Any>("Pesto", 0.0, 160.0, "Pasta Specials"),
            arrayOf<Any>("Chicken Parmigiana", 0.0, 199.0, "Pasta Specials"),

            arrayOf<Any>("Spam", 0.0, 120.0, "All-Day Breakfast"),
            arrayOf<Any>("Corned Beef", 0.0, 120.0, "All-Day Breakfast"),
            arrayOf<Any>("Hotdog", 0.0, 120.0, "All-Day Breakfast"),
            arrayOf<Any>("Burger Steak", 0.0, 130.0, "All-Day Breakfast"),
            arrayOf<Any>("Honey Soy Chicken", 0.0, 130.0, "All-Day Breakfast"),

            arrayOf<Any>("Solo Classic Ham Pizza", 0.0, 89.0, "Mains & Sandwiches"),
            arrayOf<Any>("Pita Wrap", 0.0, 129.0, "Mains & Sandwiches"),
            arrayOf<Any>("Burger", 0.0, 99.0, "Mains & Sandwiches"),
            arrayOf<Any>("Chicken Fillet Sandwich", 0.0, 109.0, "Mains & Sandwiches"),

            arrayOf<Any>("French Fries", 0.0, 60.0, "Savory Snacks"),
            arrayOf<Any>("Fries Overload", 0.0, 120.0, "Savory Snacks"),
            arrayOf<Any>("Loaded Nachos", 0.0, 130.0, "Savory Snacks"),
            arrayOf<Any>("Siomai", 0.0, 30.0, "Savory Snacks"),

            arrayOf<Any>("Extra Espresso Shot", 0.0, 30.0, "Add-on Extras"),
            arrayOf<Any>("Flavored Syrup", 0.0, 20.0, "Add-on Extras"),
            arrayOf<Any>("Whipped Cream", 0.0, 30.0, "Add-on Extras"),
            arrayOf<Any>("Oat Milk", 0.0, 35.0, "Add-on Extras"),
            arrayOf<Any>("Plain Rice", 0.0, 20.0, "Add-on Extras"),
            arrayOf<Any>("Garlic Rice", 0.0, 25.0, "Add-on Extras"),
            arrayOf<Any>("French Toast", 0.0, 45.0, "Add-on Extras"),
            arrayOf<Any>("Pancake", 0.0, 60.0, "Add-on Extras")
        )

        for (prod in fullMenuProducts) {
            db.execSQL("INSERT INTO products (name, hot_price, iced_price, category) VALUES (?, ?, ?, ?)", prod)
        }

        val sampleInventory = listOf(
            arrayOf<Any>("Coffee Beans", 5000.0, "g"),
            arrayOf<Any>("Full Cream Milk", 10000.0, "ml"),
            arrayOf<Any>("Oat Milk", 5000.0, "ml"),
            arrayOf<Any>("Sugar Syrup", 2000.0, "ml"),
            arrayOf<Any>("Paper Cups", 5.0, "pcs"),
            arrayOf<Any>("Pasta Noodle", 5000.0, "g"),
            arrayOf<Any>("Rice", 10000.0, "g"),
            arrayOf<Any>("Egg", 8.0, "pcs"),
            arrayOf<Any>("Siomai", 200.0, "pcs")
        )
        for (inv in sampleInventory) {
            db.execSQL("INSERT OR IGNORE INTO inventory_materials (name, stock, unit) VALUES (?, ?, ?)", inv)
        }
    }

    override fun onOpen(db: SQLiteDatabase) {
        super.onOpen(db)
        ensureColumnsExist(db)

        val corruptedCategories = db.rawQuery("SELECT COUNT(*) FROM categories WHERE name LIKE 'CAT_%' OR name LIKE 'PROD_%'", null)
        var hasCorruptedCat = false
        corruptedCategories.use { if (it.moveToFirst()) hasCorruptedCat = it.getInt(0) > 0 }
        if (hasCorruptedCat) {
            db.execSQL("DELETE FROM categories WHERE name LIKE 'CAT_%' OR name LIKE 'PROD_%'")
        }

        val corruptedProducts = db.rawQuery("SELECT COUNT(*) FROM products WHERE name LIKE 'PROD_%' OR category LIKE '%.0'", null)
        var hasCorrupted = false
        corruptedProducts.use { if (it.moveToFirst()) hasCorrupted = it.getInt(0) > 0 }
        if (hasCorrupted) {
            db.execSQL("DELETE FROM products")
            val fullMenuProducts = listOf(
                arrayOf<Any>("Americano", 85.0, 95.0, "Classic Coffee"),
                arrayOf<Any>("Cappuccino", 100.0, 0.0, "Classic Coffee"),
                arrayOf<Any>("Latte", 100.0, 115.0, "Classic Coffee"),
                arrayOf<Any>("Vanilla Latte", 100.0, 120.0, "Classic Coffee"),
                arrayOf<Any>("Oreo Latte", 0.0, 120.0, "Classic Coffee"),
                arrayOf<Any>("Biscoff Latte", 110.0, 130.0, "Classic Coffee"),
                arrayOf<Any>("Almond Latte", 100.0, 120.0, "Classic Coffee"),
                arrayOf<Any>("Salted Caramel Latte", 110.0, 130.0, "Classic Coffee"),
                arrayOf<Any>("Caramel Macchiato", 100.0, 120.0, "Classic Coffee"),
                arrayOf<Any>("Café con Leche", 100.0, 120.0, "Classic Coffee"),
                arrayOf<Any>("Mocha", 100.0, 120.0, "Classic Coffee"),
                arrayOf<Any>("Peppermint Mocha", 110.0, 130.0, "Classic Coffee"),

                arrayOf<Any>("Matcha Latte", 110.0, 130.0, "Non-Coffee"),
                arrayOf<Any>("Strawberry & Matcha", 0.0, 130.0, "Non-Coffee"),
                arrayOf<Any>("Strawberry Blink", 0.0, 130.0, "Non-Coffee"),
                arrayOf<Any>("Signature Chocolate", 110.0, 130.0, "Non-Coffee"),

                arrayOf<Any>("Strawberry & Kiwi", 0.0, 80.0, "Signature Infusions"),
                arrayOf<Any>("Lychee & Cherry", 0.0, 80.0, "Signature Infusions"),
                arrayOf<Any>("Honey Ginger & Mango", 0.0, 80.0, "Signature Infusions"),
                arrayOf<Any>("Cucumber & Lime", 0.0, 80.0, "Signature Infusions"),
                arrayOf<Any>("Lemon & Passion Fruit", 0.0, 80.0, "Signature Infusions"),

                arrayOf<Any>("Summer Blossoms", 60.0, 75.0, "Botanical Brews"),
                arrayOf<Any>("Lavender Haze", 60.0, 75.0, "Botanical Brews"),
                arrayOf<Any>("Midnight Meadow", 60.0, 75.0, "Botanical Brews"),
                arrayOf<Any>("Imperial Leaf", 60.0, 75.0, "Botanical Brews"),
                arrayOf<Any>("Velvet Petal", 60.0, 75.0, "Botanical Brews"),
                arrayOf<Any>("Scarlet Sip", 60.0, 75.0, "Botanical Brews"),

                arrayOf<Any>("Pomodoro", 0.0, 140.0, "Pasta Specials"),
                arrayOf<Any>("Carbonara", 0.0, 150.0, "Pasta Specials"),
                arrayOf<Any>("Pesto", 0.0, 160.0, "Pasta Specials"),
                arrayOf<Any>("Chicken Parmigiana", 0.0, 199.0, "Pasta Specials"),

                arrayOf<Any>("Spam", 0.0, 120.0, "All-Day Breakfast"),
                arrayOf<Any>("Corned Beef", 0.0, 120.0, "All-Day Breakfast"),
                arrayOf<Any>("Hotdog", 0.0, 120.0, "All-Day Breakfast"),
                arrayOf<Any>("Burger Steak", 0.0, 130.0, "All-Day Breakfast"),
                arrayOf<Any>("Honey Soy Chicken", 0.0, 130.0, "All-Day Breakfast"),

                arrayOf<Any>("Solo Classic Ham Pizza", 0.0, 89.0, "Mains & Sandwiches"),
                arrayOf<Any>("Pita Wrap", 0.0, 129.0, "Mains & Sandwiches"),
                arrayOf<Any>("Burger", 0.0, 99.0, "Mains & Sandwiches"),
                arrayOf<Any>("Chicken Fillet Sandwich", 0.0, 109.0, "Mains & Sandwiches"),

                arrayOf<Any>("French Fries", 0.0, 60.0, "Savory Snacks"),
                arrayOf<Any>("Fries Overload", 0.0, 120.0, "Savory Snacks"),
                arrayOf<Any>("Loaded Nachos", 0.0, 130.0, "Savory Snacks"),
                arrayOf<Any>("Siomai", 0.0, 30.0, "Savory Snacks"),

                arrayOf<Any>("Extra Espresso Shot", 0.0, 30.0, "Add-on Extras"),
                arrayOf<Any>("Flavored Syrup", 0.0, 20.0, "Add-on Extras"),
                arrayOf<Any>("Whipped Cream", 0.0, 30.0, "Add-on Extras"),
                arrayOf<Any>("Oat Milk", 0.0, 35.0, "Add-on Extras"),
                arrayOf<Any>("Plain Rice", 0.0, 20.0, "Add-on Extras"),
                arrayOf<Any>("Garlic Rice", 0.0, 25.0, "Add-on Extras"),
                arrayOf<Any>("French Toast", 0.0, 45.0, "Add-on Extras"),
                arrayOf<Any>("Pancake", 0.0, 60.0, "Add-on Extras")
            )
            for (prod in fullMenuProducts) {
                db.execSQL("INSERT INTO products (name, hot_price, iced_price, category) VALUES (?, ?, ?, ?)", prod)
            }
        }

        db.execSQL("CREATE TABLE IF NOT EXISTS users (id INTEGER PRIMARY KEY AUTOINCREMENT, username TEXT UNIQUE NOT NULL, password_hash TEXT NOT NULL, role TEXT NOT NULL, full_name TEXT NOT NULL, theme_accent TEXT NOT NULL DEFAULT 'CLASSIC_DARK', theme_mode TEXT NOT NULL DEFAULT 'LIGHT')")

        val userCursor = db.rawQuery("SELECT COUNT(*) FROM users", null)
        var userCount = 0
        userCursor.use {
            if (it.moveToFirst()) userCount = it.getInt(0)
        }
        if (userCount == 0) {
            val defaultAdminHash = org.mindrot.jbcrypt.BCrypt.hashpw("1234", org.mindrot.jbcrypt.BCrypt.gensalt())
            db.execSQL(
                "INSERT OR IGNORE INTO users (username, password_hash, role, full_name) VALUES (?, ?, ?, ?)",
                arrayOf<Any>("admin", defaultAdminHash, "Admin", "Administrator")
            )
        }

        val defaultCategories = listOf(
            "Classic Coffee",
            "Non-Coffee",
            "Signature Infusions",
            "Botanical Brews",
            "All-Day Breakfast",
            "Pasta Specials",
            "Mains & Sandwiches",
            "Savory Snacks",
            "Add-on Extras"
        )
        for ((index, cat) in defaultCategories.withIndex()) {
            db.execSQL("INSERT OR IGNORE INTO categories (name, sort_order) VALUES (?, ?)", arrayOf<Any>(cat, index + 1))
            db.execSQL("UPDATE categories SET sort_order = ? WHERE name = ?", arrayOf<Any>(index + 1, cat))
        }

        val defaultNonCoffeeProducts = listOf(
            arrayOf<Any>("Matcha Latte", 110.0, 130.0, "Non-Coffee"),
            arrayOf<Any>("Strawberry & Matcha", 0.0, 130.0, "Non-Coffee"),
            arrayOf<Any>("Strawberry Blink", 0.0, 130.0, "Non-Coffee"),
            arrayOf<Any>("Signature Chocolate", 110.0, 130.0, "Non-Coffee")
        )
        for (prod in defaultNonCoffeeProducts) {
            val cursor = db.rawQuery("SELECT id FROM products WHERE name = ?", arrayOf(prod[0].toString()))
            var exists = false
            cursor.use { if (it.moveToFirst()) exists = true }
            if (!exists) {
                db.execSQL("INSERT INTO products (name, hot_price, iced_price, category) VALUES (?, ?, ?, ?)", prod)
            }
        }

        try { db.execSQL("ALTER TABLE order_history ADD COLUMN is_voided INTEGER NOT NULL DEFAULT 0") } catch (_: Exception) {}
        try { db.execSQL("ALTER TABLE order_history ADD COLUMN cashier_name TEXT NOT NULL DEFAULT 'Admin'") } catch (_: Exception) {}
        try { db.execSQL("ALTER TABLE order_history ADD COLUMN is_synced INTEGER NOT NULL DEFAULT 0") } catch (_: Exception) {}
        try { db.execSQL("ALTER TABLE inventory_materials ADD COLUMN min_stock_alert REAL NOT NULL DEFAULT 10.0") } catch (_: Exception) {}
        try { db.execSQL("UPDATE products SET name = 'Turkish Coffee', category = 'Classic Coffee' WHERE name LIKE '%قهوة%' OR name LIKE '%تركي%' OR name = 'قهوة تركي'") } catch (_: Exception) {}
        deduplicateLocalProducts(db)
    }

    fun authenticateUser(username: String, passwordAttempt: String): User? {
        val db = readableDatabase
        val cursor = db.rawQuery(
            "SELECT id, username, password_hash, role, full_name, COALESCE(theme_accent, 'CLASSIC_DARK'), COALESCE(theme_mode, 'LIGHT') FROM users WHERE username = ?",
            arrayOf(username.trim())
        )
        cursor.use {
            if (it.moveToFirst()) {
                val id = it.getInt(0)
                val uname = it.getString(1)
                val storedHash = it.getString(2)
                val role = it.getString(3)
                val fullName = it.getString(4)
                val accentStr = it.getString(5)
                val modeStr = it.getString(6)

                val accent = parsePosAccentOption(accentStr)
                val mode = parsePosModeOption(modeStr)

                try {
                    if (org.mindrot.jbcrypt.BCrypt.checkpw(passwordAttempt, storedHash)) {
                        return User(id, uname, role, fullName, accent, mode)
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
        return null
    }

    fun validateUserPassword(userId: Int, passwordAttempt: String): Boolean {
        val cursor = readableDatabase.rawQuery("SELECT password_hash FROM users WHERE id = ?", arrayOf(userId.toString()))
        cursor.use {
            if (it.moveToFirst()) {
                val storedHash = it.getString(0) ?: ""
                return try {
                    org.mindrot.jbcrypt.BCrypt.checkpw(passwordAttempt, storedHash)
                } catch (_: Exception) {
                    false
                }
            }
        }
        return false
    }

    fun getAllUsers(): List<User> {
        val list = mutableListOf<User>()
        val db = readableDatabase
        val cursor = db.rawQuery(
            "SELECT id, username, role, full_name, COALESCE(theme_accent, 'CLASSIC_DARK'), COALESCE(theme_mode, 'LIGHT') FROM users ORDER BY role, username",
            null
        )
        cursor.use {
            while (it.moveToNext()) {
                val accentStr = it.getString(4)
                val modeStr = it.getString(5)
                val accent = parsePosAccentOption(accentStr)
                val mode = parsePosModeOption(modeStr)
                list.add(User(it.getInt(0), it.getString(1), it.getString(2), it.getString(3), accent, mode))
            }
        }
        return list
    }

    fun updateUserTheme(userId: Int, accent: PosAccentOption, mode: PosModeOption, syncToCloud: Boolean = true): Boolean {
        return try {
            writableDatabase.execSQL(
                "UPDATE users SET theme_accent = ?, theme_mode = ? WHERE id = ?",
                arrayOf<Any>(accent.name, mode.name, userId)
            )
            if (syncToCloud && prefsManager.isCloudSyncEnabled()) {
                val storeId = prefsManager.getStoreId().ifBlank { "STORE_MAIN_01" }
                val cursor = readableDatabase.rawQuery("SELECT username, password_hash, role, full_name FROM users WHERE id = ?", arrayOf(userId.toString()))
                cursor.use {
                    if (it.moveToFirst()) {
                        val uname = it.getString(0) ?: ""
                        val passHash = it.getString(1) ?: ""
                        val role = it.getString(2) ?: "Cashier"
                        val fullName = it.getString(3) ?: ""
                        val docId = "USER_${uname.trim().lowercase(Locale.US)}"
                        val dto = com.example.infusion_pos.sync.FirestoreUser(
                            id = userId,
                            docId = docId,
                            username = uname,
                            passwordHash = passHash,
                            role = role,
                            fullName = fullName,
                            themeAccent = accent.name,
                            themeMode = mode.name,
                            storeId = storeId
                        )
                        com.example.infusion_pos.sync.FirestoreSyncManager.saveUserToCloud(dto, storeId)
                        com.example.infusion_pos.sync.FirestoreSyncManager.saveUserThemeToCloud(docId, accent.name, mode.name, storeId)
                    }
                }
            }
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    fun addUser(username: String, passwordRaw: String, role: String, fullName: String): Boolean {
        return try {
            val hash = org.mindrot.jbcrypt.BCrypt.hashpw(passwordRaw, org.mindrot.jbcrypt.BCrypt.gensalt())
            val db = writableDatabase
            db.execSQL(
                "INSERT INTO users (username, password_hash, role, full_name, theme_accent, theme_mode) VALUES (?, ?, ?, ?, ?, ?)",
                arrayOf<Any>(username.trim(), hash, role, fullName.trim(), PosAccentOption.CLASSIC_DARK.name, PosModeOption.LIGHT.name)
            )

            var insertedId = 0
            val cursor = db.rawQuery("SELECT last_insert_rowid()", null)
            cursor.use {
                if (it.moveToFirst()) insertedId = it.getInt(0)
            }

            if (prefsManager.isCloudSyncEnabled()) {
                val storeId = prefsManager.getStoreId().ifBlank { "STORE_MAIN_01" }
                val docId = "USER_${username.trim().lowercase(Locale.US)}"
                val dto = com.example.infusion_pos.sync.FirestoreUser(
                    id = insertedId,
                    docId = docId,
                    username = username.trim(),
                    passwordHash = hash,
                    role = role,
                    fullName = fullName.trim(),
                    themeAccent = PosAccentOption.CLASSIC_DARK.name,
                    themeMode = PosModeOption.LIGHT.name,
                    storeId = storeId
                )
                com.example.infusion_pos.sync.FirestoreSyncManager.saveUserToCloud(dto, storeId)
            }
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    fun updateUser(id: Int, username: String, passwordRaw: String?, role: String, fullName: String): Boolean {
        return try {
            var finalHash = ""
            var currentAccent = PosAccentOption.CLASSIC_DARK.name
            var currentMode = PosModeOption.LIGHT.name

            val userCursor = readableDatabase.rawQuery("SELECT password_hash, COALESCE(theme_accent, 'CLASSIC_DARK'), COALESCE(theme_mode, 'LIGHT') FROM users WHERE id = ?", arrayOf(id.toString()))
            userCursor.use {
                if (it.moveToFirst()) {
                    finalHash = it.getString(0) ?: ""
                    currentAccent = it.getString(1) ?: PosAccentOption.CLASSIC_DARK.name
                    currentMode = it.getString(2) ?: PosModeOption.LIGHT.name
                }
            }

            if (!passwordRaw.isNullOrBlank()) {
                finalHash = org.mindrot.jbcrypt.BCrypt.hashpw(passwordRaw, org.mindrot.jbcrypt.BCrypt.gensalt())
                writableDatabase.execSQL(
                    "UPDATE users SET username = ?, password_hash = ?, role = ?, full_name = ? WHERE id = ?",
                    arrayOf<Any>(username.trim(), finalHash, role, fullName.trim(), id)
                )
            } else {
                writableDatabase.execSQL(
                    "UPDATE users SET username = ?, role = ?, full_name = ? WHERE id = ?",
                    arrayOf<Any>(username.trim(), role, fullName.trim(), id)
                )
            }

            if (prefsManager.isCloudSyncEnabled()) {
                val storeId = prefsManager.getStoreId().ifBlank { "STORE_MAIN_01" }
                val docId = "USER_${username.trim().lowercase(Locale.US)}"
                val dto = com.example.infusion_pos.sync.FirestoreUser(
                    id = id,
                    docId = docId,
                    username = username.trim(),
                    passwordHash = finalHash,
                    role = role,
                    fullName = fullName.trim(),
                    themeAccent = currentAccent,
                    themeMode = currentMode,
                    storeId = storeId
                )
                com.example.infusion_pos.sync.FirestoreSyncManager.saveUserToCloud(dto, storeId)
            }
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    fun deleteUser(id: Int): Boolean {
        return try {
            var uname = ""
            val cursor = readableDatabase.rawQuery("SELECT username FROM users WHERE id = ?", arrayOf(id.toString()))
            cursor.use {
                if (it.moveToFirst()) uname = it.getString(0) ?: ""
            }

            writableDatabase.execSQL("DELETE FROM users WHERE id = ?", arrayOf<Any>(id))

            if (prefsManager.isCloudSyncEnabled()) {
                val storeId = prefsManager.getStoreId().ifBlank { "STORE_MAIN_01" }
                val docId = "USER_${uname.trim().lowercase(Locale.US)}"
                com.example.infusion_pos.sync.FirestoreSyncManager.deleteUserFromCloud(docId, storeId)
                com.example.infusion_pos.sync.FirestoreSyncManager.deleteUserByMatchFromCloud(
                    docId = docId,
                    id = id,
                    username = uname,
                    storeId = storeId
                )
            }
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        // Safely preserve all existing user data and ensure database schema is up-to-date
        db.execSQL("CREATE TABLE IF NOT EXISTS categories (id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT UNIQUE NOT NULL, sort_order INTEGER NOT NULL DEFAULT 0)")
        db.execSQL("CREATE TABLE IF NOT EXISTS products (id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL, hot_price REAL NOT NULL DEFAULT 0.0, iced_price REAL NOT NULL DEFAULT 0.0, category TEXT NOT NULL)")
        db.execSQL("CREATE TABLE IF NOT EXISTS inventory_materials (id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT UNIQUE NOT NULL, stock REAL NOT NULL DEFAULT 0.0, unit TEXT NOT NULL)")
        db.execSQL("CREATE TABLE IF NOT EXISTS recipe_bom (id INTEGER PRIMARY KEY AUTOINCREMENT, product_id INTEGER NOT NULL, inventory_id INTEGER NOT NULL, required_qty REAL NOT NULL, variant_type TEXT NOT NULL DEFAULT 'All')")
        db.execSQL("CREATE TABLE IF NOT EXISTS pending_orders (id INTEGER PRIMARY KEY AUTOINCREMENT, customer_name TEXT NOT NULL, cart_data TEXT NOT NULL, raw_cart TEXT NOT NULL, total REAL NOT NULL, timestamp DATETIME DEFAULT CURRENT_TIMESTAMP)")
        db.execSQL("CREATE TABLE IF NOT EXISTS order_history (id INTEGER PRIMARY KEY AUTOINCREMENT, customer_name TEXT NOT NULL, items_summary TEXT NOT NULL, total REAL NOT NULL, payment_method TEXT NOT NULL DEFAULT 'Cash', timestamp DATETIME DEFAULT CURRENT_TIMESTAMP)")
        db.execSQL("CREATE TABLE IF NOT EXISTS users (id INTEGER PRIMARY KEY AUTOINCREMENT, username TEXT UNIQUE NOT NULL, password_hash TEXT NOT NULL, role TEXT NOT NULL, full_name TEXT NOT NULL, theme_accent TEXT NOT NULL DEFAULT 'CLASSIC_DARK', theme_mode TEXT NOT NULL DEFAULT 'LIGHT')")

        // Safe non-destructive column migrations for database upgrades
        ensureColumnsExist(db)

        if (oldVersion < 13) {
            migrateSkusToCategoryPrefixes(db)
        }
    }

    fun getAllProducts(): List<Product> {
        val list = mutableListOf<Product>()
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT p.id, p.name, p.hot_price, p.iced_price, p.category FROM products p LEFT JOIN categories c ON p.category = c.name WHERE (p.is_deleted = 0 OR p.is_deleted IS NULL) AND (c.is_deleted = 0 OR c.is_deleted IS NULL) ORDER BY COALESCE(c.sort_order, 999), p.category, p.name", null)
        cursor.use {
            while (it.moveToNext()) {
                var pName = it.getString(1)
                var pCat = it.getString(4)
                if (pName.contains("قهوة") || pName.contains("تركي") || pName == "قهوة تركي") {
                    pName = "Turkish Coffee"
                    if (pCat == "Non-Coffee" || pCat.isBlank()) {
                        pCat = "Classic Coffee"
                    }
                }
                list.add(Product(it.getInt(0), pName, it.getDouble(2), it.getDouble(3), pCat))
            }
        }
        return list
    }

    fun getCategories(): List<CategoryItem> {
        val list = mutableListOf<CategoryItem>()
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT id, name, sort_order FROM categories WHERE (is_deleted = 0 OR is_deleted IS NULL) ORDER BY sort_order ASC, name ASC", null)
        cursor.use {
            while (it.moveToNext()) {
                list.add(CategoryItem(it.getInt(0), it.getString(1), it.getInt(2)))
            }
        }
        return list
    }

    fun addCategory(name: String) {
        val db = writableDatabase
        val maxOrderCursor = db.rawQuery("SELECT MAX(sort_order) FROM categories", null)
        var nextOrder = 0
        maxOrderCursor.use {
            if (it.moveToFirst()) {
                nextOrder = it.getInt(0) + 1
            }
        }
        db.execSQL("INSERT OR IGNORE INTO categories (name, sort_order) VALUES (?, ?)", arrayOf<Any>(name, nextOrder))

        if (prefsManager.isCloudSyncEnabled()) {
            val storeId = prefsManager.getStoreId().ifBlank { "STORE_MAIN_01" }
            val cursor = db.rawQuery("SELECT id FROM categories WHERE name = ?", arrayOf(name))
            var catId = System.currentTimeMillis().toInt()
            cursor.use { if (it.moveToFirst()) catId = it.getInt(0) }
            val dto = com.example.infusion_pos.sync.FirestoreCategory(id = catId, docId = "CAT_$catId", name = name, sortOrder = nextOrder, storeId = storeId)
            com.example.infusion_pos.sync.FirestoreSyncManager.saveCategoryToCloud(dto, storeId)
        }
    }

    fun updateCategoryName(id: Int, oldName: String, newName: String) {
        writableDatabase.transaction {
            execSQL("UPDATE categories SET name = ? WHERE id = ?", arrayOf<Any>(newName, id))
            execSQL("UPDATE products SET category = ? WHERE category = ?", arrayOf<Any>(newName, oldName))
        }
        if (prefsManager.isCloudSyncEnabled()) {
            val storeId = prefsManager.getStoreId().ifBlank { "STORE_MAIN_01" }
            var currentSortOrder = 0
            val catCursor = readableDatabase.rawQuery("SELECT sort_order FROM categories WHERE id = ?", arrayOf(id.toString()))
            catCursor.use { if (it.moveToFirst()) currentSortOrder = it.getInt(0) }
            val dto = com.example.infusion_pos.sync.FirestoreCategory(id = id, docId = "CAT_$id", name = newName, sortOrder = currentSortOrder, storeId = storeId)
            com.example.infusion_pos.sync.FirestoreSyncManager.saveCategoryToCloud(dto, storeId)

            val affectedProds = getAllProducts().filter { it.category == newName }
            for (prod in affectedProds) {
                val pDto = com.example.infusion_pos.sync.FirestoreProduct(
                    id = prod.id,
                    docId = "PROD_${prod.id}",
                    name = prod.name,
                    hotPrice = prod.hotPrice,
                    icedPrice = prod.icedPrice,
                    category = prod.category,
                    storeId = storeId
                )
                com.example.infusion_pos.sync.FirestoreSyncManager.saveProductToCloud(pDto, storeId)
            }
        }
    }

    fun deleteCategory(id: Int, categoryName: String) {
        writableDatabase.transaction {
            execSQL("UPDATE categories SET is_deleted = 1, deleted_at = CURRENT_TIMESTAMP WHERE id = ?", arrayOf<Any>(id))
            execSQL("UPDATE products SET category = 'Uncategorized' WHERE category = ?", arrayOf<Any>(categoryName))
        }
        if (prefsManager.isCloudSyncEnabled()) {
            val storeId = prefsManager.getStoreId().ifBlank { "STORE_MAIN_01" }
            com.example.infusion_pos.sync.FirestoreSyncManager.deleteCategoryFromCloud("CAT_$id", storeId)
            com.example.infusion_pos.sync.FirestoreSyncManager.deleteCategoryByMatchFromCloud(docId = "CAT_$id", id = id, name = categoryName, storeId = storeId)

            val affectedProds = getAllProducts().filter { it.category == "Uncategorized" }
            for (prod in affectedProds) {
                val pDto = com.example.infusion_pos.sync.FirestoreProduct(
                    id = prod.id,
                    docId = "PROD_${prod.id}",
                    name = prod.name,
                    hotPrice = prod.hotPrice,
                    icedPrice = prod.icedPrice,
                    category = prod.category,
                    storeId = storeId
                )
                com.example.infusion_pos.sync.FirestoreSyncManager.saveProductToCloud(pDto, storeId)
            }
        }
    }

    fun updateCategoryOrder(categories: List<CategoryItem>) {
        writableDatabase.transaction {
            for ((index, cat) in categories.withIndex()) {
                execSQL("UPDATE categories SET sort_order = ? WHERE id = ?", arrayOf<Any>(index, cat.id))
            }
        }
        if (prefsManager.isCloudSyncEnabled()) {
            val storeId = prefsManager.getStoreId().ifBlank { "STORE_MAIN_01" }
            for ((index, cat) in categories.withIndex()) {
                val dto = com.example.infusion_pos.sync.FirestoreCategory(id = cat.id, docId = "CAT_${cat.id}", name = cat.name, sortOrder = index, storeId = storeId)
                com.example.infusion_pos.sync.FirestoreSyncManager.saveCategoryToCloud(dto, storeId)
            }
        }
    }

    fun deduplicateLocalProducts(db: SQLiteDatabase = writableDatabase) {
        try {
            val rowsByName = linkedMapOf<String, MutableList<Int>>()
            val cursor = db.rawQuery(
                "SELECT id, name FROM products WHERE is_deleted = 0 OR is_deleted IS NULL ORDER BY id ASC",
                null
            )
            cursor.use {
                while (it.moveToNext()) {
                    val id = it.getInt(0)
                    val name = (it.getString(1) ?: "").trim()
                    if (name.isBlank()) continue
                    val key = name.lowercase(Locale.US)
                    rowsByName.getOrPut(key) { mutableListOf() }.add(id)
                }
            }

            val hasDuplicates = rowsByName.values.any { it.size > 1 }
            if (!hasDuplicates) return

            db.transaction {
                for (ids in rowsByName.values) {
                    if (ids.size <= 1) continue
                    val keepId = ids.first()
                    for (dupId in ids.drop(1)) {
                        val bomCursor = rawQuery(
                            "SELECT id, inventory_id, COALESCE(variant_type, 'All') FROM recipe_bom WHERE product_id = ?",
                            arrayOf(dupId.toString())
                        )
                        val bomRows = mutableListOf<Triple<Int, Int, String>>()
                        bomCursor.use {
                            while (it.moveToNext()) {
                                bomRows.add(Triple(it.getInt(0), it.getInt(1), it.getString(2) ?: "All"))
                            }
                        }
                        for ((bomId, invId, variant) in bomRows) {
                            val existingBomCursor = rawQuery(
                                "SELECT id FROM recipe_bom WHERE product_id = ? AND inventory_id = ? AND COALESCE(variant_type, 'All') = ?",
                                arrayOf(keepId.toString(), invId.toString(), variant)
                            )
                            var alreadyExists = false
                            existingBomCursor.use { if (it.moveToFirst()) alreadyExists = true }
                            if (alreadyExists) {
                                execSQL("DELETE FROM recipe_bom WHERE id = ?", arrayOf<Any>(bomId))
                            } else {
                                execSQL("UPDATE recipe_bom SET product_id = ? WHERE id = ?", arrayOf<Any>(keepId, bomId))
                            }
                        }
                        execSQL("DELETE FROM products WHERE id = ?", arrayOf<Any>(dupId))
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun addProduct(name: String, hotPrice: Double, icedPrice: Double, category: String) {
        val cleanName = name.trim()
        if (cleanName.isBlank()) return
        val db = writableDatabase
        var existingId = -1
        val existingCursor = db.rawQuery(
            "SELECT id FROM products WHERE LOWER(TRIM(name)) = LOWER(?) ORDER BY COALESCE(is_deleted, 0) ASC, id ASC LIMIT 1",
            arrayOf(cleanName)
        )
        existingCursor.use {
            if (it.moveToFirst()) existingId = it.getInt(0)
        }

        val prodId: Int
        if (existingId > 0) {
            db.execSQL(
                "UPDATE products SET name = ?, hot_price = ?, iced_price = ?, category = ?, is_deleted = 0, deleted_at = NULL WHERE id = ?",
                arrayOf<Any>(cleanName, hotPrice, icedPrice, category, existingId)
            )
            prodId = existingId
        } else {
            db.execSQL(
                "INSERT INTO products (name, hot_price, iced_price, category, is_deleted) VALUES (?, ?, ?, ?, 0)",
                arrayOf<Any>(cleanName, hotPrice, icedPrice, category)
            )
            var insertedId = -1
            val idCursor = db.rawQuery("SELECT last_insert_rowid()", null)
            idCursor.use {
                if (it.moveToFirst()) insertedId = it.getInt(0)
            }
            prodId = if (insertedId > 0) insertedId else System.currentTimeMillis().toInt()
        }

        if (prefsManager.isCloudSyncEnabled()) {
            val storeId = prefsManager.getStoreId().ifBlank { "STORE_MAIN_01" }
            val dto = com.example.infusion_pos.sync.FirestoreProduct(
                id = prodId,
                docId = "PROD_$prodId",
                name = cleanName,
                hotPrice = hotPrice,
                icedPrice = icedPrice,
                category = category,
                storeId = storeId
            )
            com.example.infusion_pos.sync.FirestoreSyncManager.saveProductToCloud(dto, storeId)
        }
    }

    fun updateProduct(id: Int, name: String, hotPrice: Double, icedPrice: Double, category: String) {
        writableDatabase.execSQL("UPDATE products SET name = ?, hot_price = ?, iced_price = ?, category = ?, is_deleted = 0 WHERE id = ?", arrayOf<Any>(name, hotPrice, icedPrice, category, id))
        if (prefsManager.isCloudSyncEnabled()) {
            val storeId = prefsManager.getStoreId().ifBlank { "STORE_MAIN_01" }
            val dto = com.example.infusion_pos.sync.FirestoreProduct(id = id, docId = "PROD_$id", name = name, hotPrice = hotPrice, icedPrice = icedPrice, category = category, storeId = storeId)
            com.example.infusion_pos.sync.FirestoreSyncManager.saveProductToCloud(dto, storeId)
        }
    }

    fun deleteProduct(id: Int) {
        var prodName = ""
        val cursor = readableDatabase.rawQuery("SELECT name FROM products WHERE id = ?", arrayOf(id.toString()))
        cursor.use { if (it.moveToFirst()) prodName = it.getString(0) ?: "" }
        writableDatabase.transaction {
            execSQL("UPDATE products SET is_deleted = 1, deleted_at = CURRENT_TIMESTAMP WHERE id = ?", arrayOf<Any>(id))
        }

        if (prefsManager.isCloudSyncEnabled()) {
            val storeId = prefsManager.getStoreId().ifBlank { "STORE_MAIN_01" }
            com.example.infusion_pos.sync.FirestoreSyncManager.deleteProductFromCloud("PROD_$id", storeId)
            com.example.infusion_pos.sync.FirestoreSyncManager.deleteProductByMatchFromCloud(docId = "PROD_$id", id = id, name = prodName, storeId = storeId)
        }
    }

    fun migrateSkusToCategoryPrefixes(db: SQLiteDatabase = writableDatabase) {
        db.transaction {
            try {
                val cursor = db.rawQuery(
                    "SELECT id, category FROM inventory_materials ORDER BY category ASC, id ASC",
                    null
                )
                val itemsToUpdate = mutableListOf<Pair<Int, String>>()
                cursor.use {
                    while (it.moveToNext()) {
                        val id = it.getInt(0)
                        val category = if (!it.isNull(1)) it.getString(1) else "Raw Ingredients"
                        itemsToUpdate.add(Pair(id, category))
                    }
                }

                val categoryCounters = mutableMapOf<String, Int>()

                for ((id, category) in itemsToUpdate) {
                    val prefix = getCategoryPrefix(category)
                    val nextNum = categoryCounters.getOrDefault(category, 1)
                    val formattedNum = String.format(Locale.US, "%03d", nextNum)
                    val newSku = "$prefix$formattedNum"
                    categoryCounters[category] = nextNum + 1

                    db.execSQL(
                        "UPDATE inventory_materials SET sku = ? WHERE id = ?",
                        arrayOf<Any>(newSku, id)
                    )
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun generateNextSkuForCategory(category: String): String {
        return getNextSequentialSku(getRawMaterials(), category)
    }

    fun getRawMaterials(): List<RawMaterialItem> {
        val list = mutableListOf<RawMaterialItem>()
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT * FROM inventory_materials WHERE (is_deleted = 0 OR is_deleted IS NULL) ORDER BY id ASC", null)
        cursor.use {
            val idIdx = it.getColumnIndex("id")
            val nameIdx = it.getColumnIndex("name")
            val stockIdx = it.getColumnIndex("stock")
            val unitIdx = it.getColumnIndex("unit")
            val minAlertIdx = it.getColumnIndex("min_stock_alert")
            val skuIdx = it.getColumnIndex("sku")
            val catIdx = it.getColumnIndex("category")
            val costIdx = it.getColumnIndex("unit_cost")

            while (it.moveToNext()) {
                val id = if (idIdx >= 0) it.getInt(idIdx) else 0
                val name = if (nameIdx >= 0) it.getString(nameIdx) else ""
                val stock = if (stockIdx >= 0) it.getDouble(stockIdx) else 0.0
                val unit = if (unitIdx >= 0) it.getString(unitIdx) else "pcs"
                val minAlert = if (minAlertIdx >= 0 && !it.isNull(minAlertIdx)) it.getDouble(minAlertIdx) else 10.0
                val cat = if (catIdx >= 0 && !it.isNull(catIdx)) it.getString(catIdx) else "Raw Ingredients"
                val rawSku = if (skuIdx >= 0 && !it.isNull(skuIdx)) it.getString(skuIdx) else ""
                val prefix = getCategoryPrefix(cat)
                val sku = rawSku.ifBlank { "${prefix}${String.format(Locale.US, "%03d", id)}" }
                val cost = if (costIdx >= 0 && !it.isNull(costIdx)) it.getDouble(costIdx) else 0.0

                list.add(RawMaterialItem(id, name, stock, unit, minAlert, sku, cat, cost))
            }
        }
        return list
    }

    fun isSkuUnique(sku: String, excludeId: Int = -1): Boolean {
        val cleanSku = sku.trim()
        if (cleanSku.isBlank()) return true
        val db = readableDatabase
        val cursor = db.rawQuery(
            "SELECT COUNT(*) FROM inventory_materials WHERE LOWER(sku) = LOWER(?) AND id != ?",
            arrayOf(cleanSku, excludeId.toString())
        )
        cursor.use {
            if (it.moveToFirst()) {
                return it.getInt(0) == 0
            }
        }
        return true
    }

    fun addRawMaterial(name: String, stock: Double, unit: String, minStockAlert: Double = 10.0, sku: String = "", category: String = "Raw Ingredients", unitCost: Double = 0.0) {
        val candidateSku = if (sku.isBlank()) generateNextSkuForCategory(category) else sku.trim()
        val finalSku = if (isSkuUnique(candidateSku)) candidateSku else generateNextSkuForCategory(category)
        val db = writableDatabase
        db.execSQL(
            "INSERT INTO inventory_materials (name, stock, unit, min_stock_alert, sku, category, unit_cost) VALUES (?, ?, ?, ?, ?, ?, ?)",
            arrayOf<Any>(name, stock, unit, minStockAlert, finalSku, category, unitCost)
        )
        if (prefsManager.isCloudSyncEnabled()) {
            val storeId = prefsManager.getStoreId().ifBlank { "STORE_MAIN_01" }
            val cursor = db.rawQuery("SELECT id FROM inventory_materials WHERE name = ?", arrayOf(name))
            var matId = System.currentTimeMillis().toInt()
            cursor.use { if (it.moveToFirst()) matId = it.getInt(0) }
            val dto = com.example.infusion_pos.sync.FirestoreInventoryItem(id = matId, docId = "INV_$matId", name = name, stock = stock, unit = unit, minStockAlert = minStockAlert, sku = finalSku, category = category, unitCost = unitCost, storeId = storeId)
            com.example.infusion_pos.sync.FirestoreSyncManager.saveInventoryItemToCloud(dto, storeId)
        }
    }

    fun updateRawMaterial(id: Int, name: String, stock: Double, unit: String, minStockAlert: Double = 10.0, sku: String = "", category: String = "Raw Ingredients", unitCost: Double = 0.0) {
        var candidateSku = sku.trim()
        val cursor = readableDatabase.rawQuery("SELECT category, sku FROM inventory_materials WHERE id = ?", arrayOf(id.toString()))
        var oldCategory = ""
        var oldSku = ""
        cursor.use {
            if (it.moveToFirst()) {
                oldCategory = it.getString(0) ?: ""
                oldSku = it.getString(1) ?: ""
            }
        }

        val oldPrefix = getCategoryPrefix(oldCategory)
        if (candidateSku.isBlank() || (oldCategory.isNotBlank() && category != oldCategory && candidateSku == oldSku && (oldSku.startsWith(oldPrefix, ignoreCase = true) || oldSku.startsWith("SKU-", ignoreCase = true)))) {
            candidateSku = generateNextSkuForCategory(category)
        }

        val finalSku = if (isSkuUnique(candidateSku, excludeId = id)) candidateSku else generateNextSkuForCategory(category)
        writableDatabase.execSQL(
            "UPDATE inventory_materials SET name = ?, stock = ?, unit = ?, min_stock_alert = ?, sku = ?, category = ?, unit_cost = ? WHERE id = ?",
            arrayOf<Any>(name, stock, unit, minStockAlert, finalSku, category, unitCost, id)
        )
        if (prefsManager.isCloudSyncEnabled()) {
            val storeId = prefsManager.getStoreId().ifBlank { "STORE_MAIN_01" }
            val dto = com.example.infusion_pos.sync.FirestoreInventoryItem(id = id, docId = "INV_$id", name = name, stock = stock, unit = unit, minStockAlert = minStockAlert, sku = finalSku, category = category, unitCost = unitCost, storeId = storeId)
            com.example.infusion_pos.sync.FirestoreSyncManager.saveInventoryItemToCloud(dto, storeId)
        }
    }

    fun updateRawMaterialUnit(id: Int, unit: String) {
        val cleanUnit = unit.trim()
        if (cleanUnit.isBlank()) return
        writableDatabase.execSQL(
            "UPDATE inventory_materials SET unit = ? WHERE id = ?",
            arrayOf<Any>(cleanUnit, id)
        )
        if (prefsManager.isCloudSyncEnabled()) {
            val storeId = prefsManager.getStoreId().ifBlank { "STORE_MAIN_01" }
            val mat = getRawMaterials().find { it.id == id }
            if (mat != null) {
                val dto = com.example.infusion_pos.sync.FirestoreInventoryItem(
                    id = mat.id,
                    docId = "INV_${mat.id}",
                    name = mat.name,
                    stock = mat.stock,
                    unit = cleanUnit,
                    minStockAlert = mat.minStockAlert,
                    sku = mat.sku,
                    category = mat.category,
                    unitCost = mat.unitCost,
                    storeId = storeId
                )
                com.example.infusion_pos.sync.FirestoreSyncManager.saveInventoryItemToCloud(dto, storeId)
            }
        }
    }

    fun restockRawMaterial(id: Int, additionalQty: Double) {
        writableDatabase.execSQL("UPDATE inventory_materials SET stock = stock + ? WHERE id = ?", arrayOf<Any>(additionalQty, id))
        if (prefsManager.isCloudSyncEnabled()) {
            val storeId = prefsManager.getStoreId().ifBlank { "STORE_MAIN_01" }
            val mat = getRawMaterials().find { it.id == id }
            if (mat != null) {
                val dto = com.example.infusion_pos.sync.FirestoreInventoryItem(id = mat.id, docId = "INV_${mat.id}", name = mat.name, stock = mat.stock, unit = mat.unit, minStockAlert = mat.minStockAlert, sku = mat.sku, category = mat.category, unitCost = mat.unitCost, storeId = storeId)
                com.example.infusion_pos.sync.FirestoreSyncManager.saveInventoryItemToCloud(dto, storeId)
            }
        }
    }

    fun deleteRawMaterial(id: Int) {
        writableDatabase.transaction {
            execSQL("UPDATE inventory_materials SET is_deleted = 1, deleted_at = CURRENT_TIMESTAMP WHERE id = ?", arrayOf<Any>(id))
        }

        if (prefsManager.isCloudSyncEnabled()) {
            val storeId = prefsManager.getStoreId().ifBlank { "STORE_MAIN_01" }
            com.example.infusion_pos.sync.FirestoreSyncManager.deleteInventoryItemFromCloud("INV_$id", storeId)
        }
    }

    fun getRecipeBOM(): List<RecipeBOMItem> {
        val list = mutableListOf<RecipeBOMItem>()
        val db = readableDatabase
        val query = """
            SELECT r.id, r.product_id, p.name, r.inventory_id, i.name, r.required_qty, i.unit, COALESCE(r.variant_type, 'All') 
            FROM recipe_bom r 
            JOIN products p ON r.product_id = p.id 
            JOIN inventory_materials i ON r.inventory_id = i.id 
            ORDER BY p.name, i.name
        """
        val cursor = db.rawQuery(query, null)
        cursor.use {
            while (it.moveToNext()) {
                list.add(RecipeBOMItem(it.getInt(0), it.getInt(1), it.getString(2), it.getInt(3), it.getString(4), it.getDouble(5), it.getString(6), it.getString(7)))
            }
        }
        return list
    }

    fun addRecipeBOM(productId: Int, inventoryId: Int, requiredQty: Double, variantType: String = "All") {
        val db = writableDatabase
        db.execSQL("INSERT INTO recipe_bom (product_id, inventory_id, required_qty, variant_type) VALUES (?, ?, ?, ?)", arrayOf<Any>(productId, inventoryId, requiredQty, variantType))

        var insertedId = 0
        val cursor = db.rawQuery("SELECT last_insert_rowid()", null)
        cursor.use {
            if (it.moveToFirst()) insertedId = it.getInt(0)
        }

        if (prefsManager.isCloudSyncEnabled()) {
            val storeId = prefsManager.getStoreId().ifBlank { "STORE_MAIN_01" }
            val bomId = if (insertedId > 0) insertedId else System.currentTimeMillis().toInt()
            val finalDocId = "BOM_$bomId"
            writableDatabase.execSQL("UPDATE recipe_bom SET cloud_id = ? WHERE id = ?", arrayOf<Any>(finalDocId, insertedId))
            val pName = getAllProducts().find { it.id == productId }?.name ?: ""
            val iName = getRawMaterials().find { it.id == inventoryId }?.name ?: ""
            val dto = com.example.infusion_pos.sync.FirestoreRecipeBOM(
                id = bomId,
                docId = finalDocId,
                productId = productId,
                productName = pName,
                inventoryId = inventoryId,
                inventoryName = iName,
                requiredQty = requiredQty,
                variantType = variantType,
                storeId = storeId
            )
            com.example.infusion_pos.sync.FirestoreSyncManager.saveRecipeBOMToCloud(dto, storeId)
        }
    }

    fun updateRecipeBOM(id: Int, requiredQty: Double, variantType: String = "All") {
        var cloudDocId = "BOM_$id"
        val readCursor = readableDatabase.rawQuery("SELECT product_id, inventory_id, COALESCE(cloud_id, '') FROM recipe_bom WHERE id = ?", arrayOf(id.toString()))
        var pId = 0
        var iId = 0
        readCursor.use {
            if (it.moveToFirst()) {
                pId = it.getInt(0)
                iId = it.getInt(1)
                val cId = it.getString(2)
                if (cId.isNotBlank()) cloudDocId = cId
            }
        }

        writableDatabase.execSQL("UPDATE recipe_bom SET required_qty = ?, variant_type = ?, cloud_id = ? WHERE id = ?", arrayOf<Any>(requiredQty, variantType, cloudDocId, id))

        if (prefsManager.isCloudSyncEnabled()) {
            val storeId = prefsManager.getStoreId().ifBlank { "STORE_MAIN_01" }
            val pName = getAllProducts().find { it.id == pId }?.name ?: ""
            val iName = getRawMaterials().find { it.id == iId }?.name ?: ""
            val dto = com.example.infusion_pos.sync.FirestoreRecipeBOM(
                id = id,
                docId = cloudDocId,
                productId = pId,
                productName = pName,
                inventoryId = iId,
                inventoryName = iName,
                requiredQty = requiredQty,
                variantType = variantType,
                storeId = storeId
            )
            com.example.infusion_pos.sync.FirestoreSyncManager.saveRecipeBOMToCloud(dto, storeId)
        }
    }

    fun deleteRecipeBOM(id: Int) {
        var cloudDocId = "BOM_$id"
        var pId = 0
        var pName = ""
        var iId = 0
        var iName = ""
        var vType = "All"

        val cursor = readableDatabase.rawQuery("""
            SELECT r.product_id, COALESCE(p.name, ''), r.inventory_id, COALESCE(i.name, ''), COALESCE(r.variant_type, 'All'), COALESCE(r.cloud_id, '') 
            FROM recipe_bom r
            LEFT JOIN products p ON r.product_id = p.id
            LEFT JOIN inventory_materials i ON r.inventory_id = i.id
            WHERE r.id = ?
        """, arrayOf(id.toString()))

        cursor.use {
            if (it.moveToFirst()) {
                pId = it.getInt(0)
                pName = it.getString(1) ?: ""
                iId = it.getInt(2)
                iName = it.getString(3) ?: ""
                vType = it.getString(4) ?: "All"
                val cId = it.getString(5)
                if (cId.isNotBlank()) cloudDocId = cId
            }
        }

        writableDatabase.execSQL("DELETE FROM recipe_bom WHERE id = ?", arrayOf<Any>(id))

        if (prefsManager.isCloudSyncEnabled()) {
            val storeId = prefsManager.getStoreId().ifBlank { "STORE_MAIN_01" }
            com.example.infusion_pos.sync.FirestoreSyncManager.deleteRecipeBOMFromCloud(cloudDocId, storeId)
            com.example.infusion_pos.sync.FirestoreSyncManager.deleteRecipeBOMByMatchFromCloud(
                docId = cloudDocId,
                productId = pId,
                productName = pName,
                inventoryId = iId,
                inventoryName = iName,
                variantType = vType,
                storeId = storeId
            )
        }
    }

    fun deleteRecipeBOMForProduct(productId: Int) {
        var productName = ""
        val pCursor = readableDatabase.rawQuery("SELECT name FROM products WHERE id = ?", arrayOf(productId.toString()))
        pCursor.use {
            if (it.moveToFirst()) productName = it.getString(0) ?: ""
        }

        val cursor = readableDatabase.rawQuery("SELECT id, COALESCE(cloud_id, '') FROM recipe_bom WHERE product_id = ?", arrayOf(productId.toString()))
        val docIdsToDelete = mutableListOf<String>()
        cursor.use {
            while (it.moveToNext()) {
                val localId = it.getInt(0)
                val cId = it.getString(1)
                docIdsToDelete.add(cId.ifBlank { "BOM_$localId" })
            }
        }

        writableDatabase.execSQL("DELETE FROM recipe_bom WHERE product_id = ?", arrayOf<Any>(productId))

        if (prefsManager.isCloudSyncEnabled()) {
            val storeId = prefsManager.getStoreId().ifBlank { "STORE_MAIN_01" }
            for (docId in docIdsToDelete) {
                com.example.infusion_pos.sync.FirestoreSyncManager.deleteRecipeBOMFromCloud(docId, storeId)
            }
            com.example.infusion_pos.sync.FirestoreSyncManager.deleteRecipeBOMForProductFromCloud(
                productId = productId,
                productName = productName,
                storeId = storeId
            )
        }
    }

    fun importRecipeBOMFromExcel(inputStream: java.io.InputStream): BomImportResult {
        var imported = 0
        var updated = 0
        var skipped = 0
        val errors = mutableListOf<String>()

        try {
            Thread.currentThread().contextClassLoader = XSSFWorkbook::class.java.classLoader
            val workbook = XSSFWorkbook(inputStream)
            val sheet = workbook.getSheetAt(0) ?: return BomImportResult(0, 0, 0, listOf("Excel sheet is empty."))

            val allProducts = getAllProducts()
            val allMaterials = getRawMaterials()

            val productMap = allProducts.associateBy { it.name.trim().lowercase(Locale.US) }
            val materialMap = allMaterials.associateBy { it.name.trim().lowercase(Locale.US) }

            for (rowIndex in 0..sheet.lastRowNum) {
                val row = sheet.getRow(rowIndex) ?: continue

                val pNameCell = row.getCell(0) ?: continue
                val rawPName = pNameCell.toString().trim()

                if (rawPName.equals("Product", ignoreCase = true) || rawPName.equals("Product Name", ignoreCase = true) || rawPName.isBlank()) {
                    continue
                }

                val iNameCell = row.getCell(1) ?: continue
                val rawIName = iNameCell.toString().trim()
                if (rawIName.equals("Ingredient", ignoreCase = true) || rawIName.equals("Material", ignoreCase = true) || rawIName.equals("Ingredient / Material", ignoreCase = true) || rawIName.isBlank()) {
                    continue
                }

                val qtyCell = row.getCell(2)
                val qtyVal = when {
                    qtyCell == null -> 0.0
                    qtyCell.cellType == org.apache.poi.ss.usermodel.CellType.NUMERIC -> qtyCell.numericCellValue
                    else -> qtyCell.toString().trim().toDoubleOrNull() ?: 0.0
                }

                if (qtyVal <= 0.0) {
                    skipped++
                    errors.add("Row ${rowIndex + 1}: Invalid quantity ($qtyVal) for '$rawPName' + '$rawIName'.")
                    continue
                }

                val variantCell = row.getCell(3)
                val rawVariant = variantCell?.toString()?.trim() ?: "All"
                val normalizedVariant = when {
                    rawVariant.equals("Hot", ignoreCase = true) || rawVariant.equals("Hot Only", ignoreCase = true) -> "Hot"
                    rawVariant.equals("Iced", ignoreCase = true) || rawVariant.equals("Iced Only", ignoreCase = true) -> "Iced"
                    else -> "All"
                }

                val matchedProduct = productMap[rawPName.lowercase(Locale.US)]
                if (matchedProduct == null) {
                    skipped++
                    errors.add("Row ${rowIndex + 1}: Product '$rawPName' not found in menu.")
                    continue
                }

                val matchedMaterial = materialMap[rawIName.lowercase(Locale.US)]
                if (matchedMaterial == null) {
                    skipped++
                    errors.add("Row ${rowIndex + 1}: Inventory material '$rawIName' not found.")
                    continue
                }

                val existingCursor = readableDatabase.rawQuery(
                    "SELECT id FROM recipe_bom WHERE product_id = ? AND inventory_id = ? AND variant_type = ?",
                    arrayOf(matchedProduct.id.toString(), matchedMaterial.id.toString(), normalizedVariant)
                )

                var existingId = -1
                existingCursor.use {
                    if (it.moveToFirst()) existingId = it.getInt(0)
                }

                if (existingId > 0) {
                    updateRecipeBOM(existingId, qtyVal, normalizedVariant)
                    updated++
                } else {
                    addRecipeBOM(matchedProduct.id, matchedMaterial.id, qtyVal, normalizedVariant)
                    imported++
                }
            }

            workbook.close()
        } catch (e: Exception) {
            e.printStackTrace()
            errors.add("Error parsing Excel file: ${e.localizedMessage}")
        }

        return BomImportResult(imported, updated, skipped, errors)
    }

    fun exportSampleRecipeBOMExcelTemplate(outputStream: OutputStream): Pair<Int, Int> {
        var bomRowCount = 0
        var unconfiguredProductCount = 0

        try {
            Thread.currentThread().contextClassLoader = XSSFWorkbook::class.java.classLoader
            val workbook = XSSFWorkbook()
            val sheet = workbook.createSheet("Recipe BOM Template")

            val headerFont = workbook.createFont().apply {
                bold = true
                fontHeightInPoints = 11.toShort()
            }
            val headerStyle = workbook.createCellStyle().apply {
                setFont(headerFont)
            }

            val headerRow = sheet.createRow(0)
            val headers = listOf("Product Name", "Ingredient / Material", "Required Quantity", "Variant Type (All/Hot/Iced)")
            for ((idx, h) in headers.withIndex()) {
                val cell = headerRow.createCell(idx)
                cell.setCellValue(h)
                cell.cellStyle = headerStyle
            }

            val allProducts = getAllProducts().sortedWith(compareBy({ it.category }, { it.name }))
            val allBomItems = getRecipeBOM()

            var currentRowIdx = 1

            if (allProducts.isEmpty() && allBomItems.isEmpty()) {
                val sampleData = listOf(
                    listOf("Latte", "Coffee Beans", "18.0", "Hot"),
                    listOf("Latte", "Full Cream Milk", "200.0", "Hot"),
                    listOf("Latte", "Paper Cups", "1.0", "All")
                )
                for (rowValues in sampleData) {
                    val row = sheet.createRow(currentRowIdx++)
                    for ((cIdx, value) in rowValues.withIndex()) {
                        val cell = row.createCell(cIdx)
                        if (cIdx == 2) {
                            cell.setCellValue(value.toDoubleOrNull() ?: 0.0)
                        } else {
                            cell.setCellValue(value)
                        }
                    }
                    bomRowCount++
                }
            } else {
                for (prod in allProducts) {
                    val prodBoms = allBomItems.filter { it.productId == prod.id }
                    if (prodBoms.isNotEmpty()) {
                        for (bom in prodBoms) {
                            val row = sheet.createRow(currentRowIdx++)
                            row.createCell(0).setCellValue(prod.name)
                            row.createCell(1).setCellValue(bom.inventoryName)
                            row.createCell(2).setCellValue(bom.requiredQty)
                            val variantText = when {
                                bom.variantType.equals("Hot", ignoreCase = true) -> "Hot"
                                bom.variantType.equals("Iced", ignoreCase = true) -> "Iced"
                                else -> "All"
                            }
                            row.createCell(3).setCellValue(variantText)
                            bomRowCount++
                        }
                    } else {
                        val row = sheet.createRow(currentRowIdx++)
                        row.createCell(0).setCellValue(prod.name)
                        row.createCell(1).setCellValue("")
                        row.createCell(2).setCellValue(0.0)
                        val defaultVariant = when {
                            prod.hotPrice > 0.0 && prod.icedPrice == 0.0 -> "Hot"
                            prod.icedPrice > 0.0 && prod.hotPrice == 0.0 -> "Iced"
                            else -> "All"
                        }
                        row.createCell(3).setCellValue(defaultVariant)
                        unconfiguredProductCount++
                    }
                }
            }

            sheet.setColumnWidth(0, 28 * 256)
            sheet.setColumnWidth(1, 28 * 256)
            sheet.setColumnWidth(2, 20 * 256)
            sheet.setColumnWidth(3, 25 * 256)
            sheet.createFreezePane(0, 1)

            workbook.write(outputStream)
            workbook.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return Pair(bomRowCount, unconfiguredProductCount)
    }

    fun deductInventoryForSale(rawCart: String) {
        val parts = rawCart.split(",")
        writableDatabase.transaction {
            for (part in parts) {
                val sub = part.split(":")
                if (sub.size >= 2) {
                    val pId = sub[0].toIntOrNull() ?: 0
                    val qty = sub[1].toIntOrNull() ?: 1
                    val soldVariant = if (sub.size >= 3) sub[2] else "All"
                    if (pId > 0) {
                        val cursor = rawQuery("SELECT inventory_id, required_qty, COALESCE(variant_type, 'All') FROM recipe_bom WHERE product_id = ?", arrayOf(pId.toString()))
                        cursor.use {
                            while (it.moveToNext()) {
                                val invId = it.getInt(0)
                                val reqQty = it.getDouble(1)
                                val bomVariant = it.getString(2) ?: "All"

                                val isVariantMatch = bomVariant == "All" ||
                                        bomVariant.equals(soldVariant, ignoreCase = true) ||
                                        (soldVariant.contains("Hot", ignoreCase = true) && bomVariant.contains("Hot", ignoreCase = true)) ||
                                        (soldVariant.contains("Iced", ignoreCase = true) && bomVariant.contains("Iced", ignoreCase = true))

                                if (isVariantMatch) {
                                    val totalDeduction = reqQty * qty
                                    execSQL("UPDATE inventory_materials SET stock = MAX(0.0, stock - ?) WHERE id = ?", arrayOf<Any>(totalDeduction, invId))
                                }
                            }
                        }
                    }
                }
            }
        }
        if (prefsManager.isCloudSyncEnabled()) {
            val storeId = prefsManager.getStoreId().ifBlank { "STORE_MAIN_01" }
            val materials = getRawMaterials()
            for (mat in materials) {
                val dto = com.example.infusion_pos.sync.FirestoreInventoryItem(id = mat.id, docId = "INV_${mat.id}", name = mat.name, stock = mat.stock, unit = mat.unit, minStockAlert = mat.minStockAlert, sku = mat.sku, category = mat.category, unitCost = mat.unitCost, storeId = storeId)
                com.example.infusion_pos.sync.FirestoreSyncManager.saveInventoryItemToCloud(dto, storeId)
            }
        }
    }

    fun getPendingOrders(): List<PendingOrder> {
        val list = mutableListOf<PendingOrder>()
        val db = readableDatabase
        ensureColumnsExist(db)
        val cursor = db.rawQuery("SELECT id, customer_name, cart_data, raw_cart, total, timestamp, COALESCE(cashier_name, 'Admin') FROM pending_orders ORDER BY id DESC", null)
        cursor.use {
            while (it.moveToNext()) {
                list.add(PendingOrder(it.getInt(0), it.getString(1), it.getString(2), it.getString(3), it.getDouble(4), it.getString(5), it.getString(6) ?: "Admin"))
            }
        }
        return list
    }

    fun savePendingOrder(
        customerName: String,
        cartData: String,
        rawCart: String,
        total: Double,
        cashierName: String = "Admin",
        existingId: Int? = null
    ) {
        val currentFormattedTimestamp = SimpleDateFormat("yyyy-MM-dd hh:mm a", Locale.US).format(Date())
        val db = writableDatabase

        val pendingId: Int
        if (existingId != null && existingId > 0) {
            pendingId = existingId
            db.execSQL(
                "UPDATE pending_orders SET customer_name = ?, cart_data = ?, raw_cart = ?, total = ?, timestamp = ?, cashier_name = ? WHERE id = ?",
                arrayOf<Any>(customerName, cartData, rawCart, total, currentFormattedTimestamp, cashierName, existingId)
            )
        } else {
            db.execSQL(
                "INSERT INTO pending_orders (customer_name, cart_data, raw_cart, total, timestamp, cashier_name) VALUES (?, ?, ?, ?, ?, ?)",
                arrayOf<Any>(customerName, cartData, rawCart, total, currentFormattedTimestamp, cashierName)
            )
            var insertedId = 0
            val cursor = db.rawQuery("SELECT last_insert_rowid()", null)
            cursor.use {
                if (it.moveToFirst()) insertedId = it.getInt(0)
            }
            pendingId = if (insertedId > 0) insertedId else System.currentTimeMillis().toInt()
        }

        val storeId = prefsManager.getStoreId().ifBlank { "STORE_MAIN_01" }
        val currentDeviceId = prefsManager.getDeviceId()
        val stationName = prefsManager.getStationName()

        val dto = com.example.infusion_pos.sync.FirestorePendingOrder(
            id = pendingId,
            docId = "PENDING_$pendingId",
            customerName = customerName,
            cartData = cartData,
            rawCart = rawCart,
            total = total,
            timestamp = currentFormattedTimestamp,
            storeId = storeId,
            cashierName = cashierName,
            createdByDeviceId = currentDeviceId,
            stationName = stationName
        )

        if (prefsManager.isCloudSyncEnabled()) {
            com.example.infusion_pos.sync.FirestoreSyncManager.savePendingOrderToCloud(dto, storeId)
        }

        if (prefsManager.isUdpBroadcastEnabled()) {
            com.example.infusion_pos.sync.OrderBroadcastManager.sendOrderBroadcast(context, dto, currentDeviceId, stationName)
        }

        try {
            kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO).launch {
                com.example.infusion_pos.widget.PendingOrdersWidget().updateAll(context)
            }
        } catch (_: Exception) {}
    }

    fun deletePendingOrder(id: Int) {
        writableDatabase.execSQL("DELETE FROM pending_orders WHERE id = ?", arrayOf<Any>(id))
        if (prefsManager.isCloudSyncEnabled()) {
            val storeId = prefsManager.getStoreId().ifBlank { "STORE_MAIN_01" }
            com.example.infusion_pos.sync.FirestoreSyncManager.deletePendingOrderFromCloud("PENDING_$id", storeId)
        }
        try {
            kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO).launch {
                com.example.infusion_pos.widget.PendingOrdersWidget().updateAll(context)
            }
        } catch (_: Exception) {}
    }

    fun addOrderHistory(context: Context, customerName: String, itemsSummary: String, rawCart: String, total: Double, paymentMethod: String, cashierName: String = "Admin") {
        val currentFormattedTimestamp = SimpleDateFormat("yyyy-MM-dd hh:mm a", Locale.US).format(Date())
        val timestampMs = System.currentTimeMillis()
        val saleUuid = "SALE-${java.util.UUID.randomUUID().toString().take(8).uppercase(Locale.US)}"

        val feeResult = PaymentFeeCalculator.calculateFee(total, paymentMethod)

        val db = writableDatabase
        var insertedId = 0
        db.transaction {
            execSQL(
                "INSERT INTO order_history (customer_name, items_summary, total, payment_method, timestamp, cashier_name, is_synced, cloud_id, gross_amount, fee_percentage, fee_amount, net_amount) VALUES (?, ?, ?, ?, ?, ?, 0, ?, ?, ?, ?, ?)",
                arrayOf<Any>(customerName, itemsSummary, feeResult.grossAmount, paymentMethod, currentFormattedTimestamp, cashierName, saleUuid, feeResult.grossAmount, feeResult.feePercentage, feeResult.feeAmount, feeResult.netAmount)
            )
            val cursor = rawQuery("SELECT last_insert_rowid()", null)
            cursor.use {
                if (it.moveToFirst()) insertedId = it.getInt(0)
            }
        }

        deductInventoryForSale(rawCart)
        checkAndTriggerLowStockNotifications(context)

        // Automatically sync completed sale to Firebase Firestore in real-time
        try {
            val prefs = AppPreferencesManager(context)
            val storeId = prefs.getStoreId().ifBlank { "STORE_MAIN_01" }
            val terminalId = prefs.getTerminalId().ifBlank { "TERMINAL_01" }

            val orderDto = com.example.infusion_pos.sync.FirestoreOrder(
                id = saleUuid,
                customerName = customerName,
                itemsSummary = itemsSummary,
                totalAmount = feeResult.grossAmount,
                paymentMethod = paymentMethod,
                cashierName = cashierName,
                timestamp = timestampMs,
                dateFormatted = currentFormattedTimestamp,
                isVoided = false,
                storeId = storeId,
                terminalId = terminalId,
                grossAmount = feeResult.grossAmount,
                feePercentage = feeResult.feePercentage,
                feeAmount = feeResult.feeAmount,
                netAmount = feeResult.netAmount
            )

            com.example.infusion_pos.sync.FirestoreSyncManager.saveOrderToCloud(orderDto, storeId)
            if (insertedId > 0) {
                db.execSQL("UPDATE order_history SET is_synced = 1 WHERE id = ?", arrayOf<Any>(insertedId))
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        // Schedule WorkManager sync for offline retry queue
        com.example.infusion_pos.sync.SyncScheduler.scheduleImmediateSync(context)

        // Trigger real-time Home Screen AppWidget update
        try {
            kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO).launch {
                com.example.infusion_pos.widget.SalesSummaryWidget().updateAll(context)
            }
        } catch (_: Exception) {}
    }

    fun syncAllOrderHistoryToFirebase(context: Context, onComplete: (Int) -> Unit = {}) {
        try {
            val prefs = AppPreferencesManager(context)
            val storeId = prefs.getStoreId().ifBlank { "STORE_MAIN_01" }
            val terminalId = prefs.getTerminalId().ifBlank { "TERMINAL_01" }

            val orders = getOrderHistory()
            if (orders.isEmpty()) {
                onComplete(0)
                return
            }

            val firestore = com.google.firebase.firestore.FirebaseFirestore.getInstance()
            var processedCount = 0
            val dateFormat = SimpleDateFormat("yyyy-MM-dd hh:mm a", Locale.US)

            for (order in orders) {
                val saleId = order.cloudId.ifBlank { "SALE_${order.id}" }
                val parsedTs = try {
                    if (order.timestamp.isNotBlank()) dateFormat.parse(order.timestamp)?.time ?: System.currentTimeMillis()
                    else System.currentTimeMillis()
                } catch (_: Exception) {
                    System.currentTimeMillis()
                }

                val saleData = hashMapOf(
                    "id" to saleId,
                    "customerName" to order.customerName,
                    "itemsSummary" to order.itemsSummary,
                    "totalAmount" to order.grossAmount,
                    "paymentMethod" to order.paymentMethod,
                    "cashierName" to order.cashierName,
                    "timestamp" to parsedTs,
                    "dateFormatted" to order.timestamp,
                    "isVoided" to order.isVoided,
                    "storeId" to storeId,
                    "terminalId" to terminalId,
                    "grossAmount" to order.grossAmount,
                    "feePercentage" to order.feePercentage,
                    "feeAmount" to order.feeAmount,
                    "netAmount" to order.netAmount
                )

                firestore.collection("stores")
                    .document(storeId)
                    .collection("transactions")
                    .document(saleId)
                    .set(saleData)
                    .addOnCompleteListener {
                        processedCount++
                        try {
                            writableDatabase.execSQL("UPDATE order_history SET is_synced = 1 WHERE id = ?", arrayOf<Any>(order.id))
                        } catch (_: Exception) {}
                        if (processedCount >= orders.size) {
                            onComplete(orders.size)
                        }
                    }
            }
        } catch (e: Exception) {
            e.printStackTrace()
            onComplete(0)
        }
    }

    fun syncUnsyncedOrdersToCloud(context: Context, onComplete: (Int) -> Unit = {}) {
        try {
            val prefs = AppPreferencesManager(context)
            val storeId = prefs.getStoreId().ifBlank { "STORE_MAIN_01" }
            val terminalId = prefs.getTerminalId().ifBlank { "TERMINAL_01" }

            val unsyncedOrders = mutableListOf<OrderHistoryItem>()
            val db = readableDatabase
            val cursor = db.rawQuery(
                "SELECT id, customer_name, items_summary, total, payment_method, COALESCE(timestamp, CURRENT_TIMESTAMP), COALESCE(is_voided, 0), COALESCE(cashier_name, 'Admin'), COALESCE(is_synced, 0), COALESCE(cloud_id, ''), COALESCE(gross_amount, total), COALESCE(fee_percentage, 0.0), COALESCE(fee_amount, 0.0), COALESCE(net_amount, total) FROM order_history WHERE is_synced = 0 ORDER BY id ASC",
                null
            )
            cursor.use {
                while (it.moveToNext()) {
                    val rawTs = it.getString(5) ?: ""
                    val isVoid = it.getInt(6) == 1
                    val cashier = it.getString(7) ?: "Admin"
                    val isSynced = it.getInt(8) == 1
                    val cloudId = it.getString(9) ?: ""
                    val payMethod = it.getString(4) ?: "Cash"
                    val gross = if (it.getDouble(10) > 0) it.getDouble(10) else it.getDouble(3)
                    val feeCalc = PaymentFeeCalculator.calculateFee(gross, payMethod)
                    val feePct = if (it.getDouble(11) > 0) it.getDouble(11) else feeCalc.feePercentage
                    val feeAmt = if (it.getDouble(12) > 0) it.getDouble(12) else feeCalc.feeAmount
                    val net = (gross - feeAmt).coerceAtLeast(0.0)
                    unsyncedOrders.add(OrderHistoryItem(it.getInt(0), it.getString(1), it.getString(2), it.getDouble(3), payMethod, rawTs, isVoid, cashier, isSynced, cloudId, gross, feePct, feeAmt, net))
                }
            }

            if (unsyncedOrders.isEmpty()) {
                onComplete(0)
                return
            }

            val firestore = com.google.firebase.firestore.FirebaseFirestore.getInstance()
            var processedCount = 0
            val dateFormat = SimpleDateFormat("yyyy-MM-dd hh:mm a", Locale.US)

            for (order in unsyncedOrders) {
                val saleId = if (order.cloudId.isNotBlank()) order.cloudId else "SALE_${order.id}"
                val parsedTs = try {
                    if (order.timestamp.isNotBlank()) dateFormat.parse(order.timestamp)?.time ?: System.currentTimeMillis()
                    else System.currentTimeMillis()
                } catch (_: Exception) {
                    System.currentTimeMillis()
                }

                val saleData = hashMapOf(
                    "id" to saleId,
                    "customerName" to order.customerName,
                    "itemsSummary" to order.itemsSummary,
                    "totalAmount" to order.grossAmount,
                    "paymentMethod" to order.paymentMethod,
                    "cashierName" to order.cashierName,
                    "timestamp" to parsedTs,
                    "dateFormatted" to order.timestamp,
                    "isVoided" to order.isVoided,
                    "storeId" to storeId,
                    "terminalId" to terminalId,
                    "grossAmount" to order.grossAmount,
                    "feePercentage" to order.feePercentage,
                    "feeAmount" to order.feeAmount,
                    "netAmount" to order.netAmount
                )

                firestore.collection("stores")
                    .document(storeId)
                    .collection("transactions")
                    .document(saleId)
                    .set(saleData)
                    .addOnCompleteListener {
                        processedCount++
                        try {
                            writableDatabase.execSQL("UPDATE order_history SET is_synced = 1 WHERE id = ?", arrayOf<Any>(order.id))
                        } catch (_: Exception) {}
                        if (processedCount >= unsyncedOrders.size) {
                            onComplete(unsyncedOrders.size)
                        }
                    }
            }
        } catch (e: Exception) {
            e.printStackTrace()
            onComplete(0)
        }
    }

    fun userExists(username: String): Boolean {
        return try {
            val cursor = readableDatabase.rawQuery("SELECT id FROM users WHERE LOWER(username) = LOWER(?)", arrayOf(username.trim()))
            cursor.use { it.moveToFirst() }
        } catch (_: Exception) {
            false
        }
    }

    fun syncProductsFromCloud(cloudProducts: List<com.example.infusion_pos.sync.FirestoreProduct>) {
        if (cloudProducts.isEmpty()) return
        try {
            // Deduplicate incoming cloud list by normalized product name
            val dedupedByName = linkedMapOf<String, com.example.infusion_pos.sync.FirestoreProduct>()
            for (rawCp in cloudProducts) {
                var targetName = rawCp.name.trim()
                if (targetName.isBlank() || targetName.startsWith("PROD_") || targetName.startsWith("CAT_")) continue
                var targetCategory = rawCp.category
                if (targetName.contains("قهوة") || targetName.contains("تركي") || targetName == "قهوة تركي") {
                    targetName = "Turkish Coffee"
                    if (targetCategory == "Non-Coffee" || targetCategory.isBlank()) {
                        targetCategory = "Classic Coffee"
                    }
                }
                val normalized = rawCp.copy(name = targetName, category = targetCategory)
                val key = targetName.lowercase(Locale.US)
                val existing = dedupedByName[key]
                if (existing == null) {
                    dedupedByName[key] = normalized
                } else {
                    val isCanonical = normalized.docId == "PROD_${normalized.id}"
                    val existingCanonical = existing.docId == "PROD_${existing.id}"
                    val replace = when {
                        normalized.updatedAt != existing.updatedAt -> normalized.updatedAt > existing.updatedAt
                        isCanonical && !existingCanonical -> true
                        !isCanonical && existingCanonical -> false
                        else -> normalized.id < existing.id
                    }
                    if (replace) dedupedByName[key] = normalized
                }
            }
            if (dedupedByName.isEmpty()) return

            writableDatabase.transaction {
                deduplicateLocalProducts(this)
                val validLocalIds = mutableSetOf<Int>()
                for (cp in dedupedByName.values) {
                    try {
                        var existingId = -1
                        val nameCursor = rawQuery(
                            "SELECT id FROM products WHERE LOWER(TRIM(name)) = LOWER(?) ORDER BY COALESCE(is_deleted, 0) ASC, id ASC LIMIT 1",
                            arrayOf(cp.name)
                        )
                        nameCursor.use { if (it.moveToFirst()) existingId = it.getInt(0) }

                        if (existingId <= 0 && cp.id > 0) {
                            val idCursor = rawQuery("SELECT id FROM products WHERE id = ?", arrayOf(cp.id.toString()))
                            idCursor.use { if (it.moveToFirst()) existingId = it.getInt(0) }
                        }

                        if (existingId > 0) {
                            execSQL(
                                "UPDATE products SET name = ?, hot_price = ?, iced_price = ?, category = ?, is_deleted = 0, deleted_at = NULL WHERE id = ?",
                                arrayOf<Any>(cp.name, cp.hotPrice, cp.icedPrice, cp.category, existingId)
                            )
                            validLocalIds.add(existingId)
                        } else {
                            execSQL(
                                "INSERT OR IGNORE INTO products (id, name, hot_price, iced_price, category, is_deleted) VALUES (?, ?, ?, ?, ?, 0)",
                                arrayOf<Any>(cp.id, cp.name, cp.hotPrice, cp.icedPrice, cp.category)
                            )
                            val lastIdCursor = rawQuery("SELECT last_insert_rowid()", null)
                            lastIdCursor.use {
                                if (it.moveToFirst()) {
                                    val insertedId = it.getInt(0)
                                    if (insertedId > 0) validLocalIds.add(insertedId)
                                }
                            }
                            if (cp.id > 0) validLocalIds.add(cp.id)
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }

                if (validLocalIds.isNotEmpty()) {
                    val placeholders = validLocalIds.joinToString(",") { "?" }
                    val args = validLocalIds.map { it.toString() }.toTypedArray()
                    execSQL("UPDATE products SET is_deleted = 1, deleted_at = CURRENT_TIMESTAMP WHERE id NOT IN ($placeholders)", args)
                }
                deduplicateLocalProducts(this)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun syncCategoriesFromCloud(cloudCategories: List<com.example.infusion_pos.sync.FirestoreCategory>) {
        if (cloudCategories.isEmpty()) return
        try {
            writableDatabase.transaction {
                val validLocalIds = mutableSetOf<Int>()
                for (cc in cloudCategories) {
                    if (cc.name.isBlank() || cc.name.startsWith("CAT_") || cc.name.startsWith("PROD_")) continue
                    try {
                        var existingId = -1
                        var existingName = ""
                        if (cc.id > 0) {
                            val idCursor = rawQuery("SELECT id, name FROM categories WHERE id = ?", arrayOf(cc.id.toString()))
                            idCursor.use {
                                if (it.moveToFirst()) {
                                    existingId = it.getInt(0)
                                    existingName = it.getString(1) ?: ""
                                }
                            }
                        }
                        if (existingId <= 0) {
                            val nameCursor = rawQuery("SELECT id, name FROM categories WHERE name = ?", arrayOf(cc.name))
                            nameCursor.use {
                                if (it.moveToFirst()) {
                                    existingId = it.getInt(0)
                                    existingName = it.getString(1) ?: ""
                                }
                            }
                        }

                        if (existingId > 0) {
                            if (existingName.isNotBlank() && existingName != cc.name) {
                                execSQL("UPDATE products SET category = ? WHERE category = ?", arrayOf<Any>(cc.name, existingName))
                            }
                            execSQL("UPDATE categories SET name = ?, sort_order = ?, is_deleted = 0 WHERE id = ?", arrayOf<Any>(cc.name, cc.sortOrder, existingId))
                            validLocalIds.add(existingId)
                        } else {
                            execSQL("INSERT OR IGNORE INTO categories (id, name, sort_order, is_deleted) VALUES (?, ?, ?, 0)", arrayOf<Any>(cc.id, cc.name, cc.sortOrder))
                            val lastIdCursor = rawQuery("SELECT last_insert_rowid()", null)
                            lastIdCursor.use {
                                if (it.moveToFirst()) validLocalIds.add(it.getInt(0))
                            }
                            if (cc.id > 0) validLocalIds.add(cc.id)
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }

                if (validLocalIds.isNotEmpty()) {
                    val placeholders = validLocalIds.joinToString(",") { "?" }
                    val args = validLocalIds.map { it.toString() }.toTypedArray()
                    val cursor = rawQuery("SELECT name FROM categories WHERE id NOT IN ($placeholders) AND (is_deleted = 0 OR is_deleted IS NULL)", args)
                    val deletedCatNames = mutableListOf<String>()
                    cursor.use {
                        while (it.moveToNext()) {
                            val catName = it.getString(0)
                            if (catName != null) deletedCatNames.add(catName)
                        }
                    }
                    for (delName in deletedCatNames) {
                        execSQL("UPDATE products SET category = 'Uncategorized' WHERE category = ?", arrayOf<Any>(delName))
                    }
                    execSQL("UPDATE categories SET is_deleted = 1, deleted_at = CURRENT_TIMESTAMP WHERE id NOT IN ($placeholders)", args)
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun syncInventoryFromCloud(cloudInventory: List<com.example.infusion_pos.sync.FirestoreInventoryItem>) {
        if (cloudInventory.isEmpty()) return
        try {
            writableDatabase.transaction {
                val validLocalIds = mutableSetOf<Int>()
                for (ci in cloudInventory) {
                    if (ci.name.isBlank()) continue
                    try {
                        var existingId = -1

                        if (ci.id > 0) {
                            val idCursor = rawQuery("SELECT id FROM inventory_materials WHERE id = ?", arrayOf(ci.id.toString()))
                            idCursor.use {
                                if (it.moveToFirst()) existingId = it.getInt(0)
                            }
                        }

                        if (existingId <= 0) {
                            val nameCursor = rawQuery("SELECT id FROM inventory_materials WHERE name = ?", arrayOf(ci.name))
                            nameCursor.use {
                                if (it.moveToFirst()) existingId = it.getInt(0)
                            }
                        }

                        if (existingId > 0) {
                            execSQL(
                                "UPDATE inventory_materials SET name = ?, stock = ?, unit = ?, min_stock_alert = ?, sku = ?, category = ?, unit_cost = ? WHERE id = ?",
                                arrayOf<Any>(ci.name, ci.stock, ci.unit, ci.minStockAlert, ci.sku, ci.category, ci.unitCost, existingId)
                            )
                            validLocalIds.add(existingId)
                        } else {
                            execSQL(
                                "INSERT OR IGNORE INTO inventory_materials (id, name, stock, unit, min_stock_alert, sku, category, unit_cost) VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
                                arrayOf<Any>(ci.id, ci.name, ci.stock, ci.unit, ci.minStockAlert, ci.sku, ci.category, ci.unitCost)
                            )
                            val lastIdCursor = rawQuery("SELECT last_insert_rowid()", null)
                            lastIdCursor.use {
                                if (it.moveToFirst()) validLocalIds.add(it.getInt(0))
                            }
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun syncOrdersFromCloud(cloudOrders: List<com.example.infusion_pos.sync.FirestoreOrder>) {
        if (cloudOrders.isEmpty()) return
        try {
            writableDatabase.transaction {
                for (co in cloudOrders) {
                    try {
                        val tsFormatted = if (co.dateFormatted.isNotBlank()) co.dateFormatted else SimpleDateFormat("yyyy-MM-dd hh:mm a", Locale.US).format(Date(co.timestamp))
                        val cleanDateYmd = try {
                            val d = SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(tsFormatted.take(10))
                            if (d != null) SimpleDateFormat("yyyy-MM-dd", Locale.US).format(d) else tsFormatted.take(10)
                        } catch (_: Exception) {
                            tsFormatted.take(10)
                        }
                        val cleanDateMdy = try {
                            val d = Date(co.timestamp)
                            SimpleDateFormat("MM/dd/yyyy", Locale.US).format(d)
                        } catch (_: Exception) { "" }

                        val baseCustName = co.customerName.substringBefore("[").trim()
                        val targetTotal = if (co.grossAmount > 0) co.grossAmount else co.totalAmount

                        val matchedLocalIds = mutableSetOf<Int>()

                        // 1. Match by cloud_id
                        if (co.id.isNotBlank()) {
                            val idCursor = rawQuery("SELECT id FROM order_history WHERE cloud_id = ? AND cloud_id != ''", arrayOf(co.id))
                            idCursor.use {
                                while (it.moveToNext()) matchedLocalIds.add(it.getInt(0))
                            }
                        }

                        // 2. Match by customer_name + date + total
                        if (matchedLocalIds.isEmpty() && baseCustName.isNotBlank()) {
                            val matchCursor = rawQuery(
                                "SELECT id FROM order_history WHERE (customer_name = ? OR customer_name LIKE ?) AND (timestamp LIKE ? OR ('' != ? AND timestamp LIKE ?)) AND ABS(total - ?) < 1.0",
                                arrayOf(co.customerName, "$baseCustName%", "%$cleanDateYmd%", cleanDateMdy, "%$cleanDateMdy%", targetTotal.toString())
                            )
                            matchCursor.use {
                                while (it.moveToNext()) matchedLocalIds.add(it.getInt(0))
                            }
                        }

                        // 3. Match numeric ID if cloud ID starts with SALE_
                        if (matchedLocalIds.isEmpty() && co.id.startsWith("SALE_")) {
                            val numId = co.id.removePrefix("SALE_").toIntOrNull()
                            if (numId != null && numId > 0) {
                                val idCursor = rawQuery("SELECT id FROM order_history WHERE id = ?", arrayOf(numId.toString()))
                                idCursor.use {
                                    while (it.moveToNext()) matchedLocalIds.add(it.getInt(0))
                                }
                            }
                        }

                        // 4. Fallback for voided orders: if co is voided, mark any matching local order for baseCustName as voided
                        if (co.isVoided && baseCustName.isNotBlank()) {
                            val voidMatchCursor = rawQuery(
                                "SELECT id FROM order_history WHERE (customer_name = ? OR customer_name LIKE ?) AND (timestamp LIKE ? OR ('' != ? AND timestamp LIKE ?))",
                                arrayOf(co.customerName, "$baseCustName%", "%$cleanDateYmd%", cleanDateMdy, "%$cleanDateMdy%")
                            )
                            voidMatchCursor.use {
                                while (it.moveToNext()) matchedLocalIds.add(it.getInt(0))
                            }
                        }

                        val isVoidInt = if (co.isVoided) 1 else 0
                        val cleanCashier = if (co.cashierName.isNotBlank()) co.cashierName.substringBefore("(").trim() else "Admin"
                        val displayCashier = if (co.terminalId.isNotBlank() && !cleanCashier.contains(co.terminalId)) {
                            "$cleanCashier (${co.terminalId})"
                        } else {
                            cleanCashier
                        }
                        val gross = if (co.grossAmount > 0) co.grossAmount else co.totalAmount
                        val feeCalc = PaymentFeeCalculator.calculateFee(gross, co.paymentMethod)
                        val feePct = if (co.feePercentage > 0) co.feePercentage else feeCalc.feePercentage
                        val feeAmt = if (co.feeAmount > 0) co.feeAmount else feeCalc.feeAmount
                        val net = if (co.netAmount > 0 && co.netAmount < gross) co.netAmount else feeCalc.netAmount

                        if (matchedLocalIds.isNotEmpty()) {
                            val placeholders = matchedLocalIds.joinToString(",") { "?" }
                            val args = (listOf(isVoidInt, displayCashier, co.id, gross, feePct, feeAmt, net) + matchedLocalIds).map { it.toString() }.toTypedArray()
                            execSQL(
                                "UPDATE order_history SET is_voided = ?, cashier_name = ?, is_synced = 1, cloud_id = ?, gross_amount = ?, fee_percentage = ?, fee_amount = ?, net_amount = ? WHERE id IN ($placeholders)",
                                args
                            )
                        } else {
                            execSQL(
                                "INSERT INTO order_history (customer_name, items_summary, total, payment_method, timestamp, is_voided, cashier_name, is_synced, cloud_id, gross_amount, fee_percentage, fee_amount, net_amount) VALUES (?, ?, ?, ?, ?, ?, ?, 1, ?, ?, ?, ?, ?)",
                                arrayOf<Any>(co.customerName, co.itemsSummary, gross, co.paymentMethod, tsFormatted, isVoidInt, displayCashier, co.id, gross, feePct, feeAmt, net)
                            )
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun syncPendingOrdersFromCloud(cloudPendingOrders: List<com.example.infusion_pos.sync.FirestorePendingOrder>) {
        try {
            writableDatabase.transaction {
                execSQL("DELETE FROM pending_orders")
                for (po in cloudPendingOrders) {
                    try {
                        val cashier = if (po.cashierName.isNotBlank()) po.cashierName else "Admin"
                        execSQL(
                            "INSERT OR REPLACE INTO pending_orders (id, customer_name, cart_data, raw_cart, total, timestamp, cashier_name) VALUES (?, ?, ?, ?, ?, ?, ?)",
                            arrayOf<Any>(po.id, po.customerName, po.cartData, po.rawCart, po.total, po.timestamp, cashier)
                        )
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun insertOrUpdatePendingOrder(po: com.example.infusion_pos.sync.FirestorePendingOrder) {
        try {
            val cashier = if (po.cashierName.isNotBlank()) po.cashierName else "Admin"
            writableDatabase.execSQL(
                "INSERT OR REPLACE INTO pending_orders (id, customer_name, cart_data, raw_cart, total, timestamp, cashier_name) VALUES (?, ?, ?, ?, ?, ?, ?)",
                arrayOf<Any>(po.id, po.customerName, po.cartData, po.rawCart, po.total, po.timestamp, cashier)
            )
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun syncRecipeBOMFromCloud(cloudRecipeBOM: List<com.example.infusion_pos.sync.FirestoreRecipeBOM>) {
        writableDatabase.transaction {
            val validLocalIds = mutableSetOf<Int>()
            for (bom in cloudRecipeBOM) {
                var resolvedProductId = bom.productId
                if (bom.productName.isNotBlank()) {
                    val pCursor = rawQuery("SELECT id FROM products WHERE name = ?", arrayOf(bom.productName))
                    pCursor.use { if (it.moveToFirst()) resolvedProductId = it.getInt(0) }
                }

                var resolvedInventoryId = bom.inventoryId
                if (bom.inventoryName.isNotBlank()) {
                    val iCursor = rawQuery("SELECT id FROM inventory_materials WHERE name = ?", arrayOf(bom.inventoryName))
                    iCursor.use { if (it.moveToFirst()) resolvedInventoryId = it.getInt(0) }
                }

                if (resolvedProductId > 0 && resolvedInventoryId > 0) {
                    val existingCursor = rawQuery(
                        "SELECT id FROM recipe_bom WHERE product_id = ? AND inventory_id = ? AND variant_type = ?",
                        arrayOf(resolvedProductId.toString(), resolvedInventoryId.toString(), bom.variantType)
                    )
                    var existingId = -1
                    existingCursor.use { if (it.moveToFirst()) existingId = it.getInt(0) }

                    if (existingId > 0) {
                        execSQL("UPDATE recipe_bom SET required_qty = ? WHERE id = ?", arrayOf<Any>(bom.requiredQty, existingId))
                        validLocalIds.add(existingId)
                    } else {
                        execSQL(
                            "INSERT INTO recipe_bom (product_id, inventory_id, required_qty, variant_type) VALUES (?, ?, ?, ?)",
                            arrayOf<Any>(resolvedProductId, resolvedInventoryId, bom.requiredQty, bom.variantType)
                        )
                        val lastIdCursor = rawQuery("SELECT last_insert_rowid()", null)
                        lastIdCursor.use {
                            if (it.moveToFirst()) validLocalIds.add(it.getInt(0))
                        }
                    }
                }
            }
            if (validLocalIds.isNotEmpty()) {
                val placeholders = validLocalIds.joinToString(",") { "?" }
                execSQL("DELETE FROM recipe_bom WHERE id NOT IN ($placeholders)", validLocalIds.map { it as Any }.toTypedArray())
            } else {
                execSQL("DELETE FROM recipe_bom")
            }
        }
    }

    fun syncUsersFromCloud(cloudUsers: List<com.example.infusion_pos.sync.FirestoreUser>) {
        try {
            writableDatabase.transaction {
                val validUsernames = mutableSetOf<String>()
                validUsernames.add("admin")

                for (cu in cloudUsers) {
                    if (cu.username.isBlank()) continue
                    val cleanUname = cu.username.trim()
                    validUsernames.add(cleanUname.lowercase(Locale.US))

                    try {
                        val cursor = rawQuery("SELECT id, password_hash, COALESCE(theme_accent, 'CLASSIC_DARK'), COALESCE(theme_mode, 'LIGHT') FROM users WHERE LOWER(username) = LOWER(?)", arrayOf(cleanUname))
                        var existingId = -1
                        var currentLocalHash = ""
                        var currentLocalAccent = "CLASSIC_DARK"
                        var currentLocalMode = "LIGHT"
                        cursor.use {
                            if (it.moveToFirst()) {
                                existingId = it.getInt(0)
                                currentLocalHash = it.getString(1) ?: ""
                                currentLocalAccent = it.getString(2) ?: "CLASSIC_DARK"
                                currentLocalMode = it.getString(3) ?: "LIGHT"
                            }
                        }

                        val hashToUse = if (cu.passwordHash.isNotBlank()) cu.passwordHash else currentLocalHash
                        val accentToUse = if (cu.themeAccent.isNotBlank()) cu.themeAccent else currentLocalAccent
                        val modeToUse = if (cu.themeMode.isNotBlank()) cu.themeMode else currentLocalMode

                        if (existingId > 0) {
                            if (hashToUse.isNotBlank()) {
                                execSQL(
                                    "UPDATE users SET username = ?, password_hash = ?, role = ?, full_name = ?, theme_accent = ?, theme_mode = ? WHERE id = ?",
                                    arrayOf<Any>(cleanUname, hashToUse, cu.role, cu.fullName, accentToUse, modeToUse, existingId)
                                )
                            } else {
                                execSQL(
                                    "UPDATE users SET username = ?, role = ?, full_name = ?, theme_accent = ?, theme_mode = ? WHERE id = ?",
                                    arrayOf<Any>(cleanUname, cu.role, cu.fullName, accentToUse, modeToUse, existingId)
                                )
                            }
                        } else {
                            val defaultHash = if (hashToUse.isNotBlank()) hashToUse else org.mindrot.jbcrypt.BCrypt.hashpw("1234", org.mindrot.jbcrypt.BCrypt.gensalt())
                            execSQL(
                                "INSERT OR IGNORE INTO users (username, password_hash, role, full_name, theme_accent, theme_mode) VALUES (?, ?, ?, ?, ?, ?)",
                                arrayOf<Any>(cleanUname, defaultHash, cu.role, cu.fullName, accentToUse, modeToUse)
                            )
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }

                val localCursor = rawQuery("SELECT username FROM users WHERE LOWER(username) != 'admin'", null)
                val localUsernames = mutableListOf<String>()
                localCursor.use {
                    while (it.moveToNext()) {
                        val uname = it.getString(0) ?: ""
                        if (uname.isNotBlank()) localUsernames.add(uname)
                    }
                }
                for (localUname in localUsernames) {
                    if (!validUsernames.contains(localUname.lowercase(Locale.US))) {
                        execSQL("DELETE FROM users WHERE LOWER(username) = LOWER(?)", arrayOf(localUname))
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun syncAllSetupToCloud(context: Context, onComplete: (Int) -> Unit = {}) {
        try {
            val storeId = prefsManager.getStoreId().ifBlank { "STORE_MAIN_01" }

            for (cat in getCategories()) {
                com.example.infusion_pos.sync.FirestoreSyncManager.saveCategoryToCloud(
                    com.example.infusion_pos.sync.FirestoreCategory(
                        id = cat.id, docId = "CAT_${cat.id}", name = cat.name, sortOrder = cat.sortOrder, storeId = storeId
                    ), storeId
                )
            }

            for (prod in getAllProducts()) {
                com.example.infusion_pos.sync.FirestoreSyncManager.saveProductToCloud(
                    com.example.infusion_pos.sync.FirestoreProduct(
                        id = prod.id, docId = "PROD_${prod.id}", name = prod.name, hotPrice = prod.hotPrice, icedPrice = prod.icedPrice, category = prod.category, storeId = storeId
                    ), storeId
                )
            }

            for (inv in getRawMaterials()) {
                com.example.infusion_pos.sync.FirestoreSyncManager.saveInventoryItemToCloud(
                    com.example.infusion_pos.sync.FirestoreInventoryItem(
                        id = inv.id, docId = "INV_${inv.id}", name = inv.name, stock = inv.stock, unit = inv.unit, minStockAlert = inv.minStockAlert, sku = inv.sku, category = inv.category, unitCost = inv.unitCost, storeId = storeId
                    ), storeId
                )
            }

            for (po in getPendingOrders()) {
                com.example.infusion_pos.sync.FirestoreSyncManager.savePendingOrderToCloud(
                    com.example.infusion_pos.sync.FirestorePendingOrder(
                        id = po.id, docId = "PENDING_${po.id}", customerName = po.customerName, cartData = po.cartData, rawCart = po.rawCart, total = po.total, timestamp = po.timestamp, storeId = storeId
                    ), storeId
                )
            }

            val bomCursor = readableDatabase.rawQuery("""
                SELECT r.id, r.product_id, p.name, r.inventory_id, i.name, r.required_qty, COALESCE(r.variant_type, 'All')
                FROM recipe_bom r
                JOIN products p ON r.product_id = p.id
                JOIN inventory_materials i ON r.inventory_id = i.id
            """, null)
            bomCursor.use {
                while (it.moveToNext()) {
                    val bomId = it.getInt(0)
                    val dto = com.example.infusion_pos.sync.FirestoreRecipeBOM(
                        id = bomId,
                        docId = "BOM_$bomId",
                        productId = it.getInt(1),
                        productName = it.getString(2) ?: "",
                        inventoryId = it.getInt(3),
                        inventoryName = it.getString(4) ?: "",
                        requiredQty = it.getDouble(5),
                        variantType = it.getString(6) ?: "All",
                        storeId = storeId
                    )
                    com.example.infusion_pos.sync.FirestoreSyncManager.saveRecipeBOMToCloud(dto, storeId)
                }
            }

            val userCursor = readableDatabase.rawQuery("SELECT id, username, password_hash, role, full_name, COALESCE(theme_accent, 'CLASSIC_DARK'), COALESCE(theme_mode, 'LIGHT') FROM users", null)
            userCursor.use {
                while (it.moveToNext()) {
                    val uId = it.getInt(0)
                    val uName = it.getString(1) ?: ""
                    val uHash = it.getString(2) ?: ""
                    val uRole = it.getString(3) ?: "Cashier"
                    val uFull = it.getString(4) ?: ""
                    val uAccent = it.getString(5) ?: "CLASSIC_DARK"
                    val uMode = it.getString(6) ?: "LIGHT"
                    val dto = com.example.infusion_pos.sync.FirestoreUser(
                        id = uId,
                        docId = "USER_${uName.lowercase(Locale.US)}",
                        username = uName,
                        passwordHash = uHash,
                        role = uRole,
                        fullName = uFull,
                        themeAccent = uAccent,
                        themeMode = uMode,
                        storeId = storeId
                    )
                    com.example.infusion_pos.sync.FirestoreSyncManager.saveUserToCloud(dto, storeId)
                }
            }

            syncAllOrderHistoryToFirebase(context, onComplete)
        } catch (e: Exception) {
            e.printStackTrace()
            onComplete(0)
        }
    }

    fun checkAndTriggerLowStockNotifications(context: Context) {
        try {
            val allMaterials = getRawMaterials()
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            manager?.let { mgr ->
                for (mat in allMaterials) {
                    mgr.cancel(mat.name.hashCode())
                }
            }

            val lowStockItems = allMaterials.filter { it.stock <= it.minStockAlert }
            sendLowStockNotification(context, lowStockItems)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun getOrderHistory(): List<OrderHistoryItem> {
        val list = mutableListOf<OrderHistoryItem>()
        try {
            val db = readableDatabase
            ensureColumnsExist(db)
            val cursor = db.rawQuery(
                "SELECT id, customer_name, items_summary, total, payment_method, COALESCE(timestamp, CURRENT_TIMESTAMP), COALESCE(is_voided, 0), COALESCE(cashier_name, 'Admin'), COALESCE(is_synced, 0), COALESCE(cloud_id, ''), COALESCE(gross_amount, total), COALESCE(fee_percentage, 0.0), COALESCE(fee_amount, 0.0), COALESCE(net_amount, total) FROM order_history WHERE (is_deleted = 0 OR is_deleted IS NULL) ORDER BY COALESCE(timestamp, CURRENT_TIMESTAMP) DESC, id DESC",
                null
            )
            cursor.use {
                while (it.moveToNext()) {
                    val id = it.getInt(0)
                    val custName = it.getString(1) ?: ""
                    val items = it.getString(2) ?: ""
                    val totalVal = it.getDouble(3)
                    val payMethod = it.getString(4) ?: "Cash"
                    val rawTs = it.getString(5) ?: ""
                    val isVoid = it.getInt(6) == 1
                    val cashier = it.getString(7) ?: "Admin"
                    val isSynced = it.getInt(8) == 1
                    val cloudId = it.getString(9) ?: ""
                    val gross = if (it.getDouble(10) > 0) it.getDouble(10) else totalVal
                    val feeCalc = PaymentFeeCalculator.calculateFee(gross, payMethod)
                    val feePct = if (it.getDouble(11) > 0) it.getDouble(11) else feeCalc.feePercentage
                    val feeAmt = if (it.getDouble(12) > 0) it.getDouble(12) else feeCalc.feeAmount
                    val net = (gross - feeAmt).coerceAtLeast(0.0)

                    list.add(
                        OrderHistoryItem(
                            id = id,
                            customerName = custName,
                            itemsSummary = items,
                            total = totalVal,
                            paymentMethod = payMethod,
                            timestamp = rawTs,
                            isVoided = isVoid,
                            cashierName = cashier,
                            isSynced = isSynced,
                            cloudId = cloudId,
                            grossAmount = gross,
                            feePercentage = feePct,
                            feeAmount = feeAmt,
                            netAmount = net
                        )
                    )
                }
            }
        } catch (_: Exception) {
            try {
                val db = readableDatabase
                val cursor = db.rawQuery("SELECT id, customer_name, items_summary, total, payment_method, COALESCE(timestamp, CURRENT_TIMESTAMP) FROM order_history ORDER BY id DESC", null)
                cursor.use {
                    while (it.moveToNext()) {
                        val totalVal = it.getDouble(3)
                        val payMethod = it.getString(4) ?: "Cash"
                        val feeResult = PaymentFeeCalculator.calculateFee(totalVal, payMethod)
                        list.add(
                            OrderHistoryItem(
                                id = it.getInt(0),
                                customerName = it.getString(1) ?: "",
                                itemsSummary = it.getString(2) ?: "",
                                total = totalVal,
                                paymentMethod = payMethod,
                                timestamp = it.getString(5) ?: "",
                                grossAmount = feeResult.grossAmount,
                                feePercentage = feeResult.feePercentage,
                                feeAmount = feeResult.feeAmount,
                                netAmount = feeResult.netAmount
                            )
                        )
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        return list.sortedWith(
            compareByDescending<OrderHistoryItem> { parseTimestampToMillis(it.timestamp) }
                .thenByDescending { it.id }
        )
    }

    fun clearOrderHistory() {
        writableDatabase.execSQL("UPDATE order_history SET is_deleted = 1, deleted_at = CURRENT_TIMESTAMP WHERE is_deleted = 0")
    }

    fun restoreProduct(id: Int) {
        writableDatabase.execSQL("UPDATE products SET is_deleted = 0, deleted_at = NULL WHERE id = ?", arrayOf<Any>(id))
        if (prefsManager.isCloudSyncEnabled()) {
            val storeId = prefsManager.getStoreId().ifBlank { "STORE_MAIN_01" }
            val prod = getAllProducts().find { it.id == id }
            if (prod != null) {
                val dto = com.example.infusion_pos.sync.FirestoreProduct(id = prod.id, docId = "PROD_${prod.id}", name = prod.name, hotPrice = prod.hotPrice, icedPrice = prod.icedPrice, category = prod.category, storeId = storeId)
                com.example.infusion_pos.sync.FirestoreSyncManager.saveProductToCloud(dto, storeId)
            }
        }
    }
    fun purgeProduct(id: Int) {
        writableDatabase.transaction {
            execSQL("DELETE FROM products WHERE id = ?", arrayOf<Any>(id))
            execSQL("DELETE FROM recipe_bom WHERE product_id = ?", arrayOf<Any>(id))
        }
        if (prefsManager.isCloudSyncEnabled()) {
            val storeId = prefsManager.getStoreId().ifBlank { "STORE_MAIN_01" }
            com.example.infusion_pos.sync.FirestoreSyncManager.deleteProductFromCloud("PROD_$id", storeId)
        }
    }
    fun getDeletedProducts(): List<Product> {
        val list = mutableListOf<Product>()
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT id, name, hot_price, iced_price, category FROM products WHERE is_deleted = 1 ORDER BY deleted_at DESC", null)
        cursor.use { while (it.moveToNext()) list.add(Product(it.getInt(0), it.getString(1), it.getDouble(2), it.getDouble(3), it.getString(4))) }
        return list
    }

    fun restoreCategory(id: Int) {
        writableDatabase.execSQL("UPDATE categories SET is_deleted = 0, deleted_at = NULL WHERE id = ?", arrayOf<Any>(id))
        if (prefsManager.isCloudSyncEnabled()) {
            val storeId = prefsManager.getStoreId().ifBlank { "STORE_MAIN_01" }
            val cat = getCategories().find { it.id == id }
            if (cat != null) {
                val dto = com.example.infusion_pos.sync.FirestoreCategory(id = cat.id, docId = "CAT_${cat.id}", name = cat.name, sortOrder = cat.sortOrder, storeId = storeId)
                com.example.infusion_pos.sync.FirestoreSyncManager.saveCategoryToCloud(dto, storeId)
            }
        }
    }
    fun purgeCategory(id: Int) {
        writableDatabase.execSQL("DELETE FROM categories WHERE id = ?", arrayOf<Any>(id))
        if (prefsManager.isCloudSyncEnabled()) {
            val storeId = prefsManager.getStoreId().ifBlank { "STORE_MAIN_01" }
            com.example.infusion_pos.sync.FirestoreSyncManager.deleteCategoryFromCloud("CAT_$id", storeId)
        }
    }
    fun getDeletedCategories(): List<CategoryItem> {
        val list = mutableListOf<CategoryItem>()
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT id, name, sort_order FROM categories WHERE is_deleted = 1 ORDER BY deleted_at DESC", null)
        cursor.use { while (it.moveToNext()) list.add(CategoryItem(it.getInt(0), it.getString(1), it.getInt(2))) }
        return list
    }

    fun restoreRawMaterial(id: Int) {
        writableDatabase.execSQL("UPDATE inventory_materials SET is_deleted = 0, deleted_at = NULL WHERE id = ?", arrayOf<Any>(id))
        if (prefsManager.isCloudSyncEnabled()) {
            val storeId = prefsManager.getStoreId().ifBlank { "STORE_MAIN_01" }
            val mat = getRawMaterials().find { it.id == id }
            if (mat != null) {
                val dto = com.example.infusion_pos.sync.FirestoreInventoryItem(id = mat.id, docId = "INV_${mat.id}", name = mat.name, stock = mat.stock, unit = mat.unit, minStockAlert = mat.minStockAlert, sku = mat.sku, category = mat.category, unitCost = mat.unitCost, storeId = storeId)
                com.example.infusion_pos.sync.FirestoreSyncManager.saveInventoryItemToCloud(dto, storeId)
            }
        }
    }
    fun purgeRawMaterial(id: Int) {
        writableDatabase.transaction {
            execSQL("DELETE FROM inventory_materials WHERE id = ?", arrayOf<Any>(id))
            execSQL("DELETE FROM recipe_bom WHERE inventory_id = ?", arrayOf<Any>(id))
        }
        if (prefsManager.isCloudSyncEnabled()) {
            val storeId = prefsManager.getStoreId().ifBlank { "STORE_MAIN_01" }
            com.example.infusion_pos.sync.FirestoreSyncManager.deleteInventoryItemFromCloud("INV_$id", storeId)
        }
    }
    fun getDeletedRawMaterials(): List<RawMaterialItem> {
        val list = mutableListOf<RawMaterialItem>()
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT * FROM inventory_materials WHERE is_deleted = 1 ORDER BY deleted_at DESC", null)
        cursor.use {
            val idIdx = it.getColumnIndex("id")
            val nameIdx = it.getColumnIndex("name")
            val stockIdx = it.getColumnIndex("stock")
            val unitIdx = it.getColumnIndex("unit")
            val minAlertIdx = it.getColumnIndex("min_stock_alert")
            val skuIdx = it.getColumnIndex("sku")
            val catIdx = it.getColumnIndex("category")
            val costIdx = it.getColumnIndex("unit_cost")
            while (it.moveToNext()) {
                val id = if (idIdx >= 0) it.getInt(idIdx) else 0
                val name = if (nameIdx >= 0) it.getString(nameIdx) else ""
                val stock = if (stockIdx >= 0) it.getDouble(stockIdx) else 0.0
                val unit = if (unitIdx >= 0) it.getString(unitIdx) else "pcs"
                val minAlert = if (minAlertIdx >= 0 && !it.isNull(minAlertIdx)) it.getDouble(minAlertIdx) else 10.0
                val sku = if (skuIdx >= 0) it.getString(skuIdx) else ""
                val category = if (catIdx >= 0) it.getString(catIdx) else "Raw Ingredients"
                val unitCost = if (costIdx >= 0 && !it.isNull(costIdx)) it.getDouble(costIdx) else 0.0
                list.add(RawMaterialItem(id, name, stock, unit, minAlert, sku, category, unitCost))
            }
        }
        return list
    }

    fun restoreOrder(id: Int) { writableDatabase.execSQL("UPDATE order_history SET is_deleted = 0, deleted_at = NULL WHERE id = ?", arrayOf<Any>(id)) }
    fun purgeOrder(id: Int) { writableDatabase.execSQL("DELETE FROM order_history WHERE id = ?", arrayOf<Any>(id)) }
    fun getDeletedOrders(): List<OrderHistoryItem> {
        val list = mutableListOf<OrderHistoryItem>()
        try {
            val db = readableDatabase
            ensureColumnsExist(db)
            val cursor = db.rawQuery(
                "SELECT id, customer_name, items_summary, total, payment_method, COALESCE(timestamp, CURRENT_TIMESTAMP), COALESCE(is_voided, 0), COALESCE(cashier_name, 'Admin'), COALESCE(is_synced, 0), COALESCE(cloud_id, ''), COALESCE(gross_amount, total), COALESCE(fee_percentage, 0.0), COALESCE(fee_amount, 0.0), COALESCE(net_amount, total) FROM order_history WHERE is_deleted = 1 ORDER BY deleted_at DESC",
                null
            )
            cursor.use {
                while (it.moveToNext()) {
                    val id = it.getInt(0)
                    val custName = it.getString(1) ?: ""
                    val items = it.getString(2) ?: ""
                    val totalVal = it.getDouble(3)
                    val payMethod = it.getString(4) ?: "Cash"
                    val rawTs = it.getString(5) ?: ""
                    val isVoid = it.getInt(6) == 1
                    val cashier = it.getString(7) ?: "Admin"
                    val isSynced = it.getInt(8) == 1
                    val cloudId = it.getString(9) ?: ""
                    val gross = if (it.getDouble(10) > 0) it.getDouble(10) else totalVal
                    val feeCalc = PaymentFeeCalculator.calculateFee(gross, payMethod)
                    val feePct = if (it.getDouble(11) > 0) it.getDouble(11) else feeCalc.feePercentage
                    val feeAmt = if (it.getDouble(12) > 0) it.getDouble(12) else feeCalc.feeAmount
                    val net = if (it.getDouble(13) > 0) it.getDouble(13) else (gross - feeAmt).coerceAtLeast(0.0)
                    list.add(OrderHistoryItem(id, custName, items, totalVal, payMethod, rawTs, isVoid, cashier, isSynced, cloudId, gross, feePct, feeAmt, net))
                }
            }
        } catch (_: Exception) {}
        return list
    }

    fun voidOrderTransaction(orderId: Int) {
        val order = getOrderHistory().find { it.id == orderId }
        val baseCustName = order?.customerName?.substringBefore("[")?.trim() ?: ""
        val cloudIdToMatch = order?.cloudId ?: ""

        writableDatabase.transaction {
            if (cloudIdToMatch.isNotBlank()) {
                execSQL("UPDATE order_history SET is_voided = 1 WHERE id = ? OR cloud_id = ?", arrayOf<Any>(orderId, cloudIdToMatch))
            } else if (baseCustName.isNotBlank() && order != null) {
                val cleanDateStr = order.timestamp.take(10)
                execSQL(
                    "UPDATE order_history SET is_voided = 1 WHERE id = ? OR (customer_name LIKE ? AND timestamp LIKE ?)",
                    arrayOf<Any>(orderId, "$baseCustName%", "%$cleanDateStr%")
                )
            } else {
                execSQL("UPDATE order_history SET is_voided = 1 WHERE id = ?", arrayOf<Any>(orderId))
            }
        }
        if (prefsManager.isCloudSyncEnabled()) {
            val storeId = prefsManager.getStoreId().ifBlank { "STORE_MAIN_01" }
            if (order != null) {
                val terminalId = prefsManager.getTerminalId().ifBlank { "TERMINAL_01" }
                val targetCloudId = if (order.cloudId.isNotBlank()) order.cloudId else "SALE_${order.id}"
                val dto = com.example.infusion_pos.sync.FirestoreOrder(
                    id = targetCloudId,
                    customerName = order.customerName,
                    itemsSummary = order.itemsSummary,
                    totalAmount = order.grossAmount,
                    paymentMethod = order.paymentMethod,
                    cashierName = order.cashierName,
                    timestamp = System.currentTimeMillis(),
                    dateFormatted = order.timestamp,
                    isVoided = true,
                    storeId = storeId,
                    terminalId = terminalId,
                    grossAmount = order.grossAmount,
                    feePercentage = order.feePercentage,
                    feeAmount = order.feeAmount,
                    netAmount = order.netAmount
                )
                com.example.infusion_pos.sync.FirestoreSyncManager.saveOrderToCloud(dto, storeId)
            }
        }
        try {
            kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO).launch {
                com.example.infusion_pos.widget.SalesSummaryWidget().updateAll(context)
            }
        } catch (_: Exception) {}
    }

    fun validateAdminPassword(passwordAttempt: String): Boolean {
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT password_hash FROM users WHERE role = 'Admin'", null)
        cursor.use {
            while (it.moveToNext()) {
                val storedHash = it.getString(0)
                try {
                    if (org.mindrot.jbcrypt.BCrypt.checkpw(passwordAttempt, storedHash)) {
                        return true
                    }
                } catch (_: Exception) {}
            }
        }
        return false
    }

    fun getCashPortion(item: OrderHistoryItem): Double {
        return when {
            item.paymentMethod == "Cash" -> item.total
            item.paymentMethod.startsWith("Split") -> {
                val match = Regex("""Cash:\s*₱?([\d.]+)""").find(item.paymentMethod)
                match?.groupValues?.get(1)?.toDoubleOrNull() ?: 0.0
            }
            else -> 0.0
        }
    }

    fun getQrPortion(item: OrderHistoryItem): Double {
        return when {
            item.paymentMethod == "GCash" || item.paymentMethod == "QR" -> item.total
            item.paymentMethod.startsWith("Split") -> {
                val match = Regex("""(?:GCash|QR):\s*₱?([\d.]+)""").find(item.paymentMethod)
                match?.groupValues?.get(1)?.toDoubleOrNull() ?: 0.0
            }
            else -> 0.0
        }
    }

    fun getCardPortion(item: OrderHistoryItem): Double {
        return when {
            item.paymentMethod == "Card" -> item.total
            item.paymentMethod.startsWith("Split") -> {
                val match = Regex("""Card:\s*₱?([\d.]+)""").find(item.paymentMethod)
                match?.groupValues?.get(1)?.toDoubleOrNull() ?: 0.0
            }
            else -> 0.0
        }
    }

    fun filterOrdersByDateRange(
        orders: List<OrderHistoryItem>,
        rangeOption: String,
        startDateStr: String = "",
        endDateStr: String = ""
    ): List<OrderHistoryItem> {
        if (rangeOption == "All Time" || rangeOption.isBlank()) return orders

        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

        fun getCutoffDate(daysAgo: Int): Date {
            val cal = Calendar.getInstance()
            cal.add(Calendar.DAY_OF_YEAR, -daysAgo)
            cal.set(Calendar.HOUR_OF_DAY, 0)
            cal.set(Calendar.MINUTE, 0)
            cal.set(Calendar.SECOND, 0)
            cal.set(Calendar.MILLISECOND, 0)
            return cal.time
        }

        return when (rangeOption) {
            "Today", "Daily (Today)" -> orders.filter { it.timestamp.startsWith(todayStr) }
            "Last 7 Days" -> {
                val cutoff = getCutoffDate(7)
                orders.filter { o ->
                    try {
                        val d = sdf.parse(o.timestamp.take(10))
                        d != null && !d.before(cutoff)
                    } catch (_: Exception) { true }
                }
            }
            "Last 30 Days" -> {
                val cutoff = getCutoffDate(30)
                orders.filter { o ->
                    try {
                        val d = sdf.parse(o.timestamp.take(10))
                        d != null && !d.before(cutoff)
                    } catch (_: Exception) { true }
                }
            }
            "Last 90 Days" -> {
                val cutoff = getCutoffDate(90)
                orders.filter { o ->
                    try {
                        val d = sdf.parse(o.timestamp.take(10))
                        d != null && !d.before(cutoff)
                    } catch (_: Exception) { true }
                }
            }
            "1 Year", "Last 1 Year", "Yearly" -> {
                val cutoff = getCutoffDate(365)
                orders.filter { o ->
                    try {
                        val d = sdf.parse(o.timestamp.take(10))
                        d != null && !d.before(cutoff)
                    } catch (_: Exception) { true }
                }
            }
            "Custom" -> {
                val startD = try { if (startDateStr.isNotBlank()) sdf.parse(startDateStr) else null } catch (_: Exception) { null }
                val endD = try { if (endDateStr.isNotBlank()) sdf.parse(endDateStr) else null } catch (_: Exception) { null }
                orders.filter { o ->
                    try {
                        val d = sdf.parse(o.timestamp.take(10)) ?: return@filter true
                        val afterStart = startD == null || !d.before(startD)
                        val beforeEnd = endD == null || !d.after(endD)
                        afterStart && beforeEnd
                    } catch (_: Exception) { true }
                }
            }
            else -> orders
        }
    }

    fun extractCalendarDate(timestampStr: String): String {
        if (timestampStr.isBlank()) return "Unknown Date"
        val clean = timestampStr.trim()
        return if (clean.length >= 10 && clean[4] == '-' && clean[7] == '-') {
            clean.substring(0, 10)
        } else {
            try {
                val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
                val parsed = sdf.parse(clean)
                if (parsed != null) sdf.format(parsed) else clean.take(10)
            } catch (_: Exception) {
                clean.take(10)
            }
        }
    }

    fun exportDatabaseToExcel(
        outputStream: OutputStream,
        rangeOption: String = "All Time",
        startDateStr: String = "",
        endDateStr: String = ""
    ) {
        val originalClassLoader = Thread.currentThread().contextClassLoader
        try {
            Thread.currentThread().contextClassLoader = XSSFWorkbook::class.java.classLoader
            val workbook = XSSFWorkbook()

            val headerFont = workbook.createFont().apply {
                bold = true
                color = IndexedColors.WHITE.index
                fontHeightInPoints = 11.toShort()
            }
            val headerStyle = workbook.createCellStyle().apply {
                setFont(headerFont)
                fillForegroundColor = IndexedColors.SEA_GREEN.index
                fillPattern = FillPatternType.SOLID_FOREGROUND
                alignment = HorizontalAlignment.CENTER
            }

            // Sheet 1: Products
            val prodSheet = workbook.createSheet("Products")
            val prodHeaders = listOf("ID", "Product Name", "Hot Price (PHP)", "Iced Price (PHP)", "Category")
            val prodHeaderRow = prodSheet.createRow(0)
            prodHeaders.forEachIndexed { idx, header ->
                val cell = prodHeaderRow.createCell(idx)
                cell.setCellValue(header)
                cell.cellStyle = headerStyle
            }
            getAllProducts().forEachIndexed { idx, p ->
                val row = prodSheet.createRow(idx + 1)
                row.createCell(0).setCellValue((idx + 1).toDouble())
                row.createCell(1).setCellValue(p.name)
                row.createCell(2).setCellValue(p.hotPrice)
                row.createCell(3).setCellValue(p.icedPrice)
                row.createCell(4).setCellValue(p.category)
            }
            for (i in prodHeaders.indices) {
                prodSheet.setColumnWidth(i, 22 * 256)
            }

            // Sheet 2: Inventory
            val invSheet = workbook.createSheet("Inventory")
            val invHeaders = listOf("ID", "Material Name", "Stock Quantity", "Unit")
            val invHeaderRow = invSheet.createRow(0)
            invHeaders.forEachIndexed { idx, header ->
                val cell = invHeaderRow.createCell(idx)
                cell.setCellValue(header)
                cell.cellStyle = headerStyle
            }
            getRawMaterials().forEachIndexed { idx, m ->
                val row = invSheet.createRow(idx + 1)
                row.createCell(0).setCellValue(m.id.toDouble())
                row.createCell(1).setCellValue(m.name)
                row.createCell(2).setCellValue(m.stock)
                row.createCell(3).setCellValue(m.unit)
            }
            for (i in invHeaders.indices) {
                invSheet.setColumnWidth(i, 22 * 256)
            }

            // Sheet 3: Sales History & Payment Breakdown
            val histSheet = workbook.createSheet("Order History")
            val rawOrders = getOrderHistory()
            val orders = filterOrdersByDateRange(rawOrders, rangeOption, startDateStr, endDateStr)
            val totalCash = orders.sumOf { getCashPortion(it) }
            val totalQr = orders.sumOf { getQrPortion(it) }
            val totalCard = orders.sumOf { getCardPortion(it) }
            val grandTotalSales = orders.sumOf { it.total }

            val groupFont = workbook.createFont().apply {
                bold = true
                color = IndexedColors.DARK_BLUE.index
                fontHeightInPoints = 11.toShort()
            }
            val dateGroupStyle = workbook.createCellStyle().apply {
                setFont(groupFont)
                fillForegroundColor = IndexedColors.LIGHT_CORNFLOWER_BLUE.index
                fillPattern = FillPatternType.SOLID_FOREGROUND
            }

            val subFont = workbook.createFont().apply {
                bold = true
                color = IndexedColors.DARK_TEAL.index
                fontHeightInPoints = 10.toShort()
            }
            val subtotalStyle = workbook.createCellStyle().apply {
                setFont(subFont)
                fillForegroundColor = IndexedColors.GREY_25_PERCENT.index
                fillPattern = FillPatternType.SOLID_FOREGROUND
            }

            // Summary Breakdown Row
            val sumHeaderRow = histSheet.createRow(0)
            val sumHeaders = listOf("Total Cash (PHP)", "Total QR (PHP)", "Total Card (PHP)", "Overall Total Sales (PHP)", "Total Transactions")
            sumHeaders.forEachIndexed { idx, header ->
                val cell = sumHeaderRow.createCell(idx)
                cell.setCellValue(header)
                cell.cellStyle = headerStyle
            }
            val sumValRow = histSheet.createRow(1)
            sumValRow.createCell(0).setCellValue(totalCash)
            sumValRow.createCell(1).setCellValue(totalQr)
            sumValRow.createCell(2).setCellValue(totalCard)
            sumValRow.createCell(3).setCellValue(grandTotalSales)
            sumValRow.createCell(4).setCellValue(orders.size.toDouble())

            // Order History Table
            val histHeaders = listOf("Order ID", "Customer Name", "Items Summary", "Total (PHP)", "Payment Method", "Timestamp", "Cashier / Staff")
            val histHeaderRow = histSheet.createRow(3)
            histHeaders.forEachIndexed { idx, header ->
                val cell = histHeaderRow.createCell(idx)
                cell.setCellValue(header)
                cell.cellStyle = headerStyle
            }

            val groupedByDate = orders.groupBy { extractCalendarDate(it.timestamp) }
                .toSortedMap(compareByDescending { it })

            var currentRowIdx = 4
            var globalOrderCounter = 1

            groupedByDate.forEach { (dateStr, dayOrders) ->
                val dateHeaderRow = histSheet.createRow(currentRowIdx++)
                val dateCell = dateHeaderRow.createCell(0)
                dateCell.setCellValue("📅 Date: $dateStr (${dayOrders.size} Transactions)")
                dateCell.cellStyle = dateGroupStyle

                dayOrders.forEach { o ->
                    val row = histSheet.createRow(currentRowIdx++)
                    row.createCell(0).setCellValue(globalOrderCounter++.toDouble())
                    row.createCell(1).setCellValue(o.customerName)
                    row.createCell(2).setCellValue(o.itemsSummary)
                    row.createCell(3).setCellValue(o.total)
                    row.createCell(4).setCellValue(o.paymentMethod)
                    row.createCell(5).setCellValue(o.timestamp)
                    row.createCell(6).setCellValue(o.cashierName)
                }

                val dayTotal = dayOrders.sumOf { it.total }
                val dayCash = dayOrders.sumOf { getCashPortion(it) }
                val dayQr = dayOrders.sumOf { getQrPortion(it) }
                val dayCard = dayOrders.sumOf { getCardPortion(it) }

                val subtotalRow = histSheet.createRow(currentRowIdx++)
                val subLabelCell = subtotalRow.createCell(0)
                subLabelCell.setCellValue("Daily Subtotal ($dateStr): ${dayOrders.size} orders | Cash: ₱${String.format(Locale.US, "%.2f", dayCash)}, QR: ₱${String.format(Locale.US, "%.2f", dayQr)}, Card: ₱${String.format(Locale.US, "%.2f", dayCard)}")
                subLabelCell.cellStyle = subtotalStyle

                val subTotalCell = subtotalRow.createCell(3)
                subTotalCell.setCellValue(dayTotal)
                subTotalCell.cellStyle = subtotalStyle

                currentRowIdx++
            }

            for (i in histHeaders.indices) {
                histSheet.setColumnWidth(i, 25 * 256)
            }

            // Sheet 4: Recipe BOM
            val bomSheet = workbook.createSheet("Recipe BOM")
            val bomHeaders = listOf("ID", "Product Name", "Inventory Material", "Required Qty", "Unit")
            val bomHeaderRow = bomSheet.createRow(0)
            bomHeaders.forEachIndexed { idx, header ->
                val cell = bomHeaderRow.createCell(idx)
                cell.setCellValue(header)
                cell.cellStyle = headerStyle
            }
            getRecipeBOM().forEachIndexed { idx, b ->
                val row = bomSheet.createRow(idx + 1)
                row.createCell(0).setCellValue(b.id.toDouble())
                row.createCell(1).setCellValue(b.productName)
                row.createCell(2).setCellValue(b.inventoryName)
                row.createCell(3).setCellValue(b.requiredQty)
                row.createCell(4).setCellValue(b.unit)
            }
            for (i in bomHeaders.indices) {
                bomSheet.setColumnWidth(i, 22 * 256)
            }

            workbook.write(outputStream)
            outputStream.flush()
            workbook.close()
        } finally {
            Thread.currentThread().contextClassLoader = originalClassLoader
        }
    }

    fun exportDatabaseToPdf(
        outputStream: OutputStream,
        rangeOption: String = "All Time",
        startDateStr: String = "",
        endDateStr: String = ""
    ) {
        val pdfDocument = PdfDocument()
        val pageWidth = 595 // Standard A4 width in points
        val pageHeight = 842 // Standard A4 height in points
        val marginLeft = 42f // ~15mm page margin
        val marginRight = (pageWidth - 42).toFloat()
        val pageBottomThreshold = (pageHeight - 42).toFloat()

        var pageNum = 1
        var pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum).create()
        var page = pdfDocument.startPage(pageInfo)
        var canvas = page.canvas

        // Clean Printer-Friendly Grayscale Styling & Well-Proportioned Canvas Fonts
        val reportHeaderPaint = Paint().apply {
            color = android.graphics.Color.BLACK
            textSize = 12f
            isFakeBoldText = true
        }

        val sectionTitlePaint = Paint().apply {
            color = android.graphics.Color.rgb(0x22, 0x22, 0x22)
            textSize = 11.5f
            isFakeBoldText = true
        }

        val subtitlePaint = Paint().apply {
            color = android.graphics.Color.DKGRAY
            textSize = 8.5f
        }

        val tableHeaderBgPaint = Paint().apply {
            color = android.graphics.Color.rgb(0xEE, 0xEE, 0xEE) // Subtle grayscale fill
            style = Paint.Style.FILL
        }

        val tableHeaderTextPaint = Paint().apply {
            color = android.graphics.Color.BLACK
            textSize = 9.5f
            isFakeBoldText = true
        }

        val bodyPaint = Paint().apply {
            color = android.graphics.Color.BLACK
            textSize = 9f
        }

        val boldBodyPaint = Paint().apply {
            color = android.graphics.Color.BLACK
            textSize = 9f
            isFakeBoldText = true
        }

        val borderPaint = Paint().apply {
            color = android.graphics.Color.BLACK
            style = Paint.Style.STROKE
            strokeWidth = 0.8f
        }

        val linePaint = Paint().apply {
            color = android.graphics.Color.LTGRAY
            strokeWidth = 0.5f
        }

        var y = 42f

        fun newPage() {
            pdfDocument.finishPage(page)
            pageNum++
            pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum).create()
            page = pdfDocument.startPage(pageInfo)
            canvas = page.canvas
            y = 42f
        }

        // Title Banner Header (Clean Grayscale Printer-Friendly)
        canvas.drawRect(marginLeft, y, marginRight, y + 32f, tableHeaderBgPaint)
        canvas.drawRect(marginLeft, y, marginRight, y + 32f, borderPaint)
        canvas.drawText("Infusion Café POS — Full System Backup Report", marginLeft + 10f, y + 20f, reportHeaderPaint)
        y += 44f

        val timestampStr = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date())
        canvas.drawText("Generated on: $timestampStr", marginLeft, y, subtitlePaint)
        y += 16f

        val products = getAllProducts()
        val materials = getRawMaterials()
        val rawOrders = getOrderHistory()
        val orders = filterOrdersByDateRange(rawOrders, rangeOption, startDateStr, endDateStr)
        val totalCash = orders.sumOf { getCashPortion(it) }
        val totalQr = orders.sumOf { getQrPortion(it) }
        val totalCard = orders.sumOf { getCardPortion(it) }
        val totalRevenue = orders.sumOf { it.total }

        // Top System Overview Summary
        canvas.drawText("SYSTEM OVERVIEW SUMMARY", marginLeft, y, sectionTitlePaint)
        y += 12f
        canvas.drawLine(marginLeft, y, marginRight, y, borderPaint)
        y += 14f

        canvas.drawText("Total Products: ${products.size}", marginLeft, y, bodyPaint)
        canvas.drawText("Total Inventory Items: ${materials.size}", marginLeft + 180f, y, bodyPaint)
        canvas.drawText("Total Orders: ${orders.size}", marginLeft + 360f, y, bodyPaint)
        y += 15f
        canvas.drawText("Cash Sales: ₱${String.format(Locale.US, "%.2f", totalCash)}", marginLeft, y, bodyPaint)
        canvas.drawText("QR Sales: ₱${String.format(Locale.US, "%.2f", totalQr)}", marginLeft + 180f, y, bodyPaint)
        canvas.drawText("Card Sales: ₱${String.format(Locale.US, "%.2f", totalCard)}", marginLeft + 360f, y, bodyPaint)
        y += 16f
        canvas.drawText("OVERALL TOTAL REVENUE: ₱${String.format(Locale.US, "%.2f", totalRevenue)}", marginLeft, y, sectionTitlePaint)
        y += 24f

        // 1. PRODUCTS MENU
        if (y > pageBottomThreshold - 100f) newPage()
        canvas.drawText("1. PRODUCTS MENU", marginLeft, y, sectionTitlePaint)
        y += 14f

        canvas.drawRect(marginLeft, y, marginRight, y + 20f, tableHeaderBgPaint)
        canvas.drawRect(marginLeft, y, marginRight, y + 20f, borderPaint)
        canvas.drawText("ID", marginLeft + 6f, y + 14f, tableHeaderTextPaint)
        canvas.drawText("Product Name", marginLeft + 42f, y + 14f, tableHeaderTextPaint)
        canvas.drawText("Category", marginLeft + 248f, y + 14f, tableHeaderTextPaint)
        canvas.drawText("Hot (₱)", marginLeft + 382f, y + 14f, tableHeaderTextPaint)
        canvas.drawText("Iced (₱)", marginLeft + 452f, y + 14f, tableHeaderTextPaint)
        y += 20f

        products.forEachIndexed { idx, p ->
            if (y > pageBottomThreshold - 25f) newPage()
            val seqId = (idx + 1).toString()
            canvas.drawText(seqId, marginLeft + 6f, y + 12f, bodyPaint)
            canvas.drawText(p.name.take(28), marginLeft + 42f, y + 12f, bodyPaint)
            canvas.drawText(p.category.take(20), marginLeft + 248f, y + 12f, bodyPaint)
            canvas.drawText("₱${p.hotPrice.toInt()}", marginLeft + 382f, y + 12f, bodyPaint)
            canvas.drawText("₱${p.icedPrice.toInt()}", marginLeft + 452f, y + 12f, bodyPaint)
            y += 16f
            canvas.drawLine(marginLeft, y, marginRight, y, linePaint)
        }
        y += 20f

        // 2. INVENTORY
        if (y > pageBottomThreshold - 100f) newPage()
        canvas.drawText("2. INVENTORY", marginLeft, y, sectionTitlePaint)
        y += 14f

        canvas.drawRect(marginLeft, y, marginRight, y + 20f, tableHeaderBgPaint)
        canvas.drawRect(marginLeft, y, marginRight, y + 20f, borderPaint)
        canvas.drawText("ID", marginLeft + 6f, y + 14f, tableHeaderTextPaint)
        canvas.drawText("Material Name", marginLeft + 42f, y + 14f, tableHeaderTextPaint)
        canvas.drawText("Stock", marginLeft + 302f, y + 14f, tableHeaderTextPaint)
        canvas.drawText("Unit", marginLeft + 422f, y + 14f, tableHeaderTextPaint)
        y += 20f

        materials.forEach { m ->
            if (y > pageBottomThreshold - 25f) newPage()
            canvas.drawText(m.id.toString(), marginLeft + 6f, y + 12f, bodyPaint)
            canvas.drawText(m.name.take(38), marginLeft + 42f, y + 12f, bodyPaint)
            canvas.drawText(m.stock.toString(), marginLeft + 302f, y + 12f, bodyPaint)
            canvas.drawText(m.unit, marginLeft + 422f, y + 12f, bodyPaint)
            y += 16f
            canvas.drawLine(marginLeft, y, marginRight, y, linePaint)
        }
        y += 20f

        // 3. ORDER & SALES HISTORY
        if (y > pageBottomThreshold - 140f) newPage()
        canvas.drawText("3. ORDER & SALES HISTORY", marginLeft, y, sectionTitlePaint)
        y += 14f

        val summaryBgPaint = Paint().apply {
            color = android.graphics.Color.rgb(0xF5, 0xF5, 0xF5)
            style = Paint.Style.FILL
        }

        // Summary Box with 2 spacious, clean rows (No horizontal overlapping!)
        canvas.drawRect(marginLeft, y, marginRight, y + 42f, summaryBgPaint)
        canvas.drawRect(marginLeft, y, marginRight, y + 42f, borderPaint)

        canvas.drawText("Cash Sales: ₱${String.format(Locale.US, "%.2f", totalCash)}", marginLeft + 10f, y + 16f, bodyPaint)
        canvas.drawText("QR Sales: ₱${String.format(Locale.US, "%.2f", totalQr)}", marginLeft + 180f, y + 16f, bodyPaint)
        canvas.drawText("Card Sales: ₱${String.format(Locale.US, "%.2f", totalCard)}", marginLeft + 340f, y + 16f, bodyPaint)

        canvas.drawText("Total Transactions: ${orders.size}", marginLeft + 10f, y + 32f, subtitlePaint)
        canvas.drawText("Overall Total: ₱${String.format(Locale.US, "%.2f", totalRevenue)}", marginLeft + 340f, y + 32f, boldBodyPaint)
        y += 52f

        // Order Table Header (Well-spaced columns)
        canvas.drawRect(marginLeft, y, marginRight, y + 20f, tableHeaderBgPaint)
        canvas.drawRect(marginLeft, y, marginRight, y + 20f, borderPaint)
        canvas.drawText("ID", marginLeft + 6f, y + 14f, tableHeaderTextPaint)
        canvas.drawText("Customer", marginLeft + 36f, y + 14f, tableHeaderTextPaint)
        canvas.drawText("Date & Time", marginLeft + 120f, y + 14f, tableHeaderTextPaint)
        canvas.drawText("Items Summary", marginLeft + 225f, y + 14f, tableHeaderTextPaint)
        canvas.drawText("Total", marginLeft + 380f, y + 14f, tableHeaderTextPaint)
        canvas.drawText("Method", marginLeft + 450f, y + 14f, tableHeaderTextPaint)
        y += 20f

        val dateHeaderBgPaint = Paint().apply {
            color = android.graphics.Color.rgb(0xDC, 0xE6, 0xF1)
            style = Paint.Style.FILL
        }
        val dateHeaderTextPaint = Paint().apply {
            color = android.graphics.Color.rgb(0x1F, 0x49, 0x7D)
            textSize = 9.5f
            isFakeBoldText = true
        }
        val subtotalBgPaint = Paint().apply {
            color = android.graphics.Color.rgb(0xEA, 0xEE, 0xF3)
            style = Paint.Style.FILL
        }

        val groupedByDate = orders.groupBy { extractCalendarDate(it.timestamp) }
            .toSortedMap(compareByDescending { it })

        var globalOrderCounter = 1

        groupedByDate.forEach { (dateStr, dayOrders) ->
            if (y > pageBottomThreshold - 65f) newPage()

            // Date Group Header
            canvas.drawRect(marginLeft, y, marginRight, y + 16f, dateHeaderBgPaint)
            canvas.drawText("📅 Date: $dateStr (${dayOrders.size} Transactions)", marginLeft + 8f, y + 12f, dateHeaderTextPaint)
            y += 18f

            dayOrders.forEach { o ->
                if (y > pageBottomThreshold - 25f) newPage()
                canvas.drawText(globalOrderCounter++.toString(), marginLeft + 6f, y + 12f, bodyPaint)
                canvas.drawText(o.customerName.take(11), marginLeft + 36f, y + 12f, bodyPaint)
                canvas.drawText(o.timestamp.take(16), marginLeft + 120f, y + 12f, bodyPaint)
                canvas.drawText(o.itemsSummary.take(24), marginLeft + 225f, y + 12f, bodyPaint)
                canvas.drawText("₱${String.format(Locale.US, "%.2f", o.total)}", marginLeft + 380f, y + 12f, bodyPaint)
                canvas.drawText(o.paymentMethod, marginLeft + 450f, y + 12f, bodyPaint)
                y += 16f
                canvas.drawLine(marginLeft, y, marginRight, y, linePaint)
            }

            // Daily Subtotal Row
            if (y > pageBottomThreshold - 25f) newPage()
            val dayTotal = dayOrders.sumOf { it.total }
            canvas.drawRect(marginLeft, y, marginRight, y + 16f, subtotalBgPaint)
            canvas.drawText("Daily Subtotal ($dateStr):", marginLeft + 225f, y + 12f, boldBodyPaint)
            canvas.drawText("₱${String.format(Locale.US, "%.2f", dayTotal)}", marginLeft + 380f, y + 12f, boldBodyPaint)
            y += 22f
        }

        pdfDocument.finishPage(page)
        pdfDocument.writeTo(outputStream)
        pdfDocument.close()
    }

    fun exportProductsToExcel(outputStream: OutputStream) {
        val originalClassLoader = Thread.currentThread().contextClassLoader
        try {
            Thread.currentThread().contextClassLoader = XSSFWorkbook::class.java.classLoader
            val workbook = XSSFWorkbook()

            val headerFont = workbook.createFont().apply {
                bold = true
                color = IndexedColors.WHITE.index
                fontHeightInPoints = 11.toShort()
            }
            val headerStyle = workbook.createCellStyle().apply {
                setFont(headerFont)
                fillForegroundColor = IndexedColors.SEA_GREEN.index
                fillPattern = FillPatternType.SOLID_FOREGROUND
                alignment = HorizontalAlignment.CENTER
            }

            val prodSheet = workbook.createSheet("Products")
            val prodHeaders = listOf("ID", "Product Name", "Hot Price (PHP)", "Iced Price (PHP)", "Category")
            val prodHeaderRow = prodSheet.createRow(0)
            prodHeaders.forEachIndexed { idx, header ->
                val cell = prodHeaderRow.createCell(idx)
                cell.setCellValue(header)
                cell.cellStyle = headerStyle
            }
            getAllProducts().forEachIndexed { idx, p ->
                val row = prodSheet.createRow(idx + 1)
                row.createCell(0).setCellValue((idx + 1).toDouble())
                row.createCell(1).setCellValue(p.name)
                row.createCell(2).setCellValue(p.hotPrice)
                row.createCell(3).setCellValue(p.icedPrice)
                row.createCell(4).setCellValue(p.category)
            }
            for (i in prodHeaders.indices) {
                prodSheet.setColumnWidth(i, 22 * 256)
            }

            workbook.write(outputStream)
            outputStream.flush()
            workbook.close()
        } finally {
            Thread.currentThread().contextClassLoader = originalClassLoader
        }
    }

    fun exportInventoryToExcel(outputStream: OutputStream) {
        val originalClassLoader = Thread.currentThread().contextClassLoader
        try {
            Thread.currentThread().contextClassLoader = XSSFWorkbook::class.java.classLoader
            val workbook = XSSFWorkbook()

            val headerFont = workbook.createFont().apply {
                bold = true
                color = IndexedColors.WHITE.index
                fontHeightInPoints = 11.toShort()
            }
            val headerStyle = workbook.createCellStyle().apply {
                setFont(headerFont)
                fillForegroundColor = IndexedColors.SEA_GREEN.index
                fillPattern = FillPatternType.SOLID_FOREGROUND
                alignment = HorizontalAlignment.CENTER
            }

            val invSheet = workbook.createSheet("Inventory")
            val invHeaders = listOf("ID", "Material Name", "Stock Quantity", "Unit")
            val invHeaderRow = invSheet.createRow(0)
            invHeaders.forEachIndexed { idx, header ->
                val cell = invHeaderRow.createCell(idx)
                cell.setCellValue(header)
                cell.cellStyle = headerStyle
            }
            getRawMaterials().forEachIndexed { idx, m ->
                val row = invSheet.createRow(idx + 1)
                row.createCell(0).setCellValue(m.id.toDouble())
                row.createCell(1).setCellValue(m.name)
                row.createCell(2).setCellValue(m.stock)
                row.createCell(3).setCellValue(m.unit)
            }
            for (i in invHeaders.indices) {
                invSheet.setColumnWidth(i, 22 * 256)
            }

            workbook.write(outputStream)
            outputStream.flush()
            workbook.close()
        } finally {
            Thread.currentThread().contextClassLoader = originalClassLoader
        }
    }

    fun exportOrderHistoryToExcel(
        outputStream: OutputStream,
        rangeOption: String = "All Time",
        startDateStr: String = "",
        endDateStr: String = ""
    ) {
        val originalClassLoader = Thread.currentThread().contextClassLoader
        try {
            Thread.currentThread().contextClassLoader = XSSFWorkbook::class.java.classLoader
            val workbook = XSSFWorkbook()

            val headerFont = workbook.createFont().apply {
                bold = true
                color = IndexedColors.WHITE.index
                fontHeightInPoints = 11.toShort()
            }
            val headerStyle = workbook.createCellStyle().apply {
                setFont(headerFont)
                fillForegroundColor = IndexedColors.SEA_GREEN.index
                fillPattern = FillPatternType.SOLID_FOREGROUND
                alignment = HorizontalAlignment.CENTER
            }

            val histSheet = workbook.createSheet("Order History")
            val rawOrders = getOrderHistory()
            val orders = filterOrdersByDateRange(rawOrders, rangeOption, startDateStr, endDateStr)
            val totalCash = orders.sumOf { getCashPortion(it) }
            val totalQr = orders.sumOf { getQrPortion(it) }
            val totalCard = orders.sumOf { getCardPortion(it) }
            val grandTotalSales = orders.sumOf { it.total }

            val groupFont = workbook.createFont().apply {
                bold = true
                color = IndexedColors.DARK_BLUE.index
                fontHeightInPoints = 11.toShort()
            }
            val dateGroupStyle = workbook.createCellStyle().apply {
                setFont(groupFont)
                fillForegroundColor = IndexedColors.LIGHT_CORNFLOWER_BLUE.index
                fillPattern = FillPatternType.SOLID_FOREGROUND
            }

            val subFont = workbook.createFont().apply {
                bold = true
                color = IndexedColors.DARK_TEAL.index
                fontHeightInPoints = 10.toShort()
            }
            val subtotalStyle = workbook.createCellStyle().apply {
                setFont(subFont)
                fillForegroundColor = IndexedColors.GREY_25_PERCENT.index
                fillPattern = FillPatternType.SOLID_FOREGROUND
            }

            val sumHeaderRow = histSheet.createRow(0)
            val sumHeaders = listOf("Total Cash (PHP)", "Total QR (PHP)", "Total Card (PHP)", "Overall Total Sales (PHP)", "Total Transactions")
            sumHeaders.forEachIndexed { idx, header ->
                val cell = sumHeaderRow.createCell(idx)
                cell.setCellValue(header)
                cell.cellStyle = headerStyle
            }
            val sumValRow = histSheet.createRow(1)
            sumValRow.createCell(0).setCellValue(totalCash)
            sumValRow.createCell(1).setCellValue(totalQr)
            sumValRow.createCell(2).setCellValue(totalCard)
            sumValRow.createCell(3).setCellValue(grandTotalSales)
            sumValRow.createCell(4).setCellValue(orders.size.toDouble())

            val histHeaders = listOf("Order ID", "Customer Name", "Items Summary", "Total (PHP)", "Payment Method", "Timestamp", "Cashier / Staff")
            val histHeaderRow = histSheet.createRow(3)
            histHeaders.forEachIndexed { idx, header ->
                val cell = histHeaderRow.createCell(idx)
                cell.setCellValue(header)
                cell.cellStyle = headerStyle
            }

            val groupedByDate = orders.groupBy { extractCalendarDate(it.timestamp) }
                .toSortedMap(compareByDescending { it })

            var currentRowIdx = 4
            var globalOrderCounter = 1

            groupedByDate.forEach { (dateStr, dayOrders) ->
                val dateHeaderRow = histSheet.createRow(currentRowIdx++)
                val dateCell = dateHeaderRow.createCell(0)
                dateCell.setCellValue("📅 Date: $dateStr (${dayOrders.size} Transactions)")
                dateCell.cellStyle = dateGroupStyle

                dayOrders.forEach { o ->
                    val row = histSheet.createRow(currentRowIdx++)
                    row.createCell(0).setCellValue(globalOrderCounter++.toDouble())
                    row.createCell(1).setCellValue(o.customerName)
                    row.createCell(2).setCellValue(o.itemsSummary)
                    row.createCell(3).setCellValue(o.total)
                    row.createCell(4).setCellValue(o.paymentMethod)
                    row.createCell(5).setCellValue(o.timestamp)
                    row.createCell(6).setCellValue(o.cashierName)
                }

                val dayTotal = dayOrders.sumOf { it.total }
                val dayCash = dayOrders.sumOf { getCashPortion(it) }
                val dayQr = dayOrders.sumOf { getQrPortion(it) }
                val dayCard = dayOrders.sumOf { getCardPortion(it) }

                val subtotalRow = histSheet.createRow(currentRowIdx++)
                val subLabelCell = subtotalRow.createCell(0)
                subLabelCell.setCellValue("Daily Subtotal ($dateStr): ${dayOrders.size} orders | Cash: ₱${String.format(Locale.US, "%.2f", dayCash)}, QR: ₱${String.format(Locale.US, "%.2f", dayQr)}, Card: ₱${String.format(Locale.US, "%.2f", dayCard)}")
                subLabelCell.cellStyle = subtotalStyle

                val subTotalCell = subtotalRow.createCell(3)
                subTotalCell.setCellValue(dayTotal)
                subTotalCell.cellStyle = subtotalStyle

                currentRowIdx++
            }
            for (i in histHeaders.indices) {
                histSheet.setColumnWidth(i, 25 * 256)
            }

            workbook.write(outputStream)
            outputStream.flush()
            workbook.close()
        } finally {
            Thread.currentThread().contextClassLoader = originalClassLoader
        }
    }

    fun exportProductsToPdf(outputStream: OutputStream) {
        val pdfDocument = PdfDocument()
        val pageWidth = 595
        val pageHeight = 842

        var pageNum = 1
        var pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum).create()
        var page = pdfDocument.startPage(pageInfo)
        var canvas = page.canvas

        val titlePaint = Paint().apply {
            color = android.graphics.Color.rgb(0x2E, 0x3B, 0x40)
            textSize = 15f
            isFakeBoldText = true
        }
        val subtitlePaint = Paint().apply {
            color = android.graphics.Color.GRAY
            textSize = 9f
        }
        val headerBgPaint = Paint().apply {
            color = android.graphics.Color.rgb(0x48, 0xBB, 0x84)
            style = Paint.Style.FILL
        }
        val headerTextPaint = Paint().apply {
            color = android.graphics.Color.WHITE
            textSize = 10f
            isFakeBoldText = true
        }
        val bodyPaint = Paint().apply {
            color = android.graphics.Color.BLACK
            textSize = 9f
        }
        val linePaint = Paint().apply {
            color = android.graphics.Color.LTGRAY
            strokeWidth = 0.5f
        }

        fun newPage() {
            pdfDocument.finishPage(page)
            pageNum++
            pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum).create()
            page = pdfDocument.startPage(pageInfo)
            canvas = page.canvas
        }

        canvas.drawText("INFUSION CAFÉ POS — MENU PRODUCTS EXPORT", 20f, 30f, titlePaint)
        val timestampStr = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date())
        canvas.drawText("Generated on: $timestampStr", 20f, 44f, subtitlePaint)
        var y = 60f

        val products = getAllProducts()
        canvas.drawText("MENU PRODUCTS & PRICES", 20f, y, titlePaint)
        y += 14f
        canvas.drawRect(20f, y, (pageWidth - 20).toFloat(), y + 18f, headerBgPaint)
        canvas.drawText("ID", 25f, y + 13f, headerTextPaint)
        canvas.drawText("Product Name", 60f, y + 13f, headerTextPaint)
        canvas.drawText("Category", 280f, y + 13f, headerTextPaint)
        canvas.drawText("Hot Price", 420f, y + 13f, headerTextPaint)
        canvas.drawText("Iced/Single Price", 500f, y + 13f, headerTextPaint)
        y += 18f

        products.forEachIndexed { idx, p ->
            if (y > pageHeight - 35) newPage()
            canvas.drawText((idx + 1).toString(), 25f, y + 12f, bodyPaint)
            canvas.drawText(p.name.take(35), 60f, y + 12f, bodyPaint)
            canvas.drawText(p.category.take(22), 280f, y + 12f, bodyPaint)
            canvas.drawText("₱${p.hotPrice.toInt()}", 420f, y + 12f, bodyPaint)
            canvas.drawText("₱${p.icedPrice.toInt()}", 500f, y + 12f, bodyPaint)
            y += 16f
            canvas.drawLine(20f, y, (pageWidth - 20).toFloat(), y, linePaint)
        }

        pdfDocument.finishPage(page)
        pdfDocument.writeTo(outputStream)
        pdfDocument.close()
    }

    fun exportInventoryToPdf(outputStream: OutputStream) {
        val pdfDocument = PdfDocument()
        val pageWidth = 595
        val pageHeight = 842

        var pageNum = 1
        var pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum).create()
        var page = pdfDocument.startPage(pageInfo)
        var canvas = page.canvas

        val titlePaint = Paint().apply {
            color = android.graphics.Color.rgb(0x2E, 0x3B, 0x40)
            textSize = 15f
            isFakeBoldText = true
        }
        val subtitlePaint = Paint().apply {
            color = android.graphics.Color.GRAY
            textSize = 9f
        }
        val headerBgPaint = Paint().apply {
            color = android.graphics.Color.rgb(0x48, 0xBB, 0x84)
            style = Paint.Style.FILL
        }
        val headerTextPaint = Paint().apply {
            color = android.graphics.Color.WHITE
            textSize = 10f
            isFakeBoldText = true
        }
        val bodyPaint = Paint().apply {
            color = android.graphics.Color.BLACK
            textSize = 9f
        }
        val linePaint = Paint().apply {
            color = android.graphics.Color.LTGRAY
            strokeWidth = 0.5f
        }

        fun newPage() {
            pdfDocument.finishPage(page)
            pageNum++
            pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum).create()
            page = pdfDocument.startPage(pageInfo)
            canvas = page.canvas
        }

        canvas.drawText("INFUSION CAFÉ POS — INVENTORY EXPORT", 20f, 30f, titlePaint)
        val timestampStr = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date())
        canvas.drawText("Generated on: $timestampStr", 20f, 44f, subtitlePaint)
        var y = 60f

        val materials = getRawMaterials()
        canvas.drawText("INVENTORY MATERIALS", 20f, y, titlePaint)
        y += 14f
        canvas.drawRect(20f, y, (pageWidth - 20).toFloat(), y + 18f, headerBgPaint)
        canvas.drawText("ID", 25f, y + 13f, headerTextPaint)
        canvas.drawText("Material Name", 60f, y + 13f, headerTextPaint)
        canvas.drawText("Stock", 320f, y + 13f, headerTextPaint)
        canvas.drawText("Unit", 460f, y + 13f, headerTextPaint)
        y += 18f

        materials.forEach { m ->
            if (y > pageHeight - 35) newPage()
            canvas.drawText(m.id.toString(), 25f, y + 12f, bodyPaint)
            canvas.drawText(m.name.take(40), 60f, y + 12f, bodyPaint)
            canvas.drawText(m.stock.toString(), 320f, y + 12f, bodyPaint)
            canvas.drawText(m.unit, 460f, y + 12f, bodyPaint)
            y += 16f
            canvas.drawLine(20f, y, (pageWidth - 20).toFloat(), y, linePaint)
        }

        pdfDocument.finishPage(page)
        pdfDocument.writeTo(outputStream)
        pdfDocument.close()
    }

    fun exportOrderHistoryToPdf(
        outputStream: OutputStream,
        rangeOption: String = "All Time",
        startDateStr: String = "",
        endDateStr: String = ""
    ) {
        val pdfDocument = PdfDocument()
        val pageWidth = 595
        val pageHeight = 842

        var pageNum = 1
        var pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum).create()
        var page = pdfDocument.startPage(pageInfo)
        var canvas = page.canvas

        val titlePaint = Paint().apply {
            color = android.graphics.Color.rgb(0x2E, 0x3B, 0x40)
            textSize = 15f
            isFakeBoldText = true
        }
        val subtitlePaint = Paint().apply {
            color = android.graphics.Color.GRAY
            textSize = 9f
        }
        val headerBgPaint = Paint().apply {
            color = android.graphics.Color.rgb(0x48, 0xBB, 0x84)
            style = Paint.Style.FILL
        }
        val headerTextPaint = Paint().apply {
            color = android.graphics.Color.WHITE
            textSize = 10f
            isFakeBoldText = true
        }
        val bodyPaint = Paint().apply {
            color = android.graphics.Color.BLACK
            textSize = 9f
        }
        val linePaint = Paint().apply {
            color = android.graphics.Color.LTGRAY
            strokeWidth = 0.5f
        }

        fun newPage() {
            pdfDocument.finishPage(page)
            pageNum++
            pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum).create()
            page = pdfDocument.startPage(pageInfo)
            canvas = page.canvas
        }

        canvas.drawText("INFUSION CAFÉ POS — SALES & ORDER HISTORY EXPORT", 20f, 30f, titlePaint)
        val timestampStr = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date())
        canvas.drawText("Generated on: $timestampStr", 20f, 44f, subtitlePaint)
        var y = 60f

        val rawOrders = getOrderHistory()
        val orders = filterOrdersByDateRange(rawOrders, rangeOption, startDateStr, endDateStr)
        val totalCash = orders.sumOf { getCashPortion(it) }
        val totalQr = orders.sumOf { getQrPortion(it) }
        val totalCard = orders.sumOf { getCardPortion(it) }
        val totalRevenue = orders.sumOf { it.total }

        canvas.drawText("ORDER & SALES HISTORY", 20f, y, titlePaint)
        y += 16f

        val summaryBgPaint = Paint().apply {
            color = android.graphics.Color.rgb(0xF4, 0xF6, 0xF7)
            style = Paint.Style.FILL
        }
        val summaryBorderPaint = Paint().apply {
            color = android.graphics.Color.LTGRAY
            style = Paint.Style.STROKE
            strokeWidth = 0.5f
        }
        val boldBodyPaint = Paint().apply {
            color = android.graphics.Color.BLACK
            textSize = 9f
            isFakeBoldText = true
        }

        canvas.drawRect(20f, y, (pageWidth - 20).toFloat(), y + 36f, summaryBgPaint)
        canvas.drawRect(20f, y, (pageWidth - 20).toFloat(), y + 36f, summaryBorderPaint)

        canvas.drawText("Cash Sales: ₱${String.format(Locale.US, "%.2f", totalCash)}", 30f, y + 15f, bodyPaint)
        canvas.drawText("QR Sales: ₱${String.format(Locale.US, "%.2f", totalQr)}", 160f, y + 15f, bodyPaint)
        canvas.drawText("Card Sales: ₱${String.format(Locale.US, "%.2f", totalCard)}", 290f, y + 15f, bodyPaint)
        canvas.drawText("Overall Total: ₱${String.format(Locale.US, "%.2f", totalRevenue)}", 420f, y + 15f, boldBodyPaint)

        canvas.drawText("Total Transactions: ${orders.size}", 30f, y + 29f, subtitlePaint)
        y += 45f

        val dateHeaderBgPaint = Paint().apply {
            color = android.graphics.Color.rgb(0xDC, 0xE6, 0xF1)
            style = Paint.Style.FILL
        }
        val dateHeaderTextPaint = Paint().apply {
            color = android.graphics.Color.rgb(0x1F, 0x49, 0x7D)
            textSize = 9.5f
            isFakeBoldText = true
        }
        val subtotalBgPaint = Paint().apply {
            color = android.graphics.Color.rgb(0xEA, 0xEE, 0xF3)
            style = Paint.Style.FILL
        }

        canvas.drawRect(20f, y, (pageWidth - 20).toFloat(), y + 18f, headerBgPaint)
        canvas.drawText("ID", 25f, y + 13f, headerTextPaint)
        canvas.drawText("Customer", 55f, y + 13f, headerTextPaint)
        canvas.drawText("Date & Time", 145f, y + 13f, headerTextPaint)
        canvas.drawText("Items Summary", 260f, y + 13f, headerTextPaint)
        canvas.drawText("Total", 440f, y + 13f, headerTextPaint)
        canvas.drawText("Method", 500f, y + 13f, headerTextPaint)
        y += 18f

        val groupedByDate = orders.groupBy { extractCalendarDate(it.timestamp) }
            .toSortedMap(compareByDescending { it })

        var globalOrderCounter = 1

        groupedByDate.forEach { (dateStr, dayOrders) ->
            if (y > pageHeight - 65f) newPage()

            // Date Group Header
            canvas.drawRect(20f, y, (pageWidth - 20).toFloat(), y + 16f, dateHeaderBgPaint)
            canvas.drawText("📅 Date: $dateStr (${dayOrders.size} Transactions)", 25f, y + 12f, dateHeaderTextPaint)
            y += 18f

            dayOrders.forEach { o ->
                if (y > pageHeight - 35f) newPage()
                canvas.drawText(globalOrderCounter++.toString(), 25f, y + 12f, bodyPaint)
                canvas.drawText(o.customerName.take(12), 55f, y + 12f, bodyPaint)
                canvas.drawText(o.timestamp.take(17), 145f, y + 12f, bodyPaint)
                canvas.drawText(o.itemsSummary.take(28), 260f, y + 12f, bodyPaint)
                canvas.drawText("₱${String.format(Locale.US, "%.2f", o.total)}", 440f, y + 12f, bodyPaint)
                canvas.drawText(o.paymentMethod, 500f, y + 12f, bodyPaint)
                y += 16f
                canvas.drawLine(20f, y, (pageWidth - 20).toFloat(), y, linePaint)
            }

            // Daily Subtotal Row
            if (y > pageHeight - 35f) newPage()
            val dayTotal = dayOrders.sumOf { it.total }
            canvas.drawRect(20f, y, (pageWidth - 20).toFloat(), y + 16f, subtotalBgPaint)
            canvas.drawText("Daily Subtotal ($dateStr):", 260f, y + 12f, boldBodyPaint)
            canvas.drawText("₱${String.format(Locale.US, "%.2f", dayTotal)}", 440f, y + 12f, boldBodyPaint)
            y += 22f
        }

        pdfDocument.finishPage(page)
        pdfDocument.writeTo(outputStream)
        pdfDocument.close()
    }
}

// 3. MAIN ACTIVITY
val PosAccentOptionSaver = Saver<PosAccentOption, String>(
    save = { it.name },
    restore = { name -> parsePosAccentOption(name) }
)

val PosModeOptionSaver = Saver<PosModeOption, String>(
    save = { it.name },
    restore = { name -> parsePosModeOption(name) }
)

class MainActivity : ComponentActivity() {
    private lateinit var dbHelper: DatabaseHelper
    private lateinit var prefsManager: AppPreferencesManager
    private var networkCallback: ConnectivityManager.NetworkCallback? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        dbHelper = DatabaseHelper(this)
        prefsManager = AppPreferencesManager(this)

        if (prefsManager.isAutoBackupEnabled()) {
            AutoBackupScheduler.scheduleBackup(this)
        }

        if (prefsManager.isCloudSyncEnabled()) {
            android.util.Log.d("AutoSync", "[Lifecycle] App startup: Cloud sync enabled. Registering periodic & immediate background sync...")
            com.example.infusion_pos.sync.SyncScheduler.schedulePeriodicSync(this)
            com.example.infusion_pos.sync.SyncScheduler.scheduleImmediateSync(this)
        } else {
            android.util.Log.d("AutoSync", "[Lifecycle] App startup: Cloud sync is disabled in preferences.")
        }

        setupNetworkConnectivityObserver()

        lifecycleScope.launch(kotlinx.coroutines.Dispatchers.IO) {
            if (prefsManager.isCloudSyncEnabled()) {
                dbHelper.syncUnsyncedOrdersToCloud(this@MainActivity)
            }
            dbHelper.checkAndTriggerLowStockNotifications(this@MainActivity)
        }

        setContent {
            var currentUser by rememberSaveable(stateSaver = UserSaver) { mutableStateOf(prefsManager.getUserSession()) }
            var uiScale by rememberSaveable { mutableFloatStateOf(prefsManager.getUiScale()) }
            var selectedAccent by rememberSaveable(stateSaver = PosAccentOptionSaver) { mutableStateOf(prefsManager.getThemeAccent()) }
            var selectedMode by rememberSaveable(stateSaver = PosModeOptionSaver) { mutableStateOf(prefsManager.getThemeMode()) }
            var customAccentHex by rememberSaveable { mutableStateOf(prefsManager.getCustomAccentColorHex()) }
            var inFlightThemeUntil by remember { mutableLongStateOf(0L) }

            InfusionCafe_POSTheme(accentOption = selectedAccent, modeOption = selectedMode, customAccentHex = customAccentHex) {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    val activeUser = currentUser
                    if (activeUser == null) {
                        LoginScreen(
                            dbHelper = dbHelper,
                            uiScale = uiScale,
                            onLoginSuccess = { loggedInUser ->
                                prefsManager.saveUserSession(loggedInUser)
                                currentUser = loggedInUser
                                selectedAccent = loggedInUser.themeAccent
                                selectedMode = loggedInUser.themeMode
                                prefsManager.saveThemePreferences(selectedAccent, selectedMode, uiScale, customAccentHex)
                            }
                        )
                    } else {
                        InfusionPosApp(
                            dbHelper = dbHelper,
                            prefsManager = prefsManager,
                            currentUser = activeUser,
                            onLogout = {
                                prefsManager.clearUserSession()
                                prefsManager.clearActiveCart()
                                currentUser = null
                            },
                            uiScale = uiScale,
                            onUiScaleChange = { scale ->
                                uiScale = scale
                                prefsManager.saveThemePreferences(selectedAccent, selectedMode, scale, customAccentHex)
                            },
                            selectedAccent = selectedAccent,
                            customAccentHex = customAccentHex,
                            onCustomAccentHexChange = { hex ->
                                customAccentHex = hex
                                prefsManager.setCustomAccentColorHex(hex)
                            },
                            onAccentChange = { accent ->
                                inFlightThemeUntil = System.currentTimeMillis() + 8000L
                                selectedAccent = accent
                                prefsManager.saveThemePreferences(accent, selectedMode, uiScale, customAccentHex)
                                val user = currentUser
                                if (user != null) {
                                    val updatedUser = user.copy(themeAccent = accent)
                                    currentUser = updatedUser
                                    prefsManager.saveUserSession(updatedUser)
                                    dbHelper.updateUserTheme(user.id, accent, selectedMode)
                                }
                            },
                            selectedMode = selectedMode,
                            onModeChange = { mode ->
                                inFlightThemeUntil = System.currentTimeMillis() + 8000L
                                selectedMode = mode
                                prefsManager.saveThemePreferences(selectedAccent, mode, uiScale, customAccentHex)
                                val user = currentUser
                                if (user != null) {
                                    val updatedUser = user.copy(themeMode = mode)
                                    currentUser = updatedUser
                                    prefsManager.saveUserSession(updatedUser)
                                    dbHelper.updateUserTheme(user.id, selectedAccent, mode)
                                }
                            },
                            inFlightThemeUntil = inFlightThemeUntil
                        )
                    }
                }
            }
        }
    }

    private fun setupNetworkConnectivityObserver() {
        try {
            val cm = getSystemService(CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return
            val builder = android.net.NetworkRequest.Builder()
                .addCapability(android.net.NetworkCapabilities.NET_CAPABILITY_INTERNET)

            networkCallback = object : ConnectivityManager.NetworkCallback() {
                override fun onAvailable(network: android.net.Network) {
                    android.util.Log.d("AutoSync", "[Event Watcher] Network re-connected! Triggering automatic cloud sync...")
                    if (prefsManager.isCloudSyncEnabled()) {
                        dbHelper.syncUnsyncedOrdersToCloud(this@MainActivity)
                        com.example.infusion_pos.sync.SyncScheduler.scheduleImmediateSync(this@MainActivity)
                    }
                }

                override fun onLost(network: android.net.Network) {
                    android.util.Log.d("AutoSync", "[Event Watcher] Network connection lost. POS operating in offline cache mode.")
                }
            }

            networkCallback?.let { cm.registerNetworkCallback(builder.build(), it) }
            android.util.Log.d("AutoSync", "[Lifecycle] Network connectivity observer registered successfully.")
        } catch (e: Exception) {
            android.util.Log.e("AutoSync", "[Lifecycle] Error setting up network observer", e)
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
    }

    override fun onDestroy() {
        super.onDestroy()
        try {
            networkCallback?.let {
                val cm = getSystemService(CONNECTIVITY_SERVICE) as? ConnectivityManager
                cm?.unregisterNetworkCallback(it)
            }
        } catch (_: Exception) {}
    }
}

// Reusable Search Bar Component: Samsung One UI Specification (48dp height, CircleShape, surfaceVariant background, 2dp elevation)
@Composable
fun PosSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholderText: String,
    uiScale: Float,
    modifier: Modifier = Modifier,
    searchBarHeight: androidx.compose.ui.unit.Dp = (36 * uiScale).dp,
    fontSize: TextUnit = (12.5 * uiScale).sp,
    onClose: (() -> Unit)? = null
) {
    val interactionSource = remember { MutableInteractionSource() }
    val shape = CircleShape
    var hasHadFocus by remember { mutableStateOf(false) }

    BasicTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = modifier
            .height(searchBarHeight)
            .shadow(elevation = (1 * uiScale).dp, shape = shape)
            .onFocusChanged { focusState ->
                if (focusState.isFocused) {
                    hasHadFocus = true
                } else if (hasHadFocus && query.isEmpty()) {
                    onClose?.invoke()
                }
            },
        singleLine = true,
        textStyle = TextStyle(
            fontSize = fontSize,
            color = MaterialTheme.colorScheme.onSurface
        ),
        interactionSource = interactionSource,
        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary)
    ) { innerTextField ->
        OutlinedTextFieldDefaults.DecorationBox(
            value = query,
            innerTextField = innerTextField,
            enabled = true,
            singleLine = true,
            visualTransformation = VisualTransformation.None,
            interactionSource = interactionSource,
            placeholder = {
                Text(
                    text = placeholderText,
                    fontSize = fontSize,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            },
            leadingIcon = {
                Icon(
                    painter = painterResource(id = R.drawable.sharp_search_24),
                    contentDescription = "Search",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size((16 * uiScale).dp)
                )
            },
            trailingIcon = {
                if (query.isNotEmpty() || onClose != null) {
                    IconButton(
                        onClick = {
                            if (query.isNotEmpty()) {
                                onQueryChange("")
                            }
                            onClose?.invoke()
                        },
                        modifier = Modifier.size((24 * uiScale).dp)
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_clear_24),
                            contentDescription = if (query.isNotEmpty()) "Clear search" else "Close search",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size((16 * uiScale).dp)
                        )
                    }
                }
            },
            contentPadding = PaddingValues(
                start = (10 * uiScale).dp,
                end = (8 * uiScale).dp,
                top = 0.dp,
                bottom = 0.dp
            ),
            container = {
                OutlinedTextFieldDefaults.Container(
                    enabled = true,
                    isError = false,
                    interactionSource = interactionSource,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
                        unfocusedBorderColor = Color.Transparent,
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant
                    ),
                    shape = shape
                )
            }
        )
    }
}

// 4. MAIN UI APP
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InfusionPosApp(
    dbHelper: DatabaseHelper,
    prefsManager: AppPreferencesManager,
    currentUser: User,
    onLogout: () -> Unit,
    uiScale: Float,
    onUiScaleChange: (Float) -> Unit,
    selectedAccent: PosAccentOption,
    customAccentHex: String = "2F855A",
    onCustomAccentHexChange: (String) -> Unit = {},
    onAccentChange: (PosAccentOption) -> Unit,
    selectedMode: PosModeOption,
    onModeChange: (PosModeOption) -> Unit,
    inFlightThemeUntil: Long = 0L
) {
    val context = LocalContext.current
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    val tabHistory = rememberSaveable(saver = androidx.compose.runtime.saveable.listSaver(
        save = { it.toList() },
        restore = { androidx.compose.runtime.mutableStateListOf<Int>().apply { addAll(it) } }
    )) { androidx.compose.runtime.mutableStateListOf(0) }
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    var systemNotificationMessage by remember { mutableStateOf<String?>(null) }
    var isRefreshing by remember { mutableStateOf(false) }

    LaunchedEffect(systemNotificationMessage) {
        if (systemNotificationMessage != null) {
            delay(2500.milliseconds)
            systemNotificationMessage = null
        }
    }

    fun showNotification(message: String) {
        systemNotificationMessage = message
    }

    val cartItems = rememberSaveable(saver = CartItemListSaver) {
        mutableStateListOf<CartItem>().apply {
            addAll(prefsManager.getActiveCart())
        }
    }
    var productList by remember { mutableStateOf<List<Product>>(emptyList()) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedVariantProduct by remember { mutableStateOf<Product?>(null) }
    var showSaveTabDialog by rememberSaveable { mutableStateOf(false) }
    var showExitAppDialog by rememberSaveable { mutableStateOf(false) }
    var showLogoutConfirmationDialog by rememberSaveable { mutableStateOf(false) }
    var showPayDialog by rememberSaveable { mutableStateOf(false) }
    var customerNameInput by rememberSaveable { mutableStateOf(prefsManager.getActiveCustomerName()) }
    var editingPendingOrderId by rememberSaveable { mutableStateOf<Int?>(null) }
    var refreshTrigger by rememberSaveable { mutableIntStateOf(0) }
    var enablePastelTileAccents by rememberSaveable { mutableStateOf(prefsManager.isPastelTileAccentsEnabled()) }
    val soundManager = remember { SoundManager(context) }
    var soundEffectsEnabled by rememberSaveable { mutableStateOf(prefsManager.getSoundEffectsEnabled()) }
    var settingsSubScreen by rememberSaveable { mutableStateOf("MAIN") }
    var testSoundTriggerCount by remember { mutableIntStateOf(0) }
    var testVibrationTriggerCount by remember { mutableIntStateOf(0) }

    var lastLocalSaveTimestamp by remember { mutableLongStateOf(0L) }
    var knownPendingOrderIds by remember { mutableStateOf<Set<Int>>(emptySet()) }

    LaunchedEffect(refreshTrigger) {
        withContext(kotlinx.coroutines.Dispatchers.IO) {
            val prods = dbHelper.getAllProducts()
            val currentPendingOrders = dbHelper.getPendingOrders()
            val currentIds = currentPendingOrders.map { it.id }.toSet()
            val timeSinceLocalSave = System.currentTimeMillis() - lastLocalSaveTimestamp

            withContext(kotlinx.coroutines.Dispatchers.Main) {
                productList = prods
                if (knownPendingOrderIds.isNotEmpty() && (currentIds - knownPendingOrderIds).isNotEmpty() && timeSinceLocalSave > 3000) {
                    val newOrder = currentPendingOrders.find { it.id in (currentIds - knownPendingOrderIds) }
                    val custName = newOrder?.customerName ?: "Customer"
                    showNotification("🔔 New pending order received for $custName from another device!")
                    if (prefsManager.getSoundEffectsEnabled() && prefsManager.isSoundOnSaveEnabled()) {
                        soundManager.playSound(
                            prefsManager.getSelectedSoundChoice(),
                            prefsManager.getCustomSoundUri(),
                            prefsManager.getSoundVolume(),
                            true
                        )
                        soundManager.vibrateDevice(300)
                    }
                }
                knownPendingOrderIds = currentIds
            }
        }
    }

    LaunchedEffect(cartItems.toList(), customerNameInput) {
        prefsManager.saveActiveCart(cartItems, customerNameInput)
    }

    val currentAccentState by rememberUpdatedState(selectedAccent)
    val currentModeState by rememberUpdatedState(selectedMode)
    val currentOnAccentChange by rememberUpdatedState(onAccentChange)
    val currentOnModeChange by rememberUpdatedState(onModeChange)
    val currentActiveUser by rememberUpdatedState(currentUser)

    data class IncomingOrderAlertData(
        val orderId: Int,
        val customerName: String,
        val cashierName: String,
        val stationName: String,
        val total: Double
    )

    var activeOrderBanner by remember { mutableStateOf<IncomingOrderAlertData?>(null) }
    val alertedOrderKeys = remember { mutableSetOf<String>() }
    val currentDeviceId = remember { prefsManager.getDeviceId() }

    fun triggerIncomingOrderAlert(
        orderId: Int,
        customerName: String,
        cashierName: String,
        stationName: String,
        total: Double,
        createdByDeviceId: String
    ) {
        if (createdByDeviceId.isNotBlank() && createdByDeviceId == currentDeviceId) {
            return
        }

        val alertKey = if (orderId > 0) "ORDER_$orderId" else "ORDER_${customerName}_${total}"
        if (alertedOrderKeys.contains(alertKey)) {
            return
        }
        alertedOrderKeys.add(alertKey)

        if (prefsManager.isMultiDeviceOrderAlertsEnabled()) {
            if (prefsManager.getSoundEffectsEnabled()) {
                soundManager.playSound(
                    prefsManager.getSelectedSoundChoice(),
                    prefsManager.getCustomSoundUri(),
                    prefsManager.getSoundVolume(),
                    true
                )
            }
            soundManager.vibrateDevice(
                durationMs = 250,
                isAction = true,
                prefsManager = prefsManager
            )

            // In-app floating popup banner disabled per user request.
            // Alerts are delivered via Android System Notification & Top App Bar Pending Pill badge.

            OrderNotificationHelper.showPendingOrderNotification(
                context = context,
                orderId = orderId,
                customerName = customerName,
                cashierName = cashierName,
                stationName = stationName,
                total = total
            )
        }
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.RequestPermission()
    ) { _ -> }

    LaunchedEffect(Unit) {
        OrderNotificationHelper.createNotificationChannel(context)
        if (prefsManager.isBackgroundSyncEnabled()) {
            com.example.infusion_pos.sync.OrderBackgroundService.startService(context)
        }
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            if (androidx.core.content.ContextCompat.checkSelfPermission(
                    context,
                    android.Manifest.permission.POST_NOTIFICATIONS
                ) != android.content.pm.PackageManager.PERMISSION_GRANTED
            ) {
                notificationPermissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    val activity = context as? android.app.Activity

    val isUdpEnabled = prefsManager.isUdpBroadcastEnabled()
    DisposableEffect(isUdpEnabled, currentDeviceId) {
        if (!isUdpEnabled) return@DisposableEffect onDispose {}

        com.example.infusion_pos.sync.OrderBroadcastManager.startListening(
            context = context,
            currentDeviceId = currentDeviceId
        ) { order ->
            scope.launch(kotlinx.coroutines.Dispatchers.IO) {
                dbHelper.insertOrUpdatePendingOrder(order)
                withContext(kotlinx.coroutines.Dispatchers.Main) {
                    refreshTrigger++
                    triggerIncomingOrderAlert(
                        orderId = order.id,
                        customerName = order.customerName,
                        cashierName = order.cashierName,
                        stationName = order.stationName,
                        total = order.total,
                        createdByDeviceId = order.createdByDeviceId
                    )
                }
            }
        }

        onDispose {
            com.example.infusion_pos.sync.OrderBroadcastManager.stopListening()
        }
    }

    val isCloudSyncEnabled = prefsManager.isCloudSyncEnabled()
    val storeId = prefsManager.getStoreId().ifBlank { "STORE_MAIN_01" }

    DisposableEffect(isCloudSyncEnabled, storeId) {
        if (!isCloudSyncEnabled) return@DisposableEffect onDispose {}

        val pReg = com.example.infusion_pos.sync.FirestoreSyncManager.listenToProductsRealtime(storeId) { cloudProducts ->
            scope.launch(kotlinx.coroutines.Dispatchers.IO) {
                if (cloudProducts.isEmpty() && dbHelper.getAllProducts().isNotEmpty()) {
                    dbHelper.syncAllSetupToCloud(context)
                } else {
                    dbHelper.syncProductsFromCloud(cloudProducts)
                }
                withContext(kotlinx.coroutines.Dispatchers.Main) {
                    refreshTrigger++
                }
            }
        }
        val cReg = com.example.infusion_pos.sync.FirestoreSyncManager.listenToCategoriesRealtime(storeId) { cloudCategories ->
            scope.launch(kotlinx.coroutines.Dispatchers.IO) {
                if (cloudCategories.isEmpty() && dbHelper.getCategories().isNotEmpty()) {
                    dbHelper.syncAllSetupToCloud(context)
                } else {
                    dbHelper.syncCategoriesFromCloud(cloudCategories)
                }
                withContext(kotlinx.coroutines.Dispatchers.Main) {
                    refreshTrigger++
                }
            }
        }
        val iReg = com.example.infusion_pos.sync.FirestoreSyncManager.listenToInventoryRealtime(storeId) { cloudInventory ->
            scope.launch(kotlinx.coroutines.Dispatchers.IO) {
                dbHelper.syncInventoryFromCloud(cloudInventory)
                withContext(kotlinx.coroutines.Dispatchers.Main) {
                    refreshTrigger++
                }
            }
        }
        val oReg = com.example.infusion_pos.sync.FirestoreSyncManager.listenToOrdersRealtime(storeId) { cloudOrders ->
            scope.launch(kotlinx.coroutines.Dispatchers.IO) {
                if (cloudOrders.isEmpty() && dbHelper.getOrderHistory().isNotEmpty()) {
                    dbHelper.syncAllOrderHistoryToFirebase(context)
                } else {
                    dbHelper.syncOrdersFromCloud(cloudOrders)
                    if (dbHelper.getOrderHistory().any { !it.isSynced || it.cloudId.isBlank() }) {
                        dbHelper.syncAllOrderHistoryToFirebase(context)
                    }
                }
                withContext(kotlinx.coroutines.Dispatchers.Main) {
                    refreshTrigger++
                }
            }
        }
        val poReg = com.example.infusion_pos.sync.FirestoreSyncManager.listenToPendingOrdersRealtime(storeId) { cloudPendingOrders ->
            scope.launch(kotlinx.coroutines.Dispatchers.IO) {
                dbHelper.syncPendingOrdersFromCloud(cloudPendingOrders)
                withContext(kotlinx.coroutines.Dispatchers.Main) {
                    refreshTrigger++
                    for (po in cloudPendingOrders) {
                        if (po.createdByDeviceId.isNotBlank() && po.createdByDeviceId != currentDeviceId) {
                            triggerIncomingOrderAlert(
                                orderId = po.id,
                                customerName = po.customerName,
                                cashierName = po.cashierName,
                                stationName = po.stationName,
                                total = po.total,
                                createdByDeviceId = po.createdByDeviceId
                            )
                        }
                    }
                }
            }
        }
        val bReg = com.example.infusion_pos.sync.FirestoreSyncManager.listenToRecipeBOMRealtime(storeId) { cloudRecipeBOM ->
            scope.launch(kotlinx.coroutines.Dispatchers.IO) {
                dbHelper.syncRecipeBOMFromCloud(cloudRecipeBOM)
                withContext(kotlinx.coroutines.Dispatchers.Main) {
                    refreshTrigger++
                }
            }
        }
        val uReg = com.example.infusion_pos.sync.FirestoreSyncManager.listenToUsersRealtime(storeId) { cloudUsers ->
            scope.launch(kotlinx.coroutines.Dispatchers.IO) {
                dbHelper.syncUsersFromCloud(cloudUsers)
                withContext(kotlinx.coroutines.Dispatchers.Main) {
                    if (currentActiveUser.username != "admin") {
                        if (!dbHelper.userExists(currentActiveUser.username)) {
                            onLogout()
                        }
                    }
                    val myCloudUser = cloudUsers.find { it.username.equals(currentActiveUser.username, ignoreCase = true) }
                    if (myCloudUser != null && System.currentTimeMillis() >= inFlightThemeUntil && myCloudUser.themeAccent.isNotBlank() && myCloudUser.themeMode.isNotBlank()) {
                        val cloudAccent = parsePosAccentOption(myCloudUser.themeAccent)
                        val cloudMode = parsePosModeOption(myCloudUser.themeMode)
                        if (cloudAccent != currentAccentState) {
                            currentOnAccentChange(cloudAccent)
                        }
                        if (cloudMode != currentModeState) {
                            currentOnModeChange(cloudMode)
                        }
                    }
                    refreshTrigger++
                }
            }
        }

        onDispose {
            pReg.remove()
            cReg.remove()
            iReg.remove()
            oReg.remove()
            poReg.remove()
            bReg.remove()
            uReg.remove()
        }
    }

    LaunchedEffect(refreshTrigger) {
        productList = dbHelper.getAllProducts()
    }



    fun getCartSummary(items: List<CartItem>): String {
        return items.joinToString(", ") { cartItem -> "${cartItem.name} (${cartItem.variant}) x${cartItem.qty}" }
    }

    fun getRawCartString(items: List<CartItem>): String {
        return items.joinToString(",") { cartItem -> "${cartItem.id}:${cartItem.qty}:${cartItem.variant}" }
    }

    fun addToCart(product: Product, variant: String, price: Double) {
        soundManager.vibrateDevice(isTouch = true, prefsManager = prefsManager)
        val existing = cartItems.find { cartItem -> cartItem.id == product.id && cartItem.variant == variant }
        if (existing != null) {
            val index = cartItems.indexOf(existing)
            cartItems[index] = existing.copy(qty = existing.qty + 1)
        } else {
            cartItems.add(CartItem(product.id, product.name, variant, 1, price))
        }
    }

    fun loadPendingOrderToCheckout(order: PendingOrder) {
        soundManager.vibrateDevice(isTouch = true, prefsManager = prefsManager)
        cartItems.clear()
        val parts = order.rawCart.split(",")
        for (part in parts) {
            val sub = part.split(":")
            if (sub.size >= 2) {
                val pId = sub[0].toIntOrNull() ?: 0
                val qty = sub[1].toIntOrNull() ?: 1
                val variant = if (sub.size >= 3) sub[2] else "Hot"
                val product = productList.find { it.id == pId }
                if (product != null) {
                    val price = if (variant == "Hot") product.hotPrice else product.icedPrice
                    cartItems.add(CartItem(product.id, product.name, variant, qty, price))
                }
            }
        }
        customerNameInput = order.customerName
        editingPendingOrderId = order.id
        selectedTab = 0
        showPayDialog = true
        refreshTrigger++
    }

    fun editPendingOrderInCheckout(order: PendingOrder) {
        cartItems.clear()
        val parts = order.rawCart.split(",")
        for (part in parts) {
            val sub = part.split(":")
            if (sub.size >= 2) {
                val pId = sub[0].toIntOrNull() ?: 0
                val qty = sub[1].toIntOrNull() ?: 1
                val variant = if (sub.size >= 3) sub[2] else "Hot"
                val product = productList.find { it.id == pId }
                if (product != null) {
                    val price = if (variant == "Hot") product.hotPrice else product.icedPrice
                    cartItems.add(CartItem(product.id, product.name, variant, qty, price))
                }
            }
        }
        customerNameInput = order.customerName
        editingPendingOrderId = order.id
        selectedTab = 0
        refreshTrigger++
    }

    val allTabs = listOf(
        "Checkout",
        "Pending",
        "Order History",
        "Inventory",
        "BOM",
        "Settings"
    )

    // Role-based visible tabs: Cashiers see only Checkout, Pending, and Order History
    val visibleTabs = if (currentUser.role == "Cashier") {
        listOf("Checkout", "Pending", "Order History")
    } else {
        allTabs
    }

    LaunchedEffect(activity?.intent, activity?.intent?.getStringExtra("TARGET_SCREEN")) {
        val currentIntent = activity?.intent
        val target = currentIntent?.getStringExtra("TARGET_SCREEN")
        if (target != null) {
            val targetTabName = when (target) {
                "PENDING" -> "Pending"
                "INVENTORY" -> "Inventory"
                else -> null
            }
            if (targetTabName != null) {
                val targetIndex = visibleTabs.indexOf(targetTabName)
                if (targetIndex >= 0) {
                    selectedTab = targetIndex
                    if (tabHistory.isEmpty() || tabHistory.last() != targetIndex) {
                        tabHistory.add(targetIndex)
                    }
                }
            }
            currentIntent.removeExtra("TARGET_SCREEN")
        }
    }

    val activeTabName = visibleTabs.getOrElse(selectedTab) { visibleTabs.first() }

    val topBarTitle = when (activeTabName) {
        "Order History" -> "Order History"
        "Checkout", "Pos Checkout" -> "Checkout"
        "Pending", "Pending Orders" -> "Pending"
        "BOM", "Recipe & Packaging BOM", "Bill of Materials" -> "BOM"
        "Inventory" -> "Inventory"
        "Settings" -> {
            if (settingsSubScreen != "MAIN") {
                when (settingsSubScreen) {
                    "USERS" -> "User Management"
                    "ADD_USER" -> "Add User"
                    "EDIT_USER" -> "Edit User"
                    "PRODUCT_HUB" -> "Product Management"
                    "CATEGORIES" -> "Category Management"
                    "PRODUCTS" -> "Product Management"
                    "EXPORT" -> "Reports"
                    "AUTO_BACKUP" -> "Automatic Backup"
                    "CLOUD_SYNC" -> "Cloud Sync"
                    "PRINTER" -> "Receipt Thermal Printer"
                    "CONNECTIONS" -> "Connections"
                    "APPEARANCE" -> "Appearance"
                    "COLOR_PICKER" -> "Custom Color Picker"
                    "NOTIFICATION_SOUND" -> "Sound and Vibrations"
                    "SOUND_SELECTION" -> "Notification Sound"
                    "NOTIFICATION_VIBRATION" -> "Notification Vibration"
                    "SYSTEM_VIBRATION", "HAPTIC_TRIGGERS" -> "System Vibration"
                    "MULTI_DEVICE_ALERTS" -> "Multi-Device Order Alerts"
                    "ABOUT" -> "About"
                    "SOFTWARE_UPDATE" -> "Software Update"
                    else -> "Settings"
                }
            } else {
                "Settings"
            }
        }
        else -> activeTabName.removePrefix("Infusion Café POS — ")
    }

    fun popBackNavigation(): Boolean {
        return when {
            drawerState.isOpen -> {
                scope.launch { drawerState.close() }
                true
            }
            showPayDialog -> {
                if (editingPendingOrderId != null) {
                    cartItems.clear()
                    customerNameInput = ""
                    editingPendingOrderId = null
                }
                showPayDialog = false
                true
            }
            showSaveTabDialog -> {
                showSaveTabDialog = false
                true
            }
            selectedVariantProduct != null -> {
                selectedVariantProduct = null
                true
            }
            activeTabName == "Settings" && settingsSubScreen != "MAIN" -> {
                settingsSubScreen = when (settingsSubScreen) {
                    "AUTO_BACKUP" -> "EXPORT"
                    "ADD_USER", "EDIT_USER" -> "USERS"
                    "COLOR_PICKER" -> "APPEARANCE"
                    "PRINTER", "CLOUD_SYNC" -> "CONNECTIONS"
                    "CATEGORIES", "PRODUCTS" -> "PRODUCT_HUB"
                    "SOFTWARE_UPDATE" -> "ABOUT"
                    "PRODUCT_HUB" -> "MAIN"
                    "CONNECTIONS" -> "MAIN"
                    "SOUND_SELECTION", "NOTIFICATION_VIBRATION", "SYSTEM_VIBRATION", "HAPTIC_TRIGGERS", "MULTI_DEVICE_ALERTS" -> "NOTIFICATION_SOUND"
                    else -> "MAIN"
                }
                true
            }
            tabHistory.size > 1 -> {
                tabHistory.removeAt(tabHistory.lastIndex)
                selectedTab = tabHistory.last()
                true
            }
            else -> false
        }
    }

    val canGoBack = drawerState.isOpen ||
            showPayDialog ||
            showSaveTabDialog ||
            selectedVariantProduct != null ||
            (activeTabName == "Settings" && settingsSubScreen != "MAIN") ||
            tabHistory.size > 1

    val showBackInTopBar = drawerState.isOpen ||
            showPayDialog ||
            showSaveTabDialog ||
            selectedVariantProduct != null ||
            (activeTabName == "Settings" && settingsSubScreen != "MAIN")

    var clearHistoryTriggerCount by remember { mutableIntStateOf(0) }
    var addStaffTriggerCount by remember { mutableIntStateOf(0) }
    var addCategoryTriggerCount by remember { mutableIntStateOf(0) }
    var addProductTriggerCount by remember { mutableIntStateOf(0) }
    var addInventoryItemTriggerCount by remember { mutableIntStateOf(0) }
    var exportBomTemplateTriggerCount by remember { mutableIntStateOf(0) }
    var importBomExcelTriggerCount by remember { mutableIntStateOf(0) }

    BackHandler(enabled = true) {
        if (showExitAppDialog) {
            showExitAppDialog = false
        } else if (canGoBack) {
            popBackNavigation()
        } else {
            showExitAppDialog = true
        }
    }

    InfusionCafe_POSTheme(accentOption = selectedAccent, modeOption = selectedMode, customAccentHex = customAccentHex) {
        ModalNavigationDrawer(
            drawerState = drawerState,
            drawerContent = {
                ModalDrawerSheet(
                    drawerContainerColor = MaterialTheme.colorScheme.surface,
                    drawerContentColor = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier
                        .width((280 * uiScale).dp.coerceIn(260.dp, 320.dp))
                        .statusBarsPadding()
                        .navigationBarsPadding()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState())
                            .padding(16.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            ShopLogoImage(
                                modifier = Modifier.size(36.dp),
                                contentDescription = "Shop Logo",
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Infusion Café",
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleLarge
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))

                        // Logged-in User Profile Banner
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                            modifier = Modifier.fillMaxWidth(),
                            shape = com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        painter = painterResource(id = R.drawable.person),
                                        contentDescription = "User",
                                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.size((16 * uiScale).dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = currentUser.fullName,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = (13 * uiScale).sp,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                                Text(
                                    text = "Role: ${currentUser.role} | @${currentUser.username}",
                                    fontSize = (11 * uiScale).sp,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        Spacer(modifier = Modifier.height(8.dp))

                        visibleTabs.forEachIndexed { index, title ->
                            val tabIconRes = when (title) {
                                "Checkout" -> R.drawable.lists
                                "Pending" -> R.drawable.pending_actions
                                "Order History" -> R.drawable.history
                                "Inventory" -> R.drawable.inventory
                                "BOM", "Recipe & Packaging BOM" -> R.drawable.menu_book
                                "Settings" -> R.drawable.baseline_settings_24
                                else -> R.drawable.lists
                            }

                            NavigationDrawerItem(
                                label = {
                                    Text(
                                        text = title,
                                        style = if (selectedTab == index) MaterialTheme.typography.titleSmall else MaterialTheme.typography.bodyMedium
                                    )
                                },
                                icon = {
                                    Icon(
                                        painter = painterResource(id = tabIconRes),
                                        contentDescription = title,
                                        modifier = Modifier.size(20.dp)
                                    )
                                },
                                selected = selectedTab == index,
                                onClick = {
                                    if (selectedTab != index) {
                                        if (tabHistory.lastOrNull() != index) {
                                            tabHistory.add(index)
                                        }
                                        selectedTab = index
                                    }
                                    scope.launch { drawerState.close() }
                                },
                                shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape,
                                colors = NavigationDrawerItemDefaults.colors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedIconColor = MaterialTheme.colorScheme.onPrimary,
                                    selectedTextColor = MaterialTheme.colorScheme.onPrimary,
                                    unselectedContainerColor = Color.Transparent,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurface,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                modifier = Modifier.padding(vertical = 4.dp).height((48 * uiScale).dp)
                            )
                        }

                        Spacer(modifier = Modifier.weight(1f))
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        Spacer(modifier = Modifier.height(8.dp))

                        Button(
                            onClick = {
                                scope.launch { drawerState.close() }
                                showLogoutConfirmationDialog = true
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = PaletteRed),
                            shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape,
                            modifier = Modifier.fillMaxWidth().height((48 * uiScale).dp)
                        ) {
                            Text("Logout", color = Color.White, fontWeight = FontWeight.Bold, fontSize = (13 * uiScale).sp)
                        }
                    }
                }
            }
        ) {
            Scaffold(
                topBar = {
                    Surface(
                        color = MaterialTheme.colorScheme.background,
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(top = (4 * uiScale).dp, bottom = (0 * uiScale).dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height((56 * uiScale).dp)
                                .padding(horizontal = (8 * uiScale).dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val navIconColor = MaterialTheme.colorScheme.onBackground

                            Box(modifier = Modifier.padding(start = (4 * uiScale).dp)) {
                                if (showBackInTopBar && !drawerState.isOpen) {
                                    IconButton(
                                        onClick = { popBackNavigation() },
                                        modifier = Modifier.size((40 * uiScale).dp)
                                    ) {
                                        Icon(
                                            painter = painterResource(id = R.drawable.arrow_back_new),
                                            contentDescription = "Back",
                                            tint = navIconColor,
                                            modifier = Modifier.size((24 * uiScale).dp)
                                        )
                                    }
                                } else {
                                    IconButton(
                                        onClick = { scope.launch { drawerState.open() } },
                                        modifier = Modifier.size((40 * uiScale).dp)
                                    ) {
                                        Canvas(modifier = Modifier.size((24 * uiScale).dp)) {
                                            val stroke = (2.2f * uiScale).dp.toPx()
                                            val w = size.width
                                            val h = size.height
                                            drawLine(navIconColor, Offset(0f, h * 0.22f), Offset(w, h * 0.22f), strokeWidth = stroke)
                                            drawLine(navIconColor, Offset(0f, h * 0.50f), Offset(w, h * 0.50f), strokeWidth = stroke)
                                            drawLine(navIconColor, Offset(0f, h * 0.78f), Offset(w, h * 0.78f), strokeWidth = stroke)
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.width((14 * uiScale).dp))

                            Text(
                                text = topBarTitle,
                                fontSize = (22 * uiScale).sp,
                                style = MaterialTheme.typography.titleLarge.copy(
                                    letterSpacing = (-0.25).sp
                                ),
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )

                            Spacer(modifier = Modifier.weight(1f))

                            val pendingCount = remember(refreshTrigger) { dbHelper.getPendingOrdersCount() }
                            if (pendingCount > 0) {
                                Surface(
                                    onClick = {
                                        soundManager.vibrateDevice(isTouch = true, prefsManager = prefsManager)
                                        selectedTab = 1
                                    },
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape,
                                    shadowElevation = 1.dp,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                                    modifier = Modifier
                                        .padding(end = (8 * uiScale).dp)
                                        .height((34 * uiScale).dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy((6 * uiScale).dp),
                                        modifier = Modifier.padding(horizontal = (10 * uiScale).dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size((8 * uiScale).dp)
                                                .background(MaterialTheme.colorScheme.primary, CircleShape)
                                        )
                                        Text(
                                            text = "$pendingCount ${if (pendingCount == 1) "Order Pending" else "Orders Pending"}",
                                            fontSize = (12 * uiScale).sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }

                            if (activeTabName == "Order History") {
                                OutlinedButton(
                                    onClick = { clearHistoryTriggerCount++ },
                                    border = BorderStroke(1.dp, PaletteRed),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = PaletteRed),
                                    shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape,
                                    contentPadding = PaddingValues(horizontal = (12 * uiScale).dp, vertical = (4 * uiScale).dp),
                                    modifier = Modifier
                                        .padding(end = (8 * uiScale).dp)
                                        .height((34 * uiScale).dp)
                                ) {
                                    Text(
                                        text = "Clear History",
                                        fontSize = (12 * uiScale).sp,
                                        color = PaletteRed,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1
                                    )
                                }
                            } else if (activeTabName == "Settings" && settingsSubScreen == "USERS") {
                                Button(
                                    onClick = { addStaffTriggerCount++ },
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                    shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape,
                                    contentPadding = PaddingValues(horizontal = (12 * uiScale).dp, vertical = (4 * uiScale).dp),
                                    modifier = Modifier
                                        .padding(end = (8 * uiScale).dp)
                                        .height((34 * uiScale).dp)
                                ) {
                                    Text(
                                        text = "+ Add Staff",
                                        fontSize = (12 * uiScale).sp,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1
                                    )
                                }
                            } else if (activeTabName == "Settings" && settingsSubScreen == "CATEGORIES") {
                                Button(
                                    onClick = { addCategoryTriggerCount++ },
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                    shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape,
                                    contentPadding = PaddingValues(horizontal = (12 * uiScale).dp, vertical = (4 * uiScale).dp),
                                    modifier = Modifier
                                        .padding(end = (8 * uiScale).dp)
                                        .height((34 * uiScale).dp)
                                ) {
                                    Text(
                                        text = "+ Add Category",
                                        fontSize = (12 * uiScale).sp,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1
                                    )
                                }
                            } else if (activeTabName == "Settings" && settingsSubScreen == "PRODUCTS") {
                                Button(
                                    onClick = { addProductTriggerCount++ },
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                    shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape,
                                    contentPadding = PaddingValues(horizontal = (12 * uiScale).dp, vertical = (4 * uiScale).dp),
                                    modifier = Modifier
                                        .padding(end = (8 * uiScale).dp)
                                        .height((34 * uiScale).dp)
                                ) {
                                    Text(
                                        text = "+ Add Product",
                                        fontSize = (12 * uiScale).sp,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1
                                    )
                                }
                            } else if (activeTabName == "Inventory") {
                                Button(
                                    onClick = { addInventoryItemTriggerCount++ },
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                    shape = CircleShape,
                                    contentPadding = PaddingValues(horizontal = (12 * uiScale).dp, vertical = (4 * uiScale).dp),
                                    modifier = Modifier
                                        .padding(end = (8 * uiScale).dp)
                                        .height((36 * uiScale).dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy((4 * uiScale).dp)
                                    ) {
                                        Text(
                                            text = "+",
                                            fontSize = (14 * uiScale).sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                        Text(
                                            text = "Add Item",
                                            fontSize = (12 * uiScale).sp,
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }
                                }
                            } else if (activeTabName == "BOM" || activeTabName == "Recipe & Packaging BOM") {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy((6 * uiScale).dp),
                                    modifier = Modifier.padding(end = (8 * uiScale).dp)
                                ) {
                                    OutlinedButton(
                                        onClick = { exportBomTemplateTriggerCount++ },
                                        shape = CircleShape,
                                        contentPadding = PaddingValues(horizontal = (10 * uiScale).dp),
                                        modifier = Modifier.height((34 * uiScale).dp)
                                    ) {
                                        Icon(
                                            painter = painterResource(id = R.drawable.cloud_sync),
                                            contentDescription = "Sample Template",
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size((16 * uiScale).dp)
                                        )
                                        Spacer(modifier = Modifier.width((4 * uiScale).dp))
                                        Text(
                                            text = "Template",
                                            fontSize = (12 * uiScale).sp,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }

                                    Button(
                                        onClick = { importBomExcelTriggerCount++ },
                                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                        shape = CircleShape,
                                        contentPadding = PaddingValues(horizontal = (12 * uiScale).dp),
                                        modifier = Modifier.height((34 * uiScale).dp)
                                    ) {
                                        Icon(
                                            painter = painterResource(id = R.drawable.folder_open),
                                            contentDescription = "Import Excel",
                                            tint = Color.White,
                                            modifier = Modifier.size((16 * uiScale).dp)
                                        )
                                        Spacer(modifier = Modifier.width((4 * uiScale).dp))
                                        Text(
                                            text = "Import",
                                            fontSize = (12 * uiScale).sp,
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }
                                }
                            } else if (activeTabName == "Settings" && settingsSubScreen == "SOUND_SELECTION") {
                                OutlinedButton(
                                    onClick = { testSoundTriggerCount++ },
                                    shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape,
                                    contentPadding = PaddingValues(horizontal = (12 * uiScale).dp, vertical = (4 * uiScale).dp),
                                    modifier = Modifier
                                        .padding(end = (8 * uiScale).dp)
                                        .height((34 * uiScale).dp)
                                ) {
                                    Text(
                                        text = "Test Sound",
                                        fontSize = (12 * uiScale).sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1
                                    )
                                }
                            } else if (activeTabName == "Settings" && (settingsSubScreen == "NOTIFICATION_VIBRATION" || settingsSubScreen == "SYSTEM_VIBRATION" || settingsSubScreen == "HAPTIC_TRIGGERS")) {
                                OutlinedButton(
                                    onClick = { testVibrationTriggerCount++ },
                                    shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape,
                                    contentPadding = PaddingValues(horizontal = (12 * uiScale).dp, vertical = (4 * uiScale).dp),
                                    modifier = Modifier
                                        .padding(end = (8 * uiScale).dp)
                                        .height((34 * uiScale).dp)
                                ) {
                                    Text(
                                        text = "Test Vibration",
                                        fontSize = (12 * uiScale).sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                },
                containerColor = MaterialTheme.colorScheme.background
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    when (activeTabName) {
                        "Checkout" -> {
                            productList = dbHelper.getAllProducts()
                            PosCheckoutTab(
                                productList = productList,
                                cartItems = cartItems,
                                uiScale = uiScale,
                                selectedAccent = selectedAccent,
                                selectedMode = selectedMode,
                                enablePastelTileAccents = enablePastelTileAccents,
                                searchQuery = searchQuery,
                                onSearchQueryChange = { searchQuery = it },
                                onAddToCart = { prod ->
                                    if (prod.hotPrice > 0.0 && prod.icedPrice > 0.0) {
                                        selectedVariantProduct = prod
                                    } else if (prod.hotPrice > 0.0) {
                                        addToCart(prod, "Hot", prod.hotPrice)
                                    } else {
                                        addToCart(prod, "Iced/Single", prod.icedPrice)
                                    }
                                },
                                onClearCart = {
                                    soundManager.vibrateDevice(isTouch = true, prefsManager = prefsManager)
                                    cartItems.clear()
                                    customerNameInput = ""
                                    editingPendingOrderId = null
                                },
                                onSaveTabClick = {
                                    soundManager.vibrateDevice(isTouch = true, prefsManager = prefsManager)
                                    if (cartItems.isNotEmpty()) {
                                        if (editingPendingOrderId != null) {
                                            val total = cartItems.sumOf { cartItem -> cartItem.subtotal }
                                            val summary = getCartSummary(cartItems)
                                            val rawCart = getRawCartString(cartItems)
                                            val savedCustomerName = customerNameInput.ifBlank { "Guest" }
                                            val activeCashier = currentUser.fullName.ifBlank { currentUser.username }

                                            dbHelper.savePendingOrder(
                                                customerName = savedCustomerName,
                                                cartData = summary,
                                                rawCart = rawCart,
                                                total = total,
                                                cashierName = activeCashier,
                                                existingId = editingPendingOrderId
                                            )

                                            lastLocalSaveTimestamp = System.currentTimeMillis()
                                            knownPendingOrderIds = dbHelper.getPendingOrders().map { it.id }.toSet()

                                            if (prefsManager.getSoundEffectsEnabled() && prefsManager.isSoundOnSaveEnabled()) {
                                                soundManager.playSound(
                                                    prefsManager.getSelectedSoundChoice(),
                                                    prefsManager.getCustomSoundUri(),
                                                    prefsManager.getSoundVolume(),
                                                    true
                                                )
                                            }
                                            if (prefsManager.isVibrationEnabled() && (prefsManager.isVibrateOnSaveEnabled() || prefsManager.isVibrateOnTouchEnabled())) {
                                                soundManager.vibrateDevice(isAction = true, prefsManager = prefsManager)
                                            }

                                            cartItems.clear()
                                            customerNameInput = ""
                                            editingPendingOrderId = null
                                            refreshTrigger++
                                            showNotification("Pending tab updated for $savedCustomerName!")
                                        } else {
                                            if (customerNameInput.isBlank()) {
                                                val nextNum = getNextDailyCustomerNumber(dbHelper)
                                                customerNameInput = "Customer $nextNum"
                                            }
                                            showSaveTabDialog = true
                                        }
                                    }
                                },
                                onPayClick = {
                                    soundManager.vibrateDevice(isTouch = true, prefsManager = prefsManager)
                                    if (cartItems.isNotEmpty()) {
                                        if (editingPendingOrderId == null && customerNameInput.isBlank()) {
                                            val nextNum = getNextDailyCustomerNumber(dbHelper)
                                            customerNameInput = "Customer $nextNum"
                                        }
                                        showPayDialog = true
                                    }
                                }
                            )
                        }

                        else -> {
                            PullToRefreshBox(
                                isRefreshing = isRefreshing,
                                onRefresh = {
                                    scope.launch {
                                        isRefreshing = true
                                        refreshTrigger++
                                        productList = dbHelper.getAllProducts()
                                        com.example.infusion_pos.sync.SyncScheduler.scheduleImmediateSync(context)
                                        delay(500)
                                        isRefreshing = false
                                        showNotification("Refreshed & synced with cloud!")
                                    }
                                },
                                modifier = Modifier.fillMaxSize()
                            ) {
                                when (activeTabName) {
                                    "Pending" -> PendingTabsView(
                                        dbHelper = dbHelper,
                                        refreshTrigger = refreshTrigger,
                                        uiScale = uiScale,
                                        onPayPendingOrder = { order -> loadPendingOrderToCheckout(order) },
                                        onEditPendingOrder = { order -> editPendingOrderInCheckout(order) },
                                        onShowNotification = { msg -> showNotification(msg) }
                                    )
                                    "Order History" -> OrderHistoryView(
                                        dbHelper = dbHelper,
                                        refreshTrigger = refreshTrigger,
                                        uiScale = uiScale,
                                        clearHistoryTrigger = clearHistoryTriggerCount,
                                        onShowNotification = { msg -> showNotification(msg) }
                                    )
                                    "Inventory" -> InventoryItemsTab(
                                        dbHelper = dbHelper,
                                        refreshTrigger = refreshTrigger,
                                        uiScale = uiScale,
                                        addInventoryItemTrigger = addInventoryItemTriggerCount,
                                        onShowNotification = { msg -> showNotification(msg) },
                                        onRequestRefresh = { refreshTrigger++ }
                                    )
                                    "BOM", "Recipe & Packaging BOM" -> RecipeBOMTab(
                                        dbHelper = dbHelper,
                                        refreshTrigger = refreshTrigger,
                                        uiScale = uiScale,
                                        exportTemplateTrigger = exportBomTemplateTriggerCount,
                                        importExcelTrigger = importBomExcelTriggerCount,
                                        onShowNotification = { msg -> showNotification(msg) },
                                        onRequestRefresh = { refreshTrigger++ }
                                    )
                                    "Settings" -> {
                                        if (settingsSubScreen == "NOTIFICATION_SOUND" ||
                                            settingsSubScreen == "SOUND_SELECTION" ||
                                            settingsSubScreen == "NOTIFICATION_VIBRATION" ||
                                            settingsSubScreen == "SYSTEM_VIBRATION" ||
                                            settingsSubScreen == "HAPTIC_TRIGGERS" ||
                                            settingsSubScreen == "MULTI_DEVICE_ALERTS") {
                                            NotificationSoundScreen(
                                                prefsManager = prefsManager,
                                                uiScale = uiScale,
                                                subScreen = settingsSubScreen,
                                                onNavigateSubScreen = { newSub -> settingsSubScreen = newSub },
                                                onBack = {
                                                    settingsSubScreen = when (settingsSubScreen) {
                                                        "SOUND_SELECTION", "NOTIFICATION_VIBRATION", "SYSTEM_VIBRATION", "HAPTIC_TRIGGERS", "MULTI_DEVICE_ALERTS" -> "NOTIFICATION_SOUND"
                                                        else -> "MAIN"
                                                    }
                                                },
                                                onShowNotification = { msg -> showNotification(msg) },
                                                testSoundTrigger = testSoundTriggerCount,
                                                testVibrationTrigger = testVibrationTriggerCount
                                            )
                                        } else {
                                            SettingsTab(
                                                dbHelper = dbHelper,
                                                refreshTrigger = refreshTrigger,
                                                currentUser = currentUser,
                                                uiScale = uiScale,
                                                onUiScaleChange = onUiScaleChange,
                                                selectedAccent = selectedAccent,
                                                customAccentHex = customAccentHex,
                                                onCustomAccentHexChange = onCustomAccentHexChange,
                                                onAccentChange = onAccentChange,
                                                selectedMode = selectedMode,
                                                onModeChange = onModeChange,
                                                enablePastelTileAccents = enablePastelTileAccents,
                                                onPastelTileAccentsChange = { isChecked ->
                                                    enablePastelTileAccents = isChecked
                                                    prefsManager.setPastelTileAccentsEnabled(isChecked)
                                                },
                                                settingsSubScreenState = settingsSubScreen,
                                                onSettingsSubScreenChange = { settingsSubScreen = it },
                                                addStaffTrigger = addStaffTriggerCount,
                                                addCategoryTrigger = addCategoryTriggerCount,
                                                addProductTrigger = addProductTriggerCount,
                                                onShowNotification = { msg -> showNotification(msg) },
                                                onRequestRefresh = { refreshTrigger++ }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Multi-Device Incoming Order Alert Floating Top Banner (Samsung One UI Heads-Up Floating Pill)
                    val dismissState = rememberSwipeToDismissBoxState(
                        confirmValueChange = { value ->
                            if (value != SwipeToDismissBoxValue.Settled) {
                                activeOrderBanner = null
                                true
                            } else false
                        }
                    )

                    LaunchedEffect(activeOrderBanner) {
                        if (activeOrderBanner != null) {
                            kotlinx.coroutines.delay(5000L)
                            if (activeOrderBanner != null) {
                                activeOrderBanner = null
                            }
                        }
                    }

                    AnimatedVisibility(
                        visible = activeOrderBanner != null,
                        enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(),
                        exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut(),
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .statusBarsPadding()
                            .padding(horizontal = (16 * uiScale).dp, vertical = (8 * uiScale).dp)
                            .zIndex(10f)
                    ) {
                        activeOrderBanner?.let { banner ->
                            SwipeToDismissBox(
                                state = dismissState,
                                backgroundContent = {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(Color.Transparent)
                                    )
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .pointerInput(Unit) {
                                        detectVerticalDragGestures { _, dragAmount ->
                                            if (dragAmount < -10f) {
                                                activeOrderBanner = null
                                            }
                                        }
                                    }
                            ) {
                                Surface(
                                    color = MaterialTheme.colorScheme.surface,
                                    contentColor = MaterialTheme.colorScheme.onSurface,
                                    shape = RoundedCornerShape(24.dp),
                                    shadowElevation = 6.dp,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(24.dp))
                                        .clickable {
                                            activeOrderBanner = null
                                            selectedTab = 1
                                        }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = (16 * uiScale).dp, vertical = (12 * uiScale).dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            modifier = Modifier.weight(1f).padding(end = (8 * uiScale).dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy((12 * uiScale).dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size((40 * uiScale).dp)
                                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.16f), CircleShape),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    painter = painterResource(id = R.drawable.payments_24),
                                                    contentDescription = "New Order Alert",
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size((22 * uiScale).dp)
                                                )
                                            }
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = "New Pending Order",
                                                    fontSize = (14 * uiScale).sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                    maxLines = 1
                                                )
                                                Spacer(modifier = Modifier.height(2.dp))
                                                val stationInfo = if (banner.stationName.isNotBlank()) " (${banner.stationName})" else ""
                                                Text(
                                                    text = "${banner.customerName.ifBlank { "Order #${banner.orderId}" }} • ₱${String.format(Locale.US, "%.2f", banner.total)} • by ${banner.cashierName}$stationInfo",
                                                    fontSize = (12 * uiScale).sp,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }

                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy((8 * uiScale).dp)
                                        ) {
                                            Button(
                                                onClick = {
                                                    activeOrderBanner = null
                                                    selectedTab = 1
                                                },
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = MaterialTheme.colorScheme.primary,
                                                    contentColor = MaterialTheme.colorScheme.onPrimary
                                                ),
                                                shape = OneUiTokens.PillShape,
                                                contentPadding = PaddingValues(horizontal = (14 * uiScale).dp, vertical = (6 * uiScale).dp),
                                                modifier = Modifier.height((36 * uiScale).dp)
                                            ) {
                                                Text(
                                                    text = "View",
                                                    fontSize = (13 * uiScale).sp,
                                                    fontWeight = FontWeight.Bold,
                                                    maxLines = 1
                                                )
                                            }

                                            IconButton(
                                                onClick = { activeOrderBanner = null },
                                                modifier = Modifier.size((28 * uiScale).dp)
                                            ) {
                                                Text(
                                                    text = "✕",
                                                    fontSize = (13 * uiScale).sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // System-wide Floating Notification Popup Banner
                    AnimatedVisibility(
                        visible = systemNotificationMessage != null,
                        enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                        exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = (24 * uiScale).dp, start = 16.dp, end = 16.dp)
                            .zIndex(100f)
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.inverseSurface,
                            contentColor = MaterialTheme.colorScheme.inverseOnSurface,
                            shape = RoundedCornerShape(24.dp),
                            shadowElevation = 8.dp,
                            border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size((22 * uiScale).dp)
                                        .background(Color(0xFF48BB84), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        painter = painterResource(id = R.drawable.check),
                                        contentDescription = "Success",
                                        tint = Color.White,
                                        modifier = Modifier.size((13 * uiScale).dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = systemNotificationMessage ?: "",
                                    fontSize = (13 * uiScale).sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.inverseOnSurface
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    selectedVariantProduct?.let { product ->
        Dialog(onDismissRequest = { selectedVariantProduct = null }) {
            Card(
                shape = com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .widthIn(max = (350 * uiScale).dp)
                    .fillMaxWidth(0.9f)
                    .wrapContentHeight()
                    .padding(8.dp)
                    .clip(com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding((20 * uiScale).dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy((10 * uiScale).dp)
                ) {
                    // Header: Product Name & Category
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = product.name,
                            fontSize = (18 * uiScale).sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height((2 * uiScale).dp))
                        Text(
                            text = "Category: ${product.category}",
                            fontSize = (12 * uiScale).sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))

                    // Variant Choice Prompt
                    Text(
                        text = "Choose Hot or Iced variant:",
                        fontSize = (12.5 * uiScale).sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )

                    // Hot & Iced Option Buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy((10 * uiScale).dp)
                    ) {
                        Button(
                            onClick = {
                                addToCart(product, "Hot", product.hotPrice)
                                selectedVariantProduct = null
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = PaletteRed),
                            shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape,
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height((44 * uiScale).dp)
                        ) {
                            Text(
                                text = "Hot: ₱${product.hotPrice.toInt()}",
                                fontSize = (13 * uiScale).sp,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Button(
                            onClick = {
                                addToCart(product, "Iced", product.icedPrice)
                                selectedVariantProduct = null
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E88E5)),
                            shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape,
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height((44 * uiScale).dp)
                        ) {
                            Text(
                                text = "Iced: ₱${product.icedPrice.toInt()}",
                                fontSize = (13 * uiScale).sp,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    // Cancel Action
                    TextButton(
                        onClick = { selectedVariantProduct = null },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Cancel", fontSize = (13 * uiScale).sp, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    if (showExitAppDialog) {
        AlertDialog(
            onDismissRequest = { showExitAppDialog = false },
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier
                .widthIn(max = (400 * uiScale).dp)
                .fillMaxWidth(0.92f)
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f), RoundedCornerShape(24.dp))
                .clip(RoundedCornerShape(24.dp)),
            title = {
                Text(
                    text = "Exit Infusion POS?",
                    fontSize = (18 * uiScale).sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            },
            text = {
                Text(
                    text = "Are you sure you want to close the app? Any unsaved changes on current orders will be preserved.",
                    fontSize = (13.5 * uiScale).sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showExitAppDialog = false
                        (context as? android.app.Activity)?.finish()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    ),
                    shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape
                ) {
                    Text("Exit", fontSize = (13 * uiScale).sp, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { showExitAppDialog = false },
                    shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape
                ) {
                    Text("Cancel", fontSize = (13 * uiScale).sp, fontWeight = FontWeight.Medium)
                }
            }
        )
    }

    if (showLogoutConfirmationDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutConfirmationDialog = false },
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier
                .widthIn(max = (400 * uiScale).dp)
                .fillMaxWidth(0.92f)
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f), RoundedCornerShape(24.dp))
                .clip(RoundedCornerShape(24.dp)),
            title = {
                Text(
                    text = "Log Out",
                    fontSize = (18 * uiScale).sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            },
            text = {
                Text(
                    text = "Are you sure you want to log out of your account?",
                    fontSize = (13.5 * uiScale).sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showLogoutConfirmationDialog = false
                        onLogout()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PaletteRed,
                        contentColor = Color.White
                    ),
                    shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape
                ) {
                    Text("Logout", fontSize = (13 * uiScale).sp, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { showLogoutConfirmationDialog = false },
                    shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape
                ) {
                    Text("Cancel", fontSize = (13 * uiScale).sp, fontWeight = FontWeight.Medium)
                }
            }
        )
    }

    if (showSaveTabDialog) {
        val currentNextNum = remember { getNextDailyCustomerNumber(dbHelper) }
        val customerNameFocusRequester = remember { FocusRequester() }
        var customerNameTfv by remember {
            mutableStateOf(TextFieldValue(customerNameInput, selection = TextRange(0, customerNameInput.length)))
        }
        LaunchedEffect(Unit) {
            customerNameFocusRequester.requestFocus()
        }

        AlertDialog(
            onDismissRequest = { showSaveTabDialog = false },
            containerColor = MaterialTheme.colorScheme.surface,
            shape = com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape,
            modifier = Modifier.widthIn(max = (420 * uiScale).dp).fillMaxWidth(0.92f).clip(com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape),
            title = { Text("Save Pending Tab", fontSize = (16 * uiScale).sp, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold) },
            text = {
                Column(modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).imePadding()) {
                    Text("Enter customer name:", fontSize = (13 * uiScale).sp, color = MaterialTheme.colorScheme.onSurface)
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = customerNameTfv,
                        onValueChange = {
                            customerNameTfv = it
                        },
                        singleLine = true,
                        shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape,
                        textStyle = TextStyle(fontSize = (13 * uiScale).sp),
                        modifier = Modifier.fillMaxWidth().focusRequester(customerNameFocusRequester)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val total = cartItems.sumOf { cartItem -> cartItem.subtotal }
                        val summary = getCartSummary(cartItems)
                        val rawCart = getRawCartString(cartItems)
                        val typedText = customerNameTfv.text.trim()
                        val savedCustomerName = when {
                            typedText.isBlank() -> "Customer $currentNextNum"
                            extractQueueNumber(typedText) != null -> typedText
                            else -> "$typedText (#$currentNextNum)"
                        }
                        val activeCashier = currentUser.fullName.ifBlank { currentUser.username }

                        dbHelper.savePendingOrder(
                            customerName = savedCustomerName,
                            cartData = summary,
                            rawCart = rawCart,
                            total = total,
                            cashierName = activeCashier,
                            existingId = editingPendingOrderId
                        )

                        lastLocalSaveTimestamp = System.currentTimeMillis()
                        knownPendingOrderIds = dbHelper.getPendingOrders().map { it.id }.toSet()

                        if (prefsManager.getSoundEffectsEnabled() && prefsManager.isSoundOnSaveEnabled()) {
                            soundManager.playSound(
                                prefsManager.getSelectedSoundChoice(),
                                prefsManager.getCustomSoundUri(),
                                prefsManager.getSoundVolume(),
                                true
                            )
                        }
                        if (prefsManager.isVibrationEnabled() && (prefsManager.isVibrateOnSaveEnabled() || prefsManager.isVibrateOnTouchEnabled())) {
                            soundManager.vibrateDevice(isAction = true, prefsManager = prefsManager)
                        }

                        cartItems.clear()
                        customerNameInput = ""
                        editingPendingOrderId = null
                        showSaveTabDialog = false
                        refreshTrigger++
                        showNotification("Pending tab saved for $savedCustomerName!")
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PaletteAmber),
                    shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape
                ) {
                    Text("Save", fontSize = (13 * uiScale).sp, color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showSaveTabDialog = false }) {
                    Text("Cancel", fontSize = (13 * uiScale).sp, color = MaterialTheme.colorScheme.onSurface)
                }
            }
        )
    }

    if (showPayDialog) {
        val context = LocalContext.current
        val configuration = androidx.compose.ui.platform.LocalConfiguration.current
        val isLandscape = configuration.orientation == android.content.res.Configuration.ORIENTATION_LANDSCAPE
        @Suppress("DEPRECATION", "UseOfNonStandardWindowInfo")
        val screenWidthDp = configuration.screenWidthDp
        val isTwoColumn = isLandscape || screenWidthDp >= 640

        var cashTenderedInput by rememberSaveable { mutableStateOf("") }
        var selectedPaymentMethod by rememberSaveable { mutableStateOf("Cash") }
        var orderType by rememberSaveable { mutableStateOf("Dine-in") }

        var customerNameTfv by remember {
            mutableStateOf(TextFieldValue(customerNameInput, selection = TextRange(0, customerNameInput.length)))
        }

        var isSeniorDiscountApplied by rememberSaveable { mutableStateOf(false) }
        var seniorIdNumber by rememberSaveable { mutableStateOf("") }
        var totalDinersInput by rememberSaveable { mutableStateOf("1") }
        var seniorsCountInput by rememberSaveable { mutableStateOf("1") }

        var splitCashInput by rememberSaveable { mutableStateOf("") }
        var splitQrInput by rememberSaveable { mutableStateOf("") }
        var splitCardInput by rememberSaveable { mutableStateOf("") }

        val originalSubtotal = cartItems.sumOf { cartItem -> cartItem.subtotal }

        // Philippine BIR Standard Senior Citizen / PWD Calculation Formula (Supports Group / Shared Meals)
        val totalDiners = totalDinersInput.toIntOrNull()?.coerceAtLeast(1) ?: 1
        val seniorsCount = seniorsCountInput.toIntOrNull()?.coerceAtLeast(1)?.coerceAtMost(totalDiners) ?: 1

        val perPersonShare = originalSubtotal / totalDiners
        val nonSeniorsCount = totalDiners - seniorsCount
        val nonSeniorsShare = nonSeniorsCount * perPersonShare

        val seniorGrossShare = seniorsCount * perPersonShare
        val seniorVatExemptShare = if (isSeniorDiscountApplied) (seniorGrossShare / 1.12) else 0.0
        val seniorDiscountAmount = if (isSeniorDiscountApplied) (seniorVatExemptShare * 0.20) else 0.0
        val seniorPayableShare = if (isSeniorDiscountApplied) (seniorVatExemptShare - seniorDiscountAmount) else seniorGrossShare

        val finalTotalDue = if (isSeniorDiscountApplied) (nonSeniorsShare + seniorPayableShare) else originalSubtotal

        val vatableSales = if (isSeniorDiscountApplied) (nonSeniorsShare / 1.12) else (originalSubtotal / 1.12)
        val vatAmount = if (isSeniorDiscountApplied) (nonSeniorsShare - vatableSales) else (originalSubtotal - vatableSales)

        val singleCashTendered = if (cashTenderedInput.isBlank()) finalTotalDue else (cashTenderedInput.toDoubleOrNull() ?: 0.0)

        val splitCashPaid = splitCashInput.toDoubleOrNull() ?: 0.0
        val splitQrPaid = splitQrInput.toDoubleOrNull() ?: 0.0
        val splitCardPaid = splitCardInput.toDoubleOrNull() ?: 0.0
        val totalSplitPaid = splitCashPaid + splitQrPaid + splitCardPaid

        val totalPaidAmount = when (selectedPaymentMethod) {
            "Split Payment" -> totalSplitPaid
            "Cash" -> singleCashTendered
            else -> finalTotalDue
        }
        val remainingBalance = (finalTotalDue - totalPaidAmount).coerceAtLeast(0.0)
        val change = if (totalPaidAmount >= finalTotalDue) (totalPaidAmount - finalTotalDue) else 0.0

        val isPaymentValid = when (selectedPaymentMethod) {
            "Split Payment" -> totalSplitPaid >= (finalTotalDue - 0.01)
            "Cash" -> singleCashTendered >= (finalTotalDue - 0.01)
            else -> true
        }

        val dialogMaxWidth = if (isTwoColumn) (840 * uiScale).dp else (580 * uiScale).dp
        val dialogWidthFraction = if (isTwoColumn) 0.88f else 0.96f

        @Composable
        fun OrderDetailsSection() {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                shape = com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape,
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth().clip(com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape)
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Customer Name:", fontSize = (11.5 * uiScale).sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                    OutlinedTextField(
                        value = customerNameTfv,
                        onValueChange = {
                            customerNameTfv = it
                        },
                        singleLine = true,
                        shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape,
                        textStyle = TextStyle(fontSize = (13 * uiScale).sp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text("Dining Option:", fontSize = (11.5 * uiScale).sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = orderType == "Dine-in",
                            onClick = { orderType = "Dine-in" },
                            label = { Text("Dine-in", fontSize = (11.5 * uiScale).sp, fontWeight = FontWeight.Bold) },
                            shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape,
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = Color.White
                            )
                        )
                        FilterChip(
                            selected = orderType == "Take-out",
                            onClick = { orderType = "Take-out" },
                            label = { Text("Take-out", fontSize = (11.5 * uiScale).sp, fontWeight = FontWeight.Bold) },
                            shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape,
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }
            }
        }

        @Composable
        fun DiscountAndBillSection() {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = if (isSeniorDiscountApplied) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant),
                    modifier = Modifier.fillMaxWidth().clip(com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape).clickable { isSeniorDiscountApplied = !isSeniorDiscountApplied },
                    border = BorderStroke(1.dp, if (isSeniorDiscountApplied) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                    shape = com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Checkbox(
                                checked = isSeniorDiscountApplied,
                                onCheckedChange = { isSeniorDiscountApplied = it },
                                colors = CheckboxDefaults.colors(checkedColor = MaterialTheme.colorScheme.primary)
                            )
                            Column {
                                Text("Senior Citizen / PWD Discount (20% Off)", fontSize = (12 * uiScale).sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                                Text("12% VAT Exemption + 20% Discount", fontSize = (10 * uiScale).sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        if (isSeniorDiscountApplied) {
                            Text("-₱${String.format(Locale.US, "%.2f", seniorDiscountAmount)}", fontSize = (13 * uiScale).sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }

                if (isSeniorDiscountApplied) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        shape = com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape,
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth().clip(com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape)
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("Group / Shared Meal Calculation Inputs:", fontSize = (11.5 * uiScale).sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)

                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = totalDinersInput,
                                    onValueChange = { totalDinersInput = it },
                                    label = { Text("Total Diners", fontSize = (10.5 * uiScale).sp) },
                                    singleLine = true,
                                    shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = seniorsCountInput,
                                    onValueChange = { seniorsCountInput = it },
                                    label = { Text("No. of Seniors/PWDs", fontSize = (10.5 * uiScale).sp) },
                                    singleLine = true,
                                    shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            OutlinedTextField(
                                value = seniorIdNumber,
                                onValueChange = { seniorIdNumber = it },
                                label = { Text("Senior / PWD ID No. (Optional)", fontSize = (11 * uiScale).sp) },
                                singleLine = true,
                                shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape,
                                textStyle = TextStyle(fontSize = (12 * uiScale).sp),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    shape = com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape,
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth().clip(com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape)
                ) {
                    Column(modifier = Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Original Group Bill (VAT-Incl.):", fontSize = (11 * uiScale).sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("₱${String.format(Locale.US, "%.2f", originalSubtotal)}", fontSize = (11 * uiScale).sp, color = MaterialTheme.colorScheme.onSurface)
                        }
                        if (isSeniorDiscountApplied) {
                            if (totalDiners > 1) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Per-Person Share (÷ $totalDiners):", fontSize = (10.5 * uiScale).sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text("₱${String.format(Locale.US, "%.2f", perPersonShare)} / person", fontSize = (10.5 * uiScale).sp, color = MaterialTheme.colorScheme.onSurface)
                                }
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("$nonSeniorsCount Regular Diner(s) Share:", fontSize = (10.5 * uiScale).sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text("₱${String.format(Locale.US, "%.2f", nonSeniorsShare)}", fontSize = (10.5 * uiScale).sp, color = MaterialTheme.colorScheme.onSurface)
                                }
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("$seniorsCount Senior VAT-Exempt Share:", fontSize = (10.5 * uiScale).sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text("₱${String.format(Locale.US, "%.2f", seniorVatExemptShare)}", fontSize = (10.5 * uiScale).sp, color = MaterialTheme.colorScheme.onSurface)
                                }
                            } else {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("VAT-Exempt Sale (÷ 1.12):", fontSize = (10.5 * uiScale).sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text("₱${String.format(Locale.US, "%.2f", seniorVatExemptShare)}", fontSize = (10.5 * uiScale).sp, color = MaterialTheme.colorScheme.onSurface)
                                }
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Senior / PWD 20% Discount:", fontSize = (10.5 * uiScale).sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                                Text("-₱${String.format(Locale.US, "%.2f", seniorDiscountAmount)}", fontSize = (10.5 * uiScale).sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                            }
                        } else {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Vatable Sales:", fontSize = (10.5 * uiScale).sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("₱${String.format(Locale.US, "%.2f", vatableSales)}", fontSize = (10.5 * uiScale).sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("12% VAT Amount:", fontSize = (10.5 * uiScale).sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("₱${String.format(Locale.US, "%.2f", vatAmount)}", fontSize = (10.5 * uiScale).sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        HorizontalDivider(modifier = Modifier.padding(vertical = 2.dp), color = Color.LightGray)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Final Amount Due:", fontSize = (14 * uiScale).sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            Text("₱${String.format(Locale.US, "%.2f", finalTotalDue)}", fontSize = (14 * uiScale).sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }

        @Composable
        fun PaymentSection() {
            val checkoutFeeCalc = remember(finalTotalDue, selectedPaymentMethod, splitCashPaid, splitQrPaid, splitCardPaid) {
                val methodStr = if (selectedPaymentMethod == "Split Payment") {
                    "Split (Cash: ₱${splitCashPaid.toInt()}, QR: ₱${splitQrPaid.toInt()}, Card: ₱${splitCardPaid.toInt()})"
                } else {
                    selectedPaymentMethod
                }
                PaymentFeeCalculator.calculateFee(finalTotalDue, methodStr)
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Payment Method:", fontSize = (11.5 * uiScale).sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    listOf("Cash", "QR", "Card", "Split Payment").forEach { method ->
                        val iconRes = when (method) {
                            "Cash" -> R.drawable.payments_24
                            "QR" -> R.drawable.mobile_24dp
                            "Card" -> R.drawable.credit_card_24dp
                            else -> null
                        }
                        Button(
                            onClick = { selectedPaymentMethod = method },
                            colors = ButtonDefaults.buttonColors(containerColor = if (selectedPaymentMethod == method) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant),
                            shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape,
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (iconRes != null) {
                                    Icon(
                                        painter = painterResource(id = iconRes),
                                        contentDescription = method,
                                        tint = if (selectedPaymentMethod == method) Color.White else MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.size((14 * uiScale).dp)
                                    )
                                    Spacer(modifier = Modifier.width(3.dp))
                                }
                                Text(
                                    text = if (method == "Split Payment") "Split" else method,
                                    fontSize = (10 * uiScale).sp,
                                    color = if (selectedPaymentMethod == method) Color.White else MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                if (checkoutFeeCalc.feeAmount > 0.0) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        shape = com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape,
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                        modifier = Modifier.fillMaxWidth().clip(com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape)
                    ) {
                        Column(modifier = Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Gross Customer Payment:", fontSize = (11 * uiScale).sp, color = MaterialTheme.colorScheme.onSurface)
                                Text("₱${String.format(Locale.US, "%.2f", checkoutFeeCalc.grossAmount)}", fontSize = (11 * uiScale).sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Transaction Fee (${if (checkoutFeeCalc.feeRate > 0) "${(checkoutFeeCalc.feeRate * 100).toInt()}%" else "Deduction"}):", fontSize = (11 * uiScale).sp, fontWeight = FontWeight.Bold, color = PaletteRed)
                                Text("-₱${String.format(Locale.US, "%.2f", checkoutFeeCalc.feeAmount)}", fontSize = (11 * uiScale).sp, fontWeight = FontWeight.Bold, color = PaletteRed)
                            }
                            HorizontalDivider(color = Color.LightGray, modifier = Modifier.padding(vertical = 2.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Net Store Earnings:", fontSize = (12 * uiScale).sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                Text("₱${String.format(Locale.US, "%.2f", checkoutFeeCalc.netAmount)}", fontSize = (12 * uiScale).sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }

                if (selectedPaymentMethod == "Cash") {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        val boxHeight = (60 * uiScale).dp
                        val boxShape = com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                                shape = boxShape,
                                modifier = Modifier.weight(1f).height(boxHeight).clip(boxShape)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Text(
                                        text = "CASH TENDERED",
                                        fontSize = (10 * uiScale).sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = "₱",
                                            fontSize = (15 * uiScale).sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        BasicTextField(
                                            value = cashTenderedInput,
                                            onValueChange = { cashTenderedInput = it },
                                            singleLine = true,
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                            textStyle = TextStyle(
                                                fontSize = (15 * uiScale).sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurface
                                            ),
                                            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                                            modifier = Modifier.fillMaxWidth(),
                                            decorationBox = { innerTextField ->
                                                Box(contentAlignment = Alignment.CenterStart) {
                                                    if (cashTenderedInput.isEmpty()) {
                                                        Text(
                                                            text = "0.00",
                                                            fontSize = (15 * uiScale).sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                                                        )
                                                    }
                                                    innerTextField()
                                                }
                                            }
                                        )
                                    }
                                }
                            }

                            Card(
                                colors = CardDefaults.cardColors(
                                    containerColor = if (change >= 0) PaletteRed.copy(alpha = 0.06f) else MaterialTheme.colorScheme.surfaceVariant
                                ),
                                border = BorderStroke(1.dp, if (change >= 0) PaletteRed.copy(alpha = 0.6f) else MaterialTheme.colorScheme.outlineVariant),
                                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                                shape = boxShape,
                                modifier = Modifier.weight(1f).height(boxHeight).clip(boxShape)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(horizontal = 12.dp, vertical = 6.dp),
                                    horizontalAlignment = Alignment.Start,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Text(
                                        text = "CHANGE DUE",
                                        fontSize = (10 * uiScale).sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (change >= 0) PaletteRed else MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "₱${String.format(Locale.US, "%.2f", maxOf(0.0, change))}",
                                        fontSize = (15 * uiScale).sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (change >= 0) PaletteRed else MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }

                        val smartQuickCashList = remember(finalTotalDue) { getSmartQuickCashAmounts(finalTotalDue) }
                        val quickCashRows = remember(smartQuickCashList) { smartQuickCashList.chunked(3) }

                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            quickCashRows.forEach { rowChunk ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    rowChunk.forEach { amt ->
                                        val isExact = abs(amt - finalTotalDue) < 0.01
                                        val labelText = if (isExact) "Exact ₱${String.format(Locale.US, "%.2f", amt)}" else "₱${amt.toInt()}"
                                        Button(
                                            onClick = {
                                                cashTenderedInput = if (amt % 1.0 == 0.0) "${amt.toInt()}" else String.format(Locale.US, "%.2f", amt)
                                            },
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = if (isExact) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
                                            ),
                                            shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape,
                                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 4.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text(
                                                text = labelText,
                                                fontSize = (10.5 * uiScale).sp,
                                                color = if (isExact) Color.White else MaterialTheme.colorScheme.onSurface,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                softWrap = false,
                                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                            )
                                        }
                                    }
                                    repeat(3 - rowChunk.size) {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }
                }

                if (selectedPaymentMethod == "Split Payment") {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        shape = com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape,
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth().clip(com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape)
                    ) {
                        Column(modifier = Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("Split Payment Amounts:", fontSize = (11 * uiScale).sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)

                            OutlinedTextField(
                                value = splitCashInput,
                                onValueChange = { splitCashInput = it },
                                label = { Text("Cash Portion (₱)", fontSize = (11 * uiScale).sp) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                textStyle = TextStyle(fontSize = (12 * uiScale).sp),
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = splitQrInput,
                                onValueChange = { splitQrInput = it },
                                label = { Text("QR / E-Wallet Portion (₱)", fontSize = (11 * uiScale).sp) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                textStyle = TextStyle(fontSize = (12 * uiScale).sp),
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = splitCardInput,
                                onValueChange = { splitCardInput = it },
                                label = { Text("Credit/Debit Card Portion (₱)", fontSize = (11 * uiScale).sp) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                textStyle = TextStyle(fontSize = (12 * uiScale).sp),
                                modifier = Modifier.fillMaxWidth()
                            )

                            HorizontalDivider(color = Color.LightGray, modifier = Modifier.padding(vertical = 2.dp))

                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Total Paid:", fontSize = (11 * uiScale).sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                                Text("₱${String.format(Locale.US, "%.2f", totalSplitPaid)}", fontSize = (11 * uiScale).sp, fontWeight = FontWeight.Bold, color = PaletteDarkSlate)
                            }

                            if (remainingBalance > 0.001) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Remaining Balance:", fontSize = (12 * uiScale).sp, fontWeight = FontWeight.Bold, color = PaletteRed)
                                    Text("₱${String.format(Locale.US, "%.2f", remainingBalance)}", fontSize = (12 * uiScale).sp, fontWeight = FontWeight.Bold, color = PaletteRed)
                                }
                            } else {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Payment Status:", fontSize = (11 * uiScale).sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                    Text("Fully Paid ✓", fontSize = (11 * uiScale).sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                }
                                if (change > 0.0) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("Change:", fontSize = (12 * uiScale).sp, fontWeight = FontWeight.Bold, color = PaletteRed)
                                        Text("₱${String.format(Locale.US, "%.2f", change)}", fontSize = (12 * uiScale).sp, fontWeight = FontWeight.Bold, color = PaletteRed)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        val dismissPayDialog = {
            if (editingPendingOrderId != null) {
                cartItems.clear()
                customerNameInput = ""
                editingPendingOrderId = null
            }
            showPayDialog = false
        }

        AlertDialog(
            onDismissRequest = { dismissPayDialog() },
            properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false),
            containerColor = MaterialTheme.colorScheme.surface,
            shape = com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape,
            modifier = Modifier
                .widthIn(max = dialogMaxWidth)
                .fillMaxWidth(dialogWidthFraction)
                .clip(com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape),
            title = { Text("Complete Payment & Checkout", fontSize = (16 * uiScale).sp, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).imePadding(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (isTwoColumn) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OrderDetailsSection()
                                DiscountAndBillSection()
                            }
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                PaymentSection()
                            }
                        }
                    } else {
                        OrderDetailsSection()
                        DiscountAndBillSection()
                        PaymentSection()
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val baseSummary = getCartSummary(cartItems)
                        val summaryWithDiscount = if (isSeniorDiscountApplied) {
                            "$baseSummary [Senior 20% Discount Saved ₱${String.format(Locale.US, "%.2f", seniorDiscountAmount)}]"
                        } else {
                            baseSummary
                        }

                        val paymentMethodString = if (selectedPaymentMethod == "Split Payment") {
                            "Split (Cash: ₱${splitCashPaid.toInt()}, QR: ₱${splitQrPaid.toInt()}, Card: ₱${splitCardPaid.toInt()})"
                        } else {
                            selectedPaymentMethod
                        }

                        val currentNextNum = getNextDailyCustomerNumber(dbHelper)
                        val typedText = customerNameTfv.text.trim()
                        val customerName = when {
                            typedText.isBlank() -> "Walk-in"
                            extractQueueNumber(typedText) != null || typedText.equals("Walk-in", ignoreCase = true) -> typedText
                            else -> "$typedText (#$currentNextNum)"
                        }
                        val customerWithOrderType = "$customerName [$orderType]"
                        val rawCart = getRawCartString(cartItems)
                        dbHelper.addOrderHistory(
                            context,
                            customerWithOrderType,
                            summaryWithDiscount,
                            rawCart,
                            finalTotalDue,
                            paymentMethodString,
                            currentUser.fullName
                        )

                        if (editingPendingOrderId != null) {
                            dbHelper.deletePendingOrder(editingPendingOrderId!!)
                            editingPendingOrderId = null
                        }

                        if (prefsManager.getSoundEffectsEnabled() && prefsManager.isSoundOnChargeEnabled()) {
                            soundManager.playSound(
                                prefsManager.getSelectedSoundChoice(),
                                prefsManager.getCustomSoundUri(),
                                prefsManager.getSoundVolume(),
                                true
                            )
                        }
                        if (prefsManager.isVibrationEnabled() && (prefsManager.isVibrateOnChargeEnabled() || prefsManager.isVibrateOnTouchEnabled())) {
                            soundManager.vibrateDevice(isAction = true, prefsManager = prefsManager)
                        }
                        cartItems.clear()
                        customerNameInput = ""
                        showPayDialog = false
                        refreshTrigger++
                        showNotification("Payment completed for $customerName (₱${String.format(Locale.US, "%.2f", finalTotalDue)})!")
                    },
                    enabled = isPaymentValid,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        disabledContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                    ),
                    shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape,
                    contentPadding = PaddingValues(horizontal = 24.dp, vertical = 10.dp)
                ) {
                    Text("Confirm & Pay", fontSize = (13.5 * uiScale).sp, color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { dismissPayDialog() }) {
                    Text("Cancel", fontSize = (13 * uiScale).sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        )
    }
}

// 5. INVENTORY ITEMS TAB
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InventoryItemsTab(
    dbHelper: DatabaseHelper,
    refreshTrigger: Int = 0,
    uiScale: Float,
    addInventoryItemTrigger: Int = 0,
    onShowNotification: (String) -> Unit = {},
    @Suppress("UNUSED_PARAMETER") onRequestRefresh: () -> Unit = {}
) {
    val context = LocalContext.current
    val ctx = context
    var rawMaterials by remember { mutableStateOf<List<RawMaterialItem>>(emptyList()) }
    LaunchedEffect(refreshTrigger) {
        withContext(kotlinx.coroutines.Dispatchers.IO) {
            val mats = dbHelper.getRawMaterials()
            withContext(kotlinx.coroutines.Dispatchers.Main) {
                rawMaterials = mats
            }
        }
    }
    var showAddMaterialDialog by rememberSaveable { mutableStateOf(false) }
    var showEditMaterialDialog by remember { mutableStateOf<RawMaterialItem?>(null) }
    var showRestockMaterial by remember { mutableStateOf<RawMaterialItem?>(null) }
    var pendingDeleteMaterial by remember { mutableStateOf<RawMaterialItem?>(null) }

    var selectedInventoryFilter by rememberSaveable { mutableStateOf("All Items") }
    var inventorySearchQuery by rememberSaveable { mutableStateOf("") }

    var matNameInput by rememberSaveable { mutableStateOf("") }
    var matUnitInput by rememberSaveable { mutableStateOf("pcs") }
    var matCategoryInput by rememberSaveable { mutableStateOf("Raw Ingredients") }
    var matSkuInput by rememberSaveable { mutableStateOf("") }
    var matCostInput by rememberSaveable { mutableStateOf("") }
    var minAlertInput by rememberSaveable { mutableStateOf("10.0") }

    LaunchedEffect(addInventoryItemTrigger) {
        if (addInventoryItemTrigger > 0) {
            matNameInput = ""
            matSkuInput = getNextSequentialSku(rawMaterials)
            matCategoryInput = "Raw Ingredients"
            matCostInput = ""
            minAlertInput = "10.0"
            matUnitInput = "pcs"
            showAddMaterialDialog = true
        }
    }

    LaunchedEffect(rawMaterials) {
        dbHelper.checkAndTriggerLowStockNotifications(context)
    }

    val categoryOptions = remember {
        listOf(
            "Raw Ingredients",
            "Coffee Beans & Tea",
            "Syrups & Flavors",
            "Dairy & Milk",
            "Powders & Mixes",
            "Base / Sauces",
            "Packaging & Disposables",
            "Cleaning & Store Supplies"
        )
    }

    val availableCategories = remember(rawMaterials, categoryOptions) {
        (categoryOptions + rawMaterials.map { it.category }).distinct().filter { it.isNotBlank() }
    }

    val filterPillOptions = remember(availableCategories) {
        (listOf("All Items", "Low/Out of Stock") + availableCategories).distinct()
    }

    val displayedMaterials = remember(rawMaterials, selectedInventoryFilter, inventorySearchQuery) {
        var result = when {
            selectedInventoryFilter.equals("All Items", ignoreCase = true) -> rawMaterials
            selectedInventoryFilter.equals("Low/Out of Stock", ignoreCase = true) -> rawMaterials.filter { it.stock <= it.minStockAlert }
            else -> rawMaterials.filter { it.category.equals(selectedInventoryFilter, ignoreCase = true) }
        }

        if (inventorySearchQuery.isNotBlank()) {
            result = result.filter { item ->
                item.name.contains(inventorySearchQuery, ignoreCase = true) ||
                item.sku.contains(inventorySearchQuery, ignoreCase = true) ||
                item.category.contains(inventorySearchQuery, ignoreCase = true) ||
                item.unit.contains(inventorySearchQuery, ignoreCase = true)
            }
        }

        result.sortedWith(
            compareByDescending<RawMaterialItem> { it.stock <= it.minStockAlert }
                .thenBy { it.stock }
                .thenBy { it.name }
        )
    }

    val tableListState = rememberLazyListState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = (12 * uiScale).dp, vertical = (8 * uiScale).dp)
    ) {
        Card(
            shape = com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
            modifier = Modifier.fillMaxSize().clip(com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape)
        ) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val isWidescreen = maxWidth >= 880.dp
                val isPortraitInventory = maxWidth < 800.dp
                val contentWidth = if (isWidescreen) maxWidth else (960 * uiScale).dp
                val inventoryCategoryScrollState = rememberScrollState()
                var isInventorySearchExpanded by remember { mutableStateOf(false) }

                LaunchedEffect(inventoryCategoryScrollState.isScrollInProgress) {
                    if (inventoryCategoryScrollState.isScrollInProgress && isInventorySearchExpanded) {
                        inventorySearchQuery = ""
                        isInventorySearchExpanded = false
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = (12 * uiScale).dp, vertical = (10 * uiScale).dp),
                    verticalArrangement = Arrangement.spacedBy((10 * uiScale).dp)
                ) {
                    // Full-Width Category Filter Pill Row with Static Pinned Search Bar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = (4 * uiScale).dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (isPortraitInventory) {
                            Box(
                                modifier = Modifier
                                    .height((36 * uiScale).dp)
                                    .animateContentSize()
                            ) {
                                if (!isInventorySearchExpanded && inventorySearchQuery.isEmpty()) {
                                    Surface(
                                        onClick = { isInventorySearchExpanded = true },
                                        shape = CircleShape,
                                        color = MaterialTheme.colorScheme.surfaceVariant,
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                                        shadowElevation = 1.dp,
                                        modifier = Modifier.size((36 * uiScale).dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                painter = painterResource(id = R.drawable.sharp_search_24),
                                                contentDescription = "Search",
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size((18 * uiScale).dp)
                                            )
                                        }
                                    }
                                } else {
                                    val focusRequester = remember { FocusRequester() }
                                    LaunchedEffect(Unit) {
                                        focusRequester.requestFocus()
                                    }
                                    PosSearchBar(
                                        query = inventorySearchQuery,
                                        onQueryChange = {
                                            inventorySearchQuery = it
                                            if (it.isEmpty()) {
                                                isInventorySearchExpanded = false
                                            }
                                        },
                                        onClose = {
                                            inventorySearchQuery = ""
                                            isInventorySearchExpanded = false
                                        },
                                        placeholderText = "Search...",
                                        uiScale = uiScale,
                                        fontSize = (12 * uiScale).sp,
                                        modifier = Modifier
                                            .width((160 * uiScale).dp)
                                            .focusRequester(focusRequester)
                                    )
                                }
                            }
                        } else {
                            PosSearchBar(
                                query = inventorySearchQuery,
                                onQueryChange = { inventorySearchQuery = it },
                                placeholderText = "Search...",
                                uiScale = uiScale,
                                modifier = Modifier.width((220 * uiScale).dp)
                            )
                        }

                        Spacer(modifier = Modifier.width((8 * uiScale).dp))

                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .horizontalScroll(inventoryCategoryScrollState),
                            horizontalArrangement = Arrangement.spacedBy((8 * uiScale).dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            filterPillOptions.forEach { filterOpt ->
                                val isSelected = selectedInventoryFilter.equals(filterOpt, ignoreCase = true)
                                FilterChip(
                                    selected = isSelected,
                                    onClick = {
                                        selectedInventoryFilter = filterOpt
                                        if (isPortraitInventory && isInventorySearchExpanded) {
                                            inventorySearchQuery = ""
                                            isInventorySearchExpanded = false
                                        }
                                    },
                                    label = {
                                        Text(
                                            text = filterOpt,
                                            fontSize = (11.5 * uiScale).sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    },
                                    shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape,
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                                        selectedLabelColor = Color.White,
                                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                        labelColor = MaterialTheme.colorScheme.onSurface
                                    )
                                )
                            }
                        }
                    }

                    // 2. ISOLATED SCROLLABLE DATA TABLE CONTAINER
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .horizontalScroll(rememberScrollState())
                    ) {
                        Column(
                            modifier = Modifier
                                .width(contentWidth)
                                .fillMaxHeight()
                        ) {
                            // Fixed Table Header Row
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    val m01 = (if (isWidescreen) Modifier.weight(0.09f) else Modifier.width((88 * uiScale).dp)).padding(end = 6.dp)
                                    val m02 = (if (isWidescreen) Modifier.weight(0.165f) else Modifier.width((160 * uiScale).dp)).padding(end = 8.dp)
                                    val m03 = (if (isWidescreen) Modifier.weight(0.16f) else Modifier.width((150 * uiScale).dp)).padding(end = 6.dp)
                                    val m04 = (if (isWidescreen) Modifier.weight(0.055f) else Modifier.width((52 * uiScale).dp)).padding(end = 4.dp)
                                    val m05 = (if (isWidescreen) Modifier.weight(0.095f) else Modifier.width((95 * uiScale).dp)).padding(end = 6.dp)
                                    val m06 = (if (isWidescreen) Modifier.weight(0.125f) else Modifier.width((118 * uiScale).dp)).padding(end = 6.dp)
                                    val m07 = (if (isWidescreen) Modifier.weight(0.08f) else Modifier.width((78 * uiScale).dp)).padding(end = 6.dp)
                                    val m08 = (if (isWidescreen) Modifier.weight(0.105f) else Modifier.width((95 * uiScale).dp)).padding(end = 4.dp)
                                    val m09 = if (isWidescreen) Modifier.weight(0.125f) else Modifier.width((100 * uiScale).dp)

                                    Text("SKU / Item ID", fontSize = (12.5 * uiScale).sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer, maxLines = 1, softWrap = false, modifier = m01)
                                    Text("Item Name", fontSize = (12.5 * uiScale).sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer, maxLines = 1, softWrap = false, modifier = m02)
                                    Text("Category", fontSize = (12.5 * uiScale).sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer, maxLines = 1, softWrap = false, modifier = m03)
                                    Text("Unit", fontSize = (12.5 * uiScale).sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer, maxLines = 1, softWrap = false, modifier = m04)
                                    Text("Current Stock", fontSize = (12.5 * uiScale).sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer, maxLines = 1, softWrap = false, modifier = m05)
                                    Text("Reorder Threshold", fontSize = (12.5 * uiScale).sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer, maxLines = 1, softWrap = false, modifier = m06)
                                    Text("Unit Cost", fontSize = (12.5 * uiScale).sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer, maxLines = 1, softWrap = false, modifier = m07)
                                    Text("Status", fontSize = (12.5 * uiScale).sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer, maxLines = 1, softWrap = false, modifier = m08)
                                    Text("Actions", fontSize = (12.5 * uiScale).sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer, textAlign = TextAlign.Center, maxLines = 1, softWrap = false, modifier = m09)
                                }
                            }
                            HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant)

                            // Table Data Rows
                            LazyColumn(
                                state = tableListState,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f)
                            ) {
                                if (displayedMaterials.isEmpty()) {
                                    item {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height((180 * uiScale).dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "No inventory items found for '$selectedInventoryFilter'.",
                                                fontSize = (13.5 * uiScale).sp,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    }
                                } else {
                                    items(displayedMaterials, key = { it.id }, contentType = { "material_row" }) { mat ->
                                        val isOutOfStock = mat.stock <= 0.0
                                        val isLowStock = mat.stock <= mat.minStockAlert

                                        Column(modifier = Modifier.fillMaxWidth()) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                val m01 = (if (isWidescreen) Modifier.weight(0.09f) else Modifier.width((88 * uiScale).dp)).padding(end = 6.dp)
                                                val m02 = (if (isWidescreen) Modifier.weight(0.165f) else Modifier.width((160 * uiScale).dp)).padding(end = 8.dp)
                                                val m03 = (if (isWidescreen) Modifier.weight(0.16f) else Modifier.width((150 * uiScale).dp)).padding(end = 6.dp)
                                                val m04 = (if (isWidescreen) Modifier.weight(0.055f) else Modifier.width((52 * uiScale).dp)).padding(end = 4.dp)
                                                val m05 = (if (isWidescreen) Modifier.weight(0.095f) else Modifier.width((95 * uiScale).dp)).padding(end = 6.dp)
                                                val m06 = (if (isWidescreen) Modifier.weight(0.125f) else Modifier.width((118 * uiScale).dp)).padding(end = 6.dp)
                                                val m07 = (if (isWidescreen) Modifier.weight(0.08f) else Modifier.width((78 * uiScale).dp)).padding(end = 6.dp)
                                                val m08 = (if (isWidescreen) Modifier.weight(0.105f) else Modifier.width((95 * uiScale).dp)).padding(end = 4.dp)
                                                val m09 = if (isWidescreen) Modifier.weight(0.125f) else Modifier.width((100 * uiScale).dp)

                                                // 1. SKU
                                                Text(mat.sku, fontSize = (12.5 * uiScale).sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = m01)

                                                // 2. Item Name
                                                Text(mat.name, fontSize = (14 * uiScale).sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface, modifier = m02, maxLines = 1, overflow = TextOverflow.Ellipsis)

                                                // 3. Category Dropdown Selector
                                                var categoryMenuExpanded by remember { mutableStateOf(false) }

                                                Box(modifier = m03) {
                                                    Surface(
                                                        color = MaterialTheme.colorScheme.secondaryContainer,
                                                        shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape,
                                                        border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                                                        modifier = Modifier
                                                            .clip(com.example.infusion_pos.shared.theme.OneUiTokens.PillShape)
                                                            .clickable { categoryMenuExpanded = true }
                                                    ) {
                                                        Row(
                                                            verticalAlignment = Alignment.CenterVertically,
                                                            horizontalArrangement = Arrangement.SpaceBetween,
                                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                                        ) {
                                                            Text(
                                                                text = mat.category,
                                                                fontSize = (11.5 * uiScale).sp,
                                                                fontWeight = FontWeight.Bold,
                                                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                                                modifier = Modifier.weight(1f, fill = false),
                                                                maxLines = 1,
                                                                overflow = TextOverflow.Ellipsis
                                                            )
                                                            Spacer(modifier = Modifier.width(4.dp))
                                                            Icon(
                                                                painter = painterResource(id = R.drawable.expand),
                                                                contentDescription = "Select Category",
                                                                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                                                modifier = Modifier.size((11 * uiScale).dp)
                                                            )
                                                        }
                                                    }

                                                    DropdownMenu(
                                                        expanded = categoryMenuExpanded,
                                                        onDismissRequest = { categoryMenuExpanded = false }
                                                    ) {
                                                        availableCategories.forEach { cat ->
                                                            val isSelected = cat == mat.category
                                                            DropdownMenuItem(
                                                                text = {
                                                                    Text(
                                                                        text = cat,
                                                                        fontSize = (12 * uiScale).sp,
                                                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                                                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                                                    )
                                                                },
                                                                onClick = {
                                                                    categoryMenuExpanded = false
                                                                    if (cat != mat.category) {
                                                                        val newCategorySku = getNextSequentialSku(rawMaterials, cat)
                                                                        dbHelper.updateRawMaterial(
                                                                            id = mat.id,
                                                                            name = mat.name,
                                                                            stock = mat.stock,
                                                                            unit = mat.unit,
                                                                            minStockAlert = mat.minStockAlert,
                                                                            sku = newCategorySku,
                                                                            category = cat,
                                                                            unitCost = mat.unitCost
                                                                        )
                                                                        rawMaterials = dbHelper.getRawMaterials()
                                                                        onShowNotification("Category for '${mat.name}' updated to '$cat' (SKU: $newCategorySku)")
                                                                    }
                                                                },
                                                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                                            )
                                                        }
                                                    }
                                                }

                                                // 4. Unit
                                                Text(mat.unit, fontSize = (12.5 * uiScale).sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = m04)

                                                // 5. Current Stock
                                                Text(
                                                    text = if (mat.stock % 1.0 == 0.0) mat.stock.toInt().toString() else String.format(Locale.US, "%.1f", mat.stock),
                                                    fontSize = (13.5 * uiScale).sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (isOutOfStock) PaletteRed else if (isLowStock) PaletteAmber else MaterialTheme.colorScheme.onSurface,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = m05
                                                )

                                                // 6. Reorder Threshold
                                                Text(
                                                    text = "${if (mat.minStockAlert % 1.0 == 0.0) mat.minStockAlert.toInt().toString() else mat.minStockAlert} ${mat.unit}",
                                                    fontSize = (12.5 * uiScale).sp,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = m06
                                                )

                                                // 7. Unit Cost
                                                Text(
                                                    text = if (mat.unitCost > 0) "₱${String.format(Locale.US, "%.2f", mat.unitCost)}" else "—",
                                                    fontSize = (12.5 * uiScale).sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = m07
                                                )

                                                // 8. Status Badge
                                                Box(
                                                    modifier = m08,
                                                    contentAlignment = Alignment.CenterStart
                                                ) {
                                                    val (statusText, statusBg, statusFg) = when {
                                                        isOutOfStock -> Triple("Out of Stock", PaletteRed, Color.White)
                                                        isLowStock -> Triple("Low Stock", PaletteAmber, Color.White)
                                                        else -> Triple("In Stock", Color(0xFF48BB84), Color.White)
                                                    }

                                                    Surface(
                                                        color = statusBg,
                                                        shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape
                                                    ) {
                                                        Text(
                                                            text = statusText,
                                                            fontSize = (11 * uiScale).sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = statusFg,
                                                            maxLines = 1,
                                                            softWrap = false,
                                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                                        )
                                                    }
                                                }

                                                // 9. Quick Actions Column
                                                Row(
                                                    modifier = m09,
                                                    horizontalArrangement = Arrangement.spacedBy((2 * uiScale).dp, Alignment.CenterHorizontally),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    IconButton(onClick = { showRestockMaterial = mat }, modifier = Modifier.size((28 * uiScale).dp)) {
                                                        Icon(
                                                            painter = painterResource(id = R.drawable.add),
                                                            contentDescription = "Restock",
                                                            tint = MaterialTheme.colorScheme.primary,
                                                            modifier = Modifier.size((18 * uiScale).dp)
                                                        )
                                                    }
                                                    IconButton(onClick = { showEditMaterialDialog = mat }, modifier = Modifier.size((28 * uiScale).dp)) {
                                                        Icon(
                                                            painter = painterResource(id = R.drawable.edit),
                                                            contentDescription = "Edit",
                                                            tint = PaletteAmber,
                                                            modifier = Modifier.size((18 * uiScale).dp)
                                                        )
                                                    }
                                                    IconButton(onClick = { pendingDeleteMaterial = mat; SoundManager(ctx).vibrateDevice() }, modifier = Modifier.size((28 * uiScale).dp)) {
                                                        Icon(
                                                            painter = painterResource(id = R.drawable.delete),
                                                            contentDescription = "Delete",
                                                            tint = PaletteRed,
                                                            modifier = Modifier.size((18 * uiScale).dp)
                                                        )
                                                    }
                                                }
                                            }
                                            HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    val unitOptions = remember { listOf("g", "kg", "ml", "L", "pcs", "pack", "box", "can", "bottle", "tbsp", "tsp", "shots", "oz", "scoop", "slice", "serving") }

    // Quick Restock Dialog
    showRestockMaterial?.let { mat ->
        var restockQtyInput by rememberSaveable { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showRestockMaterial = null },
            containerColor = MaterialTheme.colorScheme.surface,
            shape = com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape,
            modifier = Modifier.widthIn(min = (280 * uiScale).dp, max = (380 * uiScale).dp).wrapContentHeight().clip(com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape),
            title = { Text("⚡ Quick Restock: ${mat.name}", fontSize = (15 * uiScale).sp, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Current Stock: ${mat.stock} ${mat.unit}", fontSize = (12.5 * uiScale).sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    OutlinedTextField(
                        value = restockQtyInput,
                        onValueChange = { restockQtyInput = it },
                        label = { Text("Add Stock Quantity (${mat.unit})") },
                        placeholder = { Text("e.g. 500") },
                        singleLine = true,
                        shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val addQty = restockQtyInput.toDoubleOrNull() ?: 0.0
                        if (addQty > 0) {
                            dbHelper.restockRawMaterial(mat.id, addQty)
                            rawMaterials = dbHelper.getRawMaterials()
                            showRestockMaterial = null
                            onShowNotification("Added +$addQty ${mat.unit} to ${mat.name}!")
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape
                ) { Text("Restock Now", color = Color.White, fontWeight = FontWeight.Bold) }
            },
            dismissButton = { TextButton(onClick = { showRestockMaterial = null }) { Text("Cancel", color = MaterialTheme.colorScheme.onSurface) } }
        )
    }

    pendingDeleteMaterial?.let { mat ->
        AlertDialog(
            onDismissRequest = { pendingDeleteMaterial = null },
            containerColor = MaterialTheme.colorScheme.surface,
            shape = com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape,
            modifier = Modifier.widthIn(min = (280 * uiScale).dp, max = (400 * uiScale).dp).wrapContentHeight().clip(com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape),
            title = {
                Text("Move to Recycle Bin?", fontSize = (16 * uiScale).sp, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
            },
            text = {
                Text(
                    text = "Are you sure you want to move '${mat.name}' (${mat.sku}) to the Recycle Bin? You can restore it later from Settings → Recycle Bin.",
                    fontSize = (13 * uiScale).sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val deletedName = mat.name
                        dbHelper.deleteRawMaterial(mat.id)
                        rawMaterials = dbHelper.getRawMaterials()
                        pendingDeleteMaterial = null
                        onRequestRefresh()
                        onShowNotification("Inventory item '$deletedName' moved to Recycle Bin!")
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PaletteRed),
                    shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape
                ) {
                    Text("Move to Bin", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteMaterial = null }) {
                    Text("Cancel", color = MaterialTheme.colorScheme.onSurface)
                }
            }
        )
    }

    if (showAddMaterialDialog) {
        var qtyInput by rememberSaveable { mutableStateOf("") }
        var minAlertInput by rememberSaveable { mutableStateOf("10.0") }
        var unitDropdownExpanded by remember { mutableStateOf(false) }
        var categoryDropdownExpanded by remember { mutableStateOf(false) }
        var skuError by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { showAddMaterialDialog = false },
            containerColor = MaterialTheme.colorScheme.surface,
            shape = com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape,
            modifier = Modifier.widthIn(min = (280 * uiScale).dp, max = (440 * uiScale).dp).wrapContentHeight().clip(com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape),
            title = { Text("Add Inventory Item", fontSize = (16 * uiScale).sp, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).imePadding(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = matNameInput,
                        onValueChange = { matNameInput = it },
                        label = { Text("Item Name") },
                        placeholder = { Text("e.g. Paper Cups (16oz)") },
                        singleLine = true,
                        shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape,
                        modifier = Modifier.fillMaxWidth()
                    )

                    ExposedDropdownMenuBox(
                        expanded = categoryDropdownExpanded,
                        onExpandedChange = { categoryDropdownExpanded = !categoryDropdownExpanded },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            value = matCategoryInput,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Inventory Category") },
                            shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape,
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryDropdownExpanded) },
                            modifier = Modifier.menuAnchor(ExposedDropdownMenuAnchorType.PrimaryEditable, enabled = true).fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = categoryDropdownExpanded,
                            onDismissRequest = { categoryDropdownExpanded = false }
                        ) {
                            categoryOptions.forEach { cat ->
                                DropdownMenuItem(
                                    text = { Text(cat, fontSize = (13 * uiScale).sp, color = MaterialTheme.colorScheme.onSurface) },
                                    onClick = {
                                        matCategoryInput = cat
                                        matSkuInput = getNextSequentialSku(rawMaterials, cat)
                                        skuError = null
                                        categoryDropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = matSkuInput,
                        onValueChange = { newValue ->
                            matSkuInput = newValue
                            val clean = newValue.trim()
                            skuError = if (clean.isNotBlank() && rawMaterials.any { it.sku.equals(clean, ignoreCase = true) }) {
                                "This SKU already exists. Please enter a unique SKU"
                            } else {
                                null
                            }
                        },
                        label = { Text("SKU / Item ID") },
                        placeholder = { Text("e.g. ${getCategoryPrefix(matCategoryInput)}001") },
                        shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape,
                        trailingIcon = {
                            IconButton(
                                onClick = {
                                    matSkuInput = getNextSequentialSku(rawMaterials, matCategoryInput)
                                    skuError = null
                                }
                            ) {
                                Icon(
                                    painter = painterResource(id = R.drawable.refresh),
                                    contentDescription = "Auto-Generate SKU",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size((20 * uiScale).dp)
                                )
                            }
                        },
                        isError = skuError != null,
                        supportingText = {
                            if (skuError != null) {
                                Text(skuError!!, color = MaterialTheme.colorScheme.error, fontSize = (11 * uiScale).sp)
                            }
                        },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = qtyInput,
                        onValueChange = { qtyInput = it },
                        label = { Text("Initial Stock Quantity") },
                        placeholder = { Text("e.g. 100") },
                        singleLine = true,
                        shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = matCostInput,
                        onValueChange = { matCostInput = it },
                        label = { Text("Unit Cost (₱)") },
                        placeholder = { Text("e.g. 25.00") },
                        singleLine = true,
                        shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = minAlertInput,
                        onValueChange = { minAlertInput = it },
                        label = { Text("Reorder Point / Low Stock Threshold") },
                        placeholder = { Text("Default: 10.0") },
                        singleLine = true,
                        shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.fillMaxWidth()
                    )

                    ExposedDropdownMenuBox(
                        expanded = unitDropdownExpanded,
                        onExpandedChange = { unitDropdownExpanded = !unitDropdownExpanded },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            value = matUnitInput,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Unit of Measurement") },
                            shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape,
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = unitDropdownExpanded) },
                            modifier = Modifier.menuAnchor(ExposedDropdownMenuAnchorType.PrimaryEditable, enabled = true).fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = unitDropdownExpanded,
                            onDismissRequest = { unitDropdownExpanded = false }
                        ) {
                            unitOptions.forEach { u ->
                                DropdownMenuItem(
                                    text = { Text(u, fontSize = (13 * uiScale).sp, color = MaterialTheme.colorScheme.onSurface) },
                                    onClick = {
                                        matUnitInput = u
                                        unitDropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val s = qtyInput.toDoubleOrNull() ?: 0.0
                        val minAlert = minAlertInput.toDoubleOrNull() ?: 10.0
                        val cost = matCostInput.toDoubleOrNull() ?: 0.0

                        var finalSku = matSkuInput.trim()
                        if (finalSku.isBlank()) {
                            finalSku = getNextSequentialSku(rawMaterials, matCategoryInput)
                            matSkuInput = finalSku
                        }

                        if (rawMaterials.any { it.sku.equals(finalSku, ignoreCase = true) }) {
                            skuError = "This SKU already exists. Please enter a unique SKU"
                            return@Button
                        }

                        if (matNameInput.isNotBlank()) {
                            val addedName = matNameInput.trim()
                            dbHelper.addRawMaterial(addedName, s, matUnitInput.trim(), minAlert, finalSku, matCategoryInput, cost)
                            rawMaterials = dbHelper.getRawMaterials()
                            showAddMaterialDialog = false
                            matNameInput = ""
                            matSkuInput = ""
                            qtyInput = ""
                            matCostInput = ""
                            skuError = null
                            onShowNotification("Inventory item '$addedName' added!")
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape
                ) { Text("Add Item", color = Color.White, fontWeight = FontWeight.Bold) }
            },
            dismissButton = { TextButton(onClick = { showAddMaterialDialog = false }) { Text("Cancel", color = MaterialTheme.colorScheme.onSurface) } }
        )
    }

    showEditMaterialDialog?.let { mat ->
        var editName by rememberSaveable { mutableStateOf(mat.name) }
        var editStock by rememberSaveable { mutableStateOf(mat.stock.toString()) }
        var editMinAlert by rememberSaveable { mutableStateOf(mat.minStockAlert.toString()) }
        var editUnit by rememberSaveable { mutableStateOf(mat.unit) }
        var editSku by rememberSaveable { mutableStateOf(mat.sku) }
        var editCategory by rememberSaveable { mutableStateOf(mat.category) }
        var editCost by rememberSaveable { mutableStateOf(if (mat.unitCost > 0) mat.unitCost.toString() else "") }
        var editSkuError by remember { mutableStateOf<String?>(null) }

        var editUnitDropdownExpanded by remember { mutableStateOf(false) }
        var editCategoryDropdownExpanded by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { showEditMaterialDialog = null },
            containerColor = MaterialTheme.colorScheme.surface,
            shape = com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape,
            modifier = Modifier.widthIn(min = (280 * uiScale).dp, max = (440 * uiScale).dp).wrapContentHeight().clip(com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape),
            title = { Text("Edit Inventory Item", fontSize = (16 * uiScale).sp, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).imePadding(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = editName,
                        onValueChange = { editName = it },
                        label = { Text("Item Name") },
                        singleLine = true,
                        shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape,
                        modifier = Modifier.fillMaxWidth()
                    )

                    ExposedDropdownMenuBox(
                        expanded = editCategoryDropdownExpanded,
                        onExpandedChange = { editCategoryDropdownExpanded = !editCategoryDropdownExpanded },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            value = editCategory,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Inventory Category") },
                            shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape,
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = editCategoryDropdownExpanded) },
                            modifier = Modifier.menuAnchor(ExposedDropdownMenuAnchorType.PrimaryEditable, enabled = true).fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = editCategoryDropdownExpanded,
                            onDismissRequest = { editCategoryDropdownExpanded = false }
                        ) {
                            categoryOptions.forEach { cat ->
                                DropdownMenuItem(
                                    text = { Text(cat, fontSize = (13 * uiScale).sp, color = MaterialTheme.colorScheme.onSurface) },
                                    onClick = {
                                        val oldPrefix = getCategoryPrefix(editCategory)
                                        editCategory = cat
                                        editCategoryDropdownExpanded = false
                                        if (editSku.isBlank() || editSku.startsWith(oldPrefix, ignoreCase = true) || editSku.startsWith("SKU-", ignoreCase = true)) {
                                            editSku = getNextSequentialSku(rawMaterials, cat)
                                            editSkuError = null
                                        }
                                    }
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = editSku,
                        onValueChange = { newValue ->
                            editSku = newValue
                            val clean = newValue.trim()
                            editSkuError = if (clean.isNotBlank() && rawMaterials.any { it.id != mat.id && it.sku.equals(clean, ignoreCase = true) }) {
                                "This SKU already exists. Please enter a unique SKU"
                            } else {
                                null
                            }
                        },
                        label = { Text("SKU / Item ID") },
                        shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape,
                        trailingIcon = {
                            IconButton(
                                onClick = {
                                    editSku = getNextSequentialSku(rawMaterials, editCategory)
                                    editSkuError = null
                                }
                            ) {
                                Icon(
                                    painter = painterResource(id = R.drawable.refresh),
                                    contentDescription = "Auto-Generate SKU",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size((20 * uiScale).dp)
                                )
                            }
                        },
                        isError = editSkuError != null,
                        supportingText = {
                            if (editSkuError != null) {
                                Text(editSkuError!!, color = MaterialTheme.colorScheme.error, fontSize = (11 * uiScale).sp)
                            }
                        },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = editStock,
                        onValueChange = { editStock = it },
                        label = { Text("Stock Quantity") },
                        singleLine = true,
                        shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = editCost,
                        onValueChange = { editCost = it },
                        label = { Text("Unit Cost (₱)") },
                        placeholder = { Text("e.g. 25.00") },
                        singleLine = true,
                        shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = editMinAlert,
                        onValueChange = { editMinAlert = it },
                        label = { Text("Reorder Point / Threshold") },
                        singleLine = true,
                        shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.fillMaxWidth()
                    )

                    ExposedDropdownMenuBox(
                        expanded = editUnitDropdownExpanded,
                        onExpandedChange = { editUnitDropdownExpanded = !editUnitDropdownExpanded },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            value = editUnit,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Unit of Measurement") },
                            shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape,
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = editUnitDropdownExpanded) },
                            modifier = Modifier.menuAnchor(ExposedDropdownMenuAnchorType.PrimaryEditable, enabled = true).fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = editUnitDropdownExpanded,
                            onDismissRequest = { editUnitDropdownExpanded = false }
                        ) {
                            unitOptions.forEach { u ->
                                DropdownMenuItem(
                                    text = { Text(u, fontSize = (13 * uiScale).sp, color = MaterialTheme.colorScheme.onSurface) },
                                    onClick = {
                                        editUnit = u
                                        editUnitDropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val s = editStock.toDoubleOrNull() ?: mat.stock
                        val minAlert = editMinAlert.toDoubleOrNull() ?: mat.minStockAlert
                        val cost = editCost.toDoubleOrNull() ?: mat.unitCost

                        var finalSku = editSku.trim()
                        if (finalSku.isBlank()) {
                            finalSku = getNextSequentialSku(rawMaterials, editCategory)
                            editSku = finalSku
                        }

                        if (rawMaterials.any { it.id != mat.id && it.sku.equals(finalSku, ignoreCase = true) }) {
                            editSkuError = "This SKU already exists. Please enter a unique SKU"
                            return@Button
                        }

                        if (editName.isNotBlank()) {
                            val updatedName = editName.trim()
                            dbHelper.updateRawMaterial(mat.id, updatedName, s, editUnit.trim(), minAlert, finalSku, editCategory, cost)
                            rawMaterials = dbHelper.getRawMaterials()
                            showEditMaterialDialog = null
                            onShowNotification("Inventory item '$updatedName' updated!")
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PaletteAmber),
                    shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape
                ) { Text("Save", color = Color.White, fontWeight = FontWeight.Bold) }
            },
            dismissButton = { TextButton(onClick = { showEditMaterialDialog = null }) { Text("Cancel", color = MaterialTheme.colorScheme.onSurface) } }
        )
    }
}

// 6. RECIPE & PACKAGING BOM MAPPINGS TAB
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecipeBOMTab(
    dbHelper: DatabaseHelper,
    refreshTrigger: Int = 0,
    uiScale: Float,
    exportTemplateTrigger: Int = 0,
    importExcelTrigger: Int = 0,
    onShowNotification: (String) -> Unit = {},
    onRequestRefresh: () -> Unit = {}
) {
    var recipeBOM by remember { mutableStateOf<List<RecipeBOMItem>>(emptyList()) }
    var rawMaterials by remember { mutableStateOf<List<RawMaterialItem>>(emptyList()) }
    var products by remember { mutableStateOf<List<Product>>(emptyList()) }

    LaunchedEffect(refreshTrigger) {
        withContext(kotlinx.coroutines.Dispatchers.IO) {
            val bom = dbHelper.getRecipeBOM()
            val mats = dbHelper.getRawMaterials()
            val prods = dbHelper.getAllProducts()
            withContext(kotlinx.coroutines.Dispatchers.Main) {
                recipeBOM = bom
                rawMaterials = mats
                products = prods
            }
        }
    }

    val unitOptions = remember { listOf("g", "kg", "ml", "L", "pcs", "pack", "box", "can", "bottle", "tbsp", "tsp", "shots", "oz", "scoop", "slice", "serving") }

    var recipeSearchQuery by rememberSaveable { mutableStateOf("") }
    var selectedProductForBOM by remember { mutableStateOf<Product?>(null) }
    var selectedIngredientForEdit by remember { mutableStateOf<RecipeBOMItem?>(null) }
    var pendingDeleteProductRecipe by remember { mutableStateOf<Product?>(null) }
    var pendingRemoveIngredient by remember { mutableStateOf<RecipeBOMItem?>(null) }
    var importSummaryDialogResult by remember { mutableStateOf<BomImportResult?>(null) }
    val expandedCategories = remember { mutableStateMapOf<String, Boolean>() }

    val context = LocalContext.current
    val ctx = context

    val coroutineScope = rememberCoroutineScope()

    val importExcelLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            coroutineScope.launch(kotlinx.coroutines.Dispatchers.IO) {
                try {
                    val inputStream = context.contentResolver.openInputStream(uri)
                    if (inputStream != null) {
                        val result = dbHelper.importRecipeBOMFromExcel(inputStream)
                        val updatedBOM = dbHelper.getRecipeBOM()
                        withContext(kotlinx.coroutines.Dispatchers.Main) {
                            recipeBOM = updatedBOM
                            onRequestRefresh()
                            if (result.errorMessages.isNotEmpty()) {
                                importSummaryDialogResult = result
                            } else {
                                onShowNotification("Recipe Excel import completed! (${result.importedCount} new, ${result.updatedCount} updated)")
                            }
                        }
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                    withContext(kotlinx.coroutines.Dispatchers.Main) {
                        onShowNotification("Failed to import Excel: ${e.localizedMessage}")
                    }
                }
            }
        }
    }

    val exportTemplateLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
    ) { uri ->
        if (uri != null) {
            coroutineScope.launch(kotlinx.coroutines.Dispatchers.IO) {
                try {
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        val (bomRows, unconfiguredRows) = dbHelper.exportSampleRecipeBOMExcelTemplate(out)
                        withContext(kotlinx.coroutines.Dispatchers.Main) {
                            onShowNotification("Recipe Excel exported! ($bomRows saved BOM rows, $unconfiguredRows product starters)")
                        }
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                    withContext(kotlinx.coroutines.Dispatchers.Main) {
                        onShowNotification("Failed to save template: ${e.localizedMessage}")
                    }
                }
            }
        }
    }

    LaunchedEffect(exportTemplateTrigger) {
        if (exportTemplateTrigger > 0) {
            val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
            exportTemplateLauncher.launch("Sample_Recipe_BOM_Template_$timestamp.xlsx")
        }
    }

    LaunchedEffect(importExcelTrigger) {
        if (importExcelTrigger > 0) {
            try {
                importExcelLauncher.launch("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
            } catch (_: Exception) {
                importExcelLauncher.launch("*/*")
            }
        }
    }

    var selectedBomFilter by rememberSaveable { mutableStateOf("All") }

    val bomCategories = remember(products) {
        listOf("All") + (products.map { it.category } + listOf(
            "Classic Coffee", "Non-Coffee", "Signature Infusions", "Botanical Brews",
            "All-Day Breakfast", "Pasta Specials", "Mains & Sandwiches", "Savory Snacks",
            "Add-on Extras", "Pastries", "Souvenirs"
        )).distinct().filter { it.isNotBlank() }
    }

    val filteredProducts = remember(products, recipeBOM, recipeSearchQuery, selectedBomFilter) {
        var res = products
        if (!selectedBomFilter.equals("All", ignoreCase = true)) {
            res = res.filter { it.category.equals(selectedBomFilter, ignoreCase = true) }
        }
        if (recipeSearchQuery.isNotBlank()) {
            res = res.filter { prod ->
                prod.name.contains(recipeSearchQuery, ignoreCase = true) ||
                prod.category.contains(recipeSearchQuery, ignoreCase = true) ||
                recipeBOM.any { bom -> bom.productId == prod.id && bom.inventoryName.contains(recipeSearchQuery, ignoreCase = true) }
            }
        }
        res
    }

    val groupedProducts = filteredProducts.groupBy { it.category }.toList()

    Column(modifier = Modifier.fillMaxSize().padding(start = (12 * uiScale).dp, end = (12 * uiScale).dp, top = (4 * uiScale).dp, bottom = (12 * uiScale).dp)) {
        // Horizontal Pill Filter Row with Inline Search Bar
        val bomCategoryScrollState = rememberScrollState()
        val bomCategoryCoroutineScope = rememberCoroutineScope()
        @Suppress("DEPRECATION")
        val isPortraitBom = LocalConfiguration.current.screenWidthDp < 800
        var isBomSearchExpanded by remember { mutableStateOf(false) }

        LaunchedEffect(bomCategoryScrollState.isScrollInProgress) {
            if (bomCategoryScrollState.isScrollInProgress && isBomSearchExpanded) {
                recipeSearchQuery = ""
                isBomSearchExpanded = false
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = (6 * uiScale).dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (isPortraitBom) {
                Box(
                    modifier = Modifier
                        .height((36 * uiScale).dp)
                        .animateContentSize()
                ) {
                    if (!isBomSearchExpanded && recipeSearchQuery.isEmpty()) {
                        Surface(
                            onClick = { isBomSearchExpanded = true },
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                            shadowElevation = 1.dp,
                            modifier = Modifier.size((36 * uiScale).dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    painter = painterResource(id = R.drawable.sharp_search_24),
                                    contentDescription = "Search",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size((18 * uiScale).dp)
                                )
                            }
                        }
                    } else {
                        val focusRequester = remember { FocusRequester() }
                        LaunchedEffect(Unit) {
                            focusRequester.requestFocus()
                        }
                        PosSearchBar(
                            query = recipeSearchQuery,
                            onQueryChange = {
                                recipeSearchQuery = it
                                if (it.isEmpty()) {
                                    isBomSearchExpanded = false
                                }
                            },
                            onClose = {
                                recipeSearchQuery = ""
                                isBomSearchExpanded = false
                            },
                            placeholderText = "Search...",
                            uiScale = uiScale,
                            fontSize = (12 * uiScale).sp,
                            modifier = Modifier
                                .width((160 * uiScale).dp)
                                .focusRequester(focusRequester)
                        )
                    }
                }
            } else {
                PosSearchBar(
                    query = recipeSearchQuery,
                    onQueryChange = { recipeSearchQuery = it },
                    placeholderText = "Search...",
                    uiScale = uiScale,
                    modifier = Modifier.width((220 * uiScale).dp)
                )
            }

            Spacer(modifier = Modifier.width((8 * uiScale).dp))

            Row(
                modifier = Modifier
                    .weight(1f)
                    .horizontalScroll(bomCategoryScrollState)
                    .pointerInput(Unit) {
                        awaitPointerEventScope {
                            while (true) {
                                val event = awaitPointerEvent()
                                if (event.type == PointerEventType.Scroll) {
                                    val changes = event.changes
                                    for (change in changes) {
                                        val scrollDelta = change.scrollDelta
                                        val delta = if (scrollDelta.y != 0f) scrollDelta.y else scrollDelta.x
                                        if (delta != 0f) {
                                            bomCategoryCoroutineScope.launch {
                                                bomCategoryScrollState.scrollBy(delta * 45f)
                                            }
                                            change.consume()
                                        }
                                    }
                                }
                            }
                        }
                    },
                horizontalArrangement = Arrangement.spacedBy((if (isPortraitBom) 6 else 4).times(uiScale).dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                bomCategories.forEach { cat ->
                    val isSelected = selectedBomFilter.equals(cat, ignoreCase = true)
                    FilterChip(
                        selected = isSelected,
                        onClick = {
                            selectedBomFilter = cat
                            if (!cat.equals("All", ignoreCase = true)) {
                                expandedCategories[cat] = true
                            }
                            if (isPortraitBom && isBomSearchExpanded) {
                                recipeSearchQuery = ""
                                isBomSearchExpanded = false
                            }
                        },
                        label = {
                            Text(
                                text = if (cat.equals("All", ignoreCase = true)) "All Items" else cat,
                                fontSize = ((if (isPortraitBom) 15f else 13.5f) * uiScale).sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1,
                                softWrap = false
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = Color.White,
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            labelColor = MaterialTheme.colorScheme.onSurface
                        ),
                        shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape
                    )
                }
            }
        }

        BoxWithConstraints(modifier = Modifier.fillMaxSize().weight(1f)) {
            val screenWidthDp = maxWidth.value
            val columns = when {
                screenWidthDp < 600f -> 1
                screenWidthDp < 1000f -> 2
                else -> 3
            }

            if (groupedProducts.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = "No matching products or recipes found.",
                        fontSize = (13 * uiScale).sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy((12 * uiScale).dp)
                ) {
                    items(groupedProducts, key = { it.first }, contentType = { "recipe_category_card" }) { (categoryName, catProducts) ->
                        val isCatExpanded = expandedCategories[categoryName] ?: recipeSearchQuery.isNotBlank()
                        val catRecipeCount = catProducts.sumOf { prod -> recipeBOM.count { it.productId == prod.id } }

                        Card(
                            shape = RoundedCornerShape((24 * uiScale).dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape((24 * uiScale).dp))
                        ) {
                            Column(modifier = Modifier.padding((12 * uiScale).dp)) {
                                // Category Header Row
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { expandedCategories[categoryName] = !isCatExpanded },
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = categoryName,
                                            fontSize = (14 * uiScale).sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Surface(
                                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                                            shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape,
                                            shadowElevation = 0.dp,
                                            tonalElevation = 0.dp
                                        ) {
                                            Text(
                                                text = "${catProducts.size} items • $catRecipeCount ingredients",
                                                fontSize = (10.5 * uiScale).sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                    Icon(
                                        painter = painterResource(id = if (isCatExpanded) R.drawable.hide else R.drawable.expand),
                                        contentDescription = if (isCatExpanded) "Collapse" else "Expand",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size((18 * uiScale).dp)
                                    )
                                }

                                AnimatedVisibility(visible = isCatExpanded) {
                                    Column(
                                        modifier = Modifier.padding(top = (10 * uiScale).dp),
                                        verticalArrangement = Arrangement.spacedBy((10 * uiScale).dp)
                                    ) {
                                        val productGridRows = catProducts.chunked(columns)
                                        productGridRows.forEach { rowProducts ->
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy((8 * uiScale).dp)
                                            ) {
                                                for (prod in rowProducts) {
                                                    val prodIngredients = recipeBOM.filter { bomItem -> bomItem.productId == prod.id }
                                                    Card(
                                                        shape = com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape,
                                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                                                        modifier = Modifier
                                                            .weight(1f)
                                                            .heightIn(min = (130 * uiScale).dp)
                                                            .clip(com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape)
                                                    ) {
                                                        Column(modifier = Modifier.padding((10 * uiScale).dp)) {
                                                            Row(
                                                                modifier = Modifier.fillMaxWidth(),
                                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                                verticalAlignment = Alignment.CenterVertically
                                                            ) {
                                                                Text(
                                                                    text = prod.name,
                                                                    fontWeight = FontWeight.Bold,
                                                                    fontSize = (14 * uiScale).sp,
                                                                    color = MaterialTheme.colorScheme.onSurface,
                                                                    maxLines = 1,
                                                                    overflow = TextOverflow.Ellipsis,
                                                                    modifier = Modifier.weight(1f)
                                                                )
                                                                Row(horizontalArrangement = Arrangement.spacedBy((6 * uiScale).dp), verticalAlignment = Alignment.CenterVertically) {
                                                                    IconButton(
                                                                        onClick = {
                                                                            rawMaterials = dbHelper.getRawMaterials()
                                                                            selectedProductForBOM = prod
                                                                        },
                                                                        modifier = Modifier.size((28 * uiScale).dp)
                                                                    ) {
                                                                        Icon(
                                                                            painter = painterResource(id = R.drawable.add),
                                                                            contentDescription = "Add Ingredient",
                                                                            tint = MaterialTheme.colorScheme.primary,
                                                                            modifier = Modifier.size((16 * uiScale).dp)
                                                                        )
                                                                    }
                                                                    if (prodIngredients.isNotEmpty()) {
                                                                        IconButton(
                                                                            onClick = { pendingDeleteProductRecipe = prod; SoundManager(ctx).vibrateDevice() },
                                                                            modifier = Modifier.size((28 * uiScale).dp)
                                                                        ) {
                                                                            Icon(
                                                                                painter = painterResource(id = R.drawable.delete),
                                                                                contentDescription = "Delete Recipe",
                                                                                tint = PaletteRed,
                                                                                modifier = Modifier.size((16 * uiScale).dp)
                                                                            )
                                                                        }
                                                                    }
                                                                }
                                                            }
                                                            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp), thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant)

                                                            if (prodIngredients.isEmpty()) {
                                                                Text(
                                                                    text = "No recipe ingredients mapped",
                                                                    fontSize = (12.5 * uiScale).sp,
                                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                                )
                                                            } else {
                                                                prodIngredients.forEach { item ->
                                                                    val variantTag = when (item.variantType) {
                                                                        "Hot" -> " [Hot Only]"
                                                                        "Iced" -> " [Iced Only]"
                                                                        else -> ""
                                                                    }
                                                                    Row(
                                                                        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                                                                        horizontalArrangement = Arrangement.SpaceBetween,
                                                                        verticalAlignment = Alignment.CenterVertically
                                                                    ) {
                                                                        Text(
                                                                            text = "• ${item.requiredQty} ${item.unit} ${item.inventoryName}$variantTag",
                                                                            fontSize = (13 * uiScale).sp,
                                                                            fontWeight = FontWeight.Medium,
                                                                            color = MaterialTheme.colorScheme.onSurface,
                                                                            maxLines = 1,
                                                                            overflow = TextOverflow.Ellipsis,
                                                                            modifier = Modifier.weight(1f)
                                                                        )
                                                                        Row(
                                                                            horizontalArrangement = Arrangement.spacedBy((6 * uiScale).dp),
                                                                            verticalAlignment = Alignment.CenterVertically
                                                                        ) {
                                                                            IconButton(
                                                                                onClick = { selectedIngredientForEdit = item },
                                                                                modifier = Modifier.size((26 * uiScale).dp)
                                                                            ) {
                                                                                Icon(
                                                                                    painter = painterResource(id = R.drawable.edit),
                                                                                    contentDescription = "Edit Ingredient",
                                                                                    tint = PaletteAmber,
                                                                                    modifier = Modifier.size((15 * uiScale).dp)
                                                                                )
                                                                            }
                                                                            IconButton(
                                                                                onClick = { pendingRemoveIngredient = item; SoundManager(ctx).vibrateDevice() },
                                                                                modifier = Modifier.size((26 * uiScale).dp)
                                                                            ) {
                                                                                Icon(
                                                                                    painter = painterResource(id = R.drawable.delete),
                                                                                    contentDescription = "Remove Ingredient",
                                                                                    tint = PaletteRed,
                                                                                    modifier = Modifier.size((15 * uiScale).dp)
                                                                                )
                                                                            }
                                                                        }
                                                                    }
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                                repeat(columns - rowProducts.size) {
                                                    Spacer(modifier = Modifier.weight(1f))
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

    pendingDeleteProductRecipe?.let { prod ->
        AlertDialog(
            onDismissRequest = { pendingDeleteProductRecipe = null },
            containerColor = MaterialTheme.colorScheme.surface,
            shape = com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape,
            modifier = Modifier.widthIn(min = (280 * uiScale).dp, max = (400 * uiScale).dp).wrapContentHeight().clip(com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape),
            title = {
                Text("Delete Recipe?", fontSize = (16 * uiScale).sp, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
            },
            text = {
                Text(
                    text = "Are you sure you want to delete all recipe ingredients mapped to '${prod.name}'?",
                    fontSize = (13 * uiScale).sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val deletedProdName = prod.name
                        dbHelper.deleteRecipeBOMForProduct(prod.id)
                        recipeBOM = dbHelper.getRecipeBOM()
                        pendingDeleteProductRecipe = null
                        onRequestRefresh()
                        onShowNotification("Recipe cleared for $deletedProdName!")
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PaletteRed),
                    shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape
                ) {
                    Text("Delete", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteProductRecipe = null }) {
                    Text("Cancel", color = MaterialTheme.colorScheme.onSurface)
                }
            }
        )
    }

    pendingRemoveIngredient?.let { item ->
        AlertDialog(
            onDismissRequest = { pendingRemoveIngredient = null },
            containerColor = MaterialTheme.colorScheme.surface,
            shape = com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape,
            modifier = Modifier.widthIn(min = (280 * uiScale).dp, max = (400 * uiScale).dp).wrapContentHeight().clip(com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape),
            title = {
                Text("Remove Ingredient?", fontSize = (16 * uiScale).sp, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
            },
            text = {
                Text(
                    text = "Are you sure you want to remove '${item.inventoryName}' (${item.requiredQty} ${item.unit}) from this recipe?",
                    fontSize = (13 * uiScale).sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val deletedIng = item.inventoryName
                        dbHelper.deleteRecipeBOM(item.id)
                        recipeBOM = dbHelper.getRecipeBOM()
                        pendingRemoveIngredient = null
                        onRequestRefresh()
                        onShowNotification("Removed '$deletedIng' from recipe!")
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PaletteRed),
                    shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape
                ) {
                    Text("Remove", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingRemoveIngredient = null }) {
                    Text("Cancel", color = MaterialTheme.colorScheme.onSurface)
                }
            }
        )
    }

    selectedProductForBOM?.let { targetProd ->
        var selectedInvId by rememberSaveable { mutableIntStateOf(rawMaterials.firstOrNull()?.id ?: 1) }
        var reqQtyInput by rememberSaveable { mutableStateOf("") }
        var inventoryFilterQuery by rememberSaveable { mutableStateOf("") }
        var selectedVariantType by rememberSaveable { mutableStateOf("All") }

        val filteredMaterials = remember(rawMaterials, inventoryFilterQuery) {
            if (inventoryFilterQuery.isBlank()) {
                rawMaterials
            } else {
                rawMaterials.filter { it.name.contains(inventoryFilterQuery, ignoreCase = true) }
            }
        }

        AlertDialog(
            onDismissRequest = { selectedProductForBOM = null },
            containerColor = MaterialTheme.colorScheme.surface,
            shape = com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape,
            modifier = Modifier.widthIn(min = (280 * uiScale).dp, max = (440 * uiScale).dp).wrapContentHeight().clip(com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape),
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Applies to Drink Variant:", fontSize = (12 * uiScale).sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy((6 * uiScale).dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        listOf(
                            "All / Both" to "All",
                            "Hot Only" to "Hot",
                            "Iced Only" to "Iced"
                        ).forEach { (label, value) ->
                            val isSelected = selectedVariantType == value
                            FilterChip(
                                selected = isSelected,
                                onClick = { selectedVariantType = value },
                                label = {
                                    Text(
                                        text = label,
                                        fontSize = (11 * uiScale).sp,
                                        fontWeight = FontWeight.Bold,
                                        textAlign = TextAlign.Center,
                                        maxLines = 1,
                                        softWrap = false,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = Color.White,
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                    labelColor = MaterialTheme.colorScheme.onSurface
                                ),
                                shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    Text("Select Inventory / Material Item:", fontSize = (12 * uiScale).sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)

                    PosSearchBar(
                        query = inventoryFilterQuery,
                        onQueryChange = { inventoryFilterQuery = it },
                        placeholderText = "Search ingredient...",
                        uiScale = uiScale,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Box(
                        modifier = Modifier
                            .heightIn(max = 220.dp)
                            .fillMaxWidth()
                            .clip(com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape)
                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape)
                    ) {
                        if (filteredMaterials.isEmpty()) {
                            Box(modifier = Modifier.fillMaxSize().padding(12.dp), contentAlignment = Alignment.Center) {
                                Text("No matching inventory items found", fontSize = (11 * uiScale).sp, color = Color.Gray)
                            }
                        } else {
                            LazyColumn(modifier = Modifier.fillMaxSize().padding(4.dp)) {
                                items(filteredMaterials, key = { it.id }, contentType = { "select_material_row" }) { mat ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { selectedInvId = mat.id }
                                            .padding(vertical = 2.dp, horizontal = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        RadioButton(selected = selectedInvId == mat.id, onClick = { selectedInvId = mat.id })
                                        Text("${mat.name} (${mat.stock} ${mat.unit} available)", fontSize = (12 * uiScale).sp, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Medium)
                                    }
                                }
                            }
                        }
                    }

                    OutlinedTextField(
                        value = reqQtyInput,
                        onValueChange = { reqQtyInput = it },
                        label = { Text("Required Quantity per Serving", fontSize = (12 * uiScale).sp) },
                        placeholder = { Text("e.g. 18 or 1", fontSize = (12 * uiScale).sp) },
                        singleLine = true,
                        shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val q = reqQtyInput.toDoubleOrNull() ?: 1.0
                        if (q > 0.0 && selectedInvId > 0) {
                            dbHelper.addRecipeBOM(targetProd.id, selectedInvId, q, selectedVariantType)
                            recipeBOM = dbHelper.getRecipeBOM()
                            selectedProductForBOM = null
                            onRequestRefresh()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape
                ) { Text("Add to Recipe", color = Color.White, fontWeight = FontWeight.Bold) }
            },
            dismissButton = { TextButton(onClick = { selectedProductForBOM = null }) { Text("Cancel", color = MaterialTheme.colorScheme.onSurface) } }
        )
    }

    selectedIngredientForEdit?.let { bomItem ->
        var reqQtyInput by rememberSaveable { mutableStateOf(bomItem.requiredQty.toString()) }
        var editVariantType by rememberSaveable { mutableStateOf(bomItem.variantType) }
        var editUnitInput by rememberSaveable { mutableStateOf(bomItem.unit) }
        var editUnitDropdownExpanded by rememberSaveable { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { selectedIngredientForEdit = null },
            containerColor = MaterialTheme.colorScheme.surface,
            shape = com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape,
            modifier = Modifier.widthIn(min = (280 * uiScale).dp, max = (420 * uiScale).dp).wrapContentHeight().clip(com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape),
            title = { Text("Edit ${bomItem.inventoryName} Ingredient", fontSize = (15 * uiScale).sp, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Product: ${bomItem.productName}", fontSize = (13 * uiScale).sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)

                    Text("Applies to Drink Variant:", fontSize = (12 * uiScale).sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy((6 * uiScale).dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        listOf(
                            "All / Both" to "All",
                            "Hot Only" to "Hot",
                            "Iced Only" to "Iced"
                        ).forEach { (label, value) ->
                            val isSelected = editVariantType == value
                            FilterChip(
                                selected = isSelected,
                                onClick = { editVariantType = value },
                                label = {
                                    Text(
                                        text = label,
                                        fontSize = (11 * uiScale).sp,
                                        fontWeight = FontWeight.Bold,
                                        textAlign = TextAlign.Center,
                                        maxLines = 1,
                                        softWrap = false,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = Color.White,
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                    labelColor = MaterialTheme.colorScheme.onSurface
                                ),
                                shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    OutlinedTextField(
                        value = reqQtyInput,
                        onValueChange = { reqQtyInput = it },
                        label = { Text("Required Quantity", fontSize = (13 * uiScale).sp) },
                        singleLine = true,
                        shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape,
                        textStyle = TextStyle(fontSize = (14.5 * uiScale).sp, color = MaterialTheme.colorScheme.onSurface),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )

                    ExposedDropdownMenuBox(
                        expanded = editUnitDropdownExpanded,
                        onExpandedChange = { editUnitDropdownExpanded = !editUnitDropdownExpanded },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            value = editUnitInput,
                            onValueChange = { editUnitInput = it },
                            label = { Text("Unit of Measurement", fontSize = (13 * uiScale).sp) },
                            singleLine = true,
                            shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape,
                            textStyle = TextStyle(fontSize = (14.5 * uiScale).sp, color = MaterialTheme.colorScheme.onSurface),
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = editUnitDropdownExpanded) },
                            modifier = Modifier
                                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryEditable, enabled = true)
                                .fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = editUnitDropdownExpanded,
                            onDismissRequest = { editUnitDropdownExpanded = false }
                        ) {
                            unitOptions.forEach { u ->
                                DropdownMenuItem(
                                    text = { Text(u, fontSize = (13 * uiScale).sp, color = MaterialTheme.colorScheme.onSurface) },
                                    onClick = {
                                        editUnitInput = u
                                        editUnitDropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val newQty = reqQtyInput.toDoubleOrNull() ?: bomItem.requiredQty
                        val newUnit = editUnitInput.trim()
                        if (newQty > 0.0) {
                            dbHelper.updateRecipeBOM(bomItem.id, newQty, editVariantType)
                            if (newUnit.isNotBlank()) {
                                dbHelper.updateRawMaterialUnit(bomItem.inventoryId, newUnit)
                            }
                            recipeBOM = dbHelper.getRecipeBOM()
                            rawMaterials = dbHelper.getRawMaterials()
                            selectedIngredientForEdit = null
                            onRequestRefresh()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PaletteAmber),
                    shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape
                ) {
                    Text("Save", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = { TextButton(onClick = { selectedIngredientForEdit = null }) { Text("Cancel", color = MaterialTheme.colorScheme.onSurface) } }
        )
    }

    importSummaryDialogResult?.let { result ->
        AlertDialog(
            onDismissRequest = { importSummaryDialogResult = null },
            containerColor = MaterialTheme.colorScheme.surface,
            shape = com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape,
            modifier = Modifier.widthIn(min = (280 * uiScale).dp, max = (450 * uiScale).dp).wrapContentHeight().clip(com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape),
            title = {
                Text("Recipe Excel Import Results", fontSize = (16 * uiScale).sp, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Imported: ${result.importedCount} new | Updated: ${result.updatedCount} | Skipped: ${result.skippedCount}",
                        fontSize = (13 * uiScale).sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    if (result.errorMessages.isNotEmpty()) {
                        Text(
                            text = "Notes / Unmatched Items:",
                            fontSize = (12 * uiScale).sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.surfaceVariant, com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape)
                                .padding(8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            result.errorMessages.forEach { err ->
                                Text(
                                    text = "• $err",
                                    fontSize = (11 * uiScale).sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { importSummaryDialogResult = null },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape
                ) {
                    Text("OK", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}
}

// 7. CHECKOUT TAB
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PosCheckoutTab(
    productList: List<Product>,
    cartItems: MutableList<CartItem>,
    uiScale: Float,
    @Suppress("UNUSED_PARAMETER") selectedAccent: PosAccentOption = PosAccentOption.CLASSIC_DARK,
    selectedMode: PosModeOption = PosModeOption.LIGHT,
    enablePastelTileAccents: Boolean = true,
    searchQuery: String = "",
    onSearchQueryChange: (String) -> Unit = {},
    onAddToCart: (Product) -> Unit,
    onClearCart: () -> Unit,
    onSaveTabClick: () -> Unit,
    onPayClick: () -> Unit
) {
    var localSearchQuery by rememberSaveable { mutableStateOf("") }
    val effectiveSearchQuery = searchQuery.ifEmpty { localSearchQuery }
    var selectedCategoryShortcut by rememberSaveable { mutableStateOf("All") }

    val categoriesList = remember(productList) {
        val cats = productList.map { it.category }.distinct()
        listOf("All") + cats
    }

    val filteredProducts = remember(productList, effectiveSearchQuery, selectedCategoryShortcut) {
        productList.filter { product ->
            val matchesSearch = effectiveSearchQuery.isBlank() ||
                    product.name.contains(effectiveSearchQuery, ignoreCase = true) ||
                    product.category.contains(effectiveSearchQuery, ignoreCase = true)

            val matchesCategory = selectedCategoryShortcut == "All" ||
                    product.category.equals(selectedCategoryShortcut, ignoreCase = true)

            matchesSearch && matchesCategory
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .padding((8 * uiScale).dp)
    ) {
        val context = LocalContext.current
        val screenWidthDp = maxWidth.value
        val isPortrait = screenWidthDp < 800f
        val menuPaneWidthDp = if (isPortrait) screenWidthDp else (screenWidthDp * 0.60f)

        val categoryColumns = when {
            menuPaneWidthDp < 320f -> 1
            menuPaneWidthDp < 720f -> 2
            menuPaneWidthDp < 1050f -> 3
            else -> 4
        }

        if (isPortrait) {
            val coroutineScope = rememberCoroutineScope()
            val sheetState = rememberStandardBottomSheetState(
                initialValue = SheetValue.PartiallyExpanded,
                skipHiddenState = true
            )
            val scaffoldState = rememberBottomSheetScaffoldState(
                bottomSheetState = sheetState
            )
            @Suppress("DEPRECATION", "UseOfNonStandardWindowInfo")
            val screenHeight = LocalConfiguration.current.screenHeightDp.dp
            val peekHeight = screenHeight * 0.33f
            val expandedHeight = screenHeight * 0.66f

            BottomSheetScaffold(
                scaffoldState = scaffoldState,
                sheetPeekHeight = peekHeight,
                sheetSwipeEnabled = true,
                sheetShape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                sheetContainerColor = MaterialTheme.colorScheme.surface,
                sheetContentColor = MaterialTheme.colorScheme.onSurface,
                sheetTonalElevation = 0.dp,
                sheetShadowElevation = 0.dp,
                sheetDragHandle = null,
                sheetContent = {
                    val totalQty = cartItems.sumOf { it.qty }
                    val grandTotal = cartItems.sumOf { it.subtotal }
                    val isExpanded = sheetState.currentValue == SheetValue.Expanded || sheetState.targetValue == SheetValue.Expanded
                    val currentSheetHeight = if (isExpanded) expandedHeight else peekHeight

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(currentSheetHeight)
                            .background(MaterialTheme.colorScheme.surface)
                            .padding(horizontal = (16 * uiScale).dp, vertical = (8 * uiScale).dp)
                    ) {
                        // 1. FIXED HEADER: Drag handle, title, item count badge, chevron
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .pointerInput(Unit) {
                                    detectVerticalDragGestures(
                                        onVerticalDrag = { change, dragAmount ->
                                            change.consume()
                                            coroutineScope.launch {
                                                if (dragAmount < -10f) {
                                                    sheetState.expand()
                                                } else if (dragAmount > 10f) {
                                                    sheetState.partialExpand()
                                                }
                                            }
                                        }
                                    )
                                }
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        coroutineScope.launch {
                                            if (sheetState.currentValue == SheetValue.Expanded) {
                                                sheetState.partialExpand()
                                            } else {
                                                sheetState.expand()
                                            }
                                        }
                                    }
                                    .padding(vertical = (6 * uiScale).dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .width((36 * uiScale).dp)
                                        .height((4 * uiScale).dp)
                                        .background(
                                            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.8f),
                                            RoundedCornerShape(2.dp)
                                        )
                                )
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        coroutineScope.launch {
                                            if (sheetState.currentValue == SheetValue.Expanded) {
                                                sheetState.partialExpand()
                                            } else {
                                                sheetState.expand()
                                            }
                                        }
                                    }
                                    .padding(horizontal = (6 * uiScale).dp, vertical = (4 * uiScale).dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Current Order",
                                    fontSize = (16 * uiScale).sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(start = (6 * uiScale).dp, top = (2 * uiScale).dp)
                                )
                                Surface(
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape
                                ) {
                                    Text(
                                        text = "$totalQty ${if (totalQty == 1) "item" else "items"}",
                                        fontSize = (11.5 * uiScale).sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.padding(horizontal = (8 * uiScale).dp, vertical = (2 * uiScale).dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height((4 * uiScale).dp))

                        // 2. SCROLLABLE ITEM LIST: Takes up available middle space using weight(1f)
                        LazyColumn(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy((6 * uiScale).dp)
                        ) {
                            item {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape)
                                        .background(MaterialTheme.colorScheme.surfaceVariant, com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape)
                                        .padding(horizontal = (12 * uiScale).dp, vertical = (8 * uiScale).dp),
                                    horizontalArrangement = Arrangement.spacedBy((8 * uiScale).dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Item", modifier = Modifier.weight(2.0f), fontWeight = FontWeight.Bold, fontSize = (12 * uiScale).sp, color = MaterialTheme.colorScheme.onSurface)
                                    Text("Quantity", modifier = Modifier.weight(1.4f), fontWeight = FontWeight.Bold, fontSize = (12 * uiScale).sp, color = MaterialTheme.colorScheme.onSurface, textAlign = TextAlign.Center)
                                    Text("Subtotal", modifier = Modifier.weight(1.1f), fontWeight = FontWeight.Bold, fontSize = (12 * uiScale).sp, color = MaterialTheme.colorScheme.onSurface, textAlign = TextAlign.End)
                                }
                            }

                            items(cartItems, key = { "${it.id}_${it.variant}" }, contentType = { "cart_item_row" }) { item ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = (12 * uiScale).dp, vertical = (6 * uiScale).dp),
                                    horizontalArrangement = Arrangement.spacedBy((8 * uiScale).dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(2.0f)) {
                                        Text("${item.name} (${item.variant})", fontSize = (12 * uiScale).sp, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text("₱${item.price.toInt()}", fontSize = (10 * uiScale).sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Row(
                                        modifier = Modifier.weight(1.4f),
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Button(
                                            onClick = {
                                                SoundManager(context).vibrateDevice(isTouch = true)
                                                val idx = cartItems.indexOf(item)
                                                if (idx >= 0) {
                                                    if (item.qty > 1) {
                                                        cartItems[idx] = item.copy(qty = item.qty - 1)
                                                    } else {
                                                        cartItems.removeAt(idx)
                                                    }
                                                }
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = PaletteRed),
                                            contentPadding = PaddingValues(0.dp),
                                            modifier = Modifier.size((28 * uiScale).dp),
                                            shape = CircleShape
                                        ) { Text("-", fontSize = (14 * uiScale).sp, color = Color.White, fontWeight = FontWeight.Bold) }

                                        Text("${item.qty}", modifier = Modifier.padding(horizontal = 8.dp), fontSize = (12 * uiScale).sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)

                                        Button(
                                            onClick = {
                                                SoundManager(context).vibrateDevice(isTouch = true)
                                                val idx = cartItems.indexOf(item)
                                                if (idx >= 0) {
                                                    cartItems[idx] = item.copy(qty = item.qty + 1)
                                                }
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                            contentPadding = PaddingValues(0.dp),
                                            modifier = Modifier.size((28 * uiScale).dp),
                                            shape = CircleShape
                                        ) { Text("+", fontSize = (14 * uiScale).sp, color = Color.White, fontWeight = FontWeight.Bold) }
                                    }
                                    Text("₱${item.subtotal.toInt()}", modifier = Modifier.weight(1.1f), fontSize = (12 * uiScale).sp, color = MaterialTheme.colorScheme.onSurface, textAlign = TextAlign.End, fontWeight = FontWeight.Bold)
                                }
                                HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                            }
                        }

                        Spacer(modifier = Modifier.height((8 * uiScale).dp))

                        // 3. PINNED STICKY FOOTER: Total amount + Clear, Save, Charge buttons
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.surface)
                                .padding(vertical = (4 * uiScale).dp)
                        ) {
                            Text(
                                text = "Total: ₱${String.format(Locale.US, "%.2f", grandTotal)}",
                                fontSize = (20 * uiScale).sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.align(Alignment.End)
                            )

                            Spacer(modifier = Modifier.height((6 * uiScale).dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy((6 * uiScale).dp)
                            ) {
                                Button(
                                    onClick = onClearCart,
                                    colors = ButtonDefaults.buttonColors(containerColor = PaletteRed),
                                    shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height((48 * uiScale).dp),
                                    contentPadding = PaddingValues((4 * uiScale).dp)
                                ) {
                                    Text("Clear", fontSize = (13 * uiScale).sp, fontWeight = FontWeight.Bold, color = Color.White)
                                }
                                Button(
                                    onClick = onSaveTabClick,
                                    colors = ButtonDefaults.buttonColors(containerColor = PaletteAmber),
                                    shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height((48 * uiScale).dp),
                                    contentPadding = PaddingValues((4 * uiScale).dp)
                                ) {
                                    Text("Save", fontSize = (13 * uiScale).sp, fontWeight = FontWeight.Bold, color = Color.White)
                                }
                                Button(
                                    onClick = onPayClick,
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                    shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height((48 * uiScale).dp),
                                    contentPadding = PaddingValues((4 * uiScale).dp)
                                ) {
                                    Text("Charge", fontSize = (13 * uiScale).sp, fontWeight = FontWeight.Bold, color = Color.White)
                                }
                            }
                        }
                    }
                },
                containerColor = Color.Transparent
            ) { innerPadding ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    val categoryScrollState1 = rememberScrollState()
                    val categoryCoroutineScope1 = rememberCoroutineScope()
                    var isSearchExpanded by remember { mutableStateOf(false) }

                    LaunchedEffect(categoryScrollState1.isScrollInProgress) {
                        if (categoryScrollState1.isScrollInProgress && isSearchExpanded) {
                            localSearchQuery = ""
                            onSearchQueryChange("")
                            isSearchExpanded = false
                        }
                    }

                    // Category Shortcut Chips Row with Expandable Compact Search Icon Button
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = (6 * uiScale).dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Compact Search Icon Button (Circle/Oblong when idle, expands on click/query)
                        Box(
                            modifier = Modifier
                                .height((36 * uiScale).dp)
                                .animateContentSize()
                        ) {
                            if (!isSearchExpanded && effectiveSearchQuery.isEmpty()) {
                                Surface(
                                    onClick = { isSearchExpanded = true },
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                                    shadowElevation = 1.dp,
                                    modifier = Modifier.size((36 * uiScale).dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            painter = painterResource(id = R.drawable.sharp_search_24),
                                            contentDescription = "Search",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size((18 * uiScale).dp)
                                        )
                                    }
                                }
                            } else {
                                val focusRequester = remember { FocusRequester() }
                                LaunchedEffect(Unit) {
                                    focusRequester.requestFocus()
                                }
                                PosSearchBar(
                                    query = effectiveSearchQuery,
                                    onQueryChange = {
                                        localSearchQuery = it
                                        onSearchQueryChange(it)
                                        if (it.isEmpty()) {
                                            isSearchExpanded = false
                                        }
                                    },
                                    onClose = {
                                        localSearchQuery = ""
                                        onSearchQueryChange("")
                                        isSearchExpanded = false
                                    },
                                    placeholderText = "Search...",
                                    uiScale = uiScale,
                                    fontSize = (12 * uiScale).sp,
                                    modifier = Modifier
                                        .width((160 * uiScale).dp)
                                        .focusRequester(focusRequester)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width((8 * uiScale).dp))

                        // Scrollable Horizontal Category Chips Row
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .horizontalScroll(categoryScrollState1)
                                .pointerInput(Unit) {
                                    awaitPointerEventScope {
                                        while (true) {
                                            val event = awaitPointerEvent()
                                            if (event.type == PointerEventType.Scroll) {
                                                val changes = event.changes
                                                for (change in changes) {
                                                    val scrollDelta = change.scrollDelta
                                                    val delta = if (scrollDelta.y != 0f) scrollDelta.y else scrollDelta.x
                                                    if (delta != 0f) {
                                                        categoryCoroutineScope1.launch {
                                                            categoryScrollState1.scrollBy(delta * 45f)
                                                        }
                                                        change.consume()
                                                    }
                                                }
                                            }
                                        }
                                    }
                                },
                            horizontalArrangement = Arrangement.spacedBy((6 * uiScale).dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                        categoriesList.forEach { catName ->
                            val isSelected = selectedCategoryShortcut == catName
                            FilterChip(
                                selected = isSelected,
                                onClick = {
                                    selectedCategoryShortcut = catName
                                    if (isSearchExpanded) {
                                        localSearchQuery = ""
                                        onSearchQueryChange("")
                                        isSearchExpanded = false
                                    }
                                },
                                label = {
                                    Text(
                                        text = if (catName == "All") "All Items" else catName,
                                        fontSize = (15 * uiScale).sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = Color.White,
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                    labelColor = MaterialTheme.colorScheme.onSurface
                                ),
                                shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape
                            )
                        }
                    }
                    }

                    val groupedMenu = remember(filteredProducts) { filteredProducts.groupBy { it.category }.toList() }

                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        verticalArrangement = Arrangement.spacedBy((6 * uiScale).dp)
                    ) {
                        items(groupedMenu, key = { it.first }, contentType = { "menu_category_group" }) { (categoryName, items) ->
                            val isDark = when (selectedMode) {
                                PosModeOption.DARK -> true
                                PosModeOption.LIGHT -> false
                                PosModeOption.SYSTEM -> isSystemInDarkTheme()
                            }

                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                                shape = com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape,
                                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape)
                            ) {
                                Column(modifier = Modifier.padding((8 * uiScale).dp)) {
                                    Text(
                                        text = categoryName,
                                        fontSize = (14 * uiScale).sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.padding(start = (8 * uiScale).dp, top = (4 * uiScale).dp, bottom = (4 * uiScale).dp)
                                    )
                                    Spacer(modifier = Modifier.height((6 * uiScale).dp))

                                    val rows = items.chunked(categoryColumns)
                                    for (row in rows) {
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy((4 * uiScale).dp),
                                            modifier = Modifier.fillMaxWidth().padding(bottom = (4 * uiScale).dp)
                                        ) {
                                            for (product in row) {
                                                val tileShape = RoundedCornerShape(16.dp)
                                                val currentPrimaryAccent = MaterialTheme.colorScheme.primary
                                                val tileBgColor = if (enablePastelTileAccents) {
                                                    getCategoryTilePastelColor(categoryName, currentPrimaryAccent, isDark)
                                                } else {
                                                    if (isDark) Color(0xFF2A343A) else Color.White
                                                }
                                                Box(
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .height((92 * uiScale).dp)
                                                        .clip(tileShape)
                                                        .background(
                                                            tileBgColor,
                                                            tileShape
                                                        )
                                                        .border(
                                                            1.dp,
                                                            MaterialTheme.colorScheme.outlineVariant,
                                                            tileShape
                                                        )
                                                        .clickable {
                                                            onAddToCart(product)
                                                        }
                                                        .padding((4 * uiScale).dp),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Column(
                                                        horizontalAlignment = Alignment.CenterHorizontally,
                                                        verticalArrangement = Arrangement.Center,
                                                        modifier = Modifier.fillMaxSize()
                                                    ) {
                                                        Text(
                                                            text = product.name,
                                                            fontWeight = FontWeight.Medium,
                                                            fontSize = (15 * uiScale).sp,
                                                            maxLines = 2,
                                                            overflow = TextOverflow.Ellipsis,
                                                            textAlign = TextAlign.Center,
                                                            lineHeight = (16 * uiScale).sp,
                                                            color = if (isDark) Color.White else MaterialTheme.colorScheme.onSurface
                                                        )
                                                        Spacer(modifier = Modifier.height((2 * uiScale).dp))
                                                        val priceText = if (product.hotPrice > 0 && product.icedPrice > 0) {
                                                            "H:₱${product.hotPrice.toInt()} | I:₱${product.icedPrice.toInt()}"
                                                        } else {
                                                            "₱${(if (product.hotPrice > 0) product.hotPrice else product.icedPrice).toInt()}"
                                                        }
                                                        Text(
                                                            text = priceText,
                                                            fontSize = (11.5 * uiScale).sp,
                                                            color = if (isDark) Color(0xFFD0DCDD) else MaterialTheme.colorScheme.onSurfaceVariant,
                                                            fontWeight = FontWeight.Normal,
                                                            maxLines = 1
                                                        )
                                                    }
                                                }
                                            }
                                            repeat(categoryColumns - row.size) { Spacer(modifier = Modifier.weight(1f)) }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else {
            Row(modifier = Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy((6 * uiScale).dp)) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                    modifier = Modifier
                        .weight(0.60f)
                        .fillMaxHeight()
                        .clip(com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding((10 * uiScale).dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = (6 * uiScale).dp, vertical = (4 * uiScale).dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Menu Categories",
                                fontSize = (14.5 * uiScale).sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Spacer(modifier = Modifier.height((6 * uiScale).dp))

                        // Category Pills Left Sidebar + Product Grid Layout
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            horizontalArrangement = Arrangement.spacedBy((8 * uiScale).dp)
                        ) {
                            val categoryScrollState2 = rememberScrollState()

                            // Left Vertical Category Sidebar
                            Column(
                                modifier = Modifier
                                    .width((160 * uiScale).dp)
                                    .fillMaxHeight()
                            ) {
                                PosSearchBar(
                                    query = effectiveSearchQuery,
                                    onQueryChange = {
                                        localSearchQuery = it
                                        onSearchQueryChange(it)
                                    },
                                    placeholderText = "Search...",
                                    uiScale = uiScale,
                                    modifier = Modifier.fillMaxWidth()
                                )

                                Spacer(modifier = Modifier.height((8 * uiScale).dp))

                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .weight(1f)
                                        .verticalScroll(categoryScrollState2)
                                        .padding(end = (2 * uiScale).dp),
                                    verticalArrangement = Arrangement.spacedBy((7 * uiScale).dp)
                                ) {
                                    categoriesList.forEach { catName ->
                                    val isSelected = selectedCategoryShortcut == catName
                                    val pillShape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape
                                    val pillBg = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
                                    val pillBorderColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant

                                    Box(
                                        contentAlignment = Alignment.CenterStart,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height((34 * uiScale).dp)
                                            .clip(pillShape)
                                            .background(pillBg, pillShape)
                                            .border(1.dp, pillBorderColor, pillShape)
                                            .clickable { selectedCategoryShortcut = catName }
                                            .padding(horizontal = (12 * uiScale).dp)
                                    ) {
                                        Text(
                                            text = if (catName == "All") "All Items" else catName,
                                            fontSize = (12.5 * uiScale).sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }

                        // Vertical Divider
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .width(1.dp)
                                    .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                            )

                            // Right Product Grid Area
                            val groupedMenu = remember(filteredProducts) { filteredProducts.groupBy { it.category }.toList() }

                            LazyColumn(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight(),
                                verticalArrangement = Arrangement.spacedBy((6 * uiScale).dp)
                            ) {
                                items(groupedMenu, key = { it.first }, contentType = { "menu_category_group" }) { (categoryName, items) ->
                                    val isDark = when (selectedMode) {
                                        PosModeOption.DARK -> true
                                        PosModeOption.LIGHT -> false
                                        PosModeOption.SYSTEM -> isSystemInDarkTheme()
                                    }

                                    Card(
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                                        shape = com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape,
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape)
                                    ) {
                                        Column(modifier = Modifier.padding((8 * uiScale).dp)) {
                                            Text(
                                                text = categoryName,
                                                fontSize = (14 * uiScale).sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                modifier = Modifier.padding(start = (8 * uiScale).dp, top = (4 * uiScale).dp, bottom = (4 * uiScale).dp)
                                            )
                                            Spacer(modifier = Modifier.height((4 * uiScale).dp))

                                            val rows = items.chunked(categoryColumns)
                                            for (row in rows) {
                                                Row(
                                                    horizontalArrangement = Arrangement.spacedBy((4 * uiScale).dp),
                                                    modifier = Modifier.fillMaxWidth().padding(bottom = (4 * uiScale).dp)
                                                ) {
                                                    for (product in row) {
                                                        val tileShape = RoundedCornerShape(14.dp)
                                                        val currentPrimaryAccent = MaterialTheme.colorScheme.primary
                                                        val tileBgColor = if (enablePastelTileAccents) {
                                                            getCategoryTilePastelColor(categoryName, currentPrimaryAccent, isDark)
                                                        } else {
                                                            if (isDark) Color(0xFF2A343A) else Color.White
                                                        }
                                                        Box(
                                                            modifier = Modifier
                                                                .weight(1f)
                                                                .height((82 * uiScale).dp)
                                                                .clip(tileShape)
                                                                .background(
                                                                    tileBgColor,
                                                                    tileShape
                                                                )
                                                                .border(
                                                                    1.dp,
                                                                    MaterialTheme.colorScheme.outlineVariant,
                                                                    tileShape
                                                                )
                                                                .clickable { onAddToCart(product) }
                                                                .padding((4 * uiScale).dp),
                                                            contentAlignment = Alignment.Center
                                                        ) {
                                                            Column(
                                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                                verticalArrangement = Arrangement.Center,
                                                                modifier = Modifier.fillMaxSize()
                                                            ) {
                                                                Text(
                                                                    text = product.name,
                                                                    fontWeight = FontWeight.Medium,
                                                                    fontSize = (13.5 * uiScale).sp,
                                                                    maxLines = 2,
                                                                    overflow = TextOverflow.Ellipsis,
                                                                    textAlign = TextAlign.Center,
                                                                    lineHeight = (15 * uiScale).sp,
                                                                    color = if (isDark) Color.White else MaterialTheme.colorScheme.onSurface
                                                                )
                                                                Spacer(modifier = Modifier.height((2 * uiScale).dp))
                                                                if (product.hotPrice > 0 && product.icedPrice > 0) {
                                                                    Text(
                                                                        text = "H:₱${product.hotPrice.toInt()} | I:₱${product.icedPrice.toInt()}",
                                                                        fontSize = (11 * uiScale).sp,
                                                                        color = if (isDark) Color(0xFFD0DCDD) else MaterialTheme.colorScheme.onSurfaceVariant,
                                                                        fontWeight = FontWeight.Normal,
                                                                        maxLines = 1
                                                                    )
                                                                } else {
                                                                    val singlePrice = if (product.hotPrice > 0) product.hotPrice else product.icedPrice
                                                                    Text(
                                                                        text = "₱${singlePrice.toInt()}",
                                                                        fontSize = (11.5 * uiScale).sp,
                                                                        color = if (isDark) Color(0xFFD0DCDD) else MaterialTheme.colorScheme.onSurfaceVariant,
                                                                        fontWeight = FontWeight.Normal,
                                                                        maxLines = 1
                                                                    )
                                                                }
                                                            }
                                                        }
                                                    }
                                                    repeat(categoryColumns - row.size) { Spacer(modifier = Modifier.weight(1f)) }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                    modifier = Modifier
                        .weight(0.40f)
                        .fillMaxHeight()
                        .clip(com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding((10 * uiScale).dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Current Order",
                                fontSize = (15.5 * uiScale).sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(start = (6 * uiScale).dp, top = (4 * uiScale).dp, bottom = (4 * uiScale).dp)
                            )
                            Spacer(modifier = Modifier.height((4 * uiScale).dp))

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape)
                                    .background(MaterialTheme.colorScheme.surfaceVariant, com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape)
                                    .padding(horizontal = (12 * uiScale).dp, vertical = (6 * uiScale).dp),
                                horizontalArrangement = Arrangement.spacedBy((8 * uiScale).dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Item", modifier = Modifier.weight(1.8f), fontWeight = FontWeight.Bold, fontSize = (11.5 * uiScale).sp, color = MaterialTheme.colorScheme.onSurface)
                                Text("Quantity", modifier = Modifier.weight(1.3f), fontWeight = FontWeight.Bold, fontSize = (11.5 * uiScale).sp, color = MaterialTheme.colorScheme.onSurface, textAlign = TextAlign.Center)
                                Text("Subtotal", modifier = Modifier.weight(1.0f), fontWeight = FontWeight.Bold, fontSize = (11.5 * uiScale).sp, color = MaterialTheme.colorScheme.onSurface, textAlign = TextAlign.End)
                            }

                            Box(modifier = Modifier.fillMaxWidth().weight(1f).padding(vertical = (2 * uiScale).dp)) {
                                LazyColumn(modifier = Modifier.fillMaxSize()) {
                                    items(cartItems, key = { "${it.id}_${it.variant}" }, contentType = { "checkout_cart_item" }) { item ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = (12 * uiScale).dp, vertical = (6 * uiScale).dp),
                                            horizontalArrangement = Arrangement.spacedBy((8 * uiScale).dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1.8f)) {
                                                Text("${item.name} (${item.variant})", fontSize = (11.5 * uiScale).sp, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                Text("₱${item.price.toInt()}", fontSize = (9.5 * uiScale).sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            }
                                            Row(
                                                modifier = Modifier.weight(1.3f),
                                                horizontalArrangement = Arrangement.Center,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Button(
                                                    onClick = {
                                                        val idx = cartItems.indexOf(item)
                                                        if (idx >= 0) {
                                                            if (item.qty > 1) {
                                                                cartItems[idx] = item.copy(qty = item.qty - 1)
                                                            } else {
                                                                cartItems.removeAt(idx)
                                                            }
                                                        }
                                                    },
                                                    colors = ButtonDefaults.buttonColors(containerColor = PaletteRed),
                                                    contentPadding = PaddingValues(0.dp),
                                                    modifier = Modifier.size((26 * uiScale).dp),
                                                    shape = CircleShape
                                                ) { Text("-", fontSize = (13 * uiScale).sp, color = Color.White, fontWeight = FontWeight.Bold) }

                                                Text("${item.qty}", modifier = Modifier.padding(horizontal = 4.dp), fontSize = (11.5 * uiScale).sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)

                                                Button(
                                                    onClick = {
                                                        val idx = cartItems.indexOf(item)
                                                        if (idx >= 0) {
                                                            cartItems[idx] = item.copy(qty = item.qty + 1)
                                                        }
                                                    },
                                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                                    contentPadding = PaddingValues(0.dp),
                                                    modifier = Modifier.size((26 * uiScale).dp),
                                                    shape = CircleShape
                                                ) { Text("+", fontSize = (13 * uiScale).sp, color = Color.White, fontWeight = FontWeight.Bold) }
                                            }
                                            Text("₱${item.subtotal.toInt()}", modifier = Modifier.weight(1.0f), fontSize = (11.5 * uiScale).sp, color = MaterialTheme.colorScheme.onSurface, textAlign = TextAlign.End, fontWeight = FontWeight.Bold)
                                        }
                                        HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                                    }
                                }
                            }
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = (4 * uiScale).dp, bottom = (2 * uiScale).dp)
                        ) {
                            val grandTotal = cartItems.sumOf { item -> item.subtotal }
                            Text(
                                text = "Total: ₱${String.format(Locale.US, "%.2f", grandTotal)}",
                                fontSize = (20 * uiScale).sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.align(Alignment.End)
                            )

                            Spacer(modifier = Modifier.height((4 * uiScale).dp))

                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy((4 * uiScale).dp)) {
                                Button(
                                    onClick = onClearCart,
                                    colors = ButtonDefaults.buttonColors(containerColor = PaletteRed),
                                    shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height((42 * uiScale).dp),
                                    contentPadding = PaddingValues((4 * uiScale).dp)
                                ) {
                                    Text("Clear", fontSize = (12 * uiScale).sp, fontWeight = FontWeight.Bold, color = Color.White)
                                }
                                Button(
                                    onClick = onSaveTabClick,
                                    colors = ButtonDefaults.buttonColors(containerColor = PaletteAmber),
                                    shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height((42 * uiScale).dp),
                                    contentPadding = PaddingValues((4 * uiScale).dp)
                                ) {
                                    Text("Save", fontSize = (12 * uiScale).sp, fontWeight = FontWeight.Bold, color = Color.White)
                                }
                                Button(
                                    onClick = onPayClick,
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                    shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height((42 * uiScale).dp),
                                    contentPadding = PaddingValues((4 * uiScale).dp)
                                ) {
                                    Text("Charge", fontSize = (12 * uiScale).sp, fontWeight = FontWeight.Bold, color = Color.White)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

data class PendingOrderItemDetail(
    val qty: Int,
    val name: String,
    val variant: String,
    val subtotal: Double? = null
)

fun parsePendingOrderItems(order: PendingOrder, productList: List<Product>): List<PendingOrderItemDetail> {
    val items = mutableListOf<PendingOrderItemDetail>()

    if (order.rawCart.isNotBlank()) {
        val parts = order.rawCart.split(",")
        var parseSuccess = true
        for (part in parts) {
            val sub = part.split(":")
            if (sub.size >= 2) {
                val pId = sub[0].toIntOrNull()
                val qty = sub[1].toIntOrNull() ?: 1
                val variant = if (sub.size >= 3) sub[2] else ""
                if (pId != null) {
                    val prod = productList.find { it.id == pId }
                    if (prod != null) {
                        val price = if (variant.equals("Hot", ignoreCase = true)) prod.hotPrice else prod.icedPrice
                        items.add(PendingOrderItemDetail(qty = qty, name = prod.name, variant = variant, subtotal = price * qty))
                    } else {
                        parseSuccess = false
                        break
                    }
                } else {
                    parseSuccess = false
                    break
                }
            }
        }
        if (parseSuccess && items.isNotEmpty()) {
            return items
        }
    }

    items.clear()
    if (order.cartData.isNotBlank()) {
        val rawItems = order.cartData.split(", ")
        val regex = Regex("""^(.*?)(?:\s*\((.*?)\))?\s*x(\d+)$""", RegexOption.IGNORE_CASE)
        for (raw in rawItems) {
            val match = regex.find(raw.trim())
            if (match != null) {
                val name = match.groupValues[1].trim()
                val variant = match.groupValues[2].trim()
                val qty = match.groupValues[3].toIntOrNull() ?: 1
                items.add(PendingOrderItemDetail(qty = qty, name = name, variant = variant))
            } else {
                items.add(PendingOrderItemDetail(qty = 1, name = raw.trim(), variant = ""))
            }
        }
    }

    return items
}

fun parseHistoryOrderItems(summary: String): List<PendingOrderItemDetail> {
    if (summary.isBlank()) return emptyList()
    val items = mutableListOf<PendingOrderItemDetail>()
    val rawItems = summary.split(", ")
    val regex = Regex("""^(.*?)(?:\s*\((.*?)\))?\s*x(\d+)$""", RegexOption.IGNORE_CASE)

    for (raw in rawItems) {
        val match = regex.find(raw.trim())
        if (match != null) {
            val name = match.groupValues[1].trim()
            val variant = match.groupValues[2].trim()
            val qty = match.groupValues[3].toIntOrNull() ?: 1
            items.add(PendingOrderItemDetail(qty = qty, name = name, variant = variant))
        } else {
            items.add(PendingOrderItemDetail(qty = 1, name = raw.trim(), variant = ""))
        }
    }
    return items
}

fun formatOrderTimeAndElapsed(timestampStr: String, now: Long = System.currentTimeMillis()): Pair<String, String> {
    if (timestampStr.isBlank()) return Pair("", "")

    // Direct Epoch Milliseconds Check
    val epochMillis = timestampStr.toLongOrNull()
    var parsedDate: Date? = if (epochMillis != null && epochMillis > 0) Date(epochMillis) else null

    if (parsedDate == null) {
        val dateFormats = listOf(
            SimpleDateFormat("yyyy-MM-dd hh:mm a", Locale.US),
            SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US),
            SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US),
            SimpleDateFormat("yyyy/MM/dd HH:mm:ss", Locale.US),
            SimpleDateFormat("yyyy/MM/dd hh:mm a", Locale.US),
            SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).apply { timeZone = TimeZone.getTimeZone("UTC") },
            SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US)
        )

        val cleanTs = timestampStr.trim()
        for (format in dateFormats) {
            try {
                val d = format.parse(cleanTs)
                if (d != null) {
                    parsedDate = d
                    break
                }
            } catch (_: Exception) {}
        }
    }

    if (parsedDate == null) {
        return Pair(timestampStr, "")
    }

    val timeFormat = SimpleDateFormat("hh:mm a", Locale.US)
    val formattedTime = timeFormat.format(parsedDate)

    val diffMs = (now - parsedDate.time).coerceAtLeast(0)

    val elapsedStr = when {
        diffMs < 45_000 -> "Just now"
        diffMs < 3600_000 -> {
            val mins = diffMs / 60_000
            if (mins <= 1) "1 min ago" else "$mins mins ago"
        }
        diffMs < 86400_000 -> {
            val hours = diffMs / 3600_000
            val mins = (diffMs % 3600_000) / 60_000
            if (mins > 0) "${hours}h ${mins}m ago" else "${hours}h ago"
        }
        else -> {
            val days = diffMs / 86400_000
            if (days <= 1) "1 day ago" else "$days days ago"
        }
    }

    return Pair(formattedTime, elapsedStr)
}

// 8. PENDING TAB
@Composable
fun PendingTabsView(
    dbHelper: DatabaseHelper,
    refreshTrigger: Int,
    uiScale: Float,
    onPayPendingOrder: (PendingOrder) -> Unit,
    onEditPendingOrder: (PendingOrder) -> Unit,
    onShowNotification: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val ctx = context
    var pendingOrders by remember { mutableStateOf<List<PendingOrder>>(emptyList()) }
    var productList by remember { mutableStateOf<List<Product>>(emptyList()) }
    var currentTimeMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(refreshTrigger) {
        withContext(kotlinx.coroutines.Dispatchers.IO) {
            val orders = dbHelper.getPendingOrders()
            val prods = dbHelper.getAllProducts()
            withContext(kotlinx.coroutines.Dispatchers.Main) {
                pendingOrders = orders
                productList = prods
            }
        }
    }

    LaunchedEffect(Unit) {
        while (isActive) {
            delay(15_000)
            currentTimeMillis = System.currentTimeMillis()
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val screenWidthDp = maxWidth.value
        val isCompact = screenWidthDp < 640f

        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(start = (12 * uiScale).dp, end = (12 * uiScale).dp, top = (4 * uiScale).dp, bottom = (12 * uiScale).dp),
            verticalArrangement = Arrangement.spacedBy((10 * uiScale).dp)
        ) {

            if (pendingOrders.isEmpty()) {
                item(key = "pending_empty_state") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(350.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                painter = painterResource(id = R.drawable.pending_actions),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.outline,
                                modifier = Modifier.size((48 * uiScale).dp)
                            )
                            Spacer(modifier = Modifier.height((8 * uiScale).dp))
                            Text(
                                text = "No pending or open orders.",
                                fontSize = (14 * uiScale).sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                items(pendingOrders, key = { it.id }, contentType = { "pending_order_card" }) { order ->
                    val orderItems = remember(order) { parsePendingOrderItems(order, productList) }
                    val (formattedTime, elapsedTime) = remember(order.timestamp, currentTimeMillis) { formatOrderTimeAndElapsed(order.timestamp, currentTimeMillis) }

                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding((12 * uiScale).dp),
                            verticalArrangement = Arrangement.spacedBy((8 * uiScale).dp)
                        ) {
                            // Header Row 1: Customer / Table Name & Total Amount
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (order.customerName.startsWith("Customer", ignoreCase = true) || order.customerName.startsWith("Table", ignoreCase = true))
                                        order.customerName
                                    else
                                        "Customer: ${order.customerName}",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = (14.5 * uiScale).sp,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f).padding(end = 6.dp),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )

                                Text(
                                    text = "₱${String.format(Locale.US, "%.2f", order.total)}",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = (15.5 * uiScale).sp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }

                            // Header Row 2: Cashier Badge & Time Indicator
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy((3 * uiScale).dp)
                                ) {
                                    Icon(
                                        painter = painterResource(id = R.drawable.person),
                                        contentDescription = "Cashier",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size((12 * uiScale).dp)
                                    )
                                    Text(
                                        text = "Cashier: ${order.cashierName}",
                                        fontSize = (11.5 * uiScale).sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                if (elapsedTime.isNotBlank() || formattedTime.isNotBlank()) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy((3 * uiScale).dp)
                                    ) {
                                        Icon(
                                            painter = painterResource(id = R.drawable.history),
                                            contentDescription = "Ordered time",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size((11 * uiScale).dp)
                                        )
                                        Text(
                                            text = buildString {
                                                if (elapsedTime.isNotBlank()) append(elapsedTime)
                                                if (formattedTime.isNotBlank()) {
                                                    if (elapsedTime.isNotBlank()) append(" • ")
                                                    append(formattedTime)
                                                }
                                            },
                                            fontSize = (11 * uiScale).sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }

                            HorizontalDivider(
                                thickness = 0.5.dp,
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                            )

                            // Middle: Structured Items Breakdown List
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
                                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = (10 * uiScale).dp, vertical = (8 * uiScale).dp),
                                    verticalArrangement = Arrangement.spacedBy((4 * uiScale).dp)
                                ) {
                                    orderItems.forEach { itemDetail ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(
                                                modifier = Modifier.weight(1f).padding(end = 4.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy((6 * uiScale).dp)
                                            ) {
                                                Surface(
                                                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                                                    shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape
                                                ) {
                                                    Text(
                                                        text = "${itemDetail.qty}x",
                                                        fontSize = (11.5 * uiScale).sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = MaterialTheme.colorScheme.primary,
                                                        modifier = Modifier.padding(horizontal = (6 * uiScale).dp, vertical = (2 * uiScale).dp)
                                                    )
                                                }

                                                Text(
                                                    text = buildString {
                                                        append(itemDetail.name)
                                                        if (itemDetail.variant.isNotBlank()) {
                                                            append(" (${itemDetail.variant})")
                                                        }
                                                    },
                                                    fontSize = (12 * uiScale).sp,
                                                    fontWeight = FontWeight.Medium,
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }

                                            if (itemDetail.subtotal != null) {
                                                Text(
                                                    text = "₱${String.format(Locale.US, "%.2f", itemDetail.subtotal)}",
                                                    fontSize = (11.5 * uiScale).sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            HorizontalDivider(
                                thickness = 0.5.dp,
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                            )

                            // Bottom Section: Summary Count & Action Buttons
                            val totalQty = orderItems.sumOf { it.qty }

                            if (isCompact) {
                                // Mobile Portrait View: Stacked layout for clip-free display
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "$totalQty ${if (totalQty == 1) "item" else "items"} total",
                                        fontSize = (11.5 * uiScale).sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontWeight = FontWeight.Medium
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy((6 * uiScale).dp)
                                ) {
                                    // 1. Cancel (Red - matches Checkout Clear)
                                    Button(
                                        onClick = {
                                            val cancelledName = order.customerName
                                            dbHelper.deletePendingOrder(order.id)
                                            pendingOrders = dbHelper.getPendingOrders()
                                            onShowNotification("Pending order for $cancelledName cancelled!")
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = PaletteRed),
                                        shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape,
                                        contentPadding = PaddingValues(horizontal = (8 * uiScale).dp, vertical = (6 * uiScale).dp),
                                        modifier = Modifier.weight(1f).height((40 * uiScale).dp)
                                    ) {
                                        Text("Cancel", fontSize = (11.5 * uiScale).sp, color = Color.White, fontWeight = FontWeight.Bold, maxLines = 1)
                                    }

                                    // 2. Edit (Amber - matches Checkout Save)
                                    Button(
                                        onClick = { onEditPendingOrder(order) },
                                        colors = ButtonDefaults.buttonColors(containerColor = PaletteAmber),
                                        shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape,
                                        contentPadding = PaddingValues(horizontal = (8 * uiScale).dp, vertical = (6 * uiScale).dp),
                                        modifier = Modifier.weight(1f).height((40 * uiScale).dp)
                                    ) {
                                        Text("Edit", fontSize = (11.5 * uiScale).sp, color = Color.White, fontWeight = FontWeight.Bold, maxLines = 1)
                                    }

                                    // 3. Charge (Primary Accent - matches Checkout Charge)
                                    Button(
                                        onClick = { onPayPendingOrder(order) },
                                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                        shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape,
                                        contentPadding = PaddingValues(horizontal = (8 * uiScale).dp, vertical = (6 * uiScale).dp),
                                        modifier = Modifier.weight(1f).height((40 * uiScale).dp)
                                    ) {
                                        Text("Charge", fontSize = (11.5 * uiScale).sp, color = Color.White, fontWeight = FontWeight.Bold, maxLines = 1)
                                    }
                                }
                            } else {
                                // Tablet / Desktop View: Side-by-side row layout
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "$totalQty ${if (totalQty == 1) "item" else "items"} total",
                                        fontSize = (11.5 * uiScale).sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontWeight = FontWeight.Medium
                                    )

                                    Row(horizontalArrangement = Arrangement.spacedBy((6 * uiScale).dp)) {
                                        // 1. Cancel (Red - matches Checkout Clear)
                                        Button(
                                            onClick = {
                                                val cancelledName = order.customerName
                                                dbHelper.deletePendingOrder(order.id)
                                                SoundManager(ctx).vibrateDevice()
                                                pendingOrders = dbHelper.getPendingOrders()
                                                onShowNotification("Pending order for $cancelledName cancelled!")
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = PaletteRed),
                                            shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape,
                                            contentPadding = PaddingValues(horizontal = (12 * uiScale).dp, vertical = (6 * uiScale).dp),
                                            modifier = Modifier.height((40 * uiScale).dp)
                                        ) {
                                            Text("Cancel", fontSize = (12 * uiScale).sp, color = Color.White, fontWeight = FontWeight.Bold)
                                        }

                                        // 2. Edit (Amber - matches Checkout Save)
                                        Button(
                                            onClick = { onEditPendingOrder(order) },
                                            colors = ButtonDefaults.buttonColors(containerColor = PaletteAmber),
                                            shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape,
                                            contentPadding = PaddingValues(horizontal = (12 * uiScale).dp, vertical = (6 * uiScale).dp),
                                            modifier = Modifier.height((40 * uiScale).dp)
                                        ) {
                                            Text("Edit", fontSize = (12 * uiScale).sp, color = Color.White, fontWeight = FontWeight.Bold)
                                        }

                                        // 3. Charge (Primary Accent - matches Checkout Charge)
                                        Button(
                                            onClick = { onPayPendingOrder(order) },
                                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                            shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape,
                                            contentPadding = PaddingValues(horizontal = (12 * uiScale).dp, vertical = (6 * uiScale).dp),
                                            modifier = Modifier.height((40 * uiScale).dp)
                                        ) {
                                            Text("Charge", fontSize = (12 * uiScale).sp, color = Color.White, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    }

// 9. ORDER HISTORY TAB
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrderHistoryView(
    dbHelper: DatabaseHelper,
    refreshTrigger: Int,
    uiScale: Float,
    clearHistoryTrigger: Int = 0,
    onShowNotification: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val ctx = context
    val coroutineScope = rememberCoroutineScope()
    val prefsManager = remember { AppPreferencesManager(context) }
    var historyItems by remember { mutableStateOf<List<OrderHistoryItem>>(emptyList()) }
    LaunchedEffect(refreshTrigger) {
        withContext(kotlinx.coroutines.Dispatchers.IO) {
            val orders = dbHelper.getOrderHistory()
            withContext(kotlinx.coroutines.Dispatchers.Main) {
                historyItems = orders
            }
        }
    }

    var pendingVoidItem by remember { mutableStateOf<OrderHistoryItem?>(null) }
    var isClearHistoryPending by rememberSaveable { mutableStateOf(false) }

    var adminPasswordInput by rememberSaveable { mutableStateOf("") }
    var adminPasswordError by rememberSaveable { mutableStateOf<String?>(null) }

    LaunchedEffect(clearHistoryTrigger) {
        if (clearHistoryTrigger > 0) {
            isClearHistoryPending = true
            adminPasswordInput = ""
            adminPasswordError = null
        }
    }

    val todayDefault = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()) }
    var selectedHistoryFilter by rememberSaveable { mutableStateOf("Daily (Today)") }
    var selectedCustomDate by rememberSaveable { mutableStateOf(todayDefault) }
    var selectedCustomEndDate by rememberSaveable { mutableStateOf(todayDefault) }
    var isCustomDateRange by rememberSaveable { mutableStateOf(false) }
    var showDateRangeDialog by remember { mutableStateOf(false) }
    var filterDropdownExpanded by remember { mutableStateOf(false) }

    val filterOptions = listOf(
        "Daily (Today)",
        "Specific Date",
        "Last 7 Days",
        "Last 30 Days",
        "Monthly",
        "1 Year",
        "All Time"
    )

    val monthPrefix = remember { SimpleDateFormat("yyyy-MM", Locale.US).format(Date()) }

    val filteredItems = remember(historyItems, selectedHistoryFilter, selectedCustomDate, selectedCustomEndDate, isCustomDateRange) {
        val raw = when {
            selectedHistoryFilter.startsWith("Daily") || selectedHistoryFilter == "Today" -> dbHelper.filterOrdersByDateRange(historyItems, "Today")
            selectedHistoryFilter.startsWith("Specific Date") -> {
                if (isCustomDateRange) {
                    val start = selectedCustomDate.ifBlank { todayDefault }
                    val end = selectedCustomEndDate.ifBlank { start }
                    val minDate = if (start <= end) start else end
                    val maxDate = if (start <= end) end else start
                    dbHelper.filterOrdersByDateRange(historyItems, "Custom", minDate, maxDate)
                } else if (selectedCustomDate.isNotBlank()) {
                    historyItems.filter { it.timestamp.startsWith(selectedCustomDate) }
                } else {
                    dbHelper.filterOrdersByDateRange(historyItems, "Today")
                }
            }
            selectedHistoryFilter == "Last 7 Days" -> dbHelper.filterOrdersByDateRange(historyItems, "Last 7 Days")
            selectedHistoryFilter == "Last 30 Days" -> dbHelper.filterOrdersByDateRange(historyItems, "Last 30 Days")
            selectedHistoryFilter == "Monthly" -> historyItems.filter { it.timestamp.startsWith(monthPrefix) }
            selectedHistoryFilter == "1 Year" -> dbHelper.filterOrdersByDateRange(historyItems, "1 Year")
            else -> historyItems
        }
        raw.sortedWith(
            compareByDescending<OrderHistoryItem> { parseTimestampToMillis(it.timestamp) }
                .thenByDescending { it.id }
        )
    }

    val activeItems = remember(filteredItems) { filteredItems.filter { !it.isVoided } }
    val totalGrossSales = activeItems.sumOf { it.grossAmount }
    val totalFeeAmount = activeItems.sumOf { it.feeAmount }
    val totalNetSales = activeItems.sumOf { it.netAmount }
    val totalTransactions = activeItems.size

    fun getCashPortion(item: OrderHistoryItem): Double {
        if (item.isVoided) return 0.0
        return when {
            item.paymentMethod.contains("Cash", ignoreCase = true) && !item.paymentMethod.startsWith("Split", ignoreCase = true) -> item.grossAmount
            item.paymentMethod.startsWith("Split", ignoreCase = true) -> {
                val match = Regex("""Cash:\s*₱?([\d.]+)""").find(item.paymentMethod)
                match?.groupValues?.get(1)?.toDoubleOrNull() ?: 0.0
            }
            else -> 0.0
        }
    }

    fun getQrPortion(item: OrderHistoryItem): Double {
        if (item.isVoided) return 0.0
        return when {
            (item.paymentMethod.contains("QR", ignoreCase = true) || item.paymentMethod.contains("GCash", ignoreCase = true) || item.paymentMethod.contains("Maya", ignoreCase = true) || item.paymentMethod.contains("E-Wallet", ignoreCase = true)) && !item.paymentMethod.startsWith("Split", ignoreCase = true) -> item.grossAmount
            item.paymentMethod.startsWith("Split", ignoreCase = true) -> {
                val match = Regex("""(?:GCash|Maya|QR|E-Wallet):\s*₱?([\d.]+)""").find(item.paymentMethod)
                match?.groupValues?.get(1)?.toDoubleOrNull() ?: 0.0
            }
            else -> 0.0
        }
    }

    fun getCardPortion(item: OrderHistoryItem): Double {
        if (item.isVoided) return 0.0
        return when {
            (item.paymentMethod.contains("Card", ignoreCase = true) || item.paymentMethod.contains("Credit", ignoreCase = true) || item.paymentMethod.contains("Debit", ignoreCase = true) || item.paymentMethod.contains("Visa", ignoreCase = true) || item.paymentMethod.contains("Mastercard", ignoreCase = true)) && !item.paymentMethod.startsWith("Split", ignoreCase = true) -> item.grossAmount
            item.paymentMethod.startsWith("Split", ignoreCase = true) -> {
                val match = Regex("""Card:\s*₱?([\d.]+)""").find(item.paymentMethod)
                match?.groupValues?.get(1)?.toDoubleOrNull() ?: 0.0
            }
            else -> 0.0
        }
    }

    val cashSales = filteredItems.sumOf { getCashPortion(it) }
    val qrSales = filteredItems.sumOf { getQrPortion(it) }
    val cardSales = filteredItems.sumOf { getCardPortion(it) }

    val groupedHistory = remember(filteredItems, selectedHistoryFilter) {
        filteredItems.groupBy { item ->
            val ts = item.timestamp
            when (selectedHistoryFilter) {
                "Monthly" -> if (ts.length >= 7) ts.take(7) else "Other"
                "Yearly" -> if (ts.length >= 4) ts.take(4) else "Other"
                else -> if (ts.length >= 10) ts.take(10) else "Other"
            }
        }.toList().sortedByDescending { it.first }
    }

    val filterTitle = remember(selectedHistoryFilter, selectedCustomDate, selectedCustomEndDate, isCustomDateRange, monthPrefix) {
        when {
            selectedHistoryFilter.startsWith("Daily") -> "Today’s Sales Overview"
            selectedHistoryFilter.startsWith("Specific Date") -> {
                if (isCustomDateRange && selectedCustomDate.isNotBlank() && selectedCustomEndDate.isNotBlank()) {
                    val minDate = if (selectedCustomDate <= selectedCustomEndDate) selectedCustomDate else selectedCustomEndDate
                    val maxDate = if (selectedCustomDate <= selectedCustomEndDate) selectedCustomEndDate else selectedCustomDate
                    if (minDate == maxDate) {
                        "Sales Overview for $minDate"
                    } else {
                        "Sales Overview from $minDate to $maxDate"
                    }
                } else {
                    "Sales Overview for $selectedCustomDate"
                }
            }
            selectedHistoryFilter == "Last 7 Days" -> "Last 7 Days Sales Overview"
            selectedHistoryFilter == "Last 30 Days" -> "Last 30 Days Sales Overview"
            selectedHistoryFilter == "Monthly" -> "Monthly Sales Overview ($monthPrefix)"
            selectedHistoryFilter == "1 Year" -> "Yearly Sales Overview"
            else -> "All-Time Sales Overview"
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val screenWidthDp = maxWidth.value
        val isCompact = screenWidthDp < 640f

        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(start = (12 * uiScale).dp, end = (12 * uiScale).dp, top = (4 * uiScale).dp, bottom = (12 * uiScale).dp),
            verticalArrangement = Arrangement.spacedBy((8 * uiScale).dp)
        ) {

            item(key = "oh_filters_row") {
                val filterPillHeight = (48 * uiScale).dp
                CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides androidx.compose.ui.unit.Dp.Unspecified) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy((8 * uiScale).dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ExposedDropdownMenuBox(
                            expanded = filterDropdownExpanded,
                            onExpandedChange = { filterDropdownExpanded = !filterDropdownExpanded },
                            modifier = if (isCompact) Modifier.weight(1f) else Modifier.width((230 * uiScale).dp)
                        ) {
                            val dropdownInteractionSource = remember { MutableInteractionSource() }
                            BasicTextField(
                                value = selectedHistoryFilter,
                                onValueChange = {},
                                readOnly = true,
                                singleLine = true,
                                textStyle = TextStyle(
                                    fontSize = (12.5 * uiScale).sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                ),
                                interactionSource = dropdownInteractionSource,
                                modifier = Modifier
                                    .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryEditable, enabled = true)
                                    .height(filterPillHeight)
                                    .fillMaxWidth()
                            ) { innerTextField ->
                                OutlinedTextFieldDefaults.DecorationBox(
                                    value = selectedHistoryFilter,
                                    innerTextField = innerTextField,
                                    enabled = true,
                                    singleLine = true,
                                    visualTransformation = VisualTransformation.None,
                                    interactionSource = dropdownInteractionSource,
                                    placeholder = { Text("Sales Filter", fontSize = (12 * uiScale).sp, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = filterDropdownExpanded) },
                                    contentPadding = PaddingValues(
                                        start = (14 * uiScale).dp,
                                        end = (4 * uiScale).dp,
                                        top = (2 * uiScale).dp,
                                        bottom = (2 * uiScale).dp
                                    ),
                                    container = {
                                        OutlinedTextFieldDefaults.Container(
                                            enabled = true,
                                            isError = false,
                                            interactionSource = dropdownInteractionSource,
                                            colors = OutlinedTextFieldDefaults.colors(
                                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                                unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                                                focusedContainerColor = MaterialTheme.colorScheme.surface,
                                                unfocusedContainerColor = MaterialTheme.colorScheme.surface
                                            ),
                                            shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape
                                        )
                                    }
                                )
                            }

                            ExposedDropdownMenu(
                                expanded = filterDropdownExpanded,
                                onDismissRequest = { filterDropdownExpanded = false }
                            ) {
                                filterOptions.forEach { opt ->
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                text = opt,
                                                fontSize = (12.5 * uiScale).sp,
                                                fontWeight = if (selectedHistoryFilter == opt) FontWeight.Bold else FontWeight.Medium,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        },
                                        onClick = {
                                            selectedHistoryFilter = opt
                                            filterDropdownExpanded = false
                                            if (opt.startsWith("Specific Date")) {
                                                showDateRangeDialog = true
                                            }
                                        }
                                    )
                                }
                            }
                        }

                        val isDateFilterSelected = selectedHistoryFilter.startsWith("Specific Date")
                        val datePillLabel = remember(selectedCustomDate, selectedCustomEndDate, isCustomDateRange) {
                            if (isCustomDateRange && selectedCustomDate.isNotBlank() && selectedCustomEndDate.isNotBlank()) {
                                val minDate = if (selectedCustomDate <= selectedCustomEndDate) selectedCustomDate else selectedCustomEndDate
                                val maxDate = if (selectedCustomDate <= selectedCustomEndDate) selectedCustomEndDate else selectedCustomDate
                                if (minDate == maxDate) minDate else "$minDate → $maxDate"
                            } else {
                                selectedCustomDate.ifBlank { "Select Date" }
                            }
                        }
                        Surface(
                            onClick = { showDateRangeDialog = true },
                            modifier = Modifier.height(filterPillHeight),
                            shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape,
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(
                                width = if (isDateFilterSelected) 1.5.dp else 1.dp,
                                color = if (isDateFilterSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .padding(horizontal = (16 * uiScale).dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy((8 * uiScale).dp)
                            ) {
                                Icon(
                                    painter = painterResource(id = R.drawable.calendar_month),
                                    contentDescription = "Pick Specific Date or Range",
                                    tint = if (isDateFilterSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size((16 * uiScale).dp)
                                )
                                Text(
                                    text = datePillLabel,
                                    fontSize = (12.5 * uiScale).sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    softWrap = false,
                                    color = if (isDateFilterSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }

            item(key = "oh_kpi_summary") {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                    shape = com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape,
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth().clip(com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape)
                ) {
                    Column(modifier = Modifier.padding((12 * uiScale).dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = filterTitle,
                                fontSize = (13.5 * uiScale).sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f).padding(end = 6.dp)
                            )
                            Surface(
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                                shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape
                            ) {
                                Text(
                                    text = "$totalTransactions Orders",
                                    fontSize = (11 * uiScale).sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                        // Unified 3-Card Financial Metrics Grid (Consistent across Portrait & Landscape)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy((8 * uiScale).dp)
                        ) {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                shape = RoundedCornerShape(16.dp),
                                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier.weight(1f).clip(RoundedCornerShape(16.dp))
                            ) {
                                Column(modifier = Modifier.padding((10 * uiScale).dp)) {
                                    Text("Gross Sales", fontSize = (10.5 * uiScale).sp, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Medium)
                                    Spacer(modifier = Modifier.height((2 * uiScale).dp))
                                    Text("₱${String.format(Locale.US, "%.2f", totalGrossSales)}", fontSize = (13 * uiScale).sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                                }
                            }

                            if (totalFeeAmount > 0) {
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = PaletteRed.copy(alpha = 0.06f)),
                                    shape = RoundedCornerShape(16.dp),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                                    border = BorderStroke(1.dp, PaletteRed.copy(alpha = 0.3f)),
                                    modifier = Modifier.weight(1f).clip(RoundedCornerShape(16.dp))
                                ) {
                                    Column(modifier = Modifier.padding((10 * uiScale).dp)) {
                                        Text("Fees Deducted", fontSize = (10.5 * uiScale).sp, color = PaletteRed, fontWeight = FontWeight.Medium)
                                        Spacer(modifier = Modifier.height((2 * uiScale).dp))
                                        Text("-₱${String.format(Locale.US, "%.2f", totalFeeAmount)}", fontSize = (13 * uiScale).sp, fontWeight = FontWeight.Bold, color = PaletteRed)
                                    }
                                }
                            }

                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)),
                                shape = RoundedCornerShape(16.dp),
                                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
                                modifier = Modifier.weight(1f).clip(RoundedCornerShape(16.dp))
                            ) {
                                Column(modifier = Modifier.padding((10 * uiScale).dp)) {
                                    Text("Net Earnings", fontSize = (10.5 * uiScale).sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                                    Spacer(modifier = Modifier.height((2 * uiScale).dp))
                                    Text("₱${String.format(Locale.US, "%.2f", totalNetSales)}", fontSize = (13.5 * uiScale).sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height((2 * uiScale).dp))

                        // Payment Methods Subtotal Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    painter = painterResource(id = R.drawable.payments_24),
                                    contentDescription = "Cash",
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size((14 * uiScale).dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Cash: ₱${String.format(Locale.US, "%.2f", cashSales)}", fontSize = (11 * uiScale).sp, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Medium)
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    painter = painterResource(id = R.drawable.mobile_24dp),
                                    contentDescription = "QR",
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size((14 * uiScale).dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("QR: ₱${String.format(Locale.US, "%.2f", qrSales)}", fontSize = (11 * uiScale).sp, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Medium)
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    painter = painterResource(id = R.drawable.credit_card_24dp),
                                    contentDescription = "Card",
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size((14 * uiScale).dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Card: ₱${String.format(Locale.US, "%.2f", cardSales)}", fontSize = (11 * uiScale).sp, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Medium)
                            }
                        }
                    }
                }
            }

            if (filteredItems.isEmpty()) {
                item(key = "oh_empty_state") {
                    Box(modifier = Modifier.fillMaxWidth().height(280.dp), contentAlignment = Alignment.Center) {
                        Text("No order history records found for $selectedHistoryFilter.", fontSize = (14 * uiScale).sp, color = MaterialTheme.colorScheme.onSurface)
                    }
                }
            } else {
                groupedHistory.forEach { (groupLabel, groupRecords) ->
                        val groupTotal = groupRecords.filter { !it.isVoided }.sumOf { it.total }
                        item(key = "header_$groupLabel") {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                                shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape,
                                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                                modifier = Modifier.fillMaxWidth().padding(top = 4.dp).clip(com.example.infusion_pos.shared.theme.OneUiTokens.PillShape)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            painter = painterResource(id = R.drawable.calendar_month),
                                            contentDescription = "Calendar",
                                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier.size((15 * uiScale).dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("$groupLabel (${groupRecords.size} orders)", fontWeight = FontWeight.Bold, fontSize = (12.5 * uiScale).sp, color = MaterialTheme.colorScheme.onPrimaryContainer)
                                    }
                                    Text("Group Total: ₱${String.format(Locale.US, "%.2f", groupTotal)}", fontWeight = FontWeight.Bold, fontSize = (12.5 * uiScale).sp, color = MaterialTheme.colorScheme.primary)
                                }
                            }
                        }

                        items(groupRecords, key = { it.id }, contentType = { "order_history_record" }) { record ->
                            val historyOrderItems = remember(record.itemsSummary) { parseHistoryOrderItems(record.itemsSummary) }

                            Card(
                                colors = CardDefaults.cardColors(containerColor = if (record.isVoided) Color(0xFFFFEBEE) else MaterialTheme.colorScheme.surface),
                                shape = com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape,
                                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                                border = BorderStroke(1.dp, if (record.isVoided) PaletteRed else MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier.fillMaxWidth().clip(com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape)
                            ) {
                                Column(modifier = Modifier.fillMaxWidth().padding((10 * uiScale).dp)) {
                                    // Customer & Payment Method Top Header
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = if (record.customerName.startsWith("Customer", ignoreCase = true)) record.customerName else "Customer: ${record.customerName}",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = (13 * uiScale).sp,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.weight(1f).padding(end = 6.dp),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )

                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Surface(
                                                color = MaterialTheme.colorScheme.primaryContainer,
                                                shape = RoundedCornerShape(4.dp)
                                            ) {
                                                Text(
                                                    text = record.paymentMethod,
                                                    fontSize = (10 * uiScale).sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
                                            }

                                            if (record.isVoided) {
                                                Surface(color = PaletteRed, shape = RoundedCornerShape(4.dp)) {
                                                    Text(
                                                        text = "VOIDED",
                                                        fontSize = (9.5 * uiScale).sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = Color.White,
                                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height((4 * uiScale).dp))

                                    // Gross, Fee, Net Financial Summary Bar
                                    Surface(
                                        color = if (record.isVoided) Color(0xFFFFEBEE).copy(alpha = 0.5f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                        shape = RoundedCornerShape(6.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column {
                                                Text(
                                                    text = "Gross Total",
                                                    fontSize = (9.5 * uiScale).sp,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    fontWeight = FontWeight.Medium
                                                )
                                                Text(
                                                    text = if (record.isVoided) "₱0.00" else "₱${String.format(Locale.US, "%.2f", record.grossAmount)}",
                                                    fontSize = (12.5 * uiScale).sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (record.isVoided) PaletteRed else MaterialTheme.colorScheme.onSurface
                                                )
                                            }

                                            if (!record.isVoided && record.feeAmount > 0.0) {
                                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                    Text(
                                                        text = "Fee (${if (record.feePercentage > 0) "${record.feePercentage.toInt()}%" else "Deduction"})",
                                                        fontSize = (9.5 * uiScale).sp,
                                                        color = PaletteRed,
                                                        fontWeight = FontWeight.Medium
                                                    )
                                                    Text(
                                                        text = "-₱${String.format(Locale.US, "%.2f", record.feeAmount)}",
                                                        fontSize = (12.5 * uiScale).sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = PaletteRed
                                                    )
                                                }

                                                Column(horizontalAlignment = Alignment.End) {
                                                    Text(
                                                        text = "Net Earnings",
                                                        fontSize = (9.5 * uiScale).sp,
                                                        color = MaterialTheme.colorScheme.primary,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                    Text(
                                                        text = "₱${String.format(Locale.US, "%.2f", record.netAmount)}",
                                                        fontSize = (13.5 * uiScale).sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = MaterialTheme.colorScheme.primary
                                                    )
                                                }
                                            } else {
                                                Column(horizontalAlignment = Alignment.End) {
                                                    Text(
                                                        text = "Net Earnings",
                                                        fontSize = (9.5 * uiScale).sp,
                                                        color = MaterialTheme.colorScheme.primary,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                    Text(
                                                        text = if (record.isVoided) "₱0.00" else "₱${String.format(Locale.US, "%.2f", record.netAmount)}",
                                                        fontSize = (13.5 * uiScale).sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = if (record.isVoided) PaletteRed else MaterialTheme.colorScheme.primary
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height((6 * uiScale).dp))

                                    // Structured Items Breakdown List
                                    Surface(
                                        color = if (record.isVoided) Color(0xFFFFEBEE).copy(alpha = 0.5f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                                        shape = RoundedCornerShape(6.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = (10 * uiScale).dp, vertical = (8 * uiScale).dp),
                                            verticalArrangement = Arrangement.spacedBy((4 * uiScale).dp)
                                        ) {
                                            historyOrderItems.forEach { itemDetail ->
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy((6 * uiScale).dp)
                                                ) {
                                                    Surface(
                                                        color = if (record.isVoided) PaletteRed.copy(alpha = 0.15f) else MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                                                        shape = RoundedCornerShape(3.dp)
                                                    ) {
                                                        Text(
                                                            text = "${itemDetail.qty}x",
                                                            fontSize = (11.5 * uiScale).sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = if (record.isVoided) PaletteRed else MaterialTheme.colorScheme.primary,
                                                            modifier = Modifier.padding(horizontal = (5 * uiScale).dp, vertical = (1 * uiScale).dp)
                                                        )
                                                    }

                                                    Text(
                                                        text = buildString {
                                                            append(itemDetail.name)
                                                            if (itemDetail.variant.isNotBlank()) {
                                                                append(" (${itemDetail.variant})")
                                                            }
                                                        },
                                                        fontSize = (12.5 * uiScale).sp,
                                                        fontWeight = FontWeight.Medium,
                                                        color = if (record.isVoided) Color.Gray else MaterialTheme.colorScheme.onSurface
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height((8 * uiScale).dp))

                                    // Card Footer (Metadata & Actions)
                                    if (isCompact) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.Bottom
                                        ) {
                                            Column(
                                                modifier = Modifier.weight(1f).padding(end = 6.dp),
                                                verticalArrangement = Arrangement.spacedBy(2.dp)
                                            ) {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Icon(
                                                        painter = painterResource(id = R.drawable.calendar_month),
                                                        contentDescription = "Date",
                                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                        modifier = Modifier.size(13.dp)
                                                    )
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Text(
                                                        text = record.timestamp,
                                                        fontSize = (11 * uiScale).sp,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                        fontWeight = FontWeight.SemiBold,
                                                        maxLines = 1
                                                    )
                                                }
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Icon(
                                                        painter = painterResource(id = R.drawable.person),
                                                        contentDescription = "Cashier",
                                                        tint = MaterialTheme.colorScheme.primary,
                                                        modifier = Modifier.size(13.dp)
                                                    )
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Text(
                                                        text = "Cashier: ${record.cashierName}",
                                                        fontSize = (11 * uiScale).sp,
                                                        color = MaterialTheme.colorScheme.primary,
                                                        fontWeight = FontWeight.Bold,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                            }

                                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                                OutlinedButton(
                                                    onClick = {
                                                        coroutineScope.launch {
                                                            onShowNotification("Printing Receipt #${record.id}...")
                                                            val res = com.example.infusion_pos.printer.DualReceiptPrinterService.printOrderReceipt(context, prefsManager, record)
                                                            if (res.success) {
                                                                onShowNotification("✅ Receipt #${record.id} printed via ${res.usedConnectionType?.name}!")
                                                            } else {
                                                                onShowNotification("❌ Print Failed: ${res.errorMessage}")
                                                            }
                                                        }
                                                    },
                                                    shape = RoundedCornerShape(4.dp),
                                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                                    modifier = Modifier.height(28.dp),
                                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
                                                ) {
                                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                                        Icon(
                                                            painter = painterResource(id = R.drawable.print),
                                                            contentDescription = "Print Receipt",
                                                            tint = MaterialTheme.colorScheme.primary,
                                                            modifier = Modifier.size((12 * uiScale).dp)
                                                        )
                                                        Text("Print", fontSize = (10.5 * uiScale).sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                                                    }
                                                }

                                                if (!record.isVoided) {
                                                    Button(
                                                        onClick = {
                                                            pendingVoidItem = record
                                                            adminPasswordInput = ""
                                                            adminPasswordError = null
                                                            SoundManager(ctx).vibrateDevice()
                                                        },
                                                        colors = ButtonDefaults.buttonColors(containerColor = PaletteRed),
                                                        shape = RoundedCornerShape(4.dp),
                                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                                        modifier = Modifier.height(28.dp)
                                                    ) {
                                                        Text("Void", fontSize = (10.5 * uiScale).sp, color = Color.White, fontWeight = FontWeight.Bold)
                                                    }
                                                }
                                            }
                                        }
                                    } else {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(
                                                    painter = painterResource(id = R.drawable.calendar_month),
                                                    contentDescription = "Date",
                                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    modifier = Modifier.size((14 * uiScale).dp)
                                                )
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(text = record.timestamp, fontSize = (11.5 * uiScale).sp, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.SemiBold)

                                                Spacer(modifier = Modifier.width(10.dp))
                                                Icon(
                                                    painter = painterResource(id = R.drawable.person),
                                                    contentDescription = "Cashier",
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size((14 * uiScale).dp)
                                                )
                                                Spacer(modifier = Modifier.width(3.dp))
                                                Text(
                                                    text = "Cashier: ${record.cashierName}",
                                                    fontSize = (11.5 * uiScale).sp,
                                                    color = MaterialTheme.colorScheme.primary,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }

                                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                                OutlinedButton(
                                                    onClick = {
                                                        coroutineScope.launch {
                                                            onShowNotification("Printing Receipt #${record.id}...")
                                                            val res = com.example.infusion_pos.printer.DualReceiptPrinterService.printOrderReceipt(context, prefsManager, record)
                                                            if (res.success) {
                                                                onShowNotification("✅ Receipt #${record.id} printed via ${res.usedConnectionType?.name}!")
                                                            } else {
                                                                onShowNotification("❌ Print Failed: ${res.errorMessage}")
                                                            }
                                                        }
                                                    },
                                                    shape = RoundedCornerShape(4.dp),
                                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                                    modifier = Modifier.height(28.dp),
                                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
                                                ) {
                                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                                        Icon(
                                                            painter = painterResource(id = R.drawable.print),
                                                            contentDescription = "Print Receipt",
                                                            tint = MaterialTheme.colorScheme.primary,
                                                            modifier = Modifier.size((12 * uiScale).dp)
                                                        )
                                                        Text("Print", fontSize = (10.5 * uiScale).sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                                                    }
                                                }

                                                if (!record.isVoided) {
                                                    Button(
                                                        onClick = {
                                                            pendingVoidItem = record
                                                            adminPasswordInput = ""
                                                            adminPasswordError = null
                                                            SoundManager(ctx).vibrateDevice()
                                                        },
                                                        colors = ButtonDefaults.buttonColors(containerColor = PaletteRed),
                                                        shape = RoundedCornerShape(4.dp),
                                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                                        modifier = Modifier.height(28.dp)
                                                    ) {
                                                        Text("Void", fontSize = (10.5 * uiScale).sp, color = Color.White, fontWeight = FontWeight.Bold)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

    pendingVoidItem?.let { item ->
        AlertDialog(
            onDismissRequest = {
                pendingVoidItem = null
                adminPasswordInput = ""
                adminPasswordError = null
            },
            containerColor = MaterialTheme.colorScheme.surface,
            shape = com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape,
            modifier = Modifier.widthIn(min = (280 * uiScale).dp, max = (400 * uiScale).dp).wrapContentHeight().clip(com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape),
            title = {
                Text("Admin Password Required", fontSize = (15 * uiScale).sp, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Are you sure you want to void Order #${item.id} (${item.customerName} — ₱${String.format(Locale.US, "%.2f", item.total)})?",
                        fontSize = (12.5 * uiScale).sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Enter Administrator Password to validate:",
                        fontSize = (12.5 * uiScale).sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    OutlinedTextField(
                        value = adminPasswordInput,
                        onValueChange = {
                            adminPasswordInput = it
                            if (adminPasswordError != null) adminPasswordError = null
                        },
                        label = { Text("Admin Password") },
                        leadingIcon = {
                            Icon(
                                painter = painterResource(id = R.drawable.lock),
                                contentDescription = "Lock",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size((18 * uiScale).dp)
                            )
                        },
                        singleLine = true,
                        shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (adminPasswordError != null) {
                        Text(
                            text = adminPasswordError!!,
                            fontSize = (11.5 * uiScale).sp,
                            color = PaletteRed,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (dbHelper.validateAdminPassword(adminPasswordInput)) {
                            dbHelper.voidOrderTransaction(item.id)
                            historyItems = dbHelper.getOrderHistory()
                            pendingVoidItem = null
                            adminPasswordInput = ""
                            adminPasswordError = null
                            onShowNotification("Order #${item.id} voided!")
                        } else {
                            adminPasswordError = "❌ Incorrect Administrator password"
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PaletteRed),
                    shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape
                ) {
                    Text("Validate & Void Order", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    pendingVoidItem = null
                    adminPasswordInput = ""
                    adminPasswordError = null
                }) {
                    Text("Cancel", color = MaterialTheme.colorScheme.onSurface)
                }
            }
        )
    }

    if (isClearHistoryPending) {
        AlertDialog(
            onDismissRequest = {
                isClearHistoryPending = false
                adminPasswordInput = ""
                adminPasswordError = null
            },
            containerColor = MaterialTheme.colorScheme.surface,
            shape = com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape,
            modifier = Modifier.widthIn(min = (280 * uiScale).dp, max = (400 * uiScale).dp).wrapContentHeight().clip(com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape),
            title = {
                Text("Admin Password Required", fontSize = (15 * uiScale).sp, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Are you sure you want to clear ALL sales order history?",
                        fontSize = (12.5 * uiScale).sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Enter Administrator Password to validate:",
                        fontSize = (12.5 * uiScale).sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    OutlinedTextField(
                        value = adminPasswordInput,
                        onValueChange = {
                            adminPasswordInput = it
                            if (adminPasswordError != null) adminPasswordError = null
                        },
                        label = { Text("Admin Password") },
                        leadingIcon = {
                            Icon(
                                painter = painterResource(id = R.drawable.lock),
                                contentDescription = "Lock",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size((18 * uiScale).dp)
                            )
                        },
                        singleLine = true,
                        shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (adminPasswordError != null) {
                        Text(
                            text = adminPasswordError!!,
                            fontSize = (11.5 * uiScale).sp,
                            color = PaletteRed,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (dbHelper.validateAdminPassword(adminPasswordInput)) {
                            dbHelper.clearOrderHistory()
                            historyItems = dbHelper.getOrderHistory()
                            isClearHistoryPending = false
                            adminPasswordInput = ""
                            adminPasswordError = null
                            onShowNotification("Sales order history cleared!")
                        } else {
                            adminPasswordError = "❌ Incorrect Administrator password"
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PaletteRed),
                    shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape
                ) {
                    Text("Validate & Clear History", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    isClearHistoryPending = false
                    adminPasswordInput = ""
                    adminPasswordError = null
                }) {
                    Text("Cancel", color = MaterialTheme.colorScheme.onSurface)
                }
            }
        )
    }

    if (showDateRangeDialog) {
        val sdf = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US) }
        var tempIsRange by remember(showDateRangeDialog) { mutableStateOf(isCustomDateRange) }
        var tempStartDate by remember(showDateRangeDialog) {
            mutableStateOf(selectedCustomDate.ifBlank { todayDefault })
        }
        var tempEndDate by remember(showDateRangeDialog) {
            mutableStateOf(selectedCustomEndDate.ifBlank { selectedCustomDate.ifBlank { todayDefault } })
        }

        val rangeDurationDays = remember(tempStartDate, tempEndDate) {
            try {
                val d1 = sdf.parse(tempStartDate)
                val d2 = sdf.parse(tempEndDate)
                if (d1 != null && d2 != null) {
                    val diff = kotlin.math.abs(d2.time - d1.time)
                    java.util.concurrent.TimeUnit.MILLISECONDS.toDays(diff) + 1L
                } else 1L
            } catch (_: Exception) {
                1L
            }
        }

        AlertDialog(
            onDismissRequest = { showDateRangeDialog = false },
            containerColor = MaterialTheme.colorScheme.surface,
            shape = com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape,
            modifier = Modifier
                .widthIn(min = (300 * uiScale).dp, max = (440 * uiScale).dp)
                .wrapContentHeight()
                .clip(com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape),
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy((8 * uiScale).dp)
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.calendar_month),
                        contentDescription = "Calendar",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size((20 * uiScale).dp)
                    )
                    Text(
                        text = "Specific Date / Custom Range",
                        fontSize = (15.5 * uiScale).sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy((12 * uiScale).dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // Mode selector chips: Single Date vs Custom Date Range
                    Row(
                        horizontalArrangement = Arrangement.spacedBy((8 * uiScale).dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        FilterChip(
                            selected = !tempIsRange,
                            onClick = {
                                tempIsRange = false
                                tempEndDate = tempStartDate
                            },
                            label = {
                                Text(
                                    text = "Single Date",
                                    fontSize = (12 * uiScale).sp,
                                    fontWeight = FontWeight.Bold
                                )
                            },
                            shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape,
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = Color.White,
                                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                labelColor = MaterialTheme.colorScheme.onSurface
                            ),
                            border = null
                        )

                        FilterChip(
                            selected = tempIsRange,
                            onClick = {
                                tempIsRange = true
                                if (tempEndDate.isBlank()) tempEndDate = tempStartDate
                            },
                            label = {
                                Text(
                                    text = "Custom Range (From - To)",
                                    fontSize = (12 * uiScale).sp,
                                    fontWeight = FontWeight.Bold
                                )
                            },
                            shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape,
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = Color.White,
                                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                labelColor = MaterialTheme.colorScheme.onSurface
                            ),
                            border = null
                        )
                    }

                    if (!tempIsRange) {
                        Surface(
                            onClick = {
                                showDatePicker(context, tempStartDate) { picked ->
                                    tempStartDate = picked
                                    tempEndDate = picked
                                }
                            },
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = (14 * uiScale).dp, vertical = (12 * uiScale).dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "Selected Date",
                                        fontSize = (11 * uiScale).sp,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = tempStartDate,
                                        fontSize = (14 * uiScale).sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                Icon(
                                    painter = painterResource(id = R.drawable.calendar_month),
                                    contentDescription = "Choose Date",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size((20 * uiScale).dp)
                                )
                            }
                        }
                    } else {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy((8 * uiScale).dp),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            // From (Start Date)
                            Surface(
                                onClick = {
                                    showDatePicker(context, tempStartDate) { picked ->
                                        tempStartDate = picked
                                        if (tempEndDate < picked) {
                                            tempEndDate = picked
                                        }
                                    }
                                },
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
                                modifier = Modifier.weight(1f)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = (12 * uiScale).dp, vertical = (10 * uiScale).dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = "From",
                                            fontSize = (11 * uiScale).sp,
                                            color = MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = tempStartDate,
                                            fontSize = (13 * uiScale).sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1
                                        )
                                    }
                                    Icon(
                                        painter = painterResource(id = R.drawable.calendar_month),
                                        contentDescription = "Pick From Date",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size((18 * uiScale).dp)
                                    )
                                }
                            }

                            // To (End Date)
                            Surface(
                                onClick = {
                                    showDatePicker(context, tempEndDate) { picked ->
                                        tempEndDate = picked
                                        if (picked < tempStartDate) {
                                            tempStartDate = picked
                                        }
                                    }
                                },
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
                                modifier = Modifier.weight(1f)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = (12 * uiScale).dp, vertical = (10 * uiScale).dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = "To",
                                            fontSize = (11 * uiScale).sp,
                                            color = MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = tempEndDate,
                                            fontSize = (13 * uiScale).sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1
                                        )
                                    }
                                    Icon(
                                        painter = painterResource(id = R.drawable.calendar_month),
                                        contentDescription = "Pick To Date",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size((18 * uiScale).dp)
                                    )
                                }
                            }
                        }

                        val minTemp = if (tempStartDate <= tempEndDate) tempStartDate else tempEndDate
                        val maxTemp = if (tempStartDate <= tempEndDate) tempEndDate else tempStartDate
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                            shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Duration: $rangeDurationDays ${if (rangeDurationDays == 1L) "day" else "days"} ($minTemp to $maxTemp)",
                                fontSize = (11.5 * uiScale).sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = (10 * uiScale).dp, vertical = (6 * uiScale).dp)
                            )
                        }
                    }

                    // Quick duration presets
                    Row(
                        horizontalArrangement = Arrangement.spacedBy((6 * uiScale).dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                    ) {
                        val yesterdayStr = remember {
                            Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -1) }.let { sdf.format(it.time) }
                        }
                        val last7StartStr = remember {
                            Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -6) }.let { sdf.format(it.time) }
                        }
                        val last30StartStr = remember {
                            Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -29) }.let { sdf.format(it.time) }
                        }
                        val monthStartStr = remember {
                            Calendar.getInstance().apply { set(Calendar.DAY_OF_MONTH, 1) }.let { sdf.format(it.time) }
                        }

                        OutlinedButton(
                            onClick = {
                                tempIsRange = false
                                tempStartDate = todayDefault
                                tempEndDate = todayDefault
                            },
                            shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape,
                            contentPadding = PaddingValues(horizontal = (10 * uiScale).dp, vertical = 2.dp),
                            modifier = Modifier.height((30 * uiScale).dp)
                        ) { Text("Today", fontSize = (11 * uiScale).sp, fontWeight = FontWeight.Bold) }

                        OutlinedButton(
                            onClick = {
                                tempIsRange = false
                                tempStartDate = yesterdayStr
                                tempEndDate = yesterdayStr
                            },
                            shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape,
                            contentPadding = PaddingValues(horizontal = (10 * uiScale).dp, vertical = 2.dp),
                            modifier = Modifier.height((30 * uiScale).dp)
                        ) { Text("Yesterday", fontSize = (11 * uiScale).sp, fontWeight = FontWeight.Bold) }

                        OutlinedButton(
                            onClick = {
                                tempIsRange = true
                                tempStartDate = last7StartStr
                                tempEndDate = todayDefault
                            },
                            shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape,
                            contentPadding = PaddingValues(horizontal = (10 * uiScale).dp, vertical = 2.dp),
                            modifier = Modifier.height((30 * uiScale).dp)
                        ) { Text("Last 7 Days", fontSize = (11 * uiScale).sp, fontWeight = FontWeight.Bold) }

                        OutlinedButton(
                            onClick = {
                                tempIsRange = true
                                tempStartDate = last30StartStr
                                tempEndDate = todayDefault
                            },
                            shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape,
                            contentPadding = PaddingValues(horizontal = (10 * uiScale).dp, vertical = 2.dp),
                            modifier = Modifier.height((30 * uiScale).dp)
                        ) { Text("Last 30 Days", fontSize = (11 * uiScale).sp, fontWeight = FontWeight.Bold) }

                        OutlinedButton(
                            onClick = {
                                tempIsRange = true
                                tempStartDate = monthStartStr
                                tempEndDate = todayDefault
                            },
                            shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape,
                            contentPadding = PaddingValues(horizontal = (10 * uiScale).dp, vertical = 2.dp),
                            modifier = Modifier.height((30 * uiScale).dp)
                        ) { Text("This Month", fontSize = (11 * uiScale).sp, fontWeight = FontWeight.Bold) }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val start = tempStartDate.ifBlank { todayDefault }
                        val end = tempEndDate.ifBlank { start }
                        val minDate = if (start <= end) start else end
                        val maxDate = if (start <= end) end else start
                        selectedCustomDate = minDate
                        selectedCustomEndDate = maxDate
                        isCustomDateRange = tempIsRange && minDate != maxDate
                        selectedHistoryFilter = "Specific Date"
                        showDateRangeDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape
                ) {
                    Text("Apply", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDateRangeDialog = false }) {
                    Text("Cancel", color = MaterialTheme.colorScheme.onSurface)
                }
            }
        )
    }
    }
}

@Composable
fun SettingsIconBadge(
    painter: Painter,
    contentDescription: String?,
    iconColor: Color,
    uiScale: Float = 1.0f
) {
    Box(
        modifier = Modifier
            .size((42 * uiScale).dp)
            .background(iconColor.copy(alpha = 0.14f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painter = painter,
            contentDescription = contentDescription,
            tint = iconColor,
            modifier = Modifier.size((22 * uiScale).dp)
        )
    }
}

// 10. SETTINGS TAB
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsTab(
    dbHelper: DatabaseHelper,
    refreshTrigger: Int = 0,
    currentUser: User,
    uiScale: Float,
    onUiScaleChange: (Float) -> Unit,
    selectedAccent: PosAccentOption,
    customAccentHex: String = "2F855A",
    onCustomAccentHexChange: (String) -> Unit = {},
    onAccentChange: (PosAccentOption) -> Unit,
    selectedMode: PosModeOption,
    onModeChange: (PosModeOption) -> Unit,
    enablePastelTileAccents: Boolean = true,
    onPastelTileAccentsChange: (Boolean) -> Unit = {},
    settingsSubScreenState: String = "MAIN",
    onSettingsSubScreenChange: (String) -> Unit = {},
    addStaffTrigger: Int = 0,
    addCategoryTrigger: Int = 0,
    addProductTrigger: Int = 0,
    onShowNotification: (String) -> Unit = {},
    onRequestRefresh: () -> Unit = {}
) {
    val context = LocalContext.current
    val ctx = context
    val coroutineScope = rememberCoroutineScope()
    val prefsManager = remember(context) { AppPreferencesManager(context) }
    var categories by remember { mutableStateOf<List<CategoryItem>>(emptyList()) }
    var products by remember { mutableStateOf<List<Product>>(emptyList()) }
    var usersList by remember { mutableStateOf<List<User>>(emptyList()) }

    LaunchedEffect(refreshTrigger) {
        withContext(kotlinx.coroutines.Dispatchers.IO) {
            val cats = dbHelper.getCategories()
            val prods = dbHelper.getAllProducts()
            val users = dbHelper.getAllUsers()
            withContext(kotlinx.coroutines.Dispatchers.Main) {
                categories = cats
                products = prods
                usersList = users
            }
        }
    }
    var editingUser by remember { mutableStateOf<User?>(null) }

    var newUsername by rememberSaveable { mutableStateOf("") }
    var newPassword by rememberSaveable { mutableStateOf("") }
    var newFullName by rememberSaveable { mutableStateOf("") }
    var newRole by rememberSaveable { mutableStateOf("Cashier") }

    var showAddCategoryDialog by rememberSaveable { mutableStateOf(false) }
    var showAddProductDialog by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(addStaffTrigger) {
        if (addStaffTrigger > 0) {
            newUsername = ""
            newPassword = ""
            newFullName = ""
            newRole = "Cashier"
            onSettingsSubScreenChange("ADD_USER")
        }
    }

    LaunchedEffect(addCategoryTrigger) {
        if (addCategoryTrigger > 0) {
            showAddCategoryDialog = true
        }
    }

    LaunchedEffect(addProductTrigger) {
        if (addProductTrigger > 0) {
            showAddProductDialog = true
        }
    }

    var editingCategory by remember { mutableStateOf<CategoryItem?>(null) }
    var pendingDeleteCategory by remember { mutableStateOf<CategoryItem?>(null) }
    var pendingDeleteProduct by remember { mutableStateOf<Product?>(null) }
    var pendingDeleteUser by remember { mutableStateOf<User?>(null) }
    var editingProduct by remember { mutableStateOf<Product?>(null) }
    var autoBackupEnabled by rememberSaveable { mutableStateOf(prefsManager.isAutoBackupEnabled()) }

    var cloudSyncEnabled by rememberSaveable { mutableStateOf(prefsManager.isCloudSyncEnabled()) }
    var serverBaseUrlInput by rememberSaveable { mutableStateOf(prefsManager.getServerBaseUrl()) }
    var terminalIdInput by rememberSaveable { mutableStateOf(prefsManager.getTerminalId()) }
    var storeIdInput by rememberSaveable { mutableStateOf(prefsManager.getStoreId()) }
    var authTokenInput by rememberSaveable { mutableStateOf(prefsManager.getAuthSecretToken()) }
    var syncFreqInput by rememberSaveable { mutableStateOf(prefsManager.getSyncFrequency()) }

    val settingsSubScreenStateDelegate = remember(settingsSubScreenState, onSettingsSubScreenChange) {
        object : androidx.compose.runtime.MutableState<String> {
            override var value: String
                get() = settingsSubScreenState
                set(v) { onSettingsSubScreenChange(v) }
            override fun component1(): String = value
            override fun component2(): (String) -> Unit = { value = it }
        }
    }
    var settingsSubScreen by settingsSubScreenStateDelegate

    var isProductManagementExpanded by rememberSaveable { mutableStateOf(false) }
    var isSpecificExportExpanded by rememberSaveable { mutableStateOf(false) }
    var productSettingsSearchQuery by rememberSaveable { mutableStateOf("") }
    var productSettingsCategoryFilter by rememberSaveable { mutableStateOf("All") }

    var draggedCategoryId by remember { mutableStateOf<Int?>(null) }
    var totalDragYDp by remember { mutableFloatStateOf(0f) }
    var cardSlotHeightDp by remember { mutableFloatStateOf(68f) }
    val categoryScrollState = rememberScrollState()
    var categoryContainerHeightPx by remember { mutableFloatStateOf(0f) }
    var categoryContainerTopInWindowPx by remember { mutableFloatStateOf(0f) }
    var categoryPointerYInWindow by remember { mutableFloatStateOf(-1f) }
    val categoryHandleCoordsMap = remember { mutableMapOf<Int, LayoutCoordinates>() }

    val versionName = remember(context) {
        try {
            context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: "6.0.0"
        } catch (_: Exception) {
            "6.0.0"
        }
    }

    var pendingExportType by rememberSaveable { mutableStateOf("ALL") }
    var exportDateRangeOption by rememberSaveable { mutableStateOf("All Time") }
    var exportStartDate by rememberSaveable { mutableStateOf("") }
    var exportEndDate by rememberSaveable { mutableStateOf("") }

    var updateStatusText by rememberSaveable { mutableStateOf<String?>(null) }
    var isCheckingUpdate by rememberSaveable { mutableStateOf(false) }
    var isDownloadingUpdate by rememberSaveable { mutableStateOf(false) }
    var updateDownloadProgress by rememberSaveable { mutableFloatStateOf(0f) }
    var updateDownloadDetails by rememberSaveable { mutableStateOf<String?>(null) }

    val launchApkInstallerFile: (java.io.File) -> Unit = remember(context) {
        { apkFile ->
            try {
                if (!apkFile.exists() || apkFile.length() <= 0L) {
                    throw IllegalStateException("Update package file is invalid or empty.")
                }
                if (!context.packageManager.canRequestPackageInstalls()) {
                    try {
                        val permissionIntent = Intent(
                            android.provider.Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                            Uri.parse("package:${context.packageName}")
                        )
                        context.startActivity(permissionIntent)
                    } catch (_: Exception) {
                        try {
                            val fallbackIntent = Intent(android.provider.Settings.ACTION_SECURITY_SETTINGS)
                            context.startActivity(fallbackIntent)
                        } catch (_: Exception) {}
                    }
                    Toast.makeText(context, "⚠️ Please allow 'Install unknown apps' permission then retry.", Toast.LENGTH_LONG).show()
                } else {
                    val installUri = FileProvider.getUriForFile(
                        context,
                        "${context.packageName}.fileprovider",
                        apkFile
                    )
                    val installIntent = Intent(Intent.ACTION_VIEW).apply {
                        setDataAndType(installUri, "application/vnd.android.package-archive")
                        flags = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK
                    }
                    context.startActivity(installIntent)
                    onShowNotification("Launching package installer for update...")
                }
            } catch (e: Exception) {
                e.printStackTrace()
                Toast.makeText(context, "❌ Could not open package installer: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
            }
        }
    }

    val pickApkLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let { apkUri ->
            try {
                val cacheFile = java.io.File(context.cacheDir, "update.apk")
                context.contentResolver.openInputStream(apkUri)?.use { input ->
                    java.io.FileOutputStream(cacheFile).use { output ->
                        input.copyTo(output)
                    }
                }
                launchApkInstallerFile(cacheFile)
            } catch (e: Exception) {
                e.printStackTrace()
                Toast.makeText(context, "❌ Could not open package installer: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
            }
        }
    }

    var backupFrequency by rememberSaveable { mutableStateOf(prefsManager.getBackupFrequency()) }
    var backupDayOfWeek by rememberSaveable { mutableStateOf(prefsManager.getBackupDayOfWeek()) }
    var backupDayOfMonth by rememberSaveable { mutableStateOf(prefsManager.getBackupDayOfMonth()) }
    var backupTimeHour by rememberSaveable { mutableStateOf(prefsManager.getBackupTimeHour()) }
    var backupTimeMinute by rememberSaveable { mutableStateOf(prefsManager.getBackupTimeMinute()) }

    var autoBackupFolderUri by rememberSaveable { mutableStateOf(prefsManager.getAutoBackupFolderUri()) }
    var autoBackupFolderName by rememberSaveable { mutableStateOf(prefsManager.getAutoBackupFolderName()) }

    var printerConnectionType by rememberSaveable(settingsSubScreen) { mutableStateOf(prefsManager.getPrinterConnectionType()) }
    var printerIpAddress by rememberSaveable(settingsSubScreen) { mutableStateOf(prefsManager.getPrinterIpAddress()) }
    var printerPortInput by rememberSaveable(settingsSubScreen) { mutableStateOf(prefsManager.getPrinterPort().toString()) }
    var printerBluetoothMac by rememberSaveable(settingsSubScreen) { mutableStateOf(prefsManager.getPrinterBluetoothMac()) }
    var printerBluetoothName by rememberSaveable(settingsSubScreen) { mutableStateOf(prefsManager.getPrinterBluetoothName()) }
    var printerPaperWidth by rememberSaveable(settingsSubScreen) { mutableStateOf(prefsManager.getPrinterPaperWidth()) }
    var printerAutoFallback by rememberSaveable(settingsSubScreen) { mutableStateOf(prefsManager.isPrinterAutoFallbackEnabled()) }

    var receiptStoreName by rememberSaveable(settingsSubScreen) { mutableStateOf(prefsManager.getReceiptStoreName()) }
    var receiptStoreAddress by rememberSaveable(settingsSubScreen) { mutableStateOf(prefsManager.getReceiptStoreAddress()) }
    var receiptFooterNote by rememberSaveable(settingsSubScreen) { mutableStateOf(prefsManager.getReceiptFooterNote()) }
    var receiptQrEnabled by rememberSaveable(settingsSubScreen) { mutableStateOf(prefsManager.isReceiptQrEnabled()) }
    var receiptQrData by rememberSaveable(settingsSubScreen) { mutableStateOf(prefsManager.getReceiptQrData()) }

    var isPrintingTestReceipt by remember { mutableStateOf(false) }
    var pairedBluetoothDevices by remember { mutableStateOf(com.example.infusion_pos.printer.DualReceiptPrinterService.getPairedBluetoothDevices(context)) }

    var wifiConfigMode by rememberSaveable(settingsSubScreen) { mutableStateOf("SCAN") }
    var isScanningWifiPrinters by remember { mutableStateOf(false) }
    var discoveredWifiPrinters by remember { mutableStateOf<List<com.example.infusion_pos.printer.DiscoveredWifiPrinter>>(emptyList()) }

    val syncAndScheduleAutoBackup = {
        prefsManager.saveAutoBackupSettings(
            enabled = autoBackupEnabled,
            folderUri = autoBackupFolderUri,
            folderName = autoBackupFolderName,
            frequency = backupFrequency,
            dayOfWeek = backupDayOfWeek,
            dayOfMonth = backupDayOfMonth,
            timeHour = backupTimeHour,
            timeMinute = backupTimeMinute
        )
        if (autoBackupEnabled) {
            AutoBackupScheduler.scheduleBackup(context)
        } else {
            AutoBackupScheduler.cancelBackup(context)
        }
    }

    val selectBackupFolderLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree()
    ) { treeUri ->
        treeUri?.let { uri ->
            try {
                val takeFlags = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                context.contentResolver.takePersistableUriPermission(uri, takeFlags)

                val pickedDir = DocumentFile.fromTreeUri(context, uri)
                val folderName = pickedDir?.name ?: "Selected Folder"

                autoBackupFolderUri = uri.toString()
                autoBackupFolderName = folderName

                prefsManager.setAutoBackupFolderUri(uri.toString())
                prefsManager.setAutoBackupFolderName(folderName)

                if (autoBackupEnabled) {
                    AutoBackupScheduler.scheduleBackup(context)
                }

                onShowNotification("Backup folder configured: $folderName")
            } catch (e: Exception) {
                e.printStackTrace()
                autoBackupFolderUri = uri.toString()
                autoBackupFolderName = "Backup Folder Selected"
                prefsManager.setAutoBackupFolderUri(uri.toString())
                prefsManager.setAutoBackupFolderName("Backup Folder Selected")
                if (autoBackupEnabled) {
                    AutoBackupScheduler.scheduleBackup(context)
                }
                onShowNotification("Backup folder set!")
            }
        }
    }

    // SAF Launchers for Multi-Format Export (Excel & PDF)
    val exportAllToFolderLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree()
    ) { treeUri ->
        treeUri?.let { uri ->
            try {
                val pickedDir = DocumentFile.fromTreeUri(context, uri)
                if (pickedDir != null && pickedDir.canWrite()) {
                    val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())

                    // 1. Excel (.xlsx) Export
                    val excelFile = pickedDir.createFile("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", "InfusionCafe_POS_Backup_$timestamp.xlsx")
                    excelFile?.uri?.let { u ->
                        context.contentResolver.openOutputStream(u)?.use { out ->
                            dbHelper.exportDatabaseToExcel(out, exportDateRangeOption, exportStartDate, exportEndDate)
                        }
                    }

                    // 2. PDF (.pdf) Export
                    val pdfFile = pickedDir.createFile("application/pdf", "InfusionCafe_POS_Backup_$timestamp.pdf")
                    pdfFile?.uri?.let { u ->
                        context.contentResolver.openOutputStream(u)?.use { out ->
                            dbHelper.exportDatabaseToPdf(out, exportDateRangeOption, exportStartDate, exportEndDate)
                        }
                    }

                    Toast.makeText(context, "✅ Full Backup Exported (Excel & PDF)!", Toast.LENGTH_LONG).show()
                }
            } catch (e: Exception) {
                e.printStackTrace()
                Toast.makeText(context, "❌ Export failed: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
            }
        }
    }

    val createExcelLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
    ) { destinationUri ->
        destinationUri?.let { uri ->
            coroutineScope.launch(kotlinx.coroutines.Dispatchers.IO) {
                try {
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        when (pendingExportType) {
                            "PRODUCTS" -> dbHelper.exportProductsToExcel(out)
                            "INVENTORY" -> dbHelper.exportInventoryToExcel(out)
                            "SALES" -> dbHelper.exportOrderHistoryToExcel(out, exportDateRangeOption, exportStartDate, exportEndDate)
                            else -> dbHelper.exportDatabaseToExcel(out, exportDateRangeOption, exportStartDate, exportEndDate)
                        }
                    }
                    withContext(kotlinx.coroutines.Dispatchers.Main) {
                        Toast.makeText(context, "✅ Excel export saved!", Toast.LENGTH_SHORT).show()
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                    withContext(kotlinx.coroutines.Dispatchers.Main) {
                        Toast.makeText(context, "❌ Excel export failed: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
                    }
                }
            }
        }
    }

    val createPdfLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/pdf")
    ) { destinationUri ->
        destinationUri?.let { uri ->
            coroutineScope.launch(kotlinx.coroutines.Dispatchers.IO) {
                try {
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        when (pendingExportType) {
                            "PRODUCTS" -> dbHelper.exportProductsToPdf(out)
                            "INVENTORY" -> dbHelper.exportInventoryToPdf(out)
                            "SALES" -> dbHelper.exportOrderHistoryToPdf(out, exportDateRangeOption, exportStartDate, exportEndDate)
                            else -> dbHelper.exportDatabaseToPdf(out, exportDateRangeOption, exportStartDate, exportEndDate)
                        }
                    }
                    withContext(kotlinx.coroutines.Dispatchers.Main) {
                        Toast.makeText(context, "✅ PDF report saved!", Toast.LENGTH_SHORT).show()
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                    withContext(kotlinx.coroutines.Dispatchers.Main) {
                        Toast.makeText(context, "❌ PDF export failed: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
                    }
                }
            }
        }
    }

    if (settingsSubScreen == "PRINTER") {
        val printerScope = rememberCoroutineScope()
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding((16 * uiScale).dp),
            verticalArrangement = Arrangement.spacedBy((16 * uiScale).dp)
        ) {
            // Card 1: Connection Type Selector & Dynamic Connection Settings Consolidated
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                modifier = Modifier.fillMaxWidth().clip(com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape)
            ) {
                Column(modifier = Modifier.padding((16 * uiScale).dp), verticalArrangement = Arrangement.spacedBy((12 * uiScale).dp)) {
                    Column {
                        Text(
                            text = "Primary Connection Mode",
                            fontSize = (15 * uiScale).sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height((2 * uiScale).dp))
                        Text(
                            text = "Configure Wi-Fi / LAN (Port 9100) or Bluetooth SPP thermal receipt printer.",
                            fontSize = (12.5 * uiScale).sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy((8 * uiScale).dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FilterChip(
                            selected = printerConnectionType == "WIFI",
                            onClick = { printerConnectionType = "WIFI" },
                            leadingIcon = {
                                Icon(
                                    painter = painterResource(id = R.drawable.wifi),
                                    contentDescription = "Wi-Fi",
                                    tint = if (printerConnectionType == "WIFI") Color.White else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size((18 * uiScale).dp)
                                )
                            },
                            label = {
                                Text(
                                    text = "Wi-Fi / LAN",
                                    fontSize = (13 * uiScale).sp,
                                    fontWeight = if (printerConnectionType == "WIFI") FontWeight.Bold else FontWeight.Medium,
                                    maxLines = 1
                                )
                            },
                            shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape,
                            modifier = Modifier.height((40 * uiScale).dp),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = Color.White,
                                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                labelColor = MaterialTheme.colorScheme.onSurface
                            )
                        )

                        FilterChip(
                            selected = printerConnectionType == "BLUETOOTH",
                            onClick = {
                                printerConnectionType = "BLUETOOTH"
                                pairedBluetoothDevices = com.example.infusion_pos.printer.DualReceiptPrinterService.getPairedBluetoothDevices(context)
                            },
                            leadingIcon = {
                                Icon(
                                    painter = painterResource(id = R.drawable.bluetooth),
                                    contentDescription = "Bluetooth",
                                    tint = if (printerConnectionType == "BLUETOOTH") Color.White else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size((18 * uiScale).dp)
                                )
                            },
                            label = {
                                Text(
                                    text = "Bluetooth (SPP)",
                                    fontSize = (13 * uiScale).sp,
                                    fontWeight = if (printerConnectionType == "BLUETOOTH") FontWeight.Bold else FontWeight.Medium,
                                    maxLines = 1
                                )
                            },
                            shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape,
                            modifier = Modifier.height((40 * uiScale).dp),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = Color.White,
                                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                labelColor = MaterialTheme.colorScheme.onSurface
                            )
                        )
                    }

                    HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                    // Dynamically render active connection configuration inside Card 1
                    if (printerConnectionType == "WIFI") {
                        // Wi-Fi Mode Selector: Scan vs Manual
                        Row(
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy((8 * uiScale).dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            FilterChip(
                                selected = wifiConfigMode == "SCAN",
                                onClick = { wifiConfigMode = "SCAN" },
                                label = { Text("Scan Network Printers", fontSize = (13 * uiScale).sp, fontWeight = if (wifiConfigMode == "SCAN") FontWeight.Bold else FontWeight.Medium, maxLines = 1) },
                                shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape
                            )
                            FilterChip(
                                selected = wifiConfigMode == "MANUAL",
                                onClick = { wifiConfigMode = "MANUAL" },
                                label = { Text("Manual IP & Port", fontSize = (13 * uiScale).sp, fontWeight = if (wifiConfigMode == "MANUAL") FontWeight.Bold else FontWeight.Medium, maxLines = 1) },
                                shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape
                            )
                        }

                        if (wifiConfigMode == "SCAN") {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Discovered Wi-Fi Printers", fontSize = (14 * uiScale).sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)

                                TextButton(
                                    enabled = !isScanningWifiPrinters,
                                    onClick = {
                                        if (isScanningWifiPrinters) return@TextButton
                                        isScanningWifiPrinters = true
                                        onShowNotification("🔍 Scanning local Wi-Fi subnet for printers...")
                                        printerScope.launch {
                                            val found = com.example.infusion_pos.printer.DualReceiptPrinterService.scanLocalNetworkForPrinters(context)
                                            discoveredWifiPrinters = found
                                            isScanningWifiPrinters = false
                                            if (found.isNotEmpty()) {
                                                onShowNotification("✅ Found ${found.size} network thermal printer(s)!")
                                            } else {
                                                onShowNotification("⚠️ No network printers found. Check Wi-Fi connection or try Manual Configuration.")
                                            }
                                        }
                                    }
                                ) {
                                    if (isScanningWifiPrinters) {
                                        CircularProgressIndicator(modifier = Modifier.size((16 * uiScale).dp), strokeWidth = 2.dp)
                                        Spacer(modifier = Modifier.width(6.dp))
                                    }
                                    Text(if (isScanningWifiPrinters) "Scanning..." else "Scan Local Network", fontSize = (13 * uiScale).sp, fontWeight = FontWeight.Bold)
                                }
                            }

                            if (discoveredWifiPrinters.isEmpty()) {
                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    shape = com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape,
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                                ) {
                                    Text(
                                        text = if (isScanningWifiPrinters) "Scanning subnet hosts... Please wait a moment." else "No Wi-Fi thermal printers discovered yet. Tap 'Scan Local Network' or switch to 'Manual IP & Port'.",
                                        fontSize = (12.5 * uiScale).sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                            } else {
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    discoveredWifiPrinters.forEach { printer ->
                                        val isSelected = printerIpAddress == printer.ipAddress && printerPortInput == printer.port.toString()
                                        Surface(
                                            color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                                            shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape,
                                            border = BorderStroke(
                                                width = if (isSelected) 2.dp else 1.dp,
                                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                            ),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable {
                                                    printerIpAddress = printer.ipAddress
                                                    printerPortInput = printer.port.toString()
                                                }
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(printer.displayName, fontSize = (14 * uiScale).sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                                                    Text("${printer.ipAddress}:${printer.port}", fontSize = (12 * uiScale).sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                }
                                                RadioButton(
                                                    selected = isSelected,
                                                    onClick = {
                                                        printerIpAddress = printer.ipAddress
                                                        printerPortInput = printer.port.toString()
                                                    }
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        } else {
                            OutlinedTextField(
                                value = printerIpAddress,
                                onValueChange = { printerIpAddress = it },
                                label = { Text("Printer IP Address", fontSize = (13 * uiScale).sp) },
                                placeholder = { Text("e.g. 192.168.1.100", fontSize = (13 * uiScale).sp) },
                                singleLine = true,
                                shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape,
                                textStyle = TextStyle(fontSize = (14.5 * uiScale).sp, color = MaterialTheme.colorScheme.onSurface),
                                modifier = Modifier.fillMaxWidth()
                            )

                            OutlinedTextField(
                                value = printerPortInput,
                                onValueChange = { printerPortInput = it },
                                label = { Text("Port (Default 9100)", fontSize = (13 * uiScale).sp) },
                                placeholder = { Text("9100", fontSize = (13 * uiScale).sp) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape,
                                textStyle = TextStyle(fontSize = (14.5 * uiScale).sp, color = MaterialTheme.colorScheme.onSurface),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    } else {
                        // Bluetooth Configuration Section
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Paired Bluetooth Printers",
                                fontSize = (14 * uiScale).sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            TextButton(
                                onClick = {
                                    pairedBluetoothDevices = com.example.infusion_pos.printer.DualReceiptPrinterService.getPairedBluetoothDevices(context)
                                    onShowNotification("Found ${pairedBluetoothDevices.size} paired Bluetooth devices.")
                                }
                            ) {
                                Text("Refresh List", fontSize = (13 * uiScale).sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        if (pairedBluetoothDevices.isEmpty()) {
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                shape = com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape,
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                            ) {
                                Text(
                                    text = "No paired Bluetooth devices found. Please pair your Bluetooth thermal printer in Android Bluetooth Settings first.",
                                    fontSize = (12.5 * uiScale).sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                pairedBluetoothDevices.forEach { dev ->
                                    val isSelected = printerBluetoothMac == dev.address
                                    Surface(
                                        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                                        shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape,
                                        border = BorderStroke(
                                            width = if (isSelected) 2.dp else 1.dp,
                                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                printerBluetoothMac = dev.address
                                                printerBluetoothName = dev.name
                                            }
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(dev.name, fontSize = (14 * uiScale).sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                                                Text(dev.address, fontSize = (12 * uiScale).sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            }
                                            RadioButton(
                                                selected = isSelected,
                                                onClick = {
                                                    printerBluetoothMac = dev.address
                                                    printerBluetoothName = dev.name
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Card 2: Receipt Paper Format & Behavior (Consolidated Paper Width & Auto-Fallback Toggle)
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                modifier = Modifier.fillMaxWidth().clip(com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape)
            ) {
                Column(modifier = Modifier.padding((16 * uiScale).dp), verticalArrangement = Arrangement.spacedBy((14 * uiScale).dp)) {
                    Text(
                        text = "Receipt Paper Format & Behavior",
                        fontSize = (15 * uiScale).sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    // Paper Width Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Paper Width", fontSize = (14 * uiScale).sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                            Text("58mm (32 chars) vs 80mm (48 chars)", fontSize = (12 * uiScale).sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            FilterChip(
                                selected = printerPaperWidth == "58mm",
                                onClick = { printerPaperWidth = "58mm" },
                                label = { Text("58mm", fontSize = (13 * uiScale).sp, fontWeight = FontWeight.Bold) },
                                shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape
                            )
                            FilterChip(
                                selected = printerPaperWidth == "80mm",
                                onClick = { printerPaperWidth = "80mm" },
                                label = { Text("80mm", fontSize = (13 * uiScale).sp, fontWeight = FontWeight.Bold) },
                                shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape
                            )
                        }
                    }

                    HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                    // Auto Fallback Toggle Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Auto-fallback to secondary connection", fontSize = (14 * uiScale).sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text("Attempt secondary channel (Wi-Fi ↔ Bluetooth) if primary fails.", fontSize = (12 * uiScale).sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(
                            checked = printerAutoFallback,
                            onCheckedChange = { printerAutoFallback = it }
                        )
                    }
                }
            }

            // Card 3: Receipt Header, Address & Page QR Code Customization
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                modifier = Modifier.fillMaxWidth().clip(com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape)
            ) {
                Column(modifier = Modifier.padding((16 * uiScale).dp), verticalArrangement = Arrangement.spacedBy((12 * uiScale).dp)) {
                    Text(
                        text = "Receipt Header, Address & Page QR Code Customization",
                        fontSize = (15 * uiScale).sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    OutlinedTextField(
                        value = receiptStoreName,
                        onValueChange = { receiptStoreName = it },
                        label = { Text("Store Name on Receipt", fontSize = (12.5 * uiScale).sp) },
                        singleLine = true,
                        shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape,
                        textStyle = TextStyle(fontSize = (13 * uiScale).sp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = receiptStoreAddress,
                        onValueChange = { receiptStoreAddress = it },
                        label = { Text("Store Address / Sub-header", fontSize = (12.5 * uiScale).sp) },
                        singleLine = false,
                        maxLines = 2,
                        shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape,
                        textStyle = TextStyle(fontSize = (13 * uiScale).sp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = receiptFooterNote,
                        onValueChange = { receiptFooterNote = it },
                        label = { Text("Receipt Footer Note", fontSize = (12.5 * uiScale).sp) },
                        singleLine = false,
                        maxLines = 2,
                        shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape,
                        textStyle = TextStyle(fontSize = (13 * uiScale).sp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Print QR Code on Receipt", fontSize = (14 * uiScale).sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text("Include scannable QR code for Facebook Page, Website or Feedback", fontSize = (12 * uiScale).sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(
                            checked = receiptQrEnabled,
                            onCheckedChange = { receiptQrEnabled = it }
                        )
                    }

                    if (receiptQrEnabled) {
                        OutlinedTextField(
                            value = receiptQrData,
                            onValueChange = { receiptQrData = it },
                            label = { Text("QR Code URL / Page Link", fontSize = (12.5 * uiScale).sp) },
                            singleLine = true,
                            shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape,
                            textStyle = TextStyle(fontSize = (13 * uiScale).sp),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            // Action Footer Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy((10 * uiScale).dp)
            ) {
                OutlinedButton(
                    onClick = {
                        if (isPrintingTestReceipt) return@OutlinedButton
                        isPrintingTestReceipt = true

                        val port = printerPortInput.toIntOrNull() ?: 9100
                        prefsManager.savePrinterConfig(
                            connectionType = printerConnectionType,
                            ipAddress = printerIpAddress,
                            port = port,
                            bluetoothMac = printerBluetoothMac,
                            bluetoothName = printerBluetoothName,
                            paperWidth = printerPaperWidth,
                            autoFallbackEnabled = printerAutoFallback
                        )
                        prefsManager.saveReceiptCustomizationConfig(
                            storeName = receiptStoreName,
                            storeAddress = receiptStoreAddress,
                            footerNote = receiptFooterNote,
                            qrEnabled = receiptQrEnabled,
                            qrData = receiptQrData
                        )

                        printerScope.launch {
                            onShowNotification("Sending Test Receipt to printer...")
                            val result = com.example.infusion_pos.printer.DualReceiptPrinterService.printTestReceipt(context, prefsManager)
                            isPrintingTestReceipt = false
                            if (result.success) {
                                onShowNotification("✅ Test Receipt printed successfully via ${result.usedConnectionType?.name}!")
                            } else {
                                onShowNotification("❌ Test Print Failed: ${result.errorMessage}")
                            }
                        }
                    },
                    enabled = !isPrintingTestReceipt,
                    modifier = Modifier.weight(1f).height((48 * uiScale).dp),
                    shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy((6 * uiScale).dp)) {
                        Icon(
                            painter = painterResource(id = R.drawable.print),
                            contentDescription = "Test Print",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size((18 * uiScale).dp)
                        )
                        Text(if (isPrintingTestReceipt) "Printing..." else "Test Print", fontSize = (14 * uiScale).sp, fontWeight = FontWeight.Bold)
                    }
                }

                Button(
                    onClick = {
                        val port = printerPortInput.toIntOrNull() ?: 9100
                        prefsManager.savePrinterConfig(
                            connectionType = printerConnectionType,
                            ipAddress = printerIpAddress,
                            port = port,
                            bluetoothMac = printerBluetoothMac,
                            bluetoothName = printerBluetoothName,
                            paperWidth = printerPaperWidth,
                            autoFallbackEnabled = printerAutoFallback
                        )
                        prefsManager.saveReceiptCustomizationConfig(
                            storeName = receiptStoreName,
                            storeAddress = receiptStoreAddress,
                            footerNote = receiptFooterNote,
                            qrEnabled = receiptQrEnabled,
                            qrData = receiptQrData
                        )
                        onShowNotification("✅ Thermal printer & receipt customization settings saved!")
                        settingsSubScreen = "CONNECTIONS"
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape,
                    modifier = Modifier.weight(1f).height((48 * uiScale).dp)
                ) {
                    Text("Save Settings", color = Color.White, fontSize = (14.5 * uiScale).sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    } else if (settingsSubScreen == "PRODUCT_HUB") {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding((16 * uiScale).dp),
            verticalArrangement = Arrangement.spacedBy((12 * uiScale).dp)
        ) {
            // Category Management
            Card(
                shape = OneUiTokens.FocusBlockShape,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(OneUiTokens.FocusBlockShape)
                    .clickable { settingsSubScreen = "CATEGORIES" }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding((16 * uiScale).dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        SettingsIconBadge(
                            painter = painterResource(id = R.drawable.lists),
                            contentDescription = "Category Management",
                            iconColor = MaterialTheme.colorScheme.primary,
                            uiScale = uiScale
                        )
                        Spacer(modifier = Modifier.width((16 * uiScale).dp))
                        Column {
                            Text(
                                text = "Category Management",
                                fontSize = (15.5 * uiScale).sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height((3 * uiScale).dp))
                            Text(
                                text = "${categories.size} categories configured • Drag to reorder",
                                fontSize = (12.5 * uiScale).sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Icon(
                        painter = painterResource(id = R.drawable.expand),
                        contentDescription = "Open",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size((20 * uiScale).dp)
                    )
                }
            }

            // Product Management
            Card(
                shape = OneUiTokens.FocusBlockShape,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(OneUiTokens.FocusBlockShape)
                    .clickable { settingsSubScreen = "PRODUCTS" }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding((16 * uiScale).dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        SettingsIconBadge(
                            painter = painterResource(id = R.drawable.product_management),
                            contentDescription = "Product Management",
                            iconColor = Color(0xFFFB8C00),
                            uiScale = uiScale
                        )
                        Spacer(modifier = Modifier.width((16 * uiScale).dp))
                        Column {
                            Text(
                                text = "Product Management",
                                fontSize = (15.5 * uiScale).sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height((3 * uiScale).dp))
                            Text(
                                text = "${products.size} menu products • Hot/Iced prices",
                                fontSize = (12.5 * uiScale).sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Icon(
                        painter = painterResource(id = R.drawable.expand),
                        contentDescription = "Open",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size((20 * uiScale).dp)
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = { settingsSubScreen = "MAIN" },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                shape = OneUiTokens.PillShape,
                modifier = Modifier
                    .fillMaxWidth()
                    .height((48 * uiScale).dp)
                    .shadow(elevation = (2 * uiScale).dp, shape = OneUiTokens.PillShape)
            ) {
                Text("Done", color = Color.White, fontSize = (15 * uiScale).sp, fontWeight = FontWeight.Bold)
            }
        }
    } else if (settingsSubScreen == "CATEGORIES") {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding((16 * uiScale).dp)
        ) {

            val localDensity = LocalDensity.current
            LaunchedEffect(draggedCategoryId) {
                if (draggedCategoryId == null) return@LaunchedEffect
                val densityVal = localDensity.density
                while (isActive && draggedCategoryId != null) {
                    if (categoryContainerHeightPx > 0f && categoryPointerYInWindow >= 0f) {
                        val pointerYInViewport = categoryPointerYInWindow - categoryContainerTopInWindowPx
                        val edgeZonePx = 100f * uiScale * densityVal
                        val maxStepPx = 14f * uiScale * densityVal

                        val scrollDeltaPx = when {
                            pointerYInViewport > (categoryContainerHeightPx - edgeZonePx) && categoryScrollState.value < categoryScrollState.maxValue -> {
                                val ratio = ((pointerYInViewport - (categoryContainerHeightPx - edgeZonePx)) / edgeZonePx).coerceIn(0.2f, 1.5f)
                                maxStepPx * ratio
                            }
                            pointerYInViewport < edgeZonePx && categoryScrollState.value > 0 -> {
                                val ratio = ((edgeZonePx - pointerYInViewport) / edgeZonePx).coerceIn(0.2f, 1.5f)
                                -(maxStepPx * ratio)
                            }
                            else -> 0f
                        }

                        if (scrollDeltaPx != 0f) {
                            val prevScroll = categoryScrollState.value
                            categoryScrollState.scrollBy(scrollDeltaPx)
                            val actualScrolled = (categoryScrollState.value - prevScroll).toFloat()
                            if (actualScrolled != 0f) {
                                totalDragYDp += actualScrolled / densityVal
                            }
                        }
                    }
                    delay(16)
                }
            }

            val draggedIndex = remember(draggedCategoryId, categories) {
                categories.indexOfFirst { it.id == draggedCategoryId }
            }

            val targetIndex = if (draggedIndex != -1) {
                val slotOffset = (totalDragYDp / cardSlotHeightDp).roundToInt()
                (draggedIndex + slotOffset).coerceIn(0, categories.size - 1)
            } else -1

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .onGloballyPositioned { coordinates ->
                        categoryContainerHeightPx = coordinates.size.height.toFloat()
                        categoryContainerTopInWindowPx = coordinates.positionInWindow().y
                    }
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(categoryScrollState),
                    verticalArrangement = Arrangement.spacedBy((6 * uiScale).dp)
                ) {
                    categories.forEachIndexed { index, cat ->
                        key(cat.id) {
                            val isBeingDragged = draggedCategoryId == cat.id

                            val itemOffsetY = when {
                                isBeingDragged -> totalDragYDp.dp
                                draggedIndex != -1 && index > draggedIndex && index <= targetIndex -> (-cardSlotHeightDp).dp
                                draggedIndex != -1 && index < draggedIndex && index >= targetIndex -> cardSlotHeightDp.dp
                                else -> 0.dp
                            }

                            val displayPos = when {
                                isBeingDragged -> targetIndex + 1
                                draggedIndex != -1 && index > draggedIndex && index <= targetIndex -> index
                                draggedIndex != -1 && index < draggedIndex && index >= targetIndex -> index + 2
                                else -> index + 1
                            }

                            Card(
                                shape = com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape,
                                border = BorderStroke(
                                    width = if (isBeingDragged) 2.dp else 1.dp,
                                    color = if (isBeingDragged) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                ),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isBeingDragged) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
                                ),
                                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .zIndex(if (isBeingDragged) 10f else 1f)
                                    .offset(y = itemOffsetY)
                                    .clip(com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape)
                                    .onGloballyPositioned { coordinates ->
                                        if (coordinates.size.height > 0) {
                                            val currentDensity = localDensity.density
                                            val hDp = coordinates.size.height / currentDensity
                                            val spacingDp = 6f * uiScale
                                            val totalSlotDp = hDp + spacingDp
                                            if (abs(totalSlotDp - cardSlotHeightDp) > 1f) {
                                                cardSlotHeightDp = totalSlotDp
                                            }
                                        }
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = (16 * uiScale).dp, vertical = (14 * uiScale).dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "$displayPos. ${cat.name}",
                                        fontSize = (15 * uiScale).sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.weight(1f)
                                    )

                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy((6 * uiScale).dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        IconButton(
                                            onClick = { editingCategory = cat },
                                            modifier = Modifier.size((28 * uiScale).dp)
                                        ) {
                                            Icon(
                                                painter = painterResource(id = R.drawable.edit),
                                                contentDescription = "Edit Category",
                                                tint = PaletteAmber,
                                                modifier = Modifier.size((16 * uiScale).dp)
                                            )
                                        }

                                        IconButton(
                                            onClick = { pendingDeleteCategory = cat; SoundManager(ctx).vibrateDevice() },
                                            modifier = Modifier.size((28 * uiScale).dp)
                                        ) {
                                            Icon(
                                                painter = painterResource(id = R.drawable.delete),
                                                contentDescription = "Delete Category",
                                                tint = PaletteRed,
                                                modifier = Modifier.size((16 * uiScale).dp)
                                            )
                                        }

                                        Box(
                                            modifier = Modifier
                                                .padding(start = 6.dp)
                                                .onGloballyPositioned { categoryHandleCoordsMap[cat.id] = it }
                                                .pointerInput(cat.id) {
                                                    detectDragGestures(
                                                        onDragStart = { offset ->
                                                            draggedCategoryId = cat.id
                                                            totalDragYDp = 0f
                                                            val hCoords = categoryHandleCoordsMap[cat.id]
                                                            categoryPointerYInWindow = if (hCoords != null && hCoords.isAttached) {
                                                                hCoords.positionInWindow().y + offset.y
                                                            } else {
                                                                categoryContainerTopInWindowPx + (cardSlotHeightDp * index * density)
                                                            }
                                                        },
                                                        onDrag = { change, dragAmount ->
                                                            change.consume()
                                                            totalDragYDp += dragAmount.y / density
                                                            categoryPointerYInWindow += dragAmount.y
                                                        },
                                                        onDragEnd = {
                                                            val dIdx = categories.indexOfFirst { it.id == draggedCategoryId }
                                                            if (dIdx != -1) {
                                                                val sOffset = (totalDragYDp / cardSlotHeightDp).roundToInt()
                                                                val tIdx = (dIdx + sOffset).coerceIn(0, categories.size - 1)
                                                                if (dIdx != tIdx) {
                                                                    val mutableList = categories.toMutableList()
                                                                    val itemToMove = mutableList.removeAt(dIdx)
                                                                    mutableList.add(tIdx, itemToMove)
                                                                    categories = mutableList
                                                                    dbHelper.updateCategoryOrder(mutableList)
                                                                    products = dbHelper.getAllProducts()
                                                                }
                                                            }
                                                            draggedCategoryId = null
                                                            totalDragYDp = 0f
                                                            categoryPointerYInWindow = -1f
                                                        },
                                                        onDragCancel = {
                                                            val dIdx = categories.indexOfFirst { it.id == draggedCategoryId }
                                                            if (dIdx != -1) {
                                                                val sOffset = (totalDragYDp / cardSlotHeightDp).roundToInt()
                                                                val tIdx = (dIdx + sOffset).coerceIn(0, categories.size - 1)
                                                                if (dIdx != tIdx) {
                                                                    val mutableList = categories.toMutableList()
                                                                    val itemToMove = mutableList.removeAt(dIdx)
                                                                    mutableList.add(tIdx, itemToMove)
                                                                    categories = mutableList
                                                                    dbHelper.updateCategoryOrder(mutableList)
                                                                    products = dbHelper.getAllProducts()
                                                                }
                                                            }
                                                            draggedCategoryId = null
                                                            totalDragYDp = 0f
                                                            categoryPointerYInWindow = -1f
                                                        }
                                                    )
                                                }
                                                .padding(horizontal = 8.dp, vertical = 4.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                painter = painterResource(id = R.drawable.drag_indicator),
                                                contentDescription = "Drag to reorder",
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size((20 * uiScale).dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height((32 * uiScale).dp))
                }
            }
        }

        if (showAddCategoryDialog) {
            var catNameInput by rememberSaveable { mutableStateOf("") }
            AlertDialog(
                onDismissRequest = { showAddCategoryDialog = false },
                containerColor = MaterialTheme.colorScheme.surface,
                shape = com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape,
                modifier = Modifier.widthIn(min = (280 * uiScale).dp, max = (420 * uiScale).dp).wrapContentHeight().clip(com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape),
                title = { Text("Add New Category", fontSize = (16 * uiScale).sp, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold) },
                text = {
                    Column(
                        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = catNameInput,
                            onValueChange = { catNameInput = it },
                            label = { Text("Category Name") },
                            placeholder = { Text("e.g. Cold Brews") },
                            singleLine = true,
                            shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape,
                            textStyle = TextStyle(fontSize = (13 * uiScale).sp),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (catNameInput.isNotBlank()) {
                                val addedCat = catNameInput.trim()
                                dbHelper.addCategory(addedCat)
                                categories = dbHelper.getCategories()
                                showAddCategoryDialog = false
                                onShowNotification("Category '$addedCat' added!")
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape
                    ) { Text("Add Category", color = Color.White, fontWeight = FontWeight.Bold) }
                },
                dismissButton = { TextButton(onClick = { showAddCategoryDialog = false }) { Text("Cancel", color = MaterialTheme.colorScheme.onSurface) } }
            )
        }

        editingCategory?.let { cat ->
            var editCatName by rememberSaveable { mutableStateOf(cat.name) }
            AlertDialog(
                onDismissRequest = { editingCategory = null },
                containerColor = MaterialTheme.colorScheme.surface,
                shape = com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape,
                modifier = Modifier.widthIn(min = (280 * uiScale).dp, max = (420 * uiScale).dp).wrapContentHeight().clip(com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape),
                title = { Text("Edit Category Name", fontSize = (16 * uiScale).sp, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold) },
                text = {
                    Column(
                        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = editCatName,
                            onValueChange = { editCatName = it },
                            label = { Text("Category Name") },
                            singleLine = true,
                            shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape,
                            textStyle = TextStyle(fontSize = (13 * uiScale).sp),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (editCatName.isNotBlank()) {
                                val updatedCat = editCatName.trim()
                                dbHelper.updateCategoryName(cat.id, cat.name, updatedCat)
                                categories = dbHelper.getCategories()
                                products = dbHelper.getAllProducts()
                                editingCategory = null
                                onShowNotification("Category '$updatedCat' updated!")
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = PaletteAmber),
                        shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape
                    ) { Text("Save", color = Color.White, fontWeight = FontWeight.Bold) }
                },
                dismissButton = { TextButton(onClick = { editingCategory = null }) { Text("Cancel", color = MaterialTheme.colorScheme.onSurface) } }
            )
        }

        pendingDeleteCategory?.let { cat ->
            AlertDialog(
                onDismissRequest = { pendingDeleteCategory = null },
                containerColor = MaterialTheme.colorScheme.surface,
                shape = com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape,
                modifier = Modifier.widthIn(min = (280 * uiScale).dp, max = (400 * uiScale).dp).wrapContentHeight().clip(com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape),
                title = {
                    Text(
                        "Move to Recycle Bin?",
                        fontSize = (16 * uiScale).sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold
                    )
                },
                text = {
                    Text(
                        "Are you sure you want to move category \"${cat.name}\" to the Recycle Bin? Products under this category will become 'Uncategorized'. You can restore it later from Settings → Recycle Bin.",
                        fontSize = (13 * uiScale).sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            val deletedCat = cat.name
                            dbHelper.deleteCategory(cat.id, cat.name)
                            categories = dbHelper.getCategories()
                            products = dbHelper.getAllProducts()
                            pendingDeleteCategory = null
                            onShowNotification("Category '$deletedCat' moved to Recycle Bin!")
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = PaletteRed),
                        shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape
                    ) {
                        Text("Move to Bin", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { pendingDeleteCategory = null }) {
                        Text("Cancel", color = MaterialTheme.colorScheme.onSurface)
                    }
                }
            )
        }
    } else if (settingsSubScreen == "PRODUCTS") {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = (16 * uiScale).dp, end = (16 * uiScale).dp, top = (4 * uiScale).dp, bottom = (16 * uiScale).dp)
        ) {
            val availableCategoryNames = remember(categories, products) {
                val list = mutableListOf("All")
                val configuredCats = categories.map { it.name }
                val extraCats = products.map { it.category }.distinct()
                (configuredCats + extraCats).forEach { cat ->
                    if (cat.isNotBlank() && !list.contains(cat)) {
                        list.add(cat)
                    }
                }
                list
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = (8 * uiScale).dp)
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy((8 * uiScale).dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                PosSearchBar(
                    query = productSettingsSearchQuery,
                    onQueryChange = { productSettingsSearchQuery = it },
                    placeholderText = "Search...",
                    uiScale = uiScale,
                    modifier = Modifier.width((220 * uiScale).dp)
                )

                availableCategoryNames.forEach { catName ->
                    val count = if (catName == "All") {
                        products.size
                    } else {
                        products.count { it.category.equals(catName, ignoreCase = true) }
                    }
                    val isSel = (productSettingsCategoryFilter == catName)
                    val labelText = if (catName == "All") "All ($count)" else "$catName ($count)"

                    Surface(
                        onClick = { productSettingsCategoryFilter = catName },
                        shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape,
                        color = if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(1.dp, if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .height((38 * uiScale).dp)
                                .padding(horizontal = (14 * uiScale).dp)
                        ) {
                            Text(
                                text = labelText,
                                fontSize = (13 * uiScale).sp,
                                fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSel) Color.White else MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height((10 * uiScale).dp))

            val filteredSettingsProducts = remember(products, productSettingsSearchQuery, productSettingsCategoryFilter) {
                products.filter { p ->
                    val matchesCat = (productSettingsCategoryFilter == "All" || p.category.equals(productSettingsCategoryFilter, ignoreCase = true))
                    val matchesQuery = productSettingsSearchQuery.isBlank() ||
                            p.name.contains(productSettingsSearchQuery, ignoreCase = true) ||
                            p.category.contains(productSettingsSearchQuery, ignoreCase = true)
                    matchesCat && matchesQuery
                }
            }

            if (filteredSettingsProducts.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy((6 * uiScale).dp)
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.inventory),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                            modifier = Modifier.size((40 * uiScale).dp)
                        )
                        Text(
                            text = if (productSettingsCategoryFilter != "All") "No products in '$productSettingsCategoryFilter'" else "No matching products found",
                            fontSize = (14 * uiScale).sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (productSettingsCategoryFilter != "All" || productSettingsSearchQuery.isNotBlank()) {
                            TextButton(onClick = {
                                productSettingsCategoryFilter = "All"
                                productSettingsSearchQuery = ""
                            }) {
                                Text("Clear Filters", fontSize = (13 * uiScale).sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            } else {

            LazyColumn(
                modifier = Modifier.fillMaxSize().weight(1f),
                verticalArrangement = Arrangement.spacedBy((6 * uiScale).dp)
            ) {
                items(filteredSettingsProducts, key = { it.id }, contentType = { "settings_product_row" }) { prod ->
                    Card(
                        shape = com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                        modifier = Modifier.fillMaxWidth().clip(com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = (16 * uiScale).dp, vertical = (14 * uiScale).dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = prod.name, fontSize = (15 * uiScale).sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                                val priceStr = if (prod.hotPrice > 0 && prod.icedPrice > 0) "Hot: ₱${prod.hotPrice.toInt()} | Iced: ₱${prod.icedPrice.toInt()}" else "Price: ₱${(if (prod.hotPrice > 0) prod.hotPrice else prod.icedPrice).toInt()}"
                                Text(text = "${prod.category} — $priceStr", fontSize = (13 * uiScale).sp, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Normal)
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy((6 * uiScale).dp), verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = { editingProduct = prod },
                                    modifier = Modifier.size((28 * uiScale).dp)
                                ) {
                                    Icon(
                                        painter = painterResource(id = R.drawable.edit),
                                        contentDescription = "Edit Product",
                                        tint = PaletteAmber,
                                        modifier = Modifier.size((16 * uiScale).dp)
                                    )
                                }
                                IconButton(
                                    onClick = { pendingDeleteProduct = prod; SoundManager(ctx).vibrateDevice() },
                                    modifier = Modifier.size((28 * uiScale).dp)
                                ) {
                                    Icon(
                                        painter = painterResource(id = R.drawable.delete),
                                        contentDescription = "Delete Product",
                                        tint = PaletteRed,
                                        modifier = Modifier.size((16 * uiScale).dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
            }
        }

        if (showAddProductDialog) {
            var nameInput by rememberSaveable { mutableStateOf("") }
            var hotPriceInput by rememberSaveable { mutableStateOf("") }
            var icedPriceInput by rememberSaveable { mutableStateOf("") }
            var selectedCat by rememberSaveable { mutableStateOf(categories.firstOrNull()?.name ?: "Classic Coffee") }
            var dropdownExpanded by rememberSaveable { mutableStateOf(false) }
            var addProductError by remember { mutableStateOf<String?>(null) }

            AlertDialog(
                onDismissRequest = { showAddProductDialog = false },
                containerColor = MaterialTheme.colorScheme.surface,
                shape = com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape,
                modifier = Modifier.widthIn(min = (280 * uiScale).dp, max = (420 * uiScale).dp).wrapContentHeight().clip(com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape),
                title = { Text("Add New Product", fontSize = (16 * uiScale).sp, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (addProductError != null) {
                            Text(
                                text = addProductError!!,
                                color = PaletteRed,
                                fontSize = (12 * uiScale).sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        OutlinedTextField(
                            value = nameInput,
                            onValueChange = {
                                nameInput = it
                                addProductError = null
                            },
                            label = { Text("Product Name") },
                            placeholder = { Text("e.g. Caramel Latte") },
                            singleLine = true,
                            shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape,
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = hotPriceInput,
                            onValueChange = {
                                hotPriceInput = it
                                addProductError = null
                            },
                            label = { Text("Hot Price (₱)") },
                            placeholder = { Text("e.g. 100") },
                            singleLine = true,
                            shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape,
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = icedPriceInput,
                            onValueChange = {
                                icedPriceInput = it
                                addProductError = null
                            },
                            label = { Text("Iced / Single Price (₱)") },
                            placeholder = { Text("e.g. 120") },
                            singleLine = true,
                            shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape,
                            modifier = Modifier.fillMaxWidth()
                        )

                        ExposedDropdownMenuBox(
                            expanded = dropdownExpanded,
                            onExpandedChange = { dropdownExpanded = !dropdownExpanded },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedTextField(
                                value = selectedCat,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Category") },
                                shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape,
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = dropdownExpanded) },
                                modifier = Modifier
                                    .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable, enabled = true)
                                    .fillMaxWidth()
                            )
                            ExposedDropdownMenu(
                                expanded = dropdownExpanded,
                                onDismissRequest = { dropdownExpanded = false }
                            ) {
                                categories.forEach { c ->
                                    DropdownMenuItem(
                                        text = { Text(c.name, fontSize = (14 * uiScale).sp, color = MaterialTheme.colorScheme.onSurface) },
                                        onClick = {
                                            selectedCat = c.name
                                            dropdownExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            val hp = hotPriceInput.toDoubleOrNull() ?: 0.0
                            val ip = icedPriceInput.toDoubleOrNull() ?: 0.0
                            if (nameInput.isBlank()) {
                                addProductError = "Please enter a product name."
                            } else if (hp <= 0.0 && ip <= 0.0) {
                                addProductError = "Please enter a valid Hot or Iced price."
                            } else if (products.any { it.name.trim().equals(nameInput.trim(), ignoreCase = true) }) {
                                addProductError = "Product '${nameInput.trim()}' already exists."
                            } else {
                                val addedProd = nameInput.trim()
                                val categoryToUse = if (selectedCat.isNotBlank()) selectedCat else (categories.firstOrNull()?.name ?: "Classic Coffee")
                                dbHelper.addProduct(addedProd, hp, ip, categoryToUse)
                                products = dbHelper.getAllProducts()
                                onRequestRefresh()
                                showAddProductDialog = false
                                onShowNotification("Product '$addedProd' added successfully!")
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape
                    ) { Text("Add Product", color = Color.White, fontWeight = FontWeight.Bold) }
                },
                dismissButton = { TextButton(onClick = { showAddProductDialog = false }) { Text("Cancel", color = MaterialTheme.colorScheme.onSurface) } }
            )
        }

        editingProduct?.let { prod ->
            var editName by rememberSaveable { mutableStateOf(prod.name) }
            var editHotPrice by rememberSaveable { mutableStateOf(if (prod.hotPrice > 0) prod.hotPrice.toString() else "") }
            var editIcedPrice by rememberSaveable { mutableStateOf(if (prod.icedPrice > 0) prod.icedPrice.toString() else "") }
            var editCat by rememberSaveable { mutableStateOf(prod.category) }
            var dropdownExpanded by rememberSaveable { mutableStateOf(false) }

            AlertDialog(
                onDismissRequest = { editingProduct = null },
                containerColor = MaterialTheme.colorScheme.surface,
                shape = com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape,
                modifier = Modifier.widthIn(min = (280 * uiScale).dp, max = (420 * uiScale).dp).wrapContentHeight().clip(com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape),
                title = { Text("Edit ${prod.name}", fontSize = (16 * uiScale).sp, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = editName, onValueChange = { editName = it }, label = { Text("Product Name") }, singleLine = true, shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = editHotPrice, onValueChange = { editHotPrice = it }, label = { Text("Hot Price (₱)") }, singleLine = true, shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = editIcedPrice, onValueChange = { editIcedPrice = it }, label = { Text("Iced / Single Price (₱)") }, singleLine = true, shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape, modifier = Modifier.fillMaxWidth())

                        ExposedDropdownMenuBox(
                            expanded = dropdownExpanded,
                            onExpandedChange = { dropdownExpanded = !dropdownExpanded },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedTextField(
                                value = editCat,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Category") },
                                shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape,
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = dropdownExpanded) },
                                modifier = Modifier
                                    .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable, enabled = true)
                                    .fillMaxWidth()
                            )
                            ExposedDropdownMenu(
                                expanded = dropdownExpanded,
                                onDismissRequest = { dropdownExpanded = false }
                            ) {
                                categories.forEach { c ->
                                    DropdownMenuItem(
                                        text = { Text(c.name, fontSize = (14 * uiScale).sp, color = MaterialTheme.colorScheme.onSurface) },
                                        onClick = {
                                            editCat = c.name
                                            dropdownExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            val hp = editHotPrice.toDoubleOrNull() ?: prod.hotPrice
                            val ip = editIcedPrice.toDoubleOrNull() ?: prod.icedPrice
                            if (editName.isNotBlank()) {
                                val updatedProd = editName.trim()
                                dbHelper.updateProduct(prod.id, updatedProd, hp, ip, editCat)
                                products = dbHelper.getAllProducts()
                                onRequestRefresh()
                                editingProduct = null
                                onShowNotification("Product '$updatedProd' updated!")
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = PaletteAmber),
                        shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape
                    ) { Text("Save", color = Color.White, fontWeight = FontWeight.Bold) }
                },
                dismissButton = { TextButton(onClick = { editingProduct = null }) { Text("Cancel", color = MaterialTheme.colorScheme.onSurface) } }
            )
        }

        pendingDeleteProduct?.let { prod ->
            AlertDialog(
                onDismissRequest = { pendingDeleteProduct = null },
                containerColor = MaterialTheme.colorScheme.surface,
                shape = com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape,
                modifier = Modifier.widthIn(min = (280 * uiScale).dp, max = (400 * uiScale).dp).wrapContentHeight().clip(com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape),
                title = {
                    Text(
                        "Move to Recycle Bin?",
                        fontSize = (16 * uiScale).sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold
                    )
                },
                text = {
                    Text(
                        "Are you sure you want to move \"${prod.name}\" to the Recycle Bin? You can restore it later from Settings → Recycle Bin.",
                        fontSize = (13 * uiScale).sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            val deletedProd = prod.name
                            dbHelper.deleteProduct(prod.id)
                            products = dbHelper.getAllProducts()
                            pendingDeleteProduct = null
                            onShowNotification("Product '$deletedProd' moved to Recycle Bin!")
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = PaletteRed),
                        shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape
                    ) {
                        Text("Move to Bin", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { pendingDeleteProduct = null }) {
                        Text("Cancel", color = MaterialTheme.colorScheme.onSurface)
                    }
                }
            )
        }
    } else if (settingsSubScreen == "CONNECTIONS") {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding((16 * uiScale).dp),
            verticalArrangement = Arrangement.spacedBy((12 * uiScale).dp)
        ) {
            // Card 1: Receipt Thermal Printer
            Card(
                shape = com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape)
                    .clickable { settingsSubScreen = "PRINTER" }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding((14 * uiScale).dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        SettingsIconBadge(
                            painter = painterResource(id = R.drawable.wifi),
                            contentDescription = "Receipt Thermal Printer",
                            iconColor = Color(0xFF1E88E5),
                            uiScale = uiScale
                        )
                        Spacer(modifier = Modifier.width((16 * uiScale).dp))
                        Column {
                            Text("Receipt Thermal Printer", fontSize = (14.5 * uiScale).sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                            Spacer(modifier = Modifier.height((2 * uiScale).dp))
                            val connType = prefsManager.getPrinterConnectionType()
                            val connSummary = if (connType == "BLUETOOTH") {
                                val btName = prefsManager.getPrinterBluetoothName()
                                "Bluetooth ($btName) • ${prefsManager.getPrinterPaperWidth()}"
                            } else {
                                "Wi-Fi (${prefsManager.getPrinterIpAddress()}:${prefsManager.getPrinterPort()}) • ${prefsManager.getPrinterPaperWidth()}"
                            }
                            Text(connSummary, fontSize = (12.5 * uiScale).sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    Icon(
                        painter = painterResource(id = R.drawable.expand),
                        contentDescription = "Open",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size((18 * uiScale).dp)
                    )
                }
            }

            // Card 2: Cloud Sync
            Card(
                shape = com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape)
                    .clickable { settingsSubScreen = "CLOUD_SYNC" }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding((14 * uiScale).dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        SettingsIconBadge(
                            painter = painterResource(id = R.drawable.cloud_sync),
                            contentDescription = "Cloud Sync",
                            iconColor = Color(0xFF039BE5),
                            uiScale = uiScale
                        )
                        Spacer(modifier = Modifier.width((16 * uiScale).dp))
                        Column {
                            Text("Cloud Sync", fontSize = (14.5 * uiScale).sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                            Spacer(modifier = Modifier.height((2 * uiScale).dp))
                            val isCloudOn = prefsManager.isCloudSyncEnabled()
                            val termId = prefsManager.getTerminalId().ifBlank { "TERMINAL_01" }
                            val cloudSummary = if (isCloudOn) "Enabled • $termId" else "Disabled"
                            Text("Configure API server URL, terminal ID & background sync ($cloudSummary)", fontSize = (12.5 * uiScale).sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    Icon(
                        painter = painterResource(id = R.drawable.expand),
                        contentDescription = "Open",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size((18 * uiScale).dp)
                    )
                }
            }
        }
    } else if (settingsSubScreen == "EXPORT") {
        var showMainExportMenu by remember { mutableStateOf(false) }

        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding((16 * uiScale).dp),
                verticalArrangement = Arrangement.spacedBy((16 * uiScale).dp)
            ) {
                // SECTION 1: Manual Data Export (On-Demand) Samsung One UI Card
                val allOrdersPreview = remember(settingsSubScreen) { dbHelper.getOrderHistory() }
                val filteredPreview = remember(allOrdersPreview, exportDateRangeOption, exportStartDate, exportEndDate) {
                    dbHelper.filterOrdersByDateRange(allOrdersPreview, exportDateRangeOption, exportStartDate, exportEndDate)
                }

                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(26.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(26.dp))
                ) {
                    Column(
                        modifier = Modifier.padding((18 * uiScale).dp),
                        verticalArrangement = Arrangement.spacedBy((16 * uiScale).dp)
                    ) {
                        // Title Row with Icon & Pill Badge
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy((10 * uiScale).dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size((36 * uiScale).dp)
                                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        painter = painterResource(id = R.drawable.file_export),
                                        contentDescription = "Export Icon",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size((20 * uiScale).dp)
                                    )
                                }
                                Text(
                                    text = "Reports",
                                    fontSize = (16 * uiScale).sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape
                            ) {
                                Text(
                                    text = "${filteredPreview.size} order(s) selected",
                                    fontSize = (12 * uiScale).sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = (12 * uiScale).dp, vertical = (5 * uiScale).dp)
                                )
                            }
                        }

                        // Date Range Filter Chips
                        Column(verticalArrangement = Arrangement.spacedBy((8 * uiScale).dp)) {
                            Text(
                                text = "Date Range Filter:",
                                fontSize = (12.5 * uiScale).sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy((8 * uiScale).dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                listOf("All Time", "Today", "Last 7 Days", "Last 30 Days", "Last 90 Days", "1 Year", "Custom").forEach { rangeOpt ->
                                    val isSel = exportDateRangeOption == rangeOpt
                                    FilterChip(
                                        selected = isSel,
                                        onClick = { exportDateRangeOption = rangeOpt },
                                        label = {
                                            Text(
                                                text = rangeOpt,
                                                fontSize = (12 * uiScale).sp,
                                                fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium
                                            )
                                        },
                                        shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape,
                                        modifier = Modifier.height((38 * uiScale).dp),
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                                            selectedLabelColor = Color.White,
                                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                            labelColor = MaterialTheme.colorScheme.onSurface
                                        ),
                                        border = null
                                    )
                                }
                            }

                            if (exportDateRangeOption == "Custom") {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(top = (6 * uiScale).dp),
                                    horizontalArrangement = Arrangement.spacedBy((8 * uiScale).dp)
                                ) {
                                    OutlinedTextField(
                                        value = exportStartDate,
                                        onValueChange = { exportStartDate = it },
                                        label = { Text("Start Date", fontSize = (11 * uiScale).sp) },
                                        placeholder = { Text("yyyy-mm-dd") },
                                        singleLine = true,
                                        shape = RoundedCornerShape(16.dp),
                                        trailingIcon = {
                                            IconButton(onClick = {
                                                showDatePicker(context, exportStartDate) { dateStr -> exportStartDate = dateStr }
                                            }) {
                                                Icon(
                                                    painter = painterResource(id = R.drawable.calendar_month),
                                                    contentDescription = "Pick Start Date",
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size((18 * uiScale).dp)
                                                )
                                            }
                                        },
                                        modifier = Modifier.weight(1f)
                                    )

                                    OutlinedTextField(
                                        value = exportEndDate,
                                        onValueChange = { exportEndDate = it },
                                        label = { Text("End Date", fontSize = (11 * uiScale).sp) },
                                        placeholder = { Text("yyyy-mm-dd") },
                                        singleLine = true,
                                        shape = RoundedCornerShape(16.dp),
                                        trailingIcon = {
                                            IconButton(onClick = {
                                                showDatePicker(context, exportEndDate) { dateStr -> exportEndDate = dateStr }
                                            }) {
                                                Icon(
                                                    painter = painterResource(id = R.drawable.calendar_month),
                                                    contentDescription = "Pick End Date",
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size((18 * uiScale).dp)
                                                )
                                            }
                                        },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }

                        HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                        // Main Export Action Button & Dropdown Menu
                        Box(modifier = Modifier.fillMaxWidth()) {
                            Button(
                                onClick = { showMainExportMenu = true },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height((50 * uiScale).dp)
                                    .shadow(elevation = (3 * uiScale).dp, shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        painter = painterResource(id = R.drawable.file_export),
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size((18 * uiScale).dp)
                                    )
                                    Spacer(modifier = Modifier.width((8 * uiScale).dp))
                                    Text("Export Reports & Data", fontSize = (15 * uiScale).sp, color = Color.White, fontWeight = FontWeight.Bold)
                                    Spacer(modifier = Modifier.width((8 * uiScale).dp))
                                    Icon(
                                        painter = painterResource(id = R.drawable.expand),
                                        contentDescription = "Options",
                                        tint = Color.White,
                                        modifier = Modifier.size((14 * uiScale).dp)
                                    )
                                }
                            }

                            DropdownMenu(
                                expanded = showMainExportMenu,
                                onDismissRequest = { showMainExportMenu = false },
                                modifier = Modifier.width((290 * uiScale).dp)
                            ) {
                                DropdownMenuItem(
                                    text = {
                                        Column {
                                            Text("Export All (Excel + PDF)", fontSize = (13 * uiScale).sp, fontWeight = FontWeight.Bold)
                                            Text("Save full system backup to folder", fontSize = (11 * uiScale).sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    },
                                    leadingIcon = {
                                        Icon(painter = painterResource(id = R.drawable.folder_open), contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                    },
                                    onClick = {
                                        showMainExportMenu = false
                                        exportAllToFolderLauncher.launch(null)
                                    }
                                )
                                HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                                DropdownMenuItem(
                                    text = {
                                        Column {
                                            Text("Excel Spreadsheet (.xlsx)", fontSize = (13 * uiScale).sp, fontWeight = FontWeight.Bold)
                                            Text("Export full data as Excel sheet", fontSize = (11 * uiScale).sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    },
                                    leadingIcon = {
                                        Icon(painter = painterResource(id = R.drawable.file_export), contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                    },
                                    onClick = {
                                        showMainExportMenu = false
                                        pendingExportType = "ALL"
                                        val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
                                        createExcelLauncher.launch("InfusionCafe_Full_Backup_$timestamp.xlsx")
                                    }
                                )
                                DropdownMenuItem(
                                    text = {
                                        Column {
                                            Text("PDF Document (.pdf)", fontSize = (13 * uiScale).sp, fontWeight = FontWeight.Bold)
                                            Text("Export full data as printable PDF", fontSize = (11 * uiScale).sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    },
                                    leadingIcon = {
                                        Icon(painter = painterResource(id = R.drawable.file_export), contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                    },
                                    onClick = {
                                        showMainExportMenu = false
                                        pendingExportType = "ALL"
                                        val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
                                        createPdfLauncher.launch("InfusionCafe_Full_Backup_$timestamp.pdf")
                                    }
                                )
                            }
                        }

                        // Expandable Specific Data Tile
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(20.dp))
                                .clickable { isSpecificExportExpanded = !isSpecificExportExpanded }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = (16 * uiScale).dp, vertical = (12 * uiScale).dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy((12 * uiScale).dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        painter = painterResource(id = if (isSpecificExportExpanded) R.drawable.hide else R.drawable.expand),
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size((20 * uiScale).dp)
                                    )
                                    Column {
                                        Text(
                                            text = "Export Specific Data Area",
                                            fontSize = (13.5 * uiScale).sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            text = "Export Menu, Inventory, or Sales History individually",
                                            fontSize = (11.5 * uiScale).sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }

                        AnimatedVisibility(visible = isSpecificExportExpanded) {
                            Column(
                                verticalArrangement = Arrangement.spacedBy((10 * uiScale).dp),
                                modifier = Modifier.padding(top = (4 * uiScale).dp)
                            ) {
                                listOf(
                                    Triple("Menu Products & Prices", "Product list, category, hot & iced prices", "PRODUCTS"),
                                    Triple("Inventory Materials", "Raw materials, stock counts, and units", "INVENTORY"),
                                    Triple("Sales & Order History", "Transactions, item summaries, totals", "SALES")
                                ).forEach { (title, desc, type) ->
                                    Surface(
                                        shape = RoundedCornerShape(18.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding((14 * uiScale).dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f).padding(end = (8 * uiScale).dp)) {
                                                Text(title, fontSize = (13 * uiScale).sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                                                Text(desc, fontSize = (11 * uiScale).sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            }
                                            Row(horizontalArrangement = Arrangement.spacedBy((6 * uiScale).dp)) {
                                                OutlinedButton(
                                                    onClick = {
                                                        pendingExportType = type
                                                        val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
                                                        val fileName = when(type) {
                                                            "PRODUCTS" -> "Menu_Products_$timestamp.xlsx"
                                                            "INVENTORY" -> "Inventory_Items_$timestamp.xlsx"
                                                            else -> "Sales_Order_History_$timestamp.xlsx"
                                                        }
                                                        createExcelLauncher.launch(fileName)
                                                    },
                                                    shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape,
                                                    modifier = Modifier.height((34 * uiScale).dp),
                                                    contentPadding = PaddingValues(horizontal = (12 * uiScale).dp, vertical = (2 * uiScale).dp)
                                                ) { Text("Excel", fontSize = (11.5 * uiScale).sp, fontWeight = FontWeight.Bold) }
                                                OutlinedButton(
                                                    onClick = {
                                                        pendingExportType = type
                                                        val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
                                                        val fileName = when(type) {
                                                            "PRODUCTS" -> "Menu_Products_$timestamp.pdf"
                                                            "INVENTORY" -> "Inventory_Items_$timestamp.pdf"
                                                            else -> "Sales_Order_History_$timestamp.pdf"
                                                        }
                                                        createPdfLauncher.launch(fileName)
                                                    },
                                                    shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape,
                                                    modifier = Modifier.height((34 * uiScale).dp),
                                                    contentPadding = PaddingValues(horizontal = (12 * uiScale).dp, vertical = (2 * uiScale).dp)
                                                ) { Text("PDF", fontSize = (11.5 * uiScale).sp, fontWeight = FontWeight.Bold) }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // SECTION 2: Automatic Backup Subfolder Card Tile
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(26.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(26.dp))
                        .clickable { settingsSubScreen = "AUTO_BACKUP" }
                ) {
                    Column(
                        modifier = Modifier.padding((18 * uiScale).dp),
                        verticalArrangement = Arrangement.spacedBy((12 * uiScale).dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy((10 * uiScale).dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size((36 * uiScale).dp)
                                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        painter = painterResource(id = R.drawable.calendar_month),
                                        contentDescription = "Auto Backup",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size((20 * uiScale).dp)
                                    )
                                }
                                Column {
                                    Text(
                                        text = "Automatic Backup",
                                        fontSize = (16 * uiScale).sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = if (autoBackupEnabled) "Enabled • Tap to configure schedule" else "Disabled • Tap to configure",
                                        fontSize = (12 * uiScale).sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            Switch(
                                checked = autoBackupEnabled,
                                onCheckedChange = {
                                    autoBackupEnabled = it
                                    prefsManager.setAutoBackupEnabled(it)
                                    syncAndScheduleAutoBackup()
                                },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = MaterialTheme.colorScheme.primary
                                )
                            )
                        }

                        HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Schedule: $backupFrequency | Folder: $autoBackupFolderName",
                                fontSize = (11.5 * uiScale).sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f).padding(end = 8.dp)
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "Configure",
                                    fontSize = (12.5 * uiScale).sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    painter = painterResource(id = R.drawable.expand),
                                    contentDescription = "Configure",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size((16 * uiScale).dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    } else if (settingsSubScreen == "AUTO_BACKUP") {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding((16 * uiScale).dp),
                verticalArrangement = Arrangement.spacedBy((16 * uiScale).dp)
            ) {
                // Dedicated Auto Backup Configuration Card
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(26.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(26.dp))
                ) {
                    Column(
                        modifier = Modifier.padding((18 * uiScale).dp),
                        verticalArrangement = Arrangement.spacedBy((14 * uiScale).dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f).padding(end = (10 * uiScale).dp)) {
                                Text(
                                    text = "Scheduled Automatic Backup",
                                    fontSize = (16 * uiScale).sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "Automate full system backups to device folder on schedule",
                                    fontSize = (12 * uiScale).sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = autoBackupEnabled,
                                onCheckedChange = {
                                    autoBackupEnabled = it
                                    prefsManager.setAutoBackupEnabled(it)
                                    syncAndScheduleAutoBackup()
                                },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = MaterialTheme.colorScheme.primary
                                )
                            )
                        }

                        AnimatedVisibility(visible = autoBackupEnabled) {
                            Column(
                                verticalArrangement = Arrangement.spacedBy((16 * uiScale).dp),
                                modifier = Modifier.padding(top = (4 * uiScale).dp)
                            ) {
                                HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                                // Target Folder Location
                                Column(verticalArrangement = Arrangement.spacedBy((8 * uiScale).dp)) {
                                    Text(
                                        text = "Target Folder Location",
                                        fontSize = (12.5 * uiScale).sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Surface(
                                        onClick = { selectBackupFolderLauncher.launch(null) },
                                        shape = RoundedCornerShape(18.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = (14 * uiScale).dp, vertical = (12 * uiScale).dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy((10 * uiScale).dp),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Icon(
                                                    painter = painterResource(id = R.drawable.folder_open),
                                                    contentDescription = "Folder",
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size((20 * uiScale).dp)
                                                )
                                                Text(
                                                    text = "Folder: $autoBackupFolderName",
                                                    fontSize = (13 * uiScale).sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                            Text(
                                                text = "Change",
                                                fontSize = (12 * uiScale).sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }
                                }

                                // Schedule Frequency Segmented Controls
                                Column(verticalArrangement = Arrangement.spacedBy((8 * uiScale).dp)) {
                                    Text(
                                        text = "Schedule Frequency",
                                        fontSize = (12.5 * uiScale).sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy((8 * uiScale).dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        listOf("Daily", "Weekly", "Monthly").forEach { freq ->
                                            val isSel = backupFrequency == freq
                                            Surface(
                                                onClick = {
                                                    backupFrequency = freq
                                                    prefsManager.setBackupFrequency(freq)
                                                    syncAndScheduleAutoBackup()
                                                },
                                                shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape,
                                                color = if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height((40 * uiScale).dp)
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Text(
                                                        text = freq,
                                                        fontSize = (13 * uiScale).sp,
                                                        fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                                                        color = if (isSel) Color.White else MaterialTheme.colorScheme.onSurface
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                when (backupFrequency) {
                                    "Weekly" -> {
                                        Column(verticalArrangement = Arrangement.spacedBy((8 * uiScale).dp)) {
                                            Text(
                                                text = "Day of Week",
                                                fontSize = (12.5 * uiScale).sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Row(
                                                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                                horizontalArrangement = Arrangement.spacedBy((8 * uiScale).dp)
                                            ) {
                                                listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday").forEach { day ->
                                                    val isSel = backupDayOfWeek == day
                                                    FilterChip(
                                                        selected = isSel,
                                                        onClick = {
                                                            backupDayOfWeek = day
                                                            prefsManager.setBackupDayOfWeek(day)
                                                            syncAndScheduleAutoBackup()
                                                        },
                                                        label = { Text(day, fontSize = (11.5 * uiScale).sp, fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium) },
                                                        shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape,
                                                        modifier = Modifier.height((36 * uiScale).dp),
                                                        colors = FilterChipDefaults.filterChipColors(
                                                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                                                            selectedLabelColor = Color.White,
                                                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                                            labelColor = MaterialTheme.colorScheme.onSurface
                                                        ),
                                                        border = null
                                                    )
                                                }
                                            }
                                        }
                                    }
                                    "Monthly" -> {
                                        Column(verticalArrangement = Arrangement.spacedBy((8 * uiScale).dp)) {
                                            Text(
                                                text = "Day of Month",
                                                fontSize = (12.5 * uiScale).sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Row(
                                                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                                horizontalArrangement = Arrangement.spacedBy((8 * uiScale).dp)
                                            ) {
                                                listOf("1st", "5th", "10th", "15th", "20th", "25th", "Last Day").forEach { dayM ->
                                                    val isSel = backupDayOfMonth == dayM
                                                    FilterChip(
                                                        selected = isSel,
                                                        onClick = {
                                                            backupDayOfMonth = dayM
                                                            prefsManager.setBackupDayOfMonth(dayM)
                                                            syncAndScheduleAutoBackup()
                                                        },
                                                        label = { Text(dayM, fontSize = (11.5 * uiScale).sp, fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium) },
                                                        shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape,
                                                        modifier = Modifier.height((36 * uiScale).dp),
                                                        colors = FilterChipDefaults.filterChipColors(
                                                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                                                            selectedLabelColor = Color.White,
                                                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                                            labelColor = MaterialTheme.colorScheme.onSurface
                                                        ),
                                                        border = null
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                // Execution Time One UI Card
                                Column(verticalArrangement = Arrangement.spacedBy((8 * uiScale).dp)) {
                                    Text(
                                        text = "Execution Time",
                                        fontSize = (12.5 * uiScale).sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )

                                    Surface(
                                        onClick = {
                                            showTimePicker(context, backupTimeHour, backupTimeMinute) { hStr, mStr ->
                                                backupTimeHour = hStr
                                                backupTimeMinute = mStr
                                                prefsManager.setBackupTimeHour(hStr)
                                                prefsManager.setBackupTimeMinute(mStr)
                                                syncAndScheduleAutoBackup()
                                            }
                                        },
                                        shape = RoundedCornerShape(18.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = (16 * uiScale).dp, vertical = (12 * uiScale).dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy((12 * uiScale).dp)
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size((36 * uiScale).dp)
                                                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f), CircleShape),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Icon(
                                                        painter = painterResource(id = R.drawable.calendar_month),
                                                        contentDescription = "Time",
                                                        tint = MaterialTheme.colorScheme.primary,
                                                        modifier = Modifier.size((18 * uiScale).dp)
                                                    )
                                                }
                                                Column {
                                                    val formattedH = backupTimeHour.padStart(2, '0')
                                                    val formattedM = backupTimeMinute.padStart(2, '0')
                                                    Text(
                                                        text = "$formattedH:$formattedM",
                                                        fontSize = (20 * uiScale).sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = MaterialTheme.colorScheme.onSurface
                                                    )
                                                    Text(
                                                        text = "Scheduled Daily Backup Time",
                                                        fontSize = (11 * uiScale).sp,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                            }

                                            Button(
                                                onClick = {
                                                    showTimePicker(context, backupTimeHour, backupTimeMinute) { hStr, mStr ->
                                                        backupTimeHour = hStr
                                                        backupTimeMinute = mStr
                                                        prefsManager.setBackupTimeHour(hStr)
                                                        prefsManager.setBackupTimeMinute(mStr)
                                                        syncAndScheduleAutoBackup()
                                                    }
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                                shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape,
                                                contentPadding = PaddingValues(horizontal = (14 * uiScale).dp, vertical = (6 * uiScale).dp),
                                                modifier = Modifier.height((36 * uiScale).dp)
                                            ) {
                                                Text(
                                                    text = "Pick Time",
                                                    fontSize = (12.5 * uiScale).sp,
                                                    color = Color.White,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }
                                }

                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                                    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
                                    if (!alarmManager.canScheduleExactAlarms()) {
                                        Surface(
                                            color = Color(0xFFFFF3E0),
                                            shape = RoundedCornerShape(18.dp),
                                            border = BorderStroke(1.dp, Color(0xFFE65100).copy(alpha = 0.5f)),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(
                                                modifier = Modifier.padding((12 * uiScale).dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Text(
                                                    text = "⚠️ Exact Alarm permission required for exact time triggers.",
                                                    fontSize = (11.5 * uiScale).sp,
                                                    color = Color(0xFFE65100),
                                                    modifier = Modifier.weight(1f)
                                                )
                                                TextButton(
                                                    onClick = {
                                                        try {
                                                            val intent = Intent(
                                                                android.provider.Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                                                                Uri.parse("package:${context.packageName}")
                                                            )
                                                            context.startActivity(intent)
                                                        } catch (e: Exception) {
                                                            e.printStackTrace()
                                                        }
                                                    }
                                                ) {
                                                    Text("Grant", fontSize = (12 * uiScale).sp, fontWeight = FontWeight.Bold)
                                                }
                                            }
                                        }
                                    }
                                }

                                val lastStatus = prefsManager.getLastBackupStatus()
                                Surface(
                                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                                    shape = RoundedCornerShape(18.dp),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = (14 * uiScale).dp, vertical = (12 * uiScale).dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy((10 * uiScale).dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size((8 * uiScale).dp)
                                                .background(
                                                    if (lastStatus.contains("Success", ignoreCase = true)) Color(0xFF2E7D32)
                                                    else if (lastStatus.contains("Fail", ignoreCase = true)) Color(0xFFD32F2F)
                                                    else MaterialTheme.colorScheme.primary,
                                                    CircleShape
                                                )
                                        )
                                        Icon(
                                            painter = painterResource(id = R.drawable.calendar_month),
                                            contentDescription = "Status",
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size((18 * uiScale).dp)
                                        )
                                        Text(
                                            text = "Status: $lastStatus",
                                            fontSize = (12.5 * uiScale).sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    } else if (settingsSubScreen == "APPEARANCE") {
        val scaleSteps = remember {
            listOf(
                0.75f to "Extra Small",
                0.85f to "Small",
                1.00f to "Medium (Default)",
                1.15f to "Large",
                1.25f to "Extra Large"
            )
        }
        val currentStepIndex = remember(uiScale) {
            var closestIdx = 2
            var minDiff = Float.MAX_VALUE
            scaleSteps.forEachIndexed { idx, (scaleVal, _) ->
                val diff = Math.abs(uiScale - scaleVal)
                if (diff < minDiff) {
                    minDiff = diff
                    closestIdx = idx
                }
            }
            closestIdx
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding((16 * uiScale).dp),
            verticalArrangement = Arrangement.spacedBy((16 * uiScale).dp)
        ) {
            // Card 1: Live Text Preview Card (Top of Appearance Screen)
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape,
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding((20 * uiScale).dp)
                ) {
                    Text(
                        text = "Main text will look like this.\nCappuccino (Hot) • ₱100.00",
                        fontSize = (14 * uiScale).sp,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center,
                        lineHeight = (20 * uiScale).sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            // Card 2: Samsung One UI Stepped Slider Card (Text Size Scale)
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape,
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding((16 * uiScale).dp),
                    verticalArrangement = Arrangement.spacedBy((12 * uiScale).dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Text Size Scale",
                            fontSize = (16 * uiScale).sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = scaleSteps[currentStepIndex].second,
                            fontSize = (13 * uiScale).sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy((12 * uiScale).dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "A",
                            fontSize = (14 * uiScale).sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        OneUiSlider(
                            value = currentStepIndex.toFloat(),
                            onValueChange = { floatVal ->
                                val idx = floatVal.roundToInt().coerceIn(0, scaleSteps.lastIndex)
                                val newScale = scaleSteps[idx].first
                                onUiScaleChange(newScale)
                            },
                            valueRange = 0f..scaleSteps.lastIndex.toFloat(),
                            steps = scaleSteps.size - 2,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "A",
                            fontSize = (24 * uiScale).sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            // Focus Block Card 2: Category Pastel Tile Accents Toggle
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape,
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding((16 * uiScale).dp),
                    verticalArrangement = Arrangement.spacedBy((6 * uiScale).dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = (8 * uiScale).dp)) {
                            Text(
                                text = "Category Pastel Tile Accents",
                                fontSize = (16 * uiScale).sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height((2 * uiScale).dp))
                            Text(
                                text = "Display soft harmonized pastel background tints on menu product tiles.",
                                fontSize = (12 * uiScale).sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = enablePastelTileAccents,
                            onCheckedChange = { isChecked ->
                                onPastelTileAccentsChange(isChecked)
                                onShowNotification(if (isChecked) "Category pastel tile accents enabled!" else "Pastel tile accents disabled!")
                            },
                            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = MaterialTheme.colorScheme.primary)
                        )
                    }
                }
            }

            // Focus Block Card 3: App Theme & Accent Color
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape,
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding((16 * uiScale).dp), verticalArrangement = Arrangement.spacedBy((12 * uiScale).dp)) {
                    Text("App Theme & Accent Color", fontSize = (16 * uiScale).sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                    Text("Select primary accent color theme for buttons and headers.", fontSize = (12 * uiScale).sp, color = MaterialTheme.colorScheme.onSurfaceVariant)

                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy((12 * uiScale).dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AccentColorPresets.forEach { preset ->
                            val isSelected = selectedAccent == preset.option
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onAccentChange(preset.option) }
                                    .padding((6 * uiScale).dp)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = preset.primaryColor,
                                    modifier = Modifier.size((44 * uiScale).dp),
                                    border = if (isSelected) BorderStroke((3 * uiScale).dp, MaterialTheme.colorScheme.primary) else null
                                ) {
                                    if (isSelected) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                painter = painterResource(id = R.drawable.check),
                                                contentDescription = "Selected",
                                                tint = Color.White,
                                                modifier = Modifier.size((22 * uiScale).dp)
                                            )
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height((6 * uiScale).dp))
                                Text(
                                    text = preset.name,
                                    fontSize = (11.5 * uiScale).sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        // Custom Accent Option Swatch
                        val isCustomSelected = selectedAccent == PosAccentOption.CUSTOM
                        val customColorPreview = com.example.infusion_pos.ui.theme.parseHexColor(customAccentHex)
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    onAccentChange(PosAccentOption.CUSTOM)
                                    settingsSubScreen = "COLOR_PICKER"
                                }
                                .padding((6 * uiScale).dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = customColorPreview,
                                modifier = Modifier.size((44 * uiScale).dp),
                                border = if (isCustomSelected) BorderStroke((3 * uiScale).dp, MaterialTheme.colorScheme.primary) else null
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    if (isCustomSelected) {
                                        Icon(
                                            painter = painterResource(id = R.drawable.check),
                                            contentDescription = "Selected",
                                            tint = Color.White,
                                            modifier = Modifier.size((22 * uiScale).dp)
                                        )
                                    } else {
                                        Icon(
                                            painter = painterResource(id = R.drawable.edit),
                                            contentDescription = "Edit Custom Color",
                                            tint = Color.White.copy(alpha = 0.9f),
                                            modifier = Modifier.size((18 * uiScale).dp)
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height((6 * uiScale).dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy((3 * uiScale).dp)
                            ) {
                                Text(
                                    text = "Custom",
                                    fontSize = (11.5 * uiScale).sp,
                                    fontWeight = if (isCustomSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Icon(
                                    painter = painterResource(id = R.drawable.edit),
                                    contentDescription = "Edit",
                                    tint = if (isCustomSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size((12 * uiScale).dp)
                                )
                            }
                        }
                    }
                }
            }

            // Focus Block Card 4: Display Mode
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape,
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding((16 * uiScale).dp), verticalArrangement = Arrangement.spacedBy((10 * uiScale).dp)) {
                    Text("Display Mode", fontSize = (16 * uiScale).sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                    Text("Switch between Light Mode, Dark Mode, or System Default.", fontSize = (12 * uiScale).sp, color = MaterialTheme.colorScheme.onSurfaceVariant)

                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy((8 * uiScale).dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        listOf(
                            "Device Default" to PosModeOption.SYSTEM,
                            "Light" to PosModeOption.LIGHT,
                            "Dark" to PosModeOption.DARK
                        ).forEach { (label, mode) ->
                            val isSelected = selectedMode == mode
                            FilterChip(
                                selected = isSelected,
                                onClick = { onModeChange(mode) },
                                label = { Text(label, fontSize = (12 * uiScale).sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium) },
                                shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape,
                                modifier = Modifier.height((38 * uiScale).dp),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = Color.White,
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                    labelColor = MaterialTheme.colorScheme.onSurface
                                ),
                                border = null
                            )
                        }
                    }
                }
            }

            // Bottom Primary Action Button: Done
            Button(
                onClick = { settingsSubScreen = "MAIN" },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape,
                modifier = Modifier
                    .fillMaxWidth()
                    .height((48 * uiScale).dp)
                    .shadow(elevation = (2 * uiScale).dp, shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape)
            ) {
                Text("Done", color = Color.White, fontSize = (14 * uiScale).sp, fontWeight = FontWeight.Bold)
            }
        }
    } else if (settingsSubScreen == "COLOR_PICKER") {
        var customHexInput by rememberSaveable(customAccentHex) { mutableStateOf(customAccentHex) }
        val activeParsedColor = com.example.infusion_pos.ui.theme.parseHexColor(customHexInput)

        var redVal by remember(activeParsedColor) { mutableFloatStateOf(activeParsedColor.red * 255f) }
        var greenVal by remember(activeParsedColor) { mutableFloatStateOf(activeParsedColor.green * 255f) }
        var blueVal by remember(activeParsedColor) { mutableFloatStateOf(activeParsedColor.blue * 255f) }

        val quickPalette = remember {
            listOf(
                "2F855A" to "Emerald",
                "2E3B40" to "Slate",
                "2B6CB0" to "Ocean",
                "DD6B20" to "Amber",
                "6B46C1" to "Purple",
                "E91E63" to "Rose",
                "9C27B0" to "Violet",
                "3F51B5" to "Indigo",
                "00BCD4" to "Cyan",
                "009688" to "Teal",
                "4CAF50" to "Green",
                "8BC34A" to "Lime",
                "FFC107" to "Gold",
                "FF5722" to "Orange",
                "E53935" to "Crimson",
                "795548" to "Coffee",
                "FF4081" to "Pink",
                "7C4DFF" to "Deep Purple"
            )
        }

        val applyRgbChange = { r: Float, g: Float, b: Float ->
            val hex = String.format(Locale.US, "%02X%02X%02X", r.toInt().coerceIn(0, 255), g.toInt().coerceIn(0, 255), b.toInt().coerceIn(0, 255))
            customHexInput = hex
            onCustomAccentHexChange(hex)
            if (selectedAccent != PosAccentOption.CUSTOM) {
                onAccentChange(PosAccentOption.CUSTOM)
            }
            prefsManager.saveThemePreferences(PosAccentOption.CUSTOM, selectedMode, uiScale, hex)
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding((16 * uiScale).dp),
            verticalArrangement = Arrangement.spacedBy((12 * uiScale).dp)
        ) {
            // Card 1: Active Custom Color & Live System Theme Preview
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape,
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding((16 * uiScale).dp),
                    verticalArrangement = Arrangement.spacedBy((12 * uiScale).dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Custom Color Preview",
                                fontSize = (16 * uiScale).sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                softWrap = false
                            )
                            Spacer(modifier = Modifier.height((2 * uiScale).dp))
                            Text(
                                text = "Live swatch & hex preview",
                                fontSize = (12 * uiScale).sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                softWrap = false
                            )
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy((8 * uiScale).dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Circular Color Swatch
                            Surface(
                                shape = CircleShape,
                                color = activeParsedColor,
                                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier.size((36 * uiScale).dp)
                            ) {}

                            // Hex Badge Pill
                            Surface(
                                shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape,
                                color = activeParsedColor,
                                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.8f)),
                                modifier = Modifier.height((36 * uiScale).dp)
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(horizontal = (12 * uiScale).dp)
                                ) {
                                    Text(
                                        text = "#${customHexInput.take(6).uppercase(Locale.US)}",
                                        fontSize = (11.5 * uiScale).sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        }
                    }

                    HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                    // Live System Theme Preview Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy((10 * uiScale).dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = {},
                            colors = ButtonDefaults.buttonColors(containerColor = activeParsedColor),
                            shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape,
                            modifier = Modifier.height((38 * uiScale).dp)
                        ) {
                            Text("Primary Theme Action", color = Color.White, fontSize = (12 * uiScale).sp, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                        }

                        Surface(
                            color = activeParsedColor.copy(alpha = 0.16f),
                            shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape,
                            border = BorderStroke(1.dp, activeParsedColor.copy(alpha = 0.4f))
                        ) {
                            Text(
                                text = "POS Container Badge",
                                color = activeParsedColor,
                                fontSize = (12 * uiScale).sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = (12 * uiScale).dp, vertical = (6 * uiScale).dp)
                            )
                        }
                    }
                }
            }

            // Card 2: Quick Palette Swatches
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape,
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding((16 * uiScale).dp),
                    verticalArrangement = Arrangement.spacedBy((12 * uiScale).dp)
                ) {
                    Text(
                        text = "Quick Palette Swatches",
                        fontSize = (14 * uiScale).sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy((10 * uiScale).dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        quickPalette.forEach { (hexStr, colorLabel) ->
                            val swatchColor = com.example.infusion_pos.ui.theme.parseHexColor(hexStr)
                            val isSwatchSelected = customHexInput.equals(hexStr, ignoreCase = true)
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable {
                                        customHexInput = hexStr
                                        onCustomAccentHexChange(hexStr)
                                        onAccentChange(PosAccentOption.CUSTOM)
                                        prefsManager.saveThemePreferences(PosAccentOption.CUSTOM, selectedMode, uiScale, hexStr)
                                        onShowNotification("Applied custom accent color ($colorLabel #${hexStr.uppercase(Locale.US)})")
                                    }
                                    .padding((4 * uiScale).dp)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = swatchColor,
                                    modifier = Modifier.size((40 * uiScale).dp),
                                    border = if (isSwatchSelected) BorderStroke((3 * uiScale).dp, MaterialTheme.colorScheme.primary) else null
                                ) {
                                    if (isSwatchSelected) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                painter = painterResource(id = R.drawable.check),
                                                contentDescription = null,
                                                tint = Color.White,
                                                modifier = Modifier.size((18 * uiScale).dp)
                                            )
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height((4 * uiScale).dp))
                                Text(
                                    text = colorLabel,
                                    fontSize = (10.5 * uiScale).sp,
                                    fontWeight = if (isSwatchSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }

            // Card 3: RGB Sliders
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape,
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding((16 * uiScale).dp),
                    verticalArrangement = Arrangement.spacedBy((12 * uiScale).dp)
                ) {
                    Text(
                        text = "RGB Sliders (Red: ${redVal.toInt()}, Green: ${greenVal.toInt()}, Blue: ${blueVal.toInt()})",
                        fontSize = (14 * uiScale).sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Column(verticalArrangement = Arrangement.spacedBy((6 * uiScale).dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy((8 * uiScale).dp)) {
                            Text("R", fontSize = (12 * uiScale).sp, fontWeight = FontWeight.Bold, color = PaletteRed, modifier = Modifier.width((16 * uiScale).dp))
                            OneUiSlider(
                                value = redVal,
                                onValueChange = {
                                    redVal = it
                                    applyRgbChange(it, greenVal, blueVal)
                                },
                                valueRange = 0f..255f,
                                activeTrackColor = PaletteRed,
                                inactiveTrackColor = PaletteRed.copy(alpha = 0.18f),
                                thumbColor = MaterialTheme.colorScheme.surface,
                                borderColor = PaletteRed,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy((8 * uiScale).dp)) {
                            Text("G", fontSize = (12 * uiScale).sp, fontWeight = FontWeight.Bold, color = PaletteGreen, modifier = Modifier.width((16 * uiScale).dp))
                            OneUiSlider(
                                value = greenVal,
                                onValueChange = {
                                    greenVal = it
                                    applyRgbChange(redVal, it, blueVal)
                                },
                                valueRange = 0f..255f,
                                activeTrackColor = PaletteGreen,
                                inactiveTrackColor = PaletteGreen.copy(alpha = 0.18f),
                                thumbColor = MaterialTheme.colorScheme.surface,
                                borderColor = PaletteGreen,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy((8 * uiScale).dp)) {
                            Text("B", fontSize = (12 * uiScale).sp, fontWeight = FontWeight.Bold, color = Color(0xFF2B6CB0), modifier = Modifier.width((16 * uiScale).dp))
                            OneUiSlider(
                                value = blueVal,
                                onValueChange = {
                                    blueVal = it
                                    applyRgbChange(redVal, greenVal, it)
                                },
                                valueRange = 0f..255f,
                                activeTrackColor = Color(0xFF2B6CB0),
                                inactiveTrackColor = Color(0xFF2B6CB0).copy(alpha = 0.18f),
                                thumbColor = MaterialTheme.colorScheme.surface,
                                borderColor = Color(0xFF2B6CB0),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // Card 4: Manual Hex Entry & Apply Accent Button
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape,
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding((16 * uiScale).dp),
                    verticalArrangement = Arrangement.spacedBy((12 * uiScale).dp)
                ) {
                    Text(
                        text = "Hex Code Entry",
                        fontSize = (14 * uiScale).sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy((8 * uiScale).dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = customHexInput,
                            onValueChange = { inputStr ->
                                val clean = inputStr.take(8)
                                customHexInput = clean
                                val hex = clean.trim().removePrefix("#")
                                if (hex.length == 6 || hex.length == 8) {
                                    onCustomAccentHexChange(hex)
                                    if (selectedAccent != PosAccentOption.CUSTOM) {
                                        onAccentChange(PosAccentOption.CUSTOM)
                                    }
                                    prefsManager.saveThemePreferences(PosAccentOption.CUSTOM, selectedMode, uiScale, hex)
                                }
                            },
                            label = { Text("Hex Code", fontSize = (12 * uiScale).sp) },
                            placeholder = { Text("e.g. 2F855A", fontSize = (12 * uiScale).sp) },
                            leadingIcon = { Text("#", fontWeight = FontWeight.Bold, fontSize = (14 * uiScale).sp) },
                            singleLine = true,
                            shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape,
                            textStyle = TextStyle(fontSize = (13.5 * uiScale).sp, fontWeight = FontWeight.Bold),
                            modifier = Modifier.weight(1.2f)
                        )

                        Button(
                            onClick = {
                                val cleanHex = customHexInput.trim().removePrefix("#")
                                if (cleanHex.isNotBlank()) {
                                    onCustomAccentHexChange(cleanHex)
                                    onAccentChange(PosAccentOption.CUSTOM)
                                    prefsManager.saveThemePreferences(PosAccentOption.CUSTOM, selectedMode, uiScale, cleanHex)
                                    onShowNotification("Custom accent color applied (#${cleanHex.uppercase(Locale.US)})!")
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = activeParsedColor),
                            shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape,
                            modifier = Modifier.weight(1f).height((48 * uiScale).dp)
                        ) {
                            Text("Apply Color", color = Color.White, fontSize = (13 * uiScale).sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }



            // Bottom Action Button: Save & Return to Appearance
            Button(
                onClick = { settingsSubScreen = "APPEARANCE" },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape,
                modifier = Modifier
                    .fillMaxWidth()
                    .height((48 * uiScale).dp)
                    .shadow(elevation = (2 * uiScale).dp, shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape)
            ) {
                Text(
                    text = "Save & Return to Appearance",
                    color = Color.White,
                    fontSize = (14 * uiScale).sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    } else if (settingsSubScreen == "ABOUT") {
        val currentTerminalId = remember(settingsSubScreen) { prefsManager.getTerminalId().ifBlank { "REG-01" } }
        val isCloudSyncEnabled = remember(settingsSubScreen) { prefsManager.isCloudSyncEnabled() }
        val isOnline = remember(settingsSubScreen) {
            try {
                val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? android.net.ConnectivityManager
                val network = cm?.activeNetwork
                val capabilities = network?.let { cm.getNetworkCapabilities(it) }
                capabilities?.hasCapability(android.net.NetworkCapabilities.NET_CAPABILITY_INTERNET) == true
            } catch (_: Exception) {
                false
            }
        }

        val (cloudStatusText, cloudStatusColor) = when {
            !isCloudSyncEnabled -> "Disconnected (Sync Disabled)" to MaterialTheme.colorScheme.onSurfaceVariant
            isOnline -> "Connected (Firestore Online)" to MaterialTheme.colorScheme.primary
            else -> "Disconnected (Offline / No Internet)" to PaletteRed
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding((16 * uiScale).dp),
            verticalArrangement = Arrangement.spacedBy((16 * uiScale).dp)
        ) {
            // Focus Block 1: Application Information & Software Update Entry
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape,
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding((16 * uiScale).dp), verticalArrangement = Arrangement.spacedBy((12 * uiScale).dp)) {
                    Text("Application Information", fontSize = (16 * uiScale).sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                    Text("• Application Name: Infusion Café POS", fontSize = (13 * uiScale).sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurface)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape
                        ) {
                            Text(
                                text = "Version $versionName",
                                fontSize = (12.5 * uiScale).sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = (12 * uiScale).dp, vertical = (5 * uiScale).dp),
                                softWrap = false
                            )
                        }
                    }

                    // Software Update Subpage Trigger Row
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                        shape = com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { settingsSubScreen = "SOFTWARE_UPDATE" }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = (14 * uiScale).dp, vertical = (12 * uiScale).dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy((10 * uiScale).dp)
                            ) {
                                Surface(
                                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                                    shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape
                                ) {
                                    Icon(
                                        painter = painterResource(id = R.drawable.cloud_sync),
                                        contentDescription = "Cloud Update",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier
                                            .padding((8 * uiScale).dp)
                                            .size((20 * uiScale).dp)
                                    )
                                }
                                Column {
                                    Text(
                                        text = "Check Cloud Update",
                                        fontSize = (13.5 * uiScale).sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "Open update subpage to check & download online releases",
                                        fontSize = (11 * uiScale).sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            Icon(
                                painter = painterResource(id = R.drawable.expand),
                                contentDescription = "Open Subpage",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size((22 * uiScale).dp)
                            )
                        }
                    }
                }
            }

            // Focus Block 2: Creator & Developer
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape,
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding((16 * uiScale).dp), verticalArrangement = Arrangement.spacedBy((6 * uiScale).dp)) {
                    Text("Creator & Developer", fontSize = (16 * uiScale).sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                    Text("Jan Paul L. Bresenio", fontSize = (14 * uiScale).sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                }
            }

            // Focus Block 3: System Details
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape,
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding((16 * uiScale).dp), verticalArrangement = Arrangement.spacedBy((8 * uiScale).dp)) {
                    Text("System Details", fontSize = (16 * uiScale).sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                    Text("• System Type: Point of Sale & Inventory Engine", fontSize = (13 * uiScale).sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurface)
                    Text("• Terminal ID: $currentTerminalId", fontSize = (13 * uiScale).sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurface)
                    Text("• Local Database: Connected (Local DB)", fontSize = (13 * uiScale).sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.primary)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("• Cloud Database: ", fontSize = (13 * uiScale).sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurface)
                        Text(cloudStatusText, fontSize = (13 * uiScale).sp, fontWeight = FontWeight.Bold, color = cloudStatusColor)
                    }
                }
            }

            // Focus Block 4: Support & Links
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape,
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding((16 * uiScale).dp), verticalArrangement = Arrangement.spacedBy((8 * uiScale).dp)) {
                    Text("Support & Links", fontSize = (16 * uiScale).sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                    Text("• Contact: +639159316918", fontSize = (13 * uiScale).sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurface)
                    Row(horizontalArrangement = Arrangement.spacedBy((14 * uiScale).dp)) {
                        Text("• Terms of Service", fontSize = (12.5 * uiScale).sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                        Text("• Privacy Policy", fontSize = (12.5 * uiScale).sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Text(
                text = "© 2026 Jan Paul L. Bresenio. All rights reserved.",
                fontSize = (12 * uiScale).sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(top = (4 * uiScale).dp)
            )
        }
    } else if (settingsSubScreen == "SOFTWARE_UPDATE") {
        fun runCloudUpdateCheck() {
            if (!isCheckingUpdate && !isDownloadingUpdate) {
                isCheckingUpdate = true
                updateStatusText = "Checking..."
                coroutineScope.launch {
                    try {
                        val currentVersionCode = try {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                                context.packageManager.getPackageInfo(context.packageName, 0).longVersionCode
                            } else {
                                @Suppress("DEPRECATION")
                                context.packageManager.getPackageInfo(context.packageName, 0).versionCode.toLong()
                            }
                        } catch (_: Exception) {
                            12L
                        }

                        val updateUrlStr = prefsManager.getUpdateUrl()
                        val cacheBustedUrl = if (updateUrlStr.contains("?")) "$updateUrlStr&t=${System.currentTimeMillis()}" else "$updateUrlStr?t=${System.currentTimeMillis()}"
                        val (remoteVersionCode, remoteVersionName, apkUrl) = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                            val url = java.net.URL(cacheBustedUrl)
                            val conn = (url.openConnection() as java.net.HttpURLConnection).apply {
                                connectTimeout = 10000
                                readTimeout = 10000
                                requestMethod = "GET"
                                setRequestProperty("Accept", "application/json")
                                setRequestProperty("Cache-Control", "no-cache, no-store, must-revalidate")
                                setRequestProperty("Pragma", "no-cache")
                            }
                            val code = conn.responseCode
                            if (code != 200) {
                                throw Exception("Server returned HTTP $code")
                            }
                            val jsonStr = conn.inputStream.bufferedReader().use { it.readText() }
                            val jsonObj = org.json.JSONObject(jsonStr)
                            Triple(
                                jsonObj.optLong("versionCode", jsonObj.optLong("version_code", 0L)),
                                jsonObj.optString("versionName", jsonObj.optString("version_name", "")),
                                jsonObj.optString("apkUrl", jsonObj.optString("apk_url", ""))
                            )
                        }

                        if (remoteVersionCode > currentVersionCode) {
                            if (apkUrl.isBlank()) {
                                throw Exception("No APK URL provided in version.json")
                            }
                            if (!apkUrl.lowercase(java.util.Locale.ROOT).startsWith("https://")) {
                                throw SecurityException("Insecure HTTP update URL rejected. Update downloads must use HTTPS.")
                            }
                            isCheckingUpdate = false
                            isDownloadingUpdate = true
                            updateDownloadProgress = 0f
                            updateDownloadDetails = null
                            updateStatusText = "Downloading update..."

                            val apkFileName = "Infusion_POS_v${remoteVersionName.ifBlank { "6.0.4" }}.apk"
                            val publicDownloadsDir = android.os.Environment.getExternalStoragePublicDirectory(android.os.Environment.DIRECTORY_DOWNLOADS)
                            val externalFilesDir = context.getExternalFilesDir(android.os.Environment.DIRECTORY_DOWNLOADS) ?: context.externalCacheDir ?: context.cacheDir
                            val primaryApkFile = try {
                                if (!publicDownloadsDir.exists()) publicDownloadsDir.mkdirs()
                                java.io.File(publicDownloadsDir, apkFileName)
                            } catch (_: Exception) {
                                java.io.File(externalFilesDir, apkFileName)
                            }
                            val cacheFile = java.io.File(context.cacheDir, "update.apk")
                            val secondaryApkFile = java.io.File(externalFilesDir, apkFileName)

                            kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                                val apkConn = (java.net.URL(apkUrl).openConnection() as java.net.HttpURLConnection).apply {
                                    connectTimeout = 15000
                                    readTimeout = 60000
                                    setRequestProperty("Accept-Encoding", "identity")
                                }
                                if (apkConn.responseCode != 200) {
                                    throw Exception("Server returned HTTP ${apkConn.responseCode} while downloading APK")
                                }
                                val contentLength = apkConn.contentLengthLong

                                apkConn.inputStream.use { input ->
                                    val fosPrimary = try { java.io.FileOutputStream(primaryApkFile) } catch (_: Exception) { null }
                                    val fosSecondary = try { java.io.FileOutputStream(secondaryApkFile) } catch (_: Exception) { null }
                                    val fosCache = java.io.FileOutputStream(cacheFile)

                                    try {
                                        val buffer = ByteArray(8192)
                                        var totalRead = 0L
                                        var bytesRead: Int
                                        var lastUIUpdateMs = 0L

                                        while (input.read(buffer).also { bytesRead = it } != -1) {
                                            fosPrimary?.write(buffer, 0, bytesRead)
                                            fosSecondary?.write(buffer, 0, bytesRead)
                                            fosCache.write(buffer, 0, bytesRead)
                                            totalRead += bytesRead

                                            val now = System.currentTimeMillis()
                                            if (now - lastUIUpdateMs > 100 || (contentLength > 0L && totalRead == contentLength)) {
                                                lastUIUpdateMs = now
                                                if (contentLength > 0L) {
                                                    val progress = (totalRead.toFloat() / contentLength.toFloat()).coerceIn(0f, 1f)
                                                    val percent = (progress * 100).toInt()
                                                    val downloadedMb = String.format(java.util.Locale.US, "%.1f", totalRead / (1024f * 1024f))
                                                    val totalMb = String.format(java.util.Locale.US, "%.1f", contentLength / (1024f * 1024f))
                                                    kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                                                        updateDownloadProgress = progress
                                                        updateDownloadDetails = "$downloadedMb MB / $totalMb MB ($percent%)"
                                                        updateStatusText = "Downloading update ($percent%)..."
                                                    }
                                                } else {
                                                    val downloadedMb = String.format(java.util.Locale.US, "%.1f", totalRead / (1024f * 1024f))
                                                    kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                                                        updateDownloadDetails = "$downloadedMb MB downloaded"
                                                        updateStatusText = "Downloading update ($downloadedMb MB)..."
                                                    }
                                                }
                                            }
                                        }
                                    } finally {
                                        fosPrimary?.close()
                                        fosSecondary?.close()
                                        fosCache.close()
                                    }
                                }
                            }

                            val finalInstallerFile = when {
                                primaryApkFile.exists() && primaryApkFile.length() > 0L -> primaryApkFile
                                secondaryApkFile.exists() && secondaryApkFile.length() > 0L -> secondaryApkFile
                                cacheFile.exists() && cacheFile.length() > 0L -> cacheFile
                                else -> throw IllegalStateException("Downloaded APK file is empty or corrupted.")
                            }

                            isDownloadingUpdate = false
                            updateStatusText = "Up to date"
                            onShowNotification("✅ APK downloaded & saved to Downloads: $apkFileName")
                            launchApkInstallerFile(finalInstallerFile)
                        } else {
                            isCheckingUpdate = false
                            updateStatusText = "Up to date"
                        }
                    } catch (e: Exception) {
                        isCheckingUpdate = false
                        isDownloadingUpdate = false
                        updateStatusText = "Error: ${e.message ?: "Failed to check update"}. Fallback to local file picker."
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding((16 * uiScale).dp),
            verticalArrangement = Arrangement.spacedBy((14 * uiScale).dp)
        ) {
            // Main Unified Software Update Hero Card
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape,
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding((20 * uiScale).dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy((14 * uiScale).dp)
                ) {
                    // App Icon Avatar Badge
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
                        shape = CircleShape,
                        modifier = Modifier.size((64 * uiScale).dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            if (isCheckingUpdate || isDownloadingUpdate) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size((28 * uiScale).dp),
                                    color = MaterialTheme.colorScheme.primary,
                                    strokeWidth = 3.dp
                                )
                            } else {
                                Icon(
                                    painter = painterResource(id = R.drawable.cloud_sync),
                                    contentDescription = "Software Update",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size((30 * uiScale).dp)
                                )
                            }
                        }
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy((4 * uiScale).dp)
                    ) {
                        Text(
                            text = "Infusion Café POS",
                            fontSize = (18 * uiScale).sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape
                        ) {
                            Text(
                                text = "Installed Version: v$versionName",
                                fontSize = (11.5 * uiScale).sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = (12 * uiScale).dp, vertical = (4 * uiScale).dp)
                            )
                        }
                    }

                    val statusText = when {
                        isCheckingUpdate -> "Checking for updates..."
                        isDownloadingUpdate -> "Downloading update package..."
                        updateStatusText?.startsWith("Error", ignoreCase = true) == true -> "Update Check Failed"
                        else -> "✓ Your Software is Up to Date"
                    }
                    val statusSub = when {
                        isCheckingUpdate -> "Connecting to secure update repository..."
                        isDownloadingUpdate -> updateDownloadDetails ?: "Downloading package..."
                        updateStatusText?.startsWith("Error", ignoreCase = true) == true -> updateStatusText ?: "Error checking updates"
                        else -> "You are running the latest official build of Infusion Café POS."
                    }
                    val statusBg = when {
                        isCheckingUpdate || isDownloadingUpdate -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                        updateStatusText?.startsWith("Error", ignoreCase = true) == true -> PaletteRed.copy(alpha = 0.12f)
                        else -> PaletteGreen.copy(alpha = 0.12f)
                    }
                    val statusContentColor = when {
                        isCheckingUpdate || isDownloadingUpdate -> MaterialTheme.colorScheme.primary
                        updateStatusText?.startsWith("Error", ignoreCase = true) == true -> PaletteRed
                        else -> PaletteGreen
                    }

                    Surface(
                        color = statusBg,
                        shape = com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = (16 * uiScale).dp, vertical = (12 * uiScale).dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy((4 * uiScale).dp)
                        ) {
                            Text(
                                text = statusText,
                                fontSize = (14.5 * uiScale).sp,
                                fontWeight = FontWeight.Bold,
                                color = statusContentColor,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = statusSub,
                                fontSize = (12 * uiScale).sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )

                            if (isDownloadingUpdate) {
                                Spacer(modifier = Modifier.height((6 * uiScale).dp))
                                LinearProgressIndicator(
                                    progress = { updateDownloadProgress.coerceIn(0f, 1f) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height((8 * uiScale).dp)
                                        .clip(com.example.infusion_pos.shared.theme.OneUiTokens.PillShape),
                                    color = MaterialTheme.colorScheme.primary,
                                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                                )
                            }
                        }
                    }

                    // Primary Action Controls Inside Hero Card
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy((8 * uiScale).dp)
                    ) {
                        Button(
                            onClick = { runCloudUpdateCheck() },
                            enabled = !isCheckingUpdate && !isDownloadingUpdate,
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                            shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height((46 * uiScale).dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy((8 * uiScale).dp)
                            ) {
                                if (isCheckingUpdate || isDownloadingUpdate) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size((16 * uiScale).dp),
                                        color = Color.White,
                                        strokeWidth = 2.dp
                                    )
                                } else {
                                    Icon(
                                        painter = painterResource(id = R.drawable.cloud_sync),
                                        contentDescription = "Check Updates",
                                        tint = Color.White,
                                        modifier = Modifier.size((18 * uiScale).dp)
                                    )
                                }
                                Text(
                                    text = when {
                                        isCheckingUpdate -> "Checking Cloud Repository..."
                                        isDownloadingUpdate -> "Downloading Update..."
                                        else -> "Check Cloud Update"
                                    },
                                    fontSize = (13.5 * uiScale).sp,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        TextButton(
                            onClick = {
                                try {
                                    pickApkLauncher.launch("application/vnd.android.package-archive")
                                } catch (_: Exception) {
                                    pickApkLauncher.launch("*/*")
                                }
                            },
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy((6 * uiScale).dp)
                            ) {
                                Icon(
                                    painter = painterResource(id = R.drawable.folder_open),
                                    contentDescription = "Browse Local APK",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size((16 * uiScale).dp)
                                )
                                Text(
                                    text = "Browse Local APK Package",
                                    fontSize = (12.5 * uiScale).sp,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }

            // Clean Minimalist Release Highlights Card
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape,
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding((16 * uiScale).dp),
                    verticalArrangement = Arrangement.spacedBy((10 * uiScale).dp)
                ) {
                    Text(
                        text = "Release Highlights (v$versionName)",
                        fontSize = (14.5 * uiScale).sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    val changelogItems = listOf(
                        "Enhanced One UI 6 design tokens & touch target accessibility",
                        "Performance & memory optimizations for low-spec phones & tablets",
                        "Real-time Firestore cloud synchronization & offline resilience",
                        "Instant queue number tracking & VAT-exempt group meal calculation"
                    )

                    changelogItems.forEach { item ->
                        Row(
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy((10 * uiScale).dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Surface(
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
                                shape = CircleShape,
                                modifier = Modifier
                                    .padding(top = (6 * uiScale).dp)
                                    .size((6 * uiScale).dp)
                            ) {}
                            Text(
                                text = item,
                                fontSize = (12.5 * uiScale).sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                lineHeight = (17 * uiScale).sp
                            )
                        }
                    }
                }
            }

            // Minimalist System Info Grid Card
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape,
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding((16 * uiScale).dp),
                    verticalArrangement = Arrangement.spacedBy((8 * uiScale).dp)
                ) {
                    Text(
                        text = "Update Specifications",
                        fontSize = (14.5 * uiScale).sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy((8 * uiScale).dp)
                    ) {
                        listOf(
                            "Channel" to "Production Stable",
                            "Package" to "com.example.infusion_pos",
                            "Arch" to "ARM64 Universal"
                        ).forEach { (label, value) ->
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape,
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = (10 * uiScale).dp, vertical = (8 * uiScale).dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(label, fontSize = (10 * uiScale).sp, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Medium)
                                    Spacer(modifier = Modifier.height((2 * uiScale).dp))
                                    Text(value, fontSize = (11 * uiScale).sp, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                    }
                }
            }

            Button(
                onClick = { settingsSubScreen = "ABOUT" },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape,
                modifier = Modifier
                    .fillMaxWidth()
                    .height((46 * uiScale).dp)
            ) {
                Text("Return to About", color = Color.White, fontSize = (14 * uiScale).sp, fontWeight = FontWeight.Bold)
            }
        }
    } else if (settingsSubScreen == "RECYCLE_BIN") {
        var deletedProducts by remember { mutableStateOf<List<Product>>(emptyList()) }
        var deletedCategories by remember { mutableStateOf<List<CategoryItem>>(emptyList()) }
        var deletedMaterials by remember { mutableStateOf<List<RawMaterialItem>>(emptyList()) }
        var deletedOrders by remember { mutableStateOf<List<OrderHistoryItem>>(emptyList()) }
        var selectedBinTab by rememberSaveable { mutableStateOf("Products") }

        LaunchedEffect(Unit) {
            withContext(kotlinx.coroutines.Dispatchers.IO) {
                val prods = dbHelper.getDeletedProducts()
                val cats = dbHelper.getDeletedCategories()
                val mats = dbHelper.getDeletedRawMaterials()
                val orders = dbHelper.getDeletedOrders()
                withContext(kotlinx.coroutines.Dispatchers.Main) {
                    deletedProducts = prods
                    deletedCategories = cats
                    deletedMaterials = mats
                    deletedOrders = orders
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding((16 * uiScale).dp),
            verticalArrangement = Arrangement.spacedBy((14 * uiScale).dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                        modifier = Modifier.size((46 * uiScale).dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                painter = painterResource(id = R.drawable.restore_from_trash),
                                contentDescription = "Recycle Bin",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size((24 * uiScale).dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width((14 * uiScale).dp))
                    Column {
                        Text(
                            text = "Recycle Bin",
                            fontSize = (20 * uiScale).sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height((2 * uiScale).dp))
                        Text(
                            text = "Items remain here for 30 days before permanent deletion.",
                            fontSize = (12.5 * uiScale).sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Button(
                    onClick = {
                        dbHelper.writableDatabase.execSQL("DELETE FROM products WHERE is_deleted = 1")
                        dbHelper.writableDatabase.execSQL("DELETE FROM categories WHERE is_deleted = 1")
                        dbHelper.writableDatabase.execSQL("DELETE FROM inventory_materials WHERE is_deleted = 1")
                        dbHelper.writableDatabase.execSQL("DELETE FROM order_history WHERE is_deleted = 1")
                        deletedProducts = dbHelper.getDeletedProducts()
                        deletedCategories = dbHelper.getDeletedCategories()
                        deletedMaterials = dbHelper.getDeletedRawMaterials()
                        deletedOrders = dbHelper.getDeletedOrders()
                        onShowNotification("Recycle Bin emptied!")
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PaletteRed),
                    shape = OneUiTokens.PillShape,
                    contentPadding = PaddingValues(horizontal = (12 * uiScale).dp, vertical = (6 * uiScale).dp)
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.clear_all),
                        contentDescription = "Empty Bin",
                        tint = Color.White,
                        modifier = Modifier.size((16 * uiScale).dp)
                    )
                    Spacer(modifier = Modifier.width((6 * uiScale).dp))
                    Text("Empty Bin", fontSize = (12 * uiScale).sp, color = Color.White, fontWeight = FontWeight.Bold)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy((8 * uiScale).dp)
            ) {
                val tabs = listOf(
                    "Products" to R.drawable.product_management,
                    "Categories" to R.drawable.lists,
                    "Inventory" to R.drawable.inventory,
                    "Sales History" to R.drawable.history
                )
                tabs.forEach { (tab, iconRes) ->
                    val isSelected = selectedBinTab == tab
                    FilterChip(
                        selected = isSelected,
                        onClick = { selectedBinTab = tab },
                        leadingIcon = {
                            Icon(
                                painter = painterResource(id = iconRes),
                                contentDescription = tab,
                                tint = if (isSelected) Color.White else MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size((16 * uiScale).dp)
                            )
                        },
                        label = { Text(tab, fontSize = (13 * uiScale).sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = Color.White,
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            labelColor = MaterialTheme.colorScheme.onSurface
                        ),
                        shape = OneUiTokens.PillShape
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize().weight(1f),
                verticalArrangement = Arrangement.spacedBy((8 * uiScale).dp)
            ) {
                when (selectedBinTab) {
                    "Products" -> {
                        if (deletedProducts.isEmpty()) {
                            item {
                                Box(modifier = Modifier.fillMaxWidth().padding(48.dp), contentAlignment = Alignment.Center) {
                                    Text("No deleted products in Recycle Bin", color = Color.Gray, fontSize = (13.5 * uiScale).sp)
                                }
                            }
                        } else {
                            items(deletedProducts, key = { it.id }, contentType = { "deleted_product" }) { prod ->
                                Card(
                                    shape = OneUiTokens.FocusBlockShape,
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                                    modifier = Modifier.fillMaxWidth().clip(OneUiTokens.FocusBlockShape)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(horizontal = (16 * uiScale).dp, vertical = (14 * uiScale).dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f).padding(end = (8 * uiScale).dp)) {
                                            Text(prod.name, fontWeight = FontWeight.Bold, fontSize = (15 * uiScale).sp, color = MaterialTheme.colorScheme.onSurface)
                                            Spacer(modifier = Modifier.height((2 * uiScale).dp))
                                            Text("${prod.category} — ₱${if (prod.hotPrice > 0) prod.hotPrice else prod.icedPrice}", fontSize = (13 * uiScale).sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                        Row(horizontalArrangement = Arrangement.spacedBy((8 * uiScale).dp), verticalAlignment = Alignment.CenterVertically) {
                                            OutlinedButton(
                                                onClick = {
                                                    dbHelper.restoreProduct(prod.id)
                                                    deletedProducts = dbHelper.getDeletedProducts()
                                                    onRequestRefresh()
                                                    onShowNotification("Restored '${prod.name}'!")
                                                },
                                                shape = OneUiTokens.PillShape,
                                                contentPadding = PaddingValues(horizontal = (12 * uiScale).dp, vertical = (6 * uiScale).dp),
                                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
                                            ) {
                                                Icon(painter = painterResource(id = R.drawable.restore_from_trash), contentDescription = "Restore", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size((15 * uiScale).dp))
                                                Spacer(modifier = Modifier.width((4 * uiScale).dp))
                                                Text("Restore", fontSize = (12 * uiScale).sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                                            }
                                            Button(
                                                onClick = {
                                                    dbHelper.purgeProduct(prod.id)
                                                    deletedProducts = dbHelper.getDeletedProducts()
                                                    onShowNotification("Permanently deleted '${prod.name}'!")
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = PaletteRed),
                                                shape = OneUiTokens.PillShape,
                                                contentPadding = PaddingValues(horizontal = (12 * uiScale).dp, vertical = (6 * uiScale).dp)
                                            ) {
                                                Icon(painter = painterResource(id = R.drawable.delete_forever), contentDescription = "Delete", tint = Color.White, modifier = Modifier.size((15 * uiScale).dp))
                                                Spacer(modifier = Modifier.width((4 * uiScale).dp))
                                                Text("Delete", fontSize = (12 * uiScale).sp, color = Color.White, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    "Categories" -> {
                        if (deletedCategories.isEmpty()) {
                            item {
                                Box(modifier = Modifier.fillMaxWidth().padding(48.dp), contentAlignment = Alignment.Center) {
                                    Text("No deleted categories in Recycle Bin", color = Color.Gray, fontSize = (13.5 * uiScale).sp)
                                }
                            }
                        } else {
                            items(deletedCategories, key = { it.id }, contentType = { "deleted_category" }) { cat ->
                                Card(
                                    shape = OneUiTokens.FocusBlockShape,
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                                    modifier = Modifier.fillMaxWidth().clip(OneUiTokens.FocusBlockShape)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(horizontal = (16 * uiScale).dp, vertical = (14 * uiScale).dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(cat.name, fontWeight = FontWeight.Bold, fontSize = (15 * uiScale).sp, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
                                        Row(horizontalArrangement = Arrangement.spacedBy((8 * uiScale).dp), verticalAlignment = Alignment.CenterVertically) {
                                            OutlinedButton(
                                                onClick = {
                                                    dbHelper.restoreCategory(cat.id)
                                                    deletedCategories = dbHelper.getDeletedCategories()
                                                    onRequestRefresh()
                                                    onShowNotification("Restored '${cat.name}'!")
                                                },
                                                shape = OneUiTokens.PillShape,
                                                contentPadding = PaddingValues(horizontal = (12 * uiScale).dp, vertical = (6 * uiScale).dp),
                                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
                                            ) {
                                                Icon(painter = painterResource(id = R.drawable.restore_from_trash), contentDescription = "Restore", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size((15 * uiScale).dp))
                                                Spacer(modifier = Modifier.width((4 * uiScale).dp))
                                                Text("Restore", fontSize = (12 * uiScale).sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                                            }
                                            Button(
                                                onClick = {
                                                    dbHelper.purgeCategory(cat.id)
                                                    deletedCategories = dbHelper.getDeletedCategories()
                                                    onShowNotification("Permanently deleted '${cat.name}'!")
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = PaletteRed),
                                                shape = OneUiTokens.PillShape,
                                                contentPadding = PaddingValues(horizontal = (12 * uiScale).dp, vertical = (6 * uiScale).dp)
                                            ) {
                                                Icon(painter = painterResource(id = R.drawable.delete_forever), contentDescription = "Delete", tint = Color.White, modifier = Modifier.size((15 * uiScale).dp))
                                                Spacer(modifier = Modifier.width((4 * uiScale).dp))
                                                Text("Delete", fontSize = (12 * uiScale).sp, color = Color.White, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    "Inventory" -> {
                        if (deletedMaterials.isEmpty()) {
                            item {
                                Box(modifier = Modifier.fillMaxWidth().padding(48.dp), contentAlignment = Alignment.Center) {
                                    Text("No deleted inventory items in Recycle Bin", color = Color.Gray, fontSize = (13.5 * uiScale).sp)
                                }
                            }
                        } else {
                            items(deletedMaterials, key = { it.id }, contentType = { "deleted_material" }) { mat ->
                                Card(
                                    shape = OneUiTokens.FocusBlockShape,
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                                    modifier = Modifier.fillMaxWidth().clip(OneUiTokens.FocusBlockShape)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(horizontal = (16 * uiScale).dp, vertical = (14 * uiScale).dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f).padding(end = (8 * uiScale).dp)) {
                                            Text(mat.name, fontWeight = FontWeight.Bold, fontSize = (15 * uiScale).sp, color = MaterialTheme.colorScheme.onSurface)
                                            Spacer(modifier = Modifier.height((2 * uiScale).dp))
                                            Text("${mat.stock} ${mat.unit} remaining", fontSize = (13 * uiScale).sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                        Row(horizontalArrangement = Arrangement.spacedBy((8 * uiScale).dp), verticalAlignment = Alignment.CenterVertically) {
                                            OutlinedButton(
                                                onClick = {
                                                    dbHelper.restoreRawMaterial(mat.id)
                                                    deletedMaterials = dbHelper.getDeletedRawMaterials()
                                                    onRequestRefresh()
                                                    onShowNotification("Restored '${mat.name}'!")
                                                },
                                                shape = OneUiTokens.PillShape,
                                                contentPadding = PaddingValues(horizontal = (12 * uiScale).dp, vertical = (6 * uiScale).dp),
                                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
                                            ) {
                                                Icon(painter = painterResource(id = R.drawable.restore_from_trash), contentDescription = "Restore", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size((15 * uiScale).dp))
                                                Spacer(modifier = Modifier.width((4 * uiScale).dp))
                                                Text("Restore", fontSize = (12 * uiScale).sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                                            }
                                            Button(
                                                onClick = {
                                                    dbHelper.purgeRawMaterial(mat.id)
                                                    deletedMaterials = dbHelper.getDeletedRawMaterials()
                                                    onShowNotification("Permanently deleted '${mat.name}'!")
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = PaletteRed),
                                                shape = OneUiTokens.PillShape,
                                                contentPadding = PaddingValues(horizontal = (12 * uiScale).dp, vertical = (6 * uiScale).dp)
                                            ) {
                                                Icon(painter = painterResource(id = R.drawable.delete_forever), contentDescription = "Delete", tint = Color.White, modifier = Modifier.size((15 * uiScale).dp))
                                                Spacer(modifier = Modifier.width((4 * uiScale).dp))
                                                Text("Delete", fontSize = (12 * uiScale).sp, color = Color.White, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    "Sales History" -> {
                        if (deletedOrders.isEmpty()) {
                            item {
                                Box(modifier = Modifier.fillMaxWidth().padding(48.dp), contentAlignment = Alignment.Center) {
                                    Text("No deleted sales history in Recycle Bin", color = Color.Gray, fontSize = (13.5 * uiScale).sp)
                                }
                            }
                        } else {
                            items(deletedOrders, key = { it.id }, contentType = { "deleted_order" }) { order ->
                                Card(
                                    shape = OneUiTokens.FocusBlockShape,
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                                    modifier = Modifier.fillMaxWidth().clip(OneUiTokens.FocusBlockShape)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(horizontal = (16 * uiScale).dp, vertical = (14 * uiScale).dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f).padding(end = (8 * uiScale).dp)) {
                                            Text("${order.customerName} — ₱${order.total}", fontWeight = FontWeight.Bold, fontSize = (15 * uiScale).sp, color = MaterialTheme.colorScheme.onSurface)
                                            Spacer(modifier = Modifier.height((2 * uiScale).dp))
                                            Text("${order.itemsSummary} (${order.timestamp})", fontSize = (13 * uiScale).sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        }
                                        Row(horizontalArrangement = Arrangement.spacedBy((8 * uiScale).dp), verticalAlignment = Alignment.CenterVertically) {
                                            OutlinedButton(
                                                onClick = {
                                                    dbHelper.restoreOrder(order.id)
                                                    deletedOrders = dbHelper.getDeletedOrders()
                                                    onRequestRefresh()
                                                    onShowNotification("Restored order for ${order.customerName}!")
                                                },
                                                shape = OneUiTokens.PillShape,
                                                contentPadding = PaddingValues(horizontal = (12 * uiScale).dp, vertical = (6 * uiScale).dp),
                                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
                                            ) {
                                                Icon(painter = painterResource(id = R.drawable.restore_from_trash), contentDescription = "Restore", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size((15 * uiScale).dp))
                                                Spacer(modifier = Modifier.width((4 * uiScale).dp))
                                                Text("Restore", fontSize = (12 * uiScale).sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                                            }
                                            Button(
                                                onClick = {
                                                    dbHelper.purgeOrder(order.id)
                                                    deletedOrders = dbHelper.getDeletedOrders()
                                                    onShowNotification("Permanently deleted order!")
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = PaletteRed),
                                                shape = OneUiTokens.PillShape,
                                                contentPadding = PaddingValues(horizontal = (12 * uiScale).dp, vertical = (6 * uiScale).dp)
                                            ) {
                                                Icon(painter = painterResource(id = R.drawable.delete_forever), contentDescription = "Delete", tint = Color.White, modifier = Modifier.size((15 * uiScale).dp))
                                                Spacer(modifier = Modifier.width((4 * uiScale).dp))
                                                Text("Delete", fontSize = (12 * uiScale).sp, color = Color.White, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Button(
                onClick = { settingsSubScreen = "MAIN" },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                shape = OneUiTokens.PillShape,
                modifier = Modifier
                    .fillMaxWidth()
                    .height((48 * uiScale).dp)
                    .shadow(elevation = (2 * uiScale).dp, shape = OneUiTokens.PillShape)
            ) {
                Text("Done", color = Color.White, fontSize = (15 * uiScale).sp, fontWeight = FontWeight.Bold)
            }
        }
    } else if (settingsSubScreen == "USERS") {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding((16 * uiScale).dp),
            verticalArrangement = Arrangement.spacedBy((16 * uiScale).dp)
        ) {
            // Samsung One UI Focus Block Cards for Individual Users
            val userAvatars = listOf(
                R.drawable.person,
                R.drawable.person_2,
                R.drawable.person_3,
                R.drawable.person_4
            )

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy((8 * uiScale).dp)
            ) {
                usersList.forEachIndexed { index, user ->
                    val userAvatarRes = userAvatars[index % userAvatars.size]
                    Card(
                        shape = com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = (16 * uiScale).dp, vertical = (14 * uiScale).dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f).padding(end = (8 * uiScale).dp)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                                    modifier = Modifier.size((44 * uiScale).dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            painter = painterResource(id = userAvatarRes),
                                            contentDescription = "User Avatar",
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size((22 * uiScale).dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width((14 * uiScale).dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = user.fullName,
                                            fontSize = (15.5 * uiScale).sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f, fill = false)
                                        )
                                        Spacer(modifier = Modifier.width((8 * uiScale).dp))
                                        Surface(
                                            color = MaterialTheme.colorScheme.primaryContainer,
                                            shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape
                                        ) {
                                            Text(
                                                text = user.role,
                                                fontSize = (11.5 * uiScale).sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                maxLines = 1,
                                                modifier = Modifier.padding(horizontal = (10 * uiScale).dp, vertical = (3 * uiScale).dp)
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height((3 * uiScale).dp))
                                    Text(
                                        text = "@${user.username}",
                                        fontSize = (13 * uiScale).sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy((6 * uiScale).dp), verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = {
                                        editingUser = user
                                        settingsSubScreen = "EDIT_USER"
                                    },
                                    modifier = Modifier.size((34 * uiScale).dp)
                                ) {
                                    Icon(
                                        painter = painterResource(id = R.drawable.edit),
                                        contentDescription = "Edit User",
                                        tint = PaletteAmber,
                                        modifier = Modifier.size((18 * uiScale).dp)
                                    )
                                }
                                if (user.username != "admin") {
                                    IconButton(
                                        onClick = { pendingDeleteUser = user; SoundManager(ctx).vibrateDevice() },
                                        modifier = Modifier.size((34 * uiScale).dp)
                                    ) {
                                        Icon(
                                            painter = painterResource(id = R.drawable.delete),
                                            contentDescription = "Remove User",
                                            tint = PaletteRed,
                                            modifier = Modifier.size((18 * uiScale).dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    } else if (settingsSubScreen == "ADD_USER") {
        var newVerifyPassword by rememberSaveable { mutableStateOf("") }
        var addUserErrorMsg by remember { mutableStateOf<String?>(null) }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding((16 * uiScale).dp),
            verticalArrangement = Arrangement.spacedBy((16 * uiScale).dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = (4 * uiScale).dp)
            ) {
                Text(
                    text = "Add New Staff Account",
                    fontSize = (22 * uiScale).sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height((4 * uiScale).dp))
                Text(
                    text = "Create a new staff login account for cashier or administrator access.",
                    fontSize = (13 * uiScale).sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Card(
                shape = com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                modifier = Modifier.fillMaxWidth().clip(com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape)
            ) {
                Column(modifier = Modifier.padding((18 * uiScale).dp), verticalArrangement = Arrangement.spacedBy((14 * uiScale).dp)) {
                    OutlinedTextField(
                        value = newFullName,
                        onValueChange = { newFullName = it },
                        label = { Text("Full Name", fontSize = (13 * uiScale).sp) },
                        placeholder = { Text("e.g. Jane Doe", fontSize = (13 * uiScale).sp) },
                        singleLine = true,
                        shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape,
                        textStyle = TextStyle(fontSize = (14.5 * uiScale).sp, fontWeight = FontWeight.Normal, color = MaterialTheme.colorScheme.onSurface),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = newUsername,
                        onValueChange = {
                            newUsername = it
                            addUserErrorMsg = null
                        },
                        label = { Text("Username", fontSize = (13 * uiScale).sp) },
                        placeholder = { Text("e.g. cashier1", fontSize = (13 * uiScale).sp) },
                        singleLine = true,
                        shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape,
                        textStyle = TextStyle(fontSize = (14.5 * uiScale).sp, fontWeight = FontWeight.Normal, color = MaterialTheme.colorScheme.onSurface),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = newPassword,
                        onValueChange = {
                            newPassword = it
                            addUserErrorMsg = null
                        },
                        label = { Text("Password", fontSize = (13 * uiScale).sp) },
                        singleLine = true,
                        shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape,
                        textStyle = TextStyle(fontSize = (14.5 * uiScale).sp, fontWeight = FontWeight.Normal, color = MaterialTheme.colorScheme.onSurface),
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = newVerifyPassword,
                        onValueChange = {
                            newVerifyPassword = it
                            addUserErrorMsg = null
                        },
                        label = { Text("Verify Password", fontSize = (13 * uiScale).sp) },
                        placeholder = { Text("Re-enter password", fontSize = (13 * uiScale).sp) },
                        singleLine = true,
                        shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape,
                        textStyle = TextStyle(fontSize = (14.5 * uiScale).sp, fontWeight = FontWeight.Normal, color = MaterialTheme.colorScheme.onSurface),
                        isError = addUserErrorMsg != null,
                        supportingText = {
                            if (addUserErrorMsg != null) {
                                Text(addUserErrorMsg!!, color = PaletteRed, fontSize = (12 * uiScale).sp, fontWeight = FontWeight.Bold)
                            }
                        },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text("Select User Role:", fontSize = (14.5 * uiScale).sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)

                    Row(horizontalArrangement = Arrangement.spacedBy((8 * uiScale).dp)) {
                        listOf("Cashier", "Admin").forEach { roleOpt ->
                            val isSel = newRole == roleOpt
                            FilterChip(
                                selected = isSel,
                                onClick = { newRole = roleOpt },
                                label = { Text(roleOpt, fontSize = (13 * uiScale).sp, fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium) },
                                shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape,
                                modifier = Modifier.height((40 * uiScale).dp),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = Color.White,
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                    labelColor = MaterialTheme.colorScheme.onSurface
                                ),
                                border = null
                            )
                        }
                    }
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy((8 * uiScale).dp)) {
                OutlinedButton(
                    onClick = { settingsSubScreen = "USERS" },
                    modifier = Modifier.weight(1f).height((48 * uiScale).dp),
                    shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Text("Cancel", fontSize = (14.5 * uiScale).sp, fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = {
                        if (newUsername.isBlank() || newPassword.isBlank() || newFullName.isBlank()) {
                            addUserErrorMsg = "Please fill in all user fields!"
                            return@Button
                        }

                        if (newPassword != newVerifyPassword) {
                            addUserErrorMsg = "Password and Verify Password do not match!"
                            return@Button
                        }

                        val uname = newUsername.trim()
                        dbHelper.addUser(uname, newPassword, newRole, newFullName)
                        usersList = dbHelper.getAllUsers()
                        newUsername = ""
                        newPassword = ""
                        newVerifyPassword = ""
                        newFullName = ""
                        newRole = "Cashier"
                        addUserErrorMsg = null
                        onShowNotification("Staff account '@$uname' created!")
                        settingsSubScreen = "USERS"
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape,
                    modifier = Modifier
                        .weight(1f)
                        .height((48 * uiScale).dp)
                        .shadow(elevation = (2 * uiScale).dp, shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape)
                ) {
                    Text("Create Account", color = Color.White, fontSize = (14.5 * uiScale).sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    } else if (settingsSubScreen == "EDIT_USER" && editingUser != null) {
        val user = editingUser!!
        var editFullName by rememberSaveable(user.id) { mutableStateOf(user.fullName) }
        var editUsername by rememberSaveable(user.id) { mutableStateOf(user.username) }
        var editOldPassword by rememberSaveable(user.id) { mutableStateOf("") }
        var editPassword by rememberSaveable(user.id) { mutableStateOf("") }
        var editVerifyPassword by rememberSaveable(user.id) { mutableStateOf("") }
        var editRole by rememberSaveable(user.id) { mutableStateOf(user.role) }
        var passwordErrorMsg by remember { mutableStateOf<String?>(null) }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding((16 * uiScale).dp),
            verticalArrangement = Arrangement.spacedBy((16 * uiScale).dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = (4 * uiScale).dp)
            ) {
                Text(
                    text = "Edit User (@${user.username})",
                    fontSize = (22 * uiScale).sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height((4 * uiScale).dp))
                Text(
                    text = "Update full name, username, password, or access role for this account.",
                    fontSize = (13 * uiScale).sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Card(
                shape = com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                modifier = Modifier.fillMaxWidth().clip(com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape)
            ) {
                Column(modifier = Modifier.padding((18 * uiScale).dp), verticalArrangement = Arrangement.spacedBy((14 * uiScale).dp)) {
                    OutlinedTextField(
                        value = editFullName,
                        onValueChange = { editFullName = it },
                        label = { Text("Full Name", fontSize = (13 * uiScale).sp) },
                        singleLine = true,
                        shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape,
                        textStyle = TextStyle(fontSize = (14.5 * uiScale).sp, fontWeight = FontWeight.Normal, color = MaterialTheme.colorScheme.onSurface),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = editUsername,
                        onValueChange = { editUsername = it },
                        label = { Text("Username", fontSize = (13 * uiScale).sp) },
                        singleLine = true,
                        shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape,
                        textStyle = TextStyle(fontSize = (14.5 * uiScale).sp, fontWeight = FontWeight.Normal, color = MaterialTheme.colorScheme.onSurface),
                        modifier = Modifier.fillMaxWidth()
                    )

                    HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                    Text(
                        text = "Change Password (Optional)",
                        fontSize = (14.5 * uiScale).sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    OutlinedTextField(
                        value = editOldPassword,
                        onValueChange = {
                            editOldPassword = it
                            passwordErrorMsg = null
                        },
                        label = { Text("Current / Old Password", fontSize = (13 * uiScale).sp) },
                        placeholder = { Text("Enter current password to verify", fontSize = (13 * uiScale).sp) },
                        singleLine = true,
                        shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape,
                        textStyle = TextStyle(fontSize = (14.5 * uiScale).sp, fontWeight = FontWeight.Normal, color = MaterialTheme.colorScheme.onSurface),
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = editPassword,
                        onValueChange = {
                            editPassword = it
                            passwordErrorMsg = null
                        },
                        label = { Text("New Password", fontSize = (13 * uiScale).sp) },
                        placeholder = { Text("Leave blank to keep current password", fontSize = (13 * uiScale).sp) },
                        singleLine = true,
                        shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape,
                        textStyle = TextStyle(fontSize = (14.5 * uiScale).sp, fontWeight = FontWeight.Normal, color = MaterialTheme.colorScheme.onSurface),
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = editVerifyPassword,
                        onValueChange = {
                            editVerifyPassword = it
                            passwordErrorMsg = null
                        },
                        label = { Text("Verify New Password", fontSize = (13 * uiScale).sp) },
                        placeholder = { Text("Re-enter new password", fontSize = (13 * uiScale).sp) },
                        singleLine = true,
                        shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape,
                        textStyle = TextStyle(fontSize = (14.5 * uiScale).sp, fontWeight = FontWeight.Normal, color = MaterialTheme.colorScheme.onSurface),
                        isError = passwordErrorMsg != null,
                        supportingText = {
                            if (passwordErrorMsg != null) {
                                Text(passwordErrorMsg!!, color = PaletteRed, fontSize = (12 * uiScale).sp, fontWeight = FontWeight.Bold)
                            }
                        },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        modifier = Modifier.fillMaxWidth()
                    )

                    HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                    Text("User Role:", fontSize = (14.5 * uiScale).sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)

                    Row(horizontalArrangement = Arrangement.spacedBy((8 * uiScale).dp)) {
                        listOf("Cashier", "Admin").forEach { roleOpt ->
                            val isSel = editRole == roleOpt
                            FilterChip(
                                selected = isSel,
                                onClick = { editRole = roleOpt },
                                label = { Text(roleOpt, fontSize = (13 * uiScale).sp, fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium) },
                                shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape,
                                modifier = Modifier.height((40 * uiScale).dp),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = Color.White,
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                    labelColor = MaterialTheme.colorScheme.onSurface
                                ),
                                border = null
                            )
                        }
                    }
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy((8 * uiScale).dp)) {
                OutlinedButton(
                    onClick = {
                        editingUser = null
                        settingsSubScreen = "USERS"
                    },
                    modifier = Modifier.weight(1f).height((48 * uiScale).dp),
                    shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Text("Cancel", fontSize = (14.5 * uiScale).sp, fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = {
                        passwordErrorMsg = null

                        if (editUsername.isBlank() || editFullName.isBlank()) {
                            onShowNotification("Please fill in username and full name!")
                            return@Button
                        }

                        var passwordToSave: String? = null

                        if (editPassword.isNotBlank() || editVerifyPassword.isNotBlank() || editOldPassword.isNotBlank()) {
                            if (editOldPassword.isNotBlank()) {
                                val isOldValid = dbHelper.validateUserPassword(user.id, editOldPassword)
                                if (!isOldValid) {
                                    passwordErrorMsg = "Current / Old password is incorrect!"
                                    return@Button
                                }
                            } else if (currentUser.id == user.id) {
                                passwordErrorMsg = "Please enter your Current / Old Password to confirm changes!"
                                return@Button
                            }

                            if (editPassword.isBlank()) {
                                passwordErrorMsg = "Please enter a New Password!"
                                return@Button
                            }

                            if (editPassword != editVerifyPassword) {
                                passwordErrorMsg = "New Password and Verify Password do not match!"
                                return@Button
                            }

                            passwordToSave = editPassword
                        }

                        val updatedUser = editUsername.trim()
                        dbHelper.updateUser(user.id, updatedUser, passwordToSave, editRole, editFullName)
                        usersList = dbHelper.getAllUsers()
                        editingUser = null
                        onShowNotification("User account '@$updatedUser' updated!")
                        settingsSubScreen = "USERS"
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape,
                    modifier = Modifier
                        .weight(1f)
                        .height((48 * uiScale).dp)
                        .shadow(elevation = (2 * uiScale).dp, shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape)
                ) {
                    Text("Save Changes", color = Color.White, fontSize = (14.5 * uiScale).sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    } else if (settingsSubScreen == "CLOUD_SYNC") {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding((16 * uiScale).dp),
            verticalArrangement = Arrangement.spacedBy((16 * uiScale).dp)
        ) {
            // Focus Block 1: Automatic Cloud Database Sync
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape,
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding((16 * uiScale).dp), verticalArrangement = Arrangement.spacedBy((10 * uiScale).dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = (8 * uiScale).dp)) {
                            Text("Automatic Cloud Database Sync", fontSize = (16 * uiScale).sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                            Spacer(modifier = Modifier.height((2 * uiScale).dp))
                            Text("Sync transactions, menu setup & stock levels with Firebase Cloud Firestore.", fontSize = (12 * uiScale).sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(
                            checked = cloudSyncEnabled,
                            onCheckedChange = { cloudSyncEnabled = it },
                            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = MaterialTheme.colorScheme.primary)
                        )
                    }
                }
            }

            // Focus Block 2: API Server & Branch Identifiers
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape,
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding((16 * uiScale).dp), verticalArrangement = Arrangement.spacedBy((12 * uiScale).dp)) {
                    Text("API Server & Branch Identifiers", fontSize = (16 * uiScale).sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)

                    OutlinedTextField(
                        value = serverBaseUrlInput,
                        onValueChange = { serverBaseUrlInput = it },
                        label = { Text("Server API Base URL", fontSize = (11 * uiScale).sp) },
                        placeholder = { Text("https://api.infusioncafe.com/") },
                        shape = RoundedCornerShape(16.dp),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = terminalIdInput,
                        onValueChange = { terminalIdInput = it },
                        label = { Text("Terminal ID", fontSize = (11 * uiScale).sp) },
                        placeholder = { Text("TERMINAL_01") },
                        shape = RoundedCornerShape(16.dp),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = storeIdInput,
                        onValueChange = { storeIdInput = it },
                        label = { Text("Store / Branch Code", fontSize = (11 * uiScale).sp) },
                        placeholder = { Text("STORE_MAIN_01") },
                        shape = RoundedCornerShape(16.dp),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = authTokenInput,
                        onValueChange = { authTokenInput = it },
                        label = { Text("Auth Secret Token / API Key", fontSize = (11 * uiScale).sp) },
                        shape = RoundedCornerShape(16.dp),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Focus Block 3: Manual Immediate Cloud Push
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                shape = com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape,
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding((16 * uiScale).dp), verticalArrangement = Arrangement.spacedBy((10 * uiScale).dp)) {
                    Text("Manual Immediate Cloud Push", fontSize = (14.5 * uiScale).sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("Force immediate upload of all local menu setup and pending transactions to Firebase Cloud Firestore.", fontSize = (12 * uiScale).sp, color = MaterialTheme.colorScheme.onSurfaceVariant)

                    OutlinedButton(
                        onClick = {
                            dbHelper.syncAllSetupToCloud(context) { count ->
                                onShowNotification("Pushed menu setup & $count sales transactions directly to Firebase Firestore!")
                            }
                            com.example.infusion_pos.sync.SyncScheduler.scheduleImmediateSync(context)
                        },
                        modifier = Modifier.fillMaxWidth().height((44 * uiScale).dp),
                        shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy((6 * uiScale).dp)
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.cloud_sync),
                                contentDescription = "Sync Now",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size((18 * uiScale).dp)
                            )
                            Text("Sync Now with Cloud", fontSize = (12.5 * uiScale).sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Button(
                onClick = {
                    prefsManager.saveCloudSyncConfig(
                        enabled = cloudSyncEnabled,
                        baseUrl = serverBaseUrlInput.trim(),
                        terminalId = terminalIdInput.trim(),
                        storeId = storeIdInput.trim(),
                        authToken = authTokenInput.trim(),
                        syncFrequency = syncFreqInput
                    )

                    if (cloudSyncEnabled) {
                        dbHelper.syncAllSetupToCloud(context) { count ->
                            onShowNotification("Uploaded menu setup & $count sales orders to Firebase Cloud Database!")
                        }
                        com.example.infusion_pos.sync.SyncScheduler.schedulePeriodicSync(context)
                    } else {
                        onShowNotification("Cloud Sync disabled.")
                    }

                    settingsSubScreen = "CONNECTIONS"
                },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape,
                modifier = Modifier
                    .fillMaxWidth()
                    .height((48 * uiScale).dp)
                    .shadow(elevation = (2 * uiScale).dp, shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape)
            ) {
                Text("Save Configuration", color = Color.White, fontSize = (15 * uiScale).sp, fontWeight = FontWeight.Bold)
            }
        }
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(start = (16 * uiScale).dp, end = (16 * uiScale).dp, top = (4 * uiScale).dp, bottom = (16 * uiScale).dp),
            verticalArrangement = Arrangement.spacedBy((12 * uiScale).dp)
        ) {
            // 1. User Management (for Admins)
            if (currentUser.role == "Admin") {
                Card(
                    shape = com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape)
                        .clickable { settingsSubScreen = "USERS" }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding((14 * uiScale).dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            SettingsIconBadge(
                                painter = painterResource(id = R.drawable.user_management),
                                contentDescription = "User Management",
                                iconColor = Color(0xFF00897B),
                                uiScale = uiScale
                            )
                            Spacer(modifier = Modifier.width((16 * uiScale).dp))
                            Column {
                                Text("User Management", fontSize = (14.5 * uiScale).sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                                Spacer(modifier = Modifier.height((2 * uiScale).dp))
                                Text("${usersList.size} active users", fontSize = (12.5 * uiScale).sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                        Icon(
                            painter = painterResource(id = R.drawable.expand),
                            contentDescription = "Open",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size((18 * uiScale).dp)
                        )
                    }
                }
            }

            // Connections (Thermal Printer & Cloud Sync Hub)
            Card(
                shape = com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape)
                    .clickable { settingsSubScreen = "CONNECTIONS" }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding((14 * uiScale).dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        SettingsIconBadge(
                            painter = painterResource(id = R.drawable.wifi),
                            contentDescription = "Connections",
                            iconColor = Color(0xFF1E88E5),
                            uiScale = uiScale
                        )
                        Spacer(modifier = Modifier.width((16 * uiScale).dp))
                        Column {
                            Text("Connections", fontSize = (14.5 * uiScale).sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                            Spacer(modifier = Modifier.height((2 * uiScale).dp))
                            val isCloudOn = prefsManager.isCloudSyncEnabled()
                            val printerLabel = if (prefsManager.getPrinterConnectionType() == "BLUETOOTH") "Bluetooth Printer" else "Wi-Fi Printer"
                            val cloudLabel = if (isCloudOn) "Cloud Sync ON" else "Cloud Sync OFF"
                            Text("$printerLabel • $cloudLabel", fontSize = (12.5 * uiScale).sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                    Icon(
                        painter = painterResource(id = R.drawable.expand),
                        contentDescription = "Open",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size((18 * uiScale).dp)
                    )
                }
            }

            // 2. Reports
            Card(
                shape = com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape)
                    .clickable { settingsSubScreen = "EXPORT" }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding((14 * uiScale).dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        SettingsIconBadge(
                            painter = painterResource(id = R.drawable.file_export),
                            contentDescription = "Reports",
                            iconColor = Color(0xFF5E35B1),
                            uiScale = uiScale
                        )
                        Spacer(modifier = Modifier.width((16 * uiScale).dp))
                        Column {
                            Text("Reports", fontSize = (14.5 * uiScale).sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                            Spacer(modifier = Modifier.height((2 * uiScale).dp))
                            Text("Database backup & reports", fontSize = (12.5 * uiScale).sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                    Icon(
                        painter = painterResource(id = R.drawable.expand),
                        contentDescription = "Open",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size((18 * uiScale).dp)
                    )
                }
            }

            // 4. Product Management
            Card(
                shape = com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape)
                    .clickable { settingsSubScreen = "PRODUCT_HUB" }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding((14 * uiScale).dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        SettingsIconBadge(
                            painter = painterResource(id = R.drawable.product_management),
                            contentDescription = "Product Management",
                            iconColor = Color(0xFFFB8C00),
                            uiScale = uiScale
                        )
                        Spacer(modifier = Modifier.width((16 * uiScale).dp))
                        Column {
                            Text("Product Management", fontSize = (14.5 * uiScale).sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                            Spacer(modifier = Modifier.height((2 * uiScale).dp))
                            Text("${products.size} menu items & categories", fontSize = (12.5 * uiScale).sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                    Icon(
                        painter = painterResource(id = R.drawable.expand),
                        contentDescription = "Open",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size((18 * uiScale).dp)
                    )
                }
            }

            // Sound and Vibrations
            Card(
                shape = com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape)
                    .clickable { onSettingsSubScreenChange("NOTIFICATION_SOUND") }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding((14 * uiScale).dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        SettingsIconBadge(
                            painter = painterResource(id = R.drawable.volume_up),
                            contentDescription = "Sound and Vibrations",
                            iconColor = Color(0xFF2E7D32),
                            uiScale = uiScale
                        )
                        Spacer(modifier = Modifier.width((16 * uiScale).dp))
                        Column {
                            Text("Sound and Vibrations", fontSize = (14.5 * uiScale).sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                            Spacer(modifier = Modifier.height((2 * uiScale).dp))
                            val soundChoice = prefsManager.getSelectedSoundChoice()
                            val soundDisplayName = when (soundChoice) {
                                "cash_register" -> "Cash Register"
                                "soft_chime" -> "Soft Chime"
                                "pop" -> "Pop"
                                "silent" -> "Silent"
                                "system_default" -> "System Default"
                                "custom" -> "Custom Audio"
                                else -> "Cash Register"
                            }
                            val soundEnabled = prefsManager.getSoundEffectsEnabled()
                            val vibEnabled = prefsManager.isVibrationEnabled()
                            val soundState = if (soundEnabled || vibEnabled) "Sound & Vibration ON" else "Sound & Vibration OFF"
                            Text("$soundDisplayName • $soundState", fontSize = (12.5 * uiScale).sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                    Icon(
                        painter = painterResource(id = R.drawable.expand),
                        contentDescription = "Open",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size((18 * uiScale).dp)
                    )
                }
            }

            // 5. Appearance
            Card(
                shape = com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape)
                    .clickable { settingsSubScreen = "APPEARANCE" }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding((14 * uiScale).dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        SettingsIconBadge(
                            painter = painterResource(id = R.drawable.appearance),
                            contentDescription = "Appearance",
                            iconColor = Color(0xFFE91E63),
                            uiScale = uiScale
                        )
                        Spacer(modifier = Modifier.width((16 * uiScale).dp))
                        Column {
                            Text("Appearance", fontSize = (14.5 * uiScale).sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                            Spacer(modifier = Modifier.height((2 * uiScale).dp))
                            val modeText = if (selectedMode == com.example.infusion_pos.ui.theme.PosModeOption.DARK || (selectedMode == com.example.infusion_pos.ui.theme.PosModeOption.SYSTEM && isSystemInDarkTheme())) "Dark" else "Light"
                            val accentText = selectedAccent.name.lowercase(Locale.US).split("_").joinToString(" ") { c -> c.replaceFirstChar { it.uppercase() } }
                            val scaleText = when {
                                uiScale <= 0.85f -> "Small"
                                uiScale >= 1.15f -> "Large"
                                else -> "Medium"
                            }
                            Text("$modeText • $accentText • $scaleText", fontSize = (12.5 * uiScale).sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                    Icon(
                        painter = painterResource(id = R.drawable.expand),
                        contentDescription = "Open",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size((18 * uiScale).dp)
                    )
                }
            }

            // Recycle Bin
            Card(
                shape = OneUiTokens.FocusBlockShape,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(OneUiTokens.FocusBlockShape)
                    .clickable { settingsSubScreen = "RECYCLE_BIN" }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding((14 * uiScale).dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        SettingsIconBadge(
                            painter = painterResource(id = R.drawable.delete),
                            contentDescription = "Recycle Bin",
                            iconColor = PaletteAmber,
                            uiScale = uiScale
                        )
                        Spacer(modifier = Modifier.width((16 * uiScale).dp))
                        Column {
                            Text("Recycle Bin", fontSize = (14.5 * uiScale).sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                            Spacer(modifier = Modifier.height((2 * uiScale).dp))
                            Text("Deleted items & categories", fontSize = (12.5 * uiScale).sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                    Icon(
                        painter = painterResource(id = R.drawable.expand),
                        contentDescription = "Open",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size((18 * uiScale).dp)
                    )
                }
            }

            // 6. About
            Card(
                shape = com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape)
                    .clickable { settingsSubScreen = "ABOUT" }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding((14 * uiScale).dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        SettingsIconBadge(
                            painter = painterResource(id = R.drawable.about),
                            contentDescription = "About",
                            iconColor = Color(0xFF546E7A),
                            uiScale = uiScale
                        )
                        Spacer(modifier = Modifier.width((16 * uiScale).dp))
                        Column {
                            Text("About", fontSize = (14.5 * uiScale).sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                            Spacer(modifier = Modifier.height((2 * uiScale).dp))
                            Text("Version $versionName", fontSize = (12.5 * uiScale).sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                    Icon(
                        painter = painterResource(id = R.drawable.expand),
                        contentDescription = "Open",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size((18 * uiScale).dp)
                    )
                }
            }
        }
    }

    pendingDeleteUser?.let { user ->
        AlertDialog(
            onDismissRequest = { pendingDeleteUser = null },
            containerColor = MaterialTheme.colorScheme.surface,
            shape = com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape,
            modifier = Modifier.widthIn(max = (400 * uiScale).dp).fillMaxWidth(0.92f).clip(com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape),
            title = {
                Text(
                    "Remove User?",
                    fontSize = (16 * uiScale).sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    "Are you sure you want to remove user account \"${user.fullName} (@${user.username})\"? This action cannot be undone.",
                    fontSize = (13 * uiScale).sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (user.id == currentUser.id) {
                            onShowNotification("Cannot delete the currently logged-in account!")
                        } else {
                            val deletedUsername = user.username
                            dbHelper.deleteUser(user.id)
                            usersList = dbHelper.getAllUsers()
                            onShowNotification("User account '@$deletedUsername' removed!")
                        }
                        pendingDeleteUser = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PaletteRed),
                    shape = com.example.infusion_pos.shared.theme.OneUiTokens.PillShape
                ) {
                    Text("Delete", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteUser = null }) {
                    Text("Cancel", color = MaterialTheme.colorScheme.onSurface)
                }
            }
        )
    }
}