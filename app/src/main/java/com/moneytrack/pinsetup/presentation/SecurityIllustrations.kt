// Copyright (c) 2026 shyakdas

@file:Suppress("MagicNumber", "LongMethod")

package com.moneytrack.pinsetup.presentation

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Fingerprint
import androidx.compose.material.icons.outlined.Pin
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.moneytrack.common.ui.FloatingBadge
import com.moneytrack.common.ui.rememberFloat
import com.moneytrack.common.ui.rememberReveal
import ui.motion.isMotionReduced
import ui.theme.AppTheme

/** Shield outline: flat top with rounded shoulders, tapering to a point. */
private val ShieldShape = GenericShape { size, _ ->
    val w = size.width
    val h = size.height
    moveTo(w * 0.5f, 0f)
    cubicTo(w * 0.72f, h * 0.1f, w * 0.88f, h * 0.12f, w, h * 0.12f)
    lineTo(w, h * 0.48f)
    cubicTo(w, h * 0.76f, w * 0.74f, h * 0.92f, w * 0.5f, h)
    cubicTo(w * 0.26f, h * 0.92f, 0f, h * 0.76f, 0f, h * 0.48f)
    lineTo(0f, h * 0.12f)
    cubicTo(w * 0.12f, h * 0.12f, w * 0.28f, h * 0.1f, w * 0.5f, 0f)
    close()
}

@Composable
private fun rememberPulse(): Float {
    if (isMotionReduced()) return 0.5f
    val transition = rememberInfiniteTransition(label = "pulse")
    val value by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2200), RepeatMode.Restart),
        label = "pulseValue",
    )
    return value
}

/** Gradient shield with a lock, soft pulsing rings, and PIN / fingerprint badges. */
@Composable
internal fun SecureIllustration(modifier: Modifier = Modifier) {
    val colors = AppTheme.colors
    val appear = rememberReveal(isActive = true, durationMs = 700)
    val pulse = rememberPulse()
    val drift = rememberFloat(distance = 6f)
    val ring = colors.primaryGradientStart
    Box(modifier = modifier.size(200.dp), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val base = size.minDimension / 2f
            for (i in 0..1) {
                val t = (pulse + i * 0.5f) % 1f
                drawCircle(
                    color = ring.copy(alpha = 0.22f * (1f - t)),
                    radius = base * (0.55f + 0.45f * t),
                    style = Stroke(width = 2.dp.toPx()),
                )
            }
            drawCircle(color = ring.copy(alpha = 0.08f), radius = base * 0.62f)
        }
        Box(
            modifier = Modifier
                .size(width = 104.dp, height = 120.dp)
                .graphicsLayer {
                    scaleX = 0.85f + 0.15f * appear
                    scaleY = 0.85f + 0.15f * appear
                    alpha = appear
                }
                .shadow(14.dp, ShieldShape, clip = false)
                .background(colors.primaryGradient, ShieldShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Rounded.Lock,
                contentDescription = null,
                tint = colors.onPrimaryGradient,
                modifier = Modifier.size(44.dp).offset(y = (-4).dp),
            )
        }
        FloatingBadge(
            icon = Icons.Outlined.Fingerprint,
            background = colors.surface,
            tint = colors.primary,
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .offset(x = (-8).dp, y = (18f + drift).dp)
                .graphicsLayer { alpha = fadeAfter(appear, 0.4f) },
        )
        FloatingBadge(
            icon = Icons.Outlined.Pin,
            background = colors.surface,
            tint = colors.primary,
            size = 40.dp,
            modifier = Modifier
                .align(Alignment.CenterStart)
                .offset(x = 10.dp, y = (-22f - drift).dp)
                .graphicsLayer { alpha = fadeAfter(appear, 0.6f) },
        )
    }
}

private fun fadeAfter(progress: Float, start: Float): Float =
    ((progress - start) / (1f - start)).coerceIn(0f, 1f)

/** Gradient disc whose check mark draws itself, with a ring burst around it. */
@Composable
internal fun SuccessIllustration(modifier: Modifier = Modifier) {
    val colors = AppTheme.colors
    val disc = rememberReveal(isActive = true, durationMs = 500)
    val check = rememberReveal(isActive = true, delayMs = 350, durationMs = 450)
    val burst = rememberReveal(isActive = true, delayMs = 250, durationMs = 900)
    val ring = colors.primaryGradientEnd
    val onDisc = colors.onPrimaryGradient
    Box(modifier = modifier.size(200.dp), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val base = size.minDimension / 2f
            if (burst in 0.01f..0.99f) {
                drawCircle(
                    color = ring.copy(alpha = 0.35f * (1f - burst)),
                    radius = base * (0.5f + 0.5f * burst),
                    style = Stroke(width = 3.dp.toPx()),
                )
            }
            drawCircle(color = ring.copy(alpha = 0.10f), radius = base * 0.7f * disc)
        }
        Box(
            modifier = Modifier
                .size(112.dp)
                .graphicsLayer {
                    scaleX = disc
                    scaleY = disc
                }
                .shadow(14.dp, CircleShape, clip = false)
                .background(colors.primaryGradient, CircleShape),
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val points = listOf(
                    Offset(w * 0.3f, w * 0.52f),
                    Offset(w * 0.44f, w * 0.65f),
                    Offset(w * 0.7f, w * 0.38f),
                )
                val first = (points[1] - points[0]).getDistance()
                val second = (points[2] - points[1]).getDistance()
                val drawn = (first + second) * check
                val path = Path().apply {
                    moveTo(points[0].x, points[0].y)
                    if (drawn <= first) {
                        val p = points[0] + (points[1] - points[0]) * (drawn / first)
                        lineTo(p.x, p.y)
                    } else {
                        lineTo(points[1].x, points[1].y)
                        val p = points[1] + (points[2] - points[1]) * ((drawn - first) / second)
                        lineTo(p.x, p.y)
                    }
                }
                if (check > 0f) {
                    drawPath(
                        path = path,
                        color = onDisc,
                        style = Stroke(width = w * 0.08f, cap = StrokeCap.Round, join = StrokeJoin.Round),
                    )
                }
            }
        }
    }
}
