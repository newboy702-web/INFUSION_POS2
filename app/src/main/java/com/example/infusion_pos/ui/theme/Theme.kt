package com.example.infusion_pos.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

enum class PosAccentOption {
    CLASSIC_DARK,
    OCEAN_BLUE,
    EMERALD_GREEN,
    KHAKI,
    CRIMSON_RED,
    WARM_AMBER,
    ROYAL_PURPLE,
    CUSTOM
}

enum class PosModeOption {
    SYSTEM,
    LIGHT,
    DARK
}

enum class PosThemeOption {
    CLASSIC_DARK,
    OCEAN_BLUE,
    EMERALD_GREEN,
    KHAKI,
    CRIMSON_RED,
    WARM_AMBER,
    ROYAL_PURPLE,
    CUSTOM,
    SYSTEM,
    LIGHT,
    DARK
}

fun parseHexColor(hexStr: String?, defaultColor: Color = Color(0xFF2F855A)): Color {
    if (hexStr.isNullOrBlank()) return defaultColor
    return try {
        var clean = hexStr.trim().removePrefix("#").removePrefix("0x").removePrefix("0X")
        if (clean.length == 3) {
            clean = "${clean[0]}${clean[0]}${clean[1]}${clean[1]}${clean[2]}${clean[2]}"
        }
        if (clean.length == 6) {
            clean = "FF$clean"
        }
        val colorInt = clean.toLong(16).toInt()
        Color(colorInt)
    } catch (_: Exception) {
        defaultColor
    }
}

fun parsePosAccentOption(raw: String?): PosAccentOption {
    if (raw.isNullOrBlank()) return PosAccentOption.CLASSIC_DARK

    val clean = raw.trim().uppercase(java.util.Locale.US).replace(" ", "_").replace("-", "_")

    try {
        return PosAccentOption.valueOf(clean)
    } catch (_: Exception) {}

    return when {
        clean.contains("CUSTOM") -> PosAccentOption.CUSTOM
        clean.contains("EMERALD") || clean.contains("GREEN") -> PosAccentOption.EMERALD_GREEN
        clean.contains("OCEAN") || clean.contains("BLUE") -> PosAccentOption.OCEAN_BLUE
        clean.contains("CLASSIC") || clean.contains("SLATE") -> PosAccentOption.CLASSIC_DARK
        clean.contains("KHAKI") || clean.contains("TAUPE") -> PosAccentOption.KHAKI
        clean.contains("CRIMSON") || clean.contains("RED") -> PosAccentOption.CRIMSON_RED
        clean.contains("WARM") || clean.contains("AMBER") || clean.contains("ORANGE") -> PosAccentOption.WARM_AMBER
        clean.contains("ROYAL") || clean.contains("PURPLE") -> PosAccentOption.ROYAL_PURPLE
        else -> PosAccentOption.CLASSIC_DARK
    }
}

fun parsePosModeOption(raw: String?): PosModeOption {
    if (raw.isNullOrBlank()) return PosModeOption.LIGHT

    val clean = raw.trim().uppercase(java.util.Locale.US).replace(" ", "_").replace("-", "_")

    try {
        return PosModeOption.valueOf(clean)
    } catch (_: Exception) {}

    return when {
        clean.contains("DARK") || clean.contains("NIGHT") -> PosModeOption.DARK
        clean.contains("SYSTEM") || clean.contains("DEFAULT") || clean.contains("DEVICE") -> PosModeOption.SYSTEM
        clean.contains("LIGHT") || clean.contains("DAY") -> PosModeOption.LIGHT
        else -> PosModeOption.LIGHT
    }
}

data class AccentPreset(
    val option: PosAccentOption,
    val name: String,
    val primaryColor: Color,
    val containerColor: Color
)

val PaletteGreen = Color(0xFF48BB84)
val PaletteDarkSlate = Color(0xFF2E3B40)
val PaletteRed = Color(0xFFEF5350)
val PaletteAmber = Color(0xFFF2AC38)

val AccentColorPresets = listOf(
    AccentPreset(PosAccentOption.CLASSIC_DARK, "Classic Dark", Color(0xFF2E3B40), Color(0xFFD0DCDD)),
    AccentPreset(PosAccentOption.OCEAN_BLUE, "Ocean Blue", Color(0xFF2B6CB0), Color(0xFFC3DAFE)),
    AccentPreset(PosAccentOption.EMERALD_GREEN, "Emerald Green", Color(0xFF2F855A), Color(0xFFC6F6D5)),
    AccentPreset(PosAccentOption.WARM_AMBER, "Warm Amber", Color(0xFFDD6B20), Color(0xFFFEEBC8))
)

