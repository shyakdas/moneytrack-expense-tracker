// Copyright (c) 2026 shyakdas

@file:Suppress("MagicNumber", "LongMethod")

package com.moneytrack.transaction.presentation

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.TrendingDown
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.moneytrack.R
import java.text.NumberFormat
import kotlin.math.abs
import kotlin.math.roundToInt
import ui.components.calm.AnimatedNumberText
import ui.components.calm.CalmCard
import ui.components.calm.categoryAccentColor
import ui.components.calm.formatLike
import ui.motion.isMotionReduced
import ui.motion.tactileClickable
import ui.theme.AppTheme
import ui.theme.MotionTokens

private const val RIBBON_GROW_MS = 900
private const val RIBBON_STAGGER_MS = 90

/**
 * The top of the Activity screen: what was spent this month counting up in the brand gradient, how it compares
 * with last month, and a ribbon that splits the month by category. Tapping a slice in the legend filters the list.
 */
@Composable
internal fun MonthPulseCard(
    summary: TransactionSummaryUiState,
    monthLabel: String,
    selectedCategory: String,
    onCategorySelected: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = AppTheme.colors
    CalmCard(
        modifier = modifier,
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(
            text = stringResource(R.string.transaction_pulse_title, monthLabel),
            style = AppTheme.typography.labelLarge,
            color = colors.onSurfaceVariant,
            modifier = Modifier.semantics { heading() },
        )
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            AnimatedNumberText(
                value = summary.totalSpent,
                text = summary.totalSpentText,
                format = remember(summary.totalSpentText) { formatLike(summary.totalSpentText) },
                style = AppTheme.typography.headlineLarge.copy(brush = colors.primaryGradient),
                color = Color.Unspecified,
            )
            summary.changeFromPreviousMonthPercent?.let { change -> ChangePill(change) }
        }
        Text(
            text = if (summary.isEmpty) {
                stringResource(R.string.transaction_pulse_empty)
            } else {
                pluralStringResource(
                    R.plurals.transaction_pulse_detail,
                    summary.expenseCount,
                    summary.expenseCount,
                    summary.dailyAverageText,
                )
            },
            style = AppTheme.typography.bodySmall,
            color = colors.onSurfaceVariant,
        )
        if (summary.categoryShares.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            SpendRibbon(shares = summary.categoryShares)
            Spacer(modifier = Modifier.height(4.dp))
            RibbonLegend(
                shares = summary.categoryShares,
                selectedCategory = selectedCategory,
                onCategorySelected = onCategorySelected,
            )
        }
    }
}

@Composable
private fun ChangePill(change: Int) {
    val colors = AppTheme.colors
    // Spending less than last month is good news, so it gets the calm green.
    val isLess = change <= 0
    val tint = if (isLess) colors.success else colors.warning
    val description = if (isLess) {
        stringResource(R.string.transaction_pulse_less, abs(change))
    } else {
        stringResource(R.string.transaction_pulse_more, change)
    }
    Row(
        modifier = Modifier
            .background(tint.copy(alpha = 0.14f), CircleShape)
            .padding(horizontal = 8.dp, vertical = 4.dp)
            .clearAndSetSemantics { contentDescription = description },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Icon(
            imageVector = if (isLess) {
                Icons.AutoMirrored.Rounded.TrendingDown
            } else {
                Icons.AutoMirrored.Rounded.TrendingUp
            },
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(14.dp),
        )
        Text(text = "${abs(change)}%", style = AppTheme.typography.labelMedium, color = tint)
    }
}

