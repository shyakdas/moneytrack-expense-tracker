// Copyright (c) 2026 shyakdas

@file:Suppress("MagicNumber")

package com.moneytrack.profile.presentation

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.moneytrack.R
import ui.motion.HapticKind
import ui.motion.isMotionReduced
import ui.motion.tactileClickable
import ui.theme.AppTheme

/**
 * Initial-letter avatar inside a slowly turning blue-violet ring. The letter swaps with
 * a small pop whenever the name changes, so the name sheet feels live while you type.
 */
@Composable
internal fun ProfileAvatar(name: String, size: Dp = 52.dp) {
    val colors = AppTheme.colors
    val spin = if (isMotionReduced()) {
        0f
    } else {
        val transition = rememberInfiniteTransition(label = "avatarRing")
        val angle by transition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(tween(9000, easing = LinearEasing), RepeatMode.Restart),
            label = "avatarRingAngle",
        )
        angle
    }
    val ring = Brush.sweepGradient(
        listOf(colors.primaryGradientStart, colors.primaryGradientEnd, colors.success, colors.primaryGradientStart),
    )
    Box(modifier = Modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = (size.toPx() * 0.05f).coerceAtLeast(2.dp.toPx())
            rotate(spin) {
                drawCircle(brush = ring, radius = this.size.minDimension / 2f - stroke / 2f, style = Stroke(stroke))
            }
        }
        Box(
            modifier = Modifier
                .size(size * 0.82f)
                .background(colors.primaryContainer, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            AnimatedContent(
                targetState = name.trim().take(1).uppercase().ifEmpty { "?" },
                transitionSpec = { (scaleIn() + fadeIn()) togetherWith (scaleOut() + fadeOut()) },
                label = "avatarInitial",
            ) { initial ->
                Text(
                    text = initial,
                    style = AppTheme.typography.headlineMedium.copy(
                        brush = colors.primaryGradient,
                        fontSize = (size.value * 0.38f).sp,
                    ),
                )
            }
        }
    }
}

/** Small "Edit name" pill under the avatar. */
@Composable
internal fun ProfileEditButton(onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .tactileClickable(haptic = HapticKind.Tap, shape = CircleShape, onClick = onClick)
            .background(AppTheme.colors.surface, CircleShape)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Icon(
            imageVector = Icons.Outlined.Edit,
            contentDescription = null,
            tint = AppTheme.colors.primary,
            modifier = Modifier.size(16.dp),
        )
        Text(
            text = stringResource(id = R.string.profile_edit_content_desc),
            style = AppTheme.typography.labelLarge,
            color = AppTheme.colors.primary,
        )
    }
}
