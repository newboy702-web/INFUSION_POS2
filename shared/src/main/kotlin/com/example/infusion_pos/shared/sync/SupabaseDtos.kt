package com.example.infusion_pos.shared.sync

import com.example.infusion_pos.shared.models.CategoryItem
import com.example.infusion_pos.shared.models.OrderHistoryItem
import com.example.infusion_pos.shared.models.PendingOrder
import com.example.infusion_pos.shared.models.Product
import com.example.infusion_pos.shared.models.RawMaterialItem
import com.example.infusion_pos.shared.models.RecipeBOMItem
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class SupabaseCategoryDto(
    @SerialName("id") val id: String = "",
    @SerialName("name") val name: String = "",
    @SerialName("sort_order") val sortOrder: Int = 0,
    @SerialName("is_deleted") val isDeleted: Boolean = false,
    @SerialName("updated_at") val updatedAt: String? = null
)

@Serializable
data class SupabaseProductDto(
    @SerialName("id") val id: String = "",
    @SerialName("name") val name: String = "",
    @SerialName("hot_price") val hotPrice: Double = 0.0,
    @SerialName("iced_price") val icedPrice: Double = 0.0,
    @SerialName("category") val category: String = "Classic Coffee",
    @SerialName("is_available") val isAvailable: Boolean = true,
    @SerialName("is_deleted") val isDeleted: Boolean = false,
    @SerialName("updated_at") val updatedAt: String? = null
)

@Serializable
data class SupabaseInventoryItemDto(
    @SerialName("id") val id: String = "",
    @SerialName("name") val name: String = "",
    @SerialName("stock") val stock: Double = 0.0,
    @SerialName("unit") val unit: String = "pcs",
    @SerialName("min_stock_alert") val minStockAlert: Double = 10.0,
    @SerialName("sku") val sku: String = "",
    @SerialName("category") val category: String = "Raw Ingredients",
    @SerialName("unit_cost") val unitCost: Double = 0.0,
    @SerialName("is_deleted") val isDeleted: Boolean = false,
    @SerialName("updated_at") val updatedAt: String? = null
)

@Serializable
data class SupabaseBomRecipeDto(
    @SerialName("id") val id: String = "",
    @SerialName("product_id") val productId: String = "",
    @SerialName("product_name") val productName: String = "",
    @SerialName("inventory_id") val inventoryId: String = "",
    @SerialName("inventory_name") val inventoryName: String = "",
    @SerialName("required_qty") val requiredQty: Double = 0.0,
    @SerialName("unit") val unit: String = "pcs",
    @SerialName("variant_type") val variantType: String = "All",
    @SerialName("is_deleted") val isDeleted: Boolean = false,
    @SerialName("updated_at") val updatedAt: String? = null
)

@Serializable
data class SupabaseOrderDto(
    @SerialName("id") val id: String = "",
    @SerialName("order_number") val orderNumber: Int = 0,
    @SerialName("customer_name") val customerName: String = "",
    @SerialName("items_summary") val itemsSummary: String = "",
    @SerialName("total_amount") val totalAmount: Double = 0.0,
    @SerialName("payment_method") val paymentMethod: String = "Cash",
    @SerialName("cashier_name") val cashierName: String = "Admin",
    @SerialName("timestamp") val timestamp: Long = System.currentTimeMillis(),
    @SerialName("date_formatted") val dateFormatted: String = "",
    @SerialName("status") val status: String = "COMPLETED",
    @SerialName("raw_cart") val rawCart: String = "",
    @SerialName("cart_data") val cartData: String = "",
    @SerialName("station_name") val stationName: String = "",
    @SerialName("created_by_device_id") val createdByDeviceId: String = "",
    @SerialName("is_voided") val isVoided: Boolean = false,
    @SerialName("gross_amount") val grossAmount: Double = 0.0,
    @SerialName("fee_percentage") val feePercentage: Double = 0.0,
    @SerialName("fee_amount") val feeAmount: Double = 0.0,
    @SerialName("net_amount") val netAmount: Double = 0.0,
    @SerialName("store_id") val storeId: String = "STORE_MAIN_01",
    @SerialName("terminal_id") val terminalId: String = "TERMINAL_01",
    @SerialName("is_deleted") val isDeleted: Boolean = false,
    @SerialName("updated_at") val updatedAt: String? = null
)

