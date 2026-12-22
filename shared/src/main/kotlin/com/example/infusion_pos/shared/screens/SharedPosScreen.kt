package com.example.infusion_pos.shared.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.offset
import androidx.compose.animation.animateContentSize
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import com.example.infusion_pos.shared.components.OneUiPillButton
import com.example.infusion_pos.shared.components.touchAndMouseScrollable
import com.example.infusion_pos.shared.components.launchWindowsTouchKeyboard
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.toComposeImageBitmap
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import com.example.infusion_pos.shared.theme.OneUiTokens
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.ui.text.TextStyle
import kotlin.math.roundToInt
import com.example.infusion_pos.shared.theme.parseHexColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import com.example.infusion_pos.shared.sync.DesktopFirestoreRealtime
import com.example.infusion_pos.shared.sync.DesktopFirestoreSync
import com.example.infusion_pos.shared.sync.DesktopLocalStore
import com.example.infusion_pos.shared.sync.DesktopPosSnapshot
import com.example.infusion_pos.shared.sync.RealtimeCallbacks
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import com.example.infusion_pos.shared.models.OrderHistoryItem
import java.util.Locale
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.painterResource
import com.example.infusion_pos.shared.components.PosSearchBar
import com.example.infusion_pos.shared.models.CartItem
import com.example.infusion_pos.shared.models.CategoryItem
import com.example.infusion_pos.shared.models.PendingOrder
import com.example.infusion_pos.shared.models.Product
import com.example.infusion_pos.shared.models.RawMaterialItem
import com.example.infusion_pos.shared.models.RecipeBOMItem
import com.example.infusion_pos.shared.models.User
import com.example.infusion_pos.shared.theme.AccentColorPresets
import com.example.infusion_pos.shared.theme.InfusionTheme
import com.example.infusion_pos.shared.theme.PaletteAmber
import com.example.infusion_pos.shared.theme.PaletteGreen
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.ui.zIndex
import com.example.infusion_pos.shared.theme.PaletteRed
import com.example.infusion_pos.shared.theme.PosAccentOption
import com.example.infusion_pos.shared.theme.PosModeOption
import com.example.infusion_pos.shared.theme.parsePosAccentOption
import com.example.infusion_pos.shared.theme.parsePosModeOption
import java.util.Collections
import kotlin.math.abs

private fun sortProductsByCategoryOrder(
    products: MutableList<Product>,
    categories: List<CategoryItem>
) {
    val orderMap = categories.associate { it.name.trim().lowercase(Locale.US) to it.sortOrder }
    val sorted = products.sortedWith(
        compareBy<Product>(
            { orderMap[it.category.trim().lowercase(Locale.US)] ?: 999 },
            { it.category.lowercase(Locale.US) },
            { it.name.lowercase(Locale.US) }
        )
    )
    if (products.toList() != sorted) {
        products.clear()
        products.addAll(sorted)
    }
}

object SharedPaymentFeeCalculator {
    data class FeeCalculationResult(
        val grossAmount: Double,
        val feeRate: Double,
        val feePercentage: Double,
        val feeAmount: Double,
        val netAmount: Double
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
                cleanMethod.contains("Wallet", ignoreCase = true) -> 0.01
            cleanMethod.contains("Card", ignoreCase = true) ||
                cleanMethod.contains("Credit", ignoreCase = true) ||
                cleanMethod.contains("Debit", ignoreCase = true) ||
                cleanMethod.contains("Visa", ignoreCase = true) ||
                cleanMethod.contains("Mastercard", ignoreCase = true) -> 0.03
            cleanMethod.startsWith("Split", ignoreCase = true) -> {
                val qrVal = Regex("""(?:GCash|Maya|QR|E-Wallet):\s*₱?([\d.]+)""").find(cleanMethod)?.groupValues?.get(1)?.toDoubleOrNull() ?: 0.0
                val cardVal = Regex("""Card:\s*₱?([\d.]+)""").find(cleanMethod)?.groupValues?.get(1)?.toDoubleOrNull() ?: 0.0
                val totalFee = (qrVal * 0.01) + (cardVal * 0.03)
                if (grossAmount > 0.0) totalFee / grossAmount else 0.0
            }
            else -> 0.0
        }
        val feeAmt = kotlin.math.round(grossAmount * feeRate * 100.0) / 100.0
        val netAmt = kotlin.math.max(0.0, kotlin.math.round((grossAmount - feeAmt) * 100.0) / 100.0)
        val feePct = kotlin.math.round(feeRate * 100.0 * 100.0) / 100.0
        return FeeCalculationResult(grossAmount, feeRate, feePct, feeAmt, netAmt)
    }
}

fun extractQueueNumber(name: String): Int? {
    val regex = Regex("""(?:Customer\s*|#)(\d+)""", RegexOption.IGNORE_CASE)
    val match = regex.find(name)
    return match?.groupValues?.get(1)?.toIntOrNull()
}

fun getNextDailyCustomerNumber(orderHistoryList: List<OrderHistoryItem>, pendingOrders: List<PendingOrder>): Int {
    val todayDateStr = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    var maxNum = 0

    for (item in orderHistoryList) {
        if (item.timestamp.startsWith(todayDateStr)) {
            val num = extractQueueNumber(item.customerName)
            if (num != null && num > maxNum) {
                maxNum = num
            }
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

fun formatCustomerName(typedText: String, nextNum: Int): String {
    val trimmed = typedText.trim()
    return when {
        trimmed.isBlank() -> "Customer $nextNum"
        extractQueueNumber(trimmed) != null || trimmed.equals("Walk-in", ignoreCase = true) || trimmed.equals("Walk-in Customer", ignoreCase = true) -> trimmed
        else -> "$trimmed (#$nextNum)"
    }
}

val defaultSampleCategories = listOf(
    CategoryItem(1, "Classic Coffee", 1),
    CategoryItem(2, "Non-Coffee", 2),
    CategoryItem(3, "Signature Infusions", 3),
    CategoryItem(4, "Botanical Brews", 4),
    CategoryItem(5, "All-Day Breakfast", 5),
    CategoryItem(6, "Pasta Specials", 6),
    CategoryItem(7, "Mains & Sandwiches", 7),
    CategoryItem(8, "Savory Snacks", 8),
    CategoryItem(9, "Add-on Extras", 9),
    CategoryItem(10, "Pastries", 10),
    CategoryItem(11, "Souvenirs", 11)
)

val defaultSampleProducts = listOf(
    Product(1, "Americano", "Classic Coffee", 85.0, 95.0),
    Product(2, "Cappuccino", "Classic Coffee", 100.0, 0.0),
    Product(3, "Latte", "Classic Coffee", 100.0, 115.0),
    Product(4, "Vanilla Latte", "Classic Coffee", 100.0, 120.0),
    Product(5, "Oreo Latte", "Classic Coffee", 0.0, 120.0),
    Product(6, "Biscoff Latte", "Classic Coffee", 110.0, 130.0),
    Product(7, "Almond Latte", "Classic Coffee", 100.0, 120.0),
    Product(8, "Salted Caramel Latte", "Classic Coffee", 110.0, 130.0),
    Product(9, "Caramel Macchiato", "Classic Coffee", 100.0, 120.0),
    Product(10, "Café con Leche", "Classic Coffee", 100.0, 120.0),
    Product(11, "Mocha", "Classic Coffee", 100.0, 120.0),
    Product(12, "Peppermint Mocha", "Classic Coffee", 110.0, 130.0),

    Product(13, "Matcha Latte", "Non-Coffee", 110.0, 130.0),
    Product(14, "Strawberry & Matcha", "Non-Coffee", 0.0, 130.0),
    Product(15, "Strawberry Blink", "Non-Coffee", 0.0, 130.0),
    Product(16, "Signature Chocolate", "Non-Coffee", 110.0, 130.0),

    Product(17, "Strawberry & Kiwi", "Signature Infusions", 0.0, 80.0),
    Product(18, "Lychee & Cherry", "Signature Infusions", 0.0, 80.0),
    Product(19, "Honey Ginger & Mango", "Signature Infusions", 0.0, 80.0),
    Product(20, "Cucumber & Lime", "Signature Infusions", 0.0, 80.0),
    Product(21, "Lemon & Passion Fruit", "Signature Infusions", 0.0, 80.0),

    Product(22, "Summer Blossoms", "Botanical Brews", 60.0, 75.0),
    Product(23, "Lavender Haze", "Botanical Brews", 60.0, 75.0),
    Product(24, "Midnight Meadow", "Botanical Brews", 60.0, 75.0),
    Product(25, "Imperial Leaf", "Botanical Brews", 60.0, 75.0),
    Product(26, "Velvet Petal", "Botanical Brews", 60.0, 75.0),
    Product(27, "Scarlet Sip", "Botanical Brews", 60.0, 75.0),

    Product(28, "Pomodoro", "Pasta Specials", 0.0, 140.0),
    Product(29, "Carbonara", "Pasta Specials", 0.0, 150.0),
    Product(30, "Pesto", "Pasta Specials", 0.0, 160.0),
    Product(31, "Chicken Parmigiana", "Pasta Specials", 0.0, 199.0),

    Product(32, "Spam", "All-Day Breakfast", 0.0, 120.0),
    Product(33, "Corned Beef", "All-Day Breakfast", 0.0, 120.0),
    Product(34, "Hotdog", "All-Day Breakfast", 0.0, 120.0),
    Product(35, "Burger Steak", "All-Day Breakfast", 0.0, 130.0),
    Product(36, "Honey Soy Chicken", "All-Day Breakfast", 0.0, 130.0),

    Product(37, "Solo Classic Ham Pizza", "Mains & Sandwiches", 0.0, 89.0),
    Product(38, "Pita Wrap", "Mains & Sandwiches", 0.0, 129.0),
    Product(39, "Burger", "Mains & Sandwiches", 0.0, 99.0),
    Product(40, "Chicken Fillet Sandwich", "Mains & Sandwiches", 0.0, 109.0),

    Product(41, "French Fries", "Savory Snacks", 0.0, 60.0),
    Product(42, "Fries Overload", "Savory Snacks", 0.0, 120.0),
    Product(43, "Loaded Nachos", "Savory Snacks", 0.0, 130.0),
    Product(44, "Siomai", "Savory Snacks", 0.0, 30.0),

    Product(45, "Extra Espresso Shot", "Add-on Extras", 0.0, 30.0),
    Product(46, "Flavored Syrup", "Add-on Extras", 0.0, 20.0),
    Product(47, "Whipped Cream", "Add-on Extras", 0.0, 30.0),
    Product(48, "Oat Milk", "Add-on Extras", 0.0, 35.0),
    Product(49, "Plain Rice", "Add-on Extras", 0.0, 20.0),
    Product(50, "Garlic Rice", "Add-on Extras", 0.0, 25.0),
    Product(51, "French Toast", "Add-on Extras", 0.0, 45.0),
    Product(52, "Pancake", "Add-on Extras", 0.0, 60.0),

    Product(53, "Croissant", "Pastries", 0.0, 75.0),
    Product(54, "Chocolate Muffin", "Pastries", 0.0, 65.0),
    Product(55, "Blueberry Muffin", "Pastries", 0.0, 65.0),
    Product(56, "Cinnamon Roll", "Pastries", 0.0, 70.0),
    Product(57, "Cheese Danish", "Pastries", 0.0, 75.0),
    Product(58, "Chocolate Brownie", "Pastries", 0.0, 60.0),
    Product(59, "Red Velvet Cupcake", "Pastries", 0.0, 70.0),
    Product(60, "Banana Bread Slice", "Pastries", 0.0, 55.0),
    Product(61, "Cookie (Chocolate Chip)", "Pastries", 0.0, 45.0),
    Product(62, "Cheesecake Slice", "Pastries", 0.0, 110.0),

    Product(63, "Infusion Coffee Mug", "Souvenirs", 0.0, 250.0),
    Product(64, "Insulated Tumbler 500ml", "Souvenirs", 0.0, 450.0),
    Product(65, "Canvas Tote Bag", "Souvenirs", 0.0, 180.0),
    Product(66, "Whole Coffee Beans 250g", "Souvenirs", 0.0, 350.0),
    Product(67, "Ground Coffee Beans 250g", "Souvenirs", 0.0, 350.0),
    Product(68, "Infusion Drip Coffee Box", "Souvenirs", 0.0, 280.0),
    Product(69, "Custom Coaster Set", "Souvenirs", 0.0, 120.0),
    Product(70, "Infusion Enamel Pin", "Souvenirs", 0.0, 85.0),
    Product(71, "Gift Voucher ₱500", "Souvenirs", 0.0, 500.0)
)

val defaultSamplePendingOrders = mutableListOf<PendingOrder>()

val defaultSampleRawMaterials = listOf(
    RawMaterialItem(1, "Coffee Beans", 5000.0, "g", 10.0, "Raw Ingredients", 0.0, "RAW_001"),
    RawMaterialItem(2, "Full Cream Milk", 10000.0, "ml", 10.0, "Raw Ingredients", 0.0, "RAW_002"),
    RawMaterialItem(3, "Oat Milk", 5000.0, "ml", 10.0, "Raw Ingredients", 0.0, "RAW_003"),
    RawMaterialItem(4, "Sugar Syrup", 2000.0, "ml", 10.0, "Raw Ingredients", 0.0, "RAW_004"),
    RawMaterialItem(5, "Paper Cups", 5.0, "pcs", 10.0, "Raw Ingredients", 0.0, "RAW_005"),
    RawMaterialItem(6, "Pasta Noodle", 5000.0, "g", 10.0, "Raw Ingredients", 0.0, "RAW_006"),
    RawMaterialItem(7, "Rice", 10000.0, "g", 10.0, "Raw Ingredients", 0.0, "RAW_007"),
    RawMaterialItem(8, "Egg", 8.0, "pcs", 10.0, "Raw Ingredients", 0.0, "RAW_008"),
    RawMaterialItem(9, "Siomai", 200.0, "pcs", 10.0, "Raw Ingredients", 0.0, "RAW_009")
)

val defaultSampleBOMList = mutableListOf<RecipeBOMItem>()

val defaultSampleUsers = listOf(
    User(1, "admin", "Admin", "Administrator")
)

val defaultSampleOrderHistory = mutableListOf<OrderHistoryItem>()

fun getSmartQuickCashAmounts(finalDue: Double): List<Double> {
    if (finalDue <= 0.0) return listOf(5.0, 10.0, 20.0, 50.0, 100.0, 200.0, 500.0, 1000.0)

    val list = mutableListOf<Double>()
    list.add(finalDue)

    val standardDenominations = listOf(
        5.0, 10.0, 15.0, 20.0, 25.0, 30.0, 40.0, 50.0, 60.0, 70.0, 80.0, 90.0,
        100.0, 150.0, 200.0, 250.0, 300.0, 400.0, 500.0, 600.0, 700.0, 800.0, 900.0, 1000.0
    )

    for (bill in standardDenominations) {
        if (bill > finalDue + 0.01 && !list.contains(bill)) {
            list.add(bill)
        }
    }

    val ceil5 = kotlin.math.ceil(finalDue / 5.0) * 5.0
    val ceil10 = kotlin.math.ceil(finalDue / 10.0) * 10.0
    val ceil20 = kotlin.math.ceil(finalDue / 20.0) * 20.0
    val ceil50 = kotlin.math.ceil(finalDue / 50.0) * 50.0
    val ceil100 = kotlin.math.ceil(finalDue / 100.0) * 100.0
    val ceil200 = kotlin.math.ceil(finalDue / 200.0) * 200.0
    val ceil500 = kotlin.math.ceil(finalDue / 500.0) * 500.0
    val ceil1000 = kotlin.math.ceil(finalDue / 1000.0) * 1000.0
    val next1000 = kotlin.math.ceil((finalDue + 1.0) / 1000.0) * 1000.0
    val next2000 = kotlin.math.ceil((finalDue + 1.0) / 2000.0) * 2000.0

    val dynamicCandidates = listOf(
        ceil5, ceil10, ceil20, ceil50, ceil100, ceil200, ceil500, ceil1000, ceil1000 + 500.0, next1000, next1000 + 500.0, next2000
    )

    for (candidate in dynamicCandidates) {
        if (candidate > finalDue + 0.01 && !list.contains(candidate)) {
            list.add(candidate)
        }
    }

    val exact = list.first()
    val sortedRemaining = list.drop(1).distinct().filter { it > finalDue + 0.01 }.sorted()

    val result = mutableListOf(exact)
    result.addAll(sortedRemaining)

    return if (result.size > 12) result.take(12) else result
}

@Composable
fun TouchNumpad(
    onDigitClick: (String) -> Unit,
    onBackspaceClick: () -> Unit,
    onClearAllClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val keys = listOf(
        listOf("1", "2", "3"),
        listOf("4", "5", "6"),
        listOf("7", "8", "9"),
        listOf(".", "0", "00")
    )

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        keys.forEach { row ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                row.forEach { digit ->
                    Button(
                        onClick = { onDigitClick(digit) },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        contentPadding = PaddingValues(0.dp),
                        modifier = Modifier.weight(1f).height(44.dp)
                    ) {
                        Text(
                            text = digit,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Button(
                onClick = onClearAllClick,
                colors = ButtonDefaults.buttonColors(containerColor = PaletteAmber),
                shape = RoundedCornerShape(6.dp),
                contentPadding = PaddingValues(0.dp),
                modifier = Modifier.weight(1f).height(44.dp)
            ) {
                Text("Clear", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
            Button(
                onClick = onBackspaceClick,
                colors = ButtonDefaults.buttonColors(containerColor = PaletteRed),
                shape = RoundedCornerShape(6.dp),
                contentPadding = PaddingValues(0.dp),
                modifier = Modifier.weight(1f).height(44.dp)
            ) {
                Text("⌫ Back", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
        }
    }
}

fun repairDesktopProductCategories(productsList: MutableList<Product>, categoriesList: MutableList<CategoryItem>) {
    val categoryMap = mapOf(
        "americano" to "Classic Coffee",
        "cappuccino" to "Classic Coffee",
        "latte" to "Classic Coffee",
        "vanilla latte" to "Classic Coffee",
        "oreo latte" to "Classic Coffee",
        "biscoff latte" to "Classic Coffee",
        "almond latte" to "Classic Coffee",
        "salted caramel latte" to "Classic Coffee",
        "caramel macchiato" to "Classic Coffee",
        "café con leche" to "Classic Coffee",
        "cafe con leche" to "Classic Coffee",
        "mocha" to "Classic Coffee",
        "peppermint mocha" to "Classic Coffee",

        "matcha latte" to "Non-Coffee",
        "strawberry & matcha" to "Non-Coffee",
        "strawberry blink" to "Non-Coffee",
        "signature chocolate" to "Non-Coffee",

        "strawberry & kiwi" to "Signature Infusions",
        "lychee & cherry" to "Signature Infusions",
        "honey ginger & mango" to "Signature Infusions",
        "cucumber & lime" to "Signature Infusions",
        "lemon & passion fruit" to "Signature Infusions",

        "summer blossoms" to "Botanical Brews",
        "lavender haze" to "Botanical Brews",
        "midnight meadow" to "Botanical Brews",
        "imperial leaf" to "Botanical Brews",
        "velvet petal" to "Botanical Brews",
        "scarlet sip" to "Botanical Brews",

        "pomodoro" to "Pasta Specials",
        "carbonara" to "Pasta Specials",
        "pesto" to "Pasta Specials",
        "chicken parmigiana" to "Pasta Specials",

        "spam" to "All-Day Breakfast",
        "corned beef" to "All-Day Breakfast",
        "hotdog" to "All-Day Breakfast",
        "burger steak" to "All-Day Breakfast",
        "honey soy chicken" to "All-Day Breakfast",

        "solo classic ham pizza" to "Mains & Sandwiches",
        "pita wrap" to "Mains & Sandwiches",
        "burger" to "Mains & Sandwiches",
        "chicken fillet sandwich" to "Mains & Sandwiches",

        "french fries" to "Savory Snacks",
        "fries overload" to "Savory Snacks",
        "loaded nachos" to "Savory Snacks",
        "siomai" to "Savory Snacks",

        "extra espresso shot" to "Add-on Extras",
        "flavored syrup" to "Add-on Extras",
        "whipped cream" to "Add-on Extras",
        "oat milk" to "Add-on Extras",
        "plain rice" to "Add-on Extras",
        "garlic rice" to "Add-on Extras",
        "french toast" to "Add-on Extras",
        "pancake" to "Add-on Extras",

        "croissant" to "Pastries",
        "chocolate muffin" to "Pastries",
        "blueberry muffin" to "Pastries",
        "cinnamon roll" to "Pastries",
        "cheese danish" to "Pastries",
        "chocolate brownie" to "Pastries",
        "red velvet cupcake" to "Pastries",
        "banana bread slice" to "Pastries",
        "cookie (chocolate chip)" to "Pastries",
        "cheesecake slice" to "Pastries",

        "infusion coffee mug" to "Souvenirs",
        "insulated tumbler 500ml" to "Souvenirs",
        "canvas tote bag" to "Souvenirs",
        "whole coffee beans 250g" to "Souvenirs",
        "ground coffee beans 250g" to "Souvenirs",
        "infusion drip coffee box" to "Souvenirs",
        "custom coaster set" to "Souvenirs",
        "infusion enamel pin" to "Souvenirs",
        "gift voucher ₱500" to "Souvenirs"
    )

    val defaultCats = listOf(
        "Classic Coffee", "Non-Coffee", "Signature Infusions", "Botanical Brews",
        "All-Day Breakfast", "Pasta Specials", "Mains & Sandwiches", "Savory Snacks", "Add-on Extras",
        "Pastries", "Souvenirs"
    )
    for ((index, catName) in defaultCats.withIndex()) {
        if (categoriesList.none { it.name.trim().equals(catName, ignoreCase = true) }) {
            categoriesList.add(CategoryItem(index + 1, catName, index + 1))
        }
    }

    for (i in productsList.indices) {
        val prod = productsList[i]
        val lowerName = prod.name.trim().lowercase()
        val mappedCat = categoryMap[lowerName]
        if (mappedCat != null && prod.category != mappedCat) {
            productsList[i] = prod.copy(category = mappedCat)
        } else if (prod.category.equals("Uncategorized", ignoreCase = true) || prod.category.isBlank()) {
            val autoCat = when {
                lowerName.contains("coffee") || lowerName.contains("latte") || lowerName.contains("espresso") || lowerName.contains("cappuccino") || lowerName.contains("macchiato") || lowerName.contains("mocha") -> "Classic Coffee"
                lowerName.contains("matcha") || lowerName.contains("chocolate") || lowerName.contains("blink") -> "Non-Coffee"
                lowerName.contains("infusion") || lowerName.contains("tea") || lowerName.contains("blossom") || lowerName.contains("leaf") || lowerName.contains("haze") || lowerName.contains("meadow") -> "Signature Infusions"
                lowerName.contains("pasta") || lowerName.contains("carbonara") || lowerName.contains("pomodoro") || lowerName.contains("pesto") -> "Pasta Specials"
                lowerName.contains("muffin") || lowerName.contains("croissant") || lowerName.contains("pastry") || lowerName.contains("cake") || lowerName.contains("cookie") || lowerName.contains("brownie") || lowerName.contains("bread") || lowerName.contains("danish") || lowerName.contains("roll") || lowerName.contains("cupcake") -> "Pastries"
                lowerName.contains("mug") || lowerName.contains("tumbler") || lowerName.contains("tote") || lowerName.contains("beans") || lowerName.contains("drip") || lowerName.contains("coaster") || lowerName.contains("pin") || lowerName.contains("voucher") || lowerName.contains("souvenir") -> "Souvenirs"
                lowerName.contains("rice") || lowerName.contains("spam") || lowerName.contains("beef") || lowerName.contains("egg") || lowerName.contains("breakfast") -> "All-Day Breakfast"
                lowerName.contains("pizza") || lowerName.contains("sandwich") || lowerName.contains("wrap") || lowerName.contains("burger") -> "Mains & Sandwiches"
                lowerName.contains("fries") || lowerName.contains("nachos") || lowerName.contains("siomai") || lowerName.contains("snack") -> "Savory Snacks"
                else -> "Add-on Extras"
            }
            productsList[i] = prod.copy(category = autoCat)
        }
    }
}

@Composable
fun SharedPosScreen(
    products: List<Product> = defaultSampleProducts,
    currentUser: User = User(1, "admin", "Admin", "Administrator"),
    onLogout: () -> Unit = {}
) {
    val savedSnapshot = remember { DesktopLocalStore.load() }

    var selectedAccent by remember { mutableStateOf(parsePosAccentOption(savedSnapshot.themeAccent)) }
    var selectedMode by remember { mutableStateOf(parsePosModeOption(savedSnapshot.themeMode)) }
    var customAccentHex by remember { mutableStateOf(savedSnapshot.customAccentHex.ifBlank { "2F855A" }) }
    var enablePastelTileAccents by remember { mutableStateOf(savedSnapshot.enablePastelTileAccents) }
    var selectedTab by remember { mutableIntStateOf(0) }
    var uiScale by remember { mutableFloatStateOf(savedSnapshot.uiScale) }
    var searchQuery by rememberSaveable { mutableStateOf("") }

    val productsList = remember {
        mutableStateListOf<Product>().apply {
            addAll(if (savedSnapshot.hasSavedCatalog && savedSnapshot.products.isNotEmpty()) savedSnapshot.products else products)
        }
    }
    val categoriesList = remember {
        mutableStateListOf<CategoryItem>().apply {
            addAll(if (savedSnapshot.hasSavedCatalog && savedSnapshot.categories.isNotEmpty()) savedSnapshot.categories else defaultSampleCategories)
        }
    }

    remember(Unit) {
        repairDesktopProductCategories(productsList, categoriesList)
    }

    remember {
        repairDesktopProductCategories(productsList, categoriesList)
    }
    val cartItems = remember { mutableStateListOf<CartItem>() }
    val pendingOrders = remember { mutableStateListOf<PendingOrder>().apply { addAll(defaultSamplePendingOrders) } }
    val rawMaterials = remember {
        mutableStateListOf<RawMaterialItem>().apply {
            addAll(if (savedSnapshot.hasSavedCatalog && savedSnapshot.inventory.isNotEmpty()) savedSnapshot.inventory else defaultSampleRawMaterials)
        }
    }
    val recipeBOMList = remember {
        mutableStateListOf<RecipeBOMItem>().apply {
            addAll(if (savedSnapshot.hasSavedCatalog) savedSnapshot.bomList else defaultSampleBOMList)
        }
    }
    val usersList = remember {
        mutableStateListOf<User>().apply {
            addAll(if (savedSnapshot.hasSavedCatalog && savedSnapshot.users.isNotEmpty()) savedSnapshot.users else defaultSampleUsers)
        }
    }
    val orderHistoryList = remember {
        mutableStateListOf<OrderHistoryItem>().apply {
            addAll(if (savedSnapshot.hasSavedCatalog) savedSnapshot.orders else defaultSampleOrderHistory)
        }
    }

    // Recycle Bin Soft-Deleted State (persisted across restarts)
    val deletedProducts = remember { mutableStateListOf<Product>().apply { addAll(savedSnapshot.deletedProducts) } }
    val deletedCategories = remember { mutableStateListOf<CategoryItem>().apply { addAll(savedSnapshot.deletedCategories) } }
    val deletedMaterials = remember { mutableStateListOf<RawMaterialItem>().apply { addAll(savedSnapshot.deletedMaterials) } }
    val deletedOrders = remember { mutableStateListOf<OrderHistoryItem>().apply { addAll(savedSnapshot.deletedOrders) } }

    var activeUserSession by remember { mutableStateOf<User?>(null) }
    val coroutineScope = rememberCoroutineScope()
    var cloudSyncEnabled by remember { mutableStateOf(savedSnapshot.cloudSyncEnabled) }
    var storeIdInput by remember { mutableStateOf(savedSnapshot.storeId) }
    var terminalIdInput by remember { mutableStateOf(savedSnapshot.terminalId) }
    var serverBaseUrlInput by remember { mutableStateOf(savedSnapshot.serverBaseUrl) }
    var apiKeyInput by remember { mutableStateOf(savedSnapshot.apiKey) }
    var syncFrequencyInput by remember { mutableStateOf(savedSnapshot.syncFrequency) }
    var isRealtimeConnected by remember { mutableStateOf(false) }
    var realtimeStatusError by remember { mutableStateOf<String?>(null) }

    val inFlightProductIds = remember { Collections.synchronizedSet(mutableSetOf<Int>()) }
    val inFlightCategoryIds = remember { Collections.synchronizedSet(mutableSetOf<Int>()) }
    val inFlightInventoryIds = remember { Collections.synchronizedSet(mutableSetOf<Int>()) }
    val inFlightBomIds = remember { Collections.synchronizedSet(mutableSetOf<Int>()) }
    val dirtyProductIds = remember { Collections.synchronizedSet(mutableSetOf<Int>()) }
    val dirtyCategoryIds = remember { Collections.synchronizedSet(mutableSetOf<Int>()) }
    val dirtyInventoryIds = remember { Collections.synchronizedSet(mutableSetOf<Int>()) }
    val dirtyBomIds = remember { Collections.synchronizedSet(mutableSetOf<Int>()) }
    var inFlightThemeUntil by remember { mutableStateOf(0L) }

    fun saveLocalSnapshot() {
        val snapshot = DesktopPosSnapshot(
            hasSavedCatalog = true,
            categories = categoriesList.toList(),
            products = productsList.toList(),
            inventory = rawMaterials.toList(),
            bomList = recipeBOMList.toList(),
            orders = orderHistoryList.toList(),
            users = usersList.toList(),
            deletedProducts = deletedProducts.toList(),
            deletedCategories = deletedCategories.toList(),
            deletedMaterials = deletedMaterials.toList(),
            deletedOrders = deletedOrders.toList(),
            cloudSyncEnabled = cloudSyncEnabled,
            storeId = storeIdInput,
            terminalId = terminalIdInput,
            serverBaseUrl = serverBaseUrlInput,
            apiKey = apiKeyInput,
            syncFrequency = syncFrequencyInput,
            themeAccent = selectedAccent.name,
            themeMode = selectedMode.name,
            customAccentHex = customAccentHex,
            enablePastelTileAccents = enablePastelTileAccents,
            uiScale = uiScale
        )
        coroutineScope.launch(kotlinx.coroutines.Dispatchers.IO) {
            DesktopLocalStore.save(snapshot)
        }
    }

    var selectedVariantProduct by remember { mutableStateOf<Product?>(null) }
    var showPayDialog by remember { mutableStateOf(false) }
    var showSaveDialog by remember { mutableStateOf(false) }
    var showLogoutConfirmationDialog by remember { mutableStateOf(false) }
    var customerNameInput by remember { mutableStateOf("") }
    var cashTenderedInput by remember { mutableStateOf("") }
    var selectedPaymentMethod by remember { mutableStateOf("Cash") }
    var notificationMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(notificationMessage) {
        if (notificationMessage != null) {
            kotlinx.coroutines.delay(3500L)
            notificationMessage = null
        }
    }

    LaunchedEffect(Unit) {
        com.example.infusion_pos.shared.sync.DesktopOrderBroadcastManager.startListening { newOrder ->
            val idx = pendingOrders.indexOfFirst { it.id == newOrder.id }
            if (idx >= 0) {
                pendingOrders[idx] = newOrder
            } else {
                pendingOrders.add(0, newOrder)
            }
            notificationMessage = "🔔 New pending order received for '${newOrder.customerName}'!"
        }
    }

    fun applyCloudCategories(fetchedCategories: List<CategoryItem>) {
        if (fetchedCategories.isEmpty() && categoriesList.isNotEmpty()) {
            coroutineScope.launch {
                categoriesList.toList().forEach { cat ->
                    DesktopFirestoreSync.syncCategoryToFirestore(cat, storeIdInput, apiKeyInput, serverBaseUrlInput)
                }
            }
            return
        }
        if (fetchedCategories.isNotEmpty()) {
            val activeFetchedCategories = fetchedCategories.filter { fc ->
                deletedCategories.none { del -> del.id == fc.id || del.name.trim().equals(fc.name.trim(), ignoreCase = true) }
            }
            categoriesList.removeAll { local ->
                local.id !in inFlightCategoryIds &&
                    local.id !in dirtyCategoryIds &&
                    activeFetchedCategories.none { cloud -> cloud.id == local.id || cloud.name.trim().equals(local.name.trim(), ignoreCase = true) }
            }
            activeFetchedCategories.forEach { fc ->
                if (fc.id !in inFlightCategoryIds && fc.id !in dirtyCategoryIds) {
                    val idx = categoriesList.indexOfFirst { it.id == fc.id || it.name.trim().equals(fc.name.trim(), ignoreCase = true) }
                    if (idx >= 0) {
                        categoriesList[idx] = fc
                    } else {
                        categoriesList.add(fc)
                    }
                }
            }
            val sortedCats = categoriesList.sortedWith(compareBy<CategoryItem> { it.sortOrder }.thenBy { it.name })
            if (categoriesList.toList() != sortedCats) {
                categoriesList.clear()
                categoriesList.addAll(sortedCats)
            }
            sortProductsByCategoryOrder(productsList, categoriesList)
        }
    }

    fun applyCloudProducts(fetchedProducts: List<Product>) {
        if (fetchedProducts.isEmpty() && productsList.isNotEmpty()) {
            coroutineScope.launch {
                productsList.toList().forEach { prod ->
                    DesktopFirestoreSync.syncProductToFirestore(prod, storeIdInput, apiKeyInput, serverBaseUrlInput)
                }
            }
            return
        }
        if (fetchedProducts.isNotEmpty()) {
            val activeFetchedProducts = fetchedProducts.filter { fp ->
                deletedProducts.none { del -> del.id == fp.id || del.name.trim().equals(fp.name.trim(), ignoreCase = true) }
            }
            productsList.removeAll { local ->
                local.id !in inFlightProductIds &&
                    local.id !in dirtyProductIds &&
                    activeFetchedProducts.none { cloud -> cloud.id == local.id || cloud.name.trim().equals(local.name.trim(), ignoreCase = true) }
            }
            activeFetchedProducts.forEach { fp ->
                if (fp.id !in inFlightProductIds && fp.id !in dirtyProductIds) {
                    val idx = productsList.indexOfFirst { it.id == fp.id || it.name.trim().equals(fp.name.trim(), ignoreCase = true) }
                    if (idx >= 0) {
                        productsList[idx] = fp
                    } else {
                        productsList.add(fp)
                    }
                }
            }
            sortProductsByCategoryOrder(productsList, categoriesList)
        }
    }

    fun applyCloudInventory(fetchedInventory: List<RawMaterialItem>) {
        if (fetchedInventory.isEmpty() && rawMaterials.isNotEmpty()) {
            coroutineScope.launch {
                rawMaterials.toList().forEach { mat ->
                    DesktopFirestoreSync.syncInventoryItemToFirestore(mat, storeIdInput, apiKeyInput, serverBaseUrlInput)
                }
            }
            return
        }
        if (fetchedInventory.isNotEmpty()) {
            val activeFetchedInv = fetchedInventory.filter { fi ->
                deletedMaterials.none { del -> del.id == fi.id || del.name.trim().equals(fi.name.trim(), ignoreCase = true) }
            }
            rawMaterials.removeAll { local ->
                local.id !in inFlightInventoryIds &&
                    local.id !in dirtyInventoryIds &&
                    activeFetchedInv.none { cloud -> cloud.id == local.id || cloud.name.trim().equals(local.name.trim(), ignoreCase = true) }
            }
            activeFetchedInv.forEach { fi ->
                if (fi.id !in inFlightInventoryIds && fi.id !in dirtyInventoryIds) {
                    val idx = rawMaterials.indexOfFirst { it.id == fi.id || it.name.trim().equals(fi.name.trim(), ignoreCase = true) }
                    if (idx >= 0) {
                        rawMaterials[idx] = fi
                    } else {
                        rawMaterials.add(fi)
                    }
                }
            }
            val sortedInv = rawMaterials.sortedBy { it.name.lowercase(Locale.US) }
            if (rawMaterials.toList() != sortedInv) {
                rawMaterials.clear()
                rawMaterials.addAll(sortedInv)
            }
        }
    }

    fun applyCloudRecipeBom(fetchedBom: List<RecipeBOMItem>) {
        if (fetchedBom.isEmpty() && recipeBOMList.isNotEmpty()) {
            coroutineScope.launch {
                recipeBOMList.toList().forEach { bom ->
                    DesktopFirestoreSync.syncRecipeBOMToFirestore(bom, storeIdInput, apiKeyInput, serverBaseUrlInput)
                }
            }
            return
        }
        val resolvedCloudBom = fetchedBom.mapNotNull { bom ->
            val matchedProd = productsList.find {
                (bom.productName.isNotBlank() && it.name.trim().equals(bom.productName.trim(), ignoreCase = true)) ||
                    (bom.productId > 0 && it.id == bom.productId)
            }
            val matchedMat = rawMaterials.find {
                (bom.inventoryName.isNotBlank() && it.name.trim().equals(bom.inventoryName.trim(), ignoreCase = true)) ||
                    (bom.inventoryId > 0 && it.id == bom.inventoryId)
            }
            val finalProdId = matchedProd?.id ?: bom.productId
            val finalMatId = matchedMat?.id ?: bom.inventoryId
            if (finalProdId > 0 && finalMatId > 0) {
                bom.copy(
                    productId = finalProdId,
                    productName = matchedProd?.name ?: bom.productName,
                    inventoryId = finalMatId,
                    inventoryName = matchedMat?.name ?: bom.inventoryName,
                    unit = matchedMat?.unit ?: bom.unit.ifBlank { "pcs" }
                )
            } else null
        }
        recipeBOMList.removeAll { local ->
            local.id !in inFlightBomIds &&
                local.id !in dirtyBomIds &&
                resolvedCloudBom.none { cloud ->
                    cloud.id == local.id ||
                        (cloud.productId == local.productId && cloud.inventoryId == local.inventoryId && cloud.variantType.equals(local.variantType, ignoreCase = true))
                }
        }
        resolvedCloudBom.forEach { rb ->
            if (rb.id !in inFlightBomIds && rb.id !in dirtyBomIds) {
                val idx = recipeBOMList.indexOfFirst {
                    it.id == rb.id ||
                        (it.productId == rb.productId && it.inventoryId == rb.inventoryId && it.variantType.equals(rb.variantType, ignoreCase = true))
                }
                if (idx >= 0) {
                    recipeBOMList[idx] = rb
                } else {
                    recipeBOMList.add(rb)
                }
            }
        }
    }

    fun applyCloudPendingOrders(fetchedPending: List<PendingOrder>) {
        val cloudIds = fetchedPending.map { it.id }.toSet()
        pendingOrders.removeAll { local -> local.id !in cloudIds }
        fetchedPending.forEach { po ->
            val idx = pendingOrders.indexOfFirst { it.id == po.id }
            if (idx >= 0) {
                if (pendingOrders[idx] != po) pendingOrders[idx] = po
            } else {
                pendingOrders.add(0, po)
            }
        }
    }

    fun applyCloudOrders(fetchedOrders: List<OrderHistoryItem>) {
        fetchedOrders.forEach { fo ->
            if (deletedOrders.none { del -> (del.cloudId.isNotBlank() && del.cloudId == fo.cloudId) || (del.id > 0 && del.id == fo.id) }) {
                val idx = orderHistoryList.indexOfFirst {
                    if (fo.cloudId.isNotBlank() && it.cloudId.isNotBlank()) {
                        it.cloudId == fo.cloudId
                    } else if (fo.cloudId.isNotBlank() && it.cloudId.isBlank()) {
                        fo.cloudId == "SALE_${it.id}"
                    } else {
                        it.id > 0 && fo.id > 0 && it.id == fo.id
                    }
                }
                if (idx >= 0) {
                    orderHistoryList[idx] = fo
                } else {
                    orderHistoryList.add(0, fo)
                }
            }
        }
    }

    fun applyCloudUsers(fetchedUsers: List<User>) {
        if (fetchedUsers.isEmpty() && usersList.isNotEmpty()) {
            coroutineScope.launch {
                usersList.toList().forEach { u ->
                    DesktopFirestoreSync.syncUserToFirestore(u, storeIdInput, apiKeyInput, serverBaseUrlInput)
                }
            }
            return
        }
        if (fetchedUsers.isNotEmpty()) {
            val syncedUsers = fetchedUsers.toMutableList()
            if (syncedUsers.none { it.username.equals("admin", ignoreCase = true) }) {
                val localAdmin = usersList.find { it.username.equals("admin", ignoreCase = true) }
                    ?: User(1, "admin", "Admin", "Administrator")
                syncedUsers.add(0, localAdmin)
            }
            usersList.clear()
            usersList.addAll(syncedUsers)

            val currentUserActive = activeUserSession
            if (currentUserActive != null) {
                val myCloudUser = syncedUsers.find { it.username.equals(currentUserActive.username, ignoreCase = true) }
                if (myCloudUser == null && !currentUserActive.username.equals("admin", ignoreCase = true)) {
                    activeUserSession = null
                    onLogout()
                } else if (myCloudUser != null) {
                    activeUserSession = myCloudUser
                    if (System.currentTimeMillis() >= inFlightThemeUntil && myCloudUser.themeAccent.isNotBlank() && myCloudUser.themeMode.isNotBlank()) {
                        val cloudAccent = parsePosAccentOption(myCloudUser.themeAccent)
                        val cloudMode = parsePosModeOption(myCloudUser.themeMode)
                        if (cloudAccent != selectedAccent) {
                            selectedAccent = cloudAccent
                        }
                        if (cloudMode != selectedMode) {
                            selectedMode = cloudMode
                        }
                    }
                }
            }
        }
    }

    suspend fun pushPendingLocalChanges(pushAllSetup: Boolean) {
        if (pushAllSetup) {
            categoriesList.toList().forEach { cat ->
                if (DesktopFirestoreSync.syncCategoryToFirestore(cat, storeIdInput, apiKeyInput, serverBaseUrlInput)) {
                    dirtyCategoryIds.remove(cat.id)
                }
            }
            productsList.toList().forEach { prod ->
                if (DesktopFirestoreSync.syncProductToFirestore(prod, storeIdInput, apiKeyInput, serverBaseUrlInput)) {
                    dirtyProductIds.remove(prod.id)
                }
            }
            rawMaterials.toList().forEach { mat ->
                if (DesktopFirestoreSync.syncInventoryItemToFirestore(mat, storeIdInput, apiKeyInput, serverBaseUrlInput)) {
                    dirtyInventoryIds.remove(mat.id)
                }
            }
            recipeBOMList.toList().forEach { bom ->
                if (DesktopFirestoreSync.syncRecipeBOMToFirestore(bom, storeIdInput, apiKeyInput, serverBaseUrlInput)) {
                    dirtyBomIds.remove(bom.id)
                }
            }
            usersList.toList().forEach { u ->
                DesktopFirestoreSync.syncUserToFirestore(u, storeIdInput, apiKeyInput, serverBaseUrlInput)
            }
        } else {
            dirtyCategoryIds.toList().forEach { id ->
                categoriesList.find { it.id == id }?.let { cat ->
                    if (DesktopFirestoreSync.syncCategoryToFirestore(cat, storeIdInput, apiKeyInput, serverBaseUrlInput)) {
                        dirtyCategoryIds.remove(id)
                    }
                }
            }
            dirtyProductIds.toList().forEach { id ->
                productsList.find { it.id == id }?.let { prod ->
                    if (DesktopFirestoreSync.syncProductToFirestore(prod, storeIdInput, apiKeyInput, serverBaseUrlInput)) {
                        dirtyProductIds.remove(id)
                    }
                }
            }
            dirtyInventoryIds.toList().forEach { id ->
                rawMaterials.find { it.id == id }?.let { mat ->
                    if (DesktopFirestoreSync.syncInventoryItemToFirestore(mat, storeIdInput, apiKeyInput, serverBaseUrlInput)) {
                        dirtyInventoryIds.remove(id)
                    }
                }
            }
            dirtyBomIds.toList().forEach { id ->
                recipeBOMList.find { it.id == id }?.let { bom ->
                    if (DesktopFirestoreSync.syncRecipeBOMToFirestore(bom, storeIdInput, apiKeyInput, serverBaseUrlInput)) {
                        dirtyBomIds.remove(id)
                    }
                }
            }
        }
        orderHistoryList.forEachIndexed { idx, unsynced ->
            if (!unsynced.isSynced) {
                if (DesktopFirestoreSync.syncOrderToFirestore(unsynced, storeIdInput, terminalIdInput, apiKeyInput, serverBaseUrlInput)) {
                    orderHistoryList[idx] = unsynced.copy(isSynced = true)
                }
            }
        }
    }

    suspend fun performFullCloudSync(showSummaryToast: Boolean = false, pushLocalChanges: Boolean = false) {
        if (pushLocalChanges) {
            DesktopFirestoreSync.clearQuotaBackoff()
        } else if (DesktopFirestoreSync.isQuotaBackedOff()) {
            return
        }

        // 0. Push dirty local items (or all local setup on manual "Sync Now", matching Android syncAllSetupToCloud)
        pushPendingLocalChanges(pushAllSetup = pushLocalChanges)

        if (DesktopFirestoreSync.isQuotaBackedOff()) {
            if (showSummaryToast) {
                notificationMessage = "⚠️ ${DesktopFirestoreSync.lastSyncError ?: "Cloud sync quota exceeded (HTTP 429)."}"
            }
            return
        }

        var anyFetchSucceeded = false

        // 1. Categories
        try {
            val fetchedCategories = DesktopFirestoreSync.fetchCategoriesFromFirestore(
                storeId = storeIdInput,
                apiKey = apiKeyInput,
                baseUrl = serverBaseUrlInput
            )
            if (fetchedCategories != null) {
                anyFetchSucceeded = true
                applyCloudCategories(fetchedCategories)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        // 2. Products
        try {
            val fetchedProducts = DesktopFirestoreSync.fetchProductsFromFirestore(
                storeId = storeIdInput,
                apiKey = apiKeyInput,
                baseUrl = serverBaseUrlInput
            )
            if (fetchedProducts != null) {
                anyFetchSucceeded = true
                applyCloudProducts(fetchedProducts)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        // 3. Inventory Materials
        try {
            val fetchedInventory = DesktopFirestoreSync.fetchInventoryFromFirestore(
                storeId = storeIdInput,
                apiKey = apiKeyInput,
                baseUrl = serverBaseUrlInput
            )
            if (fetchedInventory != null) {
                applyCloudInventory(fetchedInventory)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        // 4. Recipe & Packaging BOM
        try {
            val fetchedBom = DesktopFirestoreSync.fetchRecipeBOMFromFirestore(
                storeId = storeIdInput,
                apiKey = apiKeyInput,
                baseUrl = serverBaseUrlInput
            )
            if (fetchedBom != null) {
                applyCloudRecipeBom(fetchedBom)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        // 5. Order History
        try {
            val fetchedOrders = DesktopFirestoreSync.fetchOrdersFromFirestore(
                storeId = storeIdInput,
                apiKey = apiKeyInput,
                baseUrl = serverBaseUrlInput
            )
            if (fetchedOrders != null) {
                applyCloudOrders(fetchedOrders)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        // 6. Users & Active User Theme Preferences
        try {
            val fetchedUsers = DesktopFirestoreSync.fetchUsersFromFirestore(
                storeId = storeIdInput,
                apiKey = apiKeyInput,
                baseUrl = serverBaseUrlInput
            )
            if (fetchedUsers != null) {
                applyCloudUsers(fetchedUsers)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        if (anyFetchSucceeded) {
            saveLocalSnapshot()
        }

        if (showSummaryToast) {
            try {
                val fetchedPending = DesktopFirestoreSync.fetchPendingOrdersFromFirestore(
                    storeId = storeIdInput,
                    apiKey = apiKeyInput,
                    baseUrl = serverBaseUrlInput
                )
                if (fetchedPending != null) {
                    anyFetchSucceeded = true
                    applyCloudPendingOrders(fetchedPending)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
            saveLocalSnapshot()
            val syncErr = DesktopFirestoreSync.lastSyncError
            notificationMessage = if (!anyFetchSucceeded && !isRealtimeConnected) {
                "⚠️ Cloud Sync Failed: ${syncErr ?: "Unable to reach Firestore."}"
            } else if (syncErr != null && !isRealtimeConnected) {
                "⚠️ Cloud Sync Warning: $syncErr"
            } else {
                "Synced! ${categoriesList.size} categories, ${productsList.size} products, ${rawMaterials.size} inventory, ${recipeBOMList.size} BOM, ${pendingOrders.size} pending tabs & ${orderHistoryList.size} orders."
            }
        }
    }

    // Real-time Firestore WebChannel stream (mirrors Android's addSnapshotListener for instant cross-device updates)
    LaunchedEffect(cloudSyncEnabled, storeIdInput, serverBaseUrlInput, apiKeyInput) {
        if (!cloudSyncEnabled) {
            isRealtimeConnected = false
            realtimeStatusError = null
            return@LaunchedEffect
        }

        launch {
            pushPendingLocalChanges(pushAllSetup = false)
            saveLocalSnapshot()
        }

        DesktopFirestoreRealtime.runListenLoop(
            storeId = storeIdInput,
            apiKey = apiKeyInput,
            baseUrl = serverBaseUrlInput,
            callbacks = RealtimeCallbacks(
                onStatusChanged = { connected, err ->
                    if (isRealtimeConnected != connected) isRealtimeConnected = connected
                    if (realtimeStatusError != err) realtimeStatusError = err
                },
                onCategoriesUpdated = { cats ->
                    applyCloudCategories(cats)
                    saveLocalSnapshot()
                },
                onProductsUpdated = { prods ->
                    applyCloudProducts(prods)
                    saveLocalSnapshot()
                },
                onInventoryUpdated = { inv ->
                    applyCloudInventory(inv)
                    saveLocalSnapshot()
                },
                onPendingOrdersUpdated = { pending ->
                    applyCloudPendingOrders(pending)
                },
                onRecipeBomUpdated = { boms ->
                    applyCloudRecipeBom(boms)
                    saveLocalSnapshot()
                },
                onOrdersUpdated = { orders ->
                    applyCloudOrders(orders)
                    saveLocalSnapshot()
                },
                onUsersUpdated = { users ->
                    applyCloudUsers(users)
                    saveLocalSnapshot()
                }
            )
        )
    }

    // Fallback polling loop ONLY when real-time stream is unavailable (e.g., custom REST URL or network drop)
    LaunchedEffect(cloudSyncEnabled, storeIdInput, serverBaseUrlInput, apiKeyInput, syncFrequencyInput) {
        if (cloudSyncEnabled) {
            // Pending Orders fallback loop (every 20s when WebChannel stream isn't active)
            launch {
                while (true) {
                    kotlinx.coroutines.delay(20_000L)
                    if (!DesktopFirestoreRealtime.isConnected && !DesktopFirestoreSync.isQuotaBackedOff()) {
                        try {
                            val fetchedPending = DesktopFirestoreSync.fetchPendingOrdersFromFirestore(
                                storeId = storeIdInput,
                                apiKey = apiKeyInput,
                                baseUrl = serverBaseUrlInput
                            )
                            if (fetchedPending != null) {
                                applyCloudPendingOrders(fetchedPending)
                            }
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                    }
                }
            }

            // Configurable Full Catalog & Orders fallback loop (when WebChannel isn't active)
            val intervalMs = when (syncFrequencyInput) {
                "1 Minute" -> 60_000L
                "5 Minutes" -> 300_000L
                "15 Minutes" -> 900_000L
                else -> 0L
            }
            if (intervalMs > 0L) {
                launch {
                    while (true) {
                        kotlinx.coroutines.delay(intervalMs)
                        if (!DesktopFirestoreRealtime.isConnected && !DesktopFirestoreSync.isQuotaBackedOff()) {
                            performFullCloudSync(showSummaryToast = false)
                        }
                    }
                }
            }
        }
    }

    // Senior / PWD Discount States
    var isSeniorDiscountApplied by remember { mutableStateOf(false) }
    var seniorsCountInput by remember { mutableStateOf("1") }
    var seniorIdNumber by remember { mutableStateOf("") }

    val navTabs = listOf(
        "Checkout",
        if (pendingOrders.isNotEmpty()) "Pending Tabs (${pendingOrders.size})" else "Pending Tabs",
        "Order History",
        "Inventory",
        "Recipe BOM",
        "Settings"
    )

    fun addProductToCart(product: Product, variant: String, price: Double) {
        val existing = cartItems.find { it.id == product.id && it.variant == variant }
        if (existing != null) {
            val idx = cartItems.indexOf(existing)
            cartItems[idx] = existing.copy(qty = existing.qty + 1)
        } else {
            cartItems.add(CartItem(product.id, product.name, variant, 1, price))
        }
        notificationMessage = "Added ${product.name} ($variant) to cart!"
    }

    val user = activeUserSession

    InfusionTheme(
        accentOption = selectedAccent,
        modeOption = selectedMode,
        customAccentHex = customAccentHex
    ) {
        val currentDensity = androidx.compose.ui.platform.LocalDensity.current
        androidx.compose.runtime.CompositionLocalProvider(
            androidx.compose.ui.platform.LocalDensity provides androidx.compose.ui.unit.Density(
                density = currentDensity.density * uiScale,
                fontScale = currentDensity.fontScale * uiScale
            ),
            androidx.compose.material3.LocalMinimumInteractiveComponentSize provides 48.dp
        ) {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.background
            ) {
            if (user == null) {
                SharedLoginScreen(
                    usersList = usersList,
                    uiScale = uiScale,
                    onLoginSuccess = { loggedInUser ->
                        activeUserSession = loggedInUser
                        selectedAccent = parsePosAccentOption(loggedInUser.themeAccent)
                        selectedMode = parsePosModeOption(loggedInUser.themeMode)
                        notificationMessage = "Welcome back, ${loggedInUser.fullName} (${loggedInUser.role})!"
                    }
                )
            } else {
                Column(modifier = Modifier.fillMaxSize()) {
                    // Top Application Bar
                    Surface(
                        color = MaterialTheme.colorScheme.primary,
                        tonalElevation = 4.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .padding(horizontal = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "INFUSION POS",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                Spacer(modifier = Modifier.width(16.dp))

                                // Scrollable Navigation Tab Selector
                                Row(
                                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    navTabs.forEachIndexed { index, title ->
                                        val isSelected = selectedTab == index
                                        val tabIconPath = when (index) {
                                            0 -> "drawable/lists.xml"
                                            1 -> "drawable/pending_actions.xml"
                                            2 -> "drawable/history.xml"
                                            3 -> "drawable/inventory.xml"
                                            4 -> "drawable/menu_book.xml"
                                            5 -> "drawable/baseline_settings_24.xml"
                                            else -> "drawable/lists.xml"
                                        }
                                        Box(
                                            modifier = Modifier
                                                .height(36.dp)
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(
                                                    if (isSelected) Color.White.copy(alpha = 0.25f) else Color.Transparent,
                                                    RoundedCornerShape(6.dp)
                                                )
                                                .clickable { selectedTab = index }
                                                .padding(horizontal = 12.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.Center
                                            ) {
                                                Icon(
                                                    painter = painterResource(tabIconPath),
                                                    contentDescription = title,
                                                    tint = Color.White,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = title,
                                                    color = Color.White,
                                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                    fontSize = 13.sp,
                                                    lineHeight = 16.sp
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                // Main Content Body based on Selected Tab
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    Crossfade(
                        targetState = selectedTab,
                        animationSpec = tween(durationMillis = 150),
                        modifier = Modifier.fillMaxSize()
                    ) { targetTab ->
                        when (targetTab) {
                        0 -> PosCheckoutTab(
                            productList = productsList,
                            categories = categoriesList,
                            cartItems = cartItems,
                            uiScale = uiScale,
                            selectedAccent = selectedAccent,
                            selectedMode = selectedMode,
                            enablePastelTileAccents = enablePastelTileAccents,
                            searchQuery = searchQuery,
                            onSearchQueryChange = { searchQuery = it },
                            onAddToCart = { product ->
                                if (product.hotPrice > 0.0 && product.icedPrice > 0.0) {
                                    selectedVariantProduct = product
                                } else if (product.hotPrice > 0.0) {
                                    addProductToCart(product, "Hot", product.hotPrice)
                                } else {
                                    addProductToCart(product, "Iced", product.icedPrice)
                                }
                            },
                            onClearCart = { cartItems.clear() },
                            onSaveTabClick = {
                                if (cartItems.isNotEmpty()) {
                                    if (customerNameInput.isBlank()) {
                                        val nextNum = getNextDailyCustomerNumber(orderHistoryList, pendingOrders)
                                        customerNameInput = "Customer $nextNum"
                                    }
                                    showSaveDialog = true
                                } else {
                                    notificationMessage = "Add items to cart before saving a tab!"
                                }
                            },
                            onPayClick = {
                                if (cartItems.isNotEmpty()) {
                                    if (customerNameInput.isBlank()) {
                                        val nextNum = getNextDailyCustomerNumber(orderHistoryList, pendingOrders)
                                        customerNameInput = "Customer $nextNum"
                                    }
                                    cashTenderedInput = ""
                                    showPayDialog = true
                                } else {
                                    notificationMessage = "Cart is empty!"
                                }
                            }
                        )
                        1 -> SharedPendingTabsView(
                            pendingOrders = pendingOrders,
                            products = productsList,
                            onLoadPendingOrder = { order ->
                                val pId = order.id
                                cartItems.clear()
                                cartItems.addAll(parsePendingOrderItems(order, productsList))
                                pendingOrders.remove(order)
                                notificationMessage = "Loaded pending tab for '${order.customerName}' into Checkout!"
                                selectedTab = 0
                                coroutineScope.launch {
                                    DesktopFirestoreSync.deletePendingOrderFromFirestore(pId, storeIdInput, apiKeyInput, serverBaseUrlInput)
                                }
                            },
                            onDeletePendingOrder = { order ->
                                val pId = order.id
                                pendingOrders.remove(order)
                                notificationMessage = "Cancelled pending order for '${order.customerName}'."
                                coroutineScope.launch {
                                    DesktopFirestoreSync.deletePendingOrderFromFirestore(pId, storeIdInput, apiKeyInput, serverBaseUrlInput)
                                }
                            },
                            onPayPendingOrder = { order ->
                                val pId = order.id
                                cartItems.clear()
                                cartItems.addAll(parsePendingOrderItems(order, productsList))
                                pendingOrders.remove(order)
                                selectedTab = 0
                                cashTenderedInput = ""
                                showPayDialog = true
                                coroutineScope.launch {
                                    DesktopFirestoreSync.deletePendingOrderFromFirestore(pId, storeIdInput, apiKeyInput, serverBaseUrlInput)
                                }
                            }
                        )
                        2 -> SharedOrdersHistoryView(
                            orderHistoryList = orderHistoryList,
                            onVoidOrder = { orderId ->
                                val idx = orderHistoryList.indexOfFirst { it.id == orderId }
                                if (idx >= 0) {
                                    val old = orderHistoryList[idx]
                                    val voidedOrder = old.copy(isVoided = true, isSynced = false)
                                    orderHistoryList[idx] = voidedOrder
                                    saveLocalSnapshot()
                                    notificationMessage = "Voided Order #${old.id} for '${old.customerName}'."
                                    if (cloudSyncEnabled) {
                                        coroutineScope.launch {
                                            if (DesktopFirestoreSync.syncOrderToFirestore(voidedOrder, storeIdInput, terminalIdInput, apiKeyInput, serverBaseUrlInput)) {
                                                val latestIdx = orderHistoryList.indexOfFirst { it.id == orderId }
                                                if (latestIdx >= 0) {
                                                    orderHistoryList[latestIdx] = orderHistoryList[latestIdx].copy(isSynced = true)
                                                    saveLocalSnapshot()
                                                }
                                            }
                                        }
                                    }
                                }
                            },
                            onPrintReceipt = { order ->
                                notificationMessage = "Printing thermal receipt for Order #${order.id}..."
                            },
                            onClearOrderHistory = {
                                if (orderHistoryList.isNotEmpty()) {
                                    val moved = orderHistoryList.toList()
                                    moved.forEach { ord ->
                                        if (deletedOrders.none { it.id == ord.id }) {
                                            deletedOrders.add(0, ord)
                                        }
                                    }
                                    orderHistoryList.clear()
                                    saveLocalSnapshot()
                                    notificationMessage = "Sales order history moved to Recycle Bin!"
                                }
                            },
                            onShowNotification = { notificationMessage = it }
                        )
                        3 -> SharedInventoryView(
                            rawMaterials = rawMaterials,
                            onAddMaterial = { name, category, stock, unit, cost, minAlert, customSku ->
                                val newId = (rawMaterials.maxOfOrNull { it.id } ?: 0) + 1
                                val sku = if (!customSku.isNullOrBlank()) customSku else getNextSequentialSku(rawMaterials, category)
                                val newItem = RawMaterialItem(newId, name, stock, unit, minAlert, category, cost, sku)
                                rawMaterials.add(newItem)
                                dirtyInventoryIds.add(newId)
                                saveLocalSnapshot()
                                notificationMessage = "Added inventory material '$name' ($sku)!"
                                if (cloudSyncEnabled) {
                                    inFlightInventoryIds.add(newId)
                                    coroutineScope.launch {
                                        try {
                                            if (DesktopFirestoreSync.syncInventoryItemToFirestore(newItem, storeIdInput, apiKeyInput, serverBaseUrlInput)) {
                                                dirtyInventoryIds.remove(newId)
                                            }
                                        } finally {
                                            inFlightInventoryIds.remove(newId)
                                        }
                                    }
                                }
                            },
                            onUpdateMaterial = { id, name, category, stock, unit, cost, minAlert, customSku ->
                                val idx = rawMaterials.indexOfFirst { it.id == id }
                                if (idx >= 0) {
                                    val old = rawMaterials[idx]
                                    val sku = if (!customSku.isNullOrBlank()) customSku else if (category != old.category) getNextSequentialSku(rawMaterials, category) else old.sku
                                    val updatedItem = old.copy(
                                        name = name,
                                        category = category,
                                        stockQty = stock,
                                        unit = unit,
                                        costPrice = cost,
                                        minStockAlert = minAlert,
                                        sku = sku
                                    )
                                    rawMaterials[idx] = updatedItem
                                    dirtyInventoryIds.add(id)
                                    saveLocalSnapshot()
                                    notificationMessage = "Updated inventory material '$name' ($sku)!"
                                    if (cloudSyncEnabled) {
                                        inFlightInventoryIds.add(id)
                                        coroutineScope.launch {
                                            try {
                                                if (DesktopFirestoreSync.syncInventoryItemToFirestore(updatedItem, storeIdInput, apiKeyInput, serverBaseUrlInput)) {
                                                    dirtyInventoryIds.remove(id)
                                                }
                                            } finally {
                                                inFlightInventoryIds.remove(id)
                                            }
                                        }
                                    }
                                }
                            },
                            onRestockMaterial = { id, addQty ->
                                val idx = rawMaterials.indexOfFirst { it.id == id }
                                if (idx >= 0) {
                                    val old = rawMaterials[idx]
                                    val updatedItem = old.copy(stockQty = old.stockQty + addQty)
                                    rawMaterials[idx] = updatedItem
                                    dirtyInventoryIds.add(id)
                                    saveLocalSnapshot()
                                    notificationMessage = "Restocked ${old.name} (+ $addQty ${old.unit})!"
                                    if (cloudSyncEnabled) {
                                        inFlightInventoryIds.add(id)
                                        coroutineScope.launch {
                                            try {
                                                if (DesktopFirestoreSync.syncInventoryItemToFirestore(updatedItem, storeIdInput, apiKeyInput, serverBaseUrlInput)) {
                                                    dirtyInventoryIds.remove(id)
                                                }
                                            } finally {
                                                inFlightInventoryIds.remove(id)
                                            }
                                        }
                                    }
                                }
                            },
                            onDeleteMaterial = { id ->
                                val item = rawMaterials.find { it.id == id }
                                if (item != null) {
                                    rawMaterials.remove(item)
                                    dirtyInventoryIds.remove(id)
                                    if (deletedMaterials.none { it.id == item.id }) {
                                        deletedMaterials.add(0, item)
                                    }
                                    saveLocalSnapshot()
                                    notificationMessage = "Inventory item '${item.name}' moved to Recycle Bin!"
                                    if (cloudSyncEnabled) {
                                        inFlightInventoryIds.add(id)
                                        coroutineScope.launch {
                                            try {
                                                DesktopFirestoreSync.deleteInventoryItemFromFirestore(id, storeIdInput, apiKeyInput, serverBaseUrlInput)
                                            } finally {
                                                inFlightInventoryIds.remove(id)
                                            }
                                        }
                                    }
                                }
                            }
                        )
                        4 -> SharedRecipeBomView(
                            products = productsList,
                            categories = categoriesList,
                            rawMaterials = rawMaterials,
                            recipeBOMList = recipeBOMList,
                            onAddRecipeBOM = { prodId, matId, qty, variant ->
                                val prod = productsList.find { it.id == prodId }
                                val mat = rawMaterials.find { it.id == matId }
                                if (prod != null && mat != null) {
                                    val newId = (recipeBOMList.maxOfOrNull { it.id } ?: 0) + 1
                                    val newBom = RecipeBOMItem(
                                        id = newId,
                                        productId = prod.id,
                                        productName = prod.name,
                                        inventoryId = mat.id,
                                        inventoryName = mat.name,
                                        requiredQty = qty,
                                        unit = mat.unit,
                                        variantType = variant
                                    )
                                    recipeBOMList.add(newBom)
                                    dirtyBomIds.add(newId)
                                    saveLocalSnapshot()
                                    notificationMessage = "Added '${mat.name}' ($qty ${mat.unit}) to ${prod.name} recipe!"
                                    if (cloudSyncEnabled) {
                                        inFlightBomIds.add(newId)
                                        coroutineScope.launch {
                                            try {
                                                if (DesktopFirestoreSync.syncRecipeBOMToFirestore(newBom, storeIdInput, apiKeyInput, serverBaseUrlInput)) {
                                                    dirtyBomIds.remove(newId)
                                                }
                                            } finally {
                                                inFlightBomIds.remove(newId)
                                            }
                                        }
                                    }
                                }
                            },
                            onUpdateRecipeBOM = { bomId, qty, variant ->
                                val idx = recipeBOMList.indexOfFirst { it.id == bomId }
                                if (idx >= 0) {
                                    val old = recipeBOMList[idx]
                                    val updatedBom = old.copy(requiredQty = qty, variantType = variant)
                                    recipeBOMList[idx] = updatedBom
                                    dirtyBomIds.add(bomId)
                                    saveLocalSnapshot()
                                    notificationMessage = "Updated '${old.inventoryName}' recipe ingredient for ${old.productName}!"
                                    if (cloudSyncEnabled) {
                                        inFlightBomIds.add(bomId)
                                        coroutineScope.launch {
                                            try {
                                                if (DesktopFirestoreSync.syncRecipeBOMToFirestore(updatedBom, storeIdInput, apiKeyInput, serverBaseUrlInput)) {
                                                    dirtyBomIds.remove(bomId)
                                                }
                                            } finally {
                                                inFlightBomIds.remove(bomId)
                                            }
                                        }
                                    }
                                }
                            },
                            onDeleteRecipeBOM = { bomId ->
                                val item = recipeBOMList.find { it.id == bomId }
                                if (item != null) {
                                    recipeBOMList.remove(item)
                                    dirtyBomIds.remove(bomId)
                                    saveLocalSnapshot()
                                    notificationMessage = "Removed '${item.inventoryName}' from ${item.productName} recipe!"
                                    if (cloudSyncEnabled) {
                                        inFlightBomIds.add(bomId)
                                        coroutineScope.launch {
                                            try {
                                                DesktopFirestoreSync.deleteRecipeBOMFromFirestore(bomId, storeIdInput, apiKeyInput, serverBaseUrlInput)
                                            } finally {
                                                inFlightBomIds.remove(bomId)
                                            }
                                        }
                                    }
                                }
                            },
                            onClearProductRecipe = { prodId ->
                                val prod = productsList.find { it.id == prodId }
                                val removedIds = recipeBOMList.filter { it.productId == prodId }.map { it.id }
                                recipeBOMList.removeAll { it.productId == prodId }
                                dirtyBomIds.removeAll(removedIds.toSet())
                                saveLocalSnapshot()
                                notificationMessage = "Cleared all recipe ingredients for ${prod?.name ?: "product"}!"
                                if (cloudSyncEnabled && removedIds.isNotEmpty()) {
                                    inFlightBomIds.addAll(removedIds)
                                    coroutineScope.launch {
                                        try {
                                            removedIds.forEach { bId ->
                                                DesktopFirestoreSync.deleteRecipeBOMFromFirestore(bId, storeIdInput, apiKeyInput, serverBaseUrlInput)
                                            }
                                        } finally {
                                            inFlightBomIds.removeAll(removedIds.toSet())
                                        }
                                    }
                                }
                            }
                        )
                        5 -> SharedSettingsView(
                            selectedAccent = selectedAccent,
                            onAccentChange = { newAccent ->
                                selectedAccent = newAccent
                                inFlightThemeUntil = System.currentTimeMillis() + 6000L
                                val cur = activeUserSession
                                if (cur != null) {
                                    val updated = cur.copy(themeAccent = newAccent.name)
                                    activeUserSession = updated
                                    val uIdx = usersList.indexOfFirst { it.username.equals(cur.username, ignoreCase = true) }
                                    if (uIdx >= 0) usersList[uIdx] = updated
                                    if (cloudSyncEnabled) {
                                        coroutineScope.launch {
                                            DesktopFirestoreSync.saveUserThemeToFirestore(
                                                username = cur.username,
                                                themeAccent = newAccent.name,
                                                themeMode = selectedMode.name,
                                                storeId = storeIdInput,
                                                apiKey = apiKeyInput,
                                                baseUrl = serverBaseUrlInput
                                            )
                                        }
                                    }
                                }
                                saveLocalSnapshot()
                            },
                            selectedMode = selectedMode,
                            onModeChange = { newMode ->
                                selectedMode = newMode
                                inFlightThemeUntil = System.currentTimeMillis() + 6000L
                                val cur = activeUserSession
                                if (cur != null) {
                                    val updated = cur.copy(themeMode = newMode.name)
                                    activeUserSession = updated
                                    val uIdx = usersList.indexOfFirst { it.username.equals(cur.username, ignoreCase = true) }
                                    if (uIdx >= 0) usersList[uIdx] = updated
                                    if (cloudSyncEnabled) {
                                        coroutineScope.launch {
                                            DesktopFirestoreSync.saveUserThemeToFirestore(
                                                username = cur.username,
                                                themeAccent = selectedAccent.name,
                                                themeMode = newMode.name,
                                                storeId = storeIdInput,
                                                apiKey = apiKeyInput,
                                                baseUrl = serverBaseUrlInput
                                            )
                                        }
                                    }
                                }
                                saveLocalSnapshot()
                            },
                            customAccentHex = customAccentHex,
                            onCustomAccentHexChange = {
                                customAccentHex = it
                                saveLocalSnapshot()
                            },
                            enablePastelTileAccents = enablePastelTileAccents,
                            onPastelTileAccentsChange = {
                                enablePastelTileAccents = it
                                saveLocalSnapshot()
                            },
                            uiScale = uiScale,
                            onUiScaleChange = {
                                uiScale = it
                                saveLocalSnapshot()
                            },
                            usersList = usersList,
                            onAddUser = { newUserIn, passIn ->
                                val newId = (usersList.maxOfOrNull { it.id } ?: 0) + 1
                                val createdUser = User(
                                    id = newId,
                                    username = newUserIn.username.trim(),
                                    role = newUserIn.role,
                                    fullName = newUserIn.fullName.trim(),
                                    themeAccent = PosAccentOption.CLASSIC_DARK.name,
                                    themeMode = PosModeOption.LIGHT.name,
                                    passwordHash = passIn
                                )
                                usersList.add(createdUser)
                                saveLocalSnapshot()
                                notificationMessage = "User '${createdUser.username}' created successfully!"
                                if (cloudSyncEnabled) {
                                    coroutineScope.launch {
                                        DesktopFirestoreSync.syncUserToFirestore(createdUser, storeIdInput, apiKeyInput, serverBaseUrlInput)
                                    }
                                }
                            },
                            onUpdateUser = { updatedUser ->
                                val idx = usersList.indexOfFirst { it.id == updatedUser.id || it.username.equals(updatedUser.username, ignoreCase = true) }
                                if (idx >= 0) {
                                    usersList[idx] = updatedUser
                                }
                                if (activeUserSession?.id == updatedUser.id) {
                                    activeUserSession = updatedUser
                                }
                                saveLocalSnapshot()
                                notificationMessage = "Updated user '${updatedUser.username}'!"
                                if (cloudSyncEnabled) {
                                    coroutineScope.launch {
                                        DesktopFirestoreSync.syncUserToFirestore(updatedUser, storeIdInput, apiKeyInput, serverBaseUrlInput)
                                    }
                                }
                            },
                            onDeleteUser = { id ->
                                val targetUser = usersList.find { it.id == id }
                                if (targetUser != null) {
                                    usersList.remove(targetUser)
                                    saveLocalSnapshot()
                                    notificationMessage = "Deleted user '${targetUser.username}'."
                                    if (cloudSyncEnabled) {
                                        coroutineScope.launch {
                                            DesktopFirestoreSync.deleteUserFromFirestore(targetUser.username, storeIdInput, apiKeyInput, serverBaseUrlInput)
                                        }
                                    }
                                }
                            },
                            products = productsList,
                            onAddProduct = { name, cat, hotP, icedP ->
                                val newId = (productsList.maxOfOrNull { it.id } ?: 0) + 1
                                val newProd = Product(newId, name, cat, hotP, icedP)
                                productsList.add(newProd)
                                sortProductsByCategoryOrder(productsList, categoriesList)
                                dirtyProductIds.add(newId)
                                saveLocalSnapshot()
                                notificationMessage = if (cloudSyncEnabled) "Added '$name' & syncing to Cloud..." else "Added product '$name'!"
                                if (cloudSyncEnabled) {
                                    inFlightProductIds.add(newId)
                                    coroutineScope.launch {
                                        try {
                                            val ok = DesktopFirestoreSync.syncProductToFirestore(newProd, storeIdInput, apiKeyInput, serverBaseUrlInput)
                                            if (ok) {
                                                dirtyProductIds.remove(newId)
                                                notificationMessage = "Added product '$name' (Synced to Cloud)!"
                                            } else {
                                                notificationMessage = "⚠️ Saved '$name' locally, cloud sync failed: ${DesktopFirestoreSync.lastSyncError ?: "Check network"}"
                                            }
                                        } finally {
                                            inFlightProductIds.remove(newId)
                                        }
                                    }
                                }
                            },
                            onUpdateProduct = { id, name, cat, hotP, icedP ->
                                val prod = productsList.find { it.id == id }
                                if (prod != null) {
                                    val oldProdName = prod.name
                                    val idx = productsList.indexOf(prod)
                                    val updatedProd = prod.copy(name = name, category = cat, hotPrice = hotP, icedPrice = icedP)
                                    productsList[idx] = updatedProd
                                    sortProductsByCategoryOrder(productsList, categoriesList)
                                    dirtyProductIds.add(id)
                                    saveLocalSnapshot()
                                    notificationMessage = if (cloudSyncEnabled) "Updated '$name' & syncing to Cloud..." else "Updated product '$name'!"
                                    if (cloudSyncEnabled) {
                                        inFlightProductIds.add(id)
                                        coroutineScope.launch {
                                            try {
                                                val ok = DesktopFirestoreSync.syncProductToFirestore(
                                                    product = updatedProd,
                                                    storeId = storeIdInput,
                                                    apiKey = apiKeyInput,
                                                    baseUrl = serverBaseUrlInput,
                                                    oldName = oldProdName
                                                )
                                                if (ok) {
                                                    dirtyProductIds.remove(id)
                                                    notificationMessage = "Updated product '$name' (Synced to Cloud)!"
                                                } else {
                                                    notificationMessage = "⚠️ Saved '$name' locally, cloud sync failed: ${DesktopFirestoreSync.lastSyncError ?: "Check network"}"
                                                }
                                            } finally {
                                                inFlightProductIds.remove(id)
                                            }
                                        }
                                    }
                                }
                            },
                            onDeleteProduct = { id ->
                                val prod = productsList.find { it.id == id }
                                if (prod != null) {
                                    productsList.remove(prod)
                                    dirtyProductIds.remove(id)
                                    if (deletedProducts.none { it.id == prod.id }) {
                                        deletedProducts.add(0, prod)
                                    }
                                    saveLocalSnapshot()
                                    notificationMessage = "Product '${prod.name}' moved to Recycle Bin!"
                                    if (cloudSyncEnabled) {
                                        inFlightProductIds.add(id)
                                        coroutineScope.launch {
                                            try {
                                                val ok = DesktopFirestoreSync.deleteProductFromFirestore(
                                                    productId = id,
                                                    storeId = storeIdInput,
                                                    apiKey = apiKeyInput,
                                                    baseUrl = serverBaseUrlInput,
                                                    productName = prod.name
                                                )
                                                if (!ok) {
                                                    notificationMessage = "⚠️ Moved '${prod.name}' to local Recycle Bin, cloud delete failed: ${DesktopFirestoreSync.lastSyncError ?: "Check network"}"
                                                }
                                            } finally {
                                                inFlightProductIds.remove(id)
                                            }
                                        }
                                    }
                                }
                            },
                            categories = categoriesList,
                            onAddCategory = { catName ->
                                val newId = (categoriesList.maxOfOrNull { it.id } ?: 0) + 1
                                val nextOrder = (categoriesList.maxOfOrNull { it.sortOrder } ?: 0) + 1
                                val newCat = CategoryItem(newId, catName, nextOrder)
                                categoriesList.add(newCat)
                                dirtyCategoryIds.add(newId)
                                saveLocalSnapshot()
                                notificationMessage = if (cloudSyncEnabled) "Added '$catName' & syncing to Cloud..." else "Added category '$catName'!"
                                if (cloudSyncEnabled) {
                                    inFlightCategoryIds.add(newId)
                                    coroutineScope.launch {
                                        try {
                                            val ok = DesktopFirestoreSync.syncCategoryToFirestore(newCat, storeIdInput, apiKeyInput, serverBaseUrlInput)
                                            if (ok) {
                                                dirtyCategoryIds.remove(newId)
                                                notificationMessage = "Added category '$catName' (Synced to Cloud)!"
                                            } else {
                                                notificationMessage = "⚠️ Saved '$catName' locally, cloud sync failed: ${DesktopFirestoreSync.lastSyncError ?: "Check network"}"
                                            }
                                        } finally {
                                            inFlightCategoryIds.remove(newId)
                                        }
                                    }
                                }
                            },
                            onUpdateCategory = { id, newName ->
                                val idx = categoriesList.indexOfFirst { it.id == id }
                                if (idx >= 0) {
                                    val oldCat = categoriesList[idx]
                                    val updatedCat = oldCat.copy(name = newName)
                                    categoriesList[idx] = updatedCat
                                    dirtyCategoryIds.add(id)
                                    val affectedProducts = mutableListOf<Product>()
                                    for (i in productsList.indices) {
                                        if (productsList[i].category.equals(oldCat.name, ignoreCase = true)) {
                                            val updatedProd = productsList[i].copy(category = newName)
                                            productsList[i] = updatedProd
                                            dirtyProductIds.add(updatedProd.id)
                                            affectedProducts.add(updatedProd)
                                        }
                                    }
                                    sortProductsByCategoryOrder(productsList, categoriesList)
                                    saveLocalSnapshot()
                                    notificationMessage = if (cloudSyncEnabled) "Updated '$newName' & syncing to Cloud..." else "Updated category to '$newName'!"
                                    if (cloudSyncEnabled) {
                                        inFlightCategoryIds.add(id)
                                        affectedProducts.forEach { inFlightProductIds.add(it.id) }
                                        coroutineScope.launch {
                                            try {
                                                val catOk = DesktopFirestoreSync.syncCategoryToFirestore(
                                                    category = updatedCat,
                                                    storeId = storeIdInput,
                                                    apiKey = apiKeyInput,
                                                    baseUrl = serverBaseUrlInput,
                                                    oldName = oldCat.name
                                                )
                                                if (catOk) {
                                                    dirtyCategoryIds.remove(id)
                                                }
                                                var allProdOk = true
                                                affectedProducts.forEach { ap ->
                                                    val pOk = DesktopFirestoreSync.syncProductToFirestore(
                                                        product = ap,
                                                        storeId = storeIdInput,
                                                        apiKey = apiKeyInput,
                                                        baseUrl = serverBaseUrlInput,
                                                        oldName = ap.name
                                                    )
                                                    if (pOk) {
                                                        dirtyProductIds.remove(ap.id)
                                                    } else {
                                                        allProdOk = false
                                                    }
                                                }
                                                notificationMessage = if (catOk && allProdOk) {
                                                    "Updated category to '$newName' (Synced to Cloud)!"
                                                } else {
                                                    "⚠️ Saved '$newName' locally, cloud sync failed: ${DesktopFirestoreSync.lastSyncError ?: "Check network"}"
                                                }
                                            } finally {
                                                inFlightCategoryIds.remove(id)
                                                affectedProducts.forEach { inFlightProductIds.remove(it.id) }
                                            }
                                        }
                                    }
                                }
                            },
                            onDeleteCategory = { id ->
                                val cat = categoriesList.find { it.id == id }
                                if (cat != null) {
                                    categoriesList.remove(cat)
                                    dirtyCategoryIds.remove(id)
                                    if (deletedCategories.none { it.id == cat.id }) {
                                        deletedCategories.add(0, cat)
                                    }
                                    val affectedProducts = mutableListOf<Product>()
                                    for (i in productsList.indices) {
                                        if (productsList[i].category.equals(cat.name, ignoreCase = true)) {
                                            val updatedProd = productsList[i].copy(category = "Uncategorized")
                                            productsList[i] = updatedProd
                                            dirtyProductIds.add(updatedProd.id)
                                            affectedProducts.add(updatedProd)
                                        }
                                    }
                                    saveLocalSnapshot()
                                    notificationMessage = "Category '${cat.name}' moved to Recycle Bin!"
                                    if (cloudSyncEnabled) {
                                        inFlightCategoryIds.add(id)
                                        affectedProducts.forEach { inFlightProductIds.add(it.id) }
                                        coroutineScope.launch {
                                            try {
                                                val ok = DesktopFirestoreSync.deleteCategoryFromFirestore(
                                                    categoryId = id,
                                                    storeId = storeIdInput,
                                                    apiKey = apiKeyInput,
                                                    baseUrl = serverBaseUrlInput,
                                                    categoryName = cat.name
                                                )
                                                affectedProducts.forEach { ap ->
                                                    if (DesktopFirestoreSync.syncProductToFirestore(ap, storeIdInput, apiKeyInput, serverBaseUrlInput, oldName = ap.name)) {
                                                        dirtyProductIds.remove(ap.id)
                                                    }
                                                }
                                                if (!ok) {
                                                    notificationMessage = "⚠️ Moved '${cat.name}' to local Recycle Bin, cloud delete failed: ${DesktopFirestoreSync.lastSyncError ?: "Check network"}"
                                                }
                                            } finally {
                                                inFlightCategoryIds.remove(id)
                                                affectedProducts.forEach { inFlightProductIds.remove(it.id) }
                                            }
                                        }
                                    }
                                }
                            },
                            onMoveCategory = { fromIdx, toIdx ->
                                if (fromIdx in categoriesList.indices && toIdx in categoriesList.indices && fromIdx != toIdx) {
                                    val moved = categoriesList.removeAt(fromIdx)
                                    categoriesList.add(toIdx, moved)
                                    for (i in categoriesList.indices) {
                                        categoriesList[i] = categoriesList[i].copy(sortOrder = i + 1)
                                        dirtyCategoryIds.add(categoriesList[i].id)
                                    }
                                    sortProductsByCategoryOrder(productsList, categoriesList)
                                    saveLocalSnapshot()
                                    if (cloudSyncEnabled) {
                                        val updatedCats = categoriesList.toList()
                                        updatedCats.forEach { inFlightCategoryIds.add(it.id) }
                                        coroutineScope.launch {
                                            try {
                                                var allOk = true
                                                updatedCats.forEach { c ->
                                                    if (DesktopFirestoreSync.syncCategoryToFirestore(c, storeIdInput, apiKeyInput, serverBaseUrlInput)) {
                                                        dirtyCategoryIds.remove(c.id)
                                                    } else {
                                                        allOk = false
                                                    }
                                                }
                                                if (!allOk) {
                                                    notificationMessage = "⚠️ Category order saved locally, cloud sync failed: ${DesktopFirestoreSync.lastSyncError ?: "Check network"}"
                                                }
                                            } finally {
                                                updatedCats.forEach { inFlightCategoryIds.remove(it.id) }
                                            }
                                        }
                                    }
                                }
                            },
                            deletedProducts = deletedProducts,
                            deletedCategories = deletedCategories,
                            deletedMaterials = deletedMaterials,
                            deletedOrders = deletedOrders,
                            onRestoreProduct = { prod ->
                                deletedProducts.remove(prod)
                                if (productsList.none { it.id == prod.id }) {
                                    productsList.add(prod)
                                    sortProductsByCategoryOrder(productsList, categoriesList)
                                    dirtyProductIds.add(prod.id)
                                }
                                saveLocalSnapshot()
                                if (cloudSyncEnabled) {
                                    inFlightProductIds.add(prod.id)
                                    coroutineScope.launch {
                                        try {
                                            if (DesktopFirestoreSync.syncProductToFirestore(prod, storeIdInput, apiKeyInput, serverBaseUrlInput)) {
                                                dirtyProductIds.remove(prod.id)
                                            }
                                        } finally {
                                            inFlightProductIds.remove(prod.id)
                                        }
                                    }
                                }
                                notificationMessage = "Restored '${prod.name}'!"
                            },
                            onPurgeProduct = { prod ->
                                deletedProducts.remove(prod)
                                dirtyProductIds.remove(prod.id)
                                val removedBomIds = recipeBOMList.filter { it.productId == prod.id }.map { it.id }
                                removedBomIds.forEach { dirtyBomIds.remove(it) }
                                recipeBOMList.removeAll { it.productId == prod.id }
                                saveLocalSnapshot()
                                if (cloudSyncEnabled) {
                                    coroutineScope.launch {
                                        DesktopFirestoreSync.deleteProductFromFirestore(prod.id, storeIdInput, apiKeyInput, serverBaseUrlInput, productName = prod.name)
                                        removedBomIds.forEach { bId ->
                                            DesktopFirestoreSync.deleteRecipeBOMFromFirestore(bId, storeIdInput, apiKeyInput, serverBaseUrlInput)
                                        }
                                    }
                                }
                                notificationMessage = "Permanently deleted '${prod.name}'!"
                            },
                            onRestoreCategory = { cat ->
                                deletedCategories.remove(cat)
                                if (categoriesList.none { it.id == cat.id }) {
                                    categoriesList.add(cat)
                                    categoriesList.sortBy { it.sortOrder }
                                    dirtyCategoryIds.add(cat.id)
                                }
                                saveLocalSnapshot()
                                if (cloudSyncEnabled) {
                                    inFlightCategoryIds.add(cat.id)
                                    coroutineScope.launch {
                                        try {
                                            if (DesktopFirestoreSync.syncCategoryToFirestore(cat, storeIdInput, apiKeyInput, serverBaseUrlInput)) {
                                                dirtyCategoryIds.remove(cat.id)
                                            }
                                        } finally {
                                            inFlightCategoryIds.remove(cat.id)
                                        }
                                    }
                                }
                                notificationMessage = "Restored '${cat.name}'!"
                            },
                            onPurgeCategory = { cat ->
                                deletedCategories.remove(cat)
                                dirtyCategoryIds.remove(cat.id)
                                saveLocalSnapshot()
                                if (cloudSyncEnabled) {
                                    coroutineScope.launch {
                                        DesktopFirestoreSync.deleteCategoryFromFirestore(cat.id, storeIdInput, apiKeyInput, serverBaseUrlInput, categoryName = cat.name)
                                    }
                                }
                                notificationMessage = "Permanently deleted '${cat.name}'!"
                            },
                            onRestoreMaterial = { mat ->
                                deletedMaterials.remove(mat)
                                if (rawMaterials.none { it.id == mat.id }) {
                                    rawMaterials.add(mat)
                                    dirtyInventoryIds.add(mat.id)
                                }
                                saveLocalSnapshot()
                                if (cloudSyncEnabled) {
                                    inFlightInventoryIds.add(mat.id)
                                    coroutineScope.launch {
                                        try {
                                            if (DesktopFirestoreSync.syncInventoryItemToFirestore(mat, storeIdInput, apiKeyInput, serverBaseUrlInput)) {
                                                dirtyInventoryIds.remove(mat.id)
                                            }
                                        } finally {
                                            inFlightInventoryIds.remove(mat.id)
                                        }
                                    }
                                }
                                notificationMessage = "Restored '${mat.name}'!"
                            },
                            onPurgeMaterial = { mat ->
                                deletedMaterials.remove(mat)
                                dirtyInventoryIds.remove(mat.id)
                                val removedBomIds = recipeBOMList.filter { it.inventoryId == mat.id }.map { it.id }
                                removedBomIds.forEach { dirtyBomIds.remove(it) }
                                recipeBOMList.removeAll { it.inventoryId == mat.id }
                                saveLocalSnapshot()
                                if (cloudSyncEnabled) {
                                    coroutineScope.launch {
                                        DesktopFirestoreSync.deleteInventoryItemFromFirestore(mat.id, storeIdInput, apiKeyInput, serverBaseUrlInput)
                                        removedBomIds.forEach { bId ->
                                            DesktopFirestoreSync.deleteRecipeBOMFromFirestore(bId, storeIdInput, apiKeyInput, serverBaseUrlInput)
                                        }
                                    }
                                }
                                notificationMessage = "Permanently deleted '${mat.name}'!"
                            },
                            onRestoreOrder = { order ->
                                deletedOrders.remove(order)
                                if (orderHistoryList.none { it.id == order.id }) {
                                    orderHistoryList.add(0, order)
                                }
                                saveLocalSnapshot()
                                notificationMessage = "Restored order for ${order.customerName}!"
                            },
                            onPurgeOrder = { order ->
                                deletedOrders.remove(order)
                                saveLocalSnapshot()
                                notificationMessage = "Permanently deleted order!"
                            },
                            onEmptyRecycleBin = {
                                val prodsToPurge = deletedProducts.toList()
                                val catsToPurge = deletedCategories.toList()
                                val matsToPurge = deletedMaterials.toList()
                                val bomIdsToDelete = recipeBOMList
                                    .filter { bom -> prodsToPurge.any { it.id == bom.productId } || matsToPurge.any { it.id == bom.inventoryId } }
                                    .map { it.id }
                                prodsToPurge.forEach { p ->
                                    dirtyProductIds.remove(p.id)
                                    recipeBOMList.removeAll { it.productId == p.id }
                                }
                                catsToPurge.forEach { c -> dirtyCategoryIds.remove(c.id) }
                                matsToPurge.forEach { m ->
                                    dirtyInventoryIds.remove(m.id)
                                    recipeBOMList.removeAll { it.inventoryId == m.id }
                                }
                                bomIdsToDelete.forEach { dirtyBomIds.remove(it) }
                                deletedProducts.clear()
                                deletedCategories.clear()
                                deletedMaterials.clear()
                                deletedOrders.clear()
                                saveLocalSnapshot()
                                if (cloudSyncEnabled) {
                                    coroutineScope.launch {
                                        prodsToPurge.forEach { p ->
                                            DesktopFirestoreSync.deleteProductFromFirestore(p.id, storeIdInput, apiKeyInput, serverBaseUrlInput, productName = p.name)
                                        }
                                        catsToPurge.forEach { c ->
                                            DesktopFirestoreSync.deleteCategoryFromFirestore(c.id, storeIdInput, apiKeyInput, serverBaseUrlInput, categoryName = c.name)
                                        }
                                        matsToPurge.forEach { m ->
                                            DesktopFirestoreSync.deleteInventoryItemFromFirestore(m.id, storeIdInput, apiKeyInput, serverBaseUrlInput)
                                        }
                                        bomIdsToDelete.forEach { bId ->
                                            DesktopFirestoreSync.deleteRecipeBOMFromFirestore(bId, storeIdInput, apiKeyInput, serverBaseUrlInput)
                                        }
                                    }
                                }
                                notificationMessage = "Recycle Bin emptied!"
                            },
                            orderHistoryList = orderHistoryList,
                            rawMaterials = rawMaterials,
                            pendingOrders = pendingOrders,
                            cloudSyncEnabled = cloudSyncEnabled,
                            isRealtimeConnected = isRealtimeConnected,
                            realtimeStatusError = realtimeStatusError,
                            onCloudSyncEnabledChange = {
                                cloudSyncEnabled = it
                                saveLocalSnapshot()
                            },
                            storeIdInput = storeIdInput,
                            onStoreIdChange = {
                                storeIdInput = it
                                saveLocalSnapshot()
                            },
                            terminalIdInput = terminalIdInput,
                            onTerminalIdChange = {
                                terminalIdInput = it
                                saveLocalSnapshot()
                            },
                            serverBaseUrlInput = serverBaseUrlInput,
                            onServerBaseUrlChange = {
                                serverBaseUrlInput = it
                                saveLocalSnapshot()
                            },
                            apiKeyInput = apiKeyInput,
                            onApiKeyChange = {
                                apiKeyInput = it
                                saveLocalSnapshot()
                            },
                            syncFrequencyInput = syncFrequencyInput,
                            onSyncFrequencyChange = {
                                syncFrequencyInput = it
                                saveLocalSnapshot()
                            },
                            onSyncNowClick = {
                                notificationMessage = "Syncing with Cloud Firestore..."
                                coroutineScope.launch {
                                    performFullCloudSync(showSummaryToast = true, pushLocalChanges = true)
                                }
                            },
                            onShowNotification = { notificationMessage = it }
                        )
                    }
                }

                // Floating Pop-up Style Notification Toast
                    androidx.compose.animation.AnimatedVisibility(
                        visible = notificationMessage != null,
                        enter = fadeIn() + slideInVertically(initialOffsetY = { -it }),
                        exit = fadeOut() + slideOutVertically(targetOffsetY = { -it }),
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = 16.dp)
                            .zIndex(100f)
                    ) {
                        notificationMessage?.let { msg ->
                            val isErrorToast = msg.startsWith("⚠") ||
                                msg.contains("Error", ignoreCase = true) ||
                                msg.contains("Failed", ignoreCase = true) ||
                                msg.contains("Quota exceeded", ignoreCase = true)
                            Surface(
                                color = if (isErrorToast) PaletteRed else PaletteGreen,
                                shape = RoundedCornerShape(24.dp),
                                shadowElevation = 8.dp,
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
                                modifier = Modifier
                                    .padding(horizontal = 24.dp)
                                    .clickable { notificationMessage = null }
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp)
                                ) {
                                    Text(
                                        text = if (isErrorToast) "!" else "✓",
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp
                                    )
                                    Text(
                                        text = msg,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.5.sp,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

        // Hot vs Iced Variant Selection Modal Dialog (Matching Android Dialog)
        selectedVariantProduct?.let { product ->
            androidx.compose.ui.window.Dialog(onDismissRequest = { selectedVariantProduct = null }) {
                Card(
                    shape = OneUiTokens.FocusBlockShape,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .widthIn(max = 360.dp)
                        .fillMaxWidth(0.9f)
                        .wrapContentHeight()
                        .padding(8.dp)
                        .clip(OneUiTokens.FocusBlockShape)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Header: Product Name & Category
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = product.name,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Category: ${product.category}",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))

                        // Variant Choice Prompt
                        Text(
                            text = "Choose Hot or Iced variant:",
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )

                        // Hot & Iced Option Buttons
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = {
                                    addProductToCart(product, "Hot", product.hotPrice)
                                    selectedVariantProduct = null
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = PaletteRed),
                                shape = OneUiTokens.PillShape,
                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp)
                            ) {
                                Text(
                                    text = "Hot: ₱${product.hotPrice.toInt()}",
                                    fontSize = 13.sp,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Button(
                                onClick = {
                                    addProductToCart(product, "Iced", product.icedPrice)
                                    selectedVariantProduct = null
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E88E5)),
                                shape = OneUiTokens.PillShape,
                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp)
                            ) {
                                Text(
                                    text = "Iced: ₱${product.icedPrice.toInt()}",
                                    fontSize = 13.sp,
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
                            Text(
                                text = "Cancel",
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // Full Touch-Optimized POS Checkout & Payment Popup Modal
        if (showPayDialog) {
            var isKeypadVisible by rememberSaveable { mutableStateOf(false) }

            val originalSubtotal = cartItems.sumOf { it.qty * it.price }
            val totalDiners = cartItems.sumOf { it.qty }.coerceAtLeast(1)
            val seniorsCount = seniorsCountInput.toIntOrNull()?.coerceAtLeast(1)?.coerceAtMost(totalDiners) ?: 1
            val nonSeniorsCount = (totalDiners - seniorsCount).coerceAtLeast(0)

            val perPersonShare = if (totalDiners > 0) originalSubtotal / totalDiners else 0.0
            val nonSeniorsShare = nonSeniorsCount * perPersonShare
            val seniorGrossShare = seniorsCount * perPersonShare

            val seniorVatExemptShare = if (isSeniorDiscountApplied) (seniorGrossShare / 1.12) else 0.0
            val seniorDiscountAmount = if (isSeniorDiscountApplied) (seniorVatExemptShare * 0.20) else 0.0
            val seniorPayableShare = if (isSeniorDiscountApplied) (seniorVatExemptShare - seniorDiscountAmount) else seniorGrossShare

            val finalTotalDue = if (isSeniorDiscountApplied) (nonSeniorsShare + seniorPayableShare) else originalSubtotal
            val cashTendered = cashTenderedInput.toDoubleOrNull() ?: 0.0
            val change = cashTendered - finalTotalDue
            val smartQuickCashList = remember(finalTotalDue) { getSmartQuickCashAmounts(finalTotalDue) }

            AlertDialog(
                onDismissRequest = { showPayDialog = false; isKeypadVisible = false },
                modifier = Modifier.widthIn(min = (500 * uiScale).dp, max = (550 * uiScale).dp).wrapContentHeight().clip(OneUiTokens.FocusBlockShape),
                title = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Complete Order Checkout", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Text("₱${String.format("%.2f", finalTotalDue)}", fontWeight = FontWeight.Bold, fontSize = 20.sp, color = MaterialTheme.colorScheme.primary)
                    }
                },
                text = {
                    Column(
                        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Senior Citizen / PWD 20% Discount Section
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSeniorDiscountApplied) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f) else MaterialTheme.colorScheme.surfaceVariant
                            ),
                            border = BorderStroke(1.dp, if (isSeniorDiscountApplied) MaterialTheme.colorScheme.primary else Color.LightGray),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { isSeniorDiscountApplied = !isSeniorDiscountApplied }
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Checkbox(
                                        checked = isSeniorDiscountApplied,
                                        onCheckedChange = { isSeniorDiscountApplied = it }
                                    )
                                    Column {
                                        Text("Senior Citizen / PWD Discount (20% Off)", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                        Text("12% VAT Exemption + 20% Discount (BIR Formula)", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }

                                if (isSeniorDiscountApplied) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedTextField(
                                            value = seniorsCountInput,
                                            onValueChange = { seniorsCountInput = it },
                                            label = { Text("Seniors Count", fontSize = 11.sp) },
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                            singleLine = true,
                                            modifier = Modifier.weight(1f)
                                        )
                                        OutlinedTextField(
                                            value = seniorIdNumber,
                                            onValueChange = { seniorIdNumber = it },
                                            label = { Text("Senior / PWD ID (Optional)", fontSize = 11.sp) },
                                            singleLine = true,
                                            modifier = Modifier.weight(1.5f)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(4.dp))
                                            .padding(6.dp)
                                    ) {
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                            Text("VAT Exemption Saved:", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            Text("-₱${String.format("%.2f", seniorGrossShare - seniorVatExemptShare)}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = PaletteGreen)
                                        }
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                            Text("Senior 20% Discount Saved:", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            Text("-₱${String.format("%.2f", seniorDiscountAmount)}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = PaletteGreen)
                                        }
                                    }
                                }
                            }
                        }

                        // Touch Payment Method Selector
                        Column {
                            Text("Payment Method:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                listOf("Cash", "QR / E-Wallet", "Card", "Split").forEach { method ->
                                    val isSelected = selectedPaymentMethod == method
                                    Button(
                                        onClick = {
                                            selectedPaymentMethod = method
                                            if (method != "Cash" && method != "Split") {
                                                isKeypadVisible = false
                                            }
                                        },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
                                        ),
                                        shape = OneUiTokens.PillShape,
                                        contentPadding = PaddingValues(2.dp),
                                        modifier = Modifier.weight(1f).height(40.dp)
                                    ) {
                                        Text(method, fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface)
                                    }
                                }
                            }
                        }

                        // Touch Cash Tendered & Dynamic Quick Cash Bills
                        if (selectedPaymentMethod == "Cash" || selectedPaymentMethod == "Split") {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        OutlinedTextField(
                                            value = cashTenderedInput,
                                            onValueChange = {
                                                cashTenderedInput = it
                                                isKeypadVisible = true
                                            },
                                            label = { Text("Cash Tendered (₱)", fontSize = 11.sp) },
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                            singleLine = true,
                                            modifier = Modifier
                                                .weight(1f)
                                                .onFocusChanged { if (it.isFocused) isKeypadVisible = true }
                                        )
                                        Card(
                                            colors = CardDefaults.cardColors(
                                                containerColor = if (change >= 0) PaletteGreen.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surface
                                            ),
                                            border = BorderStroke(1.dp, if (change >= 0) PaletteGreen else Color.LightGray),
                                            modifier = Modifier.weight(1f).height(56.dp)
                                        ) {
                                            Column(
                                                modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp),
                                                verticalArrangement = Arrangement.Center
                                            ) {
                                                Text("CHANGE DUE", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = if (change >= 0) PaletteGreen else Color.Gray)
                                                Text("₱${String.format("%.2f", maxOf(0.0, change))}", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = if (change >= 0) PaletteGreen else MaterialTheme.colorScheme.onSurface)
                                            }
                                        }
                                    }

                                    // Dynamic Quick Cash Buttons Row
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("Dynamic Quick Cash Bills:", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        TextButton(
                                            onClick = { isKeypadVisible = !isKeypadVisible },
                                            contentPadding = PaddingValues(0.dp)
                                        ) {
                                            Text(
                                                text = if (isKeypadVisible) "Hide Keypad ▲" else "⌨ Keypad ▼",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }

                                    val quickCashChunks = smartQuickCashList.chunked(4)
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        quickCashChunks.forEach { rowChunk ->
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                rowChunk.forEach { amt ->
                                                    val isExact = abs(amt - finalTotalDue) < 0.01
                                                    val btnText = if (isExact) "Exact ₱${amt.toInt()}" else "₱${amt.toInt()}"
                                                    Button(
                                                        onClick = {
                                                            cashTenderedInput = if (amt % 1.0 == 0.0) "${amt.toInt()}" else String.format("%.2f", amt)
                                                        },
                                                        colors = ButtonDefaults.buttonColors(
                                                            containerColor = if (isExact) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface
                                                        ),
                                                        shape = OneUiTokens.PillShape,
                                                        contentPadding = PaddingValues(2.dp),
                                                        modifier = Modifier.weight(1f).height(36.dp)
                                                    ) {
                                                        Text(btnText, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (isExact) Color.White else MaterialTheme.colorScheme.onSurface)
                                                    }
                                                }
                                                repeat(4 - rowChunk.size) { Spacer(modifier = Modifier.weight(1f)) }
                                            }
                                        }
                                    }
                                }
                            }

                            // ON-BOTTOM NUMERIC KEYPAD (Appears directly below Cash Tendered when tapped)
                            AnimatedVisibility(
                                visible = isKeypadVisible,
                                enter = fadeIn() + expandVertically(),
                                exit = fadeOut() + shrinkVertically()
                            ) {
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)),
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text("Touch Keypad Input:", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                            IconButton(
                                                onClick = { isKeypadVisible = false },
                                                modifier = Modifier.size(24.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Clear,
                                                    contentDescription = "Close Keypad",
                                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                        TouchNumpad(
                                            onDigitClick = { digit ->
                                                if (digit == "." && cashTenderedInput.contains(".")) {
                                                    // Ignore second decimal point
                                                } else {
                                                    cashTenderedInput += digit
                                                }
                                            },
                                            onBackspaceClick = {
                                                if (cashTenderedInput.isNotEmpty()) {
                                                    cashTenderedInput = cashTenderedInput.dropLast(1)
                                                }
                                            },
                                            onClearAllClick = {
                                                cashTenderedInput = ""
                                            },
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            val seniorMsg = if (isSeniorDiscountApplied) " [Senior 20% Discount Applied: -₱${String.format("%.2f", seniorDiscountAmount)}]" else ""
                            notificationMessage = "Payment Successful! Order Completed ($selectedPaymentMethod). Change: ₱${String.format("%.2f", maxOf(0.0, change))}$seniorMsg"

                            val newOrderId = (orderHistoryList.maxOfOrNull { it.id } ?: 1000) + 1
                            val summary = cartItems.joinToString(", ") { "${it.name} (${it.variant}) x${it.qty} - ₱${String.format(Locale.US, "%.2f", it.qty * it.price)}" }
                            val currentTs = SimpleDateFormat("yyyy-MM-dd hh:mm a", Locale.US).format(Date())
                            val feeCalc = SharedPaymentFeeCalculator.calculateFee(finalTotalDue, selectedPaymentMethod)
                            val nextNum = getNextDailyCustomerNumber(orderHistoryList, pendingOrders)
                            val savedCustomerName = formatCustomerName(customerNameInput, nextNum)
                            val completedOrder = OrderHistoryItem(
                                id = newOrderId,
                                customerName = savedCustomerName,
                                itemsSummary = summary,
                                total = finalTotalDue,
                                paymentMethod = selectedPaymentMethod,
                                timestamp = currentTs,
                                isVoided = false,
                                cashierName = user?.fullName ?: "Admin",
                                isSynced = false,
                                grossAmount = feeCalc.grossAmount,
                                feePercentage = feeCalc.feePercentage,
                                feeAmount = feeCalc.feeAmount,
                                netAmount = feeCalc.netAmount
                            )
                            orderHistoryList.add(0, completedOrder)

                            // Deduct Recipe & Packaging BOM ingredients from Inventory
                            val modifiedInventoryIds = mutableSetOf<Int>()
                            cartItems.forEach { soldItem ->
                                val matchingBoms = recipeBOMList.filter { bom ->
                                    val isProdMatch = bom.productId == soldItem.id ||
                                        (bom.productName.isNotBlank() && bom.productName.equals(soldItem.name, ignoreCase = true))
                                    val isVariantMatch = bom.variantType == "All" ||
                                        bom.variantType.equals(soldItem.variant, ignoreCase = true) ||
                                        (soldItem.variant.contains("Hot", ignoreCase = true) && bom.variantType.contains("Hot", ignoreCase = true)) ||
                                        (soldItem.variant.contains("Iced", ignoreCase = true) && bom.variantType.contains("Iced", ignoreCase = true))
                                    isProdMatch && isVariantMatch
                                }
                                matchingBoms.forEach { bom ->
                                    val matIdx = rawMaterials.indexOfFirst {
                                        it.id == bom.inventoryId ||
                                            (bom.inventoryName.isNotBlank() && it.name.equals(bom.inventoryName, ignoreCase = true))
                                    }
                                    if (matIdx >= 0) {
                                        val oldMat = rawMaterials[matIdx]
                                        val newStock = (oldMat.stockQty - (bom.requiredQty * soldItem.qty)).coerceAtLeast(0.0)
                                        rawMaterials[matIdx] = oldMat.copy(stockQty = newStock)
                                        dirtyInventoryIds.add(oldMat.id)
                                        modifiedInventoryIds.add(oldMat.id)
                                    }
                                }
                            }
                            saveLocalSnapshot()

                            if (cloudSyncEnabled) {
                                inFlightInventoryIds.addAll(modifiedInventoryIds)
                                coroutineScope.launch {
                                    try {
                                        val syncedOrderOk = DesktopFirestoreSync.syncOrderToFirestore(completedOrder, storeIdInput, terminalIdInput, apiKeyInput, serverBaseUrlInput)
                                        if (syncedOrderOk) {
                                            val ordIdx = orderHistoryList.indexOfFirst { it.id == completedOrder.id }
                                            if (ordIdx >= 0) {
                                                orderHistoryList[ordIdx] = orderHistoryList[ordIdx].copy(isSynced = true)
                                            }
                                        }
                                        modifiedInventoryIds.forEach { mId ->
                                            rawMaterials.find { it.id == mId }?.let { mat ->
                                                if (DesktopFirestoreSync.syncInventoryItemToFirestore(mat, storeIdInput, apiKeyInput, serverBaseUrlInput)) {
                                                    dirtyInventoryIds.remove(mId)
                                                }
                                            }
                                        }
                                        saveLocalSnapshot()
                                    } finally {
                                        inFlightInventoryIds.removeAll(modifiedInventoryIds)
                                    }
                                }
                            }

                            cartItems.clear()
                            cashTenderedInput = ""
                            customerNameInput = ""
                            isSeniorDiscountApplied = false
                            showPayDialog = false
                        },
                        enabled = (selectedPaymentMethod != "Cash" && selectedPaymentMethod != "Split") || (cashTendered >= finalTotalDue && finalTotalDue > 0),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        shape = OneUiTokens.PillShape,
                        modifier = Modifier.height(44.dp)
                    ) {
                        Text("Confirm & Complete Order", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showPayDialog = false }) {
                        Text("Cancel", fontSize = 13.sp)
                    }
                }
            )
        }

        // Save Customer Tab Dialog
        if (showSaveDialog) {
            val cartTotal = cartItems.sumOf { it.qty * it.price }
            val rawCartString = cartItems.joinToString(",") { "${it.id}:${it.qty}:${it.variant}" }
            val nextNum = remember { getNextDailyCustomerNumber(orderHistoryList, pendingOrders) }

            AlertDialog(
                onDismissRequest = { showSaveDialog = false; customerNameInput = "" },
                title = { Text("Save Pending Tab") },
                text = {
                    Column {
                        Text("Enter customer or table name to save this tab (₱${cartTotal.toInt()}):")
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedTextField(
                            value = customerNameInput,
                            onValueChange = { customerNameInput = it },
                            label = { Text("Customer / Table Name") },
                            placeholder = { Text("Customer $nextNum") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            val savedName = formatCustomerName(customerNameInput, nextNum)
                            val newId = (pendingOrders.maxOfOrNull { it.id } ?: 0) + 1
                            val timeStr = SimpleDateFormat("hh:mm a", Locale.US).format(Date())
                            val newOrder = PendingOrder(
                                id = newId,
                                customerName = savedName,
                                timestamp = timeStr,
                                rawCart = rawCartString,
                                totalAmount = cartTotal,
                                cashierName = user?.fullName ?: "Admin"
                            )
                            pendingOrders.add(0, newOrder)
                            notificationMessage = "Pending tab saved for '$savedName'!"
                            coroutineScope.launch {
                                DesktopFirestoreSync.syncPendingOrderToFirestore(newOrder, user?.fullName ?: "Admin", storeIdInput, apiKeyInput, serverBaseUrlInput)
                                com.example.infusion_pos.shared.sync.DesktopOrderBroadcastManager.sendOrderBroadcast(newOrder)
                            }
                            cartItems.clear()
                            customerNameInput = ""
                            showSaveDialog = false
                        },
                        enabled = true
                    ) {
                        Text("Save Tab")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showSaveDialog = false; customerNameInput = "" }) {
                        Text("Cancel")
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
                            activeUserSession = null
                            onLogout()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PaletteRed,
                            contentColor = Color.White
                        ),
                        shape = OneUiTokens.PillShape
                    ) {
                        Text("Logout", fontSize = (13 * uiScale).sp, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    OutlinedButton(
                        onClick = { showLogoutConfirmationDialog = false },
                        shape = OneUiTokens.PillShape
                    ) {
                        Text("Cancel", fontSize = (13 * uiScale).sp, fontWeight = FontWeight.Medium)
                    }
                }
            )
        }
    }
}
}

fun parsePendingOrderItems(order: PendingOrder, products: List<Product>): List<CartItem> {
    val items = mutableListOf<CartItem>()
    if (order.rawCart.isBlank()) return items
    val parts = order.rawCart.split(",")
    for (part in parts) {
        val sub = part.split(":")
        if (sub.size >= 2) {
            val pId = sub[0].toIntOrNull() ?: 0
            val qty = sub[1].toIntOrNull() ?: 1
            val variant = if (sub.size >= 3) sub[2] else "Hot"
            val product = products.find { it.id == pId || it.name.trim().equals(sub[0].trim(), ignoreCase = true) }
            if (product != null) {
                val price = if (variant == "Hot") product.hotPrice else product.icedPrice
                items.add(CartItem(product.id, product.name, variant, qty, price))
            } else {
                items.add(CartItem(pId, "Custom Item", variant, qty, 100.0))
            }
        }
    }
    return items
}

@Composable
fun rememberShopLogoPainter(): androidx.compose.ui.graphics.painter.Painter? {
    return remember {
        try {
            val stream = Thread.currentThread().contextClassLoader.getResourceAsStream("drawable/shop_logo.png")
                ?: object {}.javaClass.classLoader.getResourceAsStream("drawable/shop_logo.png")
                ?: ClassLoader.getSystemResourceAsStream("drawable/shop_logo.png")
            if (stream != null) {
                val bufferedImage = javax.imageio.ImageIO.read(stream)
                if (bufferedImage != null) {
                    androidx.compose.ui.graphics.painter.BitmapPainter(bufferedImage.toComposeImageBitmap())
                } else null
            } else null
        } catch (_: Exception) {
            null
        }
    }
}

@Composable
fun InfusionCafeLogoHeader(
    modifier: Modifier = Modifier,
    tint: Color = MaterialTheme.colorScheme.onSurface
) {
    Icon(
        painter = painterResource("drawable/infusion_cafe_logo.xml"),
        contentDescription = "Infusion Cafe Logo",
        tint = tint,
        modifier = modifier
            .size(150.dp)
            .padding(bottom = 2.dp)
    )
}

@Composable
fun SharedLoginScreen(
    usersList: List<User>,
    uiScale: Float = 1.0f,
    onLoginSuccess: (User) -> Unit
) {
    var usernameInput by remember { mutableStateOf("") }
    var passwordInput by remember { mutableStateOf("") }
    var isPasswordVisible by remember { mutableStateOf(false) }

    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    val focusManager = LocalFocusManager.current

    fun attemptLogin() {
        if (usernameInput.isBlank()) {
            errorMessage = "Please enter your username."
            return
        }

        isLoading = true
        errorMessage = null

        val match = usersList.find { u ->
            u.username.equals(usernameInput.trim(), ignoreCase = true)
        }

        if (match != null) {
            isLoading = false
            onLoginSuccess(match)
        } else if (usernameInput.trim().equals("admin", ignoreCase = true)) {
            val adminUser = User(1, "admin", "Admin", "Administrator")
            isLoading = false
            onLoginSuccess(adminUser)
        } else {
            isLoading = false
            errorMessage = "Invalid username or password. Please try again."
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center
    ) {
        Card(
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
            modifier = Modifier
                .widthIn(max = 420.dp)
                .fillMaxWidth(0.9f)
                .padding(20.dp)
                .onPreviewKeyEvent { event ->
                    if (event.type == KeyEventType.KeyDown &&
                        (event.key == Key.Enter || event.key == Key.NumPadEnter)
                    ) {
                        attemptLogin()
                        true
                    } else {
                        false
                    }
                }
        ) {
            Column(
                modifier = Modifier
                    .padding(horizontal = 28.dp, vertical = 28.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                InfusionCafeLogoHeader()

                Text(
                    text = "Sign in to access register & system",
                    fontSize = 13.5.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(2.dp))

                errorMessage?.let { errorText ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = PaletteRed.copy(alpha = 0.15f)),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, PaletteRed.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = errorText,
                            color = PaletteRed,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                        )
                    }
                }

                OutlinedTextField(
                    value = usernameInput,
                    onValueChange = {
                        usernameInput = it
                        if (errorMessage != null) errorMessage = null
                    },
                    placeholder = { Text("Username", color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f), fontSize = 14.sp) },
                    leadingIcon = {
                        Icon(
                            painter = painterResource("drawable/person.xml"),
                            contentDescription = "User",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    singleLine = true,
                    enabled = !isLoading,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Text,
                        imeAction = ImeAction.Next
                    ),
                    keyboardActions = KeyboardActions(
                        onNext = { focusManager.moveFocus(FocusDirection.Down) },
                        onDone = { attemptLogin() }
                    ),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = MaterialTheme.colorScheme.onSurface,
                        unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.15f),
                        focusedLeadingIconColor = MaterialTheme.colorScheme.primary,
                        unfocusedLeadingIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                        focusedBorderColor = MaterialTheme.colorScheme.primary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .onFocusChanged { focusState ->
                            if (focusState.isFocused) {
                                launchWindowsTouchKeyboard()
                            }
                        },
                    shape = CircleShape
                )

                OutlinedTextField(
                    value = passwordInput,
                    onValueChange = {
                        passwordInput = it
                        if (errorMessage != null) errorMessage = null
                    },
                    placeholder = { Text("Password", color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f), fontSize = 14.sp) },
                    leadingIcon = {
                        Icon(
                            painter = painterResource("drawable/lock.xml"),
                            contentDescription = "Lock",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    trailingIcon = {
                        IconButton(onClick = { isPasswordVisible = !isPasswordVisible }) {
                            Icon(
                                painter = painterResource(if (isPasswordVisible) "drawable/visibility_off.xml" else "drawable/visibility.xml"),
                                contentDescription = "Toggle password visibility",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    },
                    singleLine = true,
                    enabled = !isLoading,
                    visualTransformation = if (isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = { attemptLogin() },
                        onGo = { attemptLogin() }
                    ),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = MaterialTheme.colorScheme.onSurface,
                        unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.15f),
                        focusedLeadingIconColor = MaterialTheme.colorScheme.primary,
                        unfocusedLeadingIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        focusedTrailingIconColor = MaterialTheme.colorScheme.primary,
                        unfocusedTrailingIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                        focusedBorderColor = MaterialTheme.colorScheme.primary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .onFocusChanged { focusState ->
                            if (focusState.isFocused) {
                                launchWindowsTouchKeyboard()
                            }
                        },
                    shape = CircleShape
                )

                Spacer(modifier = Modifier.height(2.dp))

                Button(
                    onClick = { attemptLogin() },
                    enabled = !isLoading,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    shape = CircleShape,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    Text(
                        text = "LOGIN",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimary,
                        letterSpacing = 1.sp
                    )
                }
            }
        }
    }
}

fun formatOrderTimeAndRelative(timestampStr: String, now: Long = System.currentTimeMillis()): Pair<String, String> {
    if (timestampStr.isBlank()) return Pair("", "")
    val dateFormats = listOf(
        SimpleDateFormat("yyyy-MM-dd hh:mm a", Locale.US),
        SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US),
        SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US),
        SimpleDateFormat("yyyy-MM-dd", Locale.US)
    )
    var parsedDate: Date? = null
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

@Composable
fun SharedPendingTabsView(
    pendingOrders: List<PendingOrder>,
    products: List<Product>,
    onLoadPendingOrder: (PendingOrder) -> Unit,
    onDeletePendingOrder: (PendingOrder) -> Unit,
    onPayPendingOrder: (PendingOrder) -> Unit = {}
) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        // Header Row with Title and Green Capsule Status
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Pending",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            if (pendingOrders.isNotEmpty()) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = OneUiTokens.PillShape,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .background(MaterialTheme.colorScheme.primary, CircleShape)
                        )
                        Text(
                            text = "${pendingOrders.size} ${if (pendingOrders.size == 1) "Order Pending" else "Orders Pending"}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        if (pendingOrders.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No pending or open orders.",
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.Medium
                )
            }
        } else {
            val currentTimeMillis = remember { System.currentTimeMillis() }
            val pendingListState = rememberLazyListState()
            val pendingCoroutineScope = rememberCoroutineScope()

            LazyColumn(
                state = pendingListState,
                modifier = Modifier
                    .fillMaxSize()
                    .touchAndMouseScrollable(pendingListState, coroutineScope = pendingCoroutineScope),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(
                    items = pendingOrders,
                    key = { order -> order.id },
                    contentType = { "pending_order_item" }
                ) { order ->
                    val orderItems = remember(order) { parsePendingOrderItems(order, products) }
                    val (formattedTime, elapsedTime) = remember(order.timestamp, currentTimeMillis) {
                        formatOrderTimeAndRelative(order.timestamp, currentTimeMillis)
                    }
                    val totalQty = remember(orderItems) { orderItems.sumOf { it.qty } }

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                        shape = OneUiTokens.FocusBlockShape,
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            // Header Row 1: Customer Title & Total Price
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
                                    fontSize = 16.sp,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f).padding(end = 8.dp),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )

                                Text(
                                    text = "₱${String.format(Locale.US, "%.2f", order.totalAmount)}",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 17.sp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }

                            // Header Row 2: Cashier Badge & Ordered Timestamp
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Person,
                                        contentDescription = "Cashier",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = "Cashier: ${order.cashierName}",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                if (elapsedTime.isNotBlank() || formattedTime.isNotBlank()) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = buildString {
                                                if (elapsedTime.isNotBlank()) append(elapsedTime)
                                                if (formattedTime.isNotBlank()) {
                                                    if (elapsedTime.isNotBlank()) append(" • ")
                                                    append(formattedTime)
                                                }
                                            },
                                            fontSize = 12.sp,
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

                            // Middle Section: Items Breakdown Box
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
                                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    orderItems.forEach { itemDetail ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(
                                                modifier = Modifier.weight(1f).padding(end = 8.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Surface(
                                                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                                                    shape = OneUiTokens.PillShape
                                                ) {
                                                    Text(
                                                        text = "${itemDetail.qty}x",
                                                        fontSize = 12.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = MaterialTheme.colorScheme.primary,
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                                    )
                                                }

                                                Text(
                                                    text = buildString {
                                                        append(itemDetail.name)
                                                        if (itemDetail.variant.isNotBlank()) {
                                                            append(" (${itemDetail.variant})")
                                                        }
                                                    },
                                                    fontSize = 13.sp,
                                                    fontWeight = FontWeight.Medium,
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }

                                            Text(
                                                text = "₱${String.format(Locale.US, "%.2f", itemDetail.price * itemDetail.qty)}",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }

                            HorizontalDivider(
                                thickness = 0.5.dp,
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                            )

                            // Bottom Section: Items Count & Action Buttons
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "$totalQty ${if (totalQty == 1) "item" else "items"} total",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = FontWeight.Medium
                                )

                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    // 1. Cancel Button (Red)
                                    Button(
                                        onClick = { onDeletePendingOrder(order) },
                                        colors = ButtonDefaults.buttonColors(containerColor = PaletteRed),
                                        shape = OneUiTokens.PillShape,
                                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                                        modifier = Modifier.height(38.dp)
                                    ) {
                                        Text("Cancel", fontSize = 14.sp, color = Color.White, fontWeight = FontWeight.Bold)
                                    }

                                    // 2. Edit Button (Amber)
                                    Button(
                                        onClick = { onLoadPendingOrder(order) },
                                        colors = ButtonDefaults.buttonColors(containerColor = PaletteAmber),
                                        shape = OneUiTokens.PillShape,
                                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                                        modifier = Modifier.height(38.dp)
                                    ) {
                                        Text("Edit", fontSize = 14.sp, color = Color.White, fontWeight = FontWeight.Bold)
                                    }

                                    // 3. Charge Button (Green)
                                    Button(
                                        onClick = { onPayPendingOrder(order) },
                                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                        shape = OneUiTokens.PillShape,
                                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                                        modifier = Modifier.height(38.dp)
                                    ) {
                                        Text("Charge", fontSize = 12.5.sp, color = Color.White, fontWeight = FontWeight.Bold)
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

@Composable
fun SharedInventoryView(
    rawMaterials: List<RawMaterialItem>,
    onAddMaterial: (name: String, category: String, stock: Double, unit: String, cost: Double, minAlert: Double, sku: String) -> Unit,
    onUpdateMaterial: (id: Int, name: String, category: String, stock: Double, unit: String, cost: Double, minAlert: Double, sku: String) -> Unit,
    onRestockMaterial: (id: Int, addQty: Double) -> Unit,
    onDeleteMaterial: (id: Int) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilterPill by remember { mutableStateOf("All Items") }

    var showAddDialog by remember { mutableStateOf(false) }
    var editingMaterial by remember { mutableStateOf<RawMaterialItem?>(null) }
    var restockingMaterial by remember { mutableStateOf<RawMaterialItem?>(null) }
    var pendingDeleteMaterial by remember { mutableStateOf<RawMaterialItem?>(null) }

    val inventoryCategoryOptions = remember {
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

    val inventoryUnitOptions = remember {
        listOf(
            "g", "kg", "ml", "L", "pcs", "pack", "box", "can", "bottle", "tbsp", "tsp", "shots", "oz", "scoop", "slice", "serving"
        )
    }

    val categories = remember(rawMaterials.toList()) {
        (listOf("All Items", "Low/Out of Stock") + inventoryCategoryOptions + rawMaterials.map { it.category }).distinct()
    }

    val filteredMaterials = remember(rawMaterials.toList(), searchQuery, selectedFilterPill) {
        var list = when {
            selectedFilterPill.equals("All Items", ignoreCase = true) -> rawMaterials
            selectedFilterPill.equals("Low/Out of Stock", ignoreCase = true) -> rawMaterials.filter { it.stockQty <= it.minStockAlert }
            else -> rawMaterials.filter { it.category.equals(selectedFilterPill, ignoreCase = true) }
        }

        if (searchQuery.isNotBlank()) {
            list = list.filter {
                it.name.contains(searchQuery, ignoreCase = true) ||
                it.sku.contains(searchQuery, ignoreCase = true) ||
                it.category.contains(searchQuery, ignoreCase = true)
            }
        }
        list.sortedWith(
            compareByDescending<RawMaterialItem> { it.stockQty <= it.minStockAlert }
                .thenBy { it.stockQty }
                .thenBy { it.name.lowercase(Locale.US) }
        )
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isPortrait = maxWidth < 800.dp
        val invFilterState = rememberLazyListState()
        val invFilterScope = rememberCoroutineScope()

        Column(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Top Header Row with Add Item Button (Title removed)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = { showAddDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    shape = OneUiTokens.PillShape,
                    modifier = Modifier.height(38.dp)
                ) {
                    Icon(
                        painter = painterResource("drawable/add.xml"),
                        contentDescription = "Add Item",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Add Item", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color.White)
                }
            }

            // Category Filter Chips (Matching Android FilterChip)
            LazyRow(
                state = invFilterState,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .touchAndMouseScrollable(invFilterState, orientation = Orientation.Horizontal, coroutineScope = invFilterScope)
            ) {
                item(key = "inventory_search_bar") {
                    PosSearchBar(
                        query = searchQuery,
                        onQueryChange = { searchQuery = it },
                        placeholderText = "Search...",
                        uiScale = 1.0f,
                        modifier = Modifier.width(if (isPortrait) 180.dp else 220.dp)
                    )
                }

                items(categories, key = { it }, contentType = { "inventory_filter_chip" }) { cat ->
                    val isSelected = selectedFilterPill == cat
                    FilterChip(
                        selected = isSelected,
                        onClick = {
                            selectedFilterPill = cat
                        },
                    label = {
                        Text(
                            text = cat,
                            fontSize = 11.5.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1,
                            softWrap = false
                        )
                    },
                    shape = OneUiTokens.PillShape,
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

        // High Density Inventory Table Container
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = OneUiTokens.FocusBlockShape,
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
            modifier = Modifier.fillMaxWidth().weight(1f)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Table Column Header Row
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("SKU / Item ID", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, maxLines = 1, softWrap = false, modifier = Modifier.weight(0.09f).padding(end = 6.dp))
                        Text("Item Name", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, maxLines = 1, softWrap = false, modifier = Modifier.weight(0.165f).padding(end = 8.dp))
                        Text("Category", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, maxLines = 1, softWrap = false, modifier = Modifier.weight(0.16f).padding(end = 6.dp))
                        Text("Unit", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, maxLines = 1, softWrap = false, modifier = Modifier.weight(0.055f).padding(end = 4.dp))
                        Text("Current Stock", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, maxLines = 1, softWrap = false, modifier = Modifier.weight(0.095f).padding(end = 6.dp))
                        Text("Reorder Threshold", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, maxLines = 1, softWrap = false, modifier = Modifier.weight(0.125f).padding(end = 6.dp))
                        Text("Unit Cost", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, maxLines = 1, softWrap = false, modifier = Modifier.weight(0.08f).padding(end = 6.dp))
                        Text("Status", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, maxLines = 1, softWrap = false, modifier = Modifier.weight(0.105f).padding(end = 4.dp))
                        Text("Actions", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, textAlign = TextAlign.Center, maxLines = 1, softWrap = false, modifier = Modifier.weight(0.125f))
                    }
                }

                HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant)

                if (filteredMaterials.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("No inventory items found.", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                } else {
                    val invListState = rememberLazyListState()
                    val invScope = rememberCoroutineScope()
                    LazyColumn(
                        state = invListState,
                        modifier = Modifier
                            .fillMaxSize()
                            .touchAndMouseScrollable(invListState, coroutineScope = invScope)
                    ) {
                        itemsIndexed(
                            items = filteredMaterials,
                            key = { idx, mat -> "mat_${mat.id}_${mat.name}_$idx" },
                            contentType = { _, _ -> "inventory_table_row" }
                        ) { _, mat ->
                            val isOut = mat.stockQty <= 0.0
                            val isLow = !isOut && mat.stockQty <= mat.minStockAlert

                            val formattedSku = mat.sku.ifBlank { "RAW-${String.format(Locale.US, "%03d", mat.id)}" }
                            val formattedStock = if (mat.stockQty % 1.0 == 0.0) "${mat.stockQty.toInt()}" else String.format(Locale.US, "%.1f", mat.stockQty)
                            val formattedThreshold = if (mat.minStockAlert % 1.0 == 0.0) "${mat.minStockAlert.toInt()} ${mat.unit}" else "${mat.minStockAlert} ${mat.unit}"
                            val formattedCost = if (mat.costPrice > 0.0) "₱${String.format(Locale.US, "%.2f", mat.costPrice)}" else "—"

                            Column {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    // SKU / Item ID
                                    Text(
                                        text = formattedSku,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(0.09f).padding(end = 6.dp)
                                    )

                                    // Item Name
                                    Text(
                                        text = mat.name,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(0.165f).padding(end = 8.dp)
                                    )

                                    // Category Cell with Dropdown Selector (Matching Android Surface)
                                    var categoryMenuExpanded by remember { mutableStateOf(false) }

                                    Box(modifier = Modifier.weight(0.16f).padding(end = 6.dp)) {
                                        Surface(
                                            color = MaterialTheme.colorScheme.secondaryContainer,
                                            shape = OneUiTokens.PillShape,
                                            border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                                            modifier = Modifier
                                                .clip(OneUiTokens.PillShape)
                                                .clickable { categoryMenuExpanded = true }
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.Center,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                            ) {
                                                Text(
                                                    text = mat.category,
                                                    fontSize = 11.5.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                                    modifier = Modifier.weight(1f, fill = false),
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Icon(
                                                    painter = painterResource("drawable/expand.xml"),
                                                    contentDescription = "Select Category",
                                                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                                    modifier = Modifier.size(11.dp)
                                                )
                                            }
                                        }

                                        DropdownMenu(
                                            expanded = categoryMenuExpanded,
                                            onDismissRequest = { categoryMenuExpanded = false }
                                        ) {
                                            inventoryCategoryOptions.forEach { cat ->
                                                val isSelected = cat == mat.category
                                                DropdownMenuItem(
                                                    text = {
                                                        Text(
                                                            text = cat,
                                                            fontSize = 12.sp,
                                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                                        )
                                                    },
                                                    onClick = {
                                                        categoryMenuExpanded = false
                                                        if (cat != mat.category) {
                                                            val newCategorySku = getNextSequentialSku(rawMaterials, cat)
                                                            onUpdateMaterial(mat.id, mat.name, cat, mat.stockQty, mat.unit, mat.costPrice, mat.minStockAlert, newCategorySku)
                                                        }
                                                    },
                                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                                )
                                            }
                                        }
                                    }

                                    // Unit
                                    Text(
                                        text = mat.unit,
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(0.055f).padding(end = 4.dp)
                                    )

                                    // Current Stock
                                    Text(
                                        text = formattedStock,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isOut || isLow) PaletteRed else MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(0.095f).padding(end = 6.dp)
                                    )

                                    // Reorder Threshold
                                    Text(
                                        text = formattedThreshold,
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(0.125f).padding(end = 6.dp)
                                    )

                                    // Unit Cost
                                    Text(
                                        text = formattedCost,
                                        fontSize = 12.5.sp,
                                        fontWeight = if (mat.costPrice > 0.0) FontWeight.Bold else FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(0.08f).padding(end = 6.dp)
                                    )

                                    // Status Badge (Matching Android Surface)
                                    Box(
                                        modifier = Modifier.weight(0.105f).padding(end = 4.dp),
                                        contentAlignment = Alignment.CenterStart
                                    ) {
                                        val statusText = when {
                                            isOut -> "Out of Stock"
                                            isLow -> "Low Stock"
                                            else -> "In Stock"
                                        }
                                        val statusBg = when {
                                            isOut -> PaletteRed
                                            isLow -> PaletteAmber
                                            else -> PaletteGreen
                                        }

                                        Surface(
                                            color = statusBg,
                                            shape = OneUiTokens.PillShape
                                        ) {
                                            Text(
                                                text = statusText,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White,
                                                textAlign = TextAlign.Center,
                                                maxLines = 1,
                                                softWrap = false,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                            )
                                        }
                                    }

                                    // Actions (Restock + Edit + Delete)
                                    Row(
                                        modifier = Modifier.weight(0.125f),
                                        horizontalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterHorizontally),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        IconButton(
                                            onClick = { restockingMaterial = mat },
                                            modifier = Modifier.size(28.dp)
                                        ) {
                                            Icon(
                                                painter = painterResource("drawable/add.xml"),
                                                contentDescription = "Stock In / Restock",
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }

                                        IconButton(
                                            onClick = { editingMaterial = mat },
                                            modifier = Modifier.size(28.dp)
                                        ) {
                                            Icon(
                                                painter = painterResource("drawable/edit.xml"),
                                                contentDescription = "Edit Item",
                                                tint = PaletteAmber,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }

                                        IconButton(
                                            onClick = { pendingDeleteMaterial = mat },
                                            modifier = Modifier.size(28.dp)
                                        ) {
                                            Icon(
                                                painter = painterResource("drawable/delete.xml"),
                                                contentDescription = "Delete / Move to Recycle Bin",
                                                tint = PaletteRed,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }

                                HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                            }
                        }
                    }
                }
            }
        }
    }


    // Modal: Add New Material
    if (showAddDialog) {
        var name by remember { mutableStateOf("") }
        var category by remember { mutableStateOf("Raw Ingredients") }
        var stock by remember { mutableStateOf("") }
        var unit by remember { mutableStateOf("pcs") }
        var cost by remember { mutableStateOf("") }
        var minAlert by remember { mutableStateOf("10.0") }
        var sku by remember { mutableStateOf("RAW-${String.format(Locale.US, "%03d", (rawMaterials.maxOfOrNull { it.id } ?: 0) + 1)}") }

        var categoryDropdownExpanded by remember { mutableStateOf(false) }
        var unitDropdownExpanded by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            shape = OneUiTokens.FocusBlockShape,
            containerColor = MaterialTheme.colorScheme.surface,
            modifier = Modifier.widthIn(min = 320.dp, max = 460.dp),
            title = { Text("Add Inventory Item", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface) },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Item Name") },
                        placeholder = { Text("e.g. Chamomile") },
                        singleLine = true,
                        shape = OneUiTokens.PillShape,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = category,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Inventory Category") },
                            shape = OneUiTokens.PillShape,
                            trailingIcon = {
                                IconButton(onClick = { categoryDropdownExpanded = !categoryDropdownExpanded }) {
                                    Icon(
                                        painter = painterResource("drawable/expand.xml"),
                                        contentDescription = "Dropdown",
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            },
                            modifier = Modifier.fillMaxWidth().clickable { categoryDropdownExpanded = !categoryDropdownExpanded }
                        )

                        DropdownMenu(
                            expanded = categoryDropdownExpanded,
                            onDismissRequest = { categoryDropdownExpanded = false }
                        ) {
                            inventoryCategoryOptions.forEach { cat ->
                                val isSelected = cat == category
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = cat,
                                            fontSize = 13.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                        )
                                    },
                                    onClick = {
                                        category = cat
                                        categoryDropdownExpanded = false
                                        sku = getNextSequentialSku(rawMaterials, cat)
                                    }
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = sku,
                        onValueChange = { sku = it },
                        label = { Text("SKU / Item ID") },
                        singleLine = true,
                        shape = OneUiTokens.PillShape,
                        trailingIcon = {
                            IconButton(
                                onClick = {
                                    sku = getNextSequentialSku(rawMaterials, category)
                                }
                            ) {
                                Icon(
                                    painter = painterResource("drawable/history.xml"),
                                    contentDescription = "Auto SKU",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = stock,
                        onValueChange = { stock = it },
                        label = { Text("Stock Quantity") },
                        placeholder = { Text("0.0") },
                        singleLine = true,
                        shape = OneUiTokens.PillShape,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = cost,
                        onValueChange = { cost = it },
                        label = { Text("Unit Cost (₱)") },
                        placeholder = { Text("—") },
                        singleLine = true,
                        shape = OneUiTokens.PillShape,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = minAlert,
                        onValueChange = { minAlert = it },
                        label = { Text("Reorder Point / Threshold") },
                        placeholder = { Text("10.0") },
                        singleLine = true,
                        shape = OneUiTokens.PillShape,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = unit,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Unit of Measurement") },
                            shape = OneUiTokens.PillShape,
                            trailingIcon = {
                                IconButton(onClick = { unitDropdownExpanded = !unitDropdownExpanded }) {
                                    Icon(
                                        painter = painterResource("drawable/expand.xml"),
                                        contentDescription = "Dropdown",
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            },
                            modifier = Modifier.fillMaxWidth().clickable { unitDropdownExpanded = !unitDropdownExpanded }
                        )

                        DropdownMenu(
                            expanded = unitDropdownExpanded,
                            onDismissRequest = { unitDropdownExpanded = false }
                        ) {
                            inventoryUnitOptions.forEach { u ->
                                val isSelected = u == unit
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = u,
                                            fontSize = 13.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                        )
                                    },
                                    onClick = {
                                        unit = u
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
                        if (name.isNotBlank()) {
                            onAddMaterial(
                                name.trim(),
                                category.trim(),
                                stock.toDoubleOrNull() ?: 0.0,
                                unit.trim(),
                                cost.toDoubleOrNull() ?: 0.0,
                                minAlert.toDoubleOrNull() ?: 10.0,
                                sku.trim()
                            )
                            showAddDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PaletteAmber),
                    shape = OneUiTokens.PillShape
                ) {
                    Text("Save", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text("Cancel", color = MaterialTheme.colorScheme.onSurface)
                }
            }
        )
    }

    // Modal: Edit Material
    editingMaterial?.let { mat ->
        var editName by remember { mutableStateOf(mat.name) }
        var editCategory by remember { mutableStateOf(mat.category) }
        var editSku by remember { mutableStateOf(mat.sku.ifBlank { getNextSequentialSku(rawMaterials, mat.category) }) }
        var editStock by remember { mutableStateOf(if (mat.stockQty % 1.0 == 0.0) mat.stockQty.toInt().toString() else mat.stockQty.toString()) }
        var editCost by remember { mutableStateOf(if (mat.costPrice > 0.0) mat.costPrice.toString() else "") }
        var editMinAlert by remember { mutableStateOf(if (mat.minStockAlert % 1.0 == 0.0) mat.minStockAlert.toInt().toString() else mat.minStockAlert.toString()) }
        var editUnit by remember { mutableStateOf(mat.unit) }

        var categoryDropdownExpanded by remember { mutableStateOf(false) }
        var unitDropdownExpanded by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { editingMaterial = null },
            shape = OneUiTokens.FocusBlockShape,
            containerColor = MaterialTheme.colorScheme.surface,
            modifier = Modifier.widthIn(min = 320.dp, max = 460.dp),
            title = { Text("Edit Inventory Item", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface) },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = editName,
                        onValueChange = { editName = it },
                        label = { Text("Item Name") },
                        singleLine = true,
                        shape = OneUiTokens.PillShape,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = editCategory,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Inventory Category") },
                            shape = OneUiTokens.PillShape,
                            trailingIcon = {
                                IconButton(onClick = { categoryDropdownExpanded = !categoryDropdownExpanded }) {
                                    Icon(
                                        painter = painterResource("drawable/expand.xml"),
                                        contentDescription = "Dropdown",
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            },
                            modifier = Modifier.fillMaxWidth().clickable { categoryDropdownExpanded = !categoryDropdownExpanded }
                        )

                        DropdownMenu(
                            expanded = categoryDropdownExpanded,
                            onDismissRequest = { categoryDropdownExpanded = false }
                        ) {
                            inventoryCategoryOptions.forEach { cat ->
                                val isSelected = cat == editCategory
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = cat,
                                            fontSize = 13.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                        )
                                    },
                                    onClick = {
                                        editCategory = cat
                                        categoryDropdownExpanded = false
                                        editSku = getNextSequentialSku(rawMaterials, cat)
                                    }
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = editSku,
                        onValueChange = { editSku = it },
                        label = { Text("SKU / Item ID") },
                        singleLine = true,
                        shape = OneUiTokens.PillShape,
                        trailingIcon = {
                            IconButton(
                                onClick = {
                                    editSku = getNextSequentialSku(rawMaterials, editCategory)
                                }
                            ) {
                                Icon(
                                    painter = painterResource("drawable/history.xml"),
                                    contentDescription = "Auto SKU",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = editStock,
                        onValueChange = { editStock = it },
                        label = { Text("Stock Quantity") },
                        singleLine = true,
                        shape = OneUiTokens.PillShape,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = editCost,
                        onValueChange = { editCost = it },
                        label = { Text("Unit Cost (₱)") },
                        placeholder = { Text("—") },
                        singleLine = true,
                        shape = OneUiTokens.PillShape,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = editMinAlert,
                        onValueChange = { editMinAlert = it },
                        label = { Text("Reorder Point / Threshold") },
                        singleLine = true,
                        shape = OneUiTokens.PillShape,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = editUnit,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Unit of Measurement") },
                            shape = OneUiTokens.PillShape,
                            trailingIcon = {
                                IconButton(onClick = { unitDropdownExpanded = !unitDropdownExpanded }) {
                                    Icon(
                                        painter = painterResource("drawable/expand.xml"),
                                        contentDescription = "Dropdown",
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            },
                            modifier = Modifier.fillMaxWidth().clickable { unitDropdownExpanded = !unitDropdownExpanded }
                        )

                        DropdownMenu(
                            expanded = unitDropdownExpanded,
                            onDismissRequest = { unitDropdownExpanded = false }
                        ) {
                            inventoryUnitOptions.forEach { u ->
                                val isSelected = u == editUnit
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = u,
                                            fontSize = 13.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                        )
                                    },
                                    onClick = {
                                        editUnit = u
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
                        if (editName.isNotBlank()) {
                            onUpdateMaterial(
                                mat.id,
                                editName.trim(),
                                editCategory.trim(),
                                editStock.toDoubleOrNull() ?: mat.stockQty,
                                editUnit.trim(),
                                editCost.toDoubleOrNull() ?: mat.costPrice,
                                editMinAlert.toDoubleOrNull() ?: mat.minStockAlert,
                                editSku.trim()
                            )
                            editingMaterial = null
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PaletteAmber),
                    shape = OneUiTokens.PillShape
                ) {
                    Text("Save", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { editingMaterial = null }) {
                    Text("Cancel", color = MaterialTheme.colorScheme.onSurface)
                }
            }
        )
    }

    // Modal: Restock Material
    restockingMaterial?.let { mat ->
        var addQtyInput by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { restockingMaterial = null },
            title = { Text("Restock ${mat.name}", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text("Current Stock: ${mat.stockQty} ${mat.unit}")
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = addQtyInput,
                        onValueChange = { addQtyInput = it },
                        label = { Text("Additional Quantity (${mat.unit})") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val addQty = addQtyInput.toDoubleOrNull() ?: 0.0
                        if (addQty > 0) {
                            onRestockMaterial(mat.id, addQty)
                            restockingMaterial = null
                        }
                    }
                ) { Text("Restock Now") }
            },
            dismissButton = { TextButton(onClick = { restockingMaterial = null }) { Text("Cancel") } }
        )
    }

    // Modal: Confirm Move Material to Recycle Bin
    pendingDeleteMaterial?.let { mat ->
        AlertDialog(
            onDismissRequest = { pendingDeleteMaterial = null },
            shape = OneUiTokens.FocusBlockShape,
            title = { Text("Move to Recycle Bin?", fontWeight = FontWeight.Bold) },
            text = {
                Text("Are you sure you want to move '${mat.name}' (${mat.sku}) to the Recycle Bin? You can restore it later from Settings → Recycle Bin.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteMaterial(mat.id)
                        pendingDeleteMaterial = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PaletteRed),
                    shape = OneUiTokens.PillShape
                ) { Text("Move to Bin", color = Color.White, fontWeight = FontWeight.Bold) }
            },
            dismissButton = { TextButton(onClick = { pendingDeleteMaterial = null }) { Text("Cancel") } }
        )
    }
}
}

@Composable
fun SharedRecipeBomView(
    products: List<Product>,
    categories: List<CategoryItem> = emptyList(),
    rawMaterials: List<RawMaterialItem>,
    recipeBOMList: List<RecipeBOMItem>,
    onAddRecipeBOM: (productId: Int, inventoryId: Int, requiredQty: Double, variantType: String) -> Unit,
    onUpdateRecipeBOM: (bomId: Int, requiredQty: Double, variantType: String) -> Unit,
    onDeleteRecipeBOM: (bomId: Int) -> Unit,
    onClearProductRecipe: (productId: Int) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategoryFilter by remember { mutableStateOf("All") }
    var selectedProductForAdd by remember { mutableStateOf<Product?>(null) }
    var selectedItemForEdit by remember { mutableStateOf<RecipeBOMItem?>(null) }
    var pendingDeleteRecipeForProduct by remember { mutableStateOf<Product?>(null) }
    var pendingDeleteBOMItem by remember { mutableStateOf<RecipeBOMItem?>(null) }

    val expandedCategories = remember { mutableStateMapOf<String, Boolean>() }

    val categoryOrderMap = remember(categories) {
        categories.associate { it.name.trim().lowercase(Locale.US) to it.sortOrder }
    }

    val bomCategoryOptions = remember(products, categories) {
        val catsInProducts = (products.map { it.category } + categories.map { it.name }).distinct().filter { it.isNotBlank() }
        val sortedCats = catsInProducts.sortedWith(
            compareBy<String> { cat -> categoryOrderMap[cat.trim().lowercase(Locale.US)] ?: 9999 }
                .thenBy { cat -> cat.lowercase(Locale.US) }
        )
        listOf("All") + sortedCats
    }

    val filteredProducts = remember(products, recipeBOMList, searchQuery, selectedCategoryFilter) {
        products.filter { prod ->
            val matchesCat = selectedCategoryFilter == "All" || prod.category.equals(selectedCategoryFilter, ignoreCase = true)
            val matchesSearch = searchQuery.isBlank() ||
                    prod.name.contains(searchQuery, ignoreCase = true) ||
                    prod.category.contains(searchQuery, ignoreCase = true) ||
                    recipeBOMList.any { bom -> bom.productId == prod.id && bom.inventoryName.contains(searchQuery, ignoreCase = true) }
            matchesCat && matchesSearch
        }
    }

    val groupedProducts = remember(filteredProducts, categories) {
        filteredProducts.groupBy { it.category }
            .toList()
            .sortedWith(
                compareBy<Pair<String, List<Product>>> { entry ->
                    categoryOrderMap[entry.first.trim().lowercase(Locale.US)] ?: 9999
                }.thenBy { entry -> entry.first.lowercase(Locale.US) }
            )
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isPortrait = maxWidth < 800.dp
        val bomFilterState = rememberLazyListState()
        val bomFilterScope = rememberCoroutineScope()

        Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {

        // Category Filter Chips Row with Inline Search Bar
        LazyRow(
            state = bomFilterState,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 10.dp)
                .touchAndMouseScrollable(bomFilterState, orientation = Orientation.Horizontal, coroutineScope = bomFilterScope),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            item(key = "bom_search_bar") {
                PosSearchBar(
                    query = searchQuery,
                    onQueryChange = { searchQuery = it },
                    placeholderText = "Search...",
                    uiScale = 1.0f,
                    modifier = Modifier.width(if (isPortrait) 180.dp else 220.dp)
                )
            }

            items(bomCategoryOptions, key = { it }, contentType = { "bom_filter_chip" }) { catName ->
                val isSel = selectedCategoryFilter.equals(catName, ignoreCase = true)
                Surface(
                    onClick = {
                        selectedCategoryFilter = catName
                        if (!catName.equals("All", ignoreCase = true)) {
                            expandedCategories[catName] = true
                        }
                    },
                    shape = OneUiTokens.PillShape,
                    color = if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .height(38.dp)
                            .padding(horizontal = 16.dp)
                    ) {
                        Text(
                            text = if (catName == "All") "All" else catName,
                            fontSize = 12.5.sp,
                            fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSel) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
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
                        fontSize = 13.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                val bomListState = rememberLazyListState()
                val bomScope = rememberCoroutineScope()
                LazyColumn(
                    state = bomListState,
                    modifier = Modifier
                        .fillMaxSize()
                        .touchAndMouseScrollable(bomListState, coroutineScope = bomScope),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(
                        items = groupedProducts,
                        key = { (categoryName, _) -> categoryName },
                        contentType = { "bom_category_group" }
                    ) { (categoryName, catProducts) ->
                        val isCatExpanded = expandedCategories[categoryName] ?: searchQuery.isNotBlank()
                        val catRecipeCount = catProducts.sumOf { prod -> recipeBOMList.count { it.productId == prod.id } }

                        Card(
                            shape = OneUiTokens.FocusBlockShape,
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(OneUiTokens.FocusBlockShape)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                // Category Header Row (Expandable / Collapsible)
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
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Surface(
                                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                                            shape = OneUiTokens.PillShape
                                        ) {
                                            Text(
                                                text = "${catProducts.size} items • $catRecipeCount ingredients",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                            )
                                        }
                                    }

                                    Icon(
                                        painter = painterResource(if (isCatExpanded) "drawable/hide.xml" else "drawable/expand.xml"),
                                        contentDescription = if (isCatExpanded) "Collapse" else "Expand",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }

                                AnimatedVisibility(visible = isCatExpanded) {
                                    Column(
                                        modifier = Modifier.padding(top = 10.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        val productGridRows = catProducts.chunked(columns)
                                        productGridRows.forEach { rowProducts ->
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                for (prod in rowProducts) {
                                                    val prodIngredients = recipeBOMList.filter { bomItem -> bomItem.productId == prod.id }
                                                    Card(
                                                        shape = OneUiTokens.FocusBlockShape,
                                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                                                        modifier = Modifier
                                                            .weight(1f)
                                                            .heightIn(min = 130.dp)
                                                            .clip(OneUiTokens.FocusBlockShape)
                                                    ) {
                                                        Column(modifier = Modifier.padding(10.dp)) {
                                                            Row(
                                                                modifier = Modifier.fillMaxWidth(),
                                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                                verticalAlignment = Alignment.CenterVertically
                                                            ) {
                                                                Text(
                                                                    text = prod.name,
                                                                    fontWeight = FontWeight.Bold,
                                                                    fontSize = 14.sp,
                                                                    color = MaterialTheme.colorScheme.onSurface,
                                                                    maxLines = 1,
                                                                    overflow = TextOverflow.Ellipsis,
                                                                    modifier = Modifier.weight(1f)
                                                                )

                                                                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                                                    IconButton(
                                                                        onClick = { selectedProductForAdd = prod },
                                                                        modifier = Modifier.size(26.dp)
                                                                    ) {
                                                                        Icon(
                                                                            painter = painterResource("drawable/add.xml"),
                                                                            contentDescription = "Add Ingredient",
                                                                            tint = MaterialTheme.colorScheme.primary,
                                                                            modifier = Modifier.size(16.dp)
                                                                        )
                                                                    }

                                                                    if (prodIngredients.isNotEmpty()) {
                                                                        IconButton(
                                                                            onClick = { pendingDeleteRecipeForProduct = prod },
                                                                            modifier = Modifier.size(26.dp)
                                                                        ) {
                                                                            Icon(
                                                                                painter = painterResource("drawable/delete.xml"),
                                                                                contentDescription = "Clear All Ingredients",
                                                                                tint = PaletteRed,
                                                                                modifier = Modifier.size(16.dp)
                                                                            )
                                                                        }
                                                                    }
                                                                }
                                                            }

                                                            HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp), thickness = 0.5.dp)

                                                            if (prodIngredients.isEmpty()) {
                                                                Text("• No ingredients configured", fontSize = 12.sp, color = MaterialTheme.colorScheme.outline)
                                                            } else {
                                                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                                                    prodIngredients.forEach { bom ->
                                                                        val variantTag = when (bom.variantType) {
                                                                            "Hot" -> " [Hot Only]"
                                                                            "Iced" -> " [Iced Only]"
                                                                            else -> ""
                                                                        }
                                                                        Row(
                                                                            modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                                                                            horizontalArrangement = Arrangement.SpaceBetween,
                                                                            verticalAlignment = Alignment.CenterVertically
                                                                        ) {
                                                                            Text(
                                                                                text = "• ${bom.requiredQty} ${bom.unit} ${bom.inventoryName}$variantTag",
                                                                                fontSize = 12.sp,
                                                                                fontWeight = FontWeight.Medium,
                                                                                color = MaterialTheme.colorScheme.onSurface,
                                                                                modifier = Modifier.weight(1f)
                                                                            )
                                                                            Row(horizontalArrangement = Arrangement.spacedBy(1.dp)) {
                                                                                IconButton(
                                                                                    onClick = { selectedItemForEdit = bom },
                                                                                    modifier = Modifier.size(22.dp)
                                                                                ) {
                                                                                    Icon(
                                                                                        painter = painterResource("drawable/edit.xml"),
                                                                                        contentDescription = "Edit Ingredient",
                                                                                        tint = PaletteAmber,
                                                                                        modifier = Modifier.size(14.dp)
                                                                                    )
                                                                                }
                                                                                IconButton(
                                                                                    onClick = { pendingDeleteBOMItem = bom },
                                                                                    modifier = Modifier.size(22.dp)
                                                                                ) {
                                                                                    Icon(
                                                                                        painter = painterResource("drawable/delete.xml"),
                                                                                        contentDescription = "Remove Ingredient",
                                                                                        tint = PaletteRed,
                                                                                        modifier = Modifier.size(14.dp)
                                                                                    )
                                                                                }
                                                                            }
                                                                        }
                                                                    }
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                                if (rowProducts.size < columns) {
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
        }
    }

    // Modal Dialog: Add New Ingredient to Product Recipe
    selectedProductForAdd?.let { prod ->
        var selectedMatId by remember { mutableIntStateOf(rawMaterials.firstOrNull()?.id ?: 1) }
        var qtyInput by remember { mutableStateOf("") }
        var variantInput by remember { mutableStateOf("All") }
        var searchIngredientQuery by remember { mutableStateOf("") }

        val filteredMaterials = remember(rawMaterials, searchIngredientQuery) {
            if (searchIngredientQuery.isBlank()) rawMaterials
            else rawMaterials.filter { it.name.contains(searchIngredientQuery, ignoreCase = true) }
        }

        AlertDialog(
            onDismissRequest = { selectedProductForAdd = null },
            shape = OneUiTokens.FocusBlockShape,
            modifier = Modifier.widthIn(min = 340.dp, max = 500.dp).wrapContentHeight().clip(OneUiTokens.FocusBlockShape),
            title = { Text("Add Ingredient to ${prod.name}", fontWeight = FontWeight.Bold, fontSize = 16.sp) },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Applies to Drink Variant:", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        listOf("All / Both" to "All", "Hot Only" to "Hot", "Iced Only" to "Iced").forEach { (label, value) ->
                            val isSel = variantInput == value
                            FilterChip(
                                selected = isSel,
                                onClick = { variantInput = value },
                                label = {
                                    Text(
                                        text = label,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        textAlign = TextAlign.Center,
                                        maxLines = 1,
                                        softWrap = false,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                },
                                shape = OneUiTokens.PillShape,
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = Color.White,
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                    labelColor = MaterialTheme.colorScheme.onSurface
                                ),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    Text("Select Material Ingredient:", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface)

                    PosSearchBar(
                        query = searchIngredientQuery,
                        onQueryChange = { searchIngredientQuery = it },
                        placeholderText = "Search ingredient...",
                        uiScale = 1.0f,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Box(
                        modifier = Modifier
                            .heightIn(max = 200.dp)
                            .fillMaxWidth()
                            .clip(OneUiTokens.FocusBlockShape)
                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, OneUiTokens.FocusBlockShape)
                    ) {
                        if (filteredMaterials.isEmpty()) {
                            Box(modifier = Modifier.fillMaxSize().padding(12.dp), contentAlignment = Alignment.Center) {
                                Text("No matching ingredients found", fontSize = 11.5.sp, color = Color.Gray)
                            }
                        } else {
                            LazyColumn(modifier = Modifier.fillMaxSize().padding(4.dp)) {
                                items(
                                    items = filteredMaterials,
                                    key = { mat -> mat.id },
                                    contentType = { "raw_material_select_item" }
                                ) { mat ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { selectedMatId = mat.id }
                                            .padding(vertical = 4.dp, horizontal = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        RadioButton(selected = selectedMatId == mat.id, onClick = { selectedMatId = mat.id })
                                        Text("${mat.name} (${mat.stockQty} ${mat.unit} in stock)", fontSize = 12.sp, fontWeight = FontWeight.Medium)
                                    }
                                }
                            }
                        }
                    }

                    OutlinedTextField(
                        value = qtyInput,
                        onValueChange = { qtyInput = it },
                        label = { Text("Required Qty per Serving") },
                        placeholder = { Text("e.g. 1.0 or 15") },
                        singleLine = true,
                        shape = OneUiTokens.PillShape,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val q = qtyInput.toDoubleOrNull() ?: 1.0
                        if (q > 0.0) {
                            onAddRecipeBOM(prod.id, selectedMatId, q, variantInput)
                            selectedProductForAdd = null
                        }
                    },
                    shape = OneUiTokens.PillShape,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) { Text("Save Ingredient", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { selectedProductForAdd = null }) {
                    Text("Cancel", fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    // Modal Dialog: Edit Recipe Ingredient Quantity / Variant
    selectedItemForEdit?.let { bomItem ->
        var qtyInput by remember { mutableStateOf(bomItem.requiredQty.toString()) }
        var variantInput by remember { mutableStateOf(bomItem.variantType) }

        AlertDialog(
            onDismissRequest = { selectedItemForEdit = null },
            shape = OneUiTokens.FocusBlockShape,
            modifier = Modifier.widthIn(min = 320.dp, max = 460.dp).wrapContentHeight().clip(OneUiTokens.FocusBlockShape),
            title = { Text("Edit Recipe Ingredient: ${bomItem.inventoryName}", fontWeight = FontWeight.Bold, fontSize = 15.sp) },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Product: ${bomItem.productName}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)

                    Text("Applies to Drink Variant:", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        listOf("All / Both" to "All", "Hot Only" to "Hot", "Iced Only" to "Iced").forEach { (label, value) ->
                            val isSel = variantInput == value
                            FilterChip(
                                selected = isSel,
                                onClick = { variantInput = value },
                                label = {
                                    Text(
                                        text = label,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        textAlign = TextAlign.Center,
                                        maxLines = 1,
                                        softWrap = false,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                },
                                shape = OneUiTokens.PillShape,
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = Color.White,
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                    labelColor = MaterialTheme.colorScheme.onSurface
                                ),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    OutlinedTextField(
                        value = qtyInput,
                        onValueChange = { qtyInput = it },
                        label = { Text("Required Quantity (${bomItem.unit})") },
                        placeholder = { Text("e.g. 1.0 or 15") },
                        singleLine = true,
                        shape = OneUiTokens.PillShape,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val q = qtyInput.toDoubleOrNull() ?: bomItem.requiredQty
                        onUpdateRecipeBOM(bomItem.id, q, variantInput)
                        selectedItemForEdit = null
                    },
                    shape = OneUiTokens.PillShape,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) { Text("Save Ingredient", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { selectedItemForEdit = null }) {
                    Text("Cancel", fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    // Confirmation Dialog: Remove Single Ingredient
    pendingDeleteBOMItem?.let { item ->
        AlertDialog(
            onDismissRequest = { pendingDeleteBOMItem = null },
            title = { Text("Remove Ingredient?", fontWeight = FontWeight.Bold) },
            text = { Text("Are you sure you want to remove '${item.inventoryName}' (${item.requiredQty} ${item.unit}) from ${item.productName}?") },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteRecipeBOM(item.id)
                        pendingDeleteBOMItem = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PaletteRed)
                ) { Text("Remove", color = Color.White) }
            },
            dismissButton = { TextButton(onClick = { pendingDeleteBOMItem = null }) { Text("Cancel") } }
        )
    }

    // Confirmation Dialog: Clear All Ingredients for Product
    pendingDeleteRecipeForProduct?.let { prod ->
        AlertDialog(
            onDismissRequest = { pendingDeleteRecipeForProduct = null },
            title = { Text("Clear All Recipe Ingredients?", fontWeight = FontWeight.Bold) },
            text = { Text("Are you sure you want to clear all recipe ingredients for '${prod.name}'?") },
            confirmButton = {
                Button(
                    onClick = {
                        onClearProductRecipe(prod.id)
                        pendingDeleteRecipeForProduct = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PaletteRed)
                ) { Text("Clear All", color = Color.White) }
            },
            dismissButton = { TextButton(onClick = { pendingDeleteRecipeForProduct = null }) { Text("Cancel") } }
        )
    }
    }
}

fun filterOrdersByDate(
    orders: List<OrderHistoryItem>,
    rangeOption: String,
    specificDateStr: String = ""
): List<OrderHistoryItem> {
    if (rangeOption == "All Time" || rangeOption.isBlank()) return orders

    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    val todayStr = sdf.format(Date())

    fun getCutoffDate(daysAgo: Int): Date {
        val cal = java.util.Calendar.getInstance()
        cal.add(java.util.Calendar.DAY_OF_YEAR, -daysAgo)
        cal.set(java.util.Calendar.HOUR_OF_DAY, 0)
        cal.set(java.util.Calendar.MINUTE, 0)
        cal.set(java.util.Calendar.SECOND, 0)
        cal.set(java.util.Calendar.MILLISECOND, 0)
        return cal.time
    }

    return orders.filter { o ->
        val datePart = extractOrderDateOnly(o.timestamp)
        when (rangeOption) {
            "Today", "Daily (Today)" -> datePart == todayStr || o.timestamp.startsWith(todayStr)
            "Specific Date", "Date Range" -> {
                if (specificDateStr.isBlank()) {
                    true
                } else if (specificDateStr.contains("..")) {
                    val parts = specificDateStr.split("..")
                    val start = parts.getOrNull(0)?.trim().orEmpty()
                    val end = parts.getOrNull(1)?.trim().orEmpty()
                    val minDate = if (start.isNotBlank() && end.isNotBlank() && start > end) end else start
                    val maxDate = if (start.isNotBlank() && end.isNotBlank() && start > end) start else end
                    if (minDate.isNotBlank() && maxDate.isNotBlank()) {
                        datePart in minDate..maxDate
                    } else if (minDate.isNotBlank()) {
                        datePart >= minDate
                    } else {
                        true
                    }
                } else {
                    datePart == specificDateStr.trim() || o.timestamp.startsWith(specificDateStr.trim())
                }
            }
            "Last 7 Days" -> {
                val cutoff = getCutoffDate(7)
                try {
                    val d = sdf.parse(datePart)
                    d != null && !d.before(cutoff)
                } catch (_: Exception) { true }
            }
            "Last 30 Days" -> {
                val cutoff = getCutoffDate(30)
                try {
                    val d = sdf.parse(datePart)
                    d != null && !d.before(cutoff)
                } catch (_: Exception) { true }
            }
            "Monthly" -> {
                val currentYearMonth = todayStr.take(7)
                datePart.startsWith(currentYearMonth) || o.timestamp.startsWith(currentYearMonth)
            }
            "1 Year", "Last 1 Year", "Yearly" -> {
                val cutoff = getCutoffDate(365)
                try {
                    val d = sdf.parse(datePart)
                    d != null && !d.before(cutoff)
                } catch (_: Exception) { true }
            }
            else -> true
        }
    }
}

data class SummaryItemRow(
    val qty: String,
    val name: String,
    val subtotal: Double? = null
)

fun parseItemsSummary(itemsSummary: String, productsList: List<Product> = emptyList()): List<SummaryItemRow> {
    if (itemsSummary.isBlank()) return emptyList()
    val list = mutableListOf<SummaryItemRow>()

    var cleanSummary = itemsSummary
    val bracketRegex = Regex("\\[(.*)]")
    cleanSummary = cleanSummary.replace(bracketRegex, "").trim()

    val delimiter = if (cleanSummary.contains(";")) ";" else ","
    val parts = cleanSummary.split(delimiter)

    val productMap = if (productsList.isNotEmpty()) productsList.associateBy { it.name.trim().lowercase(Locale.US) } else emptyMap()

    for (p in parts) {
        val trimmed = p.trim()
        if (trimmed.isBlank()) continue

        var priceVal: Double? = null
        var mainPart = trimmed
        if (trimmed.contains(" - ₱") || trimmed.contains(" - Php") || trimmed.contains(" - P")) {
            val priceSplit = trimmed.split(Regex("""\s*-\s*(?:₱|Php|P)\s*"""))
            if (priceSplit.size >= 2) {
                mainPart = priceSplit[0].trim()
                priceVal = priceSplit[1].replace(",", "").trim().toDoubleOrNull()
            }
        }

        val regexTrailingX = Regex("""^(.*?)\s*\((.*?)\)\s*x(\d+)$""", RegexOption.IGNORE_CASE)
        val matchTrailing = regexTrailingX.find(mainPart)
        if (matchTrailing != null) {
            val name = matchTrailing.groupValues[1].trim()
            val variant = matchTrailing.groupValues[2].trim()
            val qtyInt = matchTrailing.groupValues[3].toIntOrNull() ?: 1
            val qtyStr = "${qtyInt}x"
            val fullName = if (variant.isNotBlank()) "$name ($variant)" else name

            if (priceVal == null && productMap.isNotEmpty()) {
                val matchedProd = productMap[name.lowercase(Locale.US)]
                if (matchedProd != null) {
                    val vUpper = variant.uppercase(Locale.US)
                    val unitPrice = when {
                        (vUpper.contains("HOT") || vUpper.contains("H")) && matchedProd.hotPrice > 0 -> matchedProd.hotPrice
                        (vUpper.contains("ICED") || vUpper.contains("I")) && matchedProd.icedPrice > 0 -> matchedProd.icedPrice
                        matchedProd.hotPrice > 0 -> matchedProd.hotPrice
                        else -> matchedProd.icedPrice
                    }
                    if (unitPrice > 0) {
                        priceVal = unitPrice * qtyInt
                    }
                }
            }

            list.add(SummaryItemRow(qtyStr, fullName, priceVal))
            continue
        }

        val regexSimple = Regex("""^(.*?)\s+x(\d+)$""", RegexOption.IGNORE_CASE)
        val matchSimple = regexSimple.find(mainPart)
        if (matchSimple != null) {
            val name = matchSimple.groupValues[1].trim()
            val qtyInt = matchSimple.groupValues[2].toIntOrNull() ?: 1
            val qtyStr = "${qtyInt}x"

            if (priceVal == null && productMap.isNotEmpty()) {
                val matchedProd = productMap[name.lowercase(Locale.US)]
                if (matchedProd != null) {
                    val unitPrice = if (matchedProd.hotPrice > 0) matchedProd.hotPrice else matchedProd.icedPrice
                    if (unitPrice > 0) {
                        priceVal = unitPrice * qtyInt
                    }
                }
            }

            list.add(SummaryItemRow(qtyStr, name, priceVal))
            continue
        }

        list.add(SummaryItemRow("1x", mainPart, priceVal))
    }
    return list
}

fun extractOrderDateOnly(timestamp: String): String {
    if (timestamp.isBlank()) return "Recent"
    val dateRegex = Regex("""\b(\d{4}-\d{2}-\d{2})\b""")
    val match = dateRegex.find(timestamp)
    if (match != null) return match.groupValues[1]

    val slashRegex = Regex("""\b(\d{1,2}/\d{1,2}/\d{4})\b""")
    val matchSlash = slashRegex.find(timestamp)
    if (matchSlash != null) return matchSlash.groupValues[1]

    return timestamp.substringBefore(" ").ifBlank { "Recent" }
}

fun parseTimestampToMillis(rawTimestamp: String): Long {
    if (rawTimestamp.isBlank()) return 0L
    val formats = listOf(
        SimpleDateFormat("yyyy-MM-dd hh:mm a", Locale.US),
        SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US),
        SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US),
        SimpleDateFormat("yyyy-MM-dd", Locale.US),
        SimpleDateFormat("yyyy/MM/dd hh:mm a", Locale.US),
        SimpleDateFormat("yyyy/MM/dd HH:mm:ss", Locale.US),
        SimpleDateFormat("MM/dd/yyyy hh:mm a", Locale.US)
    )
    for (sdf in formats) {
        try {
            val date = sdf.parse(rawTimestamp)
            if (date != null) return date.time
        } catch (_: Exception) {}
    }
    return 0L
}

@Composable
fun SharedOrdersHistoryView(
    orderHistoryList: List<OrderHistoryItem>,
    onVoidOrder: (orderId: Int) -> Unit,
    onPrintReceipt: (order: OrderHistoryItem) -> Unit,
    onClearOrderHistory: () -> Unit = {},
    onShowNotification: (String) -> Unit,
    productsList: List<Product> = emptyList()
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("Daily (Today)") }
    var showFilterDropdown by remember { mutableStateOf(false) }
    var showDatePickerDialog by remember { mutableStateOf(false) }

    val latestDateInHistory = remember(orderHistoryList) {
        orderHistoryList.map { extractOrderDateOnly(it.timestamp) }.filter { it.length == 10 && it.startsWith("20") }.maxOrNull() ?: SimpleDateFormat("yyyy-MM-dd", Locale.US).format(java.util.Date())
    }
    var selectedSpecificDate by remember(latestDateInHistory) { mutableStateOf(latestDateInHistory) }
    var pendingVoidItem by remember { mutableStateOf<OrderHistoryItem?>(null) }
    var showClearHistoryDialog by remember { mutableStateOf(false) }

    val filterOptions = listOf(
        "Daily (Today)",
        "Last 7 Days",
        "Last 30 Days",
        "Monthly",
        "1 Year",
        "All Time"
    )

    val filteredOrders = remember(orderHistoryList, searchQuery, selectedFilter, selectedSpecificDate) {
        val dateFiltered = filterOrdersByDate(orderHistoryList, selectedFilter, selectedSpecificDate)
        dateFiltered.filter { order ->
            searchQuery.isBlank() ||
                    order.customerName.contains(searchQuery, ignoreCase = true) ||
                    "#${order.id}".contains(searchQuery, ignoreCase = true) ||
                    order.cashierName.contains(searchQuery, ignoreCase = true) ||
                    order.itemsSummary.contains(searchQuery, ignoreCase = true)
        }.sortedWith(
            compareByDescending<OrderHistoryItem> { parseTimestampToMillis(it.timestamp) }
                .thenByDescending { it.id }
        )
    }

    val activeOrders = remember(filteredOrders) { filteredOrders.filter { !it.isVoided } }
    val totalGrossSales = activeOrders.sumOf { if (it.grossAmount > 0) it.grossAmount else it.total }
    val totalFeesDeducted = activeOrders.sumOf { it.feeAmount }
    val totalNetSales = activeOrders.sumOf { if (it.netAmount > 0) it.netAmount else (it.grossAmount - it.feeAmount) }

    fun getCashPortion(item: OrderHistoryItem): Double {
        if (item.isVoided) return 0.0
        val amount = if (item.grossAmount > 0) item.grossAmount else item.total
        return when {
            item.paymentMethod.contains("Cash", ignoreCase = true) && !item.paymentMethod.startsWith("Split", ignoreCase = true) -> amount
            item.paymentMethod.startsWith("Split", ignoreCase = true) -> {
                val match = Regex("""Cash:\s*₱?([\d.]+)""").find(item.paymentMethod)
                match?.groupValues?.get(1)?.toDoubleOrNull() ?: 0.0
            }
            else -> 0.0
        }
    }

    fun getQrPortion(item: OrderHistoryItem): Double {
        if (item.isVoided) return 0.0
        val amount = if (item.grossAmount > 0) item.grossAmount else item.total
        return when {
            (item.paymentMethod.contains("QR", ignoreCase = true) || item.paymentMethod.contains("GCash", ignoreCase = true) || item.paymentMethod.contains("Maya", ignoreCase = true) || item.paymentMethod.contains("E-Wallet", ignoreCase = true)) && !item.paymentMethod.startsWith("Split", ignoreCase = true) -> amount
            item.paymentMethod.startsWith("Split", ignoreCase = true) -> {
                val match = Regex("""(?:GCash|Maya|QR|E-Wallet):\s*₱?([\d.]+)""").find(item.paymentMethod)
                match?.groupValues?.get(1)?.toDoubleOrNull() ?: 0.0
            }
            else -> 0.0
        }
    }

    fun getCardPortion(item: OrderHistoryItem): Double {
        if (item.isVoided) return 0.0
        val amount = if (item.grossAmount > 0) item.grossAmount else item.total
        return when {
            (item.paymentMethod.contains("Card", ignoreCase = true) || item.paymentMethod.contains("Credit", ignoreCase = true) || item.paymentMethod.contains("Debit", ignoreCase = true) || item.paymentMethod.contains("Visa", ignoreCase = true) || item.paymentMethod.contains("Mastercard", ignoreCase = true)) && !item.paymentMethod.startsWith("Split", ignoreCase = true) -> amount
            item.paymentMethod.startsWith("Split", ignoreCase = true) -> {
                val match = Regex("""Card:\s*₱?([\d.]+)""").find(item.paymentMethod)
                match?.groupValues?.get(1)?.toDoubleOrNull() ?: 0.0
            }
            else -> 0.0
        }
    }

    val cashSales = filteredOrders.sumOf { getCashPortion(it) }
    val qrSales = filteredOrders.sumOf { getQrPortion(it) }
    val cardSales = filteredOrders.sumOf { getCardPortion(it) }

    val groupedOrders = remember(filteredOrders, selectedFilter) {
        filteredOrders.groupBy { item ->
            val ts = extractOrderDateOnly(item.timestamp)
            when (selectedFilter) {
                "Monthly" -> if (ts.length >= 7) ts.take(7) else "Other"
                "Yearly", "1 Year" -> if (ts.length >= 4) ts.take(4) else "Other"
                else -> ts
            }
        }.toList().sortedByDescending { it.first }
    }

    val overviewTitle = remember(selectedFilter, selectedSpecificDate) {
        when {
            selectedFilter.startsWith("Daily") -> "Today's Sales Overview"
            selectedFilter == "Date Range" || selectedSpecificDate.contains("..") -> {
                val parts = selectedSpecificDate.split("..")
                if (parts.size == 2 && parts[0] != parts[1]) {
                    "Sales Overview from ${parts[0]} to ${parts[1]}"
                } else {
                    "Sales Overview for ${parts.getOrElse(0) { selectedSpecificDate }}"
                }
            }
            selectedFilter.startsWith("Specific Date") -> "Sales Overview for $selectedSpecificDate"
            selectedFilter == "Monthly" -> "Monthly Sales Overview"
            selectedFilter == "1 Year" -> "Yearly Sales Overview"
            else -> "All-Time Sales Overview"
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Search Bar & Actions
        PosSearchBar(
            query = searchQuery,
            onQueryChange = { searchQuery = it },
            placeholderText = "Search by order #, customer name, items, or cashier...",
            uiScale = 1.0f,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Filter Selector Bar (Dropdown + Date Input) - Matching Android Layout
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box {
                Surface(
                    onClick = { showFilterDropdown = true },
                    shape = OneUiTokens.PillShape,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary),
                    shadowElevation = 0.dp,
                    tonalElevation = 0.dp,
                    modifier = Modifier.clip(OneUiTokens.PillShape)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(selectedFilter, fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = MaterialTheme.colorScheme.onSurface)
                        Text("▼", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }

                DropdownMenu(
                    expanded = showFilterDropdown,
                    onDismissRequest = { showFilterDropdown = false }
                ) {
                    filterOptions.forEach { option ->
                        DropdownMenuItem(
                            text = { Text(option, fontWeight = if (selectedFilter == option) FontWeight.Bold else FontWeight.Normal) },
                            onClick = {
                                selectedFilter = option
                                showFilterDropdown = false
                            }
                        )
                    }
                }
            }

            val isDateActive = selectedFilter == "Specific Date" || selectedFilter == "Date Range" || selectedSpecificDate.contains("..")
            val datePillLabel = remember(selectedFilter, selectedSpecificDate) {
                val sdfNow = SimpleDateFormat("yyyy-MM-dd", Locale.US)
                val currentToday = sdfNow.format(Date())
                if (selectedSpecificDate.contains("..")) {
                    val parts = selectedSpecificDate.split("..")
                    if (parts.size == 2 && parts[0] != parts[1]) "${parts[0]} to ${parts[1]}" else parts.getOrElse(0) { selectedSpecificDate }
                } else if (selectedSpecificDate.isNotBlank() && isDateActive) {
                    selectedSpecificDate
                } else {
                    currentToday
                }
            }

            Surface(
                onClick = { showDatePickerDialog = true },
                shape = OneUiTokens.PillShape,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(
                    width = 1.dp,
                    color = if (isDateActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                ),
                shadowElevation = 0.dp,
                tonalElevation = 0.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        painter = painterResource("drawable/calendar_month.xml"),
                        contentDescription = "Pick Specific Date",
                        tint = if (isDateActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = datePillLabel,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isDateActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            if (orderHistoryList.isNotEmpty()) {
                OutlinedButton(
                    onClick = { showClearHistoryDialog = true },
                    shape = OneUiTokens.PillShape,
                    border = BorderStroke(1.dp, PaletteRed.copy(alpha = 0.6f)),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier.height(36.dp)
                ) {
                    Icon(
                        painter = painterResource("drawable/delete.xml"),
                        contentDescription = "Clear History",
                        tint = PaletteRed,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Clear History", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = PaletteRed)
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Financial & KPI Summary Card (Matching Android Material U)
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
            shape = OneUiTokens.FocusBlockShape,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(overviewTitle, fontSize = 14.5.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                    Surface(
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                        shape = OneUiTokens.PillShape
                    ) {
                        Text("${activeOrders.size} Orders", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
                    }
                }

                HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Card(
                        modifier = Modifier.weight(1f),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text("Gross Sales", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Medium)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text("₱${String.format(Locale.US, "%.2f", totalGrossSales)}", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                        }
                    }

                    if (totalFeesDeducted > 0) {
                        Card(
                            modifier = Modifier.weight(1f),
                            colors = CardDefaults.cardColors(containerColor = PaletteRed.copy(alpha = 0.06f)),
                            border = BorderStroke(1.dp, PaletteRed.copy(alpha = 0.3f)),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text("Fees Deducted", fontSize = 11.sp, color = PaletteRed, fontWeight = FontWeight.Medium)
                                Spacer(modifier = Modifier.height(2.dp))
                                Text("-₱${String.format(Locale.US, "%.2f", totalFeesDeducted)}", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = PaletteRed)
                            }
                        }
                    }

                    Card(
                        modifier = Modifier.weight(1f),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text("Net Earnings", fontSize = 11.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text("₱${String.format(Locale.US, "%.2f", totalNetSales)}", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            painter = painterResource("drawable/payments_24.xml"),
                            contentDescription = "Cash",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Cash: ₱${String.format(Locale.US, "%.2f", cashSales)}", fontSize = 12.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurface)
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            painter = painterResource("drawable/mobile_24dp.xml"),
                            contentDescription = "QR",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("QR: ₱${String.format(Locale.US, "%.2f", qrSales)}", fontSize = 12.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurface)
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            painter = painterResource("drawable/credit_card_24dp.xml"),
                            contentDescription = "Card",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Card: ₱${String.format(Locale.US, "%.2f", cardSales)}", fontSize = 12.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurface)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Order Records List with Group Headers (Matching Android)
        if (filteredOrders.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No order history records found.", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            val orderHistoryState = rememberLazyListState()
            val orderHistoryScope = rememberCoroutineScope()
            LazyColumn(
                state = orderHistoryState,
                modifier = Modifier
                    .fillMaxSize()
                    .touchAndMouseScrollable(orderHistoryState, coroutineScope = orderHistoryScope),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                groupedOrders.forEach { (dateStr, ordersInGroup) ->
                    item(key = "header_$dateStr", contentType = "order_history_header") {
                        val groupTotal = ordersInGroup.filter { !it.isVoided }.sumOf { it.total }
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                            shape = OneUiTokens.PillShape,
                            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                            modifier = Modifier.fillMaxWidth().padding(top = 4.dp).clip(OneUiTokens.PillShape)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        painter = painterResource("drawable/calendar_month.xml"),
                                        contentDescription = "Calendar",
                                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("$dateStr (${ordersInGroup.size} orders)", fontWeight = FontWeight.Bold, fontSize = 12.5.sp, color = MaterialTheme.colorScheme.onPrimaryContainer)
                                }
                                Text("Group Total: ₱${String.format(Locale.US, "%.2f", groupTotal)}", fontWeight = FontWeight.Bold, fontSize = 12.5.sp, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }

                    items(
                        items = ordersInGroup,
                        key = { order -> order.cloudId.ifBlank { "ORD_${order.id}_${order.timestamp}" } },
                        contentType = { "order_history_item" }
                    ) { order ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = if (order.isVoided) Color(0xFFFFEBEE) else MaterialTheme.colorScheme.surface),
                            shape = OneUiTokens.FocusBlockShape,
                            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                            border = BorderStroke(1.dp, if (order.isVoided) PaletteRed else MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth().clip(OneUiTokens.FocusBlockShape)
                        ) {
                            Column(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                // Top Header: Customer Name (Without prefixing #orderId, matching Android)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (order.customerName.startsWith("Customer", ignoreCase = true)) order.customerName else "Customer: ${order.customerName}",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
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
                                                text = order.paymentMethod,
                                                fontSize = 10.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }

                                        if (order.isVoided) {
                                            Surface(color = PaletteRed, shape = RoundedCornerShape(4.dp)) {
                                                Text(
                                                    text = "VOIDED",
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color.White,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(2.dp))

                                // Financial Metrics Bar
                                Surface(
                                    color = if (order.isVoided) Color(0xFFFFEBEE).copy(alpha = 0.5f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                    shape = RoundedCornerShape(6.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text("Gross Total", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Medium)
                                            Text("₱${String.format(Locale.US, "%.2f", if (order.grossAmount > 0) order.grossAmount else order.total)}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = if (order.isVoided) PaletteRed else MaterialTheme.colorScheme.onSurface)
                                        }

                                        if (!order.isVoided && order.feeAmount > 0.0) {
                                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                Text("Fee (${if (order.feePercentage > 0) "${order.feePercentage.toInt()}%" else "Deduction"})", fontSize = 10.sp, color = PaletteRed, fontWeight = FontWeight.Medium)
                                                Text("-₱${String.format(Locale.US, "%.2f", order.feeAmount)}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = PaletteRed)
                                            }
                                        }

                                        Column(horizontalAlignment = Alignment.End) {
                                            Text("Net Earnings", fontSize = 10.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                                            Text("₱${String.format(Locale.US, "%.2f", if (order.netAmount > 0) order.netAmount else order.total)}", fontSize = 13.5.sp, fontWeight = FontWeight.Bold, color = if (order.isVoided) PaletteRed else MaterialTheme.colorScheme.primary)
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(2.dp))

                                // Items Breakdown List (With Green Material U Quantity Badges)
                                val parsedItems = remember(order.itemsSummary, productsList) { parseItemsSummary(order.itemsSummary, productsList) }
                                Surface(
                                    color = if (order.isVoided) Color(0xFFFFEBEE).copy(alpha = 0.5f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                                    shape = RoundedCornerShape(6.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        parsedItems.forEach { itemRow ->
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Row(
                                                    modifier = Modifier.weight(1f).padding(end = 6.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    Surface(
                                                        color = if (order.isVoided) PaletteRed.copy(alpha = 0.15f) else MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                                                        shape = RoundedCornerShape(3.dp)
                                                    ) {
                                                        Text(
                                                            text = itemRow.qty,
                                                            fontSize = 11.5.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = if (order.isVoided) PaletteRed else MaterialTheme.colorScheme.primary,
                                                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                                        )
                                                    }
                                                    Text(
                                                        text = itemRow.name,
                                                        fontSize = 12.5.sp,
                                                        fontWeight = FontWeight.Medium,
                                                        color = if (order.isVoided) Color.Gray else MaterialTheme.colorScheme.onSurface,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }

                                                if (itemRow.subtotal != null) {
                                                    Text(
                                                        text = "₱${String.format(Locale.US, "%.2f", itemRow.subtotal)}",
                                                        fontSize = 12.sp,
                                                        fontWeight = FontWeight.SemiBold,
                                                        color = if (order.isVoided) Color.Gray else MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(4.dp))

                                // Footer: Recorded Timestamp, Cashier (in primary green) & Actions
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                painter = painterResource("drawable/calendar_month.xml"),
                                                contentDescription = "Date",
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(13.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Recorded: ${order.timestamp}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                painter = painterResource("drawable/person.xml"),
                                                contentDescription = "Cashier",
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(13.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Cashier: ${DesktopFirestoreSync.cleanCashierName(order.cashierName)}", fontSize = 11.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.primary)
                                        }
                                    }

                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedButton(
                                            onClick = { onPrintReceipt(order) },
                                            shape = OneUiTokens.PillShape,
                                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                            modifier = Modifier.height(34.dp)
                                        ) {
                                            Text("Print", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                        }

                                        if (!order.isVoided) {
                                            Button(
                                                onClick = { pendingVoidItem = order },
                                                colors = ButtonDefaults.buttonColors(containerColor = PaletteRed),
                                                shape = OneUiTokens.PillShape,
                                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                                modifier = Modifier.height(34.dp)
                                            ) {
                                                Text("Void", fontSize = 12.sp, color = Color.White, fontWeight = FontWeight.Bold)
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

    // Modal: Void Order Confirmation
    pendingVoidItem?.let { order ->
        AlertDialog(
            onDismissRequest = { pendingVoidItem = null },
            title = { Text("Void Order #${order.id}?", fontWeight = FontWeight.Bold) },
            text = { Text("Are you sure you want to void order #${order.id} for '${order.customerName}' (₱${order.total.toInt()})? This action will mark the transaction as voided.") },
            confirmButton = {
                Button(
                    onClick = {
                        onVoidOrder(order.id)
                        pendingVoidItem = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PaletteRed)
                ) { Text("Confirm Void", color = Color.White) }
            },
            dismissButton = {
                TextButton(onClick = { pendingVoidItem = null }) { Text("Cancel") }
            }
        )
    }

    if (showClearHistoryDialog) {
        AlertDialog(
            onDismissRequest = { showClearHistoryDialog = false },
            shape = OneUiTokens.FocusBlockShape,
            title = { Text("Move Sales History to Recycle Bin?", fontWeight = FontWeight.Bold) },
            text = { Text("Are you sure you want to move all ${orderHistoryList.size} sales history records to the Recycle Bin? You can restore them later from Settings → Recycle Bin.") },
            confirmButton = {
                Button(
                    onClick = {
                        onClearOrderHistory()
                        showClearHistoryDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PaletteRed),
                    shape = OneUiTokens.PillShape
                ) { Text("Move to Bin", color = Color.White, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showClearHistoryDialog = false }) { Text("Cancel") }
            }
        )
    }

    if (showDatePickerDialog) {
        val sdf = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US) }
        val todayStr = remember { sdf.format(Date()) }

        val initialActiveStart = remember(selectedFilter, selectedSpecificDate) {
            val isActiveCustom = selectedFilter == "Specific Date" || selectedFilter == "Date Range"
            if (isActiveCustom && selectedSpecificDate.isNotBlank()) {
                if (selectedSpecificDate.contains("..")) {
                    selectedSpecificDate.split("..").getOrElse(0) { todayStr }.trim()
                } else {
                    selectedSpecificDate.trim()
                }
            } else {
                todayStr
            }
        }

        val initialActiveEnd = remember(selectedFilter, selectedSpecificDate) {
            val isActiveCustom = selectedFilter == "Specific Date" || selectedFilter == "Date Range"
            if (isActiveCustom && selectedSpecificDate.isNotBlank()) {
                if (selectedSpecificDate.contains("..")) {
                    selectedSpecificDate.split("..").getOrElse(1) { initialActiveStart }.trim()
                } else {
                    selectedSpecificDate.trim()
                }
            } else {
                todayStr
            }
        }

        val initialIsRange = remember(selectedFilter, selectedSpecificDate) {
            (selectedFilter == "Date Range") || (selectedSpecificDate.contains("..") && initialActiveStart != initialActiveEnd)
        }

        var tempIsRangeMode by remember { mutableStateOf(initialIsRange) }
        var tempStartDate by remember { mutableStateOf(initialActiveStart) }
        var tempEndDate by remember { mutableStateOf(initialActiveEnd) }

        AlertDialog(
            onDismissRequest = { showDatePickerDialog = false },
            shape = OneUiTokens.FocusBlockShape,
            title = {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(
                        painter = painterResource("drawable/calendar_month.xml"),
                        contentDescription = "Calendar",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Text("Select Specific Date / Range", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // Mode selector pills: Single Date vs Date Range
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        FilterChip(
                            selected = !tempIsRangeMode,
                            onClick = {
                                tempIsRangeMode = false
                                if (tempStartDate.isBlank()) tempStartDate = todayStr
                                tempEndDate = tempStartDate
                            },
                            label = { Text("Single Date", fontSize = 12.sp, fontWeight = FontWeight.Bold) },
                            shape = OneUiTokens.PillShape,
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = Color.White
                            )
                        )

                        FilterChip(
                            selected = tempIsRangeMode,
                            onClick = {
                                tempIsRangeMode = true
                                if (tempStartDate.isBlank()) tempStartDate = todayStr
                                if (tempEndDate.isBlank()) tempEndDate = tempStartDate
                            },
                            label = { Text("Date Range (From - To)", fontSize = 12.sp, fontWeight = FontWeight.Bold) },
                            shape = OneUiTokens.PillShape,
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = Color.White
                            )
                        )
                    }

                    InteractiveCalendarPicker(
                        startDateStr = tempStartDate,
                        endDateStr = tempEndDate,
                        isRangeMode = tempIsRangeMode,
                        onDateClick = { clickedDate ->
                            if (!tempIsRangeMode) {
                                tempStartDate = clickedDate
                                tempEndDate = clickedDate
                            } else {
                                if (tempStartDate.isBlank() || (tempStartDate.isNotBlank() && tempEndDate.isNotBlank() && tempStartDate != tempEndDate)) {
                                    tempStartDate = clickedDate
                                    tempEndDate = clickedDate
                                } else {
                                    if (clickedDate < tempStartDate) {
                                        tempEndDate = tempStartDate
                                        tempStartDate = clickedDate
                                    } else {
                                        tempEndDate = clickedDate
                                    }
                                }
                            }
                        }
                    )

                    if (!tempIsRangeMode) {
                        OutlinedTextField(
                            value = tempStartDate,
                            onValueChange = {
                                tempStartDate = it
                                tempEndDate = it
                            },
                            label = { Text("Target Date (YYYY-MM-DD)") },
                            singleLine = true,
                            shape = OneUiTokens.PillShape,
                            textStyle = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.Bold),
                            modifier = Modifier.fillMaxWidth()
                        )
                    } else {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedTextField(
                                value = tempStartDate,
                                onValueChange = { tempStartDate = it },
                                label = { Text("From (Start Date)") },
                                placeholder = { Text("YYYY-MM-DD") },
                                singleLine = true,
                                shape = OneUiTokens.PillShape,
                                textStyle = TextStyle(fontSize = 12.5.sp, fontWeight = FontWeight.Bold),
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = tempEndDate,
                                onValueChange = { tempEndDate = it },
                                label = { Text("To (End Date)") },
                                placeholder = { Text("YYYY-MM-DD") },
                                singleLine = true,
                                shape = OneUiTokens.PillShape,
                                textStyle = TextStyle(fontSize = 12.5.sp, fontWeight = FontWeight.Bold),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        val yesterdayCal = java.util.Calendar.getInstance().apply { add(java.util.Calendar.DAY_OF_YEAR, -1) }
                        val yesterdayStr = sdf.format(yesterdayCal.time)

                        val sevenDaysCal = java.util.Calendar.getInstance().apply { add(java.util.Calendar.DAY_OF_YEAR, -6) }
                        val sevenDaysStr = sdf.format(sevenDaysCal.time)

                        Text("Quick:", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)

                        OutlinedButton(
                            onClick = {
                                tempIsRangeMode = false
                                tempStartDate = todayStr
                                tempEndDate = todayStr
                            },
                            shape = OneUiTokens.PillShape,
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                            modifier = Modifier.height(30.dp)
                        ) { Text("Today", fontSize = 11.sp, fontWeight = FontWeight.Bold) }

                        OutlinedButton(
                            onClick = {
                                tempIsRangeMode = false
                                tempStartDate = yesterdayStr
                                tempEndDate = yesterdayStr
                            },
                            shape = OneUiTokens.PillShape,
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                            modifier = Modifier.height(30.dp)
                        ) { Text("Yesterday", fontSize = 11.sp, fontWeight = FontWeight.Bold) }

                        OutlinedButton(
                            onClick = {
                                tempIsRangeMode = true
                                tempStartDate = sevenDaysStr
                                tempEndDate = todayStr
                            },
                            shape = OneUiTokens.PillShape,
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                            modifier = Modifier.height(30.dp)
                        ) { Text("Last 7 Days", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val start = tempStartDate.trim().ifBlank { todayStr }
                        val end = tempEndDate.trim().ifBlank { start }
                        val minDate = if (start <= end) start else end
                        val maxDate = if (start <= end) end else start

                        if (tempIsRangeMode && minDate != maxDate) {
                            selectedSpecificDate = "$minDate..$maxDate"
                            selectedFilter = "Date Range"
                        } else {
                            selectedSpecificDate = minDate
                            selectedFilter = "Specific Date"
                        }
                        showDatePickerDialog = false
                    },
                    shape = OneUiTokens.PillShape,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Text("Apply Date", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePickerDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun InteractiveCalendarPicker(
    startDateStr: String,
    endDateStr: String,
    isRangeMode: Boolean,
    onDateClick: (String) -> Unit
) {
    val sdf = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US) }
    val todaySdf = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US) }
    val todayStr = remember { todaySdf.format(Date()) }

    val effectiveStart = if (startDateStr.isNotBlank()) startDateStr else todayStr
    val effectiveEnd = if (endDateStr.isNotBlank()) endDateStr else effectiveStart
    val minDate = if (effectiveStart <= effectiveEnd) effectiveStart else effectiveEnd
    val maxDate = if (effectiveStart <= effectiveEnd) effectiveEnd else effectiveStart

    val initialCal = remember(effectiveStart) {
        java.util.Calendar.getInstance().apply {
            try {
                time = sdf.parse(effectiveStart) ?: Date()
            } catch (_: Exception) {
                time = Date()
            }
        }
    }

    var displayYear by remember { mutableIntStateOf(initialCal.get(java.util.Calendar.YEAR)) }
    var displayMonth by remember { mutableIntStateOf(initialCal.get(java.util.Calendar.MONTH)) }

    val monthName = remember(displayYear, displayMonth) {
        val monthSdf = SimpleDateFormat("MMMM yyyy", Locale.US)
        val tempCal = java.util.Calendar.getInstance().apply {
            set(java.util.Calendar.YEAR, displayYear)
            set(java.util.Calendar.MONTH, displayMonth)
            set(java.util.Calendar.DAY_OF_MONTH, 1)
        }
        monthSdf.format(tempCal.time)
    }

    data class CalendarDay(
        val dayNumber: Int,
        val dateString: String,
        val isCurrentMonth: Boolean,
        val isToday: Boolean,
        val isSelected: Boolean,
        val isInRange: Boolean
    )

    val gridDays = remember(displayYear, displayMonth, startDateStr, endDateStr, isRangeMode) {
        val daysList = mutableListOf<CalendarDay>()

        val cal = java.util.Calendar.getInstance().apply {
            set(java.util.Calendar.YEAR, displayYear)
            set(java.util.Calendar.MONTH, displayMonth)
            set(java.util.Calendar.DAY_OF_MONTH, 1)
        }

        val firstDayOfWeek = cal.get(java.util.Calendar.DAY_OF_WEEK)
        val daysInMonth = cal.getActualMaximum(java.util.Calendar.DAY_OF_MONTH)

        val prevCal = (cal.clone() as java.util.Calendar).apply {
            add(java.util.Calendar.MONTH, -1)
        }
        val daysInPrevMonth = prevCal.getActualMaximum(java.util.Calendar.DAY_OF_MONTH)
        val prevTrailingCount = firstDayOfWeek - 1

        fun checkDay(dStr: String): Pair<Boolean, Boolean> {
            val isSel = if (isRangeMode) {
                dStr == minDate || dStr == maxDate
            } else {
                dStr == effectiveStart
            }
            val inRange = isRangeMode && minDate != maxDate && dStr > minDate && dStr < maxDate
            return Pair(isSel, inRange)
        }

        for (i in (daysInPrevMonth - prevTrailingCount + 1)..daysInPrevMonth) {
            val dStr = String.format(Locale.US, "%04d-%02d-%02d", prevCal.get(java.util.Calendar.YEAR), prevCal.get(java.util.Calendar.MONTH) + 1, i)
            val (sel, inR) = checkDay(dStr)
            daysList.add(CalendarDay(i, dStr, isCurrentMonth = false, isToday = dStr == todayStr, isSelected = sel, isInRange = inR))
        }

        for (i in 1..daysInMonth) {
            val dStr = String.format(Locale.US, "%04d-%02d-%02d", displayYear, displayMonth + 1, i)
            val (sel, inR) = checkDay(dStr)
            daysList.add(CalendarDay(i, dStr, isCurrentMonth = true, isToday = dStr == todayStr, isSelected = sel, isInRange = inR))
        }

        val totalCellsNeeded = if (daysList.size <= 35) 35 else 42
        val nextCal = (cal.clone() as java.util.Calendar).apply {
            add(java.util.Calendar.MONTH, 1)
        }
        var nextDayNum = 1
        while (daysList.size < totalCellsNeeded) {
            val dStr = String.format(Locale.US, "%04d-%02d-%02d", nextCal.get(java.util.Calendar.YEAR), nextCal.get(java.util.Calendar.MONTH) + 1, nextDayNum)
            val (sel, inR) = checkDay(dStr)
            daysList.add(CalendarDay(nextDayNum, dStr, isCurrentMonth = false, isToday = dStr == todayStr, isSelected = sel, isInRange = inR))
            nextDayNum++
        }

        daysList
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Card(
            shape = OneUiTokens.FocusBlockShape,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Header Month / Year & Prev/Next Buttons
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = monthName,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = {
                                if (displayMonth == 0) {
                                    displayMonth = 11
                                    displayYear--
                                } else {
                                    displayMonth--
                                }
                            },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(
                                painter = painterResource("drawable/arrow_drop_up.xml"),
                                contentDescription = "Previous Month",
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        IconButton(
                            onClick = {
                                if (displayMonth == 11) {
                                    displayMonth = 0
                                    displayYear++
                                } else {
                                    displayMonth++
                                }
                            },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(
                                painter = painterResource("drawable/arrow_drop_down.xml"),
                                contentDescription = "Next Month",
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Days of Week Header Labels
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    listOf("Su", "Mo", "Tu", "We", "Th", "Fr", "Sa").forEach { dayLabel ->
                        Text(
                            text = dayLabel,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // 7-Column Grid
                val rows = gridDays.chunked(7)
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    rows.forEach { rowDays ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceAround
                        ) {
                            rowDays.forEach { cell ->
                                val bgColor = when {
                                    cell.isSelected -> MaterialTheme.colorScheme.primary
                                    cell.isInRange -> MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                                    else -> Color.Transparent
                                }
                                val textColor = when {
                                    cell.isSelected -> Color.White
                                    cell.isInRange -> MaterialTheme.colorScheme.primary
                                    !cell.isCurrentMonth -> MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                                    cell.isToday -> MaterialTheme.colorScheme.primary
                                    else -> MaterialTheme.colorScheme.onSurface
                                }

                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(40.dp)
                                        .clickable {
                                            onDateClick(cell.dateString)
                                        }
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(CircleShape)
                                            .background(bgColor)
                                            .border(
                                                width = if (cell.isToday && !cell.isSelected) 1.5.dp else 0.dp,
                                                color = if (cell.isToday && !cell.isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                                                shape = CircleShape
                                            )
                                    ) {
                                        Text(
                                            text = "${cell.dayNumber}",
                                            fontSize = 12.5.sp,
                                            fontWeight = if (cell.isSelected || cell.isToday || cell.isInRange) FontWeight.Bold else FontWeight.Medium,
                                            color = textColor,
                                            maxLines = 1,
                                            softWrap = false
                                        )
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

object DesktopReportExporter {

    private fun formatItemsSummaryMultiLine(itemsSummary: String): String {
        if (itemsSummary.isBlank()) return ""
        return itemsSummary.split(Regex(""",\s*|;\s*"""))
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .joinToString("\n")
    }

    private fun extractDateKey(timestamp: String): String {
        if (timestamp.isBlank()) return "Unknown Date"
        val dateRegex = Regex("""\b(\d{4}-\d{2}-\d{2})\b""")
        val match = dateRegex.find(timestamp)
        if (match != null) return match.groupValues[1]

        val slashRegex = Regex("""\b(\d{1,2}/\d{1,2}/\d{4})\b""")
        val matchSlash = slashRegex.find(timestamp)
        if (matchSlash != null) return matchSlash.groupValues[1]

        return if (timestamp.length >= 10) timestamp.substring(0, 10) else "Unknown Date"
    }

    private fun extractMonthKey(timestamp: String): String {
        val dateKey = extractDateKey(timestamp)
        if (dateKey.length >= 7 && dateKey.contains("-")) {
            return dateKey.substring(0, 7)
        }
        return "Unknown Month"
    }

    fun exportToExcel(
        products: List<Product>,
        rawMaterials: List<RawMaterialItem>,
        orders: List<OrderHistoryItem>,
        exportType: String,
        dateRangeStr: String,
        onSuccess: (java.io.File) -> Unit,
        onError: (String) -> Unit
    ) {
        val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        val defaultName = when (exportType) {
            "PRODUCTS" -> "InfusionCafe_Menu_Products_$timestamp.xlsx"
            "INVENTORY" -> "InfusionCafe_Inventory_$timestamp.xlsx"
            "SALES" -> "InfusionCafe_Sales_Report_$timestamp.xlsx"
            else -> "InfusionCafe_Full_Report_$timestamp.xlsx"
        }

        try {
            promptSaveFileWindows(defaultName, ".xlsx") { saveFile ->
                val workbook = org.apache.poi.xssf.usermodel.XSSFWorkbook()

                val headerFont = workbook.createFont().apply {
                    bold = true
                    color = org.apache.poi.ss.usermodel.IndexedColors.WHITE.index
                    fontHeightInPoints = 11.toShort()
                }
                val headerStyle = workbook.createCellStyle().apply {
                    setFont(headerFont)
                    fillForegroundColor = org.apache.poi.ss.usermodel.IndexedColors.SEA_GREEN.index
                    fillPattern = org.apache.poi.ss.usermodel.FillPatternType.SOLID_FOREGROUND
                    alignment = org.apache.poi.ss.usermodel.HorizontalAlignment.CENTER
                }

                val wrapTextStyle = workbook.createCellStyle().apply {
                    wrapText = true
                    alignment = org.apache.poi.ss.usermodel.HorizontalAlignment.LEFT
                    verticalAlignment = org.apache.poi.ss.usermodel.VerticalAlignment.TOP
                }

                val subtotalFont = workbook.createFont().apply {
                    bold = true
                    color = org.apache.poi.ss.usermodel.IndexedColors.DARK_BLUE.index
                }
                val subtotalStyle = workbook.createCellStyle().apply {
                    setFont(subtotalFont)
                    fillForegroundColor = org.apache.poi.ss.usermodel.IndexedColors.LIGHT_TURQUOISE.index
                    fillPattern = org.apache.poi.ss.usermodel.FillPatternType.SOLID_FOREGROUND
                }

                val monthlyTotalFont = workbook.createFont().apply {
                    bold = true
                    color = org.apache.poi.ss.usermodel.IndexedColors.WHITE.index
                }
                val monthlyTotalStyle = workbook.createCellStyle().apply {
                    setFont(monthlyTotalFont)
                    fillForegroundColor = org.apache.poi.ss.usermodel.IndexedColors.TEAL.index
                    fillPattern = org.apache.poi.ss.usermodel.FillPatternType.SOLID_FOREGROUND
                }

                if (exportType == "PRODUCTS" || exportType == "ALL") {
                    val sheet = workbook.createSheet("Menu Products")
                    val headers = listOf("ID", "Product Name", "Hot Price (PHP)", "Iced Price (PHP)", "Category")
                    val headerRow = sheet.createRow(0)
                    headers.forEachIndexed { idx, title ->
                        val cell = headerRow.createCell(idx)
                        cell.setCellValue(title)
                        cell.cellStyle = headerStyle
                    }
                    products.forEachIndexed { rowIdx, p ->
                        val row = sheet.createRow(rowIdx + 1)
                        row.createCell(0).setCellValue(p.id.toDouble())
                        row.createCell(1).setCellValue(p.name)
                        row.createCell(2).setCellValue(p.hotPrice)
                        row.createCell(3).setCellValue(p.icedPrice)
                        row.createCell(4).setCellValue(p.category)
                    }
                    for (i in headers.indices) sheet.autoSizeColumn(i)
                }

                if (exportType == "INVENTORY" || exportType == "ALL") {
                    val sheet = workbook.createSheet("Inventory Materials")
                    val headers = listOf("ID", "SKU", "Material Name", "Category", "Stock Quantity", "Unit", "Unit Cost (PHP)", "Min Alert")
                    val headerRow = sheet.createRow(0)
                    headers.forEachIndexed { idx, title ->
                        val cell = headerRow.createCell(idx)
                        cell.setCellValue(title)
                        cell.cellStyle = headerStyle
                    }
                    rawMaterials.forEachIndexed { rowIdx, m ->
                        val row = sheet.createRow(rowIdx + 1)
                        row.createCell(0).setCellValue(m.id.toDouble())
                        row.createCell(1).setCellValue(m.sku)
                        row.createCell(2).setCellValue(m.name)
                        row.createCell(3).setCellValue(m.category)
                        row.createCell(4).setCellValue(m.stockQty)
                        row.createCell(5).setCellValue(m.unit)
                        row.createCell(6).setCellValue(m.costPrice)
                        row.createCell(7).setCellValue(m.minStockAlert.toDouble())
                    }
                    for (i in headers.indices) sheet.autoSizeColumn(i)
                }

                if (exportType == "SALES" || exportType == "ALL") {
                    val validOrders = orders.filter { !it.isVoided }

                    // Summary Sheet for Monthly Totals & Daily Subtotals
                    val sumSheet = workbook.createSheet("Sales Summaries")

                    val mHeaderRow = sumSheet.createRow(0)
                    val mHeaders = listOf("Month", "Total Completed Orders", "Monthly Total Revenue (PHP)")
                    mHeaders.forEachIndexed { idx, title ->
                        val cell = mHeaderRow.createCell(idx)
                        cell.setCellValue(title)
                        cell.cellStyle = headerStyle
                    }

                    val monthlyMap = validOrders.groupBy { extractMonthKey(it.timestamp) }
                        .toSortedMap(compareByDescending { it })

                    var sumRowIdx = 1
                    monthlyMap.forEach { (monthKey, monthOrders) ->
                        val row = sumSheet.createRow(sumRowIdx++)
                        row.createCell(0).setCellValue(monthKey)
                        row.createCell(1).setCellValue(monthOrders.size.toDouble())
                        row.createCell(2).setCellValue(monthOrders.sumOf { it.total })
                    }

                    sumRowIdx += 2
                    val dHeaderRow = sumSheet.createRow(sumRowIdx++)
                    val dHeaders = listOf("Date", "Total Completed Orders", "Daily Subtotal Revenue (PHP)")
                    dHeaders.forEachIndexed { idx, title ->
                        val cell = dHeaderRow.createCell(idx)
                        cell.setCellValue(title)
                        cell.cellStyle = headerStyle
                    }

                    val dailyMap = validOrders.groupBy { extractDateKey(it.timestamp) }
                        .toSortedMap(compareByDescending { it })

                    dailyMap.forEach { (dateKey, dayOrders) ->
                        val row = sumSheet.createRow(sumRowIdx++)
                        row.createCell(0).setCellValue(dateKey)
                        row.createCell(1).setCellValue(dayOrders.size.toDouble())
                        row.createCell(2).setCellValue(dayOrders.sumOf { it.total })
                    }

                    for (i in 0..2) sumSheet.autoSizeColumn(i)

                    // Order History Sheet
                    val sheet = workbook.createSheet("Sales & Order History")
                    val headers = listOf("Order ID", "Timestamp", "Customer Name", "Items Summary", "Total Amount (PHP)", "Payment Method", "Cashier", "Status")
                    val headerRow = sheet.createRow(0)
                    headers.forEachIndexed { idx, title ->
                        val cell = headerRow.createCell(idx)
                        cell.setCellValue(title)
                        cell.cellStyle = headerStyle
                    }

                    var currRowIdx = 1

                    val ordersByMonth = orders.groupBy { extractMonthKey(it.timestamp) }
                        .toSortedMap(compareByDescending { it })

                    ordersByMonth.forEach { (monthKey, mOrders) ->
                        val validMOrders = mOrders.filter { !it.isVoided }
                        val monthTotalVal = validMOrders.sumOf { it.total }

                        val ordersByDay = mOrders.groupBy { extractDateKey(it.timestamp) }
                            .toSortedMap(compareByDescending { it })

                        ordersByDay.forEach { (dateKey, dOrders) ->
                            val validDOrders = dOrders.filter { !it.isVoided }
                            val daySubtotalVal = validDOrders.sumOf { it.total }

                            dOrders.forEach { o ->
                                val row = sheet.createRow(currRowIdx++)
                                val status = if (o.isVoided) "Voided" else "Completed"
                                val payment = if (o.paymentMethod.isBlank()) "Cash" else o.paymentMethod
                                row.createCell(0).setCellValue(o.id.toDouble())
                                row.createCell(1).setCellValue(o.timestamp)
                                row.createCell(2).setCellValue(o.customerName)

                                val itemsCell = row.createCell(3)
                                itemsCell.setCellValue(formatItemsSummaryMultiLine(o.itemsSummary))
                                itemsCell.cellStyle = wrapTextStyle

                                row.createCell(4).setCellValue(o.total)
                                row.createCell(5).setCellValue(payment)
                                row.createCell(6).setCellValue(o.cashierName)
                                row.createCell(7).setCellValue(status)
                            }

                            // Daily Subtotal Row
                            val daySubRow = sheet.createRow(currRowIdx++)
                            val daySubCell = daySubRow.createCell(0)
                            daySubCell.setCellValue("📅 DAILY SUBTOTAL ($dateKey): ${validDOrders.size} Orders | Total: ₱${String.format(Locale.US, "%.2f", daySubtotalVal)}")
                            daySubCell.cellStyle = subtotalStyle
                            val daySubAmountCell = daySubRow.createCell(4)
                            daySubAmountCell.setCellValue(daySubtotalVal)
                            daySubAmountCell.cellStyle = subtotalStyle
                        }

                        // Monthly Total Row
                        val monthTotRow = sheet.createRow(currRowIdx++)
                        val monthTotCell = monthTotRow.createCell(0)
                        monthTotCell.setCellValue("📊 MONTHLY TOTAL ($monthKey): ${validMOrders.size} Orders | Revenue: ₱${String.format(Locale.US, "%.2f", monthTotalVal)}")
                        monthTotCell.cellStyle = monthlyTotalStyle
                        val monthTotAmountCell = monthTotRow.createCell(4)
                        monthTotAmountCell.setCellValue(monthTotalVal)
                        monthTotAmountCell.cellStyle = monthlyTotalStyle
                    }

                    for (i in headers.indices) {
                        if (i == 3) {
                            sheet.setColumnWidth(3, 11000)
                        } else {
                            sheet.autoSizeColumn(i)
                        }
                    }
                }

                java.io.FileOutputStream(saveFile).use { out ->
                    workbook.write(out)
                }
                workbook.close()
                onSuccess(saveFile)
            }
        } catch (e: Exception) {
            onError(e.localizedMessage ?: "Failed to export Excel file.")
        }
    }

    fun exportToPdf(
        products: List<Product>,
        rawMaterials: List<RawMaterialItem>,
        orders: List<OrderHistoryItem>,
        exportType: String,
        dateRangeStr: String,
        onSuccess: (java.io.File) -> Unit,
        onError: (String) -> Unit
    ) {
        val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        val defaultName = when (exportType) {
            "PRODUCTS" -> "InfusionCafe_Menu_Products_$timestamp.pdf"
            "INVENTORY" -> "InfusionCafe_Inventory_$timestamp.pdf"
            "SALES" -> "InfusionCafe_Sales_Report_$timestamp.pdf"
            else -> "InfusionCafe_Full_Report_$timestamp.pdf"
        }

        try {
            promptSaveFileWindows(defaultName, ".pdf") { saveFile ->
                val document = com.lowagie.text.Document(com.lowagie.text.PageSize.A4, 36f, 36f, 36f, 36f)
                com.lowagie.text.pdf.PdfWriter.getInstance(document, java.io.FileOutputStream(saveFile))
                document.open()

                val primaryColor = java.awt.Color(0, 137, 123)
                val darkColor = java.awt.Color(31, 41, 55)
                val lightTeal = java.awt.Color(224, 242, 241)
                val subtotalBg = java.awt.Color(230, 245, 240)
                val monthTotalBg = java.awt.Color(0, 137, 123)

                val titleFont = com.lowagie.text.FontFactory.getFont(com.lowagie.text.FontFactory.HELVETICA_BOLD, 18f, primaryColor)
                val subFont = com.lowagie.text.FontFactory.getFont(com.lowagie.text.FontFactory.HELVETICA, 10f, java.awt.Color.GRAY)
                val sectionFont = com.lowagie.text.FontFactory.getFont(com.lowagie.text.FontFactory.HELVETICA_BOLD, 13f, primaryColor)
                val headerFont = com.lowagie.text.FontFactory.getFont(com.lowagie.text.FontFactory.HELVETICA_BOLD, 9f, java.awt.Color.WHITE)
                val cellFont = com.lowagie.text.FontFactory.getFont(com.lowagie.text.FontFactory.HELVETICA, 8.5f, darkColor)
                val boldCellFont = com.lowagie.text.FontFactory.getFont(com.lowagie.text.FontFactory.HELVETICA_BOLD, 9f, darkColor)
                val whiteBoldFont = com.lowagie.text.FontFactory.getFont(com.lowagie.text.FontFactory.HELVETICA_BOLD, 9f, java.awt.Color.WHITE)

                val titlePara = com.lowagie.text.Paragraph("INFUSION CAFÉ POS REPORT", titleFont).apply {
                    setAlignment(com.lowagie.text.Element.ALIGN_CENTER)
                }
                document.add(titlePara)

                val subTitlePara = com.lowagie.text.Paragraph("Generated on ${SimpleDateFormat("MMMM dd, yyyy - hh:mm a", Locale.US).format(Date())} | Filter: $dateRangeStr\n\n", subFont).apply {
                    setAlignment(com.lowagie.text.Element.ALIGN_CENTER)
                }
                document.add(subTitlePara)

                if (exportType == "SALES" || exportType == "ALL") {
                    val validOrders = orders.filter { !it.isVoided }
                    val totalSales = validOrders.sumOf { it.total }

                    val summaryTable = com.lowagie.text.pdf.PdfPTable(1).apply {
                        widthPercentage = 100f
                        setSpacingAfter(10f)
                    }
                    val summaryCell = com.lowagie.text.pdf.PdfPCell(
                        com.lowagie.text.Phrase("OVERALL SALES SUMMARY: ${orders.size} Total Orders | Total Revenue: ₱${String.format(Locale.US, "%.2f", totalSales)} | Completed: ${validOrders.size} | Voided: ${orders.count { it.isVoided }}", boldCellFont)
                    ).apply {
                        setBackgroundColor(lightTeal)
                        setBorderColor(java.awt.Color(128, 203, 196))
                        setPadding(8f)
                    }
                    summaryTable.addCell(summaryCell)
                    document.add(summaryTable)

                    val monthlyMap = validOrders.groupBy { extractMonthKey(it.timestamp) }
                        .toSortedMap(compareByDescending { it })

                    if (monthlyMap.isNotEmpty()) {
                        document.add(com.lowagie.text.Paragraph("Monthly Revenue Summary", sectionFont).apply { setSpacingAfter(6f) })
                        val monthTable = com.lowagie.text.pdf.PdfPTable(floatArrayOf(3f, 2f, 3f)).apply {
                            widthPercentage = 100f
                            setSpacingAfter(12f)
                        }
                        listOf("Month", "Completed Orders", "Monthly Total Revenue").forEach { h ->
                            monthTable.addCell(com.lowagie.text.pdf.PdfPCell(com.lowagie.text.Phrase(h, headerFont)).apply {
                                setBackgroundColor(primaryColor)
                                setPadding(5f)
                            })
                        }
                        monthlyMap.forEach { (mKey, mOrders) ->
                            monthTable.addCell(com.lowagie.text.pdf.PdfPCell(com.lowagie.text.Phrase(mKey, cellFont)).apply { setPadding(4f) })
                            monthTable.addCell(com.lowagie.text.pdf.PdfPCell(com.lowagie.text.Phrase("${mOrders.size} orders", cellFont)).apply { setPadding(4f) })
                            monthTable.addCell(com.lowagie.text.pdf.PdfPCell(com.lowagie.text.Phrase("₱${String.format(Locale.US, "%.2f", mOrders.sumOf { it.total })}", boldCellFont)).apply { setPadding(4f) })
                        }
                        document.add(monthTable)
                    }

                    val dailyMap = validOrders.groupBy { extractDateKey(it.timestamp) }
                        .toSortedMap(compareByDescending { it })

                    if (dailyMap.isNotEmpty()) {
                        document.add(com.lowagie.text.Paragraph("Daily Subtotals Summary", sectionFont).apply { setSpacingAfter(6f) })
                        val dayTable = com.lowagie.text.pdf.PdfPTable(floatArrayOf(3f, 2f, 3f)).apply {
                            widthPercentage = 100f
                            setSpacingAfter(15f)
                        }
                        listOf("Date", "Completed Orders", "Daily Subtotal Revenue").forEach { h ->
                            dayTable.addCell(com.lowagie.text.pdf.PdfPCell(com.lowagie.text.Phrase(h, headerFont)).apply {
                                setBackgroundColor(primaryColor)
                                setPadding(5f)
                            })
                        }
                        dailyMap.forEach { (dKey, dOrders) ->
                            dayTable.addCell(com.lowagie.text.pdf.PdfPCell(com.lowagie.text.Phrase(dKey, cellFont)).apply { setPadding(4f) })
                            dayTable.addCell(com.lowagie.text.pdf.PdfPCell(com.lowagie.text.Phrase("${dOrders.size} orders", cellFont)).apply { setPadding(4f) })
                            dayTable.addCell(com.lowagie.text.pdf.PdfPCell(com.lowagie.text.Phrase("₱${String.format(Locale.US, "%.2f", dOrders.sumOf { it.total })}", boldCellFont)).apply { setPadding(4f) })
                        }
                        document.add(dayTable)
                    }
                }

                if (exportType == "PRODUCTS" || exportType == "ALL") {
                    document.add(com.lowagie.text.Paragraph("Menu Products & Prices", sectionFont).apply { setSpacingAfter(8f) })
                    val prodTable = com.lowagie.text.pdf.PdfPTable(floatArrayOf(1f, 3f, 2f, 2f, 2f)).apply {
                        widthPercentage = 100f
                        setSpacingAfter(15f)
                    }
                    listOf("ID", "Product Name", "Hot Price", "Iced Price", "Category").forEach { h ->
                        prodTable.addCell(com.lowagie.text.pdf.PdfPCell(com.lowagie.text.Phrase(h, headerFont)).apply {
                            setBackgroundColor(primaryColor)
                            setPadding(6f)
                        })
                    }
                    products.forEach { p ->
                        prodTable.addCell(com.lowagie.text.pdf.PdfPCell(com.lowagie.text.Phrase(p.id.toString(), cellFont)).apply { setPadding(5f) })
                        prodTable.addCell(com.lowagie.text.pdf.PdfPCell(com.lowagie.text.Phrase(p.name, cellFont)).apply { setPadding(5f) })
                        prodTable.addCell(com.lowagie.text.pdf.PdfPCell(com.lowagie.text.Phrase("₱${String.format(Locale.US, "%.2f", p.hotPrice)}", cellFont)).apply { setPadding(5f) })
                        prodTable.addCell(com.lowagie.text.pdf.PdfPCell(com.lowagie.text.Phrase("₱${String.format(Locale.US, "%.2f", p.icedPrice)}", cellFont)).apply { setPadding(5f) })
                        prodTable.addCell(com.lowagie.text.pdf.PdfPCell(com.lowagie.text.Phrase(p.category, cellFont)).apply { setPadding(5f) })
                    }
                    document.add(prodTable)
                }

                if (exportType == "INVENTORY" || exportType == "ALL") {
                    document.add(com.lowagie.text.Paragraph("Inventory Materials", sectionFont).apply { setSpacingAfter(8f) })
                    val invTable = com.lowagie.text.pdf.PdfPTable(floatArrayOf(1f, 2f, 3f, 2f, 2f, 1.5f, 2f)).apply {
                        widthPercentage = 100f
                        setSpacingAfter(15f)
                    }
                    listOf("ID", "SKU", "Material Name", "Category", "Stock Qty", "Unit", "Unit Cost").forEach { h ->
                        invTable.addCell(com.lowagie.text.pdf.PdfPCell(com.lowagie.text.Phrase(h, headerFont)).apply {
                            setBackgroundColor(primaryColor)
                            setPadding(6f)
                        })
                    }
                    rawMaterials.forEach { m ->
                        invTable.addCell(com.lowagie.text.pdf.PdfPCell(com.lowagie.text.Phrase(m.id.toString(), cellFont)).apply { setPadding(5f) })
                        invTable.addCell(com.lowagie.text.pdf.PdfPCell(com.lowagie.text.Phrase(m.sku, cellFont)).apply { setPadding(5f) })
                        invTable.addCell(com.lowagie.text.pdf.PdfPCell(com.lowagie.text.Phrase(m.name, cellFont)).apply { setPadding(5f) })
                        invTable.addCell(com.lowagie.text.pdf.PdfPCell(com.lowagie.text.Phrase(m.category, cellFont)).apply { setPadding(5f) })
                        invTable.addCell(com.lowagie.text.pdf.PdfPCell(com.lowagie.text.Phrase(String.format(Locale.US, "%.2f", m.stockQty), cellFont)).apply { setPadding(5f) })
                        invTable.addCell(com.lowagie.text.pdf.PdfPCell(com.lowagie.text.Phrase(m.unit, cellFont)).apply { setPadding(5f) })
                        invTable.addCell(com.lowagie.text.pdf.PdfPCell(com.lowagie.text.Phrase("₱${String.format(Locale.US, "%.2f", m.costPrice)}", cellFont)).apply { setPadding(5f) })
                    }
                    document.add(invTable)
                }

                if (exportType == "SALES" || exportType == "ALL") {
                    document.add(com.lowagie.text.Paragraph("Detailed Sales & Order Transactions", sectionFont).apply { setSpacingAfter(8f) })
                    val salesTable = com.lowagie.text.pdf.PdfPTable(floatArrayOf(1f, 2.2f, 2f, 4f, 1.8f, 1.3f, 1.5f)).apply {
                        widthPercentage = 100f
                        setSpacingAfter(15f)
                    }
                    listOf("ID", "Timestamp", "Customer", "Items Summary", "Total", "Payment", "Status").forEach { h ->
                        salesTable.addCell(com.lowagie.text.pdf.PdfPCell(com.lowagie.text.Phrase(h, headerFont)).apply {
                            setBackgroundColor(primaryColor)
                            setPadding(6f)
                        })
                    }

                    val ordersByMonth = orders.groupBy { extractMonthKey(it.timestamp) }
                        .toSortedMap(compareByDescending { it })

                    ordersByMonth.forEach { (monthKey, mOrders) ->
                        val validMOrders = mOrders.filter { !it.isVoided }
                        val monthTotalVal = validMOrders.sumOf { it.total }

                        val ordersByDay = mOrders.groupBy { extractDateKey(it.timestamp) }
                            .toSortedMap(compareByDescending { it })

                        ordersByDay.forEach { (dateKey, dOrders) ->
                            val validDOrders = dOrders.filter { !it.isVoided }
                            val daySubtotalVal = validDOrders.sumOf { it.total }

                            dOrders.forEach { o ->
                                val status = if (o.isVoided) "Voided" else "Completed"
                                val payment = if (o.paymentMethod.isBlank()) "Cash" else o.paymentMethod
                                val multiLineItems = formatItemsSummaryMultiLine(o.itemsSummary)

                                salesTable.addCell(com.lowagie.text.pdf.PdfPCell(com.lowagie.text.Phrase(o.id.toString(), cellFont)).apply { setPadding(5f) })
                                salesTable.addCell(com.lowagie.text.pdf.PdfPCell(com.lowagie.text.Phrase(o.timestamp, cellFont)).apply { setPadding(5f) })
                                salesTable.addCell(com.lowagie.text.pdf.PdfPCell(com.lowagie.text.Phrase(o.customerName, cellFont)).apply { setPadding(5f) })
                                salesTable.addCell(com.lowagie.text.pdf.PdfPCell(com.lowagie.text.Phrase(multiLineItems, cellFont)).apply { setPadding(5f) })
                                salesTable.addCell(com.lowagie.text.pdf.PdfPCell(com.lowagie.text.Phrase("₱${String.format(Locale.US, "%.2f", o.total)}", cellFont)).apply { setPadding(5f) })
                                salesTable.addCell(com.lowagie.text.pdf.PdfPCell(com.lowagie.text.Phrase(payment, cellFont)).apply { setPadding(5f) })
                                salesTable.addCell(com.lowagie.text.pdf.PdfPCell(com.lowagie.text.Phrase(status, cellFont)).apply { setPadding(5f) })
                            }

                            val daySubCell = com.lowagie.text.pdf.PdfPCell(
                                com.lowagie.text.Phrase("📅 DAILY SUBTOTAL ($dateKey): ${validDOrders.size} Completed Orders | Total: ₱${String.format(Locale.US, "%.2f", daySubtotalVal)}", boldCellFont)
                            ).apply {
                                colspan = 7
                                setBackgroundColor(subtotalBg)
                                setPadding(6f)
                            }
                            salesTable.addCell(daySubCell)
                        }

                        val monthTotCell = com.lowagie.text.pdf.PdfPCell(
                            com.lowagie.text.Phrase("📊 MONTHLY TOTAL ($monthKey): ${validMOrders.size} Completed Orders | Revenue: ₱${String.format(Locale.US, "%.2f", monthTotalVal)}", whiteBoldFont)
                        ).apply {
                            colspan = 7
                            setBackgroundColor(monthTotalBg)
                            setPadding(7f)
                        }
                        salesTable.addCell(monthTotCell)
                    }

                    document.add(salesTable)
                }

                document.close()
                onSuccess(saveFile)
            }
        } catch (e: Exception) {
            onError(e.localizedMessage ?: "Failed to export PDF report.")
        }
    }

    private fun promptSaveFileWindows(defaultName: String, extension: String, onSelected: (java.io.File) -> Unit) {
        try {
            val dialog = java.awt.FileDialog(null as java.awt.Frame?, "Save Export Report File", java.awt.FileDialog.SAVE)
            dialog.file = defaultName
            dialog.isVisible = true
            val dir = dialog.directory
            val fileStr = dialog.file
            if (dir != null && fileStr != null) {
                var chosen = java.io.File(dir, fileStr)
                if (!chosen.name.endsWith(extension, ignoreCase = true) && !chosen.name.contains(".")) {
                    chosen = java.io.File(dir, "$fileStr$extension")
                }
                onSelected(chosen)
            }
        } catch (_: Exception) {
            val userHome = System.getProperty("user.home") ?: "C:/Users"
            val fallback = java.io.File(java.io.File(userHome, "Downloads"), defaultName)
            fallback.parentFile?.mkdirs()
            onSelected(fallback)
        }
    }

    fun promptSelectFolderWindows(currentFolder: String, onSelected: (String) -> Unit) {
        try {
            val chooser = javax.swing.JFileChooser().apply {
                dialogTitle = "Select Backup Target Folder"
                fileSelectionMode = javax.swing.JFileChooser.DIRECTORIES_ONLY
                isAcceptAllFileFilterUsed = false
                if (currentFolder.isNotBlank()) {
                    val currentFile = java.io.File(currentFolder)
                    if (currentFile.exists()) {
                        currentDirectory = currentFile
                    }
                }
            }
            val result = chooser.showOpenDialog(null)
            if (result == javax.swing.JFileChooser.APPROVE_OPTION) {
                val selectedFile = chooser.selectedFile
                if (selectedFile != null) {
                    onSelected(selectedFile.absolutePath)
                }
            }
        } catch (_: Exception) {
        }
    }
}

@Composable
fun SharedSettingsView(
    selectedAccent: PosAccentOption,
    onAccentChange: (PosAccentOption) -> Unit,
    selectedMode: PosModeOption,
    onModeChange: (PosModeOption) -> Unit,
    customAccentHex: String = "2F855A",
    onCustomAccentHexChange: (String) -> Unit = {},
    enablePastelTileAccents: Boolean = true,
    onPastelTileAccentsChange: (Boolean) -> Unit = {},
    uiScale: Float,
    onUiScaleChange: (Float) -> Unit,
    usersList: List<User>,
    onAddUser: (User, String) -> Unit,
    onUpdateUser: (User) -> Unit = {},
    onDeleteUser: (Int) -> Unit,
    products: List<Product>,
    rawMaterials: List<RawMaterialItem> = emptyList(),
    onAddProduct: (String, String, Double, Double) -> Unit,
    onUpdateProduct: (Int, String, String, Double, Double) -> Unit = { _, _, _, _, _ -> },
    onDeleteProduct: (Int) -> Unit,
    categories: List<CategoryItem>,
    onAddCategory: (String) -> Unit,
    onUpdateCategory: (Int, String) -> Unit = { _, _ -> },
    onDeleteCategory: (Int) -> Unit,
    onMoveCategory: (Int, Int) -> Unit = { _, _ -> },
    deletedProducts: List<Product> = emptyList(),
    deletedCategories: List<CategoryItem> = emptyList(),
    deletedMaterials: List<RawMaterialItem> = emptyList(),
    deletedOrders: List<OrderHistoryItem> = emptyList(),
    onRestoreProduct: (Product) -> Unit = {},
    onPurgeProduct: (Product) -> Unit = {},
    onRestoreCategory: (CategoryItem) -> Unit = {},
    onPurgeCategory: (CategoryItem) -> Unit = {},
    onRestoreMaterial: (RawMaterialItem) -> Unit = {},
    onPurgeMaterial: (RawMaterialItem) -> Unit = {},
    onRestoreOrder: (OrderHistoryItem) -> Unit = {},
    onPurgeOrder: (OrderHistoryItem) -> Unit = {},
    onEmptyRecycleBin: () -> Unit = {},
    @Suppress("UNUSED_PARAMETER") orderHistoryList: List<OrderHistoryItem> = emptyList(),
    @Suppress("UNUSED_PARAMETER") pendingOrders: List<PendingOrder> = emptyList(),
    cloudSyncEnabled: Boolean = true,
    @Suppress("UNUSED_PARAMETER") isRealtimeConnected: Boolean = false,
    @Suppress("UNUSED_PARAMETER") realtimeStatusError: String? = null,
    onCloudSyncEnabledChange: (Boolean) -> Unit = {},
    storeIdInput: String = "STORE_MAIN_01",
    onStoreIdChange: (String) -> Unit = {},
    terminalIdInput: String = "TERMINAL_POS_01",
    onTerminalIdChange: (String) -> Unit = {},
    serverBaseUrlInput: String = "https://qmjmwvbzmzfhrobqptgd.supabase.co",
    onServerBaseUrlChange: (String) -> Unit = {},
    apiKeyInput: String = "sb_publishable_-fORzPnl0BSv2pqD_GKTKQ_y89zgtQa",
    onApiKeyChange: (String) -> Unit = {},
    syncFrequencyInput: String = "15 Minutes",
    onSyncFrequencyChange: (String) -> Unit = {},
    onSyncNowClick: () -> Unit = {},
    onShowNotification: (String) -> Unit
) {
    var settingsSubScreen by remember { mutableStateOf("MAIN") }

    var showAddUserDialog by remember { mutableStateOf(false) }
    var editingUser by remember { mutableStateOf<User?>(null) }
    var pendingDeleteUser by remember { mutableStateOf<User?>(null) }
    var showAddProductDialog by remember { mutableStateOf(false) }
    var showAddCategoryDialog by remember { mutableStateOf(false) }
    var editingCategory by remember { mutableStateOf<CategoryItem?>(null) }
    var pendingDeleteCategory by remember { mutableStateOf<CategoryItem?>(null) }
    var editingProduct by remember { mutableStateOf<Product?>(null) }
    var pendingDeleteProduct by remember { mutableStateOf<Product?>(null) }

    // Hardware & Connections State
    var printerConnectionType by remember { mutableStateOf("WIFI") }
    var wifiConfigMode by remember { mutableStateOf("SCAN") }
    var printerIpInput by remember { mutableStateOf("192.168.1.100") }
    var printerPortInput by remember { mutableStateOf("9100") }
    var paperWidthInput by remember { mutableStateOf("80mm Standard") }
    var printerAutoFallback by remember { mutableStateOf(false) }

    // Receipt Customization State
    var receiptStoreName by remember { mutableStateOf("Infusion Café") }
    var receiptStoreAddress by remember { mutableStateOf("") }
    var receiptFooterNote by remember { mutableStateOf("Thank you for your visit!\nPlease come again.") }
    var receiptQrEnabled by remember { mutableStateOf(true) }
    var receiptQrData by remember { mutableStateOf("https://www.facebook.com/share/1Cb89qP1vg/?mibextid=wwXIfr") }

    // Sound & Vibrations State
    var soundEffectsEnabled by remember { mutableStateOf(true) }
    var selectedSoundChoice by remember { mutableStateOf("Cash Register Chime") }
    var hapticFeedbackEnabled by remember { mutableStateOf(true) }

    // Reports & Export State
    var exportDateRangeOption by remember { mutableStateOf("All Time") }
    var exportStartDate by remember { mutableStateOf("") }
    var exportEndDate by remember { mutableStateOf("") }
    var isSpecificExportExpanded by remember { mutableStateOf(false) }

    // Automatic Backup State
    var autoBackupEnabled by remember { mutableStateOf(true) }
    var autoBackupFrequency by remember { mutableStateOf("Daily") }
    var autoBackupFolderName by remember { mutableStateOf("backup") }
    var autoBackupLastStatus by remember { mutableStateOf("Never Executed") }
    var backupDayOfWeek by remember { mutableStateOf("Monday") }
    var backupDayOfMonth by remember { mutableStateOf("1st") }
    var backupTimeHour by remember { mutableStateOf("04") }
    var backupTimeMinute by remember { mutableStateOf("10") }
    var showTimePickerDialog by remember { mutableStateOf(false) }

    var productSearchQuery by remember { mutableStateOf("") }
    var selectedCategoryFilter by remember { mutableStateOf("All") }

    // Category Drag and Drop State
    var draggedCategoryId by remember { mutableStateOf<Int?>(null) }
    var totalDragYDp by remember { mutableFloatStateOf(0f) }
    var categoryContainerHeightPx by remember { mutableFloatStateOf(0f) }
    var categoryContainerTopInWindowPx by remember { mutableFloatStateOf(0f) }
    var categoryPointerYInWindow by remember { mutableFloatStateOf(-1f) }
    var startPointerYInWindow by remember { mutableFloatStateOf(0f) }
    var cardSlotHeightDp by remember { mutableFloatStateOf(68f) }
    val categoryScrollState = rememberScrollState()
    val categoryHandleCoordsMap = remember { mutableMapOf<Int, LayoutCoordinates>() }

    Crossfade(
        targetState = settingsSubScreen,
        animationSpec = tween(durationMillis = 150),
        modifier = Modifier.fillMaxSize()
    ) { targetSubScreen ->
        when (targetSubScreen) {
            "PRODUCT_HUB" -> {
                val productHubScrollState = rememberScrollState()
                val productHubScope = rememberCoroutineScope()
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(productHubScrollState)
                        .touchAndMouseScrollable(productHubScrollState, coroutineScope = productHubScope)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Header Bar (Back IconButton, Title)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = { settingsSubScreen = "MAIN" },
                            modifier = Modifier.size(38.dp)
                        ) {
                            Icon(
                                painter = painterResource("drawable/arrow_back_new.xml"),
                                contentDescription = "Back",
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Product Management",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    // Card 1: Category Management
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
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Box(
                                    modifier = Modifier
                                        .size(42.dp)
                                        .background(Color(0xFF00897B).copy(alpha = 0.14f), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        painter = painterResource("drawable/lists.xml"),
                                        contentDescription = "Categories & Order",
                                        tint = Color(0xFF00897B),
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(16.dp))
                                Column {
                                    Text(
                                        text = "Categories & Order",
                                        fontSize = 15.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Text(
                                        text = "${categories.size} categories configured • Drag to reorder",
                                        fontSize = 12.5.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            Icon(
                                painter = painterResource("drawable/expand.xml"),
                                contentDescription = "Open",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    // Card 2: Product Management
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
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Box(
                                    modifier = Modifier
                                        .size(42.dp)
                                        .background(Color(0xFFFB8C00).copy(alpha = 0.14f), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        painter = painterResource("drawable/product_management.xml"),
                                        contentDescription = "Items & Pricing",
                                        tint = Color(0xFFFB8C00),
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(16.dp))
                                Column {
                                    Text(
                                        text = "Items & Pricing",
                                        fontSize = 15.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Text(
                                        text = "${products.size} menu products • Hot/Iced prices",
                                        fontSize = 12.5.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            Icon(
                                painter = painterResource("drawable/expand.xml"),
                                contentDescription = "Open",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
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
                            .height(48.dp)
                    ) {
                        Text("Done", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        "CATEGORIES" -> {
            val localDensity = androidx.compose.ui.platform.LocalDensity.current
            LaunchedEffect(draggedCategoryId) {
                if (draggedCategoryId == null) return@LaunchedEffect
                val densityVal = localDensity.density
                while (isActive && draggedCategoryId != null) {
                    if (categoryContainerHeightPx > 0f && categoryPointerYInWindow >= 0f) {
                        val pointerYInViewport = categoryPointerYInWindow - categoryContainerTopInWindowPx
                        val edgeZonePx = 100f * densityVal
                        val maxStepPx = 14f * densityVal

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
                    kotlinx.coroutines.delay(16)
                }
            }

            val draggedIndex = remember(draggedCategoryId, categories) {
                categories.indexOfFirst { it.id == draggedCategoryId }
            }

            val targetIndex = if (draggedIndex != -1) {
                val slotOffset = (totalDragYDp / cardSlotHeightDp).roundToInt()
                (draggedIndex + slotOffset).coerceIn(0, categories.size - 1)
            } else -1

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Header Bar (Back button, Title, + Add Category)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { settingsSubScreen = "PRODUCT_HUB" },
                            modifier = Modifier.size(38.dp)
                        ) {
                            Icon(
                                painter = painterResource("drawable/arrow_back_new.xml"),
                                contentDescription = "Back",
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Categories & Order",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Button(
                        onClick = { showAddCategoryDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        shape = OneUiTokens.PillShape,
                        modifier = Modifier.height(38.dp)
                    ) {
                        Icon(
                            painter = painterResource("drawable/add.xml"),
                            contentDescription = "Add Category",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Add Category", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 13.sp)
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .onGloballyPositioned { coordinates ->
                            val newHeight = coordinates.size.height.toFloat()
                            val newTop = coordinates.positionInWindow().y
                            if (kotlin.math.abs(newHeight - categoryContainerHeightPx) > 1f) {
                                categoryContainerHeightPx = newHeight
                            }
                            if (kotlin.math.abs(newTop - categoryContainerTopInWindowPx) > 1f) {
                                categoryContainerTopInWindowPx = newTop
                            }
                        }
                        .pointerInput(draggedCategoryId) {
                            if (draggedCategoryId == null) return@pointerInput
                            awaitPointerEventScope {
                                var startY = -1f
                                while (draggedCategoryId != null) {
                                    val event = awaitPointerEvent(PointerEventPass.Initial)
                                    val change = event.changes.firstOrNull() ?: break
                                    if (!change.pressed) {
                                        val activeCatId = draggedCategoryId
                                        if (activeCatId != null) {
                                            val dIdx = categories.indexOfFirst { it.id == activeCatId }
                                            if (dIdx != -1) {
                                                val sOffset = (totalDragYDp / cardSlotHeightDp).roundToInt()
                                                val tIdx = (dIdx + sOffset).coerceIn(0, categories.size - 1)
                                                if (dIdx != tIdx) {
                                                    onMoveCategory(dIdx, tIdx)
                                                }
                                            }
                                        }
                                        draggedCategoryId = null
                                        totalDragYDp = 0f
                                        categoryPointerYInWindow = -1f
                                        break
                                    }

                                    if (startY < 0f) {
                                        startY = change.position.y
                                    } else {
                                        val deltaY = change.position.y - startY
                                        totalDragYDp = deltaY / density
                                        categoryPointerYInWindow = categoryContainerTopInWindowPx + change.position.y
                                    }
                                    change.consume()
                                }
                            }
                        }
                ) {
                    val categoryScope = rememberCoroutineScope()
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(categoryScrollState)
                            .touchAndMouseScrollable(categoryScrollState, enabled = draggedCategoryId == null, coroutineScope = categoryScope),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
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
                                    shape = OneUiTokens.FocusBlockShape,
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
                                        .clip(OneUiTokens.FocusBlockShape)
                                        .onGloballyPositioned { coordinates ->
                                            if (coordinates.size.height > 0) {
                                                val currentDensity = localDensity.density
                                                val hDp = coordinates.size.height / currentDensity
                                                val spacingDp = 8f * uiScale
                                                val totalSlotDp = hDp + spacingDp
                                                if (kotlin.math.abs(totalSlotDp - cardSlotHeightDp) > 1f) {
                                                    cardSlotHeightDp = totalSlotDp
                                                }
                                            }
                                        }
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "$displayPos. ${cat.name}",
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.weight(1f)
                                        )

                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            IconButton(
                                                onClick = { editingCategory = cat },
                                                modifier = Modifier.size(28.dp)
                                            ) {
                                                Icon(
                                                    painter = painterResource("drawable/edit.xml"),
                                                    contentDescription = "Edit Category",
                                                    tint = PaletteAmber,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }

                                            IconButton(
                                                onClick = { pendingDeleteCategory = cat },
                                                modifier = Modifier.size(28.dp)
                                            ) {
                                                Icon(
                                                    painter = painterResource("drawable/delete.xml"),
                                                    contentDescription = "Delete Category",
                                                    tint = PaletteRed,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }

                                            Box(
                                                modifier = Modifier
                                                    .padding(start = 4.dp)
                                                    .size(44.dp)
                                                    .onGloballyPositioned { categoryHandleCoordsMap[cat.id] = it }
                                                    .pointerInput(cat.id) {
                                                        awaitPointerEventScope {
                                                            while (true) {
                                                                awaitFirstDown(pass = PointerEventPass.Initial, requireUnconsumed = false)
                                                                draggedCategoryId = cat.id
                                                                totalDragYDp = 0f
                                                            }
                                                        }
                                                    },
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    painter = painterResource("drawable/drag_indicator.xml"),
                                                    contentDescription = "Drag to reorder",
                                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    modifier = Modifier.size(20.dp)
                                                )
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
        "PRODUCTS" -> {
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

            val filteredProducts = remember(products, productSearchQuery, selectedCategoryFilter) {
                val trimmedQuery = productSearchQuery.trim()
                products.filter { prod ->
                    val matchesCategory = selectedCategoryFilter.equals("All", ignoreCase = true) ||
                            prod.category.equals(selectedCategoryFilter, ignoreCase = true)
                    val matchesSearch = trimmedQuery.isBlank() ||
                            prod.name.contains(trimmedQuery, ignoreCase = true) ||
                            prod.category.contains(trimmedQuery, ignoreCase = true) ||
                            prod.id.toString().contains(trimmedQuery, ignoreCase = true) ||
                            prod.hotPrice.toInt().toString().contains(trimmedQuery, ignoreCase = true) ||
                            prod.icedPrice.toInt().toString().contains(trimmedQuery, ignoreCase = true)
                    matchesCategory && matchesSearch
                }
            }

            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val isPortrait = maxWidth < 800.dp
                var isProductSearchExpanded by remember { mutableStateOf(false) }
                val prodCatListState = rememberLazyListState()
                val prodCatScope = rememberCoroutineScope()

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                ) {
                    // Header Bar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { settingsSubScreen = "PRODUCT_HUB" }) {
                                Icon(
                                    imageVector = Icons.Default.ArrowBack,
                                    contentDescription = "Back",
                                    tint = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Items & Pricing",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        OneUiPillButton(
                            onClick = { showAddProductDialog = true },
                            text = "+ Add",
                            height = 38.dp,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = Color.White
                            )
                        )
                    }

                    // Category Filter Pills Row with Inline Search Bar
                    LazyRow(
                        state = prodCatListState,
                        modifier = Modifier
                            .fillMaxWidth()
                            .touchAndMouseScrollable(prodCatListState, orientation = Orientation.Horizontal, coroutineScope = prodCatScope),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        item(key = "product_search_bar") {
                            if (isPortrait) {
                                Box(
                                    modifier = Modifier
                                        .height(36.dp)
                                        .animateContentSize()
                                ) {
                                    if (!isProductSearchExpanded && productSearchQuery.isEmpty()) {
                                        Surface(
                                            onClick = { isProductSearchExpanded = true },
                                            shape = CircleShape,
                                            color = MaterialTheme.colorScheme.surfaceVariant,
                                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                                            shadowElevation = 1.dp,
                                            modifier = Modifier.size(36.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    painter = painterResource("drawable/sharp_search_24.xml"),
                                                    contentDescription = "Search",
                                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                    } else {
                                        val focusRequester = remember { FocusRequester() }
                                        LaunchedEffect(Unit) {
                                            focusRequester.requestFocus()
                                        }
                                        PosSearchBar(
                                            query = productSearchQuery,
                                            onQueryChange = { productSearchQuery = it },
                                            onClose = {
                                                productSearchQuery = ""
                                                isProductSearchExpanded = false
                                            },
                                            placeholderText = "Search...",
                                            uiScale = 1.0f,
                                            fontSize = 12.sp,
                                            modifier = Modifier
                                                .width(160.dp)
                                                .focusRequester(focusRequester)
                                        )
                                    }
                                }
                            } else {
                                PosSearchBar(
                                    query = productSearchQuery,
                                    onQueryChange = { productSearchQuery = it },
                                    placeholderText = "Search...",
                                    uiScale = 1.0f,
                                    modifier = Modifier.width(220.dp)
                                )
                            }
                        }

                        itemsIndexed(
                            items = availableCategoryNames,
                            key = { idx, catName -> "prod_cat_${catName}_$idx" },
                            contentType = { _, _ -> "prod_mgmt_cat_chip" }
                        ) { _, catName ->
                            val count = if (catName == "All") {
                                products.size
                            } else {
                                products.count { it.category.equals(catName, ignoreCase = true) }
                            }
                            val isSel = selectedCategoryFilter == catName
                            val labelText = if (catName == "All") "All ($count)" else "$catName ($count)"

                            Surface(
                                onClick = { selectedCategoryFilter = catName },
                                shape = OneUiTokens.PillShape,
                                color = if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                border = BorderStroke(1.dp, if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .height(38.dp)
                                        .padding(horizontal = 14.dp)
                                ) {
                                    Text(
                                        text = labelText,
                                        fontSize = 12.5.sp,
                                        fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isSel) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Products List
                    if (filteredProducts.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("No products found matching your search.", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    } else {
                        val prodMgmtState = rememberLazyListState()
                        val prodMgmtScope = rememberCoroutineScope()
                        LazyColumn(
                            state = prodMgmtState,
                            modifier = Modifier
                                .fillMaxSize()
                                .touchAndMouseScrollable(prodMgmtState, coroutineScope = prodMgmtScope),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            itemsIndexed(
                                items = filteredProducts,
                                key = { idx, prod -> "prod_${prod.id}_${prod.name}_$idx" },
                                contentType = { _, _ -> "product_management_item" }
                            ) { _, prod ->
                                Card(
                                    shape = OneUiTokens.FocusBlockShape,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                                    modifier = Modifier.fillMaxWidth().clip(OneUiTokens.FocusBlockShape)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp, vertical = 14.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(prod.name, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = MaterialTheme.colorScheme.onSurface)
                                            val priceText = if (prod.hotPrice > 0 && prod.icedPrice > 0) {
                                                "Hot: ₱${prod.hotPrice.toInt()} | Iced: ₱${prod.icedPrice.toInt()}"
                                            } else {
                                                "Price: ₱${(if (prod.hotPrice > 0) prod.hotPrice else prod.icedPrice).toInt()}"
                                            }
                                            Text("${prod.category} — $priceText", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }

                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                            IconButton(
                                                onClick = { editingProduct = prod },
                                                modifier = Modifier.size(28.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Edit,
                                                    contentDescription = "Edit Product",
                                                    tint = PaletteAmber,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                            IconButton(
                                                onClick = { pendingDeleteProduct = prod },
                                                modifier = Modifier.size(28.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Delete,
                                                    contentDescription = "Delete Product",
                                                    tint = PaletteRed,
                                                    modifier = Modifier.size(18.dp)
                                                )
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
        "USERS" -> {
            val userAvatars = listOf(
                "drawable/person.xml",
                "drawable/person.xml",
                "drawable/person.xml",
                "drawable/person.xml"
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Header Bar (Back button, Title, + Add Staff)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { settingsSubScreen = "MAIN" },
                            modifier = Modifier.size(38.dp)
                        ) {
                            Icon(
                                painter = painterResource("drawable/arrow_back_new.xml"),
                                contentDescription = "Back",
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "User Management",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Button(
                        onClick = { showAddUserDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        shape = OneUiTokens.PillShape,
                        modifier = Modifier.height(38.dp)
                    ) {
                        Icon(
                            painter = painterResource("drawable/add.xml"),
                            contentDescription = "Add Staff",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("+ Add Staff", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 13.sp)
                    }
                }

                val userMgmtState = rememberLazyListState()
                val userMgmtScope = rememberCoroutineScope()

                // List of Staff/User Focus Block Cards
                LazyColumn(
                    state = userMgmtState,
                    modifier = Modifier
                        .fillMaxSize()
                        .touchAndMouseScrollable(userMgmtState, coroutineScope = userMgmtScope),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    itemsIndexed(
                        items = usersList,
                        key = { _, u -> u.id },
                        contentType = { _, _ -> "user_management_item" }
                    ) { index, u ->
                        val avatarRes = userAvatars[index % userAvatars.size]
                        Card(
                            shape = OneUiTokens.FocusBlockShape,
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f).padding(end = 8.dp)
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
                                        modifier = Modifier.size(44.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                painter = painterResource(avatarRes),
                                                contentDescription = "User Avatar",
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(22.dp)
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(14.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = u.fullName,
                                                fontSize = 15.5.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f, fill = false)
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Surface(
                                                color = MaterialTheme.colorScheme.primaryContainer,
                                                shape = OneUiTokens.PillShape
                                            ) {
                                                Text(
                                                    text = u.role,
                                                    fontSize = 11.5.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                    maxLines = 1,
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(3.dp))
                                        Text(
                                            text = "@${u.username}",
                                            fontSize = 13.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }

                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    IconButton(
                                        onClick = { editingUser = u },
                                        modifier = Modifier.size(34.dp)
                                    ) {
                                        Icon(
                                            painter = painterResource("drawable/edit.xml"),
                                            contentDescription = "Edit User",
                                            tint = PaletteAmber,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    if (u.username != "admin") {
                                        IconButton(
                                            onClick = { pendingDeleteUser = u },
                                            modifier = Modifier.size(34.dp)
                                        ) {
                                            Icon(
                                                painter = painterResource("drawable/delete.xml"),
                                                contentDescription = "Remove User",
                                                tint = PaletteRed,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        "CONNECTIONS" -> {
            val connScrollState = rememberScrollState()
            val connScope = rememberCoroutineScope()
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(connScrollState)
                    .touchAndMouseScrollable(connScrollState, coroutineScope = connScope)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Header Bar (Back IconButton, Title)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { settingsSubScreen = "MAIN" },
                        modifier = Modifier.size(38.dp)
                    ) {
                        Icon(
                            painter = painterResource("drawable/arrow_back_new.xml"),
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Connections",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                // Card 1: Receipt Thermal Printer
                Card(
                    shape = OneUiTokens.FocusBlockShape,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(OneUiTokens.FocusBlockShape)
                        .clickable { settingsSubScreen = "PRINTER" }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .background(Color(0xFF1E88E5).copy(alpha = 0.14f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    painter = painterResource("drawable/wifi.xml"),
                                    contentDescription = "Receipt Thermal Printer",
                                    tint = Color(0xFF1E88E5),
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                            Column {
                                Text(
                                    text = "Receipt Thermal Printer",
                                    fontSize = 14.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "$printerConnectionType ($printerIpInput:$printerPortInput) • $paperWidthInput",
                                    fontSize = 12.5.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Icon(
                            painter = painterResource("drawable/expand.xml"),
                            contentDescription = "Open",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                // Card 2: Cloud Sync
                Card(
                    shape = OneUiTokens.FocusBlockShape,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(OneUiTokens.FocusBlockShape)
                        .clickable { settingsSubScreen = "CLOUD_SYNC" }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .background(Color(0xFF039BE5).copy(alpha = 0.14f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    painter = painterResource("drawable/cloud_sync.xml"),
                                    contentDescription = "Cloud Sync",
                                    tint = Color(0xFF039BE5),
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                            Column {
                                Text(
                                    text = "Cloud Sync",
                                    fontSize = 14.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                val cloudStatus = if (cloudSyncEnabled) "Enabled • $terminalIdInput" else "Disabled"
                                Text(
                                    text = "Configure API server URL, terminal ID & background sync ($cloudStatus)",
                                    fontSize = 12.5.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Icon(
                            painter = painterResource("drawable/expand.xml"),
                            contentDescription = "Open",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
        "PRINTER" -> {
            val printerScrollState = rememberScrollState()
            val printerScope = rememberCoroutineScope()
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(printerScrollState)
                    .touchAndMouseScrollable(printerScrollState, coroutineScope = printerScope)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Header Bar (Back IconButton, Title & Subtitle)
                Column(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { settingsSubScreen = "CONNECTIONS" },
                            modifier = Modifier.size(38.dp)
                        ) {
                            Icon(
                                painter = painterResource("drawable/arrow_back_new.xml"),
                                contentDescription = "Back",
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Receipt Thermal Printer",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Configure Wi-Fi / LAN (Port 9100) or Bluetooth SPP thermal receipt printer.",
                        fontSize = 12.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(start = 46.dp)
                    )
                }

                // Card 1: Primary Connection Mode
                Card(
                    shape = OneUiTokens.FocusBlockShape,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Primary Connection Mode",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val isWifi = printerConnectionType == "WIFI"
                            FilterChip(
                                selected = isWifi,
                                onClick = { printerConnectionType = "WIFI" },
                                leadingIcon = {
                                    Icon(
                                        painter = painterResource("drawable/wifi.xml"),
                                        contentDescription = "Wi-Fi",
                                        tint = if (isWifi) Color.White else MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.size(18.dp)
                                    )
                                },
                                label = {
                                    Text(
                                        text = "Wi-Fi / LAN",
                                        fontSize = 13.sp,
                                        fontWeight = if (isWifi) FontWeight.Bold else FontWeight.Medium
                                    )
                                },
                                shape = OneUiTokens.PillShape,
                                modifier = Modifier.height(40.dp),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = Color.White,
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                    labelColor = MaterialTheme.colorScheme.onSurface
                                ),
                                border = null
                            )

                            val isBt = printerConnectionType == "BLUETOOTH"
                            FilterChip(
                                selected = isBt,
                                onClick = { printerConnectionType = "BLUETOOTH" },
                                leadingIcon = {
                                    Icon(
                                        painter = painterResource("drawable/bluetooth.xml"),
                                        contentDescription = "Bluetooth",
                                        tint = if (isBt) Color.White else MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.size(18.dp)
                                    )
                                },
                                label = {
                                    Text(
                                        text = "Bluetooth (SPP)",
                                        fontSize = 13.sp,
                                        fontWeight = if (isBt) FontWeight.Bold else FontWeight.Medium
                                    )
                                },
                                shape = OneUiTokens.PillShape,
                                modifier = Modifier.height(40.dp),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = Color.White,
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                    labelColor = MaterialTheme.colorScheme.onSurface
                                ),
                                border = null
                            )
                        }

                        HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                        if (printerConnectionType == "WIFI") {
                            Row(
                                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                FilterChip(
                                    selected = wifiConfigMode == "SCAN",
                                    onClick = { wifiConfigMode = "SCAN" },
                                    label = { Text("Scan Network Printers", fontSize = 13.sp, fontWeight = if (wifiConfigMode == "SCAN") FontWeight.Bold else FontWeight.Medium) },
                                    shape = OneUiTokens.PillShape
                                )
                                FilterChip(
                                    selected = wifiConfigMode == "MANUAL",
                                    onClick = { wifiConfigMode = "MANUAL" },
                                    label = { Text("Manual IP & Port", fontSize = 13.sp, fontWeight = if (wifiConfigMode == "MANUAL") FontWeight.Bold else FontWeight.Medium) },
                                    shape = OneUiTokens.PillShape
                                )
                            }

                            if (wifiConfigMode == "SCAN") {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Discovered Wi-Fi Printers", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)

                                    TextButton(
                                        onClick = { onShowNotification("Scanning local network for thermal printers...") }
                                    ) {
                                        Text("Scan Local Network", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                    }
                                }

                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                    shape = OneUiTokens.FocusBlockShape,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "No Wi-Fi thermal printers discovered yet. Tap 'Scan Local Network' or switch to 'Manual IP & Port'.",
                                        fontSize = 12.5.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(14.dp)
                                    )
                                }
                            } else {
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    OutlinedTextField(
                                        value = printerIpInput,
                                        onValueChange = { printerIpInput = it },
                                        label = { Text("Printer IP Address") },
                                        placeholder = { Text("e.g. 192.168.1.100") },
                                        singleLine = true,
                                        shape = OneUiTokens.PillShape,
                                        modifier = Modifier.weight(1f)
                                    )

                                    OutlinedTextField(
                                        value = printerPortInput,
                                        onValueChange = { printerPortInput = it },
                                        label = { Text("Port (Default: 9100)") },
                                        placeholder = { Text("9100") },
                                        singleLine = true,
                                        shape = OneUiTokens.PillShape,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        } else {
                            Text("Bluetooth SPP Serial Printer", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                shape = OneUiTokens.FocusBlockShape,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "Pair your Bluetooth thermal printer in Windows Bluetooth Settings, then select port/device.",
                                    fontSize = 12.5.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(14.dp)
                                )
                            }
                        }
                    }
                }

                // Card 2: Receipt Paper Format & Behavior
                Card(
                    shape = OneUiTokens.FocusBlockShape,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = "Receipt Paper Format & Behavior",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                Text("Paper Width", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                                Spacer(modifier = Modifier.height(2.dp))
                                Text("58mm (32 chars) vs 80mm (48 chars)", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf("58mm", "80mm").forEach { widthOpt ->
                                    val isSel = paperWidthInput.startsWith(widthOpt)
                                    FilterChip(
                                        selected = isSel,
                                        onClick = { paperWidthInput = if (widthOpt == "58mm") "58mm Compact" else "80mm Standard" },
                                        label = { Text(widthOpt, fontSize = 13.sp, fontWeight = FontWeight.Bold) },
                                        shape = OneUiTokens.PillShape,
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

                        HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                Text("Auto-fallback to secondary connection", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                                Spacer(modifier = Modifier.height(2.dp))
                                Text("Attempt secondary channel (Wi-Fi ↔ Bluetooth) if primary fails.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Switch(
                                checked = printerAutoFallback,
                                onCheckedChange = { printerAutoFallback = it },
                                colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = MaterialTheme.colorScheme.primary)
                            )
                        }
                    }
                }

                // Card 3: Receipt Layout & Branding
                Card(
                    shape = OneUiTokens.FocusBlockShape,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Receipt Layout & Branding",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        OutlinedTextField(
                            value = receiptStoreName,
                            onValueChange = { receiptStoreName = it },
                            label = { Text("Store Name on Receipt") },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = receiptStoreAddress,
                            onValueChange = { receiptStoreAddress = it },
                            label = { Text("Store Address / Sub-header") },
                            singleLine = false,
                            minLines = 1,
                            maxLines = 2,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = receiptFooterNote,
                            onValueChange = { receiptFooterNote = it },
                            label = { Text("Receipt Footer Note") },
                            singleLine = false,
                            minLines = 2,
                            maxLines = 3,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        )

                        HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                Text("Print QR Code on Receipt", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                                Spacer(modifier = Modifier.height(2.dp))
                                Text("Include scannable QR code for Facebook Page, Website or Feedback", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Switch(
                                checked = receiptQrEnabled,
                                onCheckedChange = { receiptQrEnabled = it },
                                colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = MaterialTheme.colorScheme.primary)
                            )
                        }

                        if (receiptQrEnabled) {
                            OutlinedTextField(
                                value = receiptQrData,
                                onValueChange = { receiptQrData = it },
                                label = { Text("QR Code URL / Page Link") },
                                singleLine = true,
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                // Card 4: Live Thermal Receipt Mini-Preview Card
                Card(
                    shape = OneUiTokens.FocusBlockShape,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Live Thermal Receipt Preview",
                                fontSize = 14.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = OneUiTokens.PillShape
                            ) {
                                Text(
                                    text = if (paperWidthInput.contains("58mm")) "58mm (32 CPL)" else "80mm (48 CPL)",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }

                        val maxCpl = if (paperWidthInput.contains("58mm")) 32 else 48
                        val dividerLine = "-".repeat(maxCpl)

                        Surface(
                            color = Color(0xFFF9F9F6),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, Color(0xFFE0E0D0)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Text(
                                    text = receiptStoreName.ifBlank { "Infusion Café" }.take(maxCpl),
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.Black,
                                    textAlign = TextAlign.Center
                                )

                                if (receiptStoreAddress.isNotBlank()) {
                                    receiptStoreAddress.split("\n").forEach { line ->
                                        if (line.isNotBlank()) {
                                            Text(
                                                text = line.trim().take(maxCpl),
                                                fontFamily = FontFamily.Monospace,
                                                fontSize = 11.sp,
                                                color = Color.DarkGray,
                                                textAlign = TextAlign.Center
                                            )
                                        }
                                    }
                                }

                                Text(
                                    text = dividerLine,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 10.sp,
                                    color = Color.Gray,
                                    textAlign = TextAlign.Center
                                )

                                // Sample Items
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("1x Cafe Latte", fontFamily = FontFamily.Monospace, fontSize = 11.sp, color = Color.Black)
                                    Text("₱120.00", fontFamily = FontFamily.Monospace, fontSize = 11.sp, color = Color.Black)
                                }
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("1x Croissant", fontFamily = FontFamily.Monospace, fontSize = 11.sp, color = Color.Black)
                                    Text("₱75.00", fontFamily = FontFamily.Monospace, fontSize = 11.sp, color = Color.Black)
                                }

                                Text(
                                    text = dividerLine,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 10.sp,
                                    color = Color.Gray,
                                    textAlign = TextAlign.Center
                                )

                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("TOTAL:", fontFamily = FontFamily.Monospace, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                                    Text("₱195.00", fontFamily = FontFamily.Monospace, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                                }

                                Text(
                                    text = dividerLine,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 10.sp,
                                    color = Color.Gray,
                                    textAlign = TextAlign.Center
                                )

                                if (receiptFooterNote.isNotBlank()) {
                                    receiptFooterNote.split("\n").forEach { line ->
                                        if (line.isNotBlank()) {
                                            Text(
                                                text = line.trim().take(maxCpl),
                                                fontFamily = FontFamily.Monospace,
                                                fontSize = 11.sp,
                                                color = Color.DarkGray,
                                                textAlign = TextAlign.Center
                                            )
                                        }
                                    }
                                }

                                if (receiptQrEnabled && receiptQrData.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Surface(
                                        color = Color.LightGray.copy(alpha = 0.4f),
                                        shape = RoundedCornerShape(4.dp),
                                        modifier = Modifier.size(48.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text("[QR]", fontFamily = FontFamily.Monospace, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                                        }
                                    }
                                    Text(
                                        text = receiptQrData.take(maxCpl),
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 9.5.sp,
                                        color = Color.Gray,
                                        textAlign = TextAlign.Center,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }

                // Action Footer Row: Test Print & Save Settings
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { onShowNotification("Sent Test Print command to thermal receipt printer!") },
                        shape = OneUiTokens.PillShape,
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                painter = painterResource("drawable/print.xml"),
                                contentDescription = "Test Print",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text("Test Print", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Button(
                        onClick = {
                            onShowNotification("Receipt thermal printer settings saved!")
                            settingsSubScreen = "CONNECTIONS"
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        shape = OneUiTokens.PillShape,
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Text("Save Settings", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        "CLOUD_SYNC" -> {
            val cloudScrollState = rememberScrollState()
            val cloudScope = rememberCoroutineScope()
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(cloudScrollState)
                    .touchAndMouseScrollable(cloudScrollState, coroutineScope = cloudScope)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Header Bar (Back IconButton, Title)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { settingsSubScreen = "CONNECTIONS" },
                        modifier = Modifier.size(38.dp)
                    ) {
                        Icon(
                            painter = painterResource("drawable/arrow_back_new.xml"),
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Cloud Sync",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                // Focus Block 1: Automatic Cloud Database Sync Switch
                Card(
                    shape = OneUiTokens.FocusBlockShape,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                Text("Automatic Cloud Database Sync", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                                Spacer(modifier = Modifier.height(2.dp))
                                Text("Sync transactions, menu setup & stock levels with Supabase Cloud Database.", fontSize = 12.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Switch(
                                checked = cloudSyncEnabled,
                                onCheckedChange = onCloudSyncEnabledChange,
                                colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = MaterialTheme.colorScheme.primary)
                            )
                        }
                    }
                }

                // Focus Block 2: API Server & Branch Identifiers
                Card(
                    shape = OneUiTokens.FocusBlockShape,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("API Server & Branch Identifiers", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)

                        OutlinedTextField(
                            value = serverBaseUrlInput,
                            onValueChange = onServerBaseUrlChange,
                            label = { Text("Server API Base URL") },
                            placeholder = { Text("https://qmjmwvbzmzfhrobqptgd.supabase.co") },
                            shape = RoundedCornerShape(16.dp),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = terminalIdInput,
                                onValueChange = onTerminalIdChange,
                                label = { Text("Terminal ID") },
                                placeholder = { Text("TERMINAL_POS_01") },
                                shape = RoundedCornerShape(16.dp),
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = storeIdInput,
                                onValueChange = onStoreIdChange,
                                label = { Text("Store / Branch Code") },
                                placeholder = { Text("STORE_MAIN_01") },
                                shape = RoundedCornerShape(16.dp),
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        OutlinedTextField(
                            value = apiKeyInput,
                            onValueChange = onApiKeyChange,
                            label = { Text("Auth Secret Token / API Key") },
                            shape = RoundedCornerShape(16.dp),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Text("Auto-Sync Interval (Supabase Realtime Enabled):", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("1 Minute", "5 Minutes", "15 Minutes", "Manual Only").forEach { freq ->
                                val isSel = syncFrequencyInput == freq
                                FilterChip(
                                    selected = isSel,
                                    onClick = { onSyncFrequencyChange(freq) },
                                    label = { Text(freq, fontSize = 12.sp, fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium) },
                                    shape = OneUiTokens.PillShape,
                                    modifier = Modifier.height(36.dp),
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

                        val syncError = DesktopFirestoreSync.lastSyncError
                        if (!syncError.isNullOrBlank()) {
                            Surface(
                                color = PaletteRed.copy(alpha = 0.12f),
                                border = BorderStroke(1.dp, PaletteRed.copy(alpha = 0.4f)),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "Last Cloud Sync Status: $syncError",
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = PaletteRed,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }
                    }
                }

                // Focus Block 3: Manual Immediate Cloud Push
                Card(
                    shape = OneUiTokens.FocusBlockShape,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Manual Immediate Cloud Push", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("Force immediate upload of all local menu setup and pending transactions to Supabase Cloud Database.", fontSize = 12.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)

                        OutlinedButton(
                            onClick = onSyncNowClick,
                            shape = OneUiTokens.PillShape,
                            modifier = Modifier.fillMaxWidth().height(44.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    painter = painterResource("drawable/cloud_sync.xml"),
                                    contentDescription = "Sync Now",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text("Sync Now with Cloud", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                Button(
                    onClick = {
                        if (cloudSyncEnabled) {
                            onSyncNowClick()
                        } else {
                            onShowNotification("Cloud Sync configuration saved (Disabled).")
                        }
                        settingsSubScreen = "CONNECTIONS"
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    shape = OneUiTokens.PillShape,
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text("Save Configuration", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
        "EXPORT" -> {
            var showMainExportMenu by remember { mutableStateOf(false) }

            val filteredOrders = remember(orderHistoryList, exportDateRangeOption, exportStartDate, exportEndDate) {
                if (exportDateRangeOption == "All Time") {
                    orderHistoryList
                } else {
                    orderHistoryList.filter { order ->
                        when (exportDateRangeOption) {
                            "Today" -> {
                                val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
                                order.timestamp.startsWith(today)
                            }
                            "Last 7 Days" -> {
                                val cal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -7) }
                                val cutOff = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.time)
                                order.timestamp >= cutOff
                            }
                            "Last 30 Days" -> {
                                val cal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -30) }
                                val cutOff = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.time)
                                order.timestamp >= cutOff
                            }
                            "Last 90 Days" -> {
                                val cal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -90) }
                                val cutOff = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.time)
                                order.timestamp >= cutOff
                            }
                            "1 Year" -> {
                                val cal = Calendar.getInstance().apply { add(Calendar.YEAR, -1) }
                                val cutOff = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.time)
                                order.timestamp >= cutOff
                            }
                            "Custom" -> {
                                if (exportStartDate.isNotBlank() && exportEndDate.isNotBlank()) {
                                    order.timestamp >= exportStartDate && order.timestamp <= "$exportEndDate 23:59:59"
                                } else true
                            }
                            else -> true
                        }
                    }
                }
            }

            val reportsScrollState = rememberScrollState()
            val reportsScope = rememberCoroutineScope()
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(reportsScrollState)
                    .touchAndMouseScrollable(reportsScrollState, coroutineScope = reportsScope)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Header Bar (Back IconButton, Title)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { settingsSubScreen = "MAIN" },
                        modifier = Modifier.size(38.dp)
                    ) {
                        Icon(
                            painter = painterResource("drawable/arrow_back_new.xml"),
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Reports",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                // Card 1: Reports & Data Export Focus Block
                Card(
                    shape = OneUiTokens.FocusBlockShape,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Title Row with Icon Badge & Pill Badge
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .background(Color(0xFF5E35B1).copy(alpha = 0.14f), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        painter = painterResource("drawable/file_export.xml"),
                                        contentDescription = "Reports",
                                        tint = Color(0xFF5E35B1),
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Text(
                                    text = "Reports",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = OneUiTokens.PillShape
                            ) {
                                Text(
                                    text = "${filteredOrders.size} order(s) selected",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                )
                            }
                        }

                        // Date Range Filter Chips
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "Date Range Filter:",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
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
                                                fontSize = 12.sp,
                                                fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium
                                            )
                                        },
                                        shape = OneUiTokens.PillShape,
                                        modifier = Modifier.height(38.dp),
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
                                    modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedTextField(
                                        value = exportStartDate,
                                        onValueChange = { exportStartDate = it },
                                        label = { Text("Start Date (yyyy-mm-dd)", fontSize = 11.sp) },
                                        placeholder = { Text("2026-01-01") },
                                        singleLine = true,
                                        shape = RoundedCornerShape(16.dp),
                                        modifier = Modifier.weight(1f)
                                    )

                                    OutlinedTextField(
                                        value = exportEndDate,
                                        onValueChange = { exportEndDate = it },
                                        label = { Text("End Date (yyyy-mm-dd)", fontSize = 11.sp) },
                                        placeholder = { Text("2026-12-31") },
                                        singleLine = true,
                                        shape = RoundedCornerShape(16.dp),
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
                                shape = OneUiTokens.PillShape,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        painter = painterResource("drawable/file_export.xml"),
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Export Reports & Data", fontSize = 15.sp, color = Color.White, fontWeight = FontWeight.Bold)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Icon(
                                        painter = painterResource("drawable/expand.xml"),
                                        contentDescription = "Options",
                                        tint = Color.White,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }

                            DropdownMenu(
                                expanded = showMainExportMenu,
                                onDismissRequest = { showMainExportMenu = false },
                                modifier = Modifier.width(290.dp)
                            ) {
                                DropdownMenuItem(
                                    text = {
                                        Column {
                                            Text("Export All (Excel + PDF)", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                            Text("Save full system backup & sales report", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    },
                                    leadingIcon = {
                                        Icon(painter = painterResource("drawable/folder_open.xml"), contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                    },
                                    onClick = {
                                        showMainExportMenu = false
                                        DesktopReportExporter.exportToExcel(
                                            products = products,
                                            rawMaterials = rawMaterials,
                                            orders = filteredOrders,
                                            exportType = "ALL",
                                            dateRangeStr = exportDateRangeOption,
                                            onSuccess = { file -> onShowNotification("✅ Saved report to ${file.absolutePath}") },
                                            onError = { err -> onShowNotification("⚠️ Export failed: $err") }
                                        )
                                    }
                                )
                                HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                                DropdownMenuItem(
                                    text = {
                                        Column {
                                            Text("Excel Spreadsheet (.xlsx)", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                            Text("Export full data as Excel sheet", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    },
                                    leadingIcon = {
                                        Icon(painter = painterResource("drawable/file_export.xml"), contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                    },
                                    onClick = {
                                        showMainExportMenu = false
                                        DesktopReportExporter.exportToExcel(
                                            products = products,
                                            rawMaterials = rawMaterials,
                                            orders = filteredOrders,
                                            exportType = "ALL",
                                            dateRangeStr = exportDateRangeOption,
                                            onSuccess = { file -> onShowNotification("✅ Saved Excel report to ${file.absolutePath}") },
                                            onError = { err -> onShowNotification("⚠️ Export failed: $err") }
                                        )
                                    }
                                )
                                DropdownMenuItem(
                                    text = {
                                        Column {
                                            Text("PDF Document (.pdf)", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                            Text("Export full data as printable PDF", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    },
                                    leadingIcon = {
                                        Icon(painter = painterResource("drawable/file_export.xml"), contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                    },
                                    onClick = {
                                        showMainExportMenu = false
                                        DesktopReportExporter.exportToPdf(
                                            products = products,
                                            rawMaterials = rawMaterials,
                                            orders = filteredOrders,
                                            exportType = "ALL",
                                            dateRangeStr = exportDateRangeOption,
                                            onSuccess = { file -> onShowNotification("✅ Saved PDF report to ${file.absolutePath}") },
                                            onError = { err -> onShowNotification("⚠️ Export failed: $err") }
                                        )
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
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        painter = painterResource(if (isSpecificExportExpanded) "drawable/hide.xml" else "drawable/expand.xml"),
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Column {
                                        Text(
                                            text = "Export Specific Data Area",
                                            fontSize = 13.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            text = "Export Menu, Inventory, or Sales History individually",
                                            fontSize = 11.5.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }

                        androidx.compose.animation.AnimatedVisibility(visible = isSpecificExportExpanded) {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.padding(top = 4.dp)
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
                                            modifier = Modifier.padding(14.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                                Text(title, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                                                Text(desc, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            }
                                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                OutlinedButton(
                                                    onClick = {
                                                        DesktopReportExporter.exportToExcel(
                                                            products = products,
                                                            rawMaterials = rawMaterials,
                                                            orders = filteredOrders,
                                                            exportType = type,
                                                            dateRangeStr = exportDateRangeOption,
                                                            onSuccess = { file -> onShowNotification("✅ Saved $title to ${file.absolutePath}") },
                                                            onError = { err -> onShowNotification("⚠️ Export failed: $err") }
                                                        )
                                                    },
                                                    shape = OneUiTokens.PillShape,
                                                    modifier = Modifier.height(34.dp),
                                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 2.dp)
                                                ) { Text("Excel", fontSize = 11.5.sp, fontWeight = FontWeight.Bold) }
                                                OutlinedButton(
                                                    onClick = {
                                                        DesktopReportExporter.exportToPdf(
                                                            products = products,
                                                            rawMaterials = rawMaterials,
                                                            orders = filteredOrders,
                                                            exportType = type,
                                                            dateRangeStr = exportDateRangeOption,
                                                            onSuccess = { file -> onShowNotification("✅ Saved $title to ${file.absolutePath}") },
                                                            onError = { err -> onShowNotification("⚠️ Export failed: $err") }
                                                        )
                                                    },
                                                    shape = OneUiTokens.PillShape,
                                                    modifier = Modifier.height(34.dp),
                                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 2.dp)
                                                ) { Text("PDF", fontSize = 11.5.sp, fontWeight = FontWeight.Bold) }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Card 2: Automatic Backup Tile
                Card(
                    shape = OneUiTokens.FocusBlockShape,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(OneUiTokens.FocusBlockShape)
                        .clickable { settingsSubScreen = "AUTO_BACKUP" }
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .background(Color(0xFFDD6B20).copy(alpha = 0.14f), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        painter = painterResource("drawable/calendar_month.xml"),
                                        contentDescription = "Auto Backup",
                                        tint = Color(0xFFDD6B20),
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Column {
                                    Text(
                                        text = "Automatic Backup",
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = if (autoBackupEnabled) "Enabled • Tap to configure schedule" else "Disabled • Tap to configure",
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            Switch(
                                checked = autoBackupEnabled,
                                onCheckedChange = { autoBackupEnabled = it },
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
                                text = "Schedule: $autoBackupFrequency | Folder: $autoBackupFolderName",
                                fontSize = 11.5.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f).padding(end = 8.dp)
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "Configure",
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    painter = painterResource("drawable/expand.xml"),
                                    contentDescription = "Configure",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
        "AUTO_BACKUP" -> {
            val autoBackupScrollState = rememberScrollState()
            val autoBackupScope = rememberCoroutineScope()
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(autoBackupScrollState)
                    .touchAndMouseScrollable(autoBackupScrollState, coroutineScope = autoBackupScope)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Header Bar (Back IconButton, Title)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { settingsSubScreen = "EXPORT" },
                        modifier = Modifier.size(38.dp)
                    ) {
                        Icon(
                            painter = painterResource("drawable/arrow_back_new.xml"),
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Automatic Backup",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                // Focus Block Card: Scheduled Automatic Backup Configuration
                Card(
                    shape = OneUiTokens.FocusBlockShape,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                                Text(
                                    text = "Scheduled Automatic Backup",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "Automate full system backups to device folder on schedule",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = autoBackupEnabled,
                                onCheckedChange = { autoBackupEnabled = it },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = MaterialTheme.colorScheme.primary
                                )
                            )
                        }

                        androidx.compose.animation.AnimatedVisibility(visible = autoBackupEnabled) {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(16.dp),
                                modifier = Modifier.padding(top = 4.dp)
                            ) {
                                HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                                // Target Folder Location
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(
                                        text = "Target Folder Location",
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Surface(
                                        onClick = {
                                            DesktopReportExporter.promptSelectFolderWindows(autoBackupFolderName) { chosenFolder ->
                                                autoBackupFolderName = chosenFolder
                                                onShowNotification("✅ Backup folder set to: $chosenFolder")
                                            }
                                        },
                                        shape = RoundedCornerShape(18.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Icon(
                                                    painter = painterResource("drawable/folder_open.xml"),
                                                    contentDescription = "Folder",
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                                Text(
                                                    text = "Folder: $autoBackupFolderName",
                                                    fontSize = 13.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                            Text(
                                                text = "Change",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }
                                }

                                // Schedule Frequency Segmented Controls
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(
                                        text = "Schedule Frequency",
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        listOf("Daily", "Weekly", "Monthly").forEach { freq ->
                                            val isSel = autoBackupFrequency == freq
                                            Surface(
                                                onClick = { autoBackupFrequency = freq },
                                                shape = OneUiTokens.PillShape,
                                                color = if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(40.dp)
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Text(
                                                        text = freq,
                                                        fontSize = 13.sp,
                                                        fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                                                        color = if (isSel) Color.White else MaterialTheme.colorScheme.onSurface
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                when (autoBackupFrequency) {
                                    "Weekly" -> {
                                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Text(
                                                text = "Day of Week",
                                                fontSize = 12.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Row(
                                                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday").forEach { day ->
                                                    val isSel = backupDayOfWeek == day
                                                    FilterChip(
                                                        selected = isSel,
                                                        onClick = { backupDayOfWeek = day },
                                                        label = { Text(day, fontSize = 11.5.sp, fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium) },
                                                        shape = OneUiTokens.PillShape,
                                                        modifier = Modifier.height(36.dp),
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
                                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Text(
                                                text = "Day of Month",
                                                fontSize = 12.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Row(
                                                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                listOf("1st", "5th", "10th", "15th", "20th", "25th", "Last Day").forEach { dayM ->
                                                    val isSel = backupDayOfMonth == dayM
                                                    FilterChip(
                                                        selected = isSel,
                                                        onClick = { backupDayOfMonth = dayM },
                                                        label = { Text(dayM, fontSize = 11.5.sp, fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium) },
                                                        shape = OneUiTokens.PillShape,
                                                        modifier = Modifier.height(36.dp),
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

                                // Execution Time Card
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(
                                        text = "Execution Time",
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )

                                    Surface(
                                        onClick = { showTimePickerDialog = true },
                                        shape = RoundedCornerShape(18.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(36.dp)
                                                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f), CircleShape),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Icon(
                                                        painter = painterResource("drawable/calendar_month.xml"),
                                                        contentDescription = "Time",
                                                        tint = MaterialTheme.colorScheme.primary,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                }
                                                Column {
                                                    val formattedH = backupTimeHour.padStart(2, '0')
                                                    val formattedM = backupTimeMinute.padStart(2, '0')
                                                    Text(
                                                        text = "$formattedH:$formattedM",
                                                        fontSize = 20.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = MaterialTheme.colorScheme.onSurface
                                                    )
                                                    Text(
                                                        text = "Scheduled Daily Backup Time",
                                                        fontSize = 11.sp,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                            }

                                            Button(
                                                onClick = { showTimePickerDialog = true },
                                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                                shape = OneUiTokens.PillShape,
                                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                                                modifier = Modifier.height(36.dp)
                                            ) {
                                                Text(
                                                    text = "Pick Time",
                                                    fontSize = 12.5.sp,
                                                    color = Color.White,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }
                                }

                                // Status Banner
                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(8.dp)
                                                .background(
                                                    if (autoBackupLastStatus.contains("Success", ignoreCase = true)) Color(0xFF2E7D32)
                                                    else if (autoBackupLastStatus.contains("Fail", ignoreCase = true)) Color(0xFFD32F2F)
                                                    else MaterialTheme.colorScheme.primary,
                                                    CircleShape
                                                )
                                        )
                                        Icon(
                                            painter = painterResource("drawable/calendar_month.xml"),
                                            contentDescription = "Status",
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = "Status: $autoBackupLastStatus",
                                            fontSize = 12.5.sp,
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
        "NOTIFICATION_SOUND" -> {
            var soundVolume by remember { mutableFloatStateOf(0.80f) }
            val soundScrollState = rememberScrollState()
            val soundScope = rememberCoroutineScope()

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(soundScrollState)
                    .touchAndMouseScrollable(soundScrollState, coroutineScope = soundScope)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { settingsSubScreen = "MAIN" }) {
                        Icon(
                            painter = painterResource("drawable/arrow_back_new.xml"),
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Sound and Vibrations", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                }

                // Card 1: General Controls
                Card(
                    shape = OneUiTokens.FocusBlockShape,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "General Controls",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                Text(
                                    text = "Sound Effects",
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Play audio chime when orders are received, saved, or charged",
                                    fontSize = 11.5.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = soundEffectsEnabled,
                                onCheckedChange = { isChecked ->
                                    soundEffectsEnabled = isChecked
                                    onShowNotification(if (isChecked) "Sound effects enabled!" else "Sound effects disabled.")
                                },
                                colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = MaterialTheme.colorScheme.primary)
                            )
                        }

                        HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                Text(
                                    text = "Tactile Vibrations",
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Enable haptic feedback on button taps, items, & alerts",
                                    fontSize = 11.5.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = hapticFeedbackEnabled,
                                onCheckedChange = { isChecked ->
                                    hapticFeedbackEnabled = isChecked
                                    onShowNotification(if (isChecked) "Tactile vibrations enabled!" else "Tactile vibrations disabled.")
                                },
                                colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = MaterialTheme.colorScheme.primary)
                            )
                        }
                    }
                }

                // Card 2: Volume Settings
                Card(
                    shape = OneUiTokens.FocusBlockShape,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Volume Settings",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Alert & Chime Volume",
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "${(soundVolume * 100).toInt()}%",
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))

                            val volumeIconRes = when {
                                soundVolume == 0f -> "drawable/volume_off.xml"
                                soundVolume < 0.5f -> "drawable/volume_down.xml"
                                else -> "drawable/volume_up.xml"
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(
                                    painter = painterResource(volumeIconRes),
                                    contentDescription = "Alert & Chime Volume",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(22.dp)
                                )
                                Slider(
                                    value = soundVolume,
                                    onValueChange = { newVol -> soundVolume = newVol },
                                    valueRange = 0f..1f,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Surface(
                                    onClick = { soundVolume = 0f },
                                    shape = OneUiTokens.PillShape,
                                    color = if (soundVolume == 0f) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                    border = BorderStroke(1.dp, if (soundVolume == 0f) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant)
                                ) {
                                    Text(
                                        text = "Mute",
                                        fontSize = 11.5.sp,
                                        fontWeight = if (soundVolume == 0f) FontWeight.Bold else FontWeight.Medium,
                                        color = if (soundVolume == 0f) Color.White else MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                    )
                                }

                                Surface(
                                    onClick = { soundVolume = 0.5f },
                                    shape = OneUiTokens.PillShape,
                                    color = if (soundVolume > 0.4f && soundVolume < 0.6f) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                    border = BorderStroke(1.dp, if (soundVolume > 0.4f && soundVolume < 0.6f) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant)
                                ) {
                                    Text(
                                        text = "50%",
                                        fontSize = 11.5.sp,
                                        fontWeight = if (soundVolume > 0.4f && soundVolume < 0.6f) FontWeight.Bold else FontWeight.Medium,
                                        color = if (soundVolume > 0.4f && soundVolume < 0.6f) Color.White else MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                    )
                                }

                                Surface(
                                    onClick = { soundVolume = 1.0f },
                                    shape = OneUiTokens.PillShape,
                                    color = if (soundVolume == 1.0f) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                    border = BorderStroke(1.dp, if (soundVolume == 1.0f) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant)
                                ) {
                                    Text(
                                        text = "100%",
                                        fontSize = 11.5.sp,
                                        fontWeight = if (soundVolume == 1.0f) FontWeight.Bold else FontWeight.Medium,
                                        color = if (soundVolume == 1.0f) Color.White else MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                    )
                                }
                            }

                            OutlinedButton(
                                onClick = { onShowNotification("Played test sound chime ($selectedSoundChoice) at ${(soundVolume * 100).toInt()}% volume!") },
                                shape = OneUiTokens.PillShape,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text("Test Sound", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                            }
                        }
                    }
                }

                // Card 3: Audio & Alerts Navigation Hub
                Card(
                    shape = OneUiTokens.FocusBlockShape,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Audio & Alerts Navigation",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        // Navigation Item 1: Notification sound
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { settingsSubScreen = "SOUND_SELECTION" }
                                .padding(vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.weight(1f).padding(end = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        painter = painterResource("drawable/notifications.xml"),
                                        contentDescription = "Notification Sound",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Column {
                                    Text(
                                        text = "Notification sound",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = selectedSoundChoice,
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                            Icon(
                                painter = painterResource("drawable/arrow_right.xml"),
                                contentDescription = "Navigate",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                        // Navigation Item 2: Multi-Device Order Alerts
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { settingsSubScreen = "MULTI_DEVICE_ALERTS" }
                                .padding(vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.weight(1f).padding(end = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        painter = painterResource("drawable/devices.xml"),
                                        contentDescription = "Multi-Device Order Alerts",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Column {
                                    Text(
                                        text = "Multi-Device Order Alerts",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "Cashier 1 • Alerts ON",
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                            Icon(
                                painter = painterResource("drawable/arrow_right.xml"),
                                contentDescription = "Navigate",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                // Card 4: Vibration & Haptics Navigation Hub
                Card(
                    shape = OneUiTokens.FocusBlockShape,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Vibration & Haptics Navigation",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        // Navigation Item 1: Notification vibration
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { settingsSubScreen = "NOTIFICATION_VIBRATION" }
                                .padding(vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.weight(1f).padding(end = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .background(MaterialTheme.colorScheme.surfaceVariant, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        painter = painterResource("drawable/mobile_vibrate.xml"),
                                        contentDescription = "Notification Vibration",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Column {
                                    Text(
                                        text = "Notification vibration",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "Subtle Pulse (Default)",
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                            Icon(
                                painter = painterResource("drawable/arrow_right.xml"),
                                contentDescription = "Navigate",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                        // Navigation Item 2: System vibration
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onShowNotification("System touch & POS action haptics configured!") }
                                .padding(vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.weight(1f).padding(end = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .background(MaterialTheme.colorScheme.surfaceVariant, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        painter = painterResource("drawable/notification_settings.xml"),
                                        contentDescription = "System Vibration",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Column {
                                    Text(
                                        text = "System vibration",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "Touch & POS action haptics",
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                            Icon(
                                painter = painterResource("drawable/arrow_right.xml"),
                                contentDescription = "Navigate",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
        "SOUND_SELECTION" -> {
            val soundSelectScrollState = rememberScrollState()
            val soundSelectScope = rememberCoroutineScope()
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(soundSelectScrollState)
                    .touchAndMouseScrollable(soundSelectScrollState, coroutineScope = soundSelectScope)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { settingsSubScreen = "NOTIFICATION_SOUND" }) {
                        Icon(
                            painter = painterResource("drawable/arrow_back_new.xml"),
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Notification Sound", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                }

                Card(
                    shape = OneUiTokens.FocusBlockShape,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Select Order Chime Sound:", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        listOf("Cash Register Chime", "Soft Bell", "Pop Sound", "System Default").forEach { chime ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable {
                                        selectedSoundChoice = chime
                                        onShowNotification("Selected '$chime' for order notifications!")
                                    }
                                    .padding(vertical = 10.dp, horizontal = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(selected = selectedSoundChoice == chime, onClick = { selectedSoundChoice = chime })
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(chime, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                            }
                        }
                    }
                }
            }
        }
        "APPEARANCE" -> {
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
                    val diff = kotlin.math.abs(uiScale - scaleVal)
                    if (diff < minDiff) {
                        minDiff = diff
                        closestIdx = idx
                    }
                }
                closestIdx
            }

            val appearanceScrollState = rememberScrollState()
            val appearanceScope = rememberCoroutineScope()

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(appearanceScrollState)
                    .touchAndMouseScrollable(appearanceScrollState, coroutineScope = appearanceScope)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { settingsSubScreen = "MAIN" }) {
                        Icon(
                            painter = painterResource("drawable/arrow_back_new.xml"),
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Appearance", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                }

                // Card 1: Live Text Preview Card
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = OneUiTokens.FocusBlockShape,
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp)
                    ) {
                        Text(
                            text = "Main text will look like this.\nCappuccino (Hot) • ₱100.00",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center,
                            lineHeight = 20.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                // Card 2: Text Size Scale Stepped Slider Card
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = OneUiTokens.FocusBlockShape,
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Text Size Scale",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = scaleSteps[currentStepIndex].second,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "A",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Slider(
                                value = currentStepIndex.toFloat(),
                                onValueChange = { floatVal ->
                                    val idx = floatVal.roundToInt().coerceIn(0, scaleSteps.lastIndex)
                                    val newScale = scaleSteps[idx].first
                                    onUiScaleChange(newScale)
                                },
                                valueRange = 0f..scaleSteps.lastIndex.toFloat(),
                                steps = scaleSteps.size - 2,
                                colors = SliderDefaults.colors(
                                    thumbColor = MaterialTheme.colorScheme.primary,
                                    activeTrackColor = MaterialTheme.colorScheme.primary,
                                    inactiveTrackColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                                ),
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "A",
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                // Card 3: Category Pastel Tile Accents Toggle
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = OneUiTokens.FocusBlockShape,
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                Text(
                                    text = "Category Pastel Tile Accents",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "Display soft harmonized pastel background tints on menu product tiles.",
                                    fontSize = 12.sp,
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

                // Card 4: App Theme & Accent Color
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = OneUiTokens.FocusBlockShape,
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("App Theme & Accent Color", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                        Text("Select primary accent color theme for buttons and headers.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)

                        Row(
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AccentColorPresets.forEach { preset ->
                                val isSelected = selectedAccent == preset.option
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { onAccentChange(preset.option) }
                                        .padding(6.dp)
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = preset.primaryColor,
                                        modifier = Modifier.size(44.dp),
                                        border = if (isSelected) BorderStroke(3.dp, MaterialTheme.colorScheme.primary) else null
                                    ) {
                                        if (isSelected) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    painter = painterResource("drawable/check.xml"),
                                                    contentDescription = "Selected",
                                                    tint = Color.White,
                                                    modifier = Modifier.size(22.dp)
                                                )
                                            }
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = preset.name,
                                        fontSize = 11.5.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }

                            // Custom Accent Option Swatch
                            val isCustomSelected = selectedAccent == PosAccentOption.CUSTOM
                            val customColorPreview = parseHexColor(customAccentHex)
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        onAccentChange(PosAccentOption.CUSTOM)
                                        settingsSubScreen = "COLOR_PICKER"
                                    }
                                    .padding(6.dp)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = customColorPreview,
                                    modifier = Modifier.size(44.dp),
                                    border = if (isCustomSelected) BorderStroke(3.dp, MaterialTheme.colorScheme.primary) else null
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        if (isCustomSelected) {
                                            Icon(
                                                painter = painterResource("drawable/check.xml"),
                                                contentDescription = "Selected",
                                                tint = Color.White,
                                                modifier = Modifier.size(22.dp)
                                            )
                                        } else {
                                            Icon(
                                                painter = painterResource("drawable/edit.xml"),
                                                contentDescription = "Edit Custom Color",
                                                tint = Color.White.copy(alpha = 0.9f),
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Text(
                                        text = "Custom",
                                        fontSize = 11.5.sp,
                                        fontWeight = if (isCustomSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Icon(
                                        painter = painterResource("drawable/edit.xml"),
                                        contentDescription = "Edit",
                                        tint = if (isCustomSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(12.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Card 5: Display Mode
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = OneUiTokens.FocusBlockShape,
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Display Mode", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                        Text("Switch between Light Mode, Dark Mode, or System Default.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)

                        Row(
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            listOf(
                                "Device Default" to PosModeOption.SYSTEM,
                                "Light" to PosModeOption.LIGHT,
                                "Dark" to PosModeOption.DARK
                            ).forEach { (label, mode) ->
                                val isSelected = selectedMode == mode
                                Surface(
                                    onClick = { onModeChange(mode) },
                                    shape = OneUiTokens.PillShape,
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                    border = BorderStroke(1.dp, if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant)
                                ) {
                                    Text(
                                        text = label,
                                        fontSize = 12.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Bottom Primary Action Button: Done
                Button(
                    onClick = { settingsSubScreen = "MAIN" },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    shape = OneUiTokens.PillShape,
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text("Done", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
        "COLOR_PICKER" -> {
            var customHexInput by remember(customAccentHex) { mutableStateOf(customAccentHex) }
            val activeParsedColor = parseHexColor(customHexInput)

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
            }

            val colorPickerScrollState = rememberScrollState()
            val colorPickerScope = rememberCoroutineScope()
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(colorPickerScrollState)
                    .touchAndMouseScrollable(colorPickerScrollState, coroutineScope = colorPickerScope)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { settingsSubScreen = "APPEARANCE" }) {
                        Icon(
                            painter = painterResource("drawable/arrow_back_new.xml"),
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Custom Color Picker", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                }

                // Card 1: Active Custom Color & Live System Theme Preview
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = OneUiTokens.FocusBlockShape,
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Custom Color Preview",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    softWrap = false
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "Live swatch & hex preview",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = activeParsedColor,
                                    border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outlineVariant),
                                    modifier = Modifier.size(36.dp)
                                ) {}

                                Surface(
                                    shape = OneUiTokens.PillShape,
                                    color = activeParsedColor,
                                    border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.8f)),
                                    modifier = Modifier.height(36.dp)
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.padding(horizontal = 12.dp)
                                    ) {
                                        Text(
                                            text = "#${customHexInput.take(6).uppercase(Locale.US)}",
                                            fontSize = 11.5.sp,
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

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Button(
                                onClick = {},
                                colors = ButtonDefaults.buttonColors(containerColor = activeParsedColor),
                                shape = OneUiTokens.PillShape,
                                modifier = Modifier.height(38.dp)
                            ) {
                                Text("Primary Theme Action", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                            }

                            Surface(
                                color = activeParsedColor.copy(alpha = 0.16f),
                                shape = OneUiTokens.PillShape,
                                border = BorderStroke(1.dp, activeParsedColor.copy(alpha = 0.4f))
                            ) {
                                Text(
                                    text = "POS Container Badge",
                                    color = activeParsedColor,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }

                // Card 2: Quick Palette Swatches
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = OneUiTokens.FocusBlockShape,
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Quick Palette Swatches",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            quickPalette.forEach { (hexStr, colorLabel) ->
                                val swatchColor = parseHexColor(hexStr)
                                val isSwatchSelected = customHexInput.equals(hexStr, ignoreCase = true)
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable {
                                            customHexInput = hexStr
                                            onCustomAccentHexChange(hexStr)
                                            onAccentChange(PosAccentOption.CUSTOM)
                                            onShowNotification("Applied custom accent color ($colorLabel #${hexStr.uppercase(Locale.US)})")
                                        }
                                        .padding(4.dp)
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = swatchColor,
                                        modifier = Modifier.size(40.dp),
                                        border = if (isSwatchSelected) BorderStroke(3.dp, MaterialTheme.colorScheme.primary) else null
                                    ) {
                                        if (isSwatchSelected) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    painter = painterResource("drawable/check.xml"),
                                                    contentDescription = null,
                                                    tint = Color.White,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = colorLabel,
                                        fontSize = 10.5.sp,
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
                    shape = OneUiTokens.FocusBlockShape,
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "RGB Sliders (Red: ${redVal.toInt()}, Green: ${greenVal.toInt()}, Blue: ${blueVal.toInt()})",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("R", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = PaletteRed, modifier = Modifier.width(16.dp))
                                Slider(
                                    value = redVal,
                                    onValueChange = {
                                        redVal = it
                                        applyRgbChange(it, greenVal, blueVal)
                                    },
                                    valueRange = 0f..255f,
                                    colors = SliderDefaults.colors(
                                        thumbColor = PaletteRed,
                                        activeTrackColor = PaletteRed,
                                        inactiveTrackColor = PaletteRed.copy(alpha = 0.18f)
                                    ),
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("G", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = PaletteGreen, modifier = Modifier.width(16.dp))
                                Slider(
                                    value = greenVal,
                                    onValueChange = {
                                        greenVal = it
                                        applyRgbChange(redVal, it, blueVal)
                                    },
                                    valueRange = 0f..255f,
                                    colors = SliderDefaults.colors(
                                        thumbColor = PaletteGreen,
                                        activeTrackColor = PaletteGreen,
                                        inactiveTrackColor = PaletteGreen.copy(alpha = 0.18f)
                                    ),
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("B", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2B6CB0), modifier = Modifier.width(16.dp))
                                Slider(
                                    value = blueVal,
                                    onValueChange = {
                                        blueVal = it
                                        applyRgbChange(redVal, greenVal, it)
                                    },
                                    valueRange = 0f..255f,
                                    colors = SliderDefaults.colors(
                                        thumbColor = Color(0xFF2B6CB0),
                                        activeTrackColor = Color(0xFF2B6CB0),
                                        inactiveTrackColor = Color(0xFF2B6CB0).copy(alpha = 0.18f)
                                    ),
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }

                // Card 4: Manual Hex Entry & Apply Accent Button
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = OneUiTokens.FocusBlockShape,
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Hex Code Entry",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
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
                                    }
                                },
                                label = { Text("Hex Code", fontSize = 12.sp) },
                                placeholder = { Text("e.g. 2F855A", fontSize = 12.sp) },
                                leadingIcon = { Text("#", fontWeight = FontWeight.Bold, fontSize = 14.sp) },
                                singleLine = true,
                                shape = OneUiTokens.PillShape,
                                textStyle = TextStyle(fontSize = 13.5.sp, fontWeight = FontWeight.Bold),
                                modifier = Modifier.weight(1.2f)
                            )

                            Button(
                                onClick = {
                                    val cleanHex = customHexInput.trim().removePrefix("#")
                                    if (cleanHex.isNotBlank()) {
                                        onCustomAccentHexChange(cleanHex)
                                        onAccentChange(PosAccentOption.CUSTOM)
                                        onShowNotification("Custom accent color applied (#${cleanHex.uppercase(Locale.US)})!")
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = activeParsedColor),
                                shape = OneUiTokens.PillShape,
                                modifier = Modifier.weight(1f).height(48.dp)
                            ) {
                                Text("Apply Color", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                // Bottom Primary Action Button: Save & Return to Appearance
                Button(
                    onClick = { settingsSubScreen = "APPEARANCE" },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    shape = OneUiTokens.PillShape,
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text(
                        text = "Save & Return to Appearance",
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
        "RECYCLE_BIN" -> {
            var selectedBinTab by remember { mutableStateOf("Products") }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        IconButton(onClick = { settingsSubScreen = "MAIN" }) {
                            Icon(
                                imageVector = Icons.Default.ArrowBack,
                                contentDescription = "Back",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                            modifier = Modifier.size(46.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Recycle Bin",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column {
                            Text(
                                text = "Recycle Bin",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Items remain here for 30 days before permanent deletion.",
                                fontSize = 12.5.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Button(
                        onClick = { onEmptyRecycleBin() },
                        colors = ButtonDefaults.buttonColors(containerColor = PaletteRed),
                        shape = OneUiTokens.PillShape,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Clear,
                            contentDescription = "Empty Bin",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Empty Bin", fontSize = 12.sp, color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val tabs = listOf(
                        "Products" to Icons.Default.ShoppingCart,
                        "Categories" to Icons.Default.List,
                        "Inventory" to Icons.Default.Build,
                        "Sales History" to Icons.Default.DateRange
                    )
                    tabs.forEach { (tab, iconVector) ->
                        val isSelected = selectedBinTab == tab
                        FilterChip(
                            selected = isSelected,
                            onClick = { selectedBinTab = tab },
                            leadingIcon = {
                                Icon(
                                    imageVector = iconVector,
                                    contentDescription = tab,
                                    tint = if (isSelected) Color.White else MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            label = {
                                Text(
                                    tab,
                                    fontSize = 13.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                )
                            },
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
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    when (selectedBinTab) {
                        "Products" -> {
                            if (deletedProducts.isEmpty()) {
                                item {
                                    Box(modifier = Modifier.fillMaxWidth().padding(48.dp), contentAlignment = Alignment.Center) {
                                        Text("No deleted products in Recycle Bin", color = Color.Gray, fontSize = 13.5.sp)
                                    }
                                }
                            } else {
                                itemsIndexed(deletedProducts, key = { idx, prod -> "del_prod_${prod.id}_${prod.name}_$idx" }) { _, prod ->
                                    Card(
                                        shape = OneUiTokens.FocusBlockShape,
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                                        modifier = Modifier.fillMaxWidth().clip(OneUiTokens.FocusBlockShape)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                                Text(prod.name, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = MaterialTheme.colorScheme.onSurface)
                                                Spacer(modifier = Modifier.height(2.dp))
                                                Text("${prod.category} — ₱${if (prod.hotPrice > 0) prod.hotPrice else prod.icedPrice}", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            }
                                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                                OutlinedButton(
                                                    onClick = { onRestoreProduct(prod) },
                                                    shape = OneUiTokens.PillShape,
                                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
                                                ) {
                                                    Icon(imageVector = Icons.Default.Refresh, contentDescription = "Restore", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(15.dp))
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Text("Restore", fontSize = 12.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                                                }
                                                Button(
                                                    onClick = { onPurgeProduct(prod) },
                                                    colors = ButtonDefaults.buttonColors(containerColor = PaletteRed),
                                                    shape = OneUiTokens.PillShape,
                                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                                ) {
                                                    Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete", tint = Color.White, modifier = Modifier.size(15.dp))
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Text("Delete", fontSize = 12.sp, color = Color.White, fontWeight = FontWeight.Bold)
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
                                        Text("No deleted categories in Recycle Bin", color = Color.Gray, fontSize = 13.5.sp)
                                    }
                                }
                            } else {
                                itemsIndexed(deletedCategories, key = { idx, cat -> "del_cat_${cat.id}_${cat.name}_$idx" }) { _, cat ->
                                    Card(
                                        shape = OneUiTokens.FocusBlockShape,
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                                        modifier = Modifier.fillMaxWidth().clip(OneUiTokens.FocusBlockShape)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(cat.name, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
                                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                                OutlinedButton(
                                                    onClick = { onRestoreCategory(cat) },
                                                    shape = OneUiTokens.PillShape,
                                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
                                                ) {
                                                    Icon(imageVector = Icons.Default.Refresh, contentDescription = "Restore", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(15.dp))
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Text("Restore", fontSize = 12.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                                                }
                                                Button(
                                                    onClick = { onPurgeCategory(cat) },
                                                    colors = ButtonDefaults.buttonColors(containerColor = PaletteRed),
                                                    shape = OneUiTokens.PillShape,
                                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                                ) {
                                                    Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete", tint = Color.White, modifier = Modifier.size(15.dp))
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Text("Delete", fontSize = 12.sp, color = Color.White, fontWeight = FontWeight.Bold)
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
                                        Text("No deleted inventory items in Recycle Bin", color = Color.Gray, fontSize = 13.5.sp)
                                    }
                                }
                            } else {
                                itemsIndexed(deletedMaterials, key = { idx, mat -> "del_mat_${mat.id}_${mat.name}_$idx" }) { _, mat ->
                                    Card(
                                        shape = OneUiTokens.FocusBlockShape,
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                                        modifier = Modifier.fillMaxWidth().clip(OneUiTokens.FocusBlockShape)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                                Text(mat.name, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = MaterialTheme.colorScheme.onSurface)
                                                Spacer(modifier = Modifier.height(2.dp))
                                                Text("${mat.stockQty} ${mat.unit} remaining", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            }
                                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                                OutlinedButton(
                                                    onClick = { onRestoreMaterial(mat) },
                                                    shape = OneUiTokens.PillShape,
                                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
                                                ) {
                                                    Icon(imageVector = Icons.Default.Refresh, contentDescription = "Restore", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(15.dp))
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Text("Restore", fontSize = 12.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                                                }
                                                Button(
                                                    onClick = { onPurgeMaterial(mat) },
                                                    colors = ButtonDefaults.buttonColors(containerColor = PaletteRed),
                                                    shape = OneUiTokens.PillShape,
                                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                                ) {
                                                    Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete", tint = Color.White, modifier = Modifier.size(15.dp))
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Text("Delete", fontSize = 12.sp, color = Color.White, fontWeight = FontWeight.Bold)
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
                                        Text("No deleted sales history in Recycle Bin", color = Color.Gray, fontSize = 13.5.sp)
                                    }
                                }
                            } else {
                                itemsIndexed(deletedOrders, key = { idx, order -> "del_ord_${order.id}_${order.timestamp}_$idx" }) { _, order ->
                                    Card(
                                        shape = OneUiTokens.FocusBlockShape,
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                                        modifier = Modifier.fillMaxWidth().clip(OneUiTokens.FocusBlockShape)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                                Text("${order.customerName} — ₱${order.total}", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = MaterialTheme.colorScheme.onSurface)
                                                Spacer(modifier = Modifier.height(2.dp))
                                                Text("${order.itemsSummary} (${order.timestamp})", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            }
                                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                                OutlinedButton(
                                                    onClick = { onRestoreOrder(order) },
                                                    shape = OneUiTokens.PillShape,
                                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
                                                ) {
                                                    Icon(imageVector = Icons.Default.Refresh, contentDescription = "Restore", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(15.dp))
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Text("Restore", fontSize = 12.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                                                }
                                                Button(
                                                    onClick = { onPurgeOrder(order) },
                                                    colors = ButtonDefaults.buttonColors(containerColor = PaletteRed),
                                                    shape = OneUiTokens.PillShape,
                                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                                ) {
                                                    Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete", tint = Color.White, modifier = Modifier.size(15.dp))
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Text("Delete", fontSize = 12.sp, color = Color.White, fontWeight = FontWeight.Bold)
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
                        .height(48.dp)
                        .shadow(elevation = 2.dp, shape = OneUiTokens.PillShape)
                ) {
                    Text("Done", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
        "ABOUT" -> {
            val (cloudStatusText, cloudStatusColor) = when {
                !cloudSyncEnabled -> "Disconnected (Sync Disabled)" to MaterialTheme.colorScheme.onSurfaceVariant
                isRealtimeConnected -> "Connected (Supabase Cloud)" to MaterialTheme.colorScheme.primary
                else -> "Connected (Supabase Local Sync)" to MaterialTheme.colorScheme.primary
            }

            val aboutScrollState = rememberScrollState()
            val aboutScope = rememberCoroutineScope()

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(aboutScrollState)
                    .touchAndMouseScrollable(aboutScrollState, coroutineScope = aboutScope)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { settingsSubScreen = "MAIN" }) {
                        Icon(
                            painter = painterResource("drawable/arrow_back_new.xml"),
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("About", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                }

                // Focus Block 1: Application Information
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = OneUiTokens.FocusBlockShape,
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Application Information", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                        Text("• Application Name: Infusion Café POS", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurface)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = OneUiTokens.PillShape
                            ) {
                                Text(
                                    text = "Version 6.0.6",
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                    softWrap = false
                                )
                            }
                        }

                        // Software Update Subpage Trigger Row (Single Clickable Element)
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                            shape = OneUiTokens.FocusBlockShape,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { settingsSubScreen = "SOFTWARE_UPDATE" }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Surface(
                                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                                        shape = OneUiTokens.PillShape
                                    ) {
                                        Icon(
                                            painter = painterResource("drawable/cloud_sync.xml"),
                                            contentDescription = "Cloud Update",
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier
                                                .padding(8.dp)
                                                .size(20.dp)
                                        )
                                    }
                                    Column {
                                        Text(
                                            text = "Check Cloud Update",
                                            fontSize = 13.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "Open update subpage to check & download online releases",
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                Icon(
                                    painter = painterResource("drawable/arrow_back_new.xml"),
                                    contentDescription = "Open Subpage",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                // Focus Block 2: Creator & Developer
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = OneUiTokens.FocusBlockShape,
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Creator & Developer", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                        Text("Jan Paul L. Bresenio", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    }
                }

                // Focus Block 3: System Details
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = OneUiTokens.FocusBlockShape,
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("System Details", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                        Text("• System Type: Point of Sale & Inventory Engine", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurface)
                        Text("• Terminal ID: ${terminalIdInput.ifBlank { "TERMINAL_01" }}", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurface)
                        Text("• Local Database: Connected (Local DB)", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.primary)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("• Cloud Database: ", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurface)
                            Text(cloudStatusText, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = cloudStatusColor)
                        }
                    }
                }

                // Focus Block 4: Support & Links
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = OneUiTokens.FocusBlockShape,
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Support & Links", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                        Text("• Contact: +639159316918", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurface)
                        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                            Text("• Terms of Service", fontSize = 12.5.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                            Text("• Privacy Policy", fontSize = 12.5.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Text(
                    text = "© 2026 Jan Paul L. Bresenio. All rights reserved.",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
                )

                Button(
                    onClick = { settingsSubScreen = "MAIN" },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    shape = OneUiTokens.PillShape,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text("Done", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
        "SOFTWARE_UPDATE" -> {
            val updateScrollState = rememberScrollState()
            val updateScope = rememberCoroutineScope()

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(updateScrollState)
                    .touchAndMouseScrollable(updateScrollState, coroutineScope = updateScope)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { settingsSubScreen = "ABOUT" }) {
                        Icon(
                            painter = painterResource("drawable/arrow_back_new.xml"),
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Software Update", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                }

                // Main Unified Software Update Hero Card
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = OneUiTokens.FocusBlockShape,
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
                            shape = CircleShape,
                            modifier = Modifier.size(64.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    painter = painterResource("drawable/cloud_sync.xml"),
                                    contentDescription = "Cloud Update",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(30.dp)
                                )
                            }
                        }

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "Infusion Café POS",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                shape = OneUiTokens.PillShape
                            ) {
                                Text(
                                    text = "v6.0.6 (Build 18)",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                )
                            }
                        }

                        // Status Banner
                        Surface(
                            color = PaletteGreen.copy(alpha = 0.12f),
                            shape = OneUiTokens.FocusBlockShape,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "✓ Your Software is Up to Date",
                                    fontSize = 14.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = PaletteGreen,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = "You are running the latest official build of Infusion Café POS.",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }

                        // Integrated Action Controls
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { onShowNotification("Your Infusion POS software is up to date! (v6.0.6)") },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                shape = OneUiTokens.PillShape,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(46.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        painter = painterResource("drawable/cloud_sync.xml"),
                                        contentDescription = "Check Updates",
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = "Check Cloud Update",
                                        fontSize = 13.5.sp,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            TextButton(
                                onClick = { onShowNotification("Local package selection opened.") },
                                modifier = Modifier.align(Alignment.CenterHorizontally)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        painter = painterResource("drawable/folder_open.xml"),
                                        contentDescription = "Browse Local APK",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "Browse Local APK Package",
                                        fontSize = 12.5.sp,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                }

                // Minimalist Release Highlights Card
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = OneUiTokens.FocusBlockShape,
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Release Highlights (v6.0.6)",
                            fontSize = 14.5.sp,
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
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Surface(
                                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
                                    shape = CircleShape,
                                    modifier = Modifier
                                        .padding(top = 6.dp)
                                        .size(6.dp)
                                ) {}
                                Text(
                                    text = item,
                                    fontSize = 12.5.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    lineHeight = 17.sp
                                )
                            }
                        }
                    }
                }

                // Minimalist System Info Card
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = OneUiTokens.FocusBlockShape,
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Update Specifications",
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(
                                "Channel" to "Production Stable",
                                "Package" to "com.example.infusion_pos",
                                "Arch" to "ARM64 Universal"
                            ).forEach { (label, value) ->
                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                    shape = OneUiTokens.PillShape,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(label, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Medium)
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(value, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                            }
                        }
                    }
                }

                Button(
                    onClick = { settingsSubScreen = "ABOUT" },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    shape = OneUiTokens.PillShape,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp)
                ) {
                    Text("Return to About", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
        else -> {
            val mainSettingsListState = rememberLazyListState()
            val mainSettingsScope = rememberCoroutineScope()
            var mainSettingsSearchQuery by remember { mutableStateOf("") }

            // Main Settings Navigation Hub Matching Android App Design
            LazyColumn(
                state = mainSettingsListState,
                modifier = Modifier
                    .fillMaxSize()
                    .touchAndMouseScrollable(mainSettingsListState, coroutineScope = mainSettingsScope)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    PosSearchBar(
                        query = mainSettingsSearchQuery,
                        onQueryChange = { mainSettingsSearchQuery = it },
                        placeholderText = "Search settings...",
                        uiScale = uiScale,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 2.dp)
                    )
                }

                // Helper composable for matching Android Settings item
                @Composable
                fun SettingsItemCard(
                    title: String,
                    subtitle: String,
                    iconPath: String,
                    iconColor: Color,
                    onClick: () -> Unit
                ) {
                    Card(
                        shape = OneUiTokens.FocusBlockShape,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(OneUiTokens.FocusBlockShape)
                            .clickable { onClick() }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Box(
                                    modifier = Modifier
                                        .size(42.dp)
                                        .background(iconColor.copy(alpha = 0.14f), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        painter = painterResource(iconPath),
                                        contentDescription = title,
                                        tint = iconColor,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(16.dp))
                                Column {
                                    Text(
                                        text = title,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = subtitle,
                                        fontSize = 12.5.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            Icon(
                                painter = painterResource("drawable/expand.xml"),
                                contentDescription = "Open",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                val trimmed = mainSettingsSearchQuery.trim()

                // 1. User Management
                if (trimmed.isBlank() || "User Management".contains(trimmed, ignoreCase = true) || "users staff accounts admin passwords role".contains(trimmed, ignoreCase = true)) {
                    item {
                        SettingsItemCard(
                            title = "User Management",
                            subtitle = "${usersList.size} active users",
                            iconPath = "drawable/user_management.xml",
                            iconColor = Color(0xFF00897B),
                            onClick = { settingsSubScreen = "USERS" }
                        )
                    }
                }

                // 2. Connections
                if (trimmed.isBlank() || "Connections".contains(trimmed, ignoreCase = true) || "wifi bluetooth thermal printer ip address cloud sync online".contains(trimmed, ignoreCase = true)) {
                    item {
                        val isCloudOn = cloudSyncEnabled
                        val printerLabel = if (printerConnectionType == "BLUETOOTH") "Bluetooth Printer" else "Wi-Fi Printer"
                        val cloudLabel = if (isCloudOn) "Cloud Sync ON" else "Cloud Sync OFF"
                        SettingsItemCard(
                            title = "Connections",
                            subtitle = "$printerLabel • $cloudLabel",
                            iconPath = "drawable/wifi.xml",
                            iconColor = Color(0xFF1E88E5),
                            onClick = { settingsSubScreen = "CONNECTIONS" }
                        )
                    }
                }

                // 3. Reports
                if (trimmed.isBlank() || "Reports".contains(trimmed, ignoreCase = true) || "export database excel pdf sales summary history backup".contains(trimmed, ignoreCase = true)) {
                    item {
                        SettingsItemCard(
                            title = "Reports",
                            subtitle = "Database backup & reports",
                            iconPath = "drawable/file_export.xml",
                            iconColor = Color(0xFF5E35B1),
                            onClick = { settingsSubScreen = "EXPORT" }
                        )
                    }
                }

                // 4. Product Management
                if (trimmed.isBlank() || "Product Management".contains(trimmed, ignoreCase = true) || "categories order items pricing menu products add product add category".contains(trimmed, ignoreCase = true)) {
                    item {
                        SettingsItemCard(
                            title = "Product Management",
                            subtitle = "${products.size} menu items & categories",
                            iconPath = "drawable/product_management.xml",
                            iconColor = Color(0xFFFB8C00),
                            onClick = { settingsSubScreen = "PRODUCT_HUB" }
                        )
                    }
                }

                // 5. Sound and Vibrations
                if (trimmed.isBlank() || "Sound and Vibrations".contains(trimmed, ignoreCase = true) || "sound vibrations chime audio ringtone volume haptic feedback cash register".contains(trimmed, ignoreCase = true)) {
                    item {
                        val soundStatus = if (soundEffectsEnabled) "Sound & Vibration ON" else "Sound & Vibration OFF"
                        SettingsItemCard(
                            title = "Sound and Vibrations",
                            subtitle = "System Default • $soundStatus",
                            iconPath = "drawable/volume_up.xml",
                            iconColor = Color(0xFF2E7D32),
                            onClick = { settingsSubScreen = "NOTIFICATION_SOUND" }
                        )
                    }
                }

                // 6. Appearance
                if (trimmed.isBlank() || "Appearance".contains(trimmed, ignoreCase = true) || "theme dark mode light mode ocean blue accent color font scale ui scale".contains(trimmed, ignoreCase = true)) {
                    item {
                        val isSystemDark = isSystemInDarkTheme()
                        val modeText = when (selectedMode) {
                            PosModeOption.DARK -> "Dark"
                            PosModeOption.LIGHT -> "Light"
                            PosModeOption.SYSTEM -> if (isSystemDark) "Device Default (Dark)" else "Device Default (Light)"
                        }
                        val accentText = selectedAccent.name.lowercase().split("_").joinToString(" ") { c -> c.replaceFirstChar { it.uppercase() } }
                        SettingsItemCard(
                            title = "Appearance",
                            subtitle = "$modeText • $accentText • Medium",
                            iconPath = "drawable/appearance.xml",
                            iconColor = Color(0xFFE91E63),
                            onClick = { settingsSubScreen = "APPEARANCE" }
                        )
                    }
                }

                // 7. Recycle Bin
                if (trimmed.isBlank() || "Recycle Bin".contains(trimmed, ignoreCase = true) || "deleted trash restore purge deleted categories deleted products".contains(trimmed, ignoreCase = true)) {
                    item {
                        SettingsItemCard(
                            title = "Recycle Bin",
                            subtitle = "Deleted items & categories",
                            iconPath = "drawable/delete.xml",
                            iconColor = Color(0xFFFFB300),
                            onClick = { settingsSubScreen = "RECYCLE_BIN" }
                        )
                    }
                }

                // 8. About
                if (trimmed.isBlank() || "About".contains(trimmed, ignoreCase = true) || "version software update updates infusion pos license app version".contains(trimmed, ignoreCase = true)) {
                    item {
                        SettingsItemCard(
                            title = "About",
                            subtitle = "Version 6.0.6",
                            iconPath = "drawable/about.xml",
                            iconColor = Color(0xFF546E7A),
                            onClick = { settingsSubScreen = "ABOUT" }
                        )
                    }
                }
            }
        }
    }
    }

    // Modal: Add User
    if (showAddUserDialog) {
        var userIn by remember { mutableStateOf("") }
        var fullIn by remember { mutableStateOf("") }
        var passIn by remember { mutableStateOf("") }
        var roleIn by remember { mutableStateOf("Cashier") }

        AlertDialog(
            onDismissRequest = { showAddUserDialog = false },
            title = { Text("Add New System User", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = userIn, onValueChange = { userIn = it }, label = { Text("Username") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = fullIn, onValueChange = { fullIn = it }, label = { Text("Full Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = passIn, onValueChange = { passIn = it }, label = { Text("Password") }, visualTransformation = PasswordVisualTransformation(), singleLine = true, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Cashier", "Admin").forEach { r ->
                            FilterChip(
                                selected = roleIn == r,
                                onClick = { roleIn = r },
                                label = { Text(r) }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (userIn.isNotBlank() && fullIn.isNotBlank()) {
                            onAddUser(User(0, userIn.trim(), roleIn, fullIn.trim()), passIn)
                            showAddUserDialog = false
                        }
                    }
                ) { Text("Create User") }
            },
            dismissButton = { TextButton(onClick = { showAddUserDialog = false }) { Text("Cancel") } }
        )
    }

    // Modal: Edit User
    editingUser?.let { u ->
        var userIn by remember(u) { mutableStateOf(u.username) }
        var fullIn by remember(u) { mutableStateOf(u.fullName) }
        var roleIn by remember(u) { mutableStateOf(u.role) }

        AlertDialog(
            onDismissRequest = { editingUser = null },
            title = { Text("Edit User Account", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = userIn, onValueChange = { userIn = it }, label = { Text("Username") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = fullIn, onValueChange = { fullIn = it }, label = { Text("Full Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Cashier", "Admin").forEach { r ->
                            FilterChip(
                                selected = roleIn == r,
                                onClick = { roleIn = r },
                                label = { Text(r) }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (userIn.isNotBlank() && fullIn.isNotBlank()) {
                            onUpdateUser(u.copy(username = userIn.trim(), fullName = fullIn.trim(), role = roleIn))
                            editingUser = null
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PaletteAmber)
                ) { Text("Save Changes", fontWeight = FontWeight.Bold, color = Color.White) }
            },
            dismissButton = { TextButton(onClick = { editingUser = null }) { Text("Cancel") } }
        )
    }

    // Modal: Edit Category
    editingCategory?.let { cat ->
        var catNameIn by remember(cat) { mutableStateOf(cat.name) }
        AlertDialog(
            onDismissRequest = { editingCategory = null },
            title = { Text("Edit Category", fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = catNameIn,
                    onValueChange = { catNameIn = it },
                    label = { Text("Category Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (catNameIn.isNotBlank()) {
                            onUpdateCategory(cat.id, catNameIn.trim())
                            editingCategory = null
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PaletteAmber)
                ) { Text("Save Changes", fontWeight = FontWeight.Bold, color = Color.White) }
            },
            dismissButton = { TextButton(onClick = { editingCategory = null }) { Text("Cancel") } }
        )
    }

    // Modal: Add Category
    if (showAddCategoryDialog) {
        var catIn by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddCategoryDialog = false },
            title = { Text("Add Category", fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(value = catIn, onValueChange = { catIn = it }, label = { Text("Category Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (catIn.isNotBlank()) {
                            onAddCategory(catIn.trim())
                            showAddCategoryDialog = false
                        }
                    }
                ) { Text("Save Category") }
            },
            dismissButton = { TextButton(onClick = { showAddCategoryDialog = false }) { Text("Cancel") } }
        )
    }

    // Modal: Add Product
    if (showAddProductDialog) {
        var prodName by remember { mutableStateOf("") }
        var prodCat by remember { mutableStateOf(categories.firstOrNull()?.name ?: "Coffee") }
        var hotP by remember { mutableStateOf("100.0") }
        var icedP by remember { mutableStateOf("120.0") }

        AlertDialog(
            onDismissRequest = { showAddProductDialog = false },
            title = { Text("Add Product to Menu", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = prodName, onValueChange = { prodName = it }, label = { Text("Product Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = prodCat, onValueChange = { prodCat = it }, label = { Text("Category") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(value = hotP, onValueChange = { hotP = it }, label = { Text("Hot Price (₱)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                        OutlinedTextField(value = icedP, onValueChange = { icedP = it }, label = { Text("Iced Price (₱)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (prodName.isNotBlank()) {
                            onAddProduct(
                                prodName.trim(),
                                prodCat.trim(),
                                hotP.toDoubleOrNull() ?: 100.0,
                                icedP.toDoubleOrNull() ?: 120.0
                            )
                            showAddProductDialog = false
                        }
                    }
                ) { Text("Save Product") }
            },
            dismissButton = { TextButton(onClick = { showAddProductDialog = false }) { Text("Cancel") } }
        )
    }

    // Modal: Edit Product
    editingProduct?.let { prod ->
        var editName by remember(prod) { mutableStateOf(prod.name) }
        var editCat by remember(prod) { mutableStateOf(prod.category) }
        var editHotP by remember(prod) { mutableStateOf(if (prod.hotPrice > 0) prod.hotPrice.toString() else "") }
        var editIcedP by remember(prod) { mutableStateOf(if (prod.icedPrice > 0) prod.icedPrice.toString() else "") }

        AlertDialog(
            onDismissRequest = { editingProduct = null },
            title = { Text("Edit Product - ${prod.name}", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = editName,
                        onValueChange = { editName = it },
                        label = { Text("Product Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = editCat,
                        onValueChange = { editCat = it },
                        label = { Text("Category") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(
                            value = editHotP,
                            onValueChange = { editHotP = it },
                            label = { Text("Hot Price (₱)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = editIcedP,
                            onValueChange = { editIcedP = it },
                            label = { Text("Iced / Single Price (₱)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (editName.isNotBlank()) {
                            val hp = editHotP.toDoubleOrNull() ?: prod.hotPrice
                            val ip = editIcedP.toDoubleOrNull() ?: prod.icedPrice
                            onUpdateProduct(prod.id, editName.trim(), editCat.trim(), hp, ip)
                            editingProduct = null
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PaletteAmber)
                ) { Text("Save Changes", fontWeight = FontWeight.Bold, color = Color.White) }
            },
            dismissButton = {
                TextButton(onClick = { editingProduct = null }) { Text("Cancel") }
            }
        )
    }

    // Modal: Delete Category Confirmation (Soft Delete -> Recycle Bin)
    pendingDeleteCategory?.let { cat ->
        AlertDialog(
            onDismissRequest = { pendingDeleteCategory = null },
            shape = OneUiTokens.FocusBlockShape,
            title = { Text("Move to Recycle Bin?", fontWeight = FontWeight.Bold) },
            text = {
                Text("Are you sure you want to move category \"${cat.name}\" to the Recycle Bin? Products under this category will become 'Uncategorized'. You can restore it later from Settings → Recycle Bin.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteCategory(cat.id)
                        pendingDeleteCategory = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PaletteRed),
                    shape = OneUiTokens.PillShape
                ) { Text("Move to Bin", color = Color.White, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteCategory = null }) { Text("Cancel") }
            }
        )
    }

    // Modal: Delete Product Confirmation (Soft Delete -> Recycle Bin)
    pendingDeleteProduct?.let { prod ->
        AlertDialog(
            onDismissRequest = { pendingDeleteProduct = null },
            shape = OneUiTokens.FocusBlockShape,
            title = { Text("Move to Recycle Bin?", fontWeight = FontWeight.Bold) },
            text = {
                Text("Are you sure you want to move \"${prod.name}\" to the Recycle Bin? You can restore it later from Settings → Recycle Bin.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteProduct(prod.id)
                        pendingDeleteProduct = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PaletteRed),
                    shape = OneUiTokens.PillShape
                ) { Text("Move to Bin", color = Color.White, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteProduct = null }) { Text("Cancel") }
            }
        )
    }

    // Modal: Delete User Confirmation
    pendingDeleteUser?.let { u ->
        AlertDialog(
            onDismissRequest = { pendingDeleteUser = null },
            shape = OneUiTokens.FocusBlockShape,
            title = { Text("Delete User Account?", fontWeight = FontWeight.Bold) },
            text = {
                Text("Are you sure you want to delete staff account '${u.fullName}' (@${u.username})?")
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteUser(u.id)
                        pendingDeleteUser = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PaletteRed),
                    shape = OneUiTokens.PillShape
                ) { Text("Delete User", color = Color.White, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteUser = null }) { Text("Cancel") }
            }
        )
    }

    // Modal: Time Picker Dialog for Automatic Backup Execution Time
    if (showTimePickerDialog) {
        AlertDialog(
            onDismissRequest = { showTimePickerDialog = false },
            shape = OneUiTokens.FocusBlockShape,
            title = { Text("Pick Scheduled Backup Time", fontWeight = FontWeight.Bold) },
            text = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = backupTimeHour,
                        onValueChange = { if (it.length <= 2) backupTimeHour = it.filter { c -> c.isDigit() } },
                        label = { Text("Hour (00-23)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = backupTimeMinute,
                        onValueChange = { if (it.length <= 2) backupTimeMinute = it.filter { c -> c.isDigit() } },
                        label = { Text("Minute (00-59)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val h = (backupTimeHour.toIntOrNull() ?: 4).coerceIn(0, 23)
                        val m = (backupTimeMinute.toIntOrNull() ?: 10).coerceIn(0, 59)
                        backupTimeHour = h.toString().padStart(2, '0')
                        backupTimeMinute = m.toString().padStart(2, '0')
                        showTimePickerDialog = false
                        onShowNotification("Updated backup schedule time to ${backupTimeHour}:${backupTimeMinute}!")
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    shape = OneUiTokens.PillShape
                ) { Text("Set Time", fontWeight = FontWeight.Bold, color = Color.White) }
            },
            dismissButton = {
                TextButton(onClick = { showTimePickerDialog = false }) { Text("Cancel") }
            }
        )
    }
}