/** One rounded bar split into category slices. Each slice grows in from the left, one after another. */
@Composable
private fun SpendRibbon(shares: List<CategoryShareUiState>) {
    val reduced = isMotionReduced()
    val otherLabel = stringResource(R.string.transaction_pulse_other)
    val description = shares.joinToString(separator = ", ") { share ->
        val name = if (share.isOther) otherLabel else share.category
        "$name ${(share.fraction * 100).roundToInt()}%"
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(14.dp)
            .clip(CircleShape)
            .background(AppTheme.colors.outline.copy(alpha = 0.4f))
            .clearAndSetSemantics {
                contentDescription = description
            },
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        shares.forEachIndexed { index, share ->
            val grow = remember(share.category, share.isOther) { Animatable(if (reduced) 1f else 0f) }
            LaunchedEffect(share.category, share.fraction, reduced) {
                if (reduced) {
                    grow.snapTo(1f)
                } else {
                    grow.snapTo(0f)
                    grow.animateTo(
                        targetValue = 1f,
                        animationSpec = tween(
                            durationMillis = RIBBON_GROW_MS,
                            delayMillis = index * RIBBON_STAGGER_MS,
                            easing = MotionTokens.EmphasizedEasing,
                        ),
                    )
                }
            }
            Box(
                modifier = Modifier
                    .weight(share.fraction.coerceAtLeast(0.01f))
                    .fillMaxHeight()
                    .graphicsLayer {
                        transformOrigin = TransformOrigin(0f, 0.5f)
                        scaleX = grow.value
                    }
                    .background(sliceColor(share)),
            )
        }
    }
}

@Composable
private fun RibbonLegend(
    shares: List<CategoryShareUiState>,
    selectedCategory: String,
    onCategorySelected: (String) -> Unit,
) {
    val otherLabel = stringResource(R.string.transaction_pulse_other)
    // A locale-aware percent ("40%", "40 %", "%40") that screen readers say as "40 percent" in every language.
    val percentFormat = NumberFormat.getPercentInstance(LocalConfiguration.current.locales[0])
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        shares.forEach { share ->
            val name = if (share.isOther) otherLabel else share.category
            val selected = !share.isOther && share.category.equals(selectedCategory, ignoreCase = true)
            val percent = percentFormat.format(share.fraction.toDouble())
            val description = stringResource(R.string.a11y_category_share, name, percent, share.amountText)
            val border = if (selected) AppTheme.colors.primary else AppTheme.colors.outline
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .border(1.dp, border, RoundedCornerShape(12.dp))
                    .then(
                        if (share.isOther) {
                            Modifier
                        } else {
                            Modifier.tactileClickable(
                                pressedScale = 0.95f,
                                shape = RoundedCornerShape(12.dp),
                                onClickLabel = stringResource(R.string.a11y_filter_by, name),
                                onClick = {
                                    onCategorySelected(if (selected) ALL_CATEGORIES_FILTER else share.category)
                                },
                            )
                        },
                    )
                    .padding(horizontal = 10.dp, vertical = 6.dp)
                    .clearAndSetSemantics { contentDescription = description },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .background(sliceColor(share), CircleShape),
                )
                Column {
                    Text(
                        text = name,
                        style = AppTheme.typography.labelMedium,
                        color = AppTheme.colors.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.widthIn(max = LegendNameMaxWidth),
                    )
                    Text(
                        text = "$percent% · ${share.amountText}",
                        style = AppTheme.typography.bodySmall,
                        color = AppTheme.colors.onSurfaceVariant,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

private val LegendNameMaxWidth = 120.dp

@Composable
private fun sliceColor(share: CategoryShareUiState): Color =
    if (share.isOther) AppTheme.colors.onSurfaceVariant.copy(alpha = 0.45f) else categoryAccentColor(share.category)

/** A day heading in the list, with what was spent that day on the right. */
@Composable
internal fun DaySectionHeader(
    section: TransactionSectionUiState,
    modifier: Modifier = Modifier,
) {
    val title = when (section.relativeDay) {
        RelativeDay.TODAY -> stringResource(R.string.transaction_today)
        RelativeDay.YESTERDAY -> stringResource(R.string.transaction_yesterday)
        RelativeDay.OTHER -> section.title
    }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 4.dp, end = 4.dp, top = 4.dp)
            .semantics(mergeDescendants = true) { heading() },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title.uppercase(),
            style = AppTheme.typography.labelMedium,
            color = AppTheme.colors.onSurfaceVariant,
            modifier = Modifier.weight(1f),
        )
        section.totalText?.let { total ->
            Text(
                text = stringResource(R.string.transaction_day_total, total),
                style = AppTheme.typography.labelMedium,
                color = AppTheme.colors.onSurfaceVariant,
            )
        }
    }
}
