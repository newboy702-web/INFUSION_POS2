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

data class SalesSummaryWidgetData(
    val totalSalesFormatted: String,
    val orderCount: Int,
    val cashSalesFormatted: String,
    val digitalSalesFormatted: String,
    val lastUpdatedTime: String,
    val terminalId: String = "TERMINAL_01",
)

object SalesWidgetDataProvider {
    fun getTodaySalesData(context: Context): SalesSummaryWidgetData {
        var totalSales = 0.0
        var orderCount = 0
        var cashSales = 0.0
        var digitalSales = 0.0

        val todayDateStr = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        val lastUpdatedStr = SimpleDateFormat("hh:mm a", Locale.US).format(Date())
        var terminalId = "TERMINAL_01"

        try {
            val prefsManager = AppPreferencesManager(context)
            terminalId = prefsManager.getTerminalId().ifBlank { "TERMINAL_01" }

            val dbHelper = DatabaseHelper(context)
            val db = dbHelper.readableDatabase
            val cursor = db.rawQuery(
                "SELECT total, payment_method FROM order_history WHERE is_voided = 0 AND (timestamp LIKE ? OR timestamp LIKE ?)",
                arrayOf("$todayDateStr%", "%$todayDateStr%")
            )
            cursor.use {
                while (it.moveToNext()) {
                    val totalVal = it.getDouble(0)
                    val payMethod = it.getString(1) ?: "Cash"

                    totalSales += totalVal
                    orderCount++

                    if (payMethod.contains("Cash", ignoreCase = true)) {
                        cashSales += totalVal
                    } else {
                        digitalSales += totalVal
                    }
                }
            }
        } catch (_: Exception) {
            // Fallback gracefully on query error
        }

        return SalesSummaryWidgetData(
            totalSalesFormatted = String.format(Locale.US, "₱%.2f", totalSales),
            orderCount = orderCount,
            cashSalesFormatted = String.format(Locale.US, "₱%.2f", cashSales),
            digitalSalesFormatted = String.format(Locale.US, "₱%.2f", digitalSales),
            lastUpdatedTime = lastUpdatedStr,
            terminalId = terminalId,
        )
    }
}

class SalesSummaryWidget : GlanceAppWidget() {
    override val sizeMode: SizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val data = withContext(Dispatchers.IO) {
            SalesWidgetDataProvider.getTodaySalesData(context)
        }

        provideContent {
            GlanceTheme {
                ResponsiveOneUiWidgetContent(data = data)
            }
        }
    }
}

/**
 * Adaptive Samsung One UI (One UI 7/8/9 Standard) Widget Content
 * Dynamically adapts layout across 1x1 Micro, 1x2 Vertical Pill, 2x1/4x1 Capsule Pill Bar, 2x2 Compact, and 4x2 Full Dashboard
 * widget size grids while maintaining safe-area padding and zero drop shadow.
 */
@Composable
fun ResponsiveOneUiWidgetContent(data: SalesSummaryWidgetData) {
    val size = LocalSize.current
    val width = size.width
    val height = size.height

    if (width < 140.dp) {
        if (height < 100.dp) {
            // 1x1 Micro Layout
            OneUiMicroWidget1x1(data = data)
        } else {
            // 1x2 Tall Vertical Pill Layout (Shows Total Sales in BIG Font)
            OneUiVerticalWidget1x2(data = data)
        }
    } else if (height < 115.dp) {
        // 4x1 / 2x1 Wide Horizontal Full-Capsule Pill Bar Layout
        OneUiWideBarWidget4x1(data = data)
    } else if (width < 220.dp) {
        // 2x2 Compact Dashboard Layout
        OneUiCompactDashboard2x2(data = data)
    } else {
        // 4x2 Full One UI Dashboard Layout
        OneUiFullDashboard4x2(data = data)
    }
}

/**
 * Samsung One UI Color Palette Definition
 */
private object OneUiColorPalette {
    val outerSurface = ColorProvider(day = Color(0xFFFFFFFF), night = Color(0xFF1E2025))
    val pillSurface = ColorProvider(day = Color(0xFFF1F3F5), night = Color(0xFF2B2E34))
    val badgeSurface = ColorProvider(day = Color(0xFFE2E6EA), night = Color(0xFF353942))
    val iconPastelBg = ColorProvider(day = Color(0xFFE6F7F0), night = Color(0xFF1B382B))

    val primaryText = ColorProvider(day = Color(0xFF1A1C1E), night = Color(0xFFF1F3F5))
    val secondaryText = ColorProvider(day = Color(0xFF5F6368), night = Color(0xFF9DA5B4))

