package com.example.infusion_pos.shared.sync

import com.example.infusion_pos.shared.models.CategoryItem
import com.example.infusion_pos.shared.models.OrderHistoryItem
import com.example.infusion_pos.shared.models.Product
import com.example.infusion_pos.shared.models.RawMaterialItem
import com.example.infusion_pos.shared.models.RecipeBOMItem
import com.example.infusion_pos.shared.models.User
import java.io.File
import java.nio.charset.StandardCharsets
import java.util.Properties

data class DesktopPosSnapshot(
    val hasSavedCatalog: Boolean = false,
    val categories: List<CategoryItem> = emptyList(),
    val products: List<Product> = emptyList(),
    val inventory: List<RawMaterialItem> = emptyList(),
    val bomList: List<RecipeBOMItem> = emptyList(),
    val orders: List<OrderHistoryItem> = emptyList(),
    val users: List<User> = emptyList(),
    val deletedProducts: List<Product> = emptyList(),
    val deletedCategories: List<CategoryItem> = emptyList(),
    val deletedMaterials: List<RawMaterialItem> = emptyList(),
    val deletedOrders: List<OrderHistoryItem> = emptyList(),
    val cloudSyncEnabled: Boolean = true,
    val storeId: String = "STORE_MAIN_01",
    val terminalId: String = "TERMINAL_POS_01",
    val serverBaseUrl: String = "https://qmjmwvbzmzfhrobqptgd.supabase.co",
    val apiKey: String = "sb_publishable_-fORzPnl0BSv2pqD_GKTKQ_y89zgtQa",
    val syncFrequency: String = "15 Minutes",
    val themeAccent: String = "CLASSIC_DARK",
    val themeMode: String = "LIGHT",
    val customAccentHex: String = "2F855A",
    val enablePastelTileAccents: Boolean = true,
    val uiScale: Float = 1.0f
)

object DesktopLocalStore {
    private val storeDir: File by lazy {
        val home = System.getProperty("user.home").orEmpty().ifBlank { "." }
        File(home, ".infusion_pos").apply { mkdirs() }
    }

    private val storeFile: File by lazy {
        File(storeDir, "pos_data.properties")
    }

