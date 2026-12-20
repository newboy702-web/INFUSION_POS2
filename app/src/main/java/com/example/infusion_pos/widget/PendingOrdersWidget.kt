@file:OptIn(androidx.glance.ExperimentalGlanceApi::class)

package com.example.infusion_pos.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.ColorFilter
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalSize
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.color.ColorProvider
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.example.infusion_pos.AppPreferencesManager
import com.example.infusion_pos.DatabaseHelper
import com.example.infusion_pos.MainActivity
import com.example.infusion_pos.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class PendingOrderSummaryItem(
    val id: Int,
    val customerName: String,
    val summary: String,
    val totalFormatted: String,
    val timeAgoStr: String,
)

data class PendingOrdersWidgetData(
    val pendingCount: Int,
    val totalPendingAmountFormatted: String,
    val topPendingOrders: List<PendingOrderSummaryItem>,
    val lastUpdatedTime: String,
    val terminalId: String = "TERMINAL_01",
)

object PendingOrdersWidgetDataProvider {
    fun getPendingOrdersData(context: Context): PendingOrdersWidgetData {
        var pendingCount = 0
        var totalAmount = 0.0
        val summaryList = mutableListOf<PendingOrderSummaryItem>()
        val lastUpdatedStr = SimpleDateFormat("hh:mm a", Locale.US).format(Date())
        var terminalId = "TERMINAL_01"

        try {
            val prefsManager = AppPreferencesManager(context)
            terminalId = prefsManager.getTerminalId().ifBlank { "TERMINAL_01" }

            val dbHelper = DatabaseHelper(context)
            val orders = dbHelper.getPendingOrders()

            pendingCount = orders.size
            for (order in orders) {
                totalAmount += order.total

                if (summaryList.size < 2) {
                    val cust = order.customerName.ifBlank { "Order #${order.id}" }
                    val itemSummary = order.cartData.ifBlank { order.rawCart }.take(35)
                    val priceFormatted = String.format(Locale.US, "₱%.2f", order.total)

                    summaryList.add(
                        PendingOrderSummaryItem(
                            id = order.id,
                            customerName = cust,
                            summary = itemSummary,
                            totalFormatted = priceFormatted,
                            timeAgoStr = order.timestamp.takeLast(8).trim()
                        )
                    )
                }
            }
        } catch (_: Exception) {
            // Fallback gracefully on query error
        }

        return PendingOrdersWidgetData(
            pendingCount = pendingCount,
            totalPendingAmountFormatted = String.format(Locale.US, "₱%.2f", totalAmount),
            topPendingOrders = summaryList,
            lastUpdatedTime = lastUpdatedStr,
            terminalId = terminalId,
        )
    }
}

class PendingOrdersWidget : GlanceAppWidget() {
    override val sizeMode: SizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val data = withContext(Dispatchers.IO) {
            PendingOrdersWidgetDataProvider.getPendingOrdersData(context)
        }

        provideContent {
            GlanceTheme {
                ResponsivePendingOrdersWidgetContent(data = data)
            }
        }
    }
}

/**
 * Adaptive Samsung One UI Pending Kitchen Orders Widget Content
 */
@Composable
fun ResponsivePendingOrdersWidgetContent(data: PendingOrdersWidgetData) {
    val size = LocalSize.current
    val width = size.width
    val height = size.height

    if (width < 140.dp) {
        if (height < 100.dp) {
            PendingOrdersMicroWidget1x1(data = data)
        } else {
            PendingOrdersVerticalWidget1x2(data = data)
        }
    } else if (height < 115.dp) {
        PendingOrdersWideBarWidget4x1(data = data)
    } else if (width < 220.dp) {
        PendingOrdersCompactDashboard2x2(data = data)
    } else {
        PendingOrdersFullDashboard4x2(data = data)
    }
}

/**
 * Color Palette Definition for Pending Orders Widget
 */
private object PendingUiColorPalette {
    fun getOuterSurface(context: Context) = run {
        val prefs = AppPreferencesManager(context)
        val mode = prefs.getWidgetThemeMode()
        val opacity = prefs.getWidgetOpacity().coerceIn(0.0f, 1.0f)

        val lightColor = Color(0xFFFFFFFF).copy(alpha = opacity)
        val darkColor = Color(0xFF1E2025).copy(alpha = opacity)

        when (mode) {
            "LIGHT" -> ColorProvider(day = lightColor, night = lightColor)
            "DARK" -> ColorProvider(day = darkColor, night = darkColor)
            else -> ColorProvider(day = lightColor, night = darkColor)
        }
    }

