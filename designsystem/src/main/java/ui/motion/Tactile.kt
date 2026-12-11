// Copyright (c) 2026 shyakdas

package ui.motion

import android.view.HapticFeedbackConstants
import android.view.View
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.Role
import ui.theme.MotionTokens

/** The kinds of touch feedback the app uses. Keep this list short so haptics stay meaningful. */
enum class HapticKind {
    /** A light tick for taps on buttons, rows, chips and tabs. */
    Tap,

    /** A crisper tick when a choice is selected or a switch flips. */
    Select,

    /** A confirming pulse when something is saved. */
    Confirm,

    /** A double buzz for errors such as a wrong PIN. */
    Reject,
}

@Stable
class Haptics internal constructor(private val view: View) {
    fun perform(kind: HapticKind) {
        val constant = when (kind) {
            HapticKind.Tap -> HapticFeedbackConstants.VIRTUAL_KEY
            HapticKind.Select -> HapticFeedbackConstants.CLOCK_TICK
            HapticKind.Confirm -> if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.R) {
                HapticFeedbackConstants.CONFIRM
            } else {
                HapticFeedbackConstants.LONG_PRESS
            }
            HapticKind.Reject -> if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.R) {
                HapticFeedbackConstants.REJECT
            } else {
                HapticFeedbackConstants.LONG_PRESS
            }
        }
        view.performHapticFeedback(constant)
    }
}

@Composable
fun rememberHaptics(): Haptics {
    val view = LocalView.current
    return remember(view) { Haptics(view) }
}

/**
 * Clickable with the app's touch feel: a soft spring scale on press plus a haptic tick on tap.
 * Use this instead of [clickable] for anything the user taps.
 */
@Composable
fun Modifier.tactileClickable(
    enabled: Boolean = true,
    haptic: HapticKind? = HapticKind.Tap,
    pressedScale: Float = MotionTokens.PressedScale,
    role: Role? = Role.Button,
    onClickLabel: String? = null,
    shape: Shape? = null,
    onClick: () -> Unit,
): Modifier {
    val interactionSource = remember { MutableInteractionSource() }
    val haptics = rememberHaptics()
    return this
        .pressScale(interactionSource = interactionSource, enabled = enabled, pressedScale = pressedScale)
        .then(if (shape != null) Modifier.clip(shape) else Modifier)
        .clickable(
            enabled = enabled,
            interactionSource = interactionSource,
            indication = LocalIndication.current,
            role = role,
            onClickLabel = onClickLabel,
        ) {
            haptic?.let(haptics::perform)
            onClick()
        }
}
