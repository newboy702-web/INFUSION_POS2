package com.example.infusion_pos.shared.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.rememberScrollbarAdapter
import androidx.compose.foundation.lazy.rememberLazyListState
import com.example.infusion_pos.shared.components.TouchVerticalScrollbar
import com.example.infusion_pos.shared.components.touchAndMouseScrollable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import kotlinx.coroutines.launch
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.infusion_pos.shared.components.FocusBlockCard
import com.example.infusion_pos.shared.components.OneUiPillButton
import com.example.infusion_pos.shared.components.PosSearchBar
import com.example.infusion_pos.shared.models.CartItem
import com.example.infusion_pos.shared.models.CategoryItem
import com.example.infusion_pos.shared.models.Product
import com.example.infusion_pos.shared.theme.OneUiTokens
import com.example.infusion_pos.shared.theme.PaletteAmber
import com.example.infusion_pos.shared.theme.PaletteRed
import com.example.infusion_pos.shared.theme.PosAccentOption
import com.example.infusion_pos.shared.theme.PosModeOption

@Composable
fun PosCheckoutTab(
    productList: List<Product>,
    categories: List<CategoryItem> = emptyList(),
    cartItems: MutableList<CartItem>,
    uiScale: Float,
    selectedAccent: PosAccentOption = PosAccentOption.CLASSIC_DARK,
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

    val categoryOrderMap = remember(categories) {
        categories.associate { it.name.trim().lowercase() to it.sortOrder }
    }

    val categoriesList = remember(productList, categories) {
        val catsInProducts = productList.map { it.category }.distinct().filter { it.isNotBlank() }
        val sortedCats = catsInProducts.sortedWith(
            compareBy<String> { cat -> categoryOrderMap[cat.trim().lowercase()] ?: 9999 }
                .thenBy { cat -> cat.lowercase() }
        )
        listOf("All") + sortedCats
    }

    val filteredProducts = remember(productList, effectiveSearchQuery, selectedCategoryShortcut) {
        productList.filter { product ->
            val matchesSearch = effectiveSearchQuery.isBlank() ||
                    product.name.contains(effectiveSearchQuery, ignoreCase = true) ||
                    product.category.contains(effectiveSearchQuery, ignoreCase = true)

            val matchesCategory = selectedCategoryShortcut.equals("All", ignoreCase = true) ||
                    selectedCategoryShortcut.equals("All Items", ignoreCase = true) ||
                    product.category.equals(selectedCategoryShortcut, ignoreCase = true)

            matchesSearch && matchesCategory
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .padding(
                horizontal = (OneUiTokens.ScreenHorizontalPadding.value * uiScale).dp,
                vertical = (2 * uiScale).dp
            )
    ) {
        val screenWidthDp = maxWidth.value
        val isPortrait = screenWidthDp < 800f
        val menuPaneWidthDp = if (isPortrait) screenWidthDp else (screenWidthDp * 0.58f)

        val categoryColumns = when {
            menuPaneWidthDp < 320f -> 1
            menuPaneWidthDp < 720f -> 2
            menuPaneWidthDp < 1050f -> 3
            else -> 4
        }

        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy((OneUiTokens.CardVerticalSpacing.value * uiScale).dp)
        ) {
            // Menu / Products Section Focus Block
            FocusBlockCard(
                modifier = Modifier
                    .weight(if (isPortrait) 0.5f else 0.60f)
                    .fillMaxHeight(),
                contentPadding = (12 * uiScale).dp
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = (8 * uiScale).dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Menu Categories",
                            fontSize = (18 * uiScale).sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    val groupedMenu = remember(filteredProducts, categories) {
                        filteredProducts.groupBy { it.category }
                            .entries
                            .sortedWith(
                                compareBy<Map.Entry<String, List<Product>>> { entry ->
                                    categoryOrderMap[entry.key.trim().lowercase()] ?: 9999
                                }.thenBy { entry -> entry.key.lowercase() }
                            )
                            .map { Pair(it.key, it.value) }
                    }
                    val productListState = rememberLazyListState()
                    val productCoroutineScope = rememberCoroutineScope()
                    val categoryListState = rememberLazyListState()

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalArrangement = Arrangement.spacedBy((8 * uiScale).dp)
                    ) {
                        // Touch & Mouse Wheel Scrollable Category Filters Vertical Sidebar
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

                            Spacer(modifier = Modifier.height((10 * uiScale).dp))

                            LazyColumn(
                                state = categoryListState,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f)
                                    .touchAndMouseScrollable(categoryListState, orientation = Orientation.Vertical, coroutineScope = productCoroutineScope),
                                verticalArrangement = Arrangement.spacedBy((10 * uiScale).dp)
                            ) {
                            itemsIndexed(
                                items = categoriesList,
                                key = { idx, catName -> "checkout_cat_${catName}_$idx" },
                                contentType = { _, _ -> "checkout_category_pill" }
                            ) { _, catName ->
                                val isSelected = selectedCategoryShortcut == catName
                                val pillShape = OneUiTokens.PillShape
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
                                        .clickable {
                                            selectedCategoryShortcut = catName
                                            if (catName == "All") {
                                                productCoroutineScope.launch { productListState.animateScrollToItem(0) }
                                            } else {
                                                val targetIdx = groupedMenu.indexOfFirst { (categoryName, _) ->
                                                    categoryName.equals(catName, ignoreCase = true)
                                                }
                                                if (targetIdx >= 0) {
                                                    productCoroutineScope.launch { productListState.animateScrollToItem(targetIdx) }
                                                }
                                            }
                                        }
                                        .padding(horizontal = (12 * uiScale).dp)
                                ) {
                                    Text(
                                        text = if (catName == "All") "All Items" else catName,
                                        fontSize = (12.5 * uiScale).sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        softWrap = false,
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

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        ) {
                            if (groupedMenu.isEmpty()) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding((16 * uiScale).dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy((8 * uiScale).dp)
                                    ) {
                                        Text(
                                            text = if (effectiveSearchQuery.isNotBlank()) "No products matching \"$effectiveSearchQuery\"" else "No products found in this category",
                                            fontSize = (13.5 * uiScale).sp,
                                            fontWeight = FontWeight.Medium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            textAlign = TextAlign.Center
                                        )
                                        OneUiPillButton(
                                            text = "Show All Items",
                                            onClick = {
                                                selectedCategoryShortcut = "All"
                                                localSearchQuery = ""
                                                onSearchQueryChange("")
                                            },
                                            modifier = Modifier.padding(top = (8 * uiScale).dp)
                                        )
                                    }
                                }
                            } else {
                                LazyColumn(
                                    state = productListState,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .touchAndMouseScrollable(productListState, coroutineScope = productCoroutineScope),
                                    verticalArrangement = Arrangement.spacedBy((10 * uiScale).dp)
                                ) {
                                    itemsIndexed(
                                        items = groupedMenu,
                                        key = { idx, (categoryName, _) -> "checkout_group_${categoryName}_$idx" },
                                        contentType = { _, _ -> "menu_category_group" }
                                    ) { _, (categoryName, items) ->
                                        val isDark = when (selectedMode) {
                                            PosModeOption.DARK -> true
                                            PosModeOption.LIGHT -> false
                                            PosModeOption.SYSTEM -> isSystemInDarkTheme()
                                        }
                                        val primaryColor = MaterialTheme.colorScheme.primary

                                        val tileBgColor = remember(enablePastelTileAccents, isDark, primaryColor, categoryName) {
                                            if (enablePastelTileAccents) {
                                                val index = kotlin.math.abs(categoryName.hashCode())
                                                val r = primaryColor.red
                                                val g = primaryColor.green
                                                val b = primaryColor.blue

                                                if (isDark) {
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
                                            } else {
                                                if (isDark) Color(0xFF2A343A) else Color.White
                                            }
                                        }

                                        FocusBlockCard(
                                            title = categoryName,
                                            contentPadding = (10 * uiScale).dp,
                                            colors = androidx.compose.material3.CardDefaults.cardColors(
                                                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                            )
                                        ) {
                                            val rows = remember(items, categoryColumns) { items.chunked(categoryColumns) }
                                            for (row in rows) {
                                                Row(
                                                    horizontalArrangement = Arrangement.spacedBy((8 * uiScale).dp),
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(bottom = (6 * uiScale).dp)
                                                ) {
                                                    for (product in row) {
                                                        val tileShape = RoundedCornerShape(16.dp)

                                                        Box(
                                                            modifier = Modifier
                                                                .weight(1f)
                                                                .height((96 * uiScale).dp)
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
                                                                .padding((8 * uiScale).dp),
                                                            contentAlignment = Alignment.Center
                                                        ) {
                                                            Column(
                                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                                verticalArrangement = Arrangement.Center,
                                                                modifier = Modifier.fillMaxSize()
                                                            ) {
                                                                Text(
                                                                    text = product.name,
                                                                    fontWeight = FontWeight.Bold,
                                                                    fontSize = (16 * uiScale).sp,
                                                                    maxLines = 2,
                                                                    overflow = TextOverflow.Ellipsis,
                                                                    textAlign = TextAlign.Center,
                                                                    lineHeight = (17 * uiScale).sp,
                                                                    color = MaterialTheme.colorScheme.onSurface
                                                                )
                                                                Spacer(modifier = Modifier.height((4 * uiScale).dp))
                                                                val priceText = if (product.hotPrice > 0 && product.icedPrice > 0) {
                                                                    "H:₱${product.hotPrice.toInt()} | I:₱${product.icedPrice.toInt()}"
                                                                } else {
                                                                    "Price: ₱${(if (product.hotPrice > 0) product.hotPrice else product.icedPrice).toInt()}"
                                                                }
                                                                Text(
                                                                    text = priceText,
                                                                    fontSize = (12 * uiScale).sp,
                                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                                    fontWeight = FontWeight.Medium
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

                            TouchVerticalScrollbar(
                                adapter = rememberScrollbarAdapter(productListState),
                                modifier = Modifier.align(Alignment.CenterEnd).fillMaxHeight(),
                                uiScale = uiScale
                            )
                        }
                    }
                }
            }

            // Cart & Touch-Friendly Checkout Summary Section Focus Block
            FocusBlockCard(
                modifier = Modifier
                    .weight(if (isPortrait) 0.5f else 0.40f)
                    .fillMaxHeight(),
                contentPadding = (12 * uiScale).dp
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Current Order",
                            fontSize = (18 * uiScale).sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height((8 * uiScale).dp))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(OneUiTokens.FocusBlockShape)
                                .background(MaterialTheme.colorScheme.surfaceVariant, OneUiTokens.FocusBlockShape)
                                .padding(horizontal = (12 * uiScale).dp, vertical = (8 * uiScale).dp)
                        ) {
                            Text(
                                "Item",
                                modifier = Modifier.weight(2.0f),
                                fontWeight = FontWeight.Bold,
                                fontSize = (13 * uiScale).sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                "Quantity",
                                modifier = Modifier.weight(1.5f),
                                fontWeight = FontWeight.Bold,
                                fontSize = (13 * uiScale).sp,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                "Subtotal",
                                modifier = Modifier.weight(1.1f),
                                fontWeight = FontWeight.Bold,
                                fontSize = (13 * uiScale).sp,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.End
                            )
                        }

                        val cartListState = rememberLazyListState()
                        val cartCoroutineScope = rememberCoroutineScope()

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .padding(vertical = (6 * uiScale).dp)
                        ) {
                            LazyColumn(
                                state = cartListState,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .touchAndMouseScrollable(cartListState, coroutineScope = cartCoroutineScope)
                            ) {
                                itemsIndexed(
                                    items = cartItems,
                                    key = { _, item -> "${item.id}_${item.variant}" },
                                    contentType = { _, _ -> "cart_item" }
                                ) { idx, item ->
                                    val subtotal = item.qty * item.price
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = (8 * uiScale).dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(2.0f)) {
                                            Text(
                                                "${item.name} (${item.variant})",
                                                fontSize = (14 * uiScale).sp,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                "₱${item.price.toInt()} each",
                                                fontSize = (12 * uiScale).sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }

                                        // Touch-Friendly Quantity Buttons
                                        Row(
                                            modifier = Modifier.weight(1.5f),
                                            horizontalArrangement = Arrangement.Center,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Button(
                                                onClick = {
                                                    if (idx in cartItems.indices) {
                                                        if (item.qty > 1) {
                                                            cartItems[idx] = item.copy(qty = item.qty - 1)
                                                        } else {
                                                            cartItems.removeAt(idx)
                                                        }
                                                    }
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = PaletteRed),
                                                contentPadding = PaddingValues(0.dp),
                                                modifier = Modifier.size((34 * uiScale).dp),
                                                shape = CircleShape
                                            ) {
                                                Text("-", fontSize = (16 * uiScale).sp, fontWeight = FontWeight.Bold, color = Color.White)
                                            }

                                            Text(
                                                "${item.qty}",
                                                modifier = Modifier.padding(horizontal = (8 * uiScale).dp),
                                                fontSize = (14 * uiScale).sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )

                                            Button(
                                                onClick = {
                                                    if (idx in cartItems.indices) {
                                                        cartItems[idx] = item.copy(qty = item.qty + 1)
                                                    }
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                                contentPadding = PaddingValues(0.dp),
                                                modifier = Modifier.size((34 * uiScale).dp),
                                                shape = CircleShape
                                            ) {
                                                Text("+", fontSize = (16 * uiScale).sp, fontWeight = FontWeight.Bold, color = Color.White)
                                            }
                                        }
                                        Text(
                                            "₱${subtotal.toInt()}",
                                            modifier = Modifier.weight(1.1f),
                                            fontSize = (14 * uiScale).sp,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            textAlign = TextAlign.End,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    HorizontalDivider(
                                        thickness = 0.5.dp,
                                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                    )
                                }
                            }

                            TouchVerticalScrollbar(
                                adapter = rememberScrollbarAdapter(cartListState),
                                modifier = Modifier.align(Alignment.CenterEnd).fillMaxHeight(),
                                uiScale = uiScale
                            )
                        }
                    }

                    // Bottom Summary & 48.dp Pill Buttons
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = (8 * uiScale).dp)
                    ) {
                        val grandTotal = remember(cartItems) { cartItems.sumOf { item -> item.qty * item.price } }
                        Text(
                            text = "Total: ₱${String.format(java.util.Locale.US, "%.2f", grandTotal)}",
                            fontSize = (22 * uiScale).sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF287D55),
                            modifier = Modifier.align(Alignment.End)
                        )

                        Spacer(modifier = Modifier.height((10 * uiScale).dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy((8 * uiScale).dp)
                        ) {
                            OneUiPillButton(
                                onClick = onClearCart,
                                text = "Clear",
                                colors = ButtonDefaults.buttonColors(containerColor = PaletteRed, contentColor = Color.White),
                                height = (48 * uiScale).dp,
                                modifier = Modifier.weight(1f)
                            )
                            OneUiPillButton(
                                onClick = onSaveTabClick,
                                text = "Save",
                                colors = ButtonDefaults.buttonColors(containerColor = PaletteAmber, contentColor = Color.White),
                                height = (48 * uiScale).dp,
                                modifier = Modifier.weight(1f)
                            )
                            OneUiPillButton(
                                onClick = onPayClick,
                                text = "Charge",
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF287D55), contentColor = Color.White),
                                height = (48 * uiScale).dp,
                                modifier = Modifier.weight(1.2f)
                            )
                        }
                    }
                }
            }
        }
    }
}
