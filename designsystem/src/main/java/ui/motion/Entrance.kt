// Copyright (c) 2026 shyakdas

package ui.motion

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalInspectionMode
import kotlinx.coroutines.delay
import ui.theme.MotionTokens

private const val ENTRANCE_STAGGER_MS = 40L
private const val ENTRANCE_MAX_STAGGER_INDEX = 8
private const val ENTRANCE_OFFSET_PX = 24f

/**
 * Fades and lifts content into place the first time it appears.
 * Pass an [index] to stagger items in a list so they arrive one after another.
 * Disabled in previews and screenshot tests so snapshots stay stable.
 */
@Composable
fun Modifier.enterUp(index: Int = 0): Modifier {
    if (LocalInspectionMode.current) return this
    val progress = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        delay(ENTRANCE_STAGGER_MS * index.coerceAtMost(ENTRANCE_MAX_STAGGER_INDEX))
        progress.animateTo(1f, tween(MotionTokens.DurationLong, easing = MotionTokens.EmphasizedEasing))
    }
    return graphicsLayer {
        alpha = progress.value
        translationY = (1f - progress.value) * ENTRANCE_OFFSET_PX
    }
}