    fun getPrimaryText(context: Context) = run {
        val prefs = AppPreferencesManager(context)
        val mode = prefs.getWidgetThemeMode()

        val lightText = Color(0xFF1A1C1E)
        val darkText = Color(0xFFF5F7FA)

        when (mode) {
            "LIGHT" -> ColorProvider(day = lightText, night = lightText)
            "DARK" -> ColorProvider(day = darkText, night = darkText)
            else -> ColorProvider(day = lightText, night = darkText)
        }
    }

    fun getSecondaryText(context: Context) = run {
        val prefs = AppPreferencesManager(context)
        val mode = prefs.getWidgetThemeMode()

        val lightText = Color(0xFF6C727F)
        val darkText = Color(0xFF9CA3AF)

        when (mode) {
            "LIGHT" -> ColorProvider(day = lightText, night = lightText)
            "DARK" -> ColorProvider(day = darkText, night = darkText)
            else -> ColorProvider(day = lightText, night = darkText)
        }
    }

    val outerSurface = androidx.glance.color.ColorProvider(day = Color(0xFFFFFFFF), night = Color(0xFF1E2025))
    val pillSurface = androidx.glance.color.ColorProvider(day = Color(0xFFF1F3F5), night = Color(0xFF2C3038))
    val badgeSurface = androidx.glance.color.ColorProvider(day = Color(0xFFE2E6EA), night = Color(0xFF353A44))
    val amberIconPastelBg = androidx.glance.color.ColorProvider(day = Color(0xFFFFF4E0), night = Color(0xFF3B270A))

    val primaryText = androidx.glance.color.ColorProvider(day = Color(0xFF1A1C1E), night = Color(0xFFF5F7FA))
    val secondaryText = androidx.glance.color.ColorProvider(day = Color(0xFF6C727F), night = Color(0xFF9CA3AF))

    val amberOrange = androidx.glance.color.ColorProvider(day = Color(0xFFD97706), night = Color(0xFFFBBF24))
    val primaryButtonBg = androidx.glance.color.ColorProvider(day = Color(0xFFF59E0B), night = Color(0xFFF59E0B))
    val primaryButtonText = androidx.glance.color.ColorProvider(day = Color.White, night = Color(0xFF2E1A00))
}

/**
 * 1x1 Micro Pending Orders Widget Layout (Samsung One UI Capsule)
 */
@Composable
fun PendingOrdersMicroWidget1x1(data: PendingOrdersWidgetData) {
    Box(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(PendingUiColorPalette.outerSurface)
            .cornerRadius(999.dp)
            .padding(horizontal = 12.dp, vertical = 10.dp)
            .clickable(actionStartActivity<MainActivity>()),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.Horizontal.CenterHorizontally
        ) {
            Box(
                modifier = GlanceModifier
                    .width(28.dp)
                    .height(28.dp)
                    .background(PendingUiColorPalette.amberIconPastelBg)
                    .cornerRadius(14.dp),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    provider = ImageProvider(R.drawable.ic_widget_kitchen),
                    contentDescription = "Kitchen",
                    modifier = GlanceModifier.width(14.dp).height(14.dp),
                    colorFilter = ColorFilter.tint(PendingUiColorPalette.amberOrange)
                )
            }

            Spacer(modifier = GlanceModifier.height(4.dp))

            Text(
                text = "${data.pendingCount} queue",
                style = TextStyle(
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = PendingUiColorPalette.primaryText
                ),
                maxLines = 1
            )

            Spacer(modifier = GlanceModifier.height(2.dp))

            Text(
                text = data.totalPendingAmountFormatted,
                style = TextStyle(
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = PendingUiColorPalette.amberOrange
                ),
                maxLines = 1
            )
        }
    }
}

/**
 * 1x2 Vertical Widget Layout (Samsung One UI Capsule)
 */
