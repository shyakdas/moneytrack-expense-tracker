// Copyright (c) 2026 shyakdas

package ui.components.navigation.bottomNav

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ui.motion.HapticKind
import ui.motion.isMotionReduced
import ui.motion.tactileClickable
import ui.theme.AppTheme
import ui.theme.MotionTokens

/**
 * One tab of [PrimaryBottomNavigation]. The selected tab sits on the gradient pill, so its icon and label turn
 * white and the icon pops with the same springy bounce as Picmorrow's dock; the others stay quiet.
 */
@Composable
internal fun BottomBarItem(
    item: BottomNavItem,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = AppTheme.colors
    val reduced = isMotionReduced()
    val color by animateColorAsState(
        targetValue = if (isSelected) colors.onPrimaryGradient else colors.onSurfaceVariant,
        animationSpec = MotionTokens.standardTween(),
        label = "BottomNavColor",
    )
    val iconScale by animateFloatAsState(
        targetValue = if (isSelected && !reduced) SELECTED_ICON_SCALE else 1f,
        animationSpec = spring(dampingRatio = PILL_DAMPING, stiffness = Spring.StiffnessMediumLow),
        label = "BottomNavIconScale",
    )

    Column(
        modifier = modifier
            .fillMaxHeight()
            .tactileClickable(
                haptic = HapticKind.Select,
                pressedScale = 0.9f,
                role = Role.Tab,
                shape = CircleShape,
                onClick = onClick,
            )
            .semantics { selected = isSelected }
            .testTag("NavItem_${item.route}"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterVertically),
    ) {
        Icon(
            imageVector = ImageVector.vectorResource(id = item.icon),
            contentDescription = item.label,
            tint = color,
            modifier = Modifier
                .size(22.dp)
                .graphicsLayer {
                    scaleX = iconScale
                    scaleY = iconScale
                },
        )
        Text(
            text = item.label,
            style = AppTheme.typography.labelMedium.copy(
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            ),
            color = color,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
        )
    }
}

private const val SELECTED_ICON_SCALE = 1.12f
