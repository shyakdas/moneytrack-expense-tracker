// Copyright (c) 2026 shyakdas

@file:Suppress("MagicNumber", "LongMethod", "LongParameterList", "CyclomaticComplexMethod")

package com.moneytrack.home.presentation

import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin
import ui.components.calm.formatLike
import ui.motion.isMotionReduced
import ui.theme.AppTheme
import ui.theme.MotionTokens
import com.moneytrack.R as AppR

private enum class Pace { OnTrack, Fast, Over, None }

private data class HeaderInsight(@StringRes val text: Int, val amount: Double?, val amountText: String?)

/**
 * Home header.
 *
 * Left: a "pace ring" around today's date. The arc is how much of the budget is spent,
 * the small dot is how far through the month we are, so one glance tells you whether
 * spending is ahead of the calendar. The arc sweeps in and the dot gently breathes.
 * Right of it: weekday plus a pace pill (On track, Spending fast, Over budget), and one
 * useful line whose amount counts up in the brand gradient.
 */
@Composable
internal fun HomeHeader(
    uiState: HomeUiState,
    today: Calendar,
    trailing: @Composable () -> Unit,
) {
    val colors = AppTheme.colors
    val weekday = remember(today) { SimpleDateFormat("EEEE", Locale.getDefault()).format(today.time) }
    val monthShort = remember(today) { SimpleDateFormat("MMM", Locale.getDefault()).format(today.time) }
    val format = remember(uiState.accountBalanceText) { formatLike(uiState.accountBalanceText) }
    val isCurrentMonth = uiState.selectedMonth.year == today.get(Calendar.YEAR) &&
        uiState.selectedMonth.monthIndex == today.get(Calendar.MONTH)
    val budget = uiState.budgetAmount ?: 0.0
    val hasBudget = uiState.hasBudget && budget > 0
    val left = budget - uiState.expensesAmount
    val day = today.get(Calendar.DAY_OF_MONTH)
    val daysInMonth = today.getActualMaximum(Calendar.DAY_OF_MONTH)
    val timeFraction = day / daysInMonth.toFloat()
    val spentFraction = if (hasBudget) (uiState.expensesAmount / budget).toFloat() else 0f
    val pace = when {
        !isCurrentMonth || !hasBudget -> Pace.None
        left < 0 -> Pace.Over
        spentFraction > timeFraction + 0.05f -> Pace.Fast
        else -> Pace.OnTrack
    }
    val insight = when {
        !isCurrentMonth -> HeaderInsight(AppR.string.home_header_past, uiState.expensesAmount, uiState.expensesText)
        pace == Pace.Over -> HeaderInsight(AppR.string.home_header_over, -left, format(-left))
        hasBudget -> {
            val perDay = left / (daysInMonth - day + 1)
            HeaderInsight(AppR.string.home_header_per_day, perDay, format(perDay))
        }
        uiState.expensesAmount > 0 ->
            HeaderInsight(AppR.string.home_header_spent, uiState.expensesAmount, uiState.expensesText)
        else -> HeaderInsight(AppR.string.home_header_fresh, null, null)
    }
    val paceColor = when (pace) {
        Pace.OnTrack -> colors.success
        Pace.Fast -> colors.warning
        Pace.Over -> colors.error
        Pace.None -> colors.primary
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        PaceRing(
            spentFraction = if (hasBudget && isCurrentMonth) spentFraction else 0f,
            timeFraction = timeFraction,
            day = day,
            monthShort = monthShort,
            arcColor = paceColor,
            showArc = hasBudget && isCurrentMonth,
        )
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(text = weekday, style = AppTheme.typography.labelLarge, color = colors.onSurfaceVariant)
                if (pace != Pace.None) PacePill(pace = pace, color = paceColor)
            }
            InsightLine(insight = insight)
        }
        trailing()
    }
}