@Composable
fun PendingOrdersVerticalWidget1x2(data: PendingOrdersWidgetData) {
    Box(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(PendingUiColorPalette.outerSurface)
            .cornerRadius(999.dp)
            .padding(horizontal = 12.dp, vertical = 14.dp)
            .clickable(actionStartActivity<MainActivity>()),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.Horizontal.CenterHorizontally,
            verticalAlignment = Alignment.Vertical.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.Vertical.CenterVertically,
                horizontalAlignment = Alignment.Horizontal.CenterHorizontally
            ) {
                Box(
                    modifier = GlanceModifier
                        .width(32.dp)
                        .height(32.dp)
                        .background(PendingUiColorPalette.amberIconPastelBg)
                        .cornerRadius(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        provider = ImageProvider(R.drawable.ic_widget_kitchen),
                        contentDescription = "Kitchen Queue",
                        modifier = GlanceModifier.width(16.dp).height(16.dp),
                        colorFilter = ColorFilter.tint(PendingUiColorPalette.amberOrange)
                    )
                }

                Spacer(modifier = GlanceModifier.width(8.dp))

                Box(
                    modifier = GlanceModifier
                        .width(26.dp)
                        .height(26.dp)
                        .background(PendingUiColorPalette.pillSurface)
                        .cornerRadius(13.dp)
                        .clickable(actionRunCallback<RefreshPendingWidgetAction>()),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        provider = ImageProvider(R.drawable.ic_widget_refresh),
                        contentDescription = "Refresh",
                        modifier = GlanceModifier.width(13.dp).height(13.dp),
                        colorFilter = ColorFilter.tint(PendingUiColorPalette.secondaryText)
                    )
                }
            }

            Spacer(modifier = GlanceModifier.height(10.dp))

            Text(
                text = "KITCHEN QUEUE",
                style = TextStyle(
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = PendingUiColorPalette.secondaryText
                ),
                maxLines = 1
            )

            Spacer(modifier = GlanceModifier.height(4.dp))

            Text(
                text = "${data.pendingCount}",
                style = TextStyle(
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = PendingUiColorPalette.primaryText
                ),
                maxLines = 1
            )

            Spacer(modifier = GlanceModifier.height(4.dp))

            Text(
                text = "Orders",
                style = TextStyle(
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = PendingUiColorPalette.amberOrange
                ),
                maxLines = 1
            )
        }
    }
}

/**
 * 2x1 / 4x1 Wide Horizontal Full-Capsule Pill Bar Widget Layout (Samsung One UI Signature Capsule Pill)
 */
@Composable
fun PendingOrdersWideBarWidget4x1(data: PendingOrdersWidgetData) {
    val context = androidx.glance.LocalContext.current
    val pendingText = if (data.pendingCount == 1) "1 Order" else "${data.pendingCount} Orders"
    val heroFontSize = when {
        pendingText.length > 12 -> 18.sp
        pendingText.length > 10 -> 21.sp
        pendingText.length > 8 -> 24.sp
        else -> 28.sp
    }

    Box(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(PendingUiColorPalette.getOuterSurface(context))
            .cornerRadius(999.dp)
            .padding(horizontal = 20.dp, vertical = 10.dp)
            .clickable(actionStartActivity<MainActivity>()),
        contentAlignment = Alignment.CenterStart
    ) {
        Column(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.Vertical.CenterVertically,
            horizontalAlignment = Alignment.Horizontal.Start
        ) {
            Text(
                text = "KITCHEN QUEUE",
                style = TextStyle(
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = PendingUiColorPalette.getSecondaryText(context)
                ),
                maxLines = 1
            )

            Spacer(modifier = GlanceModifier.height(2.dp))

            Text(
                text = pendingText,
                style = TextStyle(
                    fontSize = heroFontSize,
                    fontWeight = FontWeight.Bold,
                    color = PendingUiColorPalette.getPrimaryText(context)
                ),
                maxLines = 1
            )
        }
    }
}

/**
 * 2x2 Compact Kitchen Dashboard Widget Layout
 */