    val emeraldGreen = ColorProvider(day = Color(0xFF10B981), night = Color(0xFF00E676))
    val primaryButtonBg = ColorProvider(day = Color(0xFF10B981), night = Color(0xFF00E676))
    val primaryButtonText = ColorProvider(day = Color.White, night = Color(0xFF052E16))
}

/**
 * 1x1 Micro Pill Widget Layout
 */
@Composable
fun OneUiMicroWidget1x1(data: SalesSummaryWidgetData) {
    Box(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(OneUiColorPalette.outerSurface)
            .cornerRadius(999.dp)
            .padding(horizontal = 12.dp, vertical = 10.dp)
            .clickable(actionStartActivity<MainActivity>()),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.Horizontal.CenterHorizontally
        ) {
            // Icon Badge
            Box(
                modifier = GlanceModifier
                    .width(26.dp)
                    .height(26.dp)
                    .background(OneUiColorPalette.iconPastelBg)
                    .cornerRadius(13.dp),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    provider = ImageProvider(R.drawable.ic_widget_sales),
                    contentDescription = "Sales",
                    modifier = GlanceModifier.width(14.dp).height(14.dp),
                    colorFilter = ColorFilter.tint(OneUiColorPalette.emeraldGreen)
                )
            }

            Spacer(modifier = GlanceModifier.height(4.dp))

            Text(
                text = data.totalSalesFormatted,
                style = TextStyle(
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = OneUiColorPalette.primaryText
                ),
                maxLines = 1
            )

            Spacer(modifier = GlanceModifier.height(2.dp))

            Row(
                verticalAlignment = Alignment.Vertical.CenterVertically
            ) {
                Image(
                    provider = ImageProvider(R.drawable.ic_widget_receipt),
                    contentDescription = "Orders",
                    modifier = GlanceModifier.width(10.dp).height(10.dp),
                    colorFilter = ColorFilter.tint(OneUiColorPalette.emeraldGreen)
                )
                Spacer(modifier = GlanceModifier.width(3.dp))
                Text(
                    text = "${data.orderCount} orders",
                    style = TextStyle(
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = OneUiColorPalette.emeraldGreen
                    ),
                    maxLines = 1
                )
            }
        }
    }
}

/**
 * 1x2 Tall Vertical Pill Widget Layout for Sales Summary (Samsung One UI Standard)
 * Shows Total Sales in BIG bold font
 */
@Composable
fun OneUiVerticalWidget1x2(data: SalesSummaryWidgetData) {
    val salesFontSize = if (data.totalSalesFormatted.length > 9) 18.sp else 22.sp

    Box(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(OneUiColorPalette.outerSurface)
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
                    .background(OneUiColorPalette.iconPastelBg)
                    .cornerRadius(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    provider = ImageProvider(R.drawable.ic_widget_sales),
                    contentDescription = "Sales",
                    modifier = GlanceModifier.width(16.dp).height(16.dp),
                    colorFilter = ColorFilter.tint(OneUiColorPalette.emeraldGreen)
                )
            }

            Spacer(modifier = GlanceModifier.height(10.dp))

            Text(
                text = "Sales",
                style = TextStyle(
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = OneUiColorPalette.secondaryText
                ),
                maxLines = 1
            )

            Spacer(modifier = GlanceModifier.height(4.dp))

            Text(
                text = data.totalSalesFormatted,
                style = TextStyle(
                    fontSize = salesFontSize,
                    fontWeight = FontWeight.Bold,
                    color = OneUiColorPalette.primaryText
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
fun OneUiWideBarWidget4x1(data: SalesSummaryWidgetData) {
    Box(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(OneUiColorPalette.outerSurface)
            .cornerRadius(999.dp)
            .padding(horizontal = 14.dp, vertical = 8.dp)
            .clickable(actionStartActivity<MainActivity>()),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.Vertical.CenterVertically
        ) {
            // Circular Emerald Icon Badge (28.dp)
            Box(
                modifier = GlanceModifier
                    .width(28.dp)
                    .height(28.dp)
                    .background(OneUiColorPalette.iconPastelBg)
                    .cornerRadius(14.dp),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    provider = ImageProvider(R.drawable.ic_widget_sales),
                    contentDescription = "Sales",
                    modifier = GlanceModifier.width(14.dp).height(14.dp),
                    colorFilter = ColorFilter.tint(OneUiColorPalette.emeraldGreen)
                )
            }

            Spacer(modifier = GlanceModifier.width(8.dp))

            // Middle Slot: Concise Single-Line Sales Value (Zero Truncation / Ellipses)
            Box(
                modifier = GlanceModifier.defaultWeight(),
                contentAlignment = Alignment.CenterStart
            ) {
                Text(
                    text = data.totalSalesFormatted,
                    style = TextStyle(
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = OneUiColorPalette.primaryText
                    ),
                    maxLines = 1
                )
            }

            Spacer(modifier = GlanceModifier.width(8.dp))

            // Right Slot: Inner Tonal Pill (Orders Count)
            Box(
                modifier = GlanceModifier
                    .background(OneUiColorPalette.pillSurface)
                    .cornerRadius(999.dp)
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.Vertical.CenterVertically
                ) {
                    Image(
                        provider = ImageProvider(R.drawable.ic_widget_receipt),
                        contentDescription = "Orders",
                        modifier = GlanceModifier.width(13.dp).height(13.dp),
                        colorFilter = ColorFilter.tint(OneUiColorPalette.emeraldGreen)
                    )
                    Spacer(modifier = GlanceModifier.width(5.dp))
                    Text(
                        text = "${data.orderCount} orders",
                        style = TextStyle(
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = OneUiColorPalette.primaryText
                        ),
                        maxLines = 1
                    )
                }
            }
        }
    }
}

