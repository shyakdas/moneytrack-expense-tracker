// Copyright (c) 2026 shyakdas

package ui.components.navigation.bottomNav

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.unit.dp
import ui.motion.HapticKind
import ui.motion.tactileClickable
import ui.theme.AppTheme
import ui.theme.MotionTokens

@Composable
internal fun BottomBarItem(
    item: BottomNavItem,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val color by animateColorAsState(
        targetValue = if (isSelected) AppTheme.colors.primary else AppTheme.colors.onSurfaceVariant,
        animationSpec = MotionTokens.standardTween(),
        label = "BottomNavColor",
    )
    val pillWidth by animateDpAsState(
        targetValue = if (isSelected) 56.dp else 32.dp,
        animationSpec = MotionTokens.pressSpring(),
        label = "BottomNavPillWidth",
    )
    val pillAlpha by animateFloatAsState(
        targetValue = if (isSelected) 1f else 0f,
        animationSpec = MotionTokens.standardTween(),
        label = "BottomNavPillAlpha",
    )
    val iconScale by animateFloatAsState(
        targetValue = if (isSelected) 1.06f else 1f,
        animationSpec = MotionTokens.pressSpring(),
        label = "BottomNavIconScale",
    )

    Column(
        modifier = modifier
            .tactileClickable(
                haptic = HapticKind.Select,
                pressedScale = 0.9f,
                role = Role.Tab,
                shape = RoundedCornerShape(16.dp),
                onClick = onClick,
            )
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .testTag("NavItem_${item.route}"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.height(30.dp).width(56.dp)) {
            Box(
                modifier = Modifier
                    .height(30.dp)
                    .width(pillWidth)
                    .graphicsLayer { alpha = pillAlpha }
                    .background(AppTheme.colors.primaryContainer, CircleShape),
            )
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
        }
        Text(text = item.label, style = AppTheme.typography.labelMedium, color = color)
    }
}