    @Synchronized
    fun load(): DesktopPosSnapshot {
        if (!storeFile.exists()) return DesktopPosSnapshot()
        return try {
            val props = Properties()
            storeFile.bufferedReader(StandardCharsets.UTF_8).use { props.load(it) }

            val hasSavedCatalog = props.getProperty("hasSavedCatalog", "false").toBoolean()

            val catCount = props.getProperty("categories.count", "0").toIntOrNull() ?: 0
            val categories = (0 until catCount).mapNotNull { i ->
                val id = props.getProperty("categories.$i.id")?.toIntOrNull() ?: return@mapNotNull null
                val name = props.getProperty("categories.$i.name") ?: return@mapNotNull null
                val sortOrder = props.getProperty("categories.$i.sortOrder")?.toIntOrNull() ?: (i + 1)
                CategoryItem(id, name, sortOrder)
            }

            val prodCount = props.getProperty("products.count", "0").toIntOrNull() ?: 0
            val products = (0 until prodCount).mapNotNull { i ->
                val id = props.getProperty("products.$i.id")?.toIntOrNull() ?: return@mapNotNull null
                val name = props.getProperty("products.$i.name") ?: return@mapNotNull null
                val category = props.getProperty("products.$i.category") ?: "Classic Coffee"
                val hotPrice = props.getProperty("products.$i.hotPrice")?.toDoubleOrNull() ?: 0.0
                val icedPrice = props.getProperty("products.$i.icedPrice")?.toDoubleOrNull() ?: 0.0
                val isAvailable = props.getProperty("products.$i.isAvailable", "true").toBoolean()
                Product(id, name, category, hotPrice, icedPrice, isAvailable)
            }

            val invCount = props.getProperty("inventory.count", "0").toIntOrNull() ?: 0
            val inventory = (0 until invCount).mapNotNull { i ->
                val id = props.getProperty("inventory.$i.id")?.toIntOrNull() ?: return@mapNotNull null
                val name = props.getProperty("inventory.$i.name") ?: return@mapNotNull null
                val stockQty = props.getProperty("inventory.$i.stockQty")?.toDoubleOrNull() ?: 0.0
                val unit = props.getProperty("inventory.$i.unit") ?: "pcs"
                val minStockAlert = props.getProperty("inventory.$i.minStockAlert")?.toDoubleOrNull() ?: 10.0
                val category = props.getProperty("inventory.$i.category") ?: "Raw Ingredients"
                val costPrice = props.getProperty("inventory.$i.costPrice")?.toDoubleOrNull() ?: 0.0
                val sku = props.getProperty("inventory.$i.sku") ?: ""
                RawMaterialItem(id, name, stockQty, unit, minStockAlert, category, costPrice, sku)
            }

            val bomCount = props.getProperty("bom.count", "0").toIntOrNull() ?: 0
            val bomList = (0 until bomCount).mapNotNull { i ->
                val id = props.getProperty("bom.$i.id")?.toIntOrNull() ?: return@mapNotNull null
                val productId = props.getProperty("bom.$i.productId")?.toIntOrNull() ?: return@mapNotNull null
                val productName = props.getProperty("bom.$i.productName") ?: ""
                val inventoryId = props.getProperty("bom.$i.inventoryId")?.toIntOrNull() ?: return@mapNotNull null
                val inventoryName = props.getProperty("bom.$i.inventoryName") ?: ""
                val requiredQty = props.getProperty("bom.$i.requiredQty")?.toDoubleOrNull() ?: 0.0
                val unit = props.getProperty("bom.$i.unit") ?: "pcs"
                val variantType = props.getProperty("bom.$i.variantType") ?: "All"
                RecipeBOMItem(id, productId, productName, inventoryId, inventoryName, requiredQty, unit, variantType)
            }

            val orderCount = props.getProperty("orders.count", "0").toIntOrNull() ?: 0
            val orders = (0 until orderCount).mapNotNull { i ->
                val id = props.getProperty("orders.$i.id")?.toIntOrNull() ?: return@mapNotNull null
                val customerName = props.getProperty("orders.$i.customerName") ?: "Walk-in Customer"
                val itemsSummary = props.getProperty("orders.$i.itemsSummary") ?: ""
                val total = props.getProperty("orders.$i.total")?.toDoubleOrNull() ?: 0.0
                val paymentMethod = props.getProperty("orders.$i.paymentMethod") ?: "Cash"
                val timestamp = props.getProperty("orders.$i.timestamp") ?: ""
                val isVoided = props.getProperty("orders.$i.isVoided", "false").toBoolean()
                val cashierName = props.getProperty("orders.$i.cashierName") ?: "Admin"
                val isSynced = props.getProperty("orders.$i.isSynced", "false").toBoolean()
                val cloudId = props.getProperty("orders.$i.cloudId") ?: ""
                val grossAmount = props.getProperty("orders.$i.grossAmount")?.toDoubleOrNull() ?: total
                val feePercentage = props.getProperty("orders.$i.feePercentage")?.toDoubleOrNull() ?: 0.0
                val feeAmount = props.getProperty("orders.$i.feeAmount")?.toDoubleOrNull() ?: 0.0
                val netAmount = props.getProperty("orders.$i.netAmount")?.toDoubleOrNull() ?: (grossAmount - feeAmount).coerceAtLeast(0.0)
                OrderHistoryItem(
                    id = id,
                    customerName = customerName,
                    itemsSummary = itemsSummary,
                    total = total,
                    paymentMethod = paymentMethod,
                    timestamp = timestamp,
                    isVoided = isVoided,
                    cashierName = cashierName,
                    isSynced = isSynced,
                    cloudId = cloudId,
                    grossAmount = grossAmount,
                    feePercentage = feePercentage,
                    feeAmount = feeAmount,
                    netAmount = netAmount
                )
            }

            val userCount = props.getProperty("users.count", "0").toIntOrNull() ?: 0
            val users = (0 until userCount).mapNotNull { i ->
                val id = props.getProperty("users.$i.id")?.toIntOrNull() ?: return@mapNotNull null
                val username = props.getProperty("users.$i.username") ?: return@mapNotNull null
                val role = props.getProperty("users.$i.role") ?: "Cashier"
                val fullName = props.getProperty("users.$i.fullName") ?: username
                val themeAccent = props.getProperty("users.$i.themeAccent") ?: "CLASSIC_DARK"
                val themeMode = props.getProperty("users.$i.themeMode") ?: "LIGHT"
                val passwordHash = props.getProperty("users.$i.passwordHash") ?: ""
                User(id, username, role, fullName, themeAccent, themeMode, passwordHash)
            }

            val delProdCount = props.getProperty("deletedProducts.count", "0").toIntOrNull() ?: 0
            val deletedProducts = (0 until delProdCount).mapNotNull { i ->
                val id = props.getProperty("deletedProducts.$i.id")?.toIntOrNull() ?: return@mapNotNull null
                val name = props.getProperty("deletedProducts.$i.name") ?: return@mapNotNull null
                val category = props.getProperty("deletedProducts.$i.category") ?: "Classic Coffee"
                val hotPrice = props.getProperty("deletedProducts.$i.hotPrice")?.toDoubleOrNull() ?: 0.0
                val icedPrice = props.getProperty("deletedProducts.$i.icedPrice")?.toDoubleOrNull() ?: 0.0
                Product(id, name, category, hotPrice, icedPrice)
            }

            val delCatCount = props.getProperty("deletedCategories.count", "0").toIntOrNull() ?: 0
            val deletedCategories = (0 until delCatCount).mapNotNull { i ->
                val id = props.getProperty("deletedCategories.$i.id")?.toIntOrNull() ?: return@mapNotNull null
                val name = props.getProperty("deletedCategories.$i.name") ?: return@mapNotNull null
                val sortOrder = props.getProperty("deletedCategories.$i.sortOrder")?.toIntOrNull() ?: 0
                CategoryItem(id, name, sortOrder)
            }

            val delMatCount = props.getProperty("deletedMaterials.count", "0").toIntOrNull() ?: 0
            val deletedMaterials = (0 until delMatCount).mapNotNull { i ->
                val id = props.getProperty("deletedMaterials.$i.id")?.toIntOrNull() ?: return@mapNotNull null
                val name = props.getProperty("deletedMaterials.$i.name") ?: return@mapNotNull null
                val stockQty = props.getProperty("deletedMaterials.$i.stockQty")?.toDoubleOrNull() ?: 0.0
                val unit = props.getProperty("deletedMaterials.$i.unit") ?: "pcs"
                val minStockAlert = props.getProperty("deletedMaterials.$i.minStockAlert")?.toDoubleOrNull() ?: 10.0
                val category = props.getProperty("deletedMaterials.$i.category") ?: "Raw Ingredients"
                val costPrice = props.getProperty("deletedMaterials.$i.costPrice")?.toDoubleOrNull() ?: 0.0
                val sku = props.getProperty("deletedMaterials.$i.sku") ?: ""
                RawMaterialItem(id, name, stockQty, unit, minStockAlert, category, costPrice, sku)
            }

            val delOrderCount = props.getProperty("deletedOrders.count", "0").toIntOrNull() ?: 0
            val deletedOrders = (0 until delOrderCount).mapNotNull { i ->
                val id = props.getProperty("deletedOrders.$i.id")?.toIntOrNull() ?: return@mapNotNull null
                val customerName = props.getProperty("deletedOrders.$i.customerName") ?: "Walk-in Customer"
                val itemsSummary = props.getProperty("deletedOrders.$i.itemsSummary") ?: ""
                val total = props.getProperty("deletedOrders.$i.total")?.toDoubleOrNull() ?: 0.0
                val paymentMethod = props.getProperty("deletedOrders.$i.paymentMethod") ?: "Cash"
                val timestamp = props.getProperty("deletedOrders.$i.timestamp") ?: ""
                val isVoided = props.getProperty("deletedOrders.$i.isVoided", "false").toBoolean()
                val cashierName = props.getProperty("deletedOrders.$i.cashierName") ?: "Admin"
                val isSynced = props.getProperty("deletedOrders.$i.isSynced", "false").toBoolean()
                val cloudId = props.getProperty("deletedOrders.$i.cloudId") ?: ""
                OrderHistoryItem(id, customerName, itemsSummary, total, paymentMethod, timestamp, isVoided, cashierName, isSynced, cloudId)
            }

            DesktopPosSnapshot(
                hasSavedCatalog = hasSavedCatalog,
                categories = categories,
                products = products,
                inventory = inventory,
                bomList = bomList,
                orders = orders,
                users = users,
                deletedProducts = deletedProducts,
                deletedCategories = deletedCategories,
                deletedMaterials = deletedMaterials,
                deletedOrders = deletedOrders,
                cloudSyncEnabled = props.getProperty("cloudSyncEnabled", "true").toBoolean(),
                storeId = props.getProperty("storeId", "STORE_MAIN_01").ifBlank { "STORE_MAIN_01" },
                terminalId = props.getProperty("terminalId", "TERMINAL_POS_01").ifBlank { "TERMINAL_POS_01" },
                serverBaseUrl = props.getProperty("serverBaseUrl", "https://api.infusioncafe.com/"),
                apiKey = props.getProperty("apiKey", "Bearer ADMIN_SECRET_TOKEN"),
                syncFrequency = props.getProperty("syncFrequency", "15 Minutes").ifBlank { "15 Minutes" },
                themeAccent = props.getProperty("themeAccent", "CLASSIC_DARK"),
                themeMode = props.getProperty("themeMode", "LIGHT"),
                customAccentHex = props.getProperty("customAccentHex", "2F855A").ifBlank { "2F855A" },
                enablePastelTileAccents = props.getProperty("enablePastelTileAccents", "true").toBoolean(),
                uiScale = props.getProperty("uiScale", "1.0")?.toFloatOrNull() ?: 1.0f
            )
        } catch (e: Exception) {
            e.printStackTrace()
            DesktopPosSnapshot()
        }
    }

