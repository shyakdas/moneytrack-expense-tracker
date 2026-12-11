// Copyright (c) 2026 shyakdas

@file:Suppress("MagicNumber")

package ui.components.calm

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import ui.motion.HapticKind
import ui.motion.tactileClickable
import ui.theme.AppTheme
import ui.theme.MotionTokens

private val OptionShape = RoundedCornerShape(18.dp)

/**
 * A roomy, single-choice card: coloured icon tile, title, subtitle and a radio check.
 * The selected card gets a blue-violet frame and a soft tint, and pops slightly.
 */
@Composable
fun OptionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tone: TileTone = TileTone.Auto,
) {
    val colors = AppTheme.colors
    val pop by animateFloatAsState(if (selected) 1f else 0f, MotionTokens.pressSpring(), label = "optionPop")
    Row(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = 1f + 0.015f * pop
                scaleY = 1f + 0.015f * pop
            }
            .tactileClickable(
                haptic = HapticKind.Select,
                role = Role.RadioButton,
                shape = OptionShape,
                onClick = onClick,
            )
            .background(if (selected) colors.primaryContainer.copy(alpha = 0.55f) else colors.surface, OptionShape)
            .border(
                width = if (selected) 2.dp else 1.dp,
                brush = if (selected) colors.primaryGradient else SolidColor(colors.surface),
                shape = OptionShape,
            )
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        IconTile(icon = icon, tone = tone, key = title, size = 44.dp, iconSize = 22.dp)
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(text = title, style = AppTheme.typography.bodyLarge, color = colors.onSurface)
            Text(text = subtitle, style = AppTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
        }
        RadioCheck(selected = selected)
    }
}
