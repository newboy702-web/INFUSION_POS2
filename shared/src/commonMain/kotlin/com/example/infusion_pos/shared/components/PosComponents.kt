package com.example.infusion_pos.shared.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.res.painterResource
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.infusion_pos.shared.theme.OneUiTokens

/**
 * Standard One UI Pill Button (48.dp height, CircleShape/Pill Shape).
 * Used for key primary and secondary actions (Save, Checkout, Print Receipt, Clear, etc.).
 */
@Composable
fun OneUiPillButton(
    onClick: () -> Unit,
    text: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: ButtonColors = ButtonDefaults.buttonColors(
        containerColor = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary
    ),
    height: Dp = OneUiTokens.PrimaryActionButtonHeight,
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
    content: (@Composable RowScope.() -> Unit)? = null
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = OneUiTokens.PillShape,
        colors = colors,
        contentPadding = contentPadding,
        modifier = modifier
            .height(height)
            .shadow(elevation = 2.dp, shape = OneUiTokens.PillShape)
    ) {
        if (content != null) {
            content()
        } else {
            Text(
                text = text,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Samsung One UI Capsule Search Bar (48.dp height, 50% capsule shape, 16.dp internal padding).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PosSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholderText: String,
    uiScale: Float,
    modifier: Modifier = Modifier,
    searchBarHeight: androidx.compose.ui.unit.Dp = (36 * uiScale).dp,
    fontSize: androidx.compose.ui.unit.TextUnit = (12.5 * uiScale).sp,
    onClose: (() -> Unit)? = null
) {
    val interactionSource = remember { MutableInteractionSource() }
    val shape = OneUiTokens.PillShape
    var hasHadFocus by remember { mutableStateOf(false) }

    BasicTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = modifier
            .height(searchBarHeight)
            .shadow(elevation = (1 * uiScale).dp, shape = shape)
            .onFocusChanged { focusState ->
                if (focusState.isFocused) {
                    hasHadFocus = true
                } else if (hasHadFocus && query.isEmpty()) {
                    onClose?.invoke()
                }
            },
        singleLine = true,
        textStyle = TextStyle(
            fontSize = fontSize,
            color = MaterialTheme.colorScheme.onSurface
        ),
        interactionSource = interactionSource,
        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary)
    ) { innerTextField ->
        OutlinedTextFieldDefaults.DecorationBox(
            value = query,
            innerTextField = innerTextField,
            enabled = true,
            singleLine = true,
            visualTransformation = VisualTransformation.None,
            interactionSource = interactionSource,
            placeholder = {
                Text(
                    text = placeholderText,
                    fontSize = fontSize,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            },
            leadingIcon = {
                Icon(
                    painter = painterResource("drawable/sharp_search_24.xml"),
                    contentDescription = "Search",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size((16 * uiScale).dp)
                )
            },
            trailingIcon = {
                if (query.isNotEmpty() || onClose != null) {
                    IconButton(
                        onClick = {
                            if (query.isNotEmpty()) {
                                onQueryChange("")
                            }
                            onClose?.invoke()
                        },
                        modifier = Modifier.size((24 * uiScale).dp)
                    ) {
                        Icon(
                            painter = painterResource("drawable/ic_clear_24.xml"),
                            contentDescription = if (query.isNotEmpty()) "Clear search" else "Close search",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size((16 * uiScale).dp)
                        )
                    }
                }
            },
            contentPadding = PaddingValues(
                start = (10 * uiScale).dp,
                end = (8 * uiScale).dp,
                top = 0.dp,
                bottom = 0.dp
            ),
            container = {
                OutlinedTextFieldDefaults.Container(
                    enabled = true,
                    isError = false,
                    interactionSource = interactionSource,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
                        unfocusedBorderColor = Color.Transparent,
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant
                    ),
                    shape = shape
                )
            }
        )
    }
}

/**
 * Standard Samsung One UI Pill-Track Slider with Circular Thumb and Accent Border.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OneUiSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    steps: Int = 0,
    onValueChangeFinished: (() -> Unit)? = null,
    leadingIcon: @Composable (() -> Unit)? = null,
    activeTrackColor: Color = MaterialTheme.colorScheme.primary,
    inactiveTrackColor: Color = MaterialTheme.colorScheme.primary.copy(alpha = 0.18f),
    thumbColor: Color = MaterialTheme.colorScheme.surface,
    borderColor: Color = MaterialTheme.colorScheme.primary
) {
    androidx.compose.foundation.layout.Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(12.dp)
    ) {
        if (leadingIcon != null) {
            leadingIcon()
        }
        androidx.compose.material3.Slider(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.weight(1f),
            enabled = enabled,
            valueRange = valueRange,
            steps = steps,
            onValueChangeFinished = onValueChangeFinished,
            thumb = {
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .shadow(elevation = 2.dp, shape = CircleShape)
                        .clip(CircleShape)
                        .background(if (enabled) thumbColor else MaterialTheme.colorScheme.surfaceVariant)
                        .border(
                            width = 3.dp,
                            color = if (enabled) borderColor else MaterialTheme.colorScheme.outlineVariant,
                            shape = CircleShape
                        )
                )
            },
            track = { _ ->
                val rangeSpan = (valueRange.endInclusive - valueRange.start).coerceAtLeast(0.0001f)
                val fraction = ((value - valueRange.start) / rangeSpan).coerceIn(0f, 1f)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(14.dp)
                        .clip(CircleShape)
                        .background(if (enabled) inactiveTrackColor else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.2f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(fraction)
                            .clip(CircleShape)
                            .background(if (enabled) activeTrackColor else MaterialTheme.colorScheme.outlineVariant)
                    )
                }
            }
        )
    }
}
