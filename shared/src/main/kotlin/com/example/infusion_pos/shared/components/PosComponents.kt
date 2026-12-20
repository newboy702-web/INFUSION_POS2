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
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.exponentialDecay
import androidx.compose.foundation.HorizontalScrollbar
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.ScrollbarStyle
import androidx.compose.foundation.VerticalScrollbar
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.v2.ScrollbarAdapter
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.compose.ui.input.pointer.util.VelocityTracker
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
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
 * Utility function to launch the native Windows Touch Keyboard (TabTip.exe / osk.exe)
 * when a text field gains focus or is tapped on a Windows touch tablet or PC.
 */
fun launchWindowsTouchKeyboard() {
    try {
        val osName = System.getProperty("os.name")?.lowercase(java.util.Locale.US) ?: ""
        if (!osName.contains("win")) return

        val tabTipPath = "C:\\Program Files\\Common Files\\microsoft shared\\ink\\TabTip.exe"
        val tabTipFile = java.io.File(tabTipPath)
        if (tabTipFile.exists()) {
            ProcessBuilder("cmd", "/c", "start", "", tabTipPath).start()
        } else {
            val system32Osk = "C:\\Windows\\System32\\osk.exe"
            if (java.io.File(system32Osk).exists()) {
                ProcessBuilder("cmd", "/c", "start", system32Osk).start()
            }
        }
    } catch (_: Exception) {
        // Safe catch for non-Windows operating systems
    }
}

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

/**
 * Touch & Mouse drag scroll modifier for ScrollState (verticalScroll / horizontalScroll).
 * Intercepts finger/pointer drags in PointerEventPass.Initial so swiping/gliding
 * over clickable tiles (product cards, category chips) instantly scrolls the list
 * without requiring heavy finger force, while allowing stationary taps to select items cleanly.
 */
fun Modifier.touchAndMouseScrollable(
    scrollState: ScrollState,
    orientation: Orientation = Orientation.Vertical,
    reverseDirection: Boolean = false,
    enabled: Boolean = true,
    coroutineScope: CoroutineScope? = null
): Modifier = if (!enabled) this else this.pointerInput(scrollState) {
    val velocityTracker = VelocityTracker()
    var flingJob: kotlinx.coroutines.Job? = null

    coroutineScope?.launch {
        awaitPointerEventScope {
            while (true) {
                val event = awaitPointerEvent()
                if (event.type == PointerEventType.Scroll) {
                    for (change in event.changes) {
                        val scrollDelta = change.scrollDelta
                        val rawDelta = if (orientation == Orientation.Vertical) {
                            if (scrollDelta.y != 0f) scrollDelta.y else scrollDelta.x
                        } else {
                            if (scrollDelta.x != 0f) scrollDelta.x else scrollDelta.y
                        }
                        if (rawDelta != 0f) {
                            val pixelDelta = rawDelta * 40f
                            val actualDelta = if (reverseDirection) -pixelDelta else pixelDelta
                            scrollState.dispatchRawDelta(actualDelta)
                            change.consume()
                        }
                    }
                }
            }
        }
    }

    awaitPointerEventScope {
        while (true) {
            val down = awaitFirstDown(pass = PointerEventPass.Initial, requireUnconsumed = false)
            val downPos = down.position
            var isDragging = false
            velocityTracker.resetTracking()

            while (true) {
                val event = awaitPointerEvent(PointerEventPass.Initial)
                val change = event.changes.firstOrNull { it.id == down.id }
                if (change == null || !change.pressed) {
                    break
                }

                val currentPos = change.position
                val dragDelta = currentPos - downPos
                val mainDelta = if (orientation == Orientation.Vertical) dragDelta.y else dragDelta.x
                val crossDelta = if (orientation == Orientation.Vertical) dragDelta.x else dragDelta.y

                val absMain = kotlin.math.abs(mainDelta)
                val absCross = kotlin.math.abs(crossDelta)

                if (!isDragging && absMain > 4.dp.toPx() && absMain > absCross) {
                    isDragging = true
                    flingJob?.cancel()
                }

                if (isDragging) {
                    val prevPos = change.previousPosition
                    val delta = if (orientation == Orientation.Vertical) {
                        currentPos.y - prevPos.y
                    } else {
                        currentPos.x - prevPos.x
                    }
                    if (delta != 0f) {
                        val actualDelta = if (reverseDirection) -delta else delta
                        scrollState.dispatchRawDelta(-actualDelta)
                        velocityTracker.addPosition(change.uptimeMillis, change.position)
                        change.consume()
                    }
                }
            }

            if (isDragging && coroutineScope != null) {
                val velocity = if (orientation == Orientation.Vertical) {
                    velocityTracker.calculateVelocity().y
                } else {
                    velocityTracker.calculateVelocity().x
                }
                if (kotlin.math.abs(velocity) > 80f) {
                    flingJob = coroutineScope.launch {
                        val anim = Animatable(0f)
                        val targetVelocity = if (reverseDirection) -velocity else velocity
                        var lastValue = 0f
                        anim.animateDecay(
                            initialVelocity = targetVelocity,
                            animationSpec = exponentialDecay(frictionMultiplier = 1.1f)
                        ) {
                            val delta = value - lastValue
                            lastValue = value
                            scrollState.dispatchRawDelta(-delta)
                        }
                    }
                }
            }
        }
    }
}