fun getCustomColorScheme(customPrimary: Color, isDark: Boolean): ColorScheme {
    val isPrimaryLight = (0.299f * customPrimary.red + 0.587f * customPrimary.green + 0.114f * customPrimary.blue) > 0.65f
    val onPrimaryColor = if (isPrimaryLight) Color(0xFF12181B) else Color.White

    val darkPrimary = Color(
        red = (customPrimary.red + 0.35f).coerceAtMost(1f),
        green = (customPrimary.green + 0.35f).coerceAtMost(1f),
        blue = (customPrimary.blue + 0.35f).coerceAtMost(1f),
        alpha = 1f
    )
    val lightContainer = Color(
        red = customPrimary.red + (1f - customPrimary.red) * 0.75f,
        green = customPrimary.green + (1f - customPrimary.green) * 0.75f,
        blue = customPrimary.blue + (1f - customPrimary.blue) * 0.75f,
        alpha = 1f
    )

    return if (isDark) {
        darkColorScheme(
            primary = darkPrimary,
            onPrimary = Color(0xFF12181B),
            primaryContainer = darkPrimary.copy(alpha = 0.25f),
            onPrimaryContainer = Color.White,
            secondary = darkPrimary,
            onSecondary = Color(0xFF12181B),
            secondaryContainer = Color(0xFF2A343A),
            onSecondaryContainer = Color.White,
            tertiary = PaletteAmber,
            onTertiary = Color.Black,
            background = Color(0xFF12181B),
            onBackground = Color(0xFFF0F4F8),
            surface = Color(0xFF1E272C),
            onSurface = Color(0xFFF0F4F8),
            surfaceVariant = Color(0xFF2A343A),
            onSurfaceVariant = Color(0xFFD0D8E0),
            surfaceTint = Color.Transparent,
            surfaceContainerLowest = Color(0xFF12181B),
            surfaceContainerLow = Color(0xFF1A2226),
            surfaceContainer = Color(0xFF1E272C),
            surfaceContainerHigh = Color(0xFF242E34),
            surfaceContainerHighest = Color(0xFF2A343A),
            outline = Color(0xFF4A5862),
            outlineVariant = Color(0xFF3A4850)
        )
    } else {
        lightColorScheme(
            primary = customPrimary,
            onPrimary = onPrimaryColor,
            primaryContainer = lightContainer,
            onPrimaryContainer = customPrimary,
            secondary = customPrimary,
            onSecondary = onPrimaryColor,
            secondaryContainer = Color(0xFFE2E8F0),
            onSecondaryContainer = customPrimary,
            tertiary = PaletteAmber,
            onTertiary = Color.Black,
            background = Color(0xFFECEFF1),
            onBackground = Color(0xFF1E272C),
            surface = Color.White,
            onSurface = Color(0xFF1E272C),
            surfaceVariant = Color(0xFFF4F6F7),
            onSurfaceVariant = Color(0xFF424242),
            surfaceTint = Color.Transparent,
            surfaceContainerLowest = Color.White,
            surfaceContainerLow = Color(0xFFF8FAFB),
            surfaceContainer = Color.White,
            surfaceContainerHigh = Color(0xFFF4F6F7),
            surfaceContainerHighest = Color(0xFFECEFF1),
            outline = Color(0xFFCFD8DC),
            outlineVariant = Color(0xFFE0E0E0)
        )
    }
}

fun getPresetColorScheme(preset: AccentPreset, isDark: Boolean): ColorScheme {
    val darkPrimary = when (preset.option) {
        PosAccentOption.CLASSIC_DARK -> Color(0xFF80CBC4) // Bright Cyan/Teal Slate
        PosAccentOption.OCEAN_BLUE -> Color(0xFF64B5F6)   // Bright Vivid Blue
        PosAccentOption.EMERALD_GREEN -> Color(0xFF48BB84) // Bright Mint/Emerald
        PosAccentOption.KHAKI, PosAccentOption.CRIMSON_RED -> Color(0xFFC0B8AD) // Dark Khaki / Taupe
        PosAccentOption.WARM_AMBER -> Color(0xFFF2AC38)    // Bright Warm Amber
        PosAccentOption.ROYAL_PURPLE -> Color(0xFFBA68C8)  // Bright Vivid Purple
        PosAccentOption.CUSTOM -> Color(0xFF48BB84)
    }

    return if (isDark) {
        darkColorScheme(
            primary = darkPrimary,
            onPrimary = Color(0xFF12181B),
            primaryContainer = darkPrimary.copy(alpha = 0.25f),
            onPrimaryContainer = Color.White,
            secondary = darkPrimary,
            onSecondary = Color(0xFF12181B),
            secondaryContainer = Color(0xFF2A343A),
            onSecondaryContainer = Color.White,
            tertiary = PaletteAmber,
            onTertiary = Color.Black,
            background = Color(0xFF12181B),
            onBackground = Color(0xFFF0F4F8),
            surface = Color(0xFF1E272C),
            onSurface = Color(0xFFF0F4F8),
            surfaceVariant = Color(0xFF2A343A),
            onSurfaceVariant = Color(0xFFD0D8E0),
            surfaceTint = Color.Transparent,
            surfaceContainerLowest = Color(0xFF12181B),
            surfaceContainerLow = Color(0xFF1A2226),
            surfaceContainer = Color(0xFF1E272C),
            surfaceContainerHigh = Color(0xFF242E34),
            surfaceContainerHighest = Color(0xFF2A343A),
            outline = Color(0xFF4A5862),
            outlineVariant = Color(0xFF3A4850)
        )
    } else {
        lightColorScheme(
            primary = preset.primaryColor,
            onPrimary = Color.White,
            primaryContainer = preset.containerColor,
            onPrimaryContainer = preset.primaryColor,
            secondary = preset.primaryColor,
            onSecondary = Color.White,
            secondaryContainer = Color(0xFFE2E8F0),
            onSecondaryContainer = preset.primaryColor,
            tertiary = PaletteAmber,
            onTertiary = Color.Black,
            background = Color(0xFFECEFF1),
            onBackground = Color(0xFF1E272C),
            surface = Color.White,
            onSurface = Color(0xFF1E272C),
            surfaceVariant = Color(0xFFF4F6F7),
            onSurfaceVariant = Color(0xFF424242),
            surfaceTint = Color.Transparent,
            surfaceContainerLowest = Color.White,
            surfaceContainerLow = Color(0xFFF8FAFB),
            surfaceContainer = Color.White,
            surfaceContainerHigh = Color(0xFFF4F6F7),
            surfaceContainerHighest = Color(0xFFECEFF1),
            outline = Color(0xFFCFD8DC),
            outlineVariant = Color(0xFFE0E0E0)
        )
    }
}

