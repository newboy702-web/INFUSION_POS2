package com.example.infusion_pos.widget

import android.app.Activity
import android.appwidget.AppWidgetManager
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.appwidget.updateAll
import com.example.infusion_pos.AppPreferencesManager
import com.example.infusion_pos.ui.theme.INFUSION_POSTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

class WidgetConfigActivity : ComponentActivity() {

    private var appWidgetId = AppWidgetManager.INVALID_APPWIDGET_ID

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Set RESULT_CANCELED by default so launcher handles back/cancel gracefully
        setResult(RESULT_CANCELED)

        val appWidgetManager = AppWidgetManager.getInstance(this)
        val widgetInfo = if (appWidgetId != AppWidgetManager.INVALID_APPWIDGET_ID) {
            appWidgetManager.getAppWidgetInfo(appWidgetId)
        } else null

        val providerClass = widgetInfo?.provider?.className ?: ""
        val is2x2 = widgetInfo == null || !providerClass.contains("2x1", ignoreCase = true)
        val isKitchen = providerClass.contains("Pending", ignoreCase = true)

        setContent {
            INFUSION_POSTheme {
                WidgetConfigScreen(
                    is2x2 = is2x2,
                    isKitchen = isKitchen,
                    onDismiss = { finish() },
                    onSave = { themeMode, opacity ->
                        val prefsManager = AppPreferencesManager(this)
                        prefsManager.setWidgetThemeMode(themeMode)
                        prefsManager.setWidgetOpacity(opacity)

                        CoroutineScope(Dispatchers.Main).launch {
                            try {
                                SalesSummaryWidget().updateAll(this@WidgetConfigActivity)
                                PendingOrdersWidget().updateAll(this@WidgetConfigActivity)
                            } catch (_: Exception) {}

                            val resultValue = Intent().putExtra(
                                AppWidgetManager.EXTRA_APPWIDGET_ID,
                                appWidgetId
                            )
                            setResult(Activity.RESULT_OK, resultValue)
                            finish()
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun WidgetConfigScreen(
    is2x2: Boolean = true,
    isKitchen: Boolean = false,
    onDismiss: () -> Unit,
    onSave: (String, Float) -> Unit
) {
    val context = LocalContext.current
    val prefsManager = remember(context) { AppPreferencesManager(context) }

    val savedThemeMode = remember { prefsManager.getWidgetThemeMode() }
    val savedOpacity = remember { prefsManager.getWidgetOpacity().coerceIn(0.0f, 1.0f) }

    var widgetThemeMode by remember { mutableStateOf(savedThemeMode) }
    var isBackgroundOn by remember { mutableStateOf(savedOpacity > 0.0f) }
    var transparencyPercent by remember {
        mutableFloatStateOf(
            if (savedOpacity > 0.0f) {
                ((1.0f - savedOpacity) * 100f).coerceIn(0f, 100f)
            } else {
                0f
            }
        )
    }

    val isDark = isSystemInDarkTheme()
    val canvasBg = if (isDark) Color(0xFF000000) else Color(0xFFF2F3F5)
    val cardBg = if (isDark) Color(0xFF1C1E22) else Color(0xFFFFFFFF)
    val mainTextColor = if (isDark) Color(0xFFF5F7FA) else Color(0xFF111827)
    val mutedTextColor = if (isDark) Color(0xFF9CA3AF) else Color(0xFF6C727F)
    val dividerColor = if (isDark) Color(0xFF2D3038) else Color(0xFFE5E7EB)
    val activeBlue = Color(0xFF2563EB)

    Scaffold(
        containerColor = canvasBg,
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 16.dp)
            ) {
                Text(
                    text = "Widget settings",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = mainTextColor
                )
            }
        },
        bottomBar = {
            Surface(
                color = canvasBg,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .navigationBarsPadding(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clickable { onDismiss() },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Cancel",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isDark) Color(0xFF9CA3AF) else Color(0xFF4B5563)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .width(0.5.dp)
                            .height(24.dp)
                            .background(dividerColor)
                    )

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clickable {
                                val finalOpacity = if (isBackgroundOn) {
                                    ((100f - transparencyPercent) / 100f).coerceIn(0.0f, 1.0f)
                                } else {
                                    0.0f
                                }
                                onSave(widgetThemeMode, finalOpacity)
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Save",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = activeBlue
                        )
                    }
                }
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 1. Top Wallpaper Preview Card
            WidgetWallpaperPreview(
                widgetThemeMode = widgetThemeMode,
                isBackgroundOn = isBackgroundOn,
                transparencyPercent = transparencyPercent,
                isDarkSystem = isDark,
                is2x2 = is2x2,
                isKitchen = isKitchen
            )

            // 2. Card 1 — Background Switch Row
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(26.dp),
                color = cardBg
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Background",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        color = mainTextColor
                    )
                    Switch(
                        checked = isBackgroundOn,
                        onCheckedChange = { isBackgroundOn = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = activeBlue,
                            uncheckedThumbColor = Color.White,
                            uncheckedTrackColor = if (isDark) Color(0xFF374151) else Color(0xFFD1D5DB),
                            uncheckedBorderColor = Color.Transparent,
                            checkedBorderColor = Color.Transparent
                        )
                    )
                }
            }

            // 3. Section Header — Background color
            Text(
                text = "Background color",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = mutedTextColor,
                modifier = Modifier
                    .alpha(if (isBackgroundOn) 1.0f else 0.4f)
                    .padding(start = 28.dp, top = 4.dp, bottom = 2.dp)
            )

            // 4. Card 2 — Radio-Button Theme Selector
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .alpha(if (isBackgroundOn) 1.0f else 0.4f),
                shape = RoundedCornerShape(26.dp),
                color = cardBg
            ) {
                Column {
                    ThemeRadioButtonRow(
                        label = "Match phone setting",
                        selected = widgetThemeMode == "SYSTEM",
                        onClick = { if (isBackgroundOn) widgetThemeMode = "SYSTEM" },
                        enabled = isBackgroundOn,
                        isDark = isDark,
                        mainTextColor = mainTextColor
                    )
                    HorizontalDivider(
                        thickness = 0.5.dp,
                        color = dividerColor,
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )
                    ThemeRadioButtonRow(
                        label = "Light",
                        selected = widgetThemeMode == "LIGHT",
                        onClick = { if (isBackgroundOn) widgetThemeMode = "LIGHT" },
                        enabled = isBackgroundOn,
                        isDark = isDark,
                        mainTextColor = mainTextColor
                    )
                    HorizontalDivider(
                        thickness = 0.5.dp,
                        color = dividerColor,
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )
                    ThemeRadioButtonRow(
                        label = "Dark",
                        selected = widgetThemeMode == "DARK",
                        onClick = { if (isBackgroundOn) widgetThemeMode = "DARK" },
                        enabled = isBackgroundOn,
                        isDark = isDark,
                        mainTextColor = mainTextColor
                    )
                }
            }

