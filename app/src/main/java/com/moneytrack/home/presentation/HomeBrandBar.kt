// Copyright (c) 2026 shyakdas

@file:Suppress("MagicNumber")

package com.moneytrack.home.presentation

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import com.moneytrack.R
import com.moneytrack.common.ui.AppIconMark
import java.util.Calendar
import ui.theme.AppTheme

/** Height of the brand bar when the page is at the top. Content starts below this. */
internal val HomeBrandBarExpandedHeight: Dp = 72.dp

/** Height of the brand bar once the page has scrolled. */
internal val HomeBrandBarCollapsedHeight: Dp = 56.dp

/** How far the page scrolls before the brand bar has fully collapsed. */
internal val HomeBrandBarCollapseDistance: Dp = 72.dp

/**
 * The brand bar at the top of Home: the MoneyTrack mark, the wordmark in the brand gradient and a short greeting,
 * with the month picker on the right.
 *
 * It sits over the content on a transparent background and also covers the status bar. As the page scrolls
 * ([collapsedFraction] goes from 0 to 1) the logo shrinks, the greeting fades away and a see-through glass tint fades
 * in: the transactions stay visible as they slide underneath, while a darker top edge and a soft fade at the bottom
 * keep the logo and the month picker readable.
 */
@Composable
internal fun HomeBrandBar(
    collapsedFraction: Float,
    @StringRes greeting: Int,
    modifier: Modifier = Modifier,
    trailing: @Composable () -> Unit = {},
) {
    val colors = AppTheme.colors
    val fraction = collapsedFraction.coerceIn(0f, 1f)
    val logoSize = lerp(40.dp, 30.dp, fraction)
    Row(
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
            .height(lerp(HomeBrandBarExpandedHeight, HomeBrandBarCollapsedHeight, fraction))
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        AppIconMark(size = logoSize)
        Column(
            modifier = Modifier
                .weight(1f)
                .semantics(mergeDescendants = true) { heading() },
        ) {
            Text(
                text = stringResource(R.string.app_name),
                style = AppTheme.typography.titleLarge.copy(
                    brush = colors.primaryGradient,
                    fontWeight = FontWeight.Bold,
                ),
                maxLines = 1,
            )
            if (fraction < 1f) {
                Text(
                    text = stringResource(greeting),
                    style = AppTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                    maxLines = 1,
                    modifier = Modifier.graphicsLayer {
                        alpha = (1f - fraction * 1.6f).coerceIn(0f, 1f)
                        translationY = fraction * -6.dp.toPx()
                    },
                )
            }
        }
        trailing()
    }
}

/** How much of the page shows through the glass: the top (under the status bar) is darker so the clock stays clear. */
private const val GLASS_TOP_ALPHA = 0.86f
private const val GLASS_BOTTOM_ALPHA = 0.62f
private const val HAIRLINE_ALPHA = 0.6f

/** Picks a greeting for the hour of [today]. */
@StringRes
internal fun greetingFor(today: Calendar): Int = when (today.get(Calendar.HOUR_OF_DAY)) {
    in 5..11 -> R.string.home_greeting_morning
    in 12..16 -> R.string.home_greeting_afternoon
    in 17..21 -> R.string.home_greeting_evening
    else -> R.string.home_greeting_night
}
