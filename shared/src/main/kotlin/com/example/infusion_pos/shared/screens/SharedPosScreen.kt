package com.example.infusion_pos.shared.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.horizontalScroll
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import com.example.infusion_pos.shared.components.OneUiPillButton
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch
import com.example.infusion_pos.shared.sync.DesktopFirestoreRealtime
import com.example.infusion_pos.shared.sync.DesktopFirestoreSync
import com.example.infusion_pos.shared.sync.DesktopLocalStore
import com.example.infusion_pos.shared.sync.DesktopPosSnapshot
import com.example.infusion_pos.shared.sync.RealtimeCallbacks
import java.text.SimpleDateFormat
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

val defaultSampleCategories = listOf(
    CategoryItem(1, "Classic Coffee", 1),
    CategoryItem(2, "Non-Coffee", 2),
    CategoryItem(3, "Signature Infusions", 3),
    CategoryItem(4, "Botanical Brews", 4),
    CategoryItem(5, "All-Day Breakfast", 5),
    CategoryItem(6, "Pasta Specials", 6),
    CategoryItem(7, "Mains & Sandwiches", 7),
    CategoryItem(8, "Savory Snacks", 8),
    CategoryItem(9, "Add-on Extras", 9)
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
    Product(52, "Pancake", "Add-on Extras", 0.0, 60.0)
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
    if (finalDue <= 0.0) return listOf(20.0, 50.0, 100.0, 500.0, 1000.0)

    val list = mutableListOf<Double>()
    list.add(finalDue)

    val standardDenominations = listOf(
        20.0, 50.0, 100.0, 150.0, 200.0, 250.0, 300.0, 400.0, 500.0, 600.0, 700.0, 800.0, 900.0, 1000.0
    )

    for (bill in standardDenominations) {
        if (bill > finalDue + 0.01 && !list.contains(bill)) {
            list.add(bill)
        }
    }

    val ceil100 = kotlin.math.ceil(finalDue / 100.0) * 100.0
    val ceil500 = kotlin.math.ceil(finalDue / 500.0) * 500.0
    val ceil1000 = kotlin.math.ceil(finalDue / 1000.0) * 1000.0
    val next1000 = kotlin.math.ceil((finalDue + 1.0) / 1000.0) * 1000.0
    val next2000 = kotlin.math.ceil((finalDue + 1.0) / 2000.0) * 2000.0

    val dynamicCandidates = listOf(
        ceil100, ceil500, ceil1000, ceil1000 + 500.0, next1000, next1000 + 500.0, next2000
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

    return result.take(8)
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
    var enablePastelTileAccents by remember { mutableStateOf(true) }
    var selectedTab by remember { mutableIntStateOf(0) }
    var uiScale by remember { mutableFloatStateOf(savedSnapshot.uiScale) }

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
        DesktopLocalStore.save(
            DesktopPosSnapshot(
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
                uiScale = uiScale
            )
        )
    }

    var selectedVariantProduct by remember { mutableStateOf<Product?>(null) }
    var showPayDialog by remember { mutableStateOf(false) }
    var showSaveDialog by remember { mutableStateOf(false) }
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
                    if (System.currentTimeMillis() >= inFlightThemeUntil && myCloudUser.themeAccent.isNotBlank()) {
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
                    isRealtimeConnected = connected
                    realtimeStatusError = err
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
        "Inventory",
        "Recipe BOM",
        "Order History",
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

    InfusionTheme(
        accentOption = selectedAccent,
        modeOption = selectedMode,
        customAccentHex = customAccentHex
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            val user = activeUserSession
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
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f, fill = false)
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
                                            2 -> "drawable/inventory.xml"
                                            3 -> "drawable/menu_book.xml"
                                            4 -> "drawable/history.xml"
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

                            Spacer(modifier = Modifier.width(12.dp))

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "${user.fullName} (${user.role})",
                                    color = Color.White,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Button(
                                    onClick = {
                                        activeUserSession = null
                                        onLogout()
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = PaletteRed),
                                    shape = RoundedCornerShape(6.dp),
                                    modifier = Modifier.height(34.dp)
                                ) {
                                    Text("Logout", fontSize = 12.sp, color = Color.White, fontWeight = FontWeight.Bold)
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
                    when (selectedTab) {
                        0 -> PosCheckoutTab(
                            productList = productsList,
                            cartItems = cartItems,
                            uiScale = uiScale,
                            selectedAccent = selectedAccent,
                            selectedMode = selectedMode,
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
                                    showSaveDialog = true
                                } else {
                                    notificationMessage = "Add items to cart before saving a tab!"
                                }
                            },
                            onPayClick = {
                                if (cartItems.isNotEmpty()) {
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
                        2 -> SharedInventoryView(
                            rawMaterials = rawMaterials,
                            onAddMaterial = { name, category, stock, unit, cost, minAlert ->
                                val newId = (rawMaterials.maxOfOrNull { it.id } ?: 0) + 1
                                val sku = "RAW_ITEM_$newId"
                                val newItem = RawMaterialItem(newId, name, stock, unit, minAlert, category, cost, sku)
                                rawMaterials.add(newItem)
                                dirtyInventoryIds.add(newId)
                                saveLocalSnapshot()
                                notificationMessage = "Added inventory material '$name'!"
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
                            onUpdateMaterial = { id, name, category, stock, unit, cost, minAlert ->
                                val idx = rawMaterials.indexOfFirst { it.id == id }
                                if (idx >= 0) {
                                    val old = rawMaterials[idx]
                                    val updatedItem = old.copy(
                                        name = name,
                                        category = category,
                                        stockQty = stock,
                                        unit = unit,
                                        costPrice = cost,
                                        minStockAlert = minAlert
                                    )
                                    rawMaterials[idx] = updatedItem
                                    dirtyInventoryIds.add(id)
                                    saveLocalSnapshot()
                                    notificationMessage = "Updated inventory material '$name'!"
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
                        3 -> SharedRecipeBomView(
                            products = productsList,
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
                        4 -> SharedOrdersHistoryView(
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

        // Hot vs Iced Variant Selection Modal Dialog
        selectedVariantProduct?.let { product ->
            AlertDialog(
                onDismissRequest = { selectedVariantProduct = null },
                title = {
                    Text("Select Drink Variant", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                },
                text = {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            "Choose Hot or Iced variant for ${product.name}:",
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )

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
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.weight(1f).height(50.dp)
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("HOT", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color.White)
                                    Text("₱${product.hotPrice.toInt()}", fontSize = 13.sp, color = Color.White.copy(alpha = 0.9f))
                                }
                            }

                            Button(
                                onClick = {
                                    addProductToCart(product, "Iced", product.icedPrice)
                                    selectedVariantProduct = null
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.weight(1f).height(50.dp)
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("ICED", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color.White)
                                    Text("₱${product.icedPrice.toInt()}", fontSize = 13.sp, color = Color.White.copy(alpha = 0.9f))
                                }
                            }
                        }
                    }
                },
                confirmButton = {},
                dismissButton = {
                    TextButton(onClick = { selectedVariantProduct = null }) {
                        Text("Cancel", fontSize = 13.sp)
                    }
                }
            )
        }

        // Full Touch-Optimized POS Checkout & Payment Popup Modal
        if (showPayDialog) {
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
                onDismissRequest = { showPayDialog = false },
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
                                        onClick = { selectedPaymentMethod = method },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
                                        ),
                                        shape = RoundedCornerShape(6.dp),
                                        contentPadding = PaddingValues(2.dp),
                                        modifier = Modifier.weight(1f).height(40.dp)
                                    ) {
                                        Text(method, fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface)
                                    }
                                }
                            }
                        }

                        // Touch Cash Tendered, Dynamic Quick Cash & On-Screen Touch Numpad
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
                                            onValueChange = { cashTenderedInput = it },
                                            label = { Text("Cash Tendered (₱)", fontSize = 11.sp) },
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                            singleLine = true,
                                            modifier = Modifier.weight(1f)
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
                                    Text("Dynamic Quick Cash Bills:", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
                                                        shape = RoundedCornerShape(6.dp),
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

                                    HorizontalDivider(thickness = 0.5.dp, color = Color.LightGray)

                                    // On-Screen Touch Numpad
                                    Text("Touch Keypad Input:", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
                },
                confirmButton = {
                    Button(
                        onClick = {
                            val seniorMsg = if (isSeniorDiscountApplied) " [Senior 20% Discount Applied: -₱${String.format("%.2f", seniorDiscountAmount)}]" else ""
                            notificationMessage = "Payment Successful! Order Completed ($selectedPaymentMethod). Change: ₱${String.format("%.2f", maxOf(0.0, change))}$seniorMsg"

                            val newOrderId = (orderHistoryList.maxOfOrNull { it.id } ?: 1000) + 1
                            val summary = cartItems.joinToString(", ") { "${it.qty}x ${it.name} (${it.variant})" }
                            val currentTs = SimpleDateFormat("yyyy-MM-dd hh:mm a", Locale.US).format(Date())
                            val feeCalc = SharedPaymentFeeCalculator.calculateFee(finalTotalDue, selectedPaymentMethod)
                            val completedOrder = OrderHistoryItem(
                                id = newOrderId,
                                customerName = customerNameInput.ifBlank { "Walk-in Customer" },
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
                        shape = RoundedCornerShape(6.dp),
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

            AlertDialog(
                onDismissRequest = { showSaveDialog = false },
                title = { Text("Save Pending Tab") },
                text = {
                    Column {
                        Text("Enter customer or table name to save this tab (₱${cartTotal.toInt()}):")
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedTextField(
                            value = customerNameInput,
                            onValueChange = { customerNameInput = it },
                            label = { Text("Customer / Table Name") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (customerNameInput.isNotBlank()) {
                                val newId = (pendingOrders.maxOfOrNull { it.id } ?: 0) + 1
                                val timeStr = SimpleDateFormat("hh:mm a", Locale.US).format(Date())
                                val newOrder = PendingOrder(
                                    id = newId,
                                    customerName = customerNameInput.trim(),
                                    timestamp = timeStr,
                                    rawCart = rawCartString,
                                    totalAmount = cartTotal,
                                    cashierName = user?.fullName ?: "Admin"
                                )
                                pendingOrders.add(0, newOrder)
                                notificationMessage = "Pending tab saved for '${customerNameInput.trim()}'!"
                                coroutineScope.launch {
                                    DesktopFirestoreSync.syncPendingOrderToFirestore(newOrder, user?.fullName ?: "Admin", storeIdInput, apiKeyInput, serverBaseUrlInput)
                                    com.example.infusion_pos.shared.sync.DesktopOrderBroadcastManager.sendOrderBroadcast(newOrder)
                                }
                                cartItems.clear()
                                customerNameInput = ""
                                showSaveDialog = false
                            }
                        },
                        enabled = customerNameInput.isNotBlank()
                    ) {
                        Text("Save Tab")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showSaveDialog = false }) {
                        Text("Cancel")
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
fun InfusionCafeLogoHeader(modifier: Modifier = Modifier) {
    Icon(
        painter = painterResource("drawable/infusion_cafe_logo.xml"),
        contentDescription = "Infusion Cafe Logo",
        tint = Color.Unspecified,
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
            .background(Color(0xFFEFF1F3)),
        contentAlignment = Alignment.Center
    ) {
        Card(
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, Color(0xFFE5E7EB)),
            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
            modifier = Modifier
                .widthIn(max = 420.dp)
                .fillMaxWidth(0.9f)
                .padding(20.dp)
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
                    color = Color(0xFF4B5563),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(2.dp))

                errorMessage?.let { errorText ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE)),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, PaletteRed.copy(alpha = 0.3f)),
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
                    placeholder = { Text("Username", color = Color(0xFF9CA3AF), fontSize = 14.sp) },
                    leadingIcon = {
                        Icon(
                            painter = painterResource("drawable/person.xml"),
                            contentDescription = "User",
                            tint = Color(0xFF6B7280),
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    singleLine = true,
                    enabled = !isLoading,
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedBorderColor = Color(0xFFD1D5DB),
                        focusedBorderColor = Color(0xFF287D55)
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    shape = CircleShape
                )

                OutlinedTextField(
                    value = passwordInput,
                    onValueChange = {
                        passwordInput = it
                        if (errorMessage != null) errorMessage = null
                    },
                    placeholder = { Text("Password", color = Color(0xFF9CA3AF), fontSize = 14.sp) },
                    leadingIcon = {
                        Icon(
                            painter = painterResource("drawable/lock.xml"),
                            contentDescription = "Lock",
                            tint = Color(0xFF6B7280),
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    trailingIcon = {
                        IconButton(onClick = { isPasswordVisible = !isPasswordVisible }) {
                            Icon(
                                painter = painterResource(if (isPasswordVisible) "drawable/visibility_off.xml" else "drawable/visibility.xml"),
                                contentDescription = "Toggle password visibility",
                                tint = Color(0xFF6B7280),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    },
                    singleLine = true,
                    enabled = !isLoading,
                    visualTransformation = if (isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedBorderColor = Color(0xFFD1D5DB),
                        focusedBorderColor = Color(0xFF287D55)
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    shape = CircleShape
                )

                Spacer(modifier = Modifier.height(4.dp))

                Button(
                    onClick = { attemptLogin() },
                    enabled = !isLoading,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF287D55)),
                    shape = CircleShape,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    Text(
                        text = "LOGIN",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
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
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .background(MaterialTheme.colorScheme.primary, CircleShape)
                        )
                        Text(
                            text = "${pendingOrders.size} ${if (pendingOrders.size == 1) "Order Pending" else "Orders Pending"}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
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

            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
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
                                    fontSize = 15.5.sp,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f).padding(end = 8.dp),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )

                                Text(
                                    text = "₱${String.format(Locale.US, "%.2f", order.totalAmount)}",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.5.sp,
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
                                                fontSize = 12.5.sp,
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
                                    fontSize = 12.5.sp,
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
                                        Text("Cancel", fontSize = 12.5.sp, color = Color.White, fontWeight = FontWeight.Bold)
                                    }

                                    // 2. Edit Button (Amber)
                                    Button(
                                        onClick = { onLoadPendingOrder(order) },
                                        colors = ButtonDefaults.buttonColors(containerColor = PaletteAmber),
                                        shape = OneUiTokens.PillShape,
                                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                                        modifier = Modifier.height(38.dp)
                                    ) {
                                        Text("Edit", fontSize = 12.5.sp, color = Color.White, fontWeight = FontWeight.Bold)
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

@Composable
fun SharedInventoryView(
    rawMaterials: List<RawMaterialItem>,
    onAddMaterial: (name: String, category: String, stock: Double, unit: String, cost: Double, minAlert: Double) -> Unit,
    onUpdateMaterial: (id: Int, name: String, category: String, stock: Double, unit: String, cost: Double, minAlert: Double) -> Unit,
    onRestockMaterial: (id: Int, addQty: Double) -> Unit,
    onDeleteMaterial: (id: Int) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilterPill by remember { mutableStateOf("All Items") }

    var showAddDialog by remember { mutableStateOf(false) }
    var editingMaterial by remember { mutableStateOf<RawMaterialItem?>(null) }
    var restockingMaterial by remember { mutableStateOf<RawMaterialItem?>(null) }
    var pendingDeleteMaterial by remember { mutableStateOf<RawMaterialItem?>(null) }

    val categories = remember(rawMaterials) {
        (listOf("All Items", "Low/Out of Stock") + rawMaterials.map { it.category }).distinct()
    }

    val filteredMaterials = remember(rawMaterials, searchQuery, selectedFilterPill) {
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
        list
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Top Header Row with Title & Add Item Button
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Inventory",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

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
                Text("+ Add Item", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color.White)
            }
        }

        // Search Bar Spanning Width
        PosSearchBar(
            query = searchQuery,
            onQueryChange = { searchQuery = it },
            placeholderText = "Search SKU, item name, or category...",
            uiScale = 1.0f,
            modifier = Modifier.fillMaxWidth()
        )

        // Category Filter Chips
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(categories) { cat ->
                val isSel = selectedFilterPill == cat
                Surface(
                    onClick = { selectedFilterPill = cat },
                    shape = OneUiTokens.PillShape,
                    color = if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Text(
                        text = cat,
                        fontSize = 12.sp,
                        fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                        color = if (isSel) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                    )
                }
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
                        Text("SKU / Item ID", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, modifier = Modifier.weight(1.0f))
                        Text("Item Name", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, modifier = Modifier.weight(1.4f))
                        Text("Category", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, modifier = Modifier.weight(1.3f))
                        Text("Unit", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, modifier = Modifier.weight(0.6f))
                        Text("Current Stock", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, modifier = Modifier.weight(1.0f))
                        Text("Reorder Threshold", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, modifier = Modifier.weight(1.2f))
                        Text("Unit Cost", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, modifier = Modifier.weight(1.0f))
                        Text("Status", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, modifier = Modifier.weight(1.1f))
                        Text("Actions", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, modifier = Modifier.weight(1.0f))
                    }
                }

                HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant)

                if (filteredMaterials.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("No inventory items found.", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                } else {
                    LazyColumn(modifier = Modifier.fillMaxSize()) {
                        items(
                            items = filteredMaterials,
                            key = { mat -> mat.id },
                            contentType = { "inventory_table_row" }
                        ) { mat ->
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
                                        modifier = Modifier.weight(1.0f)
                                    )

                                    // Item Name
                                    Text(
                                        text = mat.name,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.weight(1.4f)
                                    )

                                    // Category
                                    Box(modifier = Modifier.weight(1.3f)) {
                                        Surface(
                                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                            shape = OneUiTokens.PillShape
                                        ) {
                                            Text(
                                                text = "${mat.category} ›",
                                                fontSize = 11.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                            )
                                        }
                                    }

                                    // Unit
                                    Text(
                                        text = mat.unit,
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.weight(0.6f)
                                    )

                                    // Current Stock
                                    Text(
                                        text = formattedStock,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isOut || isLow) PaletteRed else MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.weight(1.0f)
                                    )

                                    // Reorder Threshold
                                    Text(
                                        text = formattedThreshold,
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.weight(1.2f)
                                    )

                                    // Unit Cost
                                    Text(
                                        text = formattedCost,
                                        fontSize = 12.5.sp,
                                        fontWeight = if (mat.costPrice > 0.0) FontWeight.Bold else FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.weight(1.0f)
                                    )

                                    // Status Badge
                                    Box(modifier = Modifier.weight(1.1f)) {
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
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                            )
                                        }
                                    }

                                    // Actions (Restock + Edit + Delete)
                                    Row(
                                        modifier = Modifier.weight(1.0f),
                                        horizontalArrangement = Arrangement.spacedBy(2.dp),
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
        var unit by remember { mutableStateOf("g") }
        var cost by remember { mutableStateOf("0.0") }
        var minAlert by remember { mutableStateOf("10.0") }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Add Inventory Material", fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Material Name") }, singleLine = true)
                    OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("Category") }, singleLine = true)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(value = stock, onValueChange = { stock = it }, label = { Text("Initial Stock") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                        OutlinedTextField(value = unit, onValueChange = { unit = it }, label = { Text("Unit (g, ml, pcs)") }, modifier = Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(value = cost, onValueChange = { cost = it }, label = { Text("Cost Price (₱)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                        OutlinedTextField(value = minAlert, onValueChange = { minAlert = it }, label = { Text("Min Alert Level") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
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
                                minAlert.toDoubleOrNull() ?: 10.0
                            )
                            showAddDialog = false
                        }
                    }
                ) { Text("Save Material") }
            },
            dismissButton = { TextButton(onClick = { showAddDialog = false }) { Text("Cancel") } }
        )
    }

    // Modal: Edit Material
    editingMaterial?.let { mat ->
        var name by remember { mutableStateOf(mat.name) }
        var category by remember { mutableStateOf(mat.category) }
        var stock by remember { mutableStateOf(mat.stockQty.toString()) }
        var unit by remember { mutableStateOf(mat.unit) }
        var cost by remember { mutableStateOf(mat.costPrice.toString()) }
        var minAlert by remember { mutableStateOf(mat.minStockAlert.toString()) }

        AlertDialog(
            onDismissRequest = { editingMaterial = null },
            title = { Text("Edit Material: ${mat.name}", fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Material Name") }, singleLine = true)
                    OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("Category") }, singleLine = true)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(value = stock, onValueChange = { stock = it }, label = { Text("Stock Qty") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                        OutlinedTextField(value = unit, onValueChange = { unit = it }, label = { Text("Unit") }, modifier = Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(value = cost, onValueChange = { cost = it }, label = { Text("Cost Price (₱)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                        OutlinedTextField(value = minAlert, onValueChange = { minAlert = it }, label = { Text("Min Alert Level") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateMaterial(
                            mat.id,
                            name.trim(),
                            category.trim(),
                            stock.toDoubleOrNull() ?: mat.stockQty,
                            unit.trim(),
                            cost.toDoubleOrNull() ?: mat.costPrice,
                            minAlert.toDoubleOrNull() ?: mat.minStockAlert
                        )
                        editingMaterial = null
                    }
                ) { Text("Update") }
            },
            dismissButton = { TextButton(onClick = { editingMaterial = null }) { Text("Cancel") } }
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

@Composable
fun SharedRecipeBomView(
    products: List<Product>,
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

    val bomCategoryOptions = remember(products) {
        listOf("All") + products.map { it.category }.distinct()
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

    val configuredProductsCount = remember(products, recipeBOMList) {
        products.count { prod -> recipeBOMList.any { it.productId == prod.id } }
    }

    val groupedProducts = remember(filteredProducts) { filteredProducts.groupBy { it.category }.toList() }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        PosSearchBar(
            query = searchQuery,
            onQueryChange = { searchQuery = it },
            placeholderText = "Search recipe products or ingredients...",
            uiScale = 1.0f,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Category Filter Chips Row
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(bomCategoryOptions) { catName ->
                val isSel = selectedCategoryFilter == catName
                Surface(
                    onClick = { selectedCategoryFilter = catName },
                    shape = OneUiTokens.PillShape,
                    color = if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Text(
                        text = catName,
                        fontSize = 12.sp,
                        fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                        color = if (isSel) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Recipe Coverage Summary Banner
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Recipe Bill of Materials (BOM) Overview", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                    Text("$configuredProductsCount of ${products.size} Products Configured • ${recipeBOMList.size} Total Ingredient Mappings", fontSize = 12.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }

                Surface(
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = "${(configuredProductsCount * 100 / maxOf(1, products.size))}% COVERED",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (groupedProducts.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No matching products or recipes found.", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(
                    items = groupedProducts,
                    key = { (categoryName, _) -> categoryName },
                    contentType = { "bom_product_group" }
                ) { (categoryName, catProducts) ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(categoryName, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                            Spacer(modifier = Modifier.height(8.dp))

                            catProducts.forEach { prod ->
                                val prodIngredients = recipeBOMList.filter { it.productId == prod.id }
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    border = BorderStroke(0.5.dp, Color.LightGray)
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(prod.name, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = MaterialTheme.colorScheme.onSurface)
                                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                Button(
                                                    onClick = { selectedProductForAdd = prod },
                                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                                    shape = RoundedCornerShape(4.dp),
                                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                                    modifier = Modifier.height(34.dp)
                                                ) {
                                                    Text("+ Add Ingredient", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                                                }
                                                if (prodIngredients.isNotEmpty()) {
                                                    Button(
                                                        onClick = { pendingDeleteRecipeForProduct = prod },
                                                        colors = ButtonDefaults.buttonColors(containerColor = PaletteRed),
                                                        shape = RoundedCornerShape(4.dp),
                                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                                        modifier = Modifier.height(34.dp)
                                                    ) {
                                                        Text("Clear All", fontSize = 11.5.sp, color = Color.White, fontWeight = FontWeight.Bold)
                                                    }
                                                }
                                            }
                                        }

                                        HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp), thickness = 0.5.dp)

                                        if (prodIngredients.isEmpty()) {
                                            Text("No recipe ingredients mapped yet", fontSize = 12.sp, color = Color.Gray)
                                        } else {
                                            prodIngredients.forEach { item ->
                                                val variantTag = when (item.variantType) {
                                                    "Hot" -> " [Hot Only]"
                                                    "Iced" -> " [Iced Only]"
                                                    else -> " [All Variants]"
                                                }
                                                Row(
                                                    modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text(
                                                        "• ${item.requiredQty} ${item.unit} ${item.inventoryName}$variantTag",
                                                        fontSize = 13.sp,
                                                        color = MaterialTheme.colorScheme.onSurface,
                                                        modifier = Modifier.weight(1f)
                                                    )
                                                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                                        OutlinedButton(
                                                            onClick = { selectedItemForEdit = item },
                                                            shape = RoundedCornerShape(4.dp),
                                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                                                            modifier = Modifier.height(30.dp)
                                                        ) {
                                                            Text("Edit", fontSize = 11.sp, color = PaletteAmber, fontWeight = FontWeight.Bold)
                                                        }
                                                        OutlinedButton(
                                                            onClick = { pendingDeleteBOMItem = item },
                                                            shape = RoundedCornerShape(4.dp),
                                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                                                            modifier = Modifier.height(30.dp)
                                                        ) {
                                                            Text("Remove", fontSize = 11.sp, color = PaletteRed, fontWeight = FontWeight.Bold)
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
    }

    // Modal Dialog: Add New Ingredient to Product Recipe
    selectedProductForAdd?.let { prod ->
        var selectedMatId by remember { mutableIntStateOf(rawMaterials.firstOrNull()?.id ?: 1) }
        var qtyInput by remember { mutableStateOf("") }
        var variantInput by remember { mutableStateOf("All") }

        AlertDialog(
            onDismissRequest = { selectedProductForAdd = null },
            title = { Text("Add Ingredient to ${prod.name}", fontWeight = FontWeight.Bold, fontSize = 16.sp) },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Applies to Drink Variant:", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        listOf("All / Both" to "All", "Hot Only" to "Hot", "Iced Only" to "Iced").forEach { (label, value) ->
                            val isSel = variantInput == value
                            FilterChip(
                                selected = isSel,
                                onClick = { variantInput = value },
                                label = { Text(label, fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = Color.White
                                ),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    Text("Select Material Ingredient:", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Box(
                        modifier = Modifier
                            .height(180.dp)
                            .fillMaxWidth()
                            .border(0.5.dp, Color.LightGray, RoundedCornerShape(6.dp))
                    ) {
                        LazyColumn(modifier = Modifier.fillMaxSize().padding(4.dp)) {
                            items(
                                items = rawMaterials,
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
                                    Text("${mat.name} (${mat.stockQty} ${mat.unit} in stock)", fontSize = 12.sp)
                                }
                            }
                        }
                    }

                    OutlinedTextField(
                        value = qtyInput,
                        onValueChange = { qtyInput = it },
                        label = { Text("Required Qty per Serving") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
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
                    }
                ) { Text("Save Ingredient") }
            },
            dismissButton = { TextButton(onClick = { selectedProductForAdd = null }) { Text("Cancel") } }
        )
    }

    // Modal Dialog: Edit Recipe Ingredient Quantity / Variant
    selectedItemForEdit?.let { bomItem ->
        var qtyInput by remember { mutableStateOf(bomItem.requiredQty.toString()) }
        var variantInput by remember { mutableStateOf(bomItem.variantType) }

        AlertDialog(
            onDismissRequest = { selectedItemForEdit = null },
            title = { Text("Edit Recipe Ingredient: ${bomItem.inventoryName}", fontWeight = FontWeight.Bold, fontSize = 16.sp) },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Product: ${bomItem.productName}", fontSize = 13.sp, fontWeight = FontWeight.Bold)

                    Text("Applies to Drink Variant:", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        listOf("All / Both" to "All", "Hot Only" to "Hot", "Iced Only" to "Iced").forEach { (label, value) ->
                            val isSel = variantInput == value
                            FilterChip(
                                selected = isSel,
                                onClick = { variantInput = value },
                                label = { Text(label, fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = Color.White
                                ),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    OutlinedTextField(
                        value = qtyInput,
                        onValueChange = { qtyInput = it },
                        label = { Text("Required Quantity (${bomItem.unit})") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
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
                    }
                ) { Text("Update Ingredient") }
            },
            dismissButton = { TextButton(onClick = { selectedItemForEdit = null }) { Text("Cancel") } }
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
            "Specific Date" -> {
                if (specificDateStr.isBlank()) true else datePart == specificDateStr.trim() || o.timestamp.startsWith(specificDateStr.trim())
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
    val name: String
)

fun parseItemsSummary(itemsSummary: String): List<SummaryItemRow> {
    if (itemsSummary.isBlank()) return emptyList()
    val list = mutableListOf<SummaryItemRow>()
    val parts = itemsSummary.split(",")
    for (p in parts) {
        val trimmed = p.trim()
        if (trimmed.isBlank()) continue

        val regexTrailingX = Regex("""^(.*?)\s+x(\d+)$""", RegexOption.IGNORE_CASE)
        val matchTrailing = regexTrailingX.find(trimmed)
        if (matchTrailing != null) {
            val name = matchTrailing.groupValues[1].trim()
            val qty = "${matchTrailing.groupValues[2]}x"
            list.add(SummaryItemRow(qty, name))
            continue
        }

        val regexLeadingX = Regex("""^(\d+)x\s+(.*)$""", RegexOption.IGNORE_CASE)
        val matchLeading = regexLeadingX.find(trimmed)
        if (matchLeading != null) {
            val qty = "${matchLeading.groupValues[1]}x"
            val name = matchLeading.groupValues[2].trim()
            list.add(SummaryItemRow(qty, name))
            continue
        }

        list.add(SummaryItemRow("1x", trimmed))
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
    onShowNotification: (String) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("Last 7 Days") }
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
        "Specific Date",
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
                    color = MaterialTheme.colorScheme.surface,
                    shape = OneUiTokens.PillShape,
                    border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary),
                    modifier = Modifier.clickable { showFilterDropdown = true }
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

            Surface(
                onClick = { showDatePickerDialog = true },
                modifier = Modifier
                    .clip(OneUiTokens.PillShape)
                    .border(
                        width = 1.dp,
                        color = if (selectedFilter.startsWith("Specific Date") || selectedFilter == "Specific Date") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                        shape = OneUiTokens.PillShape
                    ),
                shape = OneUiTokens.PillShape,
                color = MaterialTheme.colorScheme.surface,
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
                        tint = if (selectedFilter.startsWith("Specific Date") || selectedFilter == "Specific Date") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = if (selectedSpecificDate.isNotBlank()) selectedSpecificDate else "Select Date",
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (selectedFilter.startsWith("Specific Date") || selectedFilter == "Specific Date") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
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
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                groupedOrders.forEach { (dateStr, ordersInGroup) ->
                    item(key = "header_$dateStr") {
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
                        key = { order -> order.cloudId.ifBlank { "ORD_${order.id}_${order.timestamp}" } }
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
                                val parsedItems = remember(order.itemsSummary) { parseItemsSummary(order.itemsSummary) }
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
                                                Text(itemRow.name, fontSize = 12.5.sp, fontWeight = FontWeight.Medium, color = if (order.isVoided) Color.Gray else MaterialTheme.colorScheme.onSurface)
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
                                            shape = RoundedCornerShape(6.dp),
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
                                                shape = RoundedCornerShape(6.dp),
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
        var tempDateInput by remember { mutableStateOf(selectedSpecificDate.ifBlank { SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()) }) }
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
                    Text("Select Specific Date", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    InteractiveCalendarPicker(
                        selectedDateStr = tempDateInput,
                        onDateSelected = { newDate ->
                            tempDateInput = newDate
                        }
                    )

                    OutlinedTextField(
                        value = tempDateInput,
                        onValueChange = { tempDateInput = it },
                        label = { Text("Target Date (YYYY-MM-DD)") },
                        singleLine = true,
                        shape = OneUiTokens.PillShape,
                        textStyle = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.Bold),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
                        val todayStr = sdf.format(Date())
                        val yesterdayCal = java.util.Calendar.getInstance().apply { add(java.util.Calendar.DAY_OF_YEAR, -1) }
                        val yesterdayStr = sdf.format(yesterdayCal.time)

                        Text("Quick:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)

                        OutlinedButton(
                            onClick = { tempDateInput = todayStr },
                            shape = OneUiTokens.PillShape,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                            modifier = Modifier.height(32.dp)
                        ) { Text("Today", fontSize = 11.5.sp, fontWeight = FontWeight.Bold) }

                        OutlinedButton(
                            onClick = { tempDateInput = yesterdayStr },
                            shape = OneUiTokens.PillShape,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                            modifier = Modifier.height(32.dp)
                        ) { Text("Yesterday", fontSize = 11.5.sp, fontWeight = FontWeight.Bold) }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (tempDateInput.isNotBlank()) {
                            selectedSpecificDate = tempDateInput.trim()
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
    selectedDateStr: String,
    onDateSelected: (String) -> Unit
) {
    val sdf = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US) }
    val todaySdf = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US) }
    val todayStr = remember { todaySdf.format(Date()) }

    val initialCal = remember(selectedDateStr) {
        java.util.Calendar.getInstance().apply {
            try {
                if (selectedDateStr.isNotBlank()) {
                    time = sdf.parse(selectedDateStr) ?: Date()
                }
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
        val isSelected: Boolean
    )

    val gridDays = remember(displayYear, displayMonth, selectedDateStr) {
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

        for (i in (daysInPrevMonth - prevTrailingCount + 1)..daysInPrevMonth) {
            val dStr = String.format(Locale.US, "%04d-%02d-%02d", prevCal.get(java.util.Calendar.YEAR), prevCal.get(java.util.Calendar.MONTH) + 1, i)
            daysList.add(CalendarDay(i, dStr, isCurrentMonth = false, isToday = dStr == todayStr, isSelected = dStr == selectedDateStr))
        }

        for (i in 1..daysInMonth) {
            val dStr = String.format(Locale.US, "%04d-%02d-%02d", displayYear, displayMonth + 1, i)
            daysList.add(CalendarDay(i, dStr, isCurrentMonth = true, isToday = dStr == todayStr, isSelected = dStr == selectedDateStr))
        }

        val totalCellsNeeded = if (daysList.size <= 35) 35 else 42
        val nextCal = (cal.clone() as java.util.Calendar).apply {
            add(java.util.Calendar.MONTH, 1)
        }
        var nextDayNum = 1
        while (daysList.size < totalCellsNeeded) {
            val dStr = String.format(Locale.US, "%04d-%02d-%02d", nextCal.get(java.util.Calendar.YEAR), nextCal.get(java.util.Calendar.MONTH) + 1, nextDayNum)
            daysList.add(CalendarDay(nextDayNum, dStr, isCurrentMonth = false, isToday = dStr == todayStr, isSelected = dStr == selectedDateStr))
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
                                    else -> Color.Transparent
                                }
                                val textColor = when {
                                    cell.isSelected -> Color.White
                                    !cell.isCurrentMonth -> MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                                    cell.isToday -> MaterialTheme.colorScheme.primary
                                    else -> MaterialTheme.colorScheme.onSurface
                                }

                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                        .clip(CircleShape)
                                        .background(bgColor)
                                        .border(
                                            width = if (cell.isToday && !cell.isSelected) 1.5.dp else 0.dp,
                                            color = if (cell.isToday && !cell.isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                                            shape = CircleShape
                                        )
                                        .clickable {
                                            onDateSelected(cell.dateString)
                                        }
                                ) {
                                    Text(
                                        text = "${cell.dayNumber}",
                                        fontSize = 12.5.sp,
                                        fontWeight = if (cell.isSelected || cell.isToday) FontWeight.Bold else FontWeight.Medium,
                                        color = textColor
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
    serverBaseUrlInput: String = "https://api.infusioncafe.com/",
    onServerBaseUrlChange: (String) -> Unit = {},
    apiKeyInput: String = "Bearer ADMIN_SECRET_TOKEN",
    onApiKeyChange: (String) -> Unit = {},
    syncFrequencyInput: String = "15 Minutes",
    onSyncFrequencyChange: (String) -> Unit = {},
    onSyncNowClick: () -> Unit = {},
    onShowNotification: (String) -> Unit
) {
    var settingsSubScreen by remember { mutableStateOf("MAIN") }

    var showAddUserDialog by remember { mutableStateOf(false) }
    var editingUser by remember { mutableStateOf<User?>(null) }
    var showAddProductDialog by remember { mutableStateOf(false) }
    var showAddCategoryDialog by remember { mutableStateOf(false) }
    var editingCategory by remember { mutableStateOf<CategoryItem?>(null) }
    var pendingDeleteCategory by remember { mutableStateOf<CategoryItem?>(null) }
    var editingProduct by remember { mutableStateOf<Product?>(null) }
    var pendingDeleteProduct by remember { mutableStateOf<Product?>(null) }

    // Hardware & Connections State
    var printerConnectionType by remember { mutableStateOf("Wi-Fi / Network") }
    var printerIpInput by remember { mutableStateOf("192.168.1.100") }
    var printerPortInput by remember { mutableStateOf("9100") }
    var paperWidthInput by remember { mutableStateOf("80mm Standard") }

    // Sound & Vibrations State
    var soundEffectsEnabled by remember { mutableStateOf(true) }
    var selectedSoundChoice by remember { mutableStateOf("Cash Register Chime") }
    var hapticFeedbackEnabled by remember { mutableStateOf(true) }

    var productSearchQuery by remember { mutableStateOf("") }
    var selectedCategoryFilter by remember { mutableStateOf("All") }

    when (settingsSubScreen) {
        "PRODUCT_HUB" -> {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Header Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { settingsSubScreen = "MAIN" }) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.onSurface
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
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.List,
                                    contentDescription = "Category Management",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                            Column {
                                Text(
                                    text = "Category Management",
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
                            imageVector = Icons.Default.KeyboardArrowRight,
                            contentDescription = "Open",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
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
                                    imageVector = Icons.Default.ShoppingCart,
                                    contentDescription = "Product Management",
                                    tint = Color(0xFFFB8C00),
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                            Column {
                                Text(
                                    text = "Product Management",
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
                            imageVector = Icons.Default.KeyboardArrowRight,
                            contentDescription = "Open",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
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
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                // Header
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
                            text = "Category Management",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    OneUiPillButton(
                        onClick = { showAddCategoryDialog = true },
                        text = "+ Add Category",
                        height = 38.dp,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = Color.White
                        )
                    )
                }

                // Category List
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    itemsIndexed(categories) { index, cat ->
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
                                Text(
                                    text = "${index + 1}. ${cat.name}",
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
                                        onClick = { if (index > 0) onMoveCategory(index, index - 1) },
                                        enabled = index > 0,
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.KeyboardArrowUp,
                                            contentDescription = "Move Up",
                                            tint = if (index > 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }

                                    IconButton(
                                        onClick = { if (index < categories.lastIndex) onMoveCategory(index, index + 1) },
                                        enabled = index < categories.lastIndex,
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.KeyboardArrowDown,
                                            contentDescription = "Move Down",
                                            tint = if (index < categories.lastIndex) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }

                                    IconButton(
                                        onClick = { editingCategory = cat },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Edit,
                                            contentDescription = "Edit Category",
                                            tint = PaletteAmber,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }

                                    IconButton(
                                        onClick = { pendingDeleteCategory = cat },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = "Delete Category",
                                            tint = PaletteRed,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }

                                    Icon(
                                        imageVector = Icons.Default.Menu,
                                        contentDescription = "Reorder",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(start = 6.dp).size(20.dp)
                                    )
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
                products.filter { prod ->
                    val matchesCategory = selectedCategoryFilter == "All" || prod.category.equals(selectedCategoryFilter, ignoreCase = true)
                    val matchesSearch = productSearchQuery.isBlank() ||
                            prod.name.contains(productSearchQuery, ignoreCase = true) ||
                            prod.category.contains(productSearchQuery, ignoreCase = true)
                    matchesCategory && matchesSearch
                }
            }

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
                            text = "Product Management",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    OneUiPillButton(
                        onClick = { showAddProductDialog = true },
                        text = "+ Add Product",
                        height = 38.dp,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = Color.White
                        )
                    )
                }

                // Search Bar
                PosSearchBar(
                    query = productSearchQuery,
                    onQueryChange = { productSearchQuery = it },
                    placeholderText = "Search products or categories...",
                    uiScale = 1.0f,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Category Filter Pills Row
                val prodCatScrollState = rememberScrollState()
                val prodCatScope = rememberCoroutineScope()

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(prodCatScrollState)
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
                                                prodCatScope.launch { prodCatScrollState.scrollBy(delta * 45f) }
                                                change.consume()
                                            }
                                        }
                                    }
                                }
                            }
                        },
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    availableCategoryNames.forEach { catName ->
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
                            color = if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                            border = BorderStroke(1.dp, if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Text(
                                text = labelText,
                                fontSize = 12.5.sp,
                                fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSel) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                            )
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
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(
                            items = filteredProducts,
                            key = { prod -> prod.id }
                        ) { prod ->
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
        "USERS" -> {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Button(
                            onClick = { settingsSubScreen = "MAIN" },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            shape = RoundedCornerShape(6.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier.height(38.dp)
                        ) {
                            Text("← Back to Settings", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            "User & Employee Access Management",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Button(
                        onClick = { showAddUserDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier.height(38.dp)
                    ) {
                        Text("+ Add User", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 13.sp)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(usersList) { u ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("${u.fullName} (@${u.username})", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = MaterialTheme.colorScheme.onSurface)
                                    Text("System Role: ${u.role}", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    OutlinedButton(
                                        onClick = { editingUser = u },
                                        shape = RoundedCornerShape(6.dp),
                                        modifier = Modifier.height(36.dp)
                                    ) { Text("Edit", fontWeight = FontWeight.Bold, fontSize = 12.5.sp) }

                                    OutlinedButton(
                                        onClick = { onDeleteUser(u.id) },
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = PaletteRed),
                                        shape = RoundedCornerShape(6.dp),
                                        modifier = Modifier.height(36.dp)
                                    ) { Text("Delete", fontWeight = FontWeight.Bold, fontSize = 12.5.sp) }
                                }
                            }
                        }
                    }
                }
            }
        }
        "CONNECTIONS" -> {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Button(
                        onClick = { settingsSubScreen = "MAIN" },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        shape = RoundedCornerShape(6.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.height(38.dp)
                    ) {
                        Text("← Back to Settings", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("Connections & Hardware Setup", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                }

                // Card 1: Receipt Thermal Printer Setup
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { settingsSubScreen = "PRINTER" },
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Receipt Thermal Printer", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("$printerConnectionType ($printerIpInput:$printerPortInput) • $paperWidthInput", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text("›", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }

                // Card 2: Realtime Cloud Sync
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { settingsSubScreen = "CLOUD_SYNC" },
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Cloud Sync & Firebase Setup", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                            Spacer(modifier = Modifier.height(4.dp))
                            val cloudStatus = if (cloudSyncEnabled) "Enabled • $terminalIdInput ($storeIdInput)" else "Disabled"
                            Text("Configure API server URL, terminal ID & background sync ($cloudStatus)", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text("›", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
        "PRINTER" -> {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Button(
                        onClick = { settingsSubScreen = "CONNECTIONS" },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        shape = RoundedCornerShape(6.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.height(38.dp)
                    ) {
                        Text("← Back to Connections", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("Receipt Thermal Printer Configuration", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Printer Connection Method:", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("Wi-Fi / Network", "Bluetooth / Serial").forEach { conn ->
                                val isSel = printerConnectionType == conn
                                Button(
                                    onClick = { printerConnectionType = conn },
                                    colors = ButtonDefaults.buttonColors(containerColor = if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface),
                                    shape = RoundedCornerShape(6.dp),
                                    modifier = Modifier.weight(1f).height(38.dp)
                                ) {
                                    Text(conn, color = if (isSel) Color.White else MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                                }
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(value = printerIpInput, onValueChange = { printerIpInput = it }, label = { Text("Printer IP / MAC Address") }, modifier = Modifier.weight(1f))
                            OutlinedTextField(value = printerPortInput, onValueChange = { printerPortInput = it }, label = { Text("Port (Default: 9100)") }, modifier = Modifier.weight(1f))
                        }

                        Text("Paper Width Standard:", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("58mm Compact", "80mm Standard").forEach { paper ->
                                val isSel = paperWidthInput == paper
                                FilterChip(
                                    selected = isSel,
                                    onClick = { paperWidthInput = paper },
                                    label = { Text(paper, fontSize = 12.sp) }
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = { onShowNotification("Sent test print command to thermal receipt printer ($printerIpInput:$printerPortInput)!") },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                shape = RoundedCornerShape(6.dp),
                                modifier = Modifier.weight(1f).height(42.dp)
                            ) {
                                Text("Test Print Receipt", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                            }

                            Button(
                                onClick = {
                                    onShowNotification("Receipt thermal printer configuration saved!")
                                    settingsSubScreen = "CONNECTIONS"
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                shape = RoundedCornerShape(6.dp),
                                modifier = Modifier.weight(1f).height(42.dp)
                            ) {
                                Text("Save Configuration", fontWeight = FontWeight.Bold, color = Color.White)
                            }
                        }
                    }
                }
            }
        }
        "CLOUD_SYNC" -> {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Button(
                        onClick = { settingsSubScreen = "CONNECTIONS" },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        shape = RoundedCornerShape(6.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.height(38.dp)
                    ) {
                        Text("← Back to Connections", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("Cloud Sync & Firebase Configuration", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                }

                // Focus Block 1: Automatic Cloud Database Sync Switch
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Automatic Cloud Database Sync", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                                Text("Sync transactions, menu setup & stock levels with Firebase Cloud Firestore.", fontSize = 12.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Checkbox(checked = cloudSyncEnabled, onCheckedChange = onCloudSyncEnabledChange)
                        }
                    }
                }

                // Focus Block 2: API Server & Branch Identifiers
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("API Server & Branch Identifiers", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)

                        OutlinedTextField(
                            value = serverBaseUrlInput,
                            onValueChange = onServerBaseUrlChange,
                            label = { Text("Server API Base URL") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(value = terminalIdInput, onValueChange = onTerminalIdChange, label = { Text("Terminal ID") }, modifier = Modifier.weight(1f))
                            OutlinedTextField(value = storeIdInput, onValueChange = onStoreIdChange, label = { Text("Store / Branch Code") }, modifier = Modifier.weight(1f))
                        }

                        OutlinedTextField(
                            value = apiKeyInput,
                            onValueChange = onApiKeyChange,
                            label = { Text("Auth Secret Token / API Key") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Text("Auto-Sync Interval (to protect Firestore quota):", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("1 Minute", "5 Minutes", "15 Minutes", "Manual Only").forEach { freq ->
                                FilterChip(
                                    selected = syncFrequencyInput == freq,
                                    onClick = { onSyncFrequencyChange(freq) },
                                    label = { Text(freq, fontSize = 12.sp) }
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
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Manual Immediate Cloud Push", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                        Text("Force immediate upload of all local menu setup and pending transactions to Firebase Cloud Firestore.", fontSize = 12.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)

                        OutlinedButton(
                            onClick = onSyncNowClick,
                            modifier = Modifier.fillMaxWidth().height(42.dp)
                        ) {
                            Text("Sync Now with Cloud", fontWeight = FontWeight.Bold)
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
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier.fillMaxWidth().height(46.dp)
                ) {
                    Text("Save Configuration", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
        "EXPORT" -> {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Button(
                        onClick = { settingsSubScreen = "MAIN" },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        shape = RoundedCornerShape(6.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.height(38.dp)
                    ) {
                        Text("← Back to Settings", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("Reports & Sales Data Export", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Text("Export Sales & Item Summary Reports", fontSize = 15.sp, fontWeight = FontWeight.Bold)

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { onShowNotification("Exported Sales Report to Excel (.xlsx)!") },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                shape = RoundedCornerShape(6.dp),
                                modifier = Modifier.weight(1f).height(44.dp)
                            ) { Text("Export to Excel (.xlsx)", fontWeight = FontWeight.Bold) }

                            Button(
                                onClick = { onShowNotification("Exported Sales Report to PDF!") },
                                colors = ButtonDefaults.buttonColors(containerColor = PaletteGreen),
                                shape = RoundedCornerShape(6.dp),
                                modifier = Modifier.weight(1f).height(44.dp)
                            ) { Text("Export to PDF", fontWeight = FontWeight.Bold, color = Color.White) }
                        }

                        OutlinedButton(
                            onClick = { onShowNotification("Database backup exported successfully!") },
                            shape = RoundedCornerShape(6.dp),
                            modifier = Modifier.fillMaxWidth().height(44.dp)
                        ) { Text("Export Database Backup File (.json)", fontWeight = FontWeight.Bold) }
                    }
                }
            }
        }
        "NOTIFICATION_SOUND" -> {
            var soundVolume by remember { mutableFloatStateOf(0.80f) }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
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
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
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

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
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

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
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
                                items(deletedProducts, key = { "del_prod_${it.id}_${it.name}" }) { prod ->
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
                                items(deletedCategories, key = { "del_cat_${it.id}_${it.name}" }) { cat ->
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
                                items(deletedMaterials, key = { "del_mat_${it.id}_${it.name}" }) { mat ->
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
                                items(deletedOrders, key = { "del_ord_${it.id}_${it.timestamp}" }) { order ->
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
                isRealtimeConnected -> "Connected (Firestore Online)" to MaterialTheme.colorScheme.primary
                else -> "Connected (Firestore Local Sync)" to MaterialTheme.colorScheme.primary
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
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
                                    text = "Version 6.0.3",
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                    softWrap = false
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Button(
                                onClick = { onShowNotification("Your Infusion POS software is up to date! (v6.0.3)") },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                shape = OneUiTokens.PillShape,
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                modifier = Modifier.weight(1f).height(42.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        painter = painterResource("drawable/cloud_sync.xml"),
                                        contentDescription = "Cloud Update",
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "Check Cloud Update",
                                        fontSize = 12.sp,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1
                                    )
                                }
                            }

                            OutlinedButton(
                                onClick = { onShowNotification("Local package selection opened.") },
                                shape = OneUiTokens.PillShape,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                modifier = Modifier.weight(1f).height(42.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        painter = painterResource("drawable/folder_open.xml"),
                                        contentDescription = "Browse Local Update",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "Browse Local APK",
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1
                                    )
                                }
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
        else -> {
            // Main Settings Navigation Hub Matching Android App Design
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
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
                                        fontSize = 14.5.sp,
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

                // 1. User Management
                item {
                    SettingsItemCard(
                        title = "User Management",
                        subtitle = "${usersList.size} active users",
                        iconPath = "drawable/user_management.xml",
                        iconColor = Color(0xFF00897B),
                        onClick = { settingsSubScreen = "USERS" }
                    )
                }

                // 2. Connections
                item {
                    SettingsItemCard(
                        title = "Connections",
                        subtitle = "Wi-Fi Printer • Cloud Sync ON",
                        iconPath = "drawable/cloud_sync.xml",
                        iconColor = Color(0xFF1E88E5),
                        onClick = { settingsSubScreen = "CONNECTIONS" }
                    )
                }

                // 3. Reports
                item {
                    SettingsItemCard(
                        title = "Reports",
                        subtitle = "Database backup & reports",
                        iconPath = "drawable/file_export.xml",
                        iconColor = Color(0xFF5E35B1),
                        onClick = { settingsSubScreen = "EXPORT" }
                    )
                }

                // 4. Product Management
                item {
                    SettingsItemCard(
                        title = "Product Management",
                        subtitle = "${products.size} menu items & categories",
                        iconPath = "drawable/product_management.xml",
                        iconColor = Color(0xFFFB8C00),
                        onClick = { settingsSubScreen = "PRODUCT_HUB" }
                    )
                }

                // 5. Sound and Vibrations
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

                // 6. Appearance
                item {
                    val modeText = if (selectedMode.name.contains("DARK")) "Dark" else "Light"
                    val accentText = selectedAccent.name.lowercase().split("_").joinToString(" ") { c -> c.replaceFirstChar { it.uppercase() } }
                    SettingsItemCard(
                        title = "Appearance",
                        subtitle = "$modeText • $accentText • Medium",
                        iconPath = "drawable/appearance.xml",
                        iconColor = Color(0xFFE91E63),
                        onClick = { settingsSubScreen = "APPEARANCE" }
                    )
                }

                // 7. Recycle Bin
                item {
                    SettingsItemCard(
                        title = "Recycle Bin",
                        subtitle = "Deleted items & categories",
                        iconPath = "drawable/delete.xml",
                        iconColor = Color(0xFFFFB300),
                        onClick = { settingsSubScreen = "RECYCLE_BIN" }
                    )
                }

                // 8. About
                item {
                    SettingsItemCard(
                        title = "About",
                        subtitle = "Version 6.0.3",
                        iconPath = "drawable/about.xml",
                        iconColor = Color(0xFF546E7A),
                        onClick = { settingsSubScreen = "ABOUT" }
                    )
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
}