@Composable
fun PendingOrdersCompactDashboard2x2(data: PendingOrdersWidgetData) {
    Box(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(PendingUiColorPalette.outerSurface)
            .cornerRadius(24.dp)
            .padding(14.dp)
            .clickable(actionStartActivity<MainActivity>())
    ) {
        Column(
            modifier = GlanceModifier.fillMaxSize()
        ) {
            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                verticalAlignment = Alignment.Vertical.CenterVertically
            ) {
                Box(
                    modifier = GlanceModifier
                        .width(28.dp)
                        .height(28.dp)
                        .background(PendingUiColorPalette.amberIconPastelBg)
                        .cornerRadius(14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        provider = ImageProvider(R.drawable.ic_widget_kitchen),
                        contentDescription = "Kitchen",
                        modifier = GlanceModifier.width(14.dp).height(14.dp),
                        colorFilter = ColorFilter.tint(PendingUiColorPalette.amberOrange)
                    )
                }

                Spacer(modifier = GlanceModifier.width(8.dp))

                Text(
                    text = "Kitchen Queue",
                    style = TextStyle(
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = PendingUiColorPalette.primaryText
                    ),
                    maxLines = 1,
                    modifier = GlanceModifier.defaultWeight()
                )

                Box(
                    modifier = GlanceModifier
                        .width(26.dp)
                        .height(26.dp)
                        .background(PendingUiColorPalette.pillSurface)
                        .cornerRadius(13.dp)
                        .clickable(actionRunCallback<RefreshPendingWidgetAction>()),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        provider = ImageProvider(R.drawable.ic_widget_refresh),
                        contentDescription = "Refresh",
                        modifier = GlanceModifier.width(13.dp).height(13.dp),
                        colorFilter = ColorFilter.tint(PendingUiColorPalette.secondaryText)
                    )
                }
            }

            Spacer(modifier = GlanceModifier.height(8.dp))

            Text(
                text = "Pending Queue",
                style = TextStyle(
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium,
                    color = PendingUiColorPalette.secondaryText
                ),
                maxLines = 1
            )

            Spacer(modifier = GlanceModifier.height(2.dp))

            Text(
                text = "${data.pendingCount} Orders",
                style = TextStyle(
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = PendingUiColorPalette.primaryText
                ),
                maxLines = 1
            )

            Spacer(modifier = GlanceModifier.height(8.dp))

            Box(
                modifier = GlanceModifier
                    .fillMaxWidth()
                    .background(PendingUiColorPalette.pillSurface)
                    .cornerRadius(12.dp)
                    .padding(horizontal = 10.dp, vertical = 7.dp)
            ) {
                Row(
                    modifier = GlanceModifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Vertical.CenterVertically
                ) {
                    Row(
                        modifier = GlanceModifier.defaultWeight(),
                        verticalAlignment = Alignment.Vertical.CenterVertically
                    ) {
                        Image(
                            provider = ImageProvider(R.drawable.ic_widget_receipt),
                            contentDescription = "Pending",
                            modifier = GlanceModifier.width(13.dp).height(13.dp),
                            colorFilter = ColorFilter.tint(PendingUiColorPalette.amberOrange)
                        )
                        Spacer(modifier = GlanceModifier.width(6.dp))
                        Text(
                            text = "Unpaid",
                            style = TextStyle(
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = PendingUiColorPalette.secondaryText
                            ),
                            maxLines = 1
                        )
                    }
                    Text(
                        text = data.totalPendingAmountFormatted,
                        style = TextStyle(
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = PendingUiColorPalette.amberOrange
                        ),
                        maxLines = 1
                    )
                }
            }

            Spacer(modifier = GlanceModifier.defaultWeight())

            Box(
                modifier = GlanceModifier
                    .fillMaxWidth()
                    .height(36.dp)
                    .background(PendingUiColorPalette.primaryButtonBg)
                    .cornerRadius(18.dp)
                    .clickable(actionStartActivity<MainActivity>()),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Open Kitchen",
                    style = TextStyle(
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = PendingUiColorPalette.primaryButtonText
                    ),
                    maxLines = 1
                )
            }
        }
    }
}

/**
 * 4x2 Full Kitchen Queue Dashboard Widget Layout
 */
