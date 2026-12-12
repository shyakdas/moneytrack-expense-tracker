// Copyright (c) 2026 shyakdas

@file:Suppress("MagicNumber")

package com.moneytrack.common.ui

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import ui.theme.AppTheme

/** How far a tab scrolls before its top bar is fully frosted and shows the page title. */
val TabTopBarCollapseDistance: Dp = 56.dp

private const val GLASS_TOP_ALPHA = 0.86f
private const val GLASS_BOTTOM_ALPHA = 0.62f
private const val HAIRLINE_ALPHA = 0.6f
private const val TITLE_FADE_START = 0.5f

/**
 * The top bar of the Activity and Profile tabs, matching Home's brand bar. It covers the status bar and sits over
 * the page. At the top of the page it's invisible and the page's own large title shows; as the page scrolls
 * ([collapsedFraction] from 0 to 1) a see-through glass tint fades in, so the list stays visible as it slides
 * underneath, and the title shows in bold in the bar.
 */
@Composable
fun TabTopBar(
    title: String,
    collapsedFraction: Float,
    modifier: Modifier = Modifier,
) {
    val colors = AppTheme.colors
    val fraction = collapsedFraction.coerceIn(0f, 1f)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .drawBehind {
                if (fraction > 0f) {
                    drawRect(
                        brush = Brush.verticalGradient(
                            0f to colors.background.copy(alpha = GLASS_TOP_ALPHA * fraction),
                            1f to colors.background.copy(alpha = GLASS_BOTTOM_ALPHA * fraction),
                        ),
                    )
                    drawRect(
                        color = colors.outline.copy(alpha = HAIRLINE_ALPHA * fraction),
                        topLeft = Offset(0f, size.height - 1.dp.toPx()),
                        size = Size(size.width, 1.dp.toPx()),
                    )
                }
            }
            .windowInsetsPadding(WindowInsets.statusBars)
            .height(TabTopBarCollapseDistance)
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        Text(
            text = title,
            style = AppTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = colors.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                // The page's large title is the heading screen readers hear; this one only shows while scrolled.
                .clearAndSetSemantics { }
                .graphicsLayer {
                    alpha = ((fraction - TITLE_FADE_START) / (1f - TITLE_FADE_START)).coerceIn(0f, 1f)
                },
        )
    }
}

/** 0 while the first item is at the top, rising to 1 once the list has scrolled [distancePx]. */
fun LazyListState.topBarCollapsedFraction(distancePx: Float): Float = when {
    firstVisibleItemIndex > 0 -> 1f
    distancePx <= 0f -> 0f
    else -> (firstVisibleItemScrollOffset / distancePx).coerceIn(0f, 1f)
}

/** 0 at the top of the page, rising to 1 once it has scrolled [distancePx]. */
fun ScrollState.topBarCollapsedFraction(distancePx: Float): Float =
    if (distancePx <= 0f) 0f else (value / distancePx).coerceIn(0f, 1f)
