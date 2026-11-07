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

enum class PosAccentOption {
    CLASSIC_DARK,
    OCEAN_BLUE,
    EMERALD_GREEN,
    KHAKI,
    CRIMSON_RED,
    WARM_AMBER,
    ROYAL_PURPLE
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
    SYSTEM,
    LIGHT,
    DARK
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
    AccentPreset(PosAccentOption.KHAKI, "Khaki", Color(0xFF4F4B46), Color(0xFFE5E2DC)),
    AccentPreset(PosAccentOption.WARM_AMBER, "Warm Amber", Color(0xFFDD6B20), Color(0xFFFEEBC8)),
    AccentPreset(PosAccentOption.ROYAL_PURPLE, "Royal Purple", Color(0xFF6B46C1), Color(0xFFE9D8FD))
)

fun getPresetColorScheme(preset: AccentPreset, isDark: Boolean): ColorScheme {
    val darkPrimary = when (preset.option) {
        PosAccentOption.CLASSIC_DARK -> Color(0xFF80CBC4) // Bright Cyan/Teal Slate
        PosAccentOption.OCEAN_BLUE -> Color(0xFF64B5F6)   // Bright Vivid Blue
        PosAccentOption.EMERALD_GREEN -> Color(0xFF48BB84) // Bright Mint/Emerald
        PosAccentOption.KHAKI, PosAccentOption.CRIMSON_RED -> Color(0xFFC0B8AD) // Dark Khaki / Taupe
        PosAccentOption.WARM_AMBER -> Color(0xFFF2AC38)    // Bright Warm Amber
        PosAccentOption.ROYAL_PURPLE -> Color(0xFFBA68C8)  // Bright Vivid Purple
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
            outline = Color(0xFFCFD8DC),
            outlineVariant = Color(0xFFE0E0E0)
        )
    }
}

@Composable
fun InfusionCafe_POSTheme(
    accentOption: PosAccentOption = PosAccentOption.CLASSIC_DARK,
    modeOption: PosModeOption = PosModeOption.LIGHT,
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
        else -> if (accentOption == PosAccentOption.CRIMSON_RED) PosAccentOption.KHAKI else accentOption
    }

    val finalMode = when (posTheme) {
        PosThemeOption.SYSTEM -> PosModeOption.SYSTEM
        PosThemeOption.LIGHT -> PosModeOption.LIGHT
        PosThemeOption.DARK -> PosModeOption.DARK
        else -> modeOption
    }

    val preset = AccentColorPresets.find { it.option == finalAccent } ?: AccentColorPresets[0]

    val isDark = when (finalMode) {
        PosModeOption.DARK -> true
        PosModeOption.LIGHT -> false
        PosModeOption.SYSTEM -> darkTheme
    }

    val colorScheme = when {
        dynamicColor && (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) -> {
            if (isDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        else -> getPresetColorScheme(preset, isDark = isDark)
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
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
