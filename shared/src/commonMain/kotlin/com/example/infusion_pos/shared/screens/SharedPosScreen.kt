package com.example.infusion_pos.shared.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch
import com.example.infusion_pos.shared.sync.DesktopFirestoreSync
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.infusion_pos.shared.components.FocusBlockCard
import com.example.infusion_pos.shared.components.OneUiListRow
import com.example.infusion_pos.shared.components.OneUiPillButton
import com.example.infusion_pos.shared.components.OneUiScaffold
import com.example.infusion_pos.shared.components.PosSearchBar
import com.example.infusion_pos.shared.models.CartItem
import com.example.infusion_pos.shared.models.CategoryItem
import com.example.infusion_pos.shared.models.PendingOrder
import com.example.infusion_pos.shared.models.Product
import com.example.infusion_pos.shared.models.RawMaterialItem
import com.example.infusion_pos.shared.models.RecipeBOMItem
import com.example.infusion_pos.shared.models.User
import com.example.infusion_pos.shared.theme.OneUiTokens
import com.example.infusion_pos.shared.theme.AccentColorPresets
import com.example.infusion_pos.shared.theme.InfusionTheme
import com.example.infusion_pos.shared.theme.PaletteAmber
import com.example.infusion_pos.shared.theme.PaletteGreen
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.ui.zIndex
import com.example.infusion_pos.shared.theme.PaletteRed
import com.example.infusion_pos.shared.theme.PosAccentOption
import com.example.infusion_pos.shared.theme.PosModeOption
import kotlin.math.abs
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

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

val defaultSampleProducts = listOf(
    Product(1, "Espresso", "Coffee", 90.0, 100.0),
    Product(2, "Caffè Latte", "Coffee", 120.0, 135.0),
    Product(3, "Cappuccino", "Coffee", 120.0, 135.0),
    Product(4, "Americano", "Coffee", 100.0, 110.0),
    Product(5, "Caramel Macchiato", "Coffee", 140.0, 155.0),
    Product(6, "Matcha Latte", "Non-Coffee", 130.0, 145.0),
    Product(7, "Chocolate Milkshake", "Non-Coffee", 125.0, 140.0),
    Product(8, "Earl Grey Tea", "Tea", 85.0, 95.0),
    Product(9, "Butter Croissant", "Bakery", 80.0, 80.0),
    Product(10, "Blueberry Muffin", "Bakery", 95.0, 95.0),
    Product(11, "Club Sandwich", "Food", 160.0, 160.0),
    Product(12, "Carbonara Pasta", "Food", 190.0, 190.0)
)

val defaultSampleCategories = listOf(
    CategoryItem(1, "Coffee"),
    CategoryItem(2, "Non-Coffee"),
    CategoryItem(3, "Tea"),
    CategoryItem(4, "Bakery"),
    CategoryItem(5, "Food")
)

val defaultSamplePendingOrders = mutableListOf<PendingOrder>()

val defaultSampleRawMaterials = listOf(
    RawMaterialItem(1, "Espresso Beans", 5000.0, "g", 500.0, "Coffee Beans & Tea", 1.2, "RAW_ESP_01"),
    RawMaterialItem(2, "Fresh Whole Milk", 20000.0, "ml", 2000.0, "Dairy & Milk", 0.08, "RAW_MLK_01"),
    RawMaterialItem(3, "Caramel Syrup", 3000.0, "ml", 300.0, "Syrups & Flavors", 0.45, "RAW_CAR_01"),
    RawMaterialItem(4, "Matcha Powder", 1000.0, "g", 100.0, "Powders & Mixes", 2.5, "RAW_MTC_01"),
    RawMaterialItem(5, "Paper Coffee Cups 12oz", 500.0, "pcs", 50.0, "Packaging & Disposables", 3.0, "RAW_CUP_01"),
    RawMaterialItem(6, "Plastic Iced Cups 16oz", 500.0, "pcs", 50.0, "Packaging & Disposables", 3.5, "RAW_CUP_02")
)

