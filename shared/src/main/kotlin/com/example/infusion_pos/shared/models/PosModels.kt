package com.example.infusion_pos.shared.models

data class Product(
    val id: Int,
    val name: String,
    val category: String,
    val hotPrice: Double,
    val icedPrice: Double,
    val isAvailable: Boolean = true
)

data class CartItem(
    val id: Int,
    val name: String,
    val variant: String,
    val qty: Int,
    val price: Double
)

data class PendingOrder(
    val id: Int,
    val customerName: String,
    val timestamp: String,
    val rawCart: String,
    val totalAmount: Double,
    val cashierName: String = "Admin",
    val cartData: String = ""
)

data class User(
    val id: Int,
    val username: String,
    val role: String,
    val fullName: String,
    val themeAccent: String = "CLASSIC_DARK",
    val themeMode: String = "LIGHT",
    val passwordHash: String = ""
)

data class CategoryItem(
    val id: Int,
    val name: String,
    val sortOrder: Int = 0
)

data class RawMaterialItem(
    val id: Int,
    val name: String,
    val stockQty: Double,
    val unit: String,
    val minStockAlert: Double = 10.0,
    val category: String = "Raw Ingredients",
    val costPrice: Double = 0.0,
    val sku: String = ""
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