@Serializable
data class SupabaseOrderItemDto(
    @SerialName("id") val id: String = "",
    @SerialName("order_id") val orderId: String = "",
    @SerialName("product_id") val productId: String? = null,
    @SerialName("product_name") val productName: String = "",
    @SerialName("variant") val variant: String = "",
    @SerialName("qty") val qty: Int = 1,
    @SerialName("price") val price: Double = 0.0,
    @SerialName("subtotal") val subtotal: Double = 0.0,
    @SerialName("is_deleted") val isDeleted: Boolean = false,
    @SerialName("updated_at") val updatedAt: String? = null
)

// Mappings between Supabase DTOs and Local Domain Models

fun CategoryItem.toSupabaseDto(isDeleted: Boolean = false): SupabaseCategoryDto = SupabaseCategoryDto(
    id = "CAT_$id",
    name = name,
    sortOrder = sortOrder,
    isDeleted = isDeleted
)

fun SupabaseCategoryDto.toDomainModel(): CategoryItem = CategoryItem(
    id = id.removePrefix("CAT_").toIntOrNull() ?: id.toIntOrNull() ?: 0,
    name = name,
    sortOrder = sortOrder
)

fun Product.toSupabaseDto(isDeleted: Boolean = false): SupabaseProductDto = SupabaseProductDto(
    id = "PROD_$id",
    name = name,
    hotPrice = hotPrice,
    icedPrice = icedPrice,
    category = category,
    isAvailable = isAvailable,
    isDeleted = isDeleted
)

fun SupabaseProductDto.toDomainModel(): Product = Product(
    id = id.removePrefix("PROD_").toIntOrNull() ?: id.toIntOrNull() ?: 0,
    name = name,
    category = category,
    hotPrice = hotPrice,
    icedPrice = icedPrice,
    isAvailable = isAvailable
)

fun RawMaterialItem.toSupabaseDto(isDeleted: Boolean = false): SupabaseInventoryItemDto = SupabaseInventoryItemDto(
    id = "INV_$id",
    name = name,
    stock = stockQty,
    unit = unit,
    minStockAlert = minStockAlert,
    sku = sku,
    category = category,
    unitCost = costPrice,
    isDeleted = isDeleted
)

fun SupabaseInventoryItemDto.toDomainModel(): RawMaterialItem = RawMaterialItem(
    id = id.removePrefix("INV_").toIntOrNull() ?: id.toIntOrNull() ?: 0,
    name = name,
    stockQty = stock,
    unit = unit,
    minStockAlert = minStockAlert,
    category = category,
    costPrice = unitCost,
    sku = sku
)

fun RecipeBOMItem.toSupabaseDto(isDeleted: Boolean = false): SupabaseBomRecipeDto = SupabaseBomRecipeDto(
    id = "BOM_$id",
    productId = "PROD_$productId",
    productName = productName,
    inventoryId = "INV_$inventoryId",
    inventoryName = inventoryName,
    requiredQty = requiredQty,
    unit = unit,
    variantType = variantType,
    isDeleted = isDeleted
)

fun SupabaseBomRecipeDto.toDomainModel(): RecipeBOMItem = RecipeBOMItem(
    id = id.removePrefix("BOM_").toIntOrNull() ?: id.toIntOrNull() ?: 0,
    productId = productId.removePrefix("PROD_").toIntOrNull() ?: productId.toIntOrNull() ?: 0,
    productName = productName,
    inventoryId = inventoryId.removePrefix("INV_").toIntOrNull() ?: inventoryId.toIntOrNull() ?: 0,
    inventoryName = inventoryName,
    requiredQty = requiredQty,
    unit = unit,
    variantType = variantType
)

fun OrderHistoryItem.toSupabaseDto(storeId: String = "STORE_MAIN_01", terminalId: String = "TERMINAL_01", isDeleted: Boolean = false): SupabaseOrderDto {
    val orderId = if (cloudId.isNotBlank()) cloudId else "SALE_$id"
    val tsLong = try {
        timestamp.toLongOrNull() ?: System.currentTimeMillis()
    } catch (_: Exception) {
        System.currentTimeMillis()
    }
    return SupabaseOrderDto(
        id = orderId,
        orderNumber = id,
        customerName = customerName.ifBlank { "Walk-in Customer" },
        itemsSummary = itemsSummary,
        totalAmount = grossAmount.takeIf { it > 0 } ?: total,
        paymentMethod = paymentMethod.ifBlank { "Cash" },
        cashierName = cashierName.ifBlank { "Admin" },
        timestamp = tsLong,
        status = if (isVoided) "VOIDED" else "COMPLETED",
        isVoided = isVoided,
        grossAmount = grossAmount,
        feePercentage = feePercentage,
        feeAmount = feeAmount,
        netAmount = netAmount,
        storeId = storeId,
        terminalId = terminalId,
        isDeleted = isDeleted
    )
}

