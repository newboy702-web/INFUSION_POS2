package com.example.infusion_pos.shared.components

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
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
    modifier: Modifier = Modifier
) {
    val searchBarHeight = (48 * uiScale).dp
    val interactionSource = remember { MutableInteractionSource() }
    val shape = OneUiTokens.PillShape

    BasicTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = modifier
            .height(searchBarHeight)
            .shadow(elevation = (2 * uiScale).dp, shape = shape),
        singleLine = true,
        textStyle = TextStyle(
            fontSize = (15 * uiScale).sp,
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
                    fontSize = (15 * uiScale).sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            },
            leadingIcon = {
                Text(
                    text = "🔍",
                    fontSize = (16 * uiScale).sp
                )
            },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(
                        onClick = { onQueryChange("") },
                        modifier = Modifier.size((24 * uiScale).dp)
                    ) {
                        Text(
                            text = "✕",
                            fontSize = (14 * uiScale).sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            },
            contentPadding = PaddingValues(
                horizontal = (16 * uiScale).dp,
                vertical = (8 * uiScale).dp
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
