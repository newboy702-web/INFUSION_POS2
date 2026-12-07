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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
import com.example.infusion_pos.shared.theme.PaletteRed
import com.example.infusion_pos.shared.theme.PosAccentOption
import com.example.infusion_pos.shared.theme.PosModeOption
import kotlin.math.abs

val defaultSampleCategories = listOf(
    CategoryItem(1, "Classic Coffee"),
    CategoryItem(2, "Non-Coffee"),
    CategoryItem(3, "Signature Infusions"),
    CategoryItem(4, "Botanical Brews"),
    CategoryItem(5, "All-Day Breakfast"),
    CategoryItem(6, "Pasta Specials"),
    CategoryItem(7, "Mains & Sandwiches"),
    CategoryItem(8, "Savory Snacks"),
    CategoryItem(9, "Add-on Extras"),
    CategoryItem(10, "Pastries"),
    CategoryItem(11, "Souvenirs")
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
    Product(13, "Turkish Coffee", "Classic Coffee", 100.0, 120.0),

    Product(14, "Matcha Latte", "Non-Coffee", 110.0, 130.0),
    Product(15, "Strawberry & Matcha", "Non-Coffee", 0.0, 130.0),
    Product(16, "Strawberry Blink", "Non-Coffee", 0.0, 130.0),
    Product(17, "Signature Chocolate", "Non-Coffee", 110.0, 130.0),
    Product(18, "Taro Latte", "Non-Coffee", 100.0, 120.0),
    Product(19, "Red Velvet Latte", "Non-Coffee", 100.0, 120.0),

    Product(20, "Strawberry & Kiwi", "Signature Infusions", 0.0, 80.0),
    Product(21, "Lychee & Cherry", "Signature Infusions", 0.0, 80.0),
    Product(22, "Honey Ginger & Mango", "Signature Infusions", 0.0, 80.0),
    Product(23, "Cucumber & Lime", "Signature Infusions", 0.0, 80.0),
    Product(24, "Lemon & Passion Fruit", "Signature Infusions", 0.0, 80.0),

    Product(25, "Summer Blossoms", "Botanical Brews", 60.0, 75.0),
    Product(26, "Lavender Haze", "Botanical Brews", 60.0, 75.0),
    Product(27, "Midnight Meadow", "Botanical Brews", 60.0, 75.0),
    Product(28, "Imperial Leaf", "Botanical Brews", 60.0, 75.0),
    Product(29, "Velvet Petal", "Botanical Brews", 60.0, 75.0),
    Product(30, "Scarlet Sip", "Botanical Brews", 60.0, 75.0),

    Product(31, "Pomodoro", "Pasta Specials", 0.0, 140.0),
    Product(32, "Carbonara", "Pasta Specials", 0.0, 150.0),
    Product(33, "Pesto", "Pasta Specials", 0.0, 160.0),
    Product(34, "Chicken Parmigiana", "Pasta Specials", 0.0, 199.0),
    Product(35, "Bolognese Pasta", "Pasta Specials", 0.0, 150.0),

    Product(36, "Spam", "All-Day Breakfast", 0.0, 120.0),
    Product(37, "Corned Beef", "All-Day Breakfast", 0.0, 120.0),
    Product(38, "Hotdog", "All-Day Breakfast", 0.0, 120.0),
    Product(39, "Burger Steak", "All-Day Breakfast", 0.0, 130.0),
    Product(40, "Honey Soy Chicken", "All-Day Breakfast", 0.0, 130.0),
    Product(41, "Tapsilog", "All-Day Breakfast", 0.0, 140.0),

    Product(42, "Solo Classic Ham Pizza", "Mains & Sandwiches", 0.0, 89.0),
    Product(43, "Pita Wrap", "Mains & Sandwiches", 0.0, 129.0),
    Product(44, "Burger", "Mains & Sandwiches", 0.0, 99.0),
    Product(45, "Chicken Fillet Sandwich", "Mains & Sandwiches", 0.0, 109.0),
    Product(46, "Club Sandwich", "Mains & Sandwiches", 0.0, 149.0),
    Product(47, "Tuna Melt Sandwich", "Mains & Sandwiches", 0.0, 119.0),

    Product(48, "French Fries", "Savory Snacks", 0.0, 60.0),
    Product(49, "Fries Overload", "Savory Snacks", 0.0, 120.0),
    Product(50, "Loaded Nachos", "Savory Snacks", 0.0, 130.0),
    Product(51, "Siomai", "Savory Snacks", 0.0, 30.0),
    Product(52, "Mozzarella Sticks", "Savory Snacks", 0.0, 120.0),
    Product(53, "Chicken Wings", "Savory Snacks", 0.0, 160.0),

    Product(54, "Extra Espresso Shot", "Add-on Extras", 0.0, 30.0),
    Product(55, "Flavored Syrup", "Add-on Extras", 0.0, 20.0),
    Product(56, "Whipped Cream", "Add-on Extras", 0.0, 30.0),
    Product(57, "Oat Milk", "Add-on Extras", 0.0, 35.0),
    Product(58, "Plain Rice", "Add-on Extras", 0.0, 20.0),
    Product(59, "Garlic Rice", "Add-on Extras", 0.0, 25.0),
    Product(60, "French Toast", "Add-on Extras", 0.0, 45.0),
    Product(61, "Pancake", "Add-on Extras", 0.0, 60.0),

    Product(62, "Butter Croissant", "Pastries", 0.0, 80.0),
    Product(63, "Blueberry Muffin", "Pastries", 0.0, 95.0),
    Product(64, "Chocolate Chip Cookie", "Pastries", 0.0, 65.0),
    Product(65, "Cinnamon Roll", "Pastries", 0.0, 85.0),
    Product(66, "Cheese Danish", "Pastries", 0.0, 90.0),
    Product(67, "Chocolate Brownie", "Pastries", 0.0, 75.0),

    Product(68, "Infusion Coffee Mug", "Souvenirs", 0.0, 250.0),
    Product(69, "Infusion Tote Bag", "Souvenirs", 0.0, 180.0),
    Product(70, "Infusion Tumbler", "Souvenirs", 0.0, 350.0),
    Product(71, "Infusion Espresso Cup", "Souvenirs", 0.0, 200.0),
    Product(72, "Infusion Drip Bag Pack", "Souvenirs", 0.0, 300.0),
    Product(73, "Infusion Key Ring", "Souvenirs", 0.0, 100.0)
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
    var selectedAccent by remember { mutableStateOf(PosAccentOption.CLASSIC_DARK) }
    var selectedMode by remember { mutableStateOf(PosModeOption.LIGHT) }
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
    var serverBaseUrlInput by remember { mutableStateOf("https://api.infusioncafe.com/") }
    var apiKeyInput by remember { mutableStateOf("Bearer ADMIN_SECRET_TOKEN") }

    var selectedVariantProduct by remember { mutableStateOf<Product?>(null) }
    var showPayDialog by remember { mutableStateOf(false) }
    var showSaveDialog by remember { mutableStateOf(false) }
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

    LaunchedEffect(cloudSyncEnabled, storeIdInput, serverBaseUrlInput, apiKeyInput) {
        if (cloudSyncEnabled) {
            while (true) {
                try {
                    val fetchedCategories = DesktopFirestoreSync.fetchCategoriesFromFirestore(
                        storeId = storeIdInput,
                        apiKey = apiKeyInput,
                        baseUrl = serverBaseUrlInput
                    )
                    if (fetchedCategories.isNotEmpty()) {
                        categoriesList.removeAll { local ->
                            fetchedCategories.none { cloud -> cloud.id == local.id || cloud.name.trim().equals(local.name.trim(), ignoreCase = true) }
                        }
                        fetchedCategories.forEach { fc ->
                            val idx = categoriesList.indexOfFirst { it.id == fc.id || it.name.trim().equals(fc.name.trim(), ignoreCase = true) }
                            if (idx >= 0) {
                                categoriesList[idx] = fc
                            } else {
                                categoriesList.add(fc)
                            }
                        }
                    }

                    val fetchedProducts = DesktopFirestoreSync.fetchProductsFromFirestore(
                        storeId = storeIdInput,
                        apiKey = apiKeyInput,
                        baseUrl = serverBaseUrlInput
                    )
                    if (fetchedProducts.isNotEmpty()) {
                        fetchedProducts.forEach { fp ->
                            val idx = productsList.indexOfFirst { it.name.trim().equals(fp.name.trim(), ignoreCase = true) || (it.id == fp.id && it.id > 0) }
                            if (idx >= 0) {
                                productsList[idx] = fp
                            } else {
                                productsList.add(fp)
                            }
                        }

                        defaultSampleProducts.forEach { sampleProd ->
                            if (fetchedProducts.none { cloud -> cloud.name.trim().equals(sampleProd.name.trim(), ignoreCase = true) }) {
                                coroutineScope.launch {
                                    DesktopFirestoreSync.syncProductToFirestore(sampleProd, storeIdInput, apiKeyInput, serverBaseUrlInput)
                                }
                            }
                        }
                    }

                    val fetchedPending = DesktopFirestoreSync.fetchPendingOrdersFromFirestore(
                        storeId = storeIdInput,
                        apiKey = apiKeyInput,
                        baseUrl = serverBaseUrlInput
                    )
                    fetchedPending.forEach { po ->
                        val idx = pendingOrders.indexOfFirst { it.id == po.id }
                        if (idx >= 0) {
                            pendingOrders[idx] = po
                        } else {
                            pendingOrders.add(0, po)
                        }
                    }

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
                kotlinx.coroutines.delay(3000L)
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
                                                    RoundedCornerShape(6.dp)
                                                )
                                                .clickable { selectedTab = index }
                                                .padding(horizontal = 12.dp, vertical = 8.dp)
                                        ) {
                                            Text(
                                                text = title,
                                                color = Color.White,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                fontSize = 13.sp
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
                                        activeUserSession = null
                                        onLogout()
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = PaletteRed),
                                    shape = RoundedCornerShape(4.dp),
                                    modifier = Modifier.height(36.dp)
                                ) {
                                    Text("Logout", fontSize = 12.sp, color = Color.White, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                // Notification Toast / Alert Banner
                notificationMessage?.let { msg ->
                    Surface(
                        color = PaletteGreen,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { notificationMessage = null }
                    ) {
                        Text(
                            text = msg,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.5.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(8.dp)
                        )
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
                                        DesktopFirestoreSync.syncOrderToFirestore(voidedOrder, storeIdInput, terminalIdInput, apiKeyInput, serverBaseUrlInput)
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
                            onAddUser = { user, _ ->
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
                                val newProd = Product(newId, name, cat, hotP, icedP)
                                productsList.add(newProd)
                                notificationMessage = "Added product '$name'!"
                                if (cloudSyncEnabled) {
                                    coroutineScope.launch {
                                        DesktopFirestoreSync.syncProductToFirestore(newProd, storeIdInput, apiKeyInput, serverBaseUrlInput)
                                    }
                                }
                            },
                            onUpdateProduct = { id, name, cat, hotP, icedP ->
                                val prod = productsList.find { it.id == id }
                                if (prod != null) {
                                    val idx = productsList.indexOf(prod)
                                    val updatedProd = prod.copy(name = name, category = cat, hotPrice = hotP, icedPrice = icedP)
                                    productsList[idx] = updatedProd
                                    notificationMessage = "Updated product '$name'!"
                                    if (cloudSyncEnabled) {
                                        coroutineScope.launch {
                                            DesktopFirestoreSync.syncProductToFirestore(updatedProd, storeIdInput, apiKeyInput, serverBaseUrlInput)
                                        }
                                    }
                                }
                            },
                            onDeleteProduct = { id ->
                                val prod = productsList.find { it.id == id }
                                if (prod != null) {
                                    productsList.remove(prod)
                                    notificationMessage = "Deleted product '${prod.name}'."
                                    if (cloudSyncEnabled) {
                                        coroutineScope.launch {
                                            DesktopFirestoreSync.deleteProductFromFirestore(id, storeIdInput, apiKeyInput, serverBaseUrlInput)
                                        }
                                    }
                                }
                            },
                            categories = categoriesList,
                            onAddCategory = { catName ->
                                val newId = (categoriesList.maxOfOrNull { it.id } ?: 0) + 1
                                val newCat = CategoryItem(newId, catName)
                                categoriesList.add(newCat)
                                notificationMessage = "Added category '$catName'!"
                                if (cloudSyncEnabled) {
                                    coroutineScope.launch {
                                        DesktopFirestoreSync.syncCategoryToFirestore(newCat, storeIdInput, apiKeyInput, serverBaseUrlInput)
                                    }
                                }
                            },
                            onDeleteCategory = { id ->
                                val cat = categoriesList.find { it.id == id }
                                if (cat != null) {
                                    categoriesList.remove(cat)
                                    notificationMessage = "Deleted category '${cat.name}'."
                                    if (cloudSyncEnabled) {
                                        coroutineScope.launch {
                                            DesktopFirestoreSync.deleteCategoryFromFirestore(id, storeIdInput, apiKeyInput, serverBaseUrlInput)
                                        }
                                    }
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
                            val currentTs = "2025-02-23 13:15"
                            val completedOrder = OrderHistoryItem(
                                id = newOrderId,
                                customerName = customerNameInput.ifBlank { "Walk-in Customer" },
                                itemsSummary = summary,
                                total = finalTotalDue,
                                paymentMethod = selectedPaymentMethod,
                                timestamp = currentTs,
                                isVoided = false,
                                cashierName = user?.fullName ?: "Admin",
                                isSynced = true
                            )
                            orderHistoryList.add(0, completedOrder)
                            coroutineScope.launch {
                                DesktopFirestoreSync.syncOrderToFirestore(completedOrder, storeIdInput, terminalIdInput, apiKeyInput, serverBaseUrlInput)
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
                                val timeStr = "10:45 AM"
                                val newOrder = PendingOrder(
                                    id = newId,
                                    customerName = customerNameInput.trim(),
                                    timestamp = timeStr,
                                    rawCart = rawCartString,
                                    totalAmount = cartTotal
                                )
                                pendingOrders.add(0, newOrder)
                                notificationMessage = "Pending tab saved for '${customerNameInput.trim()}'!"
                                coroutineScope.launch {
                                    DesktopFirestoreSync.syncPendingOrderToFirestore(newOrder, user?.fullName ?: "Admin", storeIdInput, apiKeyInput, serverBaseUrlInput)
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
            val product = products.find { it.id == pId }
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
    val logoPainter = rememberShopLogoPainter()
    if (logoPainter != null) {
        Image(
            painter = logoPainter,
            contentDescription = "Infusion Cafe Shop Logo",
            modifier = modifier
                .size(150.dp)
                .padding(bottom = 2.dp)
        )
    } else {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = modifier.padding(bottom = 6.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFF3F4F6))
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("💧", fontSize = 12.sp)
                    Text("☕", fontSize = 26.sp)
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "INFUSION",
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 2.5.sp,
                color = Color(0xFF111827)
            )
            Text(
                text = "— CAFÉ —",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.5.sp,
                color = Color(0xFF4B5563)
            )
        }
    }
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

                if (usersList.isNotEmpty()) {
                    Text(
                        text = "Quick Select Account:",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF6B7280),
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
                                        fontSize = 11.sp,
                                        fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = Color(0xFF287D55),
                                    selectedLabelColor = Color.White
                                ),
                                shape = CircleShape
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
                    placeholder = { Text("Username", color = Color(0xFF9CA3AF), fontSize = 14.sp) },
                    leadingIcon = {
                        Text("👤", fontSize = 16.sp, modifier = Modifier.padding(start = 6.dp))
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
                        Text("🔒", fontSize = 16.sp, modifier = Modifier.padding(start = 6.dp))
                    },
                    trailingIcon = {
                        IconButton(onClick = { isPasswordVisible = !isPasswordVisible }) {
                            Text(
                                text = if (isPasswordVisible) "🙈" else "👁️",
                                fontSize = 16.sp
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
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier.height(42.dp)
            ) {
                Text("+ Add Material", fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Inventory Financial & Stock Summary Banner
        val lowStockCount = remember(rawMaterials) { rawMaterials.count { it.stockQty <= it.minStockAlert } }
        val totalValuation = remember(rawMaterials) { rawMaterials.sumOf { it.stockQty * it.costPrice } }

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
                    Text("Inventory Stock & Valuation Summary", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                    Text("${rawMaterials.size} Total Materials • Total Stock Valuation: ₱${String.format(Locale.US, "%.2f", totalValuation)}", fontSize = 12.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }

                if (lowStockCount > 0) {
                    Surface(
                        color = PaletteRed.copy(alpha = 0.15f),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = "$lowStockCount LOW STOCK ALERT${if (lowStockCount > 1) "S" else ""}",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = PaletteRed,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                } else {
                    Surface(
                        color = PaletteGreen.copy(alpha = 0.15f),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = "ALL STOCKS HEALTHY",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = PaletteGreen,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Category Filter Chips
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(categories) { cat ->
                val isSel = selectedFilterPill == cat
                FilterChip(
                    selected = isSel,
                    onClick = { selectedFilterPill = cat },
                    label = { Text(cat, fontSize = 12.sp, fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = Color.White
                    ),
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier.height(36.dp)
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
                        .border(
                            0.8.dp,
                            if (isLowStock) PaletteRed.copy(alpha = 0.8f) else Color.LightGray,
                            RoundedCornerShape(8.dp)
                        ),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isLowStock) PaletteRed.copy(alpha = 0.05f) else MaterialTheme.colorScheme.surfaceVariant
                    )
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
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text(
                                        text = if (isLowStock) "LOW STOCK" else "IN STOCK",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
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
                                shape = RoundedCornerShape(4.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                modifier = Modifier.height(36.dp)
                            ) {
                                Text("Restock", fontSize = 12.sp, color = Color.White, fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = { editingMaterial = mat },
                                shape = RoundedCornerShape(4.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                modifier = Modifier.height(36.dp)
                            ) {
                                Text("Edit", fontSize = 12.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                            }
                            Button(
                                onClick = { pendingDeleteMaterial = mat },
                                colors = ButtonDefaults.buttonColors(containerColor = PaletteRed),
                                shape = RoundedCornerShape(4.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                modifier = Modifier.height(36.dp)
                            ) {
                                Text("Delete", fontSize = 12.sp, color = Color.White, fontWeight = FontWeight.Bold)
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

        // Category Filter Chips Row
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(bomCategoryOptions) { catName ->
                val isSel = selectedCategoryFilter == catName
                FilterChip(
                    selected = isSel,
                    onClick = { selectedCategoryFilter = catName },
                    label = { Text(catName, fontSize = 12.sp, fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = Color.White
                    ),
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier.height(34.dp)
                )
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
    specificDateStr: String
): List<OrderHistoryItem> {
    val nonVoided = orders.filter { !it.isVoided }
    if (rangeOption == "All Time" || rangeOption.isBlank()) return nonVoided

    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    val latestOrderTs = orders.mapNotNull {
        try {
            val dStr = extractOrderDateOnly(it.timestamp)
            sdf.parse(dStr)?.time
        } catch (_: Exception) { null }
    }.maxOrNull() ?: System.currentTimeMillis()

    val refCal = java.util.Calendar.getInstance().apply {
        timeInMillis = maxOf(System.currentTimeMillis(), latestOrderTs)
    }
    val todayStr = sdf.format(refCal.time)

    fun getCutoffDate(daysAgo: Int): Date {
        val cal = java.util.Calendar.getInstance().apply {
            timeInMillis = refCal.timeInMillis
        }
        cal.add(java.util.Calendar.DAY_OF_YEAR, -daysAgo)
        cal.set(java.util.Calendar.HOUR_OF_DAY, 0)
        cal.set(java.util.Calendar.MINUTE, 0)
        cal.set(java.util.Calendar.SECOND, 0)
        cal.set(java.util.Calendar.MILLISECOND, 0)
        return cal.time
    }

    return nonVoided.filter { o ->
        val orderDateStr = extractOrderDateOnly(o.timestamp)
        val orderDate = try { sdf.parse(orderDateStr) } catch (_: Exception) { null }

        when (rangeOption) {
            "Daily (Today)" -> orderDateStr == todayStr || o.timestamp.startsWith(todayStr)
            "Specific Date" -> {
                if (specificDateStr.isBlank()) true else orderDateStr == specificDateStr.trim()
            }
            "Last 7 Days" -> {
                val cutoff = getCutoffDate(7)
                orderDate != null && !orderDate.before(cutoff)
            }
            "Last 30 Days" -> {
                val cutoff = getCutoffDate(30)
                orderDate != null && !orderDate.before(cutoff)
            }
            "Monthly" -> {
                val currentYearMonth = todayStr.take(7)
                orderDateStr.startsWith(currentYearMonth)
            }
            "1 Year" -> {
                val currentYear = todayStr.take(4)
                orderDateStr.startsWith(currentYear)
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

@Composable
fun SharedOrdersHistoryView(
    orderHistoryList: List<OrderHistoryItem>,
    onVoidOrder: (orderId: Int) -> Unit,
    onPrintReceipt: (order: OrderHistoryItem) -> Unit,
    onShowNotification: (String) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("Last 7 Days") }
    var showFilterDropdown by remember { mutableStateOf(false) }

    val latestDateInHistory = remember(orderHistoryList) {
        orderHistoryList.map { extractOrderDateOnly(it.timestamp) }.filter { it.length == 10 && it.startsWith("20") }.maxOrNull() ?: "2026-12-05"
    }
    var selectedSpecificDate by remember(latestDateInHistory) { mutableStateOf(latestDateInHistory) }
    var pendingVoidItem by remember { mutableStateOf<OrderHistoryItem?>(null) }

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
        }.sortedByDescending { it.id }
    }

    val activeOrders = remember(filteredOrders) { filteredOrders.filter { !it.isVoided } }
    val totalGrossSales = activeOrders.sumOf { if (it.grossAmount > 0) it.grossAmount else it.total }
    val totalFeesDeducted = activeOrders.sumOf { it.feeAmount }
    val totalNetSales = activeOrders.sumOf { if (it.netAmount > 0) it.netAmount else (it.grossAmount - it.feeAmount) }

    val cashSales = activeOrders.filter { it.paymentMethod.contains("Cash", ignoreCase = true) }.sumOf { it.total }
    val qrSales = activeOrders.filter { it.paymentMethod.contains("QR", ignoreCase = true) || it.paymentMethod.contains("GCash", ignoreCase = true) || it.paymentMethod.contains("Maya", ignoreCase = true) }.sumOf { it.total }
    val cardSales = activeOrders.filter { it.paymentMethod.contains("Card", ignoreCase = true) || it.paymentMethod.contains("Credit", ignoreCase = true) || it.paymentMethod.contains("Debit", ignoreCase = true) }.sumOf { it.total }

    val groupedOrders = remember(filteredOrders) {
        filteredOrders.groupBy { extractOrderDateOnly(it.timestamp) }
    }

    val overviewTitle = remember(selectedFilter, selectedSpecificDate) {
        when (selectedFilter) {
            "Specific Date" -> "Sales Overview for $selectedSpecificDate"
            "Daily (Today)" -> "Today's Sales Overview"
            "All Time" -> "All-Time Sales Overview"
            else -> "Sales Overview ($selectedFilter)"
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
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.5.dp, PaletteAmber),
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

            if (selectedFilter == "Specific Date") {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, PaletteAmber)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text("📅", fontSize = 12.sp)
                        OutlinedTextField(
                            value = selectedSpecificDate,
                            onValueChange = { selectedSpecificDate = it },
                            placeholder = { Text("yyyy-MM-dd") },
                            singleLine = true,
                            modifier = Modifier.width(140.dp).height(38.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Financial & KPI Summary Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(overviewTitle, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                    Surface(
                        color = PaletteAmber.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("${activeOrders.size} Orders", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = PaletteAmber, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
                    }
                }

                HorizontalDivider(thickness = 0.5.dp, color = Color.LightGray)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Card(
                        modifier = Modifier.weight(1f),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(0.5.dp, Color.LightGray)
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text("Gross Sales", fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("₱${String.format(Locale.US, "%.2f", totalGrossSales)}", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                        }
                    }

                    Card(
                        modifier = Modifier.weight(1f),
                        colors = CardDefaults.cardColors(containerColor = PaletteRed.copy(alpha = 0.08f)),
                        border = BorderStroke(0.5.dp, PaletteRed.copy(alpha = 0.3f))
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text("Fees Deducted", fontSize = 11.5.sp, color = PaletteRed, fontWeight = FontWeight.Bold)
                            Text("-₱${String.format(Locale.US, "%.2f", totalFeesDeducted)}", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = PaletteRed)
                        }
                    }

                    Card(
                        modifier = Modifier.weight(1f),
                        colors = CardDefaults.cardColors(containerColor = PaletteGreen.copy(alpha = 0.08f)),
                        border = BorderStroke(0.5.dp, PaletteGreen.copy(alpha = 0.3f))
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text("Net Earnings", fontSize = 11.5.sp, color = PaletteGreen, fontWeight = FontWeight.Bold)
                            Text("₱${String.format(Locale.US, "%.2f", totalNetSales)}", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = PaletteGreen)
                        }
                    }
                }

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
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Order Records List with Group Headers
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
                        Surface(
                            color = PaletteAmber.copy(alpha = 0.15f),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("📅 $dateStr (${ordersInGroup.size} orders)", fontWeight = FontWeight.Bold, fontSize = 12.5.sp, color = PaletteAmber)
                                Text("Group Total: ₱${String.format(Locale.US, "%.2f", groupTotal)}", fontWeight = FontWeight.Bold, fontSize = 12.5.sp, color = PaletteAmber)
                            }
                        }
                    }

                    items(
                        items = ordersInGroup,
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
                                    }

                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        if (order.isVoided) {
                                            Surface(color = PaletteRed.copy(alpha = 0.15f), shape = RoundedCornerShape(4.dp)) {
                                                Text("VOIDED", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = PaletteRed, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp))
                                            }
                                        } else {
                                            Surface(color = PaletteGreen.copy(alpha = 0.15f), shape = RoundedCornerShape(4.dp)) {
                                                Text("Completed", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = PaletteGreen, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp))
                                            }
                                        }

                                        Surface(color = PaletteAmber.copy(alpha = 0.15f), shape = RoundedCornerShape(4.dp)) {
                                            Text(order.paymentMethod, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = PaletteAmber, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp))
                                        }
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Gross Total: ₱${String.format(Locale.US, "%.2f", if (order.grossAmount > 0) order.grossAmount else order.total)}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text("Net Earnings: ₱${String.format(Locale.US, "%.2f", if (order.netAmount > 0) order.netAmount else order.total)}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = PaletteGreen)
                                }

                                val parsedItems = remember(order.itemsSummary) { parseItemsSummary(order.itemsSummary) }
                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                                    shape = RoundedCornerShape(6.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        parsedItems.forEach { itemRow ->
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Surface(
                                                    color = PaletteAmber.copy(alpha = 0.25f),
                                                    shape = RoundedCornerShape(4.dp)
                                                ) {
                                                    Text(
                                                        itemRow.qty,
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = PaletteAmber,
                                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                    )
                                                }
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text(itemRow.name, fontSize = 12.5.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurface)
                                            }
                                        }
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text("📅 Recorded: ${order.timestamp}", fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text("👤 Cashier: ${DesktopFirestoreSync.cleanCashierName(order.cashierName)}", fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }

                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Text("₱${String.format(Locale.US, "%.2f", order.total)}", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = if (order.isVoided) Color.Gray else MaterialTheme.colorScheme.primary)

                                        OutlinedButton(
                                            onClick = { onPrintReceipt(order) },
                                            shape = RoundedCornerShape(4.dp),
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                            modifier = Modifier.height(34.dp)
                                        ) {
                                            Text("Print", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        }

                                        if (!order.isVoided) {
                                            Button(
                                                onClick = { pendingVoidItem = order },
                                                colors = ButtonDefaults.buttonColors(containerColor = PaletteRed),
                                                shape = RoundedCornerShape(4.dp),
                                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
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
    categories: List<CategoryItem>,
    onAddCategory: (String) -> Unit,
    onDeleteCategory: (Int) -> Unit,
    orderHistoryList: List<OrderHistoryItem> = emptyList(),
    pendingOrders: List<PendingOrder> = emptyList(),
    cloudSyncEnabled: Boolean = true,
    onCloudSyncEnabledChange: (Boolean) -> Unit = {},
    storeIdInput: String = "STORE_MAIN_01",
    onStoreIdChange: (String) -> Unit = {},
    terminalIdInput: String = "TERMINAL_POS_01",
    onTerminalIdChange: (String) -> Unit = {},
    serverBaseUrlInput: String = "https://api.infusioncafe.com/",
    onServerBaseUrlChange: (String) -> Unit = {},
    apiKeyInput: String = "Bearer ADMIN_SECRET_TOKEN",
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
    val deletedCategories = remember { mutableStateListOf<CategoryItem>() }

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
                            onClick = {
                                onShowNotification("Syncing with Cloud Firestore...")
                                coroutineScope.launch {
                                    val fetchedCategories = DesktopFirestoreSync.fetchCategoriesFromFirestore(
                                        storeId = storeIdInput,
                                        apiKey = apiKeyInput,
                                        baseUrl = serverBaseUrlInput
                                    )
                                    fetchedCategories.forEach { fc ->
                                        val existing = categories.find { it.id == fc.id || it.name.equals(fc.name, ignoreCase = true) }
                                        if (existing == null) {
                                            onAddCategory(fc.name)
                                        }
                                    }
                                    categories.forEach { cat ->
                                        DesktopFirestoreSync.syncCategoryToFirestore(cat, storeIdInput, apiKeyInput, serverBaseUrlInput)
                                    }

                                    val fetchedProducts = DesktopFirestoreSync.fetchProductsFromFirestore(
                                        storeId = storeIdInput,
                                        apiKey = apiKeyInput,
                                        baseUrl = serverBaseUrlInput
                                    )
                                    fetchedProducts.forEach { fp ->
                                        val existing = products.find { it.id == fp.id || it.name.equals(fp.name, ignoreCase = true) }
                                        if (existing != null) {
                                            onUpdateProduct(existing.id, fp.name, fp.category, fp.hotPrice, fp.icedPrice)
                                        } else {
                                            onAddProduct(fp.name, fp.category, fp.hotPrice, fp.icedPrice)
                                        }
                                    }
                                    products.forEach { prod ->
                                        DesktopFirestoreSync.syncProductToFirestore(prod, storeIdInput, apiKeyInput, serverBaseUrlInput)
                                    }

                                    val fetchedPending = DesktopFirestoreSync.fetchPendingOrdersFromFirestore(
                                        storeId = storeIdInput,
                                        apiKey = apiKeyInput,
                                        baseUrl = serverBaseUrlInput
                                    )
                                    fetchedPending.forEach { po ->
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
                                    onShowNotification("Synced! Pushed & pulled menu setup, ${fetchedPending.size} pending tabs & ${fetchedOrders.size} sales orders.")
                                }
                            },
                            modifier = Modifier.fillMaxWidth().height(42.dp)
                        ) {
                            Text("Sync Now with Cloud", fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Button(
                    onClick = {
                        if (cloudSyncEnabled) {
                            onShowNotification("Cloud Sync configuration saved & activated for $storeIdInput ($terminalIdInput)!")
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
                    Text("Sound & Audio Alerts Configuration", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = soundEffectsEnabled, onCheckedChange = { soundEffectsEnabled = it })
                            Text("Enable System Sound Effects", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }

                        Text("Select Checkout Sound Chime:", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        listOf("Cash Register Chime", "Soft Bell", "Pop Sound", "System Default").forEach { chime ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { selectedSoundChoice = chime }
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(selected = selectedSoundChoice == chime, onClick = { selectedSoundChoice = chime })
                                Text(chime, fontSize = 13.5.sp, fontWeight = FontWeight.Medium)
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = hapticFeedbackEnabled, onCheckedChange = { hapticFeedbackEnabled = it })
                            Text("Enable Haptic Button Feedback", fontWeight = FontWeight.Medium, fontSize = 13.5.sp)
                        }

                        Button(
                            onClick = { onShowNotification("Played test sound chime ($selectedSoundChoice)!") },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                            shape = RoundedCornerShape(6.dp),
                            modifier = Modifier.height(42.dp)
                        ) { Text("Test Sound Chime", fontWeight = FontWeight.Bold) }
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
                    Text("Appearance & UI Theme Customization", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Theme Mode", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            PosModeOption.values().forEach { mode ->
                                Button(
                                    onClick = { onModeChange(mode) },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (selectedMode == mode) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface
                                    ),
                                    shape = RoundedCornerShape(6.dp),
                                    modifier = Modifier.height(38.dp)
                                ) {
                                    Text(mode.name, color = if (selectedMode == mode) Color.White else MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        Text("Accent Color Palette", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(
                                items = AccentColorPresets,
                                key = { preset -> preset.name },
                                contentType = { "accent_color_preset" }
                            ) { preset ->
                                val isSel = selectedAccent == preset.option
                                Button(
                                    onClick = { onAccentChange(preset.option) },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (isSel) preset.primaryColor else MaterialTheme.colorScheme.surface
                                    ),
                                    shape = RoundedCornerShape(6.dp),
                                    modifier = Modifier.height(38.dp)
                                ) {
                                    Text(preset.name, color = if (isSel) Color.White else MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        Text("UI Text & Button Scaling", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("Compact (0.85x)" to 0.85f, "Standard (1.0x)" to 1.0f, "Large (1.15x)" to 1.15f).forEach { (label, scale) ->
                                val isSel = abs(uiScale - scale) < 0.01f
                                Button(
                                    onClick = { onUiScaleChange(scale) },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface
                                    ),
                                    shape = RoundedCornerShape(6.dp),
                                    modifier = Modifier.height(38.dp)
                                ) {
                                    Text(label, color = if (isSel) Color.White else MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                                }
                            }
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
                                        Button(
                                            onClick = {
                                                onAddProduct(prod.name, prod.category, prod.hotPrice, prod.icedPrice)
                                                deletedProducts.remove(prod)
                                                onShowNotification("Restored '${prod.name}' to Product Catalog!")
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = PaletteGreen),
                                            shape = RoundedCornerShape(4.dp),
                                            modifier = Modifier.height(36.dp)
                                        ) { Text("Restore Item", fontSize = 12.sp, color = Color.White, fontWeight = FontWeight.Bold) }

                                        Button(
                                            onClick = {
                                                deletedProducts.remove(prod)
                                                onShowNotification("Permanently deleted '${prod.name}'!")
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = PaletteRed),
                                            shape = RoundedCornerShape(4.dp),
                                            modifier = Modifier.height(36.dp)
                                        ) { Text("Delete Forever", fontSize = 12.sp, color = Color.White, fontWeight = FontWeight.Bold) }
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
                    Text("About Infusion POS System", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Infusion Café POS Desktop Edition", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Text("Version 1.0.0 (Build 2025.1 - Multiplatform Desktop Edition)", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        HorizontalDivider(thickness = 0.5.dp, color = Color.LightGray)
                        Text("• Registered Store Code: $storeIdInput", fontSize = 13.sp)
                        Text("• Terminal Register ID: $terminalIdInput", fontSize = 13.sp)
                        Text("• Cloud Realtime Sync Status: ${if (cloudSyncEnabled) "Active (Firestore Connected)" else "Local Mode"}", fontSize = 13.sp, color = if (cloudSyncEnabled) PaletteGreen else MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("• Local Database Engine: SQLite / Shared Compose State", fontSize = 13.sp)

                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = { onShowNotification("Your Infusion POS software is up to date! (v1.0.0)") },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                            shape = RoundedCornerShape(6.dp),
                            modifier = Modifier.height(42.dp)
                        ) { Text("Check for Updates", fontWeight = FontWeight.Bold) }
                    }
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
                        subtitle = "Version 6.0.3",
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
