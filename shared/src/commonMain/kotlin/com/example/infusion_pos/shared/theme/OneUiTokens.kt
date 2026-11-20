package com.example.infusion_pos.shared.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

object OneUiTokens {
    // Corner Radii
    val FocusBlockCornerRadius: Dp = 24.dp
    val FocusBlockShape: RoundedCornerShape = RoundedCornerShape(FocusBlockCornerRadius)

    val PillCornerPercent: Int = 50
    val PillShape: RoundedCornerShape = RoundedCornerShape(percent = PillCornerPercent)

    // Component Heights & Touch Targets
    val SearchBarHeight: Dp = 48.dp
    val PrimaryActionButtonHeight: Dp = 48.dp
    val ListRowMinHeight: Dp = 56.dp

    // Margins, Spacing & Keylines
    val ScreenHorizontalPadding: Dp = 16.dp
    val CardVerticalSpacing: Dp = 12.dp
    val CardInternalPadding: Dp = 16.dp
    val SearchBarHorizontalPadding: Dp = 16.dp

    // Typography Standards
    val PrimaryTextSize: TextUnit = 16.sp
    val SecondaryTextSize: TextUnit = 13.sp
    val TopAppBarExpandedTitleSize: TextUnit = 28.sp
    val TopAppBarCollapsedTitleSize: TextUnit = 18.sp
}