@Composable
fun PendingOrdersFullDashboard4x2(data: PendingOrdersWidgetData) {
    Box(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(PendingUiColorPalette.outerSurface)
            .cornerRadius(24.dp)
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .clickable(actionStartActivity<MainActivity>())
    ) {
        Column(
            modifier = GlanceModifier.fillMaxSize()
        ) {
            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                verticalAlignment = Alignment.Vertical.CenterVertically
            ) {
                Box(
                    modifier = GlanceModifier
                        .width(30.dp)
                        .height(30.dp)
                        .background(PendingUiColorPalette.amberIconPastelBg)
                        .cornerRadius(15.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        provider = ImageProvider(R.drawable.ic_widget_kitchen),
                        contentDescription = "Kitchen",
                        modifier = GlanceModifier.width(15.dp).height(15.dp),
                        colorFilter = ColorFilter.tint(PendingUiColorPalette.amberOrange)
                    )
                }

                Spacer(modifier = GlanceModifier.width(8.dp))

                Text(
                    text = "Kitchen Queue",
                    style = TextStyle(
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = PendingUiColorPalette.primaryText
                    )
                )

                Spacer(modifier = GlanceModifier.defaultWeight())

                Box(
                    modifier = GlanceModifier
                        .background(PendingUiColorPalette.badgeSurface)
                        .cornerRadius(10.dp)
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = data.terminalId,
                        style = TextStyle(
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = PendingUiColorPalette.secondaryText
                        )
                    )
                }

                Spacer(modifier = GlanceModifier.width(6.dp))

                Box(
                    modifier = GlanceModifier
                        .width(28.dp)
                        .height(28.dp)
                        .background(PendingUiColorPalette.pillSurface)
                        .cornerRadius(14.dp)
                        .clickable(actionRunCallback<RefreshPendingWidgetAction>()),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        provider = ImageProvider(R.drawable.ic_widget_refresh),
                        contentDescription = "Refresh",
                        modifier = GlanceModifier.width(13.dp).height(13.dp),
                        colorFilter = ColorFilter.tint(PendingUiColorPalette.secondaryText)
                    )
                }
            }

            Spacer(modifier = GlanceModifier.height(10.dp))

            Text(
                text = "ACTIVE KITCHEN QUEUE",
                style = TextStyle(
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = PendingUiColorPalette.secondaryText
                )
            )

            Spacer(modifier = GlanceModifier.height(2.dp))

            Row(
                verticalAlignment = Alignment.Vertical.CenterVertically
            ) {
                Text(
                    text = "${data.pendingCount} Orders Pending",
                    style = TextStyle(
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = PendingUiColorPalette.primaryText
                    )
                )
                Spacer(modifier = GlanceModifier.defaultWeight())
                Text(
                    text = data.totalPendingAmountFormatted,
                    style = TextStyle(
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = PendingUiColorPalette.amberOrange
                    )
                )
            }

            Spacer(modifier = GlanceModifier.height(10.dp))

            Box(
                modifier = GlanceModifier
                    .fillMaxWidth()
                    .background(PendingUiColorPalette.pillSurface)
                    .cornerRadius(16.dp)
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                if (data.topPendingOrders.isEmpty()) {
                    Text(
                        text = "Kitchen Queue Clear! No pending orders.",
                        style = TextStyle(
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = PendingUiColorPalette.secondaryText
                        )
                    )
                } else {
                    Column {
                        data.topPendingOrders.forEachIndexed { index, item ->
                            if (index > 0) {
                                Spacer(modifier = GlanceModifier.height(4.dp))
                            }
                            Row(
                                modifier = GlanceModifier.fillMaxWidth(),
                                verticalAlignment = Alignment.Vertical.CenterVertically
                            ) {
                                Text(
                                    text = "• ${item.customerName}",
                                    style = TextStyle(
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = PendingUiColorPalette.primaryText
                                    )
                                )
                                Spacer(modifier = GlanceModifier.defaultWeight())
                                Text(
                                    text = item.totalFormatted,
                                    style = TextStyle(
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = PendingUiColorPalette.amberOrange
                                    )
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = GlanceModifier.height(10.dp))

            Box(
                modifier = GlanceModifier
                    .fillMaxWidth()
                    .height(38.dp)
                    .background(PendingUiColorPalette.primaryButtonBg)
                    .cornerRadius(19.dp)
                    .clickable(actionStartActivity<MainActivity>()),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Open Kitchen Queue",
                    style = TextStyle(
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = PendingUiColorPalette.primaryButtonText
                    )
                )
            }
        }
    }
}
