package com.example.infusion_pos.shared.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.infusion_pos.shared.theme.OneUiTokens

/**
 * Samsung One UI Screen Scaffold.
 * Divides the screen into:
 * 1. Top Viewing Area (Collapsible title header & actions)
 * 2. Main Content Body (Focus Block cards & list rows)
 * 3. Bottom Interaction Area (Primary action buttons & bottom navigation bar)
 */
@Composable
fun OneUiScaffold(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    isHeaderCollapsed: Boolean = false,
    navigationIcon: (@Composable () -> Unit)? = null,
    actions: (@Composable RowScope.() -> Unit)? = null,
    bottomBar: (@Composable () -> Unit)? = null,
    floatingActionButton: (@Composable () -> Unit)? = null,
    containerColor: Color = MaterialTheme.colorScheme.background,
    contentPadding: Dp = OneUiTokens.ScreenHorizontalPadding,
    content: @Composable (topPadding: Dp) -> Unit
) {
    val titleFontSize by animateFloatAsState(
        targetValue = if (isHeaderCollapsed) 18f else 28f
    )

    Surface(
        modifier = modifier.fillMaxSize(),
        color = containerColor
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Top Viewing Area: Collapsible Header
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = if (isHeaderCollapsed) 4.dp else 0.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = contentPadding)
                    ) {
                        // Compact Top Bar with Navigation & Actions
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (navigationIcon != null) {
                                navigationIcon()
                                Spacer(modifier = Modifier.width(12.dp))
                            }

                            if (isHeaderCollapsed) {
                                Text(
                                    text = title,
                                    fontSize = OneUiTokens.TopAppBarCollapsedTitleSize,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                            } else {
                                Spacer(modifier = Modifier.weight(1f))
                            }

                            if (actions != null) {
                                actions()
                            }
                        }

                        // Expanded Title Viewing Area
                        AnimatedVisibility(
                            visible = !isHeaderCollapsed,
                            enter = expandVertically() + fadeIn(),
                            exit = shrinkVertically() + fadeOut()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 16.dp, top = 4.dp)
                            ) {
                                Text(
                                    text = title,
                                    fontSize = OneUiTokens.TopAppBarExpandedTitleSize,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (!subtitle.isNullOrBlank()) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = subtitle,
                                        fontSize = OneUiTokens.SecondaryTextSize,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }

                // Main Scrollable Content Area
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = contentPadding)
                ) {
                    content(if (isHeaderCollapsed) 56.dp else 96.dp)
                }

                // Bottom Interaction Area: Easy Reach Actions & Navigation
                if (bottomBar != null) {
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        tonalElevation = 8.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(
                                    horizontal = OneUiTokens.ScreenHorizontalPadding,
                                    vertical = 10.dp
                                )
                        ) {
                            bottomBar()
                        }
                    }
                }
            }

            // Optional Floating Action Button positioned in bottom interaction area
            if (floatingActionButton != null) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(
                            end = OneUiTokens.ScreenHorizontalPadding,
                            bottom = if (bottomBar != null) 80.dp else 24.dp
                        )
                ) {
                    floatingActionButton()
                }
            }
        }
    }
}
