// Copyright (c) 2026 shyakdas

@file:Suppress("MagicNumber")

package com.moneytrack.common.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import ui.motion.isMotionReduced
import ui.theme.MotionTokens

// Small building blocks for the hand-drawn, theme-coloured illustrations
// (onboarding, PIN setup) that replaced the Lottie files.

/** 0 to 1 progress that replays each time [isActive] turns true. Starts at 1 when motion is reduced. */
@Composable
internal fun rememberReveal(isActive: Boolean, delayMs: Long = 0L, durationMs: Int = 900): Float {
    val reduced = isMotionReduced()
    val progress = remember { Animatable(if (reduced) 1f else 0f) }
    LaunchedEffect(isActive, reduced) {
        if (reduced) return@LaunchedEffect
        if (isActive) {
            progress.snapTo(0f)
            delay(delayMs)
            progress.animateTo(1f, tween(durationMs, easing = MotionTokens.EmphasizedEasing))
        }
    }
    return progress.value
}

@Composable
internal fun rememberFloat(periodMs: Int = 2400, distance: Float = 10f): Float {
    if (isMotionReduced()) return 0f
    val transition = rememberInfiniteTransition(label = "float")
    val value by transition.animateFloat(
        initialValue = -distance,
        targetValue = distance,
        animationSpec = infiniteRepeatable(tween(periodMs), RepeatMode.Reverse),
        label = "floatValue",
    )
    return value
}

@Composable
internal fun FloatingBadge(
    icon: ImageVector,
    background: Color,
    tint: Color,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
) {
    Box(
        modifier = modifier
            .size(size)
            .shadow(6.dp, CircleShape, clip = false)
            .background(background, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(size * 0.5f))
    }
}
