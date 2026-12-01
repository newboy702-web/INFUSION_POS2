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
            // 1x1 Micro Layout
            PendingOrdersMicroWidget1x1(data = data)
        } else {
            // 1x2 Tall Vertical Pill Layout (Shows Order Queue Count in BIG Font)
            PendingOrdersVerticalWidget1x2(data = data)
        }
    } else if (height < 115.dp) {
        // 4x1 / 2x1 Wide Horizontal Full-Capsule Pill Bar Layout
        PendingOrdersWideBarWidget4x1(data = data)
    } else if (width < 220.dp) {
        // 2x2 Compact Kitchen Dashboard Layout
        PendingOrdersCompactDashboard2x2(data = data)
    } else {
        // 4x2 Full Kitchen Dashboard Layout
        PendingOrdersFullDashboard4x2(data = data)
    }
}

/**
 * Color Palette Definition for Pending Orders Widget
 */
private object PendingUiColorPalette {
    val outerSurface = ColorProvider(day = Color(0xFFFFFFFF), night = Color(0xFF1E2025))
    val pillSurface = ColorProvider(day = Color(0xFFF1F3F5), night = Color(0xFF2B2E34))
    val badgeSurface = ColorProvider(day = Color(0xFFE2E6EA), night = Color(0xFF353942))
    val amberIconPastelBg = ColorProvider(day = Color(0xFFFFF4E0), night = Color(0xFF372608))

    val primaryText = ColorProvider(day = Color(0xFF1A1C1E), night = Color(0xFFF1F3F5))
    val secondaryText = ColorProvider(day = Color(0xFF5F6368), night = Color(0xFF9DA5B4))

    val amberOrange = ColorProvider(day = Color(0xFFD97706), night = Color(0xFFFFB74D))
    val primaryButtonBg = ColorProvider(day = Color(0xFFF59E0B), night = Color(0xFFFFB74D))
    val primaryButtonText = ColorProvider(day = Color.White, night = Color(0xFF1F1300))
}

/**
 * 1x1 Micro Pending Orders Widget Layout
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
                    .width(26.dp)
                    .height(26.dp)
                    .background(PendingUiColorPalette.amberIconPastelBg)
                    .cornerRadius(13.dp),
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
 * 1x2 Tall Vertical Pill Widget Layout for Kitchen Queue (Samsung One UI Standard)
 * Shows Order Queue Count in BIG bold font
 */
@Composable
fun PendingOrdersVerticalWidget1x2(data: PendingOrdersWidgetData) {
    Box(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(PendingUiColorPalette.outerSurface)
            .cornerRadius(999.dp)
            .padding(horizontal = 10.dp, vertical = 14.dp)
            .clickable(actionStartActivity<MainActivity>()),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.Horizontal.CenterHorizontally,
            verticalAlignment = Alignment.Vertical.CenterVertically
        ) {
            // Icon Badge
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

            Spacer(modifier = GlanceModifier.height(10.dp))

            Text(
                text = "Queue",
                style = TextStyle(
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = PendingUiColorPalette.secondaryText
                ),
                maxLines = 1
            )

            Spacer(modifier = GlanceModifier.height(2.dp))

            Text(
                text = "${data.pendingCount}",
                style = TextStyle(
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = PendingUiColorPalette.primaryText
                ),
                maxLines = 1
            )

            Spacer(modifier = GlanceModifier.height(2.dp))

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
 * 2x1 / 4x1 Wide Horizontal Full-Capsule Pill Bar Widget Layout (Samsung One UI Standard)
 */
@Composable
fun PendingOrdersWideBarWidget4x1(data: PendingOrdersWidgetData) {
    Box(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(PendingUiColorPalette.outerSurface)
            .cornerRadius(999.dp)
            .padding(horizontal = 14.dp, vertical = 8.dp)
            .clickable(actionStartActivity<MainActivity>()),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.Vertical.CenterVertically
        ) {
            // Circular Amber Icon Badge (28.dp)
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
                    contentDescription = "Kitchen Queue",
                    modifier = GlanceModifier.width(14.dp).height(14.dp),
                    colorFilter = ColorFilter.tint(PendingUiColorPalette.amberOrange)
                )
            }

            Spacer(modifier = GlanceModifier.width(8.dp))

            // Middle Slot: Concise Single-Line Queue Count (Zero Truncation / Ellipses)
            Box(
                modifier = GlanceModifier.defaultWeight(),
                contentAlignment = Alignment.CenterStart
            ) {
                Text(
                    text = "${data.pendingCount} queue",
                    style = TextStyle(
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = PendingUiColorPalette.primaryText
                    ),
                    maxLines = 1
                )
            }

            Spacer(modifier = GlanceModifier.width(8.dp))

            // Right Slot: Inner Tonal Pill (Total Pending Amount)
            Box(
                modifier = GlanceModifier
                    .background(PendingUiColorPalette.pillSurface)
                    .cornerRadius(999.dp)
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.Vertical.CenterVertically
                ) {
                    Image(
                        provider = ImageProvider(R.drawable.ic_widget_receipt),
                        contentDescription = "Pending Amount",
                        modifier = GlanceModifier.width(13.dp).height(13.dp),
                        colorFilter = ColorFilter.tint(PendingUiColorPalette.amberOrange)
                    )
                    Spacer(modifier = GlanceModifier.width(5.dp))
                    Text(
                        text = data.totalPendingAmountFormatted,
                        style = TextStyle(
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = PendingUiColorPalette.primaryText
                        ),
                        maxLines = 1
                    )
                }
            }
        }
    }
}

/**
 * 2x2 Compact Kitchen Dashboard Widget Layout (Samsung One UI 7/8/9 Standard)
 */
@Composable
fun PendingOrdersCompactDashboard2x2(data: PendingOrdersWidgetData) {
    Box(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(PendingUiColorPalette.outerSurface)
            .cornerRadius(26.dp)
            .padding(14.dp)
            .clickable(actionStartActivity<MainActivity>())
    ) {
        Column(
            modifier = GlanceModifier.fillMaxSize()
        ) {
            // Header Row: Icon Badge + Title + Compact Icon-Only Refresh Button
            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                verticalAlignment = Alignment.Vertical.CenterVertically
            ) {
                // Circular Pastel Icon Badge
                Box(
                    modifier = GlanceModifier
                        .width(26.dp)
                        .height(26.dp)
                        .background(PendingUiColorPalette.amberIconPastelBg)
                        .cornerRadius(13.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        provider = ImageProvider(R.drawable.ic_widget_kitchen),
                        contentDescription = "Kitchen",
                        modifier = GlanceModifier.width(13.dp).height(13.dp),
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

                // Compact 26.dp Circular Icon-Only Refresh Button (Zero Text Clipping)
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

            // Micro-Label & Hero Value (Strictly Single-Line)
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

            // Inner Tonal Stat Pill (Zero Right-Edge Clipping)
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

            // Proportionally distribute vertical space
            Spacer(modifier = GlanceModifier.defaultWeight())

            // Bottom Full-Width Pill Action Button
            Box(
                modifier = GlanceModifier
                    .fillMaxWidth()
                    .height(36.dp)
                    .background(PendingUiColorPalette.primaryButtonBg)
                    .cornerRadius(999.dp)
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
            .cornerRadius(26.dp)
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .clickable(actionStartActivity<MainActivity>())
    ) {
        Column(
            modifier = GlanceModifier.fillMaxSize()
        ) {
            // Header Row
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

            // Active Pending Orders Tonal List Pill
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

            // Action Pill Button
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
