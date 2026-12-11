// Copyright (c) 2026 shyakdas

package ui.components.calm

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.TextStyle
import ui.theme.MotionTokens

private const val COUNT_DURATION_MS = 650

/**
 * Text that counts smoothly to [value] whenever it changes, so totals feel alive.
 * [text] is the exact final text (already formatted by the app); [format] renders in-between numbers.
 * Shows the final value straight away in previews and screenshot tests.
 */
@Composable
fun AnimatedNumberText(
    value: Double,
    text: String,
    format: (Double) -> String,
    style: TextStyle,
    color: Color,
    modifier: Modifier = Modifier,
) {
    if (LocalInspectionMode.current) {
        Text(text = text, style = style, color = color, modifier = modifier)
        return
    }
    val animatable = remember { Animatable(value.toFloat()) }
    LaunchedEffect(value) {
        animatable.animateTo(
            targetValue = value.toFloat(),
            animationSpec = tween(COUNT_DURATION_MS, easing = MotionTokens.EmphasizedEasing),
        )
    }
    val shown = if (animatable.isRunning) format(animatable.value.toDouble()) else text
    Text(text = shown, style = style, color = color, modifier = modifier)
}

/**
 * Builds a formatter for in-between values that copies the currency prefix, suffix and decimals of [sample],
 * for example "₹38,800" or "$1,200.50".
 */
fun formatLike(sample: String): (Double) -> String {
    val match = Regex("[0-9][0-9.,]*").find(sample) ?: return { sample }
    val prefix = sample.substring(0, match.range.first)
    val suffix = sample.substring(match.range.last + 1)
    val number = match.value
    val decimals = number.substringAfterLast('.', "").takeIf { number.contains('.') }?.length ?: 0
    val pattern = if (decimals > 0) "#,##0." + "0".repeat(decimals) else "#,##0"
    val format = java.text.DecimalFormat(pattern)
    return { value -> prefix + format.format(kotlin.math.abs(value)) + suffix }
}