/**
 * Touch & Mouse drag scroll modifier for LazyListState (LazyColumn / LazyRow).
 * Intercepts finger/pointer drags in PointerEventPass.Initial so swiping/gliding
 * over clickable tiles (product cards, category chips) instantly scrolls the list
 * without requiring heavy finger force, while allowing stationary taps to select items cleanly.
 */
fun Modifier.touchAndMouseScrollable(
    lazyListState: LazyListState,
    orientation: Orientation = Orientation.Vertical,
    reverseDirection: Boolean = false,
    enabled: Boolean = true,
    coroutineScope: CoroutineScope? = null
): Modifier = if (!enabled) this else this.pointerInput(lazyListState) {
    val velocityTracker = VelocityTracker()
    var flingJob: kotlinx.coroutines.Job? = null

    coroutineScope?.launch {
        awaitPointerEventScope {
            while (true) {
                val event = awaitPointerEvent()
                if (event.type == PointerEventType.Scroll) {
                    for (change in event.changes) {
                        val scrollDelta = change.scrollDelta
                        val rawDelta = if (orientation == Orientation.Vertical) {
                            if (scrollDelta.y != 0f) scrollDelta.y else scrollDelta.x
                        } else {
                            if (scrollDelta.x != 0f) scrollDelta.x else scrollDelta.y
                        }
                        if (rawDelta != 0f) {
                            val pixelDelta = rawDelta * 40f
                            val actualDelta = if (reverseDirection) -pixelDelta else pixelDelta
                            lazyListState.dispatchRawDelta(actualDelta)
                            change.consume()
                        }
                    }
                }
            }
        }
    }

    awaitPointerEventScope {
        while (true) {
            val down = awaitFirstDown(pass = PointerEventPass.Initial, requireUnconsumed = false)
            val downPos = down.position
            var isDragging = false
            velocityTracker.resetTracking()

            while (true) {
                val event = awaitPointerEvent(PointerEventPass.Initial)
                val change = event.changes.firstOrNull { it.id == down.id }
                if (change == null || !change.pressed) {
                    break
                }

                val currentPos = change.position
                val dragDelta = currentPos - downPos
                val mainDelta = if (orientation == Orientation.Vertical) dragDelta.y else dragDelta.x
                val crossDelta = if (orientation == Orientation.Vertical) dragDelta.x else dragDelta.y

                val absMain = kotlin.math.abs(mainDelta)
                val absCross = kotlin.math.abs(crossDelta)

                if (!isDragging && absMain > 4.dp.toPx() && absMain > absCross) {
                    isDragging = true
                    flingJob?.cancel()
                }

                if (isDragging) {
                    val prevPos = change.previousPosition
                    val delta = if (orientation == Orientation.Vertical) {
                        currentPos.y - prevPos.y
                    } else {
                        currentPos.x - prevPos.x
                    }
                    if (delta != 0f) {
                        val actualDelta = if (reverseDirection) -delta else delta
                        lazyListState.dispatchRawDelta(-actualDelta)
                        velocityTracker.addPosition(change.uptimeMillis, change.position)
                        change.consume()
                    }
                }
            }

            if (isDragging && coroutineScope != null) {
                val velocity = if (orientation == Orientation.Vertical) {
                    velocityTracker.calculateVelocity().y
                } else {
                    velocityTracker.calculateVelocity().x
                }
                if (kotlin.math.abs(velocity) > 80f) {
                    flingJob = coroutineScope.launch {
                        val anim = Animatable(0f)
                        val targetVelocity = if (reverseDirection) -velocity else velocity
                        var lastValue = 0f
                        anim.animateDecay(
                            initialVelocity = targetVelocity,
                            animationSpec = exponentialDecay(frictionMultiplier = 1.1f)
                        ) {
                            val delta = value - lastValue
                            lastValue = value
                            lazyListState.dispatchRawDelta(-delta)
                        }
                    }
                }
            }
        }
    }
}

/**
 * Touch-friendly vertical scrollbar for Desktop touchscreens.
 */
@Composable
fun TouchVerticalScrollbar(
    adapter: ScrollbarAdapter,
    modifier: Modifier = Modifier,
    uiScale: Float = 1.0f
) {
    VerticalScrollbar(
        adapter = adapter,
        modifier = modifier,
        style = ScrollbarStyle(
            minimalHeight = (36 * uiScale).dp,
            thickness = (10 * uiScale).dp,
            shape = RoundedCornerShape(5.dp),
            hoverDurationMillis = 300,
            unhoverColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.25f),
            hoverColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.85f)
        )
    )
}

/**
 * Touch-friendly horizontal scrollbar for Desktop touchscreens.
 */
@Composable
fun TouchHorizontalScrollbar(
    adapter: ScrollbarAdapter,
    modifier: Modifier = Modifier,
    uiScale: Float = 1.0f
) {
    HorizontalScrollbar(
        adapter = adapter,
        modifier = modifier,
        style = ScrollbarStyle(
            minimalHeight = (36 * uiScale).dp,
            thickness = (10 * uiScale).dp,
            shape = RoundedCornerShape(5.dp),
            hoverDurationMillis = 300,
            unhoverColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.25f),
            hoverColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.85f)
        )
    )
}