    @Synchronized
    fun save(snapshot: DesktopPosSnapshot) {
        try {
            val props = Properties()
            props.setProperty("hasSavedCatalog", "true")
            props.setProperty("cloudSyncEnabled", snapshot.cloudSyncEnabled.toString())
            props.setProperty("storeId", snapshot.storeId)
            props.setProperty("terminalId", snapshot.terminalId)
            props.setProperty("serverBaseUrl", snapshot.serverBaseUrl)
            props.setProperty("apiKey", snapshot.apiKey)
            props.setProperty("syncFrequency", snapshot.syncFrequency)
            props.setProperty("themeAccent", snapshot.themeAccent)
            props.setProperty("themeMode", snapshot.themeMode)
            props.setProperty("customAccentHex", snapshot.customAccentHex)
            props.setProperty("enablePastelTileAccents", snapshot.enablePastelTileAccents.toString())
            props.setProperty("uiScale", snapshot.uiScale.toString())

            props.setProperty("categories.count", snapshot.categories.size.toString())
            snapshot.categories.forEachIndexed { i, c ->
                props.setProperty("categories.$i.id", c.id.toString())
                props.setProperty("categories.$i.name", c.name)
                props.setProperty("categories.$i.sortOrder", c.sortOrder.toString())
            }

            props.setProperty("products.count", snapshot.products.size.toString())
            snapshot.products.forEachIndexed { i, p ->
                props.setProperty("products.$i.id", p.id.toString())
                props.setProperty("products.$i.name", p.name)
                props.setProperty("products.$i.category", p.category)
                props.setProperty("products.$i.hotPrice", p.hotPrice.toString())
                props.setProperty("products.$i.icedPrice", p.icedPrice.toString())
                props.setProperty("products.$i.isAvailable", p.isAvailable.toString())
            }

            props.setProperty("inventory.count", snapshot.inventory.size.toString())
            snapshot.inventory.forEachIndexed { i, m ->
                props.setProperty("inventory.$i.id", m.id.toString())
                props.setProperty("inventory.$i.name", m.name)
                props.setProperty("inventory.$i.stockQty", m.stockQty.toString())
                props.setProperty("inventory.$i.unit", m.unit)
                props.setProperty("inventory.$i.minStockAlert", m.minStockAlert.toString())
                props.setProperty("inventory.$i.category", m.category)
                props.setProperty("inventory.$i.costPrice", m.costPrice.toString())
                props.setProperty("inventory.$i.sku", m.sku)
            }

            props.setProperty("bom.count", snapshot.bomList.size.toString())
            snapshot.bomList.forEachIndexed { i, b ->
                props.setProperty("bom.$i.id", b.id.toString())
                props.setProperty("bom.$i.productId", b.productId.toString())
                props.setProperty("bom.$i.productName", b.productName)
                props.setProperty("bom.$i.inventoryId", b.inventoryId.toString())
                props.setProperty("bom.$i.inventoryName", b.inventoryName)
                props.setProperty("bom.$i.requiredQty", b.requiredQty.toString())
                props.setProperty("bom.$i.unit", b.unit)
                props.setProperty("bom.$i.variantType", b.variantType)
            }

            props.setProperty("orders.count", snapshot.orders.size.toString())
            snapshot.orders.forEachIndexed { i, o ->
                props.setProperty("orders.$i.id", o.id.toString())
                props.setProperty("orders.$i.customerName", o.customerName)
                props.setProperty("orders.$i.itemsSummary", o.itemsSummary)
                props.setProperty("orders.$i.total", o.total.toString())
                props.setProperty("orders.$i.paymentMethod", o.paymentMethod)
                props.setProperty("orders.$i.timestamp", o.timestamp)
                props.setProperty("orders.$i.isVoided", o.isVoided.toString())
                props.setProperty("orders.$i.cashierName", o.cashierName)
                props.setProperty("orders.$i.isSynced", o.isSynced.toString())
                props.setProperty("orders.$i.cloudId", o.cloudId)
                props.setProperty("orders.$i.grossAmount", o.grossAmount.toString())
                props.setProperty("orders.$i.feePercentage", o.feePercentage.toString())
                props.setProperty("orders.$i.feeAmount", o.feeAmount.toString())
                props.setProperty("orders.$i.netAmount", o.netAmount.toString())
            }

            props.setProperty("users.count", snapshot.users.size.toString())
            snapshot.users.forEachIndexed { i, u ->
                props.setProperty("users.$i.id", u.id.toString())
                props.setProperty("users.$i.username", u.username)
                props.setProperty("users.$i.role", u.role)
                props.setProperty("users.$i.fullName", u.fullName)
                props.setProperty("users.$i.themeAccent", u.themeAccent)
                props.setProperty("users.$i.themeMode", u.themeMode)
                props.setProperty("users.$i.passwordHash", u.passwordHash)
            }

            props.setProperty("deletedProducts.count", snapshot.deletedProducts.size.toString())
            snapshot.deletedProducts.forEachIndexed { i, p ->
                props.setProperty("deletedProducts.$i.id", p.id.toString())
                props.setProperty("deletedProducts.$i.name", p.name)
                props.setProperty("deletedProducts.$i.category", p.category)
                props.setProperty("deletedProducts.$i.hotPrice", p.hotPrice.toString())
                props.setProperty("deletedProducts.$i.icedPrice", p.icedPrice.toString())
            }

            props.setProperty("deletedCategories.count", snapshot.deletedCategories.size.toString())
            snapshot.deletedCategories.forEachIndexed { i, c ->
                props.setProperty("deletedCategories.$i.id", c.id.toString())
                props.setProperty("deletedCategories.$i.name", c.name)
                props.setProperty("deletedCategories.$i.sortOrder", c.sortOrder.toString())
            }

            props.setProperty("deletedMaterials.count", snapshot.deletedMaterials.size.toString())
            snapshot.deletedMaterials.forEachIndexed { i, m ->
                props.setProperty("deletedMaterials.$i.id", m.id.toString())
                props.setProperty("deletedMaterials.$i.name", m.name)
                props.setProperty("deletedMaterials.$i.stockQty", m.stockQty.toString())
                props.setProperty("deletedMaterials.$i.unit", m.unit)
                props.setProperty("deletedMaterials.$i.minStockAlert", m.minStockAlert.toString())
                props.setProperty("deletedMaterials.$i.category", m.category)
                props.setProperty("deletedMaterials.$i.costPrice", m.costPrice.toString())
                props.setProperty("deletedMaterials.$i.sku", m.sku)
            }

            props.setProperty("deletedOrders.count", snapshot.deletedOrders.size.toString())
            snapshot.deletedOrders.forEachIndexed { i, o ->
                props.setProperty("deletedOrders.$i.id", o.id.toString())
                props.setProperty("deletedOrders.$i.customerName", o.customerName)
                props.setProperty("deletedOrders.$i.itemsSummary", o.itemsSummary)
                props.setProperty("deletedOrders.$i.total", o.total.toString())
                props.setProperty("deletedOrders.$i.paymentMethod", o.paymentMethod)
                props.setProperty("deletedOrders.$i.timestamp", o.timestamp)
                props.setProperty("deletedOrders.$i.isVoided", o.isVoided.toString())
                props.setProperty("deletedOrders.$i.cashierName", o.cashierName)
                props.setProperty("deletedOrders.$i.isSynced", o.isSynced.toString())
                props.setProperty("deletedOrders.$i.cloudId", o.cloudId)
            }

            storeFile.bufferedWriter(StandardCharsets.UTF_8).use {
                props.store(it, "Infusion POS Desktop Local Cache")
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