fun OrderHistoryItem.toCoreSupabaseDto(storeId: String = "STORE_MAIN_01", terminalId: String = "TERMINAL_01", isDeleted: Boolean = false): CoreSupabaseOrderDto {
    val orderId = if (cloudId.isNotBlank()) cloudId else "SALE_$id"
    val tsLong = try {
        timestamp.toLongOrNull() ?: System.currentTimeMillis()
    } catch (_: Exception) {
        System.currentTimeMillis()
    }
    return CoreSupabaseOrderDto(
        id = orderId,
        orderNumber = id,
        customerName = customerName.ifBlank { "Walk-in Customer" },
        itemsSummary = itemsSummary,
        totalAmount = grossAmount.takeIf { it > 0 } ?: total,
        paymentMethod = paymentMethod.ifBlank { "Cash" },
        cashierName = cashierName.ifBlank { "Admin" },
        timestamp = tsLong,
        status = if (isVoided) "VOIDED" else "COMPLETED",
        storeId = storeId,
        terminalId = terminalId,
        isDeleted = isDeleted
    )
}

fun SupabaseOrderDto.toDomainModel(): OrderHistoryItem {
    val numericId = if (orderNumber > 0) orderNumber else (id.removePrefix("SALE_").removePrefix("ORDER_").removePrefix("PENDING_").toIntOrNull() ?: 0)
    return OrderHistoryItem(
        id = numericId,
        customerName = customerName,
        itemsSummary = itemsSummary,
        total = netAmount.takeIf { it > 0 } ?: totalAmount,
        paymentMethod = paymentMethod,
        timestamp = timestamp.toString(),
        isVoided = isVoided || status.equals("VOIDED", ignoreCase = true),
        cashierName = cashierName,
        isSynced = true,
        cloudId = id,
        grossAmount = grossAmount.takeIf { it > 0 } ?: totalAmount,
        feePercentage = feePercentage,
        feeAmount = feeAmount,
        netAmount = netAmount.takeIf { it > 0 } ?: totalAmount
    )
}

@Serializable
data class CoreSupabaseOrderDto(
    @SerialName("id") val id: String = "",
    @SerialName("order_number") val orderNumber: Int = 0,
    @SerialName("customer_name") val customerName: String = "",
    @SerialName("items_summary") val itemsSummary: String = "",
    @SerialName("total_amount") val totalAmount: Double = 0.0,
    @SerialName("payment_method") val paymentMethod: String = "Pending",
    @SerialName("cashier_name") val cashierName: String = "Admin",
    @SerialName("timestamp") val timestamp: Long = System.currentTimeMillis(),
    @SerialName("status") val status: String = "PENDING",
    @SerialName("store_id") val storeId: String = "STORE_MAIN_01",
    @SerialName("terminal_id") val terminalId: String = "TERMINAL_01",
    @SerialName("is_deleted") val isDeleted: Boolean = false
)

fun PendingOrder.toSupabaseDto(
    storeId: String = "STORE_MAIN_01",
    terminalId: String = "TERMINAL_01",
    stationName: String = "Main POS",
    createdByDeviceId: String = "",
    isDeleted: Boolean = false
): SupabaseOrderDto {
    val cloudDocId = if (id > 0) "PENDING_${terminalId}_$id" else "PENDING_${terminalId}_${System.currentTimeMillis()}"
    val tsLong = try {
        timestamp.toLongOrNull() ?: System.currentTimeMillis()
    } catch (_: Exception) {
        System.currentTimeMillis()
    }
    val summary = if (cartData.isNotBlank()) cartData else rawCart
    return SupabaseOrderDto(
        id = cloudDocId,
        orderNumber = id,
        customerName = customerName.ifBlank { "Walk-in Customer" },
        itemsSummary = summary,
        totalAmount = totalAmount,
        paymentMethod = "Pending",
        cashierName = cashierName.ifBlank { "Admin" },
        timestamp = tsLong,
        status = "PENDING",
        rawCart = rawCart,
        cartData = cartData,
        isVoided = false,
        grossAmount = totalAmount,
        netAmount = totalAmount,
        storeId = storeId,
        terminalId = terminalId,
        stationName = stationName,
        createdByDeviceId = createdByDeviceId,
        isDeleted = isDeleted
    )
}

