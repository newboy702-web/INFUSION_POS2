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
                "SELECT total, payment_method FROM order_history WHERE (is_voided = 0 OR is_voided IS NULL) AND (is_deleted = 0 OR is_deleted IS NULL) AND (timestamp LIKE ? OR timestamp LIKE ?)",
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
 */
@Composable
fun ResponsiveOneUiWidgetContent(data: SalesSummaryWidgetData) {
    val size = LocalSize.current
    val width = size.width
    val height = size.height

    if (width < 140.dp) {
        if (height < 100.dp) {
            OneUiMicroWidget1x1(data = data)
        } else {
            OneUiVerticalWidget1x2(data = data)
        }
    } else if (height < 115.dp) {
        OneUiWideBarWidget4x1(data = data)
    } else if (width < 220.dp) {
        OneUiCompactDashboard2x2(data = data)
    } else {
        OneUiFullDashboard4x2(data = data)
    }
}

/**
 * Samsung One UI Color Palette Definition
 */
private object OneUiColorPalette {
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
    val iconPastelBg = androidx.glance.color.ColorProvider(day = Color(0xFFE6F7F0), night = Color(0xFF14382A))

    val primaryText = androidx.glance.color.ColorProvider(day = Color(0xFF1A1C1E), night = Color(0xFFF5F7FA))
    val secondaryText = androidx.glance.color.ColorProvider(day = Color(0xFF6C727F), night = Color(0xFF9CA3AF))

    val emeraldGreen = androidx.glance.color.ColorProvider(day = Color(0xFF10B981), night = Color(0xFF34D399))
    val primaryButtonBg = androidx.glance.color.ColorProvider(day = Color(0xFF10B981), night = Color(0xFF10B981))
    val primaryButtonText = androidx.glance.color.ColorProvider(day = Color.White, night = Color(0xFF042F1A))
}

/**
 * 1x1 Micro Pill Widget Layout (Samsung One UI Capsule)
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
 * 1x2 Vertical Pill Widget Layout (Samsung One UI Capsule)
 */
@Composable
fun OneUiVerticalWidget1x2(data: SalesSummaryWidgetData) {
    val salesFontSize = if (data.totalSalesFormatted.length > 9) 16.sp else 20.sp

    Box(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(OneUiColorPalette.outerSurface)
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

                Spacer(modifier = GlanceModifier.width(8.dp))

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

            Spacer(modifier = GlanceModifier.height(10.dp))

            Text(
                text = "TODAY'S SALES",
                style = TextStyle(
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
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

            Spacer(modifier = GlanceModifier.height(8.dp))

            Box(
                modifier = GlanceModifier
                    .background(OneUiColorPalette.pillSurface)
                    .cornerRadius(999.dp)
                    .padding(horizontal = 10.dp, vertical = 5.dp)
            ) {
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
 * 2x1 / 4x1 Wide Horizontal Full-Capsule Pill Bar Widget Layout (Samsung One UI Signature Capsule Pill)
 */
@Composable
fun OneUiWideBarWidget4x1(data: SalesSummaryWidgetData) {
    val context = androidx.glance.LocalContext.current
    val salesText = data.totalSalesFormatted
    val heroFontSize = when {
        salesText.length > 12 -> 18.sp
        salesText.length > 10 -> 21.sp
        salesText.length > 8 -> 24.sp
        else -> 28.sp
    }

    Box(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(OneUiColorPalette.getOuterSurface(context))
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
                text = "TOTAL SALES",
                style = TextStyle(
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = OneUiColorPalette.getSecondaryText(context)
                ),
                maxLines = 1
            )

            Spacer(modifier = GlanceModifier.height(2.dp))

            Text(
                text = salesText,
                style = TextStyle(
                    fontSize = heroFontSize,
                    fontWeight = FontWeight.Bold,
                    color = OneUiColorPalette.getPrimaryText(context)
                ),
                maxLines = 1
            )
        }
    }
}

/**
 * 2x2 Compact One UI Dashboard Widget Layout
 */
@Composable
fun OneUiCompactDashboard2x2(data: SalesSummaryWidgetData) {
    Box(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(OneUiColorPalette.outerSurface)
            .cornerRadius(24.dp)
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

            Spacer(modifier = GlanceModifier.defaultWeight())

            Box(
                modifier = GlanceModifier
                    .fillMaxWidth()
                    .height(36.dp)
                    .background(OneUiColorPalette.primaryButtonBg)
                    .cornerRadius(18.dp)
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
