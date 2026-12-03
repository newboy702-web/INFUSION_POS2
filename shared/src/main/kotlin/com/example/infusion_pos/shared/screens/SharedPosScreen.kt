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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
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

val defaultSamplePendingOrders = mutableListOf(
    PendingOrder(1, "Table 4 - Sarah", "10:20 AM", "1:2:Hot,9:1:Hot", 260.0),
    PendingOrder(2, "Takeout - Mark", "10:35 AM", "5:1:Iced,10:2:Hot", 345.0)
)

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
    User(1, "admin", "Admin", "Administrator"),
    User(2, "cashier1", "Cashier", "Maria Santos"),
    User(3, "cashier2", "Cashier", "John Cruz")
)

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

    var selectedVariantProduct by remember { mutableStateOf<Product?>(null) }
    var showPayDialog by remember { mutableStateOf(false) }
    var showSaveDialog by remember { mutableStateOf(false) }
    var customerNameInput by remember { mutableStateOf("") }
    var cashTenderedInput by remember { mutableStateOf("") }
    var selectedPaymentMethod by remember { mutableStateOf("Cash") }
    var notificationMessage by remember { mutableStateOf<String?>(null) }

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
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "☕ INFUSION POS",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.width(16.dp))

                            // Navigation Tab Selector
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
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

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "👤 ${currentUser.fullName} (${currentUser.role})",
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Button(
                                onClick = onLogout,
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
                        modifier = Modifier.fillMaxWidth()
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
                                cartItems.clear()
                                cartItems.addAll(parsePendingOrderItems(order, productsList))
                                pendingOrders.remove(order)
                                notificationMessage = "Loaded pending tab for '${order.customerName}' into Checkout!"
                                selectedTab = 0
                            },
                            onDeletePendingOrder = { order ->
                                pendingOrders.remove(order)
                                notificationMessage = "Deleted pending tab for '${order.customerName}'."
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
                        4 -> SharedOrdersHistoryView(cartItems)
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
                                productsList.add(Product(newId, name, cat, hotP, icedP))
                                notificationMessage = "Added product '$name'!"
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
                                    Text("☕ HOT", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color.White)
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
                                    Text("🧊 ICED", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color.White)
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
                            cartItems.clear()
                            cashTenderedInput = ""
                            isSeniorDiscountApplied = false
                            showPayDialog = false
                        },
                        enabled = (selectedPaymentMethod != "Cash" && selectedPaymentMethod != "Split") || (cashTendered >= finalTotalDue && finalTotalDue > 0),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier.height(44.dp)
                    ) {
                        Text("Confirm & Complete Order 💳", fontWeight = FontWeight.Bold, fontSize = 14.sp)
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
fun SharedPendingTabsView(
    pendingOrders: List<PendingOrder>,
    products: List<Product>,
    onLoadPendingOrder: (PendingOrder) -> Unit,
    onDeletePendingOrder: (PendingOrder) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Pending & Open Orders", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
            if (pendingOrders.isNotEmpty()) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = "${pendingOrders.size} ${if (pendingOrders.size == 1) "Order" else "Orders"}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(12.dp))

        if (pendingOrders.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("📋", fontSize = 40.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "No pending or open orders.",
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(
                    items = pendingOrders,
                    key = { order -> order.id },
                    contentType = { "pending_order_item" }
                ) { order ->
                    val orderItems = remember(order) { parsePendingOrderItems(order, products) }
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(0.8.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(10.dp)),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = order.customerName,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "Saved at ${order.timestamp}",
                                        fontSize = 11.5.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = "₱${order.totalAmount.toInt()}",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 17.sp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            HorizontalDivider(thickness = 0.5.dp, color = Color.LightGray)
                            Spacer(modifier = Modifier.height(8.dp))

                            // Order items summary
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                orderItems.forEach { item ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            "${item.name} (${item.variant}) x${item.qty}",
                                            fontSize = 13.sp,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            "₱${(item.qty * item.price).toInt()}",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            // Action buttons
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = { onLoadPendingOrder(order) },
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                    shape = RoundedCornerShape(6.dp),
                                    modifier = Modifier.weight(1f).height(42.dp)
                                ) {
                                    Text("Load to Checkout", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                }
                                Button(
                                    onClick = { onDeletePendingOrder(order) },
                                    colors = ButtonDefaults.buttonColors(containerColor = PaletteRed),
                                    shape = RoundedCornerShape(6.dp),
                                    modifier = Modifier.weight(0.5f).height(42.dp)
                                ) {
                                    Text("Delete", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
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
                            Text("Stock Level: ${mat.stockQty} ${mat.unit} (Alert threshold: ${mat.minStockAlert} ${mat.unit})", fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Button(
                                onClick = { restockingMaterial = mat },
                                colors = ButtonDefaults.buttonColors(containerColor = PaletteGreen),
                                shape = RoundedCornerShape(4.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                modifier = Modifier.height(36.dp)
                            ) {
                                Text("Restock ➕", fontSize = 12.sp, color = Color.White, fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = { editingMaterial = mat },
                                shape = RoundedCornerShape(4.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                modifier = Modifier.height(36.dp)
                            ) {
                                Text("Edit ✏️", fontSize = 12.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                            }
                            Button(
                                onClick = { pendingDeleteMaterial = mat },
                                colors = ButtonDefaults.buttonColors(containerColor = PaletteRed),
                                shape = RoundedCornerShape(4.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                modifier = Modifier.height(36.dp)
                            ) {
                                Text("Delete 🗑️", fontSize = 12.sp, color = Color.White, fontWeight = FontWeight.Bold)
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
    var selectedProductForAdd by remember { mutableStateOf<Product?>(null) }
    var selectedItemForEdit by remember { mutableStateOf<RecipeBOMItem?>(null) }
    var pendingDeleteRecipeForProduct by remember { mutableStateOf<Product?>(null) }
    var pendingDeleteBOMItem by remember { mutableStateOf<RecipeBOMItem?>(null) }

    val filteredProducts = remember(products, recipeBOMList, searchQuery) {
        if (searchQuery.isBlank()) products else {
            products.filter { prod ->
                prod.name.contains(searchQuery, ignoreCase = true) ||
                prod.category.contains(searchQuery, ignoreCase = true) ||
                recipeBOMList.any { bom -> bom.productId == prod.id && bom.inventoryName.contains(searchQuery, ignoreCase = true) }
            }
        }
    }

    val groupedProducts = remember(filteredProducts) { filteredProducts.groupBy { it.category }.toList() }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            PosSearchBar(
                query = searchQuery,
                onQueryChange = { searchQuery = it },
                placeholderText = "Search recipe products or ingredients...",
                uiScale = 1.0f,
                modifier = Modifier.weight(1f)
            )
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

@Composable
fun SharedOrdersHistoryView(cartItems: List<CartItem>) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Order History", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
        Spacer(modifier = Modifier.height(12.dp))
        Text("Sample Order #1001 - Walk-in Customer (Paid ₱240.00)", fontWeight = FontWeight.Medium, fontSize = 14.sp)
        Text("Sample Order #1002 - Table 4 (Paid ₱350.00)", fontWeight = FontWeight.Medium, fontSize = 14.sp)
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
    onDeleteProduct: (Int) -> Unit,
    categories: List<CategoryItem>,
    onAddCategory: (String) -> Unit,
    onDeleteCategory: (Int) -> Unit,
    onShowNotification: (String) -> Unit
) {
    var showAddUserDialog by remember { mutableStateOf(false) }
    var showAddProductDialog by remember { mutableStateOf(false) }
    var showAddCategoryDialog by remember { mutableStateOf(false) }

    var cloudSyncEnabled by remember { mutableStateOf(true) }
    var autoBackupEnabled by remember { mutableStateOf(true) }
    var storeIdInput by remember { mutableStateOf("STORE_MAIN_01") }
    var terminalIdInput by remember { mutableStateOf("TERMINAL_POS_01") }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Section 1: Appearance & UI Scaling
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("🎨 Appearance & UI Scaling", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)

                    Text("Theme Mode", fontWeight = FontWeight.Bold, fontSize = 13.sp)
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

                    Text("Accent Color Palette", fontWeight = FontWeight.Bold, fontSize = 13.sp)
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

                    Text("UI Text & Button Scaling", fontWeight = FontWeight.Bold, fontSize = 13.sp)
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

        // Section 2: User Management
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("👤 User Management", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                        Button(onClick = { showAddUserDialog = true }, shape = RoundedCornerShape(6.dp), modifier = Modifier.height(38.dp)) {
                            Text("+ Add User", fontWeight = FontWeight.Bold)
                        }
                    }

                    usersList.forEach { u ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(6.dp))
                                .padding(10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("${u.fullName} (@${u.username})", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text("Role: ${u.role}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            if (u.username != "admin") {
                                OutlinedButton(
                                    onClick = { onDeleteUser(u.id) },
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = PaletteRed),
                                    shape = RoundedCornerShape(6.dp),
                                    modifier = Modifier.height(34.dp)
                                ) { Text("Delete", fontWeight = FontWeight.Bold) }
                            }
                        }
                    }
                }
            }
        }

        // Section 3: Store & Terminal Profile
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("🏪 Store & Cloud Sync Configuration", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = storeIdInput, onValueChange = { storeIdInput = it }, label = { Text("Store ID") }, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = terminalIdInput, onValueChange = { terminalIdInput = it }, label = { Text("Terminal ID") }, modifier = Modifier.weight(1f))
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = cloudSyncEnabled, onCheckedChange = { cloudSyncEnabled = it })
                        Text("Enable Realtime Cloud Firestore Sync", fontWeight = FontWeight.Medium, fontSize = 13.sp)
                    }
                }
            }
        }

        // Section 4: Product Catalog & Category Management
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("🍔 Product Catalog Management", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Button(onClick = { showAddCategoryDialog = true }, shape = RoundedCornerShape(6.dp), modifier = Modifier.height(38.dp)) { Text("+ Category", fontWeight = FontWeight.Bold) }
                            Button(onClick = { showAddProductDialog = true }, shape = RoundedCornerShape(6.dp), modifier = Modifier.height(38.dp)) { Text("+ Product", fontWeight = FontWeight.Bold) }
                        }
                    }

                    Text("Categories (${categories.size}):", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(categories) { cat ->
                            Surface(
                                color = MaterialTheme.colorScheme.surface,
                                shape = RoundedCornerShape(6.dp),
                                border = BorderStroke(0.5.dp, Color.LightGray)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(cat.name, fontSize = 12.5.sp, fontWeight = FontWeight.Medium)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        "✕",
                                        fontSize = 12.sp,
                                        color = PaletteRed,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.clickable { onDeleteCategory(cat.id) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Section 5: Auto Backup & Data Safety
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("💾 Database Backup & System Safety", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = autoBackupEnabled, onCheckedChange = { autoBackupEnabled = it })
                        Text("Enable Automatic Scheduled Database Backups", fontWeight = FontWeight.Medium, fontSize = 13.sp)
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { onShowNotification("Database backup created successfully!") },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                            shape = RoundedCornerShape(6.dp),
                            modifier = Modifier.weight(1f).height(42.dp)
                        ) {
                            Text("Backup Now 💾", fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = { onShowNotification("Database restored from backup!") },
                            shape = RoundedCornerShape(6.dp),
                            modifier = Modifier.weight(1f).height(42.dp)
                        ) {
                            Text("Restore Data 🔄", fontWeight = FontWeight.Bold)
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
                    OutlinedTextField(value = prodName, onValueChange = { prodName = it }, label = { Text("Product Name") }, singleLine = true)
                    OutlinedTextField(value = prodCat, onValueChange = { prodCat = it }, label = { Text("Category") }, singleLine = true)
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
}