/**
 * 2x2 Compact One UI Dashboard Widget Layout (Samsung One UI 7/8/9 Standard)
 */
@Composable
fun OneUiCompactDashboard2x2(data: SalesSummaryWidgetData) {
    Box(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(OneUiColorPalette.outerSurface)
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
                        .background(OneUiColorPalette.iconPastelBg)
                        .cornerRadius(13.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        provider = ImageProvider(R.drawable.ic_widget_sales),
                        contentDescription = "Sales",
                        modifier = GlanceModifier.width(13.dp).height(13.dp),
                        colorFilter = ColorFilter.tint(OneUiColorPalette.emeraldGreen)
                    )
                }

                Spacer(modifier = GlanceModifier.width(8.dp))

                Text(
                    text = "Infusion POS",
                    style = TextStyle(
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = OneUiColorPalette.primaryText
                    ),
                    maxLines = 1,
                    modifier = GlanceModifier.defaultWeight()
                )

                // Compact 26.dp Circular Icon-Only Refresh Button (Zero Text Clipping)
                Box(
                    modifier = GlanceModifier
                        .width(26.dp)
                        .height(26.dp)
                        .background(OneUiColorPalette.pillSurface)
                        .cornerRadius(13.dp)
                        .clickable(actionRunCallback<RefreshSalesWidgetAction>()),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        provider = ImageProvider(R.drawable.ic_widget_refresh),
                        contentDescription = "Refresh",
                        modifier = GlanceModifier.width(13.dp).height(13.dp),
                        colorFilter = ColorFilter.tint(OneUiColorPalette.secondaryText)
                    )
                }
            }

            Spacer(modifier = GlanceModifier.height(8.dp))

            // Micro-Label & Hero Value (Strictly Single-Line)
            Text(
                text = "Today's Sales",
                style = TextStyle(
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium,
                    color = OneUiColorPalette.secondaryText
                ),
                maxLines = 1
            )

            Spacer(modifier = GlanceModifier.height(2.dp))

            Text(
                text = data.totalSalesFormatted,
                style = TextStyle(
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = OneUiColorPalette.primaryText
                ),
                maxLines = 1
            )

            Spacer(modifier = GlanceModifier.height(8.dp))

            // Inner Tonal Stat Pill (Zero Right-Edge Clipping)
            Box(
                modifier = GlanceModifier
                    .fillMaxWidth()
                    .background(OneUiColorPalette.pillSurface)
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
                            contentDescription = "Orders",
                            modifier = GlanceModifier.width(13.dp).height(13.dp),
                            colorFilter = ColorFilter.tint(OneUiColorPalette.emeraldGreen)
                        )
                        Spacer(modifier = GlanceModifier.width(6.dp))
                        Text(
                            text = "Completed",
                            style = TextStyle(
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = OneUiColorPalette.secondaryText
                            ),
                            maxLines = 1
                        )
                    }
                    Text(
                        text = "${data.orderCount}",
                        style = TextStyle(
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = OneUiColorPalette.emeraldGreen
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
                    .background(OneUiColorPalette.primaryButtonBg)
                    .cornerRadius(999.dp)
                    .clickable(actionStartActivity<MainActivity>()),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Express Checkout",
                    style = TextStyle(
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = OneUiColorPalette.primaryButtonText
                    ),
                    maxLines = 1
                )
            }
        }
    }
}