@Composable
fun InfusionCafe_POSTheme(
    accentOption: PosAccentOption = PosAccentOption.CLASSIC_DARK,
    modeOption: PosModeOption = PosModeOption.LIGHT,
    customAccentHex: String? = null,
    posTheme: PosThemeOption? = null,
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current

    val finalAccent = when (posTheme) {
        PosThemeOption.OCEAN_BLUE -> PosAccentOption.OCEAN_BLUE
        PosThemeOption.EMERALD_GREEN -> PosAccentOption.EMERALD_GREEN
        PosThemeOption.KHAKI, PosThemeOption.CRIMSON_RED -> PosAccentOption.KHAKI
        PosThemeOption.WARM_AMBER -> PosAccentOption.WARM_AMBER
        PosThemeOption.ROYAL_PURPLE -> PosAccentOption.ROYAL_PURPLE
        PosThemeOption.CLASSIC_DARK -> PosAccentOption.CLASSIC_DARK
        PosThemeOption.CUSTOM -> PosAccentOption.CUSTOM
        else -> if (accentOption == PosAccentOption.CRIMSON_RED) PosAccentOption.KHAKI else accentOption
    }

    val finalMode = when (posTheme) {
        PosThemeOption.SYSTEM -> PosModeOption.SYSTEM
        PosThemeOption.LIGHT -> PosModeOption.LIGHT
        PosThemeOption.DARK -> PosModeOption.DARK
        else -> modeOption
    }

    val isDark = when (finalMode) {
        PosModeOption.DARK -> true
        PosModeOption.LIGHT -> false
        PosModeOption.SYSTEM -> darkTheme
    }

    val colorScheme = when {
        dynamicColor && (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) -> {
            if (isDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        finalAccent == PosAccentOption.CUSTOM -> {
            val customColor = parseHexColor(customAccentHex)
            getCustomColorScheme(customColor, isDark = isDark)
        }
        else -> {
            val preset = AccentColorPresets.find { it.option == finalAccent } ?: AccentColorPresets[0]
            getPresetColorScheme(preset, isDark = isDark)
        }
    }

    val view = androidx.compose.ui.platform.LocalView.current
    if (!view.isInEditMode) {
        androidx.compose.runtime.SideEffect {
            val window = (view.context as? android.app.Activity)?.window
            if (window != null) {
                val insetsController = androidx.core.view.WindowCompat.getInsetsController(window, view)
                insetsController.isAppearanceLightStatusBars = !isDark
                insetsController.isAppearanceLightNavigationBars = !isDark
            }
        }
    }

    val oneUiShapes = androidx.compose.material3.Shapes(
        extraSmall = androidx.compose.foundation.shape.RoundedCornerShape(12.dp),
        small = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),
        medium = com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape,
        large = com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape,
        extraLarge = com.example.infusion_pos.shared.theme.OneUiTokens.FocusBlockShape
    )

    MaterialTheme(
        colorScheme = colorScheme,
        typography = com.example.infusion_pos.shared.theme.OneUiTypography,
        shapes = oneUiShapes,
        content = content,
    )
}

@Suppress("unused")
@Composable
fun INFUSION_POSTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit,
) {
    InfusionCafe_POSTheme(
        accentOption = PosAccentOption.CLASSIC_DARK,
        modeOption = if (darkTheme) PosModeOption.DARK else PosModeOption.LIGHT,
        darkTheme = darkTheme,
        dynamicColor = dynamicColor,
        content = content,
    )
}