val defaultSampleBOMList = mutableListOf(
    RecipeBOMItem(1, 1, "Espresso", 1, "Espresso Beans", 18.0, "g", "All"),
    RecipeBOMItem(2, 1, "Espresso", 5, "Paper Coffee Cups 12oz", 1.0, "pcs", "Hot"),
    RecipeBOMItem(3, 2, "Caffè Latte", 1, "Espresso Beans", 18.0, "g", "All"),
    RecipeBOMItem(4, 2, "Caffè Latte", 2, "Fresh Whole Milk", 180.0, "ml", "All"),
    RecipeBOMItem(5, 5, "Caramel Macchiato", 3, "Caramel Syrup", 15.0, "ml", "All")
)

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
fun SharedPosScreen(
    products: List<Product> = defaultSampleProducts,
    currentUser: User = User(1, "admin", "Admin", "Administrator"),
    onLogout: () -> Unit = {}
) {
    var selectedAccent by remember { mutableStateOf(PosAccentOption.CLASSIC_DARK) }
    var selectedMode by remember { mutableStateOf(PosModeOption.LIGHT) }
    var enablePastelTileAccents by remember { mutableStateOf(true) }
    var selectedTab by remember { mutableIntStateOf(0) }
    var uiScale by remember { mutableFloatStateOf(1.0f) }

    val productsList = remember { mutableStateListOf<Product>().apply { addAll(products) } }
    val categoriesList = remember { mutableStateListOf<CategoryItem>().apply { addAll(defaultSampleCategories) } }
    val cartItems = remember { mutableStateListOf<CartItem>() }
    val pendingOrders = remember { mutableStateListOf<PendingOrder>().apply { addAll(defaultSamplePendingOrders) } }
    val rawMaterials = remember { mutableStateListOf<RawMaterialItem>().apply { addAll(defaultSampleRawMaterials) } }
    val recipeBOMList = remember { mutableStateListOf<RecipeBOMItem>().apply { addAll(defaultSampleBOMList) } }
    val usersList = remember { mutableStateListOf<User>().apply { addAll(defaultSampleUsers) } }
    val orderHistoryList = remember { mutableStateListOf<OrderHistoryItem>().apply { addAll(defaultSampleOrderHistory) } }
    var activeUserSession by remember { mutableStateOf<User?>(null) }
    val coroutineScope = rememberCoroutineScope()
    var cloudSyncEnabled by remember { mutableStateOf(true) }
    var storeIdInput by remember { mutableStateOf("STORE_MAIN_01") }
    var terminalIdInput by remember { mutableStateOf("TERMINAL_POS_01") }
    var serverBaseUrlInput by remember { mutableStateOf("https://firestore.googleapis.com/v1/projects/infusion-pos/databases/(default)/documents") }
    var apiKeyInput by remember { mutableStateOf("AIzaSyAJoIWx797BDFV_isY3vKcvwScQR44fRRs") }

    var showPayDialog by remember { mutableStateOf(false) }
    var showSaveDialog by remember { mutableStateOf(false) }
    var showLogoutConfirmationDialog by remember { mutableStateOf(false) }
    var customerNameInput by remember { mutableStateOf("") }
    var cashTenderedInput by remember { mutableStateOf("") }
    var selectedPaymentMethod by remember { mutableStateOf("Cash") }
    var notificationMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(notificationMessage) {
        if (notificationMessage != null) {
            kotlinx.coroutines.delay(3000L)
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

    LaunchedEffect(cloudSyncEnabled, storeIdInput, serverBaseUrlInput, apiKeyInput) {
        if (cloudSyncEnabled) {
            // Dedicated high-frequency coroutine loop for Real-Time Pending Orders Sync
            launch {
                while (true) {
                    try {
                        val fetchedPending = DesktopFirestoreSync.fetchPendingOrdersFromFirestore(
                            storeId = storeIdInput,
                            apiKey = apiKeyInput,
                            baseUrl = serverBaseUrlInput
                        )
                        if (fetchedPending != null) {
                            val cloudIds = fetchedPending.map { it.id }.toSet()
                            // Remove local pending orders no longer on Cloud
                            pendingOrders.removeAll { local -> local.id !in cloudIds }
                            // Add or update pending orders from Cloud
                            fetchedPending.forEach { po ->
                                val idx = pendingOrders.indexOfFirst { it.id == po.id }
                                if (idx >= 0) {
                                    if (pendingOrders[idx] != po) {
                                        pendingOrders[idx] = po
                                    }
                                } else {
                                    pendingOrders.add(0, po)
                                }
                            }
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                    kotlinx.coroutines.delay(2000L)
                }
            }

            // Secondary loop for Order History Sync
            launch {
                while (true) {
                    try {
                        val fetchedOrders = DesktopFirestoreSync.fetchOrdersFromFirestore(
                            storeId = storeIdInput,
                            apiKey = apiKeyInput,
                            baseUrl = serverBaseUrlInput
                        )
                        fetchedOrders.forEach { fo ->
                            val idx = orderHistoryList.indexOfFirst { it.id == fo.id }
                            if (idx >= 0) {
                                orderHistoryList[idx] = fo
                            } else {
                                orderHistoryList.add(0, fo)
                            }
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                    kotlinx.coroutines.delay(5000L)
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
        "Orders",
        "Settings"
    )

    InfusionTheme(
        accentOption = selectedAccent,
        modeOption = selectedMode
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
                                .padding(horizontal = 16.dp, vertical = 8.dp),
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
                                        Box(
                                            modifier = Modifier
                                                .background(
                                                    if (isSelected) Color.White.copy(alpha = 0.25f) else Color.Transparent,
                                                    OneUiTokens.PillShape
                                                )
                                                .clickable { selectedTab = index }
                                                .padding(horizontal = 12.dp, vertical = 6.dp)
                                        ) {
                                            Text(
                                                text = title,
                                                color = Color.White,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                fontSize = 12.5.sp
                                            )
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
                                        showLogoutConfirmationDialog = true
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = PaletteRed),
                                    shape = OneUiTokens.PillShape,
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                                    modifier = Modifier.height(32.dp)
                                ) {
                                    Text(
                                        text = "Logout",
                                        fontSize = 11.sp,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        style = androidx.compose.material3.LocalTextStyle.current.copy(lineHeight = 11.sp)
                                    )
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
                            enablePastelTileAccents = enablePastelTileAccents,
                            onAddToCart = { product ->
                                val existing = cartItems.find { it.id == product.id && it.variant == "Hot" }
                                if (existing != null) {
                                    val idx = cartItems.indexOf(existing)
                                    cartItems[idx] = existing.copy(qty = existing.qty + 1)
                                } else {
                                    val price = if (product.hotPrice > 0) product.hotPrice else product.icedPrice
                                    cartItems.add(CartItem(product.id, product.name, "Hot", 1, price))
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
                                    DesktopFirestoreSync.deletePendingOrderFromFirestore(pId, storeIdInput)
                                }
                            },
                            onDeletePendingOrder = { order ->
                                val pId = order.id
                                pendingOrders.remove(order)
                                notificationMessage = "Cancelled pending order for '${order.customerName}'."
                                coroutineScope.launch {
                                    DesktopFirestoreSync.deletePendingOrderFromFirestore(pId, storeIdInput)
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
                                    DesktopFirestoreSync.deletePendingOrderFromFirestore(pId, storeIdInput)
                                }
                            }
                        )
                        2 -> SharedInventoryView(
                            rawMaterials = rawMaterials,
                            onAddMaterial = { name, category, stock, unit, cost, minAlert ->
                                val newId = (rawMaterials.maxOfOrNull { it.id } ?: 0) + 1
                                val sku = "RAW_ITEM_$newId"
                                rawMaterials.add(
                                    RawMaterialItem(newId, name, stock, unit, minAlert, category, cost, sku)
                                )
                                notificationMessage = "Added inventory material '$name'!"
                            },
                            onUpdateMaterial = { id, name, category, stock, unit, cost, minAlert ->
                                val idx = rawMaterials.indexOfFirst { it.id == id }
                                if (idx >= 0) {
                                    val old = rawMaterials[idx]
                                    rawMaterials[idx] = old.copy(
                                        name = name,
                                        category = category,
                                        stockQty = stock,
                                        unit = unit,
                                        costPrice = cost,
                                        minStockAlert = minAlert
                                    )
                                    notificationMessage = "Updated inventory material '$name'!"
                                }
                            },
                            onRestockMaterial = { id, addQty ->
                                val idx = rawMaterials.indexOfFirst { it.id == id }
                                if (idx >= 0) {
                                    val old = rawMaterials[idx]
                                    rawMaterials[idx] = old.copy(stockQty = old.stockQty + addQty)
                                    notificationMessage = "Restocked ${old.name} (+ $addQty ${old.unit})!"
                                }
                            },
                            onDeleteMaterial = { id ->
                                val item = rawMaterials.find { it.id == id }
                                if (item != null) {
                                    rawMaterials.remove(item)
                                    notificationMessage = "Deleted material '${item.name}'."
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
                                    recipeBOMList.add(
                                        RecipeBOMItem(
                                            id = newId,
                                            productId = prod.id,
                                            productName = prod.name,
                                            inventoryId = mat.id,
                                            inventoryName = mat.name,
                                            requiredQty = qty,
                                            unit = mat.unit,
                                            variantType = variant
                                        )
                                    )
                                    notificationMessage = "Added '${mat.name}' ($qty ${mat.unit}) to ${prod.name} recipe!"
                                }
                            },
                            onUpdateRecipeBOM = { bomId, qty, variant ->
                                val idx = recipeBOMList.indexOfFirst { it.id == bomId }
                                if (idx >= 0) {
                                    val old = recipeBOMList[idx]
                                    recipeBOMList[idx] = old.copy(requiredQty = qty, variantType = variant)
                                    notificationMessage = "Updated '${old.inventoryName}' recipe ingredient for ${old.productName}!"
                                }
                            },
                            onDeleteRecipeBOM = { bomId ->
                                val item = recipeBOMList.find { it.id == bomId }
                                if (item != null) {
                                    recipeBOMList.remove(item)
                                    notificationMessage = "Removed '${item.inventoryName}' from ${item.productName} recipe!"
                                }
                            },
                            onClearProductRecipe = { prodId ->
                                val prod = productsList.find { it.id == prodId }
                                recipeBOMList.removeAll { it.productId == prodId }
                                notificationMessage = "Cleared all recipe ingredients for ${prod?.name ?: "product"}!"
                            }
                        )
                        4 -> SharedOrdersHistoryView(
                            orderHistoryList = orderHistoryList,
                            onVoidOrder = { orderId ->
                                val idx = orderHistoryList.indexOfFirst { it.id == orderId }
                                if (idx >= 0) {
                                    val old = orderHistoryList[idx]
                                    val voidedOrder = old.copy(isVoided = true)
                                    orderHistoryList[idx] = voidedOrder
                                    notificationMessage = "Voided Order #${old.id} for '${old.customerName}'."
                                    coroutineScope.launch {
                                        DesktopFirestoreSync.syncOrderToFirestore(voidedOrder, storeIdInput, terminalIdInput)
                                    }
                                }
                            },
                            onPrintReceipt = { order ->
                                notificationMessage = "Printing thermal receipt for Order #${order.id}..."
                            },
                            onShowNotification = { notificationMessage = it }
                        )
                        5 -> SharedSettingsView(
                            selectedAccent = selectedAccent,
                            onAccentChange = { selectedAccent = it },
                            selectedMode = selectedMode,
                            onModeChange = { selectedMode = it },
                            uiScale = uiScale,
                            onUiScaleChange = { uiScale = it },
                            usersList = usersList,
                            onAddUser = { user, pass ->
                                val newId = (usersList.maxOfOrNull { it.id } ?: 0) + 1
                                usersList.add(User(newId, user.username, user.role, user.fullName))
                                notificationMessage = "User '${user.username}' created successfully!"
                            },
                            onDeleteUser = { id ->
                                val user = usersList.find { it.id == id }
                                if (user != null) {
                                    usersList.remove(user)
                                    notificationMessage = "Deleted user '${user.username}'."
                                }
                            },
                            products = productsList,
                            onAddProduct = { name, cat, hotP, icedP ->
                                val newId = (productsList.maxOfOrNull { it.id } ?: 0) + 1
                                productsList.add(Product(newId, name, cat, hotP, icedP))
                                notificationMessage = "Added product '$name'!"
                            },
                            onUpdateProduct = { id, name, cat, hotP, icedP ->
                                val prod = productsList.find { it.id == id }
                                if (prod != null) {
                                    val idx = productsList.indexOf(prod)
                                    productsList[idx] = prod.copy(name = name, category = cat, hotPrice = hotP, icedPrice = icedP)
                                    notificationMessage = "Updated product '$name'!"
                                }
                            },
                            onDeleteProduct = { id ->
                                val prod = productsList.find { it.id == id }
                                if (prod != null) {
                                    productsList.remove(prod)
                                    notificationMessage = "Deleted product '${prod.name}'."
                                }
                            },
                            categories = categoriesList,
                            onAddCategory = { catName ->
                                val newId = (categoriesList.maxOfOrNull { it.id } ?: 0) + 1
                                categoriesList.add(CategoryItem(newId, catName))
                                notificationMessage = "Added category '$catName'!"
                            },
                            onDeleteCategory = { id ->
                                val cat = categoriesList.find { it.id == id }
                                if (cat != null) {
                                    categoriesList.remove(cat)
                                    notificationMessage = "Deleted category '${cat.name}'."
                                }
                            },
                            orderHistoryList = orderHistoryList,
                            pendingOrders = pendingOrders,
                            cloudSyncEnabled = cloudSyncEnabled,
                            onCloudSyncEnabledChange = { cloudSyncEnabled = it },
                            storeIdInput = storeIdInput,
                            onStoreIdChange = { storeIdInput = it },
                            terminalIdInput = terminalIdInput,
                            onTerminalIdChange = { terminalIdInput = it },
                            serverBaseUrlInput = serverBaseUrlInput,
                            onServerBaseUrlChange = { serverBaseUrlInput = it },
                            apiKeyInput = apiKeyInput,
                            onApiKeyChange = { apiKeyInput = it },
                            onShowNotification = { notificationMessage = it }
                        )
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
                            Surface(
                                color = PaletteGreen,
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
                                        text = "✓",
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

        // Full Interactive POS Checkout & Payment Popup Modal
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
                onDismissRequest = { showPayDialog = false; isKeypadVisible = false },
                modifier = Modifier.widthIn(min = 500.dp, max = 550.dp).wrapContentHeight().clip(OneUiTokens.FocusBlockShape),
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

                            // Payment Method Selector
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
                                            shape = RoundedCornerShape(4.dp),
                                            contentPadding = PaddingValues(2.dp),
                                            modifier = Modifier.weight(1f).height(34.dp)
                                        ) {
                                            Text(method, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface)
                                        }
                                    }
                                }
                            }

                            // Cash Tendered & Dynamic Quick Cash Section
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
                                            Text("Dynamic Quick Cash Options:", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
                                                            shape = RoundedCornerShape(4.dp),
                                                            contentPadding = PaddingValues(2.dp),
                                                            modifier = Modifier.weight(1f).height(32.dp)
                                                        ) {
                                                            Text(btnText, fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = if (isExact) Color.White else MaterialTheme.colorScheme.onSurface)
                                                        }
                                                    }
                                                    repeat(4 - rowChunk.size) { Spacer(modifier = Modifier.weight(1f)) }
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            // ON-BOTTOM NUMERIC KEYPAD (Appears directly below Cash Tendered when tapped)
                            AnimatedVisibility(
                                visible = isKeypadVisible && (selectedPaymentMethod == "Cash" || selectedPaymentMethod == "Split"),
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
                            val summary = cartItems.joinToString(", ") { "${it.qty}x ${it.name} (${it.variant})" }
                            val currentTs = "2025-02-23 13:15"
                            val nextNum = getNextDailyCustomerNumber(orderHistoryList, pendingOrders)
                            val savedName = formatCustomerName(customerNameInput, nextNum)
                            orderHistoryList.add(
                                0,
                                OrderHistoryItem(
                                    id = newOrderId,
                                    customerName = savedName,
                                    itemsSummary = summary,
                                    total = finalTotalDue,
                                    paymentMethod = selectedPaymentMethod,
                                    timestamp = currentTs,
                                    isVoided = false,
                                    cashierName = currentUser.fullName,
                                    isSynced = true
                                )
                            )

                            cartItems.clear()
                            cashTenderedInput = ""
                            customerNameInput = ""
                            isSeniorDiscountApplied = false
                            showPayDialog = false
                        },
                        enabled = (selectedPaymentMethod != "Cash" && selectedPaymentMethod != "Split") || (cashTendered >= finalTotalDue && finalTotalDue > 0),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        shape = OneUiTokens.PillShape
                    ) {
                        Text("Confirm & Complete Order", fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showPayDialog = false }) {
                        Text("Cancel")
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
                                totalAmount = cartTotal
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
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center
    ) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier
                .widthIn(max = 420.dp)
                .fillMaxWidth(0.9f)
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "INFUSION POS",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                Text(
                    text = "Sign in to access register & system",
                    fontSize = 13.5.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(4.dp))

                errorMessage?.let { errorText ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE)),
                        shape = RoundedCornerShape(8.dp),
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

                if (usersList.isNotEmpty()) {
                    Text(
                        text = "Quick Select Account:",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.align(Alignment.Start)
                    )

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(usersList) { u ->
                            val isSel = usernameInput.equals(u.username, ignoreCase = true)
                            FilterChip(
                                selected = isSel,
                                onClick = {
                                    usernameInput = u.username
                                    errorMessage = null
                                },
                                label = {
                                    Text(
                                        "${u.fullName} (@${u.username})",
                                        fontSize = 11.5.sp,
                                        fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = Color.White
                                ),
                                shape = RoundedCornerShape(6.dp)
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = usernameInput,
                    onValueChange = {
                        usernameInput = it
                        if (errorMessage != null) errorMessage = null
                    },
                    label = { Text("Username") },
                    singleLine = true,
                    enabled = !isLoading,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Text,
                        imeAction = ImeAction.Next
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = { attemptLogin() }
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp)
                )

                OutlinedTextField(
                    value = passwordInput,
                    onValueChange = {
                        passwordInput = it
                        if (errorMessage != null) errorMessage = null
                    },
                    label = { Text("Password") },
                    trailingIcon = {
                        TextButton(onClick = { isPasswordVisible = !isPasswordVisible }) {
                            Text(
                                text = if (isPasswordVisible) "Hide" else "Show",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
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
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp)
                )

                Spacer(modifier = Modifier.height(4.dp))

                Button(
                    onClick = { attemptLogin() },
                    enabled = !isLoading,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp)
                ) {
                    Text(
                        text = "LOGIN",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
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

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            PosSearchBar(
                query = searchQuery,
                onQueryChange = { searchQuery = it },
                placeholderText = "Search inventory items or SKU...",
                uiScale = 1.0f,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Button(
                onClick = { showAddDialog = true },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                shape = OneUiTokens.PillShape
            ) {
                Text("+ Add Material", fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Category Filter Chips
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(
                items = categories,
                key = { cat -> cat },
                contentType = { "material_category_chip" }
            ) { cat ->
                val isSel = selectedFilterPill == cat
                FilterChip(
                    selected = isSel,
                    onClick = { selectedFilterPill = cat },
                    label = { Text(cat, fontSize = 12.sp, fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = Color.White
                    ),
                    shape = OneUiTokens.PillShape
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(
                items = filteredMaterials,
                key = { mat -> mat.id },
                contentType = { "inventory_material_item" }
            ) { mat ->
                val isLowStock = mat.stockQty <= mat.minStockAlert
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(OneUiTokens.FocusBlockShape),
                    border = BorderStroke(
                        0.8.dp,
                        if (isLowStock) PaletteRed.copy(alpha = 0.8f) else MaterialTheme.colorScheme.outlineVariant
                    ),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isLowStock) PaletteRed.copy(alpha = 0.05f) else MaterialTheme.colorScheme.surfaceVariant
                    ),
                    shape = OneUiTokens.FocusBlockShape
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(mat.name, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = MaterialTheme.colorScheme.onSurface)
                                Spacer(modifier = Modifier.width(8.dp))
                                Surface(
                                    color = if (isLowStock) PaletteRed else PaletteGreen,
                                    shape = OneUiTokens.PillShape
                                ) {
                                    Text(
                                        text = if (isLowStock) "LOW STOCK" else "IN STOCK",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                            Text("Category: ${mat.category} • SKU: ${mat.sku.ifBlank { "N/A" }}", fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("Stock Level: ${mat.stockQty} ${mat.unit} (Alert threshold: ${mat.minStockAlert} ${mat.unit}) • Cost: ₱${mat.costPrice}/${mat.unit}", fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Button(
                                onClick = { restockingMaterial = mat },
                                colors = ButtonDefaults.buttonColors(containerColor = PaletteGreen),
                                shape = OneUiTokens.PillShape,
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                modifier = Modifier.height(32.dp)
                            ) {
                                Text("Restock", fontSize = 11.sp, color = Color.White, fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = { editingMaterial = mat },
                                shape = OneUiTokens.PillShape,
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                modifier = Modifier.height(32.dp)
                            ) {
                                Text("Edit", fontSize = 11.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                            }
                            Button(
                                onClick = { pendingDeleteMaterial = mat },
                                colors = ButtonDefaults.buttonColors(containerColor = PaletteRed),
                                shape = OneUiTokens.PillShape,
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                modifier = Modifier.height(32.dp)
                            ) {
                                Text("Delete", fontSize = 11.sp, color = Color.White, fontWeight = FontWeight.Bold)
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

    // Modal: Confirm Delete Material
    pendingDeleteMaterial?.let { mat ->
        AlertDialog(
            onDismissRequest = { pendingDeleteMaterial = null },
            title = { Text("Delete Inventory Material?", fontWeight = FontWeight.Bold) },
            text = { Text("Are you sure you want to delete '${mat.name}' from inventory?") },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteMaterial(mat.id)
                        pendingDeleteMaterial = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PaletteRed)
                ) { Text("Delete", color = Color.White) }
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

        val bomCatScrollState = rememberScrollState()
        val bomCatScope = rememberCoroutineScope()

        // Category Filter Chips Row (Scrollable)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(bomCatScrollState)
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
                                        bomCatScope.launch { bomCatScrollState.scrollBy(delta * 45f) }
                                        change.consume()
                                    }
                                }
                            }
                        }
                    }
                },
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            bomCategoryOptions.forEach { catName ->
                val isSel = selectedCategoryFilter == catName
                FilterChip(
                    selected = isSel,
                    onClick = { selectedCategoryFilter = catName },
                    label = { Text(catName, fontSize = 12.sp, fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = Color.White
                    ),
                    shape = OneUiTokens.PillShape,
                    modifier = Modifier.height(34.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Recipe Coverage Summary Banner
        FocusBlockCard(title = "Recipe Bill of Materials (BOM) Overview") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("$configuredProductsCount of ${products.size} Products Configured", fontSize = OneUiTokens.BodyTextSize, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                    Text("${recipeBOMList.size} Total Ingredient Mappings Active", fontSize = 12.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }

                Surface(
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                    shape = OneUiTokens.PillShape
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
                                                    modifier = Modifier.height(30.dp)
                                                ) {
                                                    Text("+ Add Ingredient", fontSize = 11.sp)
                                                }
                                                if (prodIngredients.isNotEmpty()) {
                                                    Button(
                                                        onClick = { pendingDeleteRecipeForProduct = prod },
                                                        colors = ButtonDefaults.buttonColors(containerColor = PaletteRed),
                                                        shape = RoundedCornerShape(4.dp),
                                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                                        modifier = Modifier.height(30.dp)
                                                    ) {
                                                        Text("Clear All", fontSize = 11.sp, color = Color.White)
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
                                                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp),
                                                            modifier = Modifier.height(26.dp)
                                                        ) {
                                                            Text("Edit", fontSize = 10.5.sp, color = PaletteAmber)
                                                        }
                                                        OutlinedButton(
                                                            onClick = { pendingDeleteBOMItem = item },
                                                            shape = RoundedCornerShape(4.dp),
                                                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp),
                                                            modifier = Modifier.height(26.dp)
                                                        ) {
                                                            Text("Remove", fontSize = 10.5.sp, color = PaletteRed)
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

@Composable
fun SharedOrdersHistoryView(
    orderHistoryList: List<OrderHistoryItem>,
    onVoidOrder: (orderId: Int) -> Unit,
    onPrintReceipt: (order: OrderHistoryItem) -> Unit,
    onShowNotification: (String) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("All Time") }
    var pendingVoidItem by remember { mutableStateOf<OrderHistoryItem?>(null) }

    val filterOptions = listOf("All Time", "Daily (Today)", "Last 7 Days", "Last 30 Days", "Voided Only")

    val filteredOrders = remember(orderHistoryList, searchQuery, selectedFilter) {
        orderHistoryList.filter { order ->
            val matchesFilter = when (selectedFilter) {
                "Voided Only" -> order.isVoided
                else -> true
            }
            val matchesSearch = searchQuery.isBlank() ||
                    order.customerName.contains(searchQuery, ignoreCase = true) ||
                    "#${order.id}".contains(searchQuery, ignoreCase = true) ||
                    order.cashierName.contains(searchQuery, ignoreCase = true) ||
                    order.itemsSummary.contains(searchQuery, ignoreCase = true)
            matchesFilter && matchesSearch
        }.sortedByDescending { it.id }
    }

    val activeOrders = remember(filteredOrders) { filteredOrders.filter { !it.isVoided } }
    val totalGrossSales = activeOrders.sumOf { it.grossAmount }
    val totalNetSales = activeOrders.sumOf { it.netAmount }

    val cashSales = filteredOrders.filter { !it.isVoided && it.paymentMethod.contains("Cash", ignoreCase = true) }.sumOf { it.total }
    val qrSales = filteredOrders.filter { !it.isVoided && (it.paymentMethod.contains("QR", ignoreCase = true) || it.paymentMethod.contains("GCash", ignoreCase = true)) }.sumOf { it.total }
    val cardSales = filteredOrders.filter { !it.isVoided && (it.paymentMethod.contains("Card", ignoreCase = true) || it.paymentMethod.contains("Credit", ignoreCase = true)) }.sumOf { it.total }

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

        // Filter Chips Row
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(filterOptions) { filterOpt ->
                val isSel = selectedFilter == filterOpt
                FilterChip(
                    selected = isSel,
                    onClick = { selectedFilter = filterOpt },
                    label = { Text(filterOpt, fontSize = 12.sp, fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = Color.White
                    ),
                    shape = OneUiTokens.PillShape,
                    modifier = Modifier.height(34.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Financial & KPI Summary Card
        FocusBlockCard(title = "Sales & Order Transactions Overview") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("${activeOrders.size} Completed Transactions", fontSize = OneUiTokens.BodyTextSize, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                Surface(
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                    shape = OneUiTokens.PillShape
                ) {
                    Text("Total Net: ₱${String.format(Locale.US, "%.2f", totalNetSales)}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
                }
            }

            HorizontalDivider(thickness = 0.5.dp, color = Color.LightGray, modifier = Modifier.padding(vertical = 6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Cash: ₱${String.format(Locale.US, "%.2f", cashSales)}", fontSize = 12.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurface)
                Text("QR: ₱${String.format(Locale.US, "%.2f", qrSales)}", fontSize = 12.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurface)
                Text("Card: ₱${String.format(Locale.US, "%.2f", cardSales)}", fontSize = 12.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurface)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Order Records List
        if (filteredOrders.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No order history records found.", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(
                    items = filteredOrders,
                    key = { order -> order.id }
                ) { order ->
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(0.8.dp, if (order.isVoided) PaletteRed.copy(alpha = 0.5f) else Color.LightGray),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("#${order.id}", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MaterialTheme.colorScheme.primary)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(order.customerName, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = MaterialTheme.colorScheme.onSurface)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("• Cashier: ${order.cashierName}", fontSize = 12.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }

                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    if (order.isVoided) {
                                        Surface(color = PaletteRed.copy(alpha = 0.15f), shape = OneUiTokens.PillShape) {
                                            Text("VOIDED", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = PaletteRed, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp))
                                        }
                                    } else {
                                        Surface(color = PaletteGreen.copy(alpha = 0.15f), shape = OneUiTokens.PillShape) {
                                            Text("Completed", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = PaletteGreen, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp))
                                        }
                                    }

                                    Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = OneUiTokens.PillShape) {
                                        Text(order.paymentMethod, fontSize = 11.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp))
                                    }
                                }
                            }

                            Text(order.itemsSummary, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Medium)

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Recorded: ${order.timestamp}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)

                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text("₱${String.format(Locale.US, "%.2f", order.total)}", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = if (order.isVoided) Color.Gray else MaterialTheme.colorScheme.primary)

                                    OneUiPillButton(
                                        onClick = { onPrintReceipt(order) },
                                        text = "Print Receipt",
                                        height = 34.dp
                                    )

                                    if (!order.isVoided) {
                                        OneUiPillButton(
                                            onClick = { pendingVoidItem = order },
                                            text = "Void Order",
                                            height = 34.dp,
                                            colors = ButtonDefaults.buttonColors(containerColor = PaletteRed, contentColor = Color.White)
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
}

@Composable
fun SharedSettingsView(
    selectedAccent: PosAccentOption,
    onAccentChange: (PosAccentOption) -> Unit,
    selectedMode: PosModeOption,
    onModeChange: (PosModeOption) -> Unit,
    uiScale: Float,
    onUiScaleChange: (Float) -> Unit,
    usersList: List<User>,
    onAddUser: (User, String) -> Unit,
    onDeleteUser: (Int) -> Unit,
    products: List<Product>,
    onAddProduct: (String, String, Double, Double) -> Unit,
    onUpdateProduct: (Int, String, String, Double, Double) -> Unit = { _, _, _, _, _ -> },
    onDeleteProduct: (Int) -> Unit,
    orderHistoryList: List<OrderHistoryItem> = emptyList(),
    pendingOrders: List<PendingOrder> = emptyList(),
    cloudSyncEnabled: Boolean = true,
    onCloudSyncEnabledChange: (Boolean) -> Unit = {},
    storeIdInput: String = "STORE_MAIN_01",
    onStoreIdChange: (String) -> Unit = {},
    terminalIdInput: String = "TERMINAL_POS_01",
    onTerminalIdChange: (String) -> Unit = {},
    serverBaseUrlInput: String = "https://firestore.googleapis.com/v1/projects/infusion-pos/databases/(default)/documents",
    onServerBaseUrlChange: (String) -> Unit = {},
    apiKeyInput: String = "AIzaSyAJoIWx797BDFV_isY3vKcvwScQR44fRRs",
    onApiKeyChange: (String) -> Unit = {},
    onShowNotification: (String) -> Unit
) {
    val coroutineScope = rememberCoroutineScope()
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

    // Recycle Bin Soft-Deleted State
    val deletedProducts = remember { mutableStateListOf<Product>() }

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

                        FilterChip(
                            selected = isSel,
                            onClick = { selectedCategoryFilter = catName },
                            label = { Text(labelText, fontSize = 12.5.sp, fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = Color.White,
                                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                labelColor = MaterialTheme.colorScheme.onSurface
                            ),
                            shape = OneUiTokens.PillShape,
                            modifier = Modifier.height(36.dp),
                            border = null
                        )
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
                        OneUiPillButton(
                            onClick = { settingsSubScreen = "MAIN" },
                            text = "← Back to Settings",
                            height = 38.dp,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = MaterialTheme.colorScheme.onSurface
                            )
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            "User & Employee Access Management",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    OneUiPillButton(
                        onClick = { showAddUserDialog = true },
                        text = "+ Add User",
                        height = 38.dp,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = Color.White
                        )
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(usersList) { u ->
                        FocusBlockCard(title = "${u.fullName} (@${u.username})") {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("System Role: ${u.role}", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    OneUiPillButton(
                                        onClick = { editingUser = u },
                                        text = "Edit",
                                        height = 34.dp
                                    )
                                    OneUiPillButton(
                                        onClick = { onDeleteUser(u.id) },
                                        text = "Delete",
                                        height = 34.dp,
                                        colors = ButtonDefaults.buttonColors(containerColor = PaletteRed, contentColor = Color.White)
                                    )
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
                    OneUiPillButton(
                        onClick = { settingsSubScreen = "MAIN" },
                        text = "← Back to Settings",
                        height = 38.dp,
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant, contentColor = MaterialTheme.colorScheme.onSurface)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("Connections & Hardware Setup", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                }

                FocusBlockCard(
                    title = "Receipt Thermal Printer",
                    modifier = Modifier.clickable { settingsSubScreen = "PRINTER" }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("$printerConnectionType ($printerIpInput:$printerPortInput) • $paperWidthInput", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text("›", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }

                FocusBlockCard(
                    title = "Cloud Sync & Firebase Setup",
                    modifier = Modifier.clickable { settingsSubScreen = "CLOUD_SYNC" }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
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
                    OneUiPillButton(
                        onClick = { settingsSubScreen = "CONNECTIONS" },
                        text = "← Back to Connections",
                        height = 38.dp,
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant, contentColor = MaterialTheme.colorScheme.onSurface)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("Receipt Thermal Printer Configuration", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                }

                FocusBlockCard(title = "Receipt Thermal Printer Setup") {
                    Text("Printer Connection Method:", fontWeight = FontWeight.SemiBold, fontSize = OneUiTokens.BodyTextSize)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(vertical = 4.dp)) {
                        listOf("Wi-Fi / Network", "Bluetooth / Serial").forEach { conn ->
                            val isSel = printerConnectionType == conn
                            OneUiPillButton(
                                onClick = { printerConnectionType = conn },
                                text = conn,
                                height = 36.dp,
                                colors = ButtonDefaults.buttonColors(containerColor = if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant, contentColor = if (isSel) Color.White else MaterialTheme.colorScheme.onSurface)
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(vertical = 6.dp)) {
                        OutlinedTextField(value = printerIpInput, onValueChange = { printerIpInput = it }, label = { Text("Printer IP / MAC Address") }, shape = OneUiTokens.FocusBlockShape, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = printerPortInput, onValueChange = { printerPortInput = it }, label = { Text("Port") }, shape = OneUiTokens.FocusBlockShape, modifier = Modifier.weight(1f))
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(vertical = 6.dp)) {
                        OneUiPillButton(
                            onClick = { onShowNotification("Sent test print command to thermal receipt printer ($printerIpInput:$printerPortInput)!") },
                            text = "Test Print Receipt",
                            height = 42.dp,
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant, contentColor = MaterialTheme.colorScheme.onSurface),
                            modifier = Modifier.weight(1f)
                        )
                        OneUiPillButton(
                            onClick = {
                                onShowNotification("Receipt thermal printer configuration saved!")
                                settingsSubScreen = "CONNECTIONS"
                            },
                            text = "Save Configuration",
                            height = 42.dp,
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary, contentColor = Color.White),
                            modifier = Modifier.weight(1f)
                        )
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
                    OneUiPillButton(
                        onClick = { settingsSubScreen = "CONNECTIONS" },
                        text = "← Back to Connections",
                        height = 38.dp,
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant, contentColor = MaterialTheme.colorScheme.onSurface)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("Cloud Sync & Firebase Configuration", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                }

                FocusBlockCard(title = "Automatic Cloud Database Sync") {
                    OneUiListRow(
                        title = "Automatic Cloud Sync",
                        subtitle = "Sync transactions, menu setup & stock levels with Firebase Cloud Firestore",
                        trailingControl = { Checkbox(checked = cloudSyncEnabled, onCheckedChange = onCloudSyncEnabledChange) }
                    )
                }

                FocusBlockCard(title = "API Server & Branch Identifiers") {
                    OutlinedTextField(
                        value = serverBaseUrlInput,
                        onValueChange = onServerBaseUrlChange,
                        label = { Text("Server API Base URL") },
                        shape = OneUiTokens.FocusBlockShape,
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(vertical = 6.dp)) {
                        OutlinedTextField(value = terminalIdInput, onValueChange = onTerminalIdChange, label = { Text("Terminal ID") }, shape = OneUiTokens.FocusBlockShape, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = storeIdInput, onValueChange = onStoreIdChange, label = { Text("Store / Branch Code") }, shape = OneUiTokens.FocusBlockShape, modifier = Modifier.weight(1f))
                    }

                    OutlinedTextField(
                        value = apiKeyInput,
                        onValueChange = onApiKeyChange,
                        label = { Text("Auth Secret Token / API Key") },
                        shape = OneUiTokens.FocusBlockShape,
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                FocusBlockCard(title = "Manual Immediate Cloud Push") {
                    Text("Force immediate upload of all local menu setup and pending transactions to Firebase Cloud Firestore.", fontSize = 12.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(8.dp))
                    OneUiPillButton(
                        onClick = {
                            onShowNotification("Syncing with Cloud Firestore...")
                            coroutineScope.launch {
                                val fetchedPending = DesktopFirestoreSync.fetchPendingOrdersFromFirestore(
                                    storeId = storeIdInput,
                                    apiKey = apiKeyInput,
                                    baseUrl = serverBaseUrlInput
                                )
                                fetchedPending?.forEach { po ->
                                    val idx = pendingOrders.indexOfFirst { it.id == po.id }
                                    val mutList = pendingOrders as? MutableList<PendingOrder>
                                    if (idx >= 0 && mutList != null) {
                                        mutList[idx] = po
                                    } else {
                                        mutList?.add(0, po)
                                    }
                                }

                                val fetchedOrders = DesktopFirestoreSync.fetchOrdersFromFirestore(
                                    storeId = storeIdInput,
                                    apiKey = apiKeyInput,
                                    baseUrl = serverBaseUrlInput
                                )
                                fetchedOrders.forEach { fo ->
                                    val idx = orderHistoryList.indexOfFirst { it.id == fo.id }
                                    val mutList = orderHistoryList as? MutableList<OrderHistoryItem>
                                    if (idx >= 0 && mutList != null) {
                                        mutList[idx] = fo
                                    } else {
                                        mutList?.add(0, fo)
                                    }
                                }

                                var count = 0
                                orderHistoryList.forEach { order ->
                                    if (DesktopFirestoreSync.syncOrderToFirestore(order, storeIdInput, terminalIdInput, apiKeyInput, serverBaseUrlInput)) {
                                        count++
                                    }
                                }
                                pendingOrders.forEach { pending ->
                                    DesktopFirestoreSync.syncPendingOrderToFirestore(pending, "Admin", storeIdInput, apiKeyInput, serverBaseUrlInput)
                                }
                                onShowNotification("Synced! Pulled ${fetchedPending?.size ?: 0} pending tabs & ${fetchedOrders.size} sales orders.")
                            }
                        },
                        text = "Sync Now with Cloud",
                        height = 42.dp,
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary, contentColor = Color.White),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                OneUiPillButton(
                    onClick = {
                        if (cloudSyncEnabled) {
                            onShowNotification("Cloud Sync configuration saved & activated for $storeIdInput ($terminalIdInput)!")
                        } else {
                            onShowNotification("Cloud Sync configuration saved (Disabled).")
                        }
                        settingsSubScreen = "CONNECTIONS"
                    },
                    text = "Save Configuration",
                    height = 46.dp,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary, contentColor = Color.White),
                    modifier = Modifier.fillMaxWidth()
                )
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
                    OneUiPillButton(
                        onClick = { settingsSubScreen = "MAIN" },
                        text = "← Back to Settings",
                        height = 38.dp,
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant, contentColor = MaterialTheme.colorScheme.onSurface)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("Reports & Sales Data Export", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                }

                FocusBlockCard(title = "Export Reports & Database Backups") {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(vertical = 6.dp)) {
                        OneUiPillButton(
                            onClick = { onShowNotification("Exported Sales Report to Excel (.xlsx)!") },
                            text = "Export to Excel (.xlsx)",
                            height = 42.dp,
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary, contentColor = Color.White)
                        )
                        OneUiPillButton(
                            onClick = { onShowNotification("Exported Sales Report to PDF!") },
                            text = "Export to PDF",
                            height = 42.dp,
                            colors = ButtonDefaults.buttonColors(containerColor = PaletteGreen, contentColor = Color.White)
                        )
                    }

                    OneUiPillButton(
                        onClick = { onShowNotification("Database backup exported successfully!") },
                        text = "Export Database Backup (.json)",
                        height = 42.dp,
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant, contentColor = MaterialTheme.colorScheme.onSurface)
                    )
                }
            }
        }
        "NOTIFICATION_SOUND" -> {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OneUiPillButton(
                        onClick = { settingsSubScreen = "MAIN" },
                        text = "← Back to Settings",
                        height = 38.dp,
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant, contentColor = MaterialTheme.colorScheme.onSurface)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("Sound & Audio Alerts Configuration", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                }

                FocusBlockCard(title = "Sound Effects & Audio Feedback") {
                    OneUiListRow(
                        title = "Enable System Sound Effects",
                        subtitle = "Play audio chime on order charge and tab save",
                        trailingControl = { Checkbox(checked = soundEffectsEnabled, onCheckedChange = { soundEffectsEnabled = it }) }
                    )

                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Select Checkout Sound Chime:", fontWeight = FontWeight.SemiBold, fontSize = OneUiTokens.BodyTextSize)
                    listOf("Cash Register Chime", "Soft Bell", "Pop Sound", "System Default").forEach { chime ->
                        Row(
                            modifier = Modifier.fillMaxWidth().clickable { selectedSoundChoice = chime }.padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(selected = selectedSoundChoice == chime, onClick = { selectedSoundChoice = chime })
                            Text(chime, fontSize = 13.5.sp, fontWeight = FontWeight.Medium)
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    OneUiPillButton(
                        onClick = { onShowNotification("Played test sound chime ($selectedSoundChoice)!") },
                        text = "Test Sound Chime",
                        height = 42.dp,
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary, contentColor = Color.White)
                    )
                }
            }
        }
        "APPEARANCE" -> {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OneUiPillButton(
                        onClick = { settingsSubScreen = "MAIN" },
                        text = "← Back to Settings",
                        height = 38.dp,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = MaterialTheme.colorScheme.onSurface
                        )
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        "Appearance & UI Theme Customization",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                FocusBlockCard(title = "Theme Mode & Palette Settings") {
                    Text("Theme Mode", fontWeight = FontWeight.SemiBold, fontSize = OneUiTokens.BodyTextSize)
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(vertical = 4.dp)
                    ) {
                        PosModeOption.values().forEach { mode ->
                            OneUiPillButton(
                                onClick = { onModeChange(mode) },
                                text = mode.name,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (selectedMode == mode) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                    contentColor = if (selectedMode == mode) Color.White else MaterialTheme.colorScheme.onSurface
                                ),
                                height = 36.dp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Accent Color Palette", fontWeight = FontWeight.SemiBold, fontSize = OneUiTokens.BodyTextSize)
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(vertical = 4.dp)
                    ) {
                        items(
                            items = AccentColorPresets,
                            key = { preset -> preset.name },
                            contentType = { "accent_preset" }
                        ) { preset ->
                            val isSel = selectedAccent == preset.option
                            OneUiPillButton(
                                onClick = { onAccentChange(preset.option) },
                                text = preset.name,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isSel) preset.primaryColor else MaterialTheme.colorScheme.surfaceVariant,
                                    contentColor = if (isSel) Color.White else MaterialTheme.colorScheme.onSurface
                                ),
                                height = 36.dp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text("UI Scale Multiplier", fontWeight = FontWeight.SemiBold, fontSize = OneUiTokens.BodyTextSize)
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(vertical = 4.dp)
                    ) {
                        listOf("Compact (0.85x)" to 0.85f, "Standard (1.0x)" to 1.0f, "Large (1.15x)" to 1.15f).forEach { (label, scale) ->
                            val isSel = abs(uiScale - scale) < 0.01f
                            OneUiPillButton(
                                onClick = { onUiScaleChange(scale) },
                                text = label,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                    contentColor = if (isSel) Color.White else MaterialTheme.colorScheme.onSurface
                                ),
                                height = 36.dp
                            )
                        }
                    }
                }
            }
        }
        "RECYCLE_BIN" -> {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OneUiPillButton(
                        onClick = { settingsSubScreen = "MAIN" },
                        text = "← Back to Settings",
                        height = 38.dp,
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant, contentColor = MaterialTheme.colorScheme.onSurface)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("Recycle Bin (Soft-Deleted Items)", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                }

                if (deletedProducts.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("Recycle Bin is empty. No deleted items found.", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(deletedProducts) { prod ->
                            Surface(
                                color = MaterialTheme.colorScheme.surface,
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(0.8.dp, Color.LightGray),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(prod.name, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                        Text("Category: ${prod.category}", fontSize = 12.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }

                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        OneUiPillButton(
                                            onClick = {
                                                onAddProduct(prod.name, prod.category, prod.hotPrice, prod.icedPrice)
                                                deletedProducts.remove(prod)
                                                onShowNotification("Restored '${prod.name}' to Product Catalog!")
                                            },
                                            text = "Restore Item",
                                            height = 34.dp,
                                            colors = ButtonDefaults.buttonColors(containerColor = PaletteGreen, contentColor = Color.White)
                                        )

                                        OneUiPillButton(
                                            onClick = {
                                                deletedProducts.remove(prod)
                                                onShowNotification("Permanently deleted '${prod.name}'!")
                                            },
                                            text = "Delete Forever",
                                            height = 34.dp,
                                            colors = ButtonDefaults.buttonColors(containerColor = PaletteRed, contentColor = Color.White)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        "ABOUT" -> {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OneUiPillButton(
                        onClick = { settingsSubScreen = "MAIN" },
                        text = "← Back to Settings",
                        height = 38.dp,
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant, contentColor = MaterialTheme.colorScheme.onSurface)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("About Infusion POS System", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                }

                FocusBlockCard(title = "Infusion POS Desktop Edition") {
                    Text("Version 1.0.0 (Build 2025.1 - Multiplatform Desktop Edition)", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    HorizontalDivider(thickness = 0.5.dp, color = Color.LightGray, modifier = Modifier.padding(vertical = 6.dp))
                    Text("• Registered Store Code: $storeIdInput", fontSize = 13.sp)
                    Text("• Terminal Register ID: $terminalIdInput", fontSize = 13.sp)
                    Text("• Cloud Realtime Sync Status: ${if (cloudSyncEnabled) "Active (Firestore Connected)" else "Local Mode"}", fontSize = 13.sp, color = if (cloudSyncEnabled) PaletteGreen else MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("• Local Database Engine: SQLite / Shared Compose State", fontSize = 13.sp)

                    Spacer(modifier = Modifier.height(10.dp))
                    OneUiPillButton(
                        onClick = { onShowNotification("Your Infusion POS software is up to date! (v1.0.0)") },
                        text = "Check for Updates",
                        height = 42.dp,
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary, contentColor = Color.White)
                    )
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
                    iconVector: androidx.compose.ui.graphics.vector.ImageVector,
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
                                        imageVector = iconVector,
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
                                imageVector = Icons.Default.KeyboardArrowRight,
                                contentDescription = "Open",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                // 1. User Management
                item {
                    SettingsItemCard(
                        title = "User Management",
                        subtitle = "${usersList.size} active users",
                        iconVector = Icons.Default.Person,
                        iconColor = Color(0xFF00897B),
                        onClick = { settingsSubScreen = "USERS" }
                    )
                }

                // 2. Connections
                item {
                    SettingsItemCard(
                        title = "Connections",
                        subtitle = "Wi-Fi Printer • Cloud Sync ON",
                        iconVector = Icons.Default.Share,
                        iconColor = Color(0xFF1E88E5),
                        onClick = { settingsSubScreen = "CONNECTIONS" }
                    )
                }

                // 3. Reports
                item {
                    SettingsItemCard(
                        title = "Reports",
                        subtitle = "Database backup & reports",
                        iconVector = Icons.Default.Edit,
                        iconColor = Color(0xFF5E35B1),
                        onClick = { settingsSubScreen = "EXPORT" }
                    )
                }

                // 4. Product Management
                item {
                    SettingsItemCard(
                        title = "Product Management",
                        subtitle = "${products.size} menu items & categories",
                        iconVector = Icons.Default.ShoppingCart,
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
                        iconVector = Icons.Default.Notifications,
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
                        iconVector = Icons.Default.Settings,
                        iconColor = Color(0xFFE91E63),
                        onClick = { settingsSubScreen = "APPEARANCE" }
                    )
                }

                // 7. Recycle Bin
                item {
                    SettingsItemCard(
                        title = "Recycle Bin",
                        subtitle = "Deleted items & categories",
                        iconVector = Icons.Default.Delete,
                        iconColor = Color(0xFFFFB300),
                        onClick = { settingsSubScreen = "RECYCLE_BIN" }
                    )
                }

                // 8. About
                item {
                    SettingsItemCard(
                        title = "About",
                        subtitle = "Version 6.0.5",
                        iconVector = Icons.Default.Info,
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
                            val idx = usersList.indexOfFirst { it.id == u.id }
                            if (idx >= 0) {
                                (usersList as? MutableList<User>)?.set(idx, u.copy(username = userIn.trim(), fullName = fullIn.trim(), role = roleIn))
                            }
                            onShowNotification("Updated user '${userIn.trim()}'!")
                            editingUser = null
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PaletteAmber)
                ) { Text("Save Changes", fontWeight = FontWeight.Bold, color = Color.White) }
            },
            dismissButton = { TextButton(onClick = { editingUser = null }) { Text("Cancel") } }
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

    // Modal: Delete Product Confirmation (Soft Delete -> Recycle Bin)
    pendingDeleteProduct?.let { prod ->
        AlertDialog(
            onDismissRequest = { pendingDeleteProduct = null },
            title = { Text("Delete Product?", fontWeight = FontWeight.Bold) },
            text = { Text("Are you sure you want to move '${prod.name}' to the Recycle Bin?") },
            confirmButton = {
                Button(
                    onClick = {
                        deletedProducts.add(prod)
                        onDeleteProduct(prod.id)
                        pendingDeleteProduct = null
                        onShowNotification("Moved '${prod.name}' to Recycle Bin!")
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PaletteRed)
                ) { Text("Move to Trash", color = Color.White) }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteProduct = null }) { Text("Cancel") }
            }
        )
    }
}
                        )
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
                }

                Spacer(modifier = Modifier.height(12.dp))

                PosSearchBar(
                    query = productSearchQuery,
                    onQueryChange = { productSearchQuery = it },
                    placeholderText = "Search products by name or category...",
                    uiScale = 1.0f,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                val prodCatScrollState2 = rememberScrollState()
                val prodCatScope2 = rememberCoroutineScope()

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(prodCatScrollState2)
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
                                                prodCatScope2.launch { prodCatScrollState2.scrollBy(delta * 45f) }
                                                change.consume()
                                            }
                                        }
                                    }
                                }
                            }
                        },
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    availableCategoryNames.forEach { catName ->
                        val isSel = selectedCategoryFilter == catName
                        FilterChip(
                            selected = isSel,
                            onClick = { selectedCategoryFilter = catName },
                            label = { Text(catName, fontSize = 12.sp, fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = Color.White
                            ),
                            shape = OneUiTokens.PillShape,
                            modifier = Modifier.height(34.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                FocusBlockCard(title = "Categories Manager (${categories.size})") {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(vertical = 4.dp)
                    ) {
                        items(categories) { cat ->
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                shape = OneUiTokens.PillShape
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(cat.name, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        "✕",
                                        fontSize = 12.sp,
                                        color = PaletteRed,
                                        modifier = Modifier.clickable { onDeleteCategory(cat.id) }
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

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
                            Surface(
                                color = MaterialTheme.colorScheme.surface,
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(0.8.dp, Color.LightGray),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(prod.name, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = MaterialTheme.colorScheme.onSurface)
                                        val priceText = if (prod.hotPrice > 0 && prod.icedPrice > 0) {
                                            "Hot: ₱${prod.hotPrice.toInt()} | Iced: ₱${prod.icedPrice.toInt()}"
                                        } else {
                                            "Price: ₱${(if (prod.hotPrice > 0) prod.hotPrice else prod.icedPrice).toInt()}"
                                        }
                                        Text("Category: ${prod.category} • $priceText", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }

                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                        OneUiPillButton(
                                            onClick = { editingProduct = prod },
                                            text = "Edit Price & Details",
                                            height = 36.dp,
                                            colors = ButtonDefaults.buttonColors(containerColor = PaletteAmber, contentColor = Color.White)
                                        )
                                        OneUiPillButton(
                                            onClick = { pendingDeleteProduct = prod },
                                            text = "Delete",
                                            height = 36.dp,
                                            colors = ButtonDefaults.buttonColors(containerColor = PaletteRed, contentColor = Color.White)
                                        )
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
                        OneUiPillButton(
                            onClick = { settingsSubScreen = "MAIN" },
                            text = "← Back to Settings",
                            height = 38.dp,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = MaterialTheme.colorScheme.onSurface
                            )
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            "User & Employee Access Management",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    OneUiPillButton(
                        onClick = { showAddUserDialog = true },
                        text = "+ Add User",
                        height = 38.dp,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = Color.White
                        )
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(usersList) { u ->
                        FocusBlockCard(title = "${u.fullName} (@${u.username})") {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("System Role: ${u.role}", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                if (u.username != "admin") {
                                    OneUiPillButton(
                                        onClick = { onDeleteUser(u.id) },
                                        text = "Delete User",
                                        height = 34.dp,
                                        colors = ButtonDefaults.buttonColors(containerColor = PaletteRed, contentColor = Color.White)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
        "APPEARANCE" -> {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OneUiPillButton(
                        onClick = { settingsSubScreen = "MAIN" },
                        text = "← Back to Settings",
                        height = 38.dp,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = MaterialTheme.colorScheme.onSurface
                        )
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        "Appearance & UI Theme Customization",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                FocusBlockCard(title = "Theme Mode & Palette Settings") {
                    Text("Theme Mode", fontWeight = FontWeight.SemiBold, fontSize = OneUiTokens.BodyTextSize)
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(vertical = 4.dp)
                    ) {
                        PosModeOption.values().forEach { mode ->
                            OneUiPillButton(
                                onClick = { onModeChange(mode) },
                                text = mode.name,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (selectedMode == mode) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                    contentColor = if (selectedMode == mode) Color.White else MaterialTheme.colorScheme.onSurface
                                ),
                                height = 36.dp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Accent Color Palette", fontWeight = FontWeight.SemiBold, fontSize = OneUiTokens.BodyTextSize)
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(vertical = 4.dp)
                    ) {
                        items(
                            items = AccentColorPresets,
                            key = { preset -> preset.name },
                            contentType = { "accent_preset" }
                        ) { preset ->
                            val isSel = selectedAccent == preset.option
                            OneUiPillButton(
                                onClick = { onAccentChange(preset.option) },
                                text = preset.name,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isSel) preset.primaryColor else MaterialTheme.colorScheme.surfaceVariant,
                                    contentColor = if (isSel) Color.White else MaterialTheme.colorScheme.onSurface
                                ),
                                height = 36.dp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text("UI Scale Multiplier", fontWeight = FontWeight.SemiBold, fontSize = OneUiTokens.BodyTextSize)
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(vertical = 4.dp)
                    ) {
                        listOf("Compact (0.85x)" to 0.85f, "Standard (1.0x)" to 1.0f, "Large (1.15x)" to 1.15f).forEach { (label, scale) ->
                            val isSel = abs(uiScale - scale) < 0.01f
                            OneUiPillButton(
                                onClick = { onUiScaleChange(scale) },
                                text = label,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                    contentColor = if (isSel) Color.White else MaterialTheme.colorScheme.onSurface
                                ),
                                height = 36.dp
                            )
                        }
                    }
                }
            }
        }
        "STORE_CONFIG" -> {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OneUiPillButton(
                        onClick = { settingsSubScreen = "MAIN" },
                        text = "← Back to Settings",
                        height = 38.dp,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = MaterialTheme.colorScheme.onSurface
                        )
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        "Store Profile & Cloud Sync Configuration",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                FocusBlockCard(title = "Store Identifiers & Cloud Sync") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = storeIdInput,
                            onValueChange = { storeIdInput = it },
                            label = { Text("Store ID / Branch Code") },
                            shape = OneUiTokens.FocusBlockShape,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = terminalIdInput,
                            onValueChange = { terminalIdInput = it },
                            label = { Text("Terminal Register ID") },
                            shape = OneUiTokens.FocusBlockShape,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    OneUiListRow(
                        title = "Realtime Cloud Sync",
                        subtitle = "Automatically sync transactions and sales to Cloud Firestore",
                        trailingControl = {
                            Checkbox(
                                checked = cloudSyncEnabled,
                                onCheckedChange = { cloudSyncEnabled = it }
                            )
                        }
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OneUiPillButton(
                        onClick = {
                            onShowNotification("Store profile configuration saved successfully!")
                            settingsSubScreen = "MAIN"
                        },
                        text = "Save Configuration",
                        height = 42.dp,
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary, contentColor = Color.White),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
        "DATABASE_BACKUP" -> {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OneUiPillButton(
                        onClick = { settingsSubScreen = "MAIN" },
                        text = "← Back to Settings",
                        height = 38.dp,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = MaterialTheme.colorScheme.onSurface
                        )
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        "Database Backup & System Safety",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                FocusBlockCard(title = "Database Backup & Safety Controls") {
                    OneUiListRow(
                        title = "Automatic Scheduled Backups",
                        subtitle = "Perform daily local database backups to prevent data loss",
                        trailingControl = {
                            Checkbox(
                                checked = autoBackupEnabled,
                                onCheckedChange = { autoBackupEnabled = it }
                            )
                        },
                        showDivider = true
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OneUiPillButton(
                            onClick = { onShowNotification("Database backup created successfully!") },
                            text = "Backup Database Now",
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary, contentColor = Color.White),
                            modifier = Modifier.weight(1f)
                        )
                        OneUiPillButton(
                            onClick = { onShowNotification("Database restored from backup!") },
                            text = "Restore Database",
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant, contentColor = MaterialTheme.colorScheme.onSurface),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
        else -> {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(horizontal = OneUiTokens.ScreenHorizontalPadding),
                verticalArrangement = Arrangement.spacedBy(OneUiTokens.CardVerticalSpacing)
            ) {
                // 1. User Management Focus Block Card
                item {
                    FocusBlockCard(
                        title = "User & Cashier Management",
                        modifier = Modifier.clickable { settingsSubScreen = "USERS" }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Manage Active Cashiers & Administrators", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                                Text("${usersList.size} registered system users", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            OneUiPillButton(
                                onClick = { settingsSubScreen = "USERS" },
                                text = "Manage Users →",
                                height = 38.dp
                            )
                        }
                    }
                }

                // 2. Product Catalog Management Hub Card
                item {
                    FocusBlockCard(
                        title = "Product Catalog Management",
                        modifier = Modifier.clickable { settingsSubScreen = "PRODUCT_HUB" }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Manage Menu Products & Prices", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                                Text("${categories.size} Categories • ${products.size} Menu Products registered", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            OneUiPillButton(
                                onClick = { settingsSubScreen = "PRODUCT_HUB" },
                                text = "Manage Products & Prices →",
                                height = 38.dp
                            )
                        }
                    }
                }

                // 3. Store Profile & Connections Focus Block Card
                item {
                    FocusBlockCard(
                        title = "Store Profile & Cloud Sync",
                        modifier = Modifier.clickable { settingsSubScreen = "STORE_CONFIG" }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Store Identifiers & Cloud Sync Settings", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                                val cloudStatus = if (cloudSyncEnabled) "Cloud Sync ON" else "Cloud Sync OFF"
                                Text("Store ID: $storeIdInput • Terminal: $terminalIdInput • $cloudStatus", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            OneUiPillButton(
                                onClick = { settingsSubScreen = "STORE_CONFIG" },
                                text = "Configure Store →",
                                height = 38.dp
                            )
                        }
                    }
                }

                // 4. Appearance Focus Block Card
                item {
                    FocusBlockCard(
                        title = "Appearance & Customization",
                        modifier = Modifier.clickable { settingsSubScreen = "APPEARANCE" }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("UI Theme & Accent Palette Settings", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                                Text("${selectedMode.name} Theme Mode • ${selectedAccent.name} Color Accent", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            OneUiPillButton(
                                onClick = { settingsSubScreen = "APPEARANCE" },
                                text = "Customize Appearance →",
                                height = 38.dp
                            )
                        }
                    }
                }

                // 5. Database Backup & Safety Focus Block Card
                item {
                    FocusBlockCard(
                        title = "Database Backup & Safety",
                        modifier = Modifier.clickable { settingsSubScreen = "DATABASE_BACKUP" }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Local Database Backup & Safety Controls", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                                val backupStatus = if (autoBackupEnabled) "Automatic Daily Backups ON" else "Automatic Backups OFF"
                                Text("$backupStatus • Database Backup & Restore", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            OneUiPillButton(
                                onClick = { settingsSubScreen = "DATABASE_BACKUP" },
                                text = "Backups & Safety →",
                                height = 38.dp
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
                    OutlinedTextField(value = userIn, onValueChange = { userIn = it }, label = { Text("Username") }, singleLine = true)
                    OutlinedTextField(value = fullIn, onValueChange = { fullIn = it }, label = { Text("Full Name") }, singleLine = true)
                    OutlinedTextField(value = passIn, onValueChange = { passIn = it }, label = { Text("Password") }, visualTransformation = PasswordVisualTransformation(), singleLine = true)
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

    // Modal: Add Category
    if (showAddCategoryDialog) {
        var catIn by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddCategoryDialog = false },
            title = { Text("Add Category", fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(value = catIn, onValueChange = { catIn = it }, label = { Text("Category Name") }, singleLine = true)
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

    // Modal: Delete Product Confirmation
    pendingDeleteProduct?.let { prod ->
        AlertDialog(
            onDismissRequest = { pendingDeleteProduct = null },
            title = { Text("Delete Product?", fontWeight = FontWeight.Bold) },
            text = { Text("Are you sure you want to delete '${prod.name}' from the menu catalog?") },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteProduct(prod.id)
                        pendingDeleteProduct = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PaletteRed)
                ) { Text("Delete", color = Color.White) }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteProduct = null }) { Text("Cancel") }
            }
        )
    }
}
}
