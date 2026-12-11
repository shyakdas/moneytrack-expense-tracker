// Copyright (c) 2026 shyakdas

package ui.components.calm

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Backspace
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import ui.motion.HapticKind
import ui.motion.rememberHaptics
import ui.motion.tactileClickable
import ui.theme.AppTheme

private const val DEFAULT_PIN_LENGTH = 4
private const val SHAKE_DISTANCE_PX = 18f
private const val SHAKE_STEP_MS = 50
private val KeySize = 72.dp
private val DotSize = 14.dp

/**
 * Row of PIN dots. Each dot pops in when filled; the whole row shakes with a
 * reject haptic whenever [errorKey] changes to a non-zero value.
 */
@Composable
fun PinDots(
    filledCount: Int,
    modifier: Modifier = Modifier,
    length: Int = DEFAULT_PIN_LENGTH,
    isError: Boolean = false,
    errorKey: Int = 0,
) {
    val haptics = rememberHaptics()
    val shake = remember { Animatable(0f) }
    LaunchedEffect(errorKey) {
        if (errorKey != 0) {
            haptics.perform(HapticKind.Reject)
            listOf(1f, -1f, 0.6f, -0.6f, 0.3f, 0f).forEach { step ->
                shake.animateTo(step * SHAKE_DISTANCE_PX, tween(SHAKE_STEP_MS))
            }
        }
    }
    Row(
        modifier = modifier.graphicsLayer { translationX = shake.value },
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        repeat(length) { index ->
            val filled = index < filledCount
            val scale by animateFloatAsState(
                targetValue = if (filled) 1f else 0.8f,
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                label = "PinDotScale",
            )
            val fill by animateColorAsState(
                targetValue = when {
                    isError -> AppTheme.colors.error
                    filled -> AppTheme.colors.primary
                    else -> AppTheme.colors.background
                },
                label = "PinDotFill",
            )
            val ring = if (isError) AppTheme.colors.error else if (filled) AppTheme.colors.primary else AppTheme.colors.outline
            Box(
                modifier = Modifier
                    .size(DotSize)
                    .scale(scale)
                    .background(fill, CircleShape)
                    .border(1.5.dp, ring, CircleShape),
            )
        }
    }
}

/** 3×4 numeric keypad with tactile keys. */
@Composable
fun PinPad(
    onDigit: (Int) -> Unit,
    onDelete: () -> Unit,
    onSubmit: () -> Unit,
    deleteDescription: String,
    submitDescription: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        listOf(listOf(1, 2, 3), listOf(4, 5, 6), listOf(7, 8, 9)).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                row.forEach { digit -> DigitKey(digit = digit, enabled = enabled, onClick = { onDigit(digit) }) }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
            IconKey(
                icon = Icons.AutoMirrored.Outlined.Backspace,
                description = deleteDescription,
                enabled = enabled,
                onClick = onDelete,
            )
            DigitKey(digit = 0, enabled = enabled, onClick = { onDigit(0) })
            IconKey(
                icon = Icons.Rounded.Check,
                description = submitDescription,
                enabled = enabled,
                onClick = onSubmit,
                emphasized = true,
            )
        }
    }
}

@Composable
private fun DigitKey(digit: Int, enabled: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(KeySize)
            .tactileClickable(
                enabled = enabled,
                haptic = HapticKind.Tap,
                pressedScale = 0.9f,
                shape = CircleShape,
                onClick = onClick,
            )
            .background(AppTheme.colors.surface, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = digit.toString(),
            style = AppTheme.typography.headlineSmall,
            color = if (enabled) AppTheme.colors.onSurface else AppTheme.colors.onSurfaceVariant,
        )
    }
}

@Composable
private fun IconKey(
    icon: ImageVector,
    description: String,
    enabled: Boolean,
    onClick: () -> Unit,
    emphasized: Boolean = false,
) {
    val colors = AppTheme.colors
    Box(
        modifier = Modifier
            .size(KeySize)
            .tactileClickable(
                enabled = enabled,
                haptic = if (emphasized) HapticKind.Confirm else HapticKind.Tap,
                pressedScale = 0.9f,
                shape = CircleShape,
                onClickLabel = description,
                onClick = onClick,
            )
            .then(
                if (emphasized) Modifier.background(colors.primaryGradient, CircleShape) else Modifier,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = description,
            tint = if (emphasized) colors.onPrimaryGradient else colors.onSurfaceVariant,
        )
    }
}