/**
 * 4x2 Full Samsung One UI Dashboard Widget Layout
 */
@Composable
fun OneUiFullDashboard4x2(data: SalesSummaryWidgetData) {
    Box(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(OneUiColorPalette.outerSurface)
            .cornerRadius(26.dp)
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .clickable(actionStartActivity<MainActivity>())
    ) {
        Column(
            modifier = GlanceModifier.fillMaxSize()
        ) {
            // Header Row: Icon Badge + Title + Terminal ID Pill + Refresh Button
            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                verticalAlignment = Alignment.Vertical.CenterVertically
            ) {
                Box(
                    modifier = GlanceModifier
                        .width(30.dp)
                        .height(30.dp)
                        .background(OneUiColorPalette.iconPastelBg)
                        .cornerRadius(15.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        provider = ImageProvider(R.drawable.ic_widget_sales),
                        contentDescription = "Sales",
                        modifier = GlanceModifier.width(15.dp).height(15.dp),
                        colorFilter = ColorFilter.tint(OneUiColorPalette.emeraldGreen)
                    )
                }

                Spacer(modifier = GlanceModifier.width(8.dp))

                Text(
                    text = "Infusion POS",
                    style = TextStyle(
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = OneUiColorPalette.primaryText
                    )
                )

                Spacer(modifier = GlanceModifier.defaultWeight())

                // Terminal ID Tag
                Box(
                    modifier = GlanceModifier
                        .background(OneUiColorPalette.badgeSurface)
                        .cornerRadius(10.dp)
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = data.terminalId,
                        style = TextStyle(
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = OneUiColorPalette.secondaryText
                        )
                    )
                }

                Spacer(modifier = GlanceModifier.width(6.dp))

                // Refresh Pill Button
                Box(
                    modifier = GlanceModifier
                        .width(28.dp)
                        .height(28.dp)
                        .background(OneUiColorPalette.pillSurface)
                        .cornerRadius(14.dp)
                        .clickable(actionRunCallback<RefreshSalesWidgetAction>()),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        provider = ImageProvider(R.drawable.ic_widget_refresh),
                        contentDescription = "Refresh",
                        modifier = GlanceModifier.width(13.dp).height(13.dp),
                        colorFilter = ColorFilter.tint(OneUiColorPalette.secondaryText)
                    )
                }
            }

            Spacer(modifier = GlanceModifier.height(10.dp))

            // Subtitle & Hero Sales Metric
            Text(
                text = "TODAY'S SALES REVENUE",
                style = TextStyle(
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = OneUiColorPalette.secondaryText
                )
            )

            Spacer(modifier = GlanceModifier.height(2.dp))

            Text(
                text = data.totalSalesFormatted,
                style = TextStyle(
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = OneUiColorPalette.primaryText
                )
            )

            Spacer(modifier = GlanceModifier.height(10.dp))

            // Secondary Tonal Pill Tiles Row (Orders & Cash/Card Split)
            Box(
                modifier = GlanceModifier
                    .fillMaxWidth()
                    .background(OneUiColorPalette.pillSurface)
                    .cornerRadius(16.dp)
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                Row(
                    modifier = GlanceModifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Vertical.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.Vertical.CenterVertically
                    ) {
                        Image(
                            provider = ImageProvider(R.drawable.ic_widget_receipt),
                            contentDescription = "Orders",
                            modifier = GlanceModifier.width(14.dp).height(14.dp),
                            colorFilter = ColorFilter.tint(OneUiColorPalette.emeraldGreen)
                        )
                        Spacer(modifier = GlanceModifier.width(5.dp))
                        Text(
                            text = "${data.orderCount} Orders",
                            style = TextStyle(
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = OneUiColorPalette.emeraldGreen
                            )
                        )
                    }

                    Spacer(modifier = GlanceModifier.defaultWeight())

                    Text(
                        text = "Cash: ${data.cashSalesFormatted}   •   Card: ${data.digitalSalesFormatted}",
                        style = TextStyle(
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = OneUiColorPalette.secondaryText
                        )
                    )
                }
            }

            Spacer(modifier = GlanceModifier.height(10.dp))

            // One UI Primary Action Pill Button
            Box(
                modifier = GlanceModifier
                    .fillMaxWidth()
                    .height(38.dp)
                    .background(OneUiColorPalette.primaryButtonBg)
                    .cornerRadius(19.dp)
                    .clickable(actionStartActivity<MainActivity>()),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Express Checkout",
                    style = TextStyle(
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = OneUiColorPalette.primaryButtonText
                    )
                )
            }
        }
    }
}