            // 5. Card 3 — Transparency Slider Card
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .alpha(if (isBackgroundOn) 1.0f else 0.4f),
                shape = RoundedCornerShape(26.dp),
                color = cardBg
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Transparency",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium,
                            color = mainTextColor
                        )
                        Text(
                            text = "${transparencyPercent.roundToInt()}%",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = mutedTextColor
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    OneUiSlider(
                        value = transparencyPercent,
                        onValueChange = { transparencyPercent = it },
                        enabled = isBackgroundOn,
                        isDark = isDark
                    )
                }
            }
        }
    }
}

@Composable
private fun WidgetWallpaperPreview(
    widgetThemeMode: String,
    isBackgroundOn: Boolean,
    transparencyPercent: Float,
    isDarkSystem: Boolean,
    is2x2: Boolean = true,
    isKitchen: Boolean = false
) {
    val effectiveThemeMode = when (widgetThemeMode) {
        "LIGHT" -> "LIGHT"
        "DARK" -> "DARK"
        else -> if (isDarkSystem) "DARK" else "LIGHT"
    }

    val effectiveAlpha = if (isBackgroundOn) {
        ((100f - transparencyPercent) / 100f).coerceIn(0.0f, 1.0f)
    } else {
        0.0f
    }

    val previewBgBaseColor = if (effectiveThemeMode == "DARK") {
        Color(0xFF1E2025)
    } else {
        Color(0xFFFFFFFF)
    }

    val previewBgColor = previewBgBaseColor.copy(alpha = effectiveAlpha)

    val (previewMainTextColor, previewSubTextColor) = when {
        !isBackgroundOn || effectiveAlpha < 0.25f -> {
            Color(0xFFFFFFFF) to Color(0xFFD1D5DB)
        }
        effectiveThemeMode == "DARK" -> {
            Color(0xFFF5F7FA) to Color(0xFF9CA3AF)
        }
        else -> {
            Color(0xFF1A1C1E) to Color(0xFF6C727F)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .height(if (is2x2) 220.dp else 180.dp)
            .clip(RoundedCornerShape(28.dp))
            .background(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF2E1065),
                        Color(0xFF1E1B4B),
                        Color(0xFF0F172A),
                        Color(0xFF030712)
                    ),
                    center = Offset(300f, 200f),
                    radius = 600f
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stars = listOf(
                Offset(size.width * 0.15f, size.height * 0.25f) to 2.5f,
                Offset(size.width * 0.82f, size.height * 0.20f) to 3.0f,
                Offset(size.width * 0.70f, size.height * 0.75f) to 2.0f,
                Offset(size.width * 0.25f, size.height * 0.80f) to 1.8f,
                Offset(size.width * 0.88f, size.height * 0.55f) to 2.2f,
                Offset(size.width * 0.10f, size.height * 0.60f) to 2.0f,
                Offset(size.width * 0.50f, size.height * 0.15f) to 2.8f,
                Offset(size.width * 0.62f, size.height * 0.35f) to 1.5f,
                Offset(size.width * 0.35f, size.height * 0.40f) to 2.0f
            )
            for ((offset, radius) in stars) {
                drawCircle(
                    color = Color.White.copy(alpha = 0.65f),
                    radius = radius,
                    center = offset
                )
            }
        }

        if (is2x2) {
            // 2x2 Card Dashboard Preview
            Box(
                modifier = Modifier
                    .width(180.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(previewBgColor)
                    .padding(14.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(if (isKitchen) Color(0xFFFFF4E0) else Color(0xFFE6F7F0)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (isKitchen) "🍳" else "📈",
                                fontSize = 11.sp
                            )
                        }

                        Spacer(modifier = Modifier.width(6.dp))

                        Text(
                            text = if (isKitchen) "Kitchen Queue" else "Infusion POS",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = previewMainTextColor,
                            modifier = Modifier.weight(1f)
                        )

                        Box(
                            modifier = Modifier
                                .size(20.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFF1F3F5)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "↻",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = previewSubTextColor
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = if (isKitchen) "Pending Queue" else "Today's Sales",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Medium,
                        color = previewSubTextColor
                    )

                    Spacer(modifier = Modifier.height(2.dp))

                    Text(
                        text = if (isKitchen) "3 Orders" else "₱1,733.00",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = previewMainTextColor
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (effectiveThemeMode == "DARK") Color(0xFF2C3038) else Color(0xFFF1F3F5))
                            .padding(horizontal = 8.dp, vertical = 5.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = if (isKitchen) "Unpaid" else "Completed",
                                fontSize = 10.sp,
                                color = previewSubTextColor
                            )
                            Text(
                                text = if (isKitchen) "₱350.00" else "12",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isKitchen) Color(0xFFD97706) else Color(0xFF10B981)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(28.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (isKitchen) Color(0xFFF59E0B) else Color(0xFF10B981)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (isKitchen) "Open Kitchen" else "Express Checkout",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }
        } else {
            // 2x1 Horizontal Pill Preview
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(previewBgColor)
                    .padding(horizontal = 24.dp, vertical = 12.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                Column {
                    Text(
                        text = if (isKitchen) "KITCHEN QUEUE" else "TOTAL SALES",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = previewSubTextColor,
                        letterSpacing = 0.5.sp
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = if (isKitchen) "3 Orders" else "₱1,733.00",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = previewMainTextColor
                    )
                }
            }
        }
    }
}

@Composable
private fun ThemeRadioButtonRow(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    enabled: Boolean,
    isDark: Boolean,
    mainTextColor: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(
            selected = selected,
            onClick = null,
            enabled = enabled,
            colors = RadioButtonDefaults.colors(
                selectedColor = Color(0xFF2563EB),
                unselectedColor = if (isDark) Color(0xFF6B7280) else Color(0xFF9CA3AF),
                disabledSelectedColor = Color(0xFF9CA3AF),
                disabledUnselectedColor = Color(0xFF6B7280)
            )
        )
        Spacer(modifier = Modifier.width(14.dp))
        Text(
            text = label,
            fontSize = 16.sp,
            fontWeight = FontWeight.Normal,
            color = mainTextColor
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun OneUiSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    enabled: Boolean,
    isDark: Boolean
) {
    val activeTrackColor = if (enabled) Color(0xFF2563EB) else Color(0xFF9CA3AF)
    val inactiveTrackColor = if (isDark) Color(0xFF2D3038) else Color(0xFFE5E7EB)

    Slider(
        value = value,
        onValueChange = onValueChange,
        enabled = enabled,
        valueRange = 0f..100f,
        colors = SliderDefaults.colors(
            thumbColor = Color.White,
            activeTrackColor = activeTrackColor,
            inactiveTrackColor = inactiveTrackColor,
            disabledThumbColor = Color.White,
            disabledActiveTrackColor = Color(0xFF9CA3AF),
            disabledInactiveTrackColor = inactiveTrackColor
        ),
        thumb = {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .background(Color.White, CircleShape)
                    .border(
                        width = 3.dp,
                        color = activeTrackColor,
                        shape = CircleShape
                    )
            )
        },
        track = { sliderState ->
            val rangeSpan = (sliderState.valueRange.endInclusive - sliderState.valueRange.start).coerceAtLeast(0.0001f)
            val fraction = ((sliderState.value - sliderState.valueRange.start) / rangeSpan).coerceIn(0f, 1f)

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                ) {
                    val trackWidth = size.width
                    val trackHeight = size.height
                    val activeWidth = trackWidth * fraction

                    // Inactive track
                    drawRoundRect(
                        color = inactiveTrackColor,
                        size = Size(trackWidth, trackHeight),
                        cornerRadius = CornerRadius(trackHeight / 2, trackHeight / 2)
                    )

                    // Active track
                    if (activeWidth > 0) {
                        drawRoundRect(
                            color = activeTrackColor,
                            size = Size(activeWidth, trackHeight),
                            cornerRadius = CornerRadius(trackHeight / 2, trackHeight / 2)
                        )
                    }

                    // End-cap track dots (0% and 100% dots)
                    val dotRadius = 2.dp.toPx()
                    val dotColor = if (isDark) Color(0xFF6B7280) else Color(0xFF9CA3AF)

                    // 0% dot (start dot)
                    drawCircle(
                        color = if (fraction > 0.05f) Color.White.copy(alpha = 0.8f) else dotColor,
                        radius = dotRadius,
                        center = Offset(trackHeight / 2, trackHeight / 2)
                    )
                    // 100% dot (end dot)
                    drawCircle(
                        color = if (fraction > 0.95f) Color.White.copy(alpha = 0.8f) else dotColor,
                        radius = dotRadius,
                        center = Offset(trackWidth - trackHeight / 2, trackHeight / 2)
                    )
                }
            }
        }
    )
}
