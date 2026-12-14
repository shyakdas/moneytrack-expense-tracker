// Copyright (c) 2026 shyakdas

@file:Suppress("MagicNumber", "LongMethod", "TooManyFunctions")

package com.moneytrack.onboarding.presentation

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.DirectionsBus
import androidx.compose.material.icons.outlined.LocalCafe
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.moneytrack.R
import com.moneytrack.common.ui.FloatingBadge
import com.moneytrack.common.ui.rememberFloat
import com.moneytrack.common.ui.rememberReveal
import ui.components.calm.AiBadge
import ui.theme.AppTheme

private val CardShape = RoundedCornerShape(20.dp)
private val Coin = Color(0xFFFFD166)

/** Hand-built, animated illustration for each onboarding page, drawn with the app's own components. */
@Composable
internal fun OnboardingIllustration(
    pageIndex: Int,
    isActive: Boolean,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .background(color = AppTheme.colors.primaryContainer, shape = RoundedCornerShape(28.dp)),
        contentAlignment = Alignment.Center,
    ) {
        when (pageIndex) {
            0 -> ClarityIllustration(isActive)
            1 -> TrackIllustration(isActive)
            else -> PlanIllustration(isActive)
        }
    }
}

/** 0 → 1 progress that replays each time the page becomes active. */

/** Gentle up-and-down drift for floating pieces. */

@Composable
private fun Pill(width: Dp, height: Dp = 10.dp, color: Color = AppTheme.colors.outline) {
    Box(
        modifier = Modifier
            .width(width)
            .height(height)
            .background(color, CircleShape),
    )
}


// Page 1: a calm budget card whose bar fills up, with a coin and a check floating around it.
@Composable
private fun BoxScope.ClarityIllustration(isActive: Boolean) {
    val reveal = rememberReveal(isActive)
    val drift = rememberFloat()
    val colors = AppTheme.colors

    Column(
        modifier = Modifier
            .width(232.dp)
            .graphicsLayer {
                alpha = reveal
                translationY = (1f - reveal) * 40f
            }
            .shadow(10.dp, CardShape, clip = false)
            .background(colors.surface, CardShape)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Pill(width = 84.dp, height = 8.dp)
        Pill(width = 150.dp, height = 22.dp, color = colors.onSurface)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .background(colors.surfaceVariant, CircleShape),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(0.68f * rememberReveal(isActive, delayMs = 250, durationMs = 1100))
                    .background(colors.primaryGradient, CircleShape),
            )
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Pill(width = 56.dp, height = 8.dp)
            Pill(width = 64.dp, height = 8.dp)
        }
    }
    Box(
        modifier = Modifier
            .align(Alignment.TopEnd)
            .offset(x = (-36).dp, y = 36.dp)
            .graphicsLayer { translationY = drift }
            .size(48.dp)
            .shadow(6.dp, CircleShape, clip = false)
            .background(Coin, CircleShape),
    )
    FloatingBadge(
        icon = Icons.Rounded.Check,
        background = colors.success,
        tint = Color.White,
        modifier = Modifier
            .align(Alignment.BottomStart)
            .offset(x = 40.dp, y = (-44).dp)
            .graphicsLayer { translationY = -drift },
    )
}