fun PendingOrder.toCoreSupabaseDto(
    storeId: String = "STORE_MAIN_01",
    terminalId: String = "TERMINAL_01",
    isDeleted: Boolean = false
): CoreSupabaseOrderDto {
    val cloudDocId = if (id > 0) "PENDING_${terminalId}_$id" else "PENDING_${terminalId}_${System.currentTimeMillis()}"
    val tsLong = try {
        timestamp.toLongOrNull() ?: System.currentTimeMillis()
    } catch (_: Exception) {
        System.currentTimeMillis()
    }
    val summary = if (cartData.isNotBlank()) cartData else rawCart
    return CoreSupabaseOrderDto(
        id = cloudDocId,
        orderNumber = id,
        customerName = customerName.ifBlank { "Walk-in Customer" },
        itemsSummary = summary,
        totalAmount = totalAmount,
        paymentMethod = "Pending",
        cashierName = cashierName.ifBlank { "Admin" },
        timestamp = tsLong,
        status = "PENDING",
        storeId = storeId,
        terminalId = terminalId,
        isDeleted = isDeleted
    )
}

fun SupabaseOrderDto.toPendingOrderDomainModel(): PendingOrder {
    val numericId = id.removePrefix("PENDING_").toIntOrNull() ?: ((id.hashCode() and 0x7FFFFFFF) % 10000000)
    val summary = if (cartData.isNotBlank()) cartData else if (rawCart.isNotBlank()) rawCart else itemsSummary
    return PendingOrder(
        id = numericId,
        customerName = customerName.ifBlank { "Walk-in Customer" },
        timestamp = timestamp.toString(),
        rawCart = if (rawCart.isNotBlank()) rawCart else summary,
        totalAmount = if (totalAmount > 0) totalAmount else grossAmount,
        cashierName = cashierName.ifBlank { "Admin" },
        cartData = if (cartData.isNotBlank()) cartData else summary
    )
}

fun extractOrderItems(order: OrderHistoryItem): List<SupabaseOrderItemDto> {
    val orderId = if (order.cloudId.isNotBlank()) order.cloudId else "SALE_${order.id}"
    val summary = order.itemsSummary.trim()
    if (summary.isBlank()) return emptyList()

    val list = mutableListOf<SupabaseOrderItemDto>()
    val tokens = summary.split(",").map { it.trim() }.filter { it.isNotBlank() }
    tokens.forEachIndexed { index, token ->
        val regex = Regex("""^(\d+)x?\s+(.+)$""", RegexOption.IGNORE_CASE)
        val match = regex.find(token)
        val qty = match?.groupValues?.getOrNull(1)?.toIntOrNull() ?: 1
        val fullItemName = match?.groupValues?.getOrNull(2) ?: token
        val variantMatch = Regex("""\((.+)\)$""").find(fullItemName)
        val variant = variantMatch?.groupValues?.getOrNull(1)?.trim() ?: ""
        val prodName = fullItemName.replace(Regex("""\s*\([^\)]+\)$"""), "").trim()

        list.add(
            SupabaseOrderItemDto(
                id = "ITEM_${order.id}_$index",
                orderId = orderId,
                productName = prodName,
                variant = variant,
                qty = qty,
                price = 0.0,
                subtotal = 0.0
            )
        )
    }
    return list
}

fun extractPendingOrderItems(pending: PendingOrder): List<SupabaseOrderItemDto> {
    val orderId = "PENDING_${pending.id}"
    val summary = if (pending.cartData.isNotBlank()) pending.cartData else pending.rawCart
    if (summary.isBlank()) return emptyList()

    val list = mutableListOf<SupabaseOrderItemDto>()
    val tokens = summary.split(",").map { it.trim() }.filter { it.isNotBlank() }
    tokens.forEachIndexed { index, token ->
        val regex = Regex("""^(\d+)x?\s+(.+)$""", RegexOption.IGNORE_CASE)
        val match = regex.find(token)
        val qty = match?.groupValues?.getOrNull(1)?.toIntOrNull() ?: 1
        val fullItemName = match?.groupValues?.getOrNull(2) ?: token
        val variantMatch = Regex("""\((.+)\)$""").find(fullItemName)
        val variant = variantMatch?.groupValues?.getOrNull(1)?.trim() ?: ""
        val prodName = fullItemName.replace(Regex("""\s*\([^\)]+\)$"""), "").trim()

        list.add(
            SupabaseOrderItemDto(
                id = "ITEM_${pending.id}_$index",
                orderId = orderId,
                productName = prodName,
                variant = variant,
                qty = qty,
                price = 0.0,
                subtotal = 0.0
            )
        )
    }
    return list
}