@Composable
private fun InsightLine(insight: HeaderInsight) {
    val colors = AppTheme.colors
    val token = "\u0000"
    val template = if (insight.amountText != null) {
        stringResource(insight.text, token)
    } else {
        stringResource(insight.text)
    }
    val reduced = isMotionReduced()
    val counter = remember { Animatable(0f) }
    LaunchedEffect(insight.amount, reduced) {
        val target = insight.amount?.toFloat() ?: 0f
        if (reduced) {
            counter.snapTo(target)
        } else {
            counter.animateTo(target, tween(900, easing = MotionTokens.EmphasizedEasing))
        }
    }
    val sample = insight.amountText.orEmpty()
    val format = remember(sample) { formatLike(sample) }
    val shownAmount = if (counter.isRunning) format(counter.value.toDouble()) else sample
    val highlight = SpanStyle(brush = colors.primaryGradient, fontWeight = FontWeight.Bold)
    val text = buildAnnotatedString {
        val at = template.indexOf(token)
        if (at < 0) {
            append(template)
        } else {
            append(template.substring(0, at))
            withStyle(highlight) { append(shownAmount) }
            append(template.substring(at + token.length))
        }
    }
    AnimatedContent(
        targetState = insight.text,
        transitionSpec = {
            val enter = slideInVertically(MotionTokens.standardTween()) { it / 2 } +
                fadeIn(MotionTokens.standardTween())
            val exit = slideOutVertically(MotionTokens.standardTween()) { -it / 2 } +
                fadeOut(MotionTokens.standardTween())
            enter togetherWith exit
        },
        label = "HomeHeaderInsight",
    ) { shownRes ->
        // Outgoing lines keep their own wording while the new one slides in.
        val line = if (shownRes == insight.text) text else AnnotatedString(stringResource(shownRes, shownAmount))
        Text(text = line, style = AppTheme.typography.titleMedium, color = colors.onSurface)
    }
}

@Composable
private fun PacePill(pace: Pace, color: Color) {
    val label = when (pace) {
        Pace.OnTrack -> AppR.string.home_pace_on_track
        Pace.Fast -> AppR.string.home_pace_fast
        else -> AppR.string.home_pace_over
    }
    val pulse = rememberBreath()
    Row(
        modifier = Modifier
            .background(color.copy(alpha = 0.14f), CircleShape)
            .padding(horizontal = 8.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .graphicsLayer {
                    scaleX = 0.8f + 0.4f * pulse
                    scaleY = 0.8f + 0.4f * pulse
                    alpha = 0.6f + 0.4f * pulse
                }
                .background(color, CircleShape),
        )
        Text(text = stringResource(label), style = AppTheme.typography.labelMedium, color = color)
    }
}

@Composable
private fun rememberBreath(): Float {
    if (isMotionReduced()) return 1f
    val transition = rememberInfiniteTransition(label = "breath")
    val value by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1400), RepeatMode.Reverse),
        label = "breathValue",
    )
    return value
}

@Composable
private fun PaceRing(
    spentFraction: Float,
    timeFraction: Float,
    day: Int,
    monthShort: String,
    arcColor: Color,
    showArc: Boolean,
) {
    val colors = AppTheme.colors
    val reduced = isMotionReduced()
    val sweep = remember { Animatable(if (reduced) spentFraction else 0f) }
    LaunchedEffect(spentFraction, reduced) {
        if (reduced) {
            sweep.snapTo(spentFraction)
        } else {
            sweep.animateTo(spentFraction, tween(1100, easing = MotionTokens.EmphasizedEasing))
        }
    }
    val breath = rememberBreath()
    val track = colors.outline
    val arcBrush = if (arcColor == colors.primary) {
        Brush.sweepGradient(listOf(colors.primaryGradientStart, colors.primaryGradientEnd, colors.primaryGradientStart))
    } else {
        Brush.sweepGradient(listOf(arcColor.copy(alpha = 0.7f), arcColor, arcColor.copy(alpha = 0.7f)))
    }
    val dotColor = colors.onSurface
    Box(modifier = Modifier.size(64.dp), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = 5.dp.toPx()
            val inset = stroke / 2f + 3.dp.toPx()
            val arcSize = Size(size.width - inset * 2, size.height - inset * 2)
            val topLeft = Offset(inset, inset)
            drawArc(track, 0f, 360f, false, topLeft, arcSize, style = Stroke(stroke))
            if (showArc) {
                rotate(-90f) {
                    drawArc(
                        brush = arcBrush,
                        startAngle = 0f,
                        sweepAngle = 360f * sweep.value.coerceIn(0f, 1f),
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(stroke, cap = StrokeCap.Round),
                    )
                }
            }
            // Today's position in the month.
            val angle = Math.toRadians((360.0 * timeFraction) - 90.0)
            val r = arcSize.width / 2f
            val c = Offset(size.width / 2f, size.height / 2f)
            val dot = Offset(c.x + (r * cos(angle)).toFloat(), c.y + (r * sin(angle)).toFloat())
            // The halo stays small so it never reaches the day and month in the middle.
            drawCircle(dotColor.copy(alpha = 0.18f * breath), radius = stroke * (0.8f + 0.5f * breath), center = dot)
            drawCircle(dotColor, radius = stroke * 0.55f, center = dot)
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = day.toString(),
                style = AppTheme.typography.titleMedium.copy(lineHeight = 18.sp),
                color = colors.onSurface,
            )
            Text(
                text = monthShort.uppercase(Locale.getDefault()),
                style = AppTheme.typography.labelSmall.copy(lineHeight = 12.sp),
                color = colors.onSurfaceVariant,
            )
        }
    }
}