// Page 2: category rows slide in one by one over a small growing bar chart, with an AI badge popping in.
@Composable
private fun BoxScope.TrackIllustration(isActive: Boolean) {
    val colors = AppTheme.colors
    val drift = rememberFloat(periodMs = 2800, distance = 6f)
    val bars = listOf(0.45f, 0.8f, 0.55f, 1f, 0.65f)
    val barReveal = rememberReveal(isActive, durationMs = 1000)

    Row(
        modifier = Modifier
            .align(Alignment.TopCenter)
            .padding(top = 28.dp)
            .height(72.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.Bottom,
    ) {
        bars.forEachIndexed { index, fraction ->
            Box(
                modifier = Modifier
                    .width(18.dp)
                    .fillMaxHeight(fraction * barReveal)
                    .background(
                        if (index == 3) colors.primary else colors.primary.copy(alpha = 0.25f),
                        RoundedCornerShape(6.dp),
                    ),
            )
        }
    }

    Column(
        modifier = Modifier
            .align(Alignment.BottomCenter)
            .padding(bottom = 28.dp)
            .graphicsLayer { translationY = drift },
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        listOf(
            Icons.Outlined.LocalCafe to 0.6f,
            Icons.Outlined.ShoppingBag to 0.85f,
            Icons.Outlined.DirectionsBus to 0.45f,
        ).forEachIndexed { index, (icon, width) ->
            val reveal = rememberReveal(isActive, delayMs = 200L + index * 140L, durationMs = 600)
            Row(
                modifier = Modifier
                    .width(248.dp)
                    .graphicsLayer {
                        alpha = reveal
                        translationX = (1f - reveal) * 80f
                    }
                    .shadow(4.dp, RoundedCornerShape(16.dp), clip = false)
                    .background(colors.surface, RoundedCornerShape(16.dp))
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .background(colors.surfaceVariant, RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = colors.onSurface,
                        modifier = Modifier.size(18.dp),
                    )
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Pill(width = 110.dp * width, height = 8.dp, color = colors.onSurface.copy(alpha = 0.7f))
                    Pill(width = 60.dp, height = 6.dp)
                }
                Pill(width = 36.dp, height = 8.dp, color = colors.onSurface.copy(alpha = 0.7f))
            }
        }
    }
    val badgeReveal = rememberReveal(isActive, delayMs = 700L, durationMs = 500)
    AiBadge(
        label = stringResource(id = R.string.ai_badge),
        contentDescription = stringResource(id = R.string.ai_badge_desc),
        modifier = Modifier
            .align(Alignment.TopEnd)
            .offset(x = (-32).dp, y = 20.dp)
            .graphicsLayer {
                alpha = badgeReveal
                scaleX = 0.8f + badgeReveal * 0.2f
                scaleY = 0.8f + badgeReveal * 0.2f
                translationY = -drift
            },
    )
}

// Page 3: a budget ring fills around a wallet, with a reminder bell and a coin drifting nearby.
@Composable
private fun BoxScope.PlanIllustration(isActive: Boolean) {
    val colors = AppTheme.colors
    val ring = rememberReveal(isActive, durationMs = 1400)
    val drift = rememberFloat(periodMs = 2600)
    val brush = colors.primaryGradient
    val track = colors.surface

    Box(modifier = Modifier.size(196.dp), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = 18.dp.toPx()
            val inset = stroke / 2
            val arcSize = Size(size.width - stroke, size.height - stroke)
            drawArc(
                color = track,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = stroke),
            )
            drawArc(
                brush = brush,
                startAngle = -90f,
                sweepAngle = 270f * ring,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round),
            )
        }
        Box(
            modifier = Modifier
                .size(104.dp)
                .shadow(8.dp, CircleShape, clip = false)
                .background(colors.surface, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Outlined.AccountBalanceWallet,
                contentDescription = null,
                tint = colors.primary,
                modifier = Modifier
                    .size(44.dp)
                    .graphicsLayer {
                        val scale = 0.8f + 0.2f * ring
                        scaleX = scale
                        scaleY = scale
                    },
            )
        }
    }
    FloatingBadge(
        icon = Icons.Outlined.NotificationsNone,
        background = colors.surface,
        tint = colors.primary,
        modifier = Modifier
            .align(Alignment.TopStart)
            .offset(x = 36.dp, y = 40.dp)
            .graphicsLayer { translationY = drift },
    )
    Box(
        modifier = Modifier
            .align(Alignment.BottomEnd)
            .offset(x = (-40).dp, y = (-40).dp)
            .graphicsLayer { translationY = -drift }
            .size(40.dp)
            .shadow(6.dp, CircleShape, clip = false)
            .background(Coin, CircleShape),
    )
}
