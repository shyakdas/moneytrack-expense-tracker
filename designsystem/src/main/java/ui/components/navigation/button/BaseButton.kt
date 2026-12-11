// Copyright (c) 2026 shyakdas

package ui.components.navigation.button

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import ui.motion.HapticKind
import ui.motion.tactileClickable
import ui.theme.AppTheme
import ui.theme.Dimens
import ui.theme.MotionTokens

private const val DISABLED_ALPHA = 0.45f

@Composable
internal fun BaseButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: ButtonVariant,
    size: ButtonSize,
    leadingIcon: ImageVector? = null,
    enabled: Boolean = true
) {
    val isFullWidth = size == ButtonSize.LARGE
    val shape = RoundedCornerShape(Dimens.radius16)
    val colors = AppTheme.colors
    val contentColor by animateColorAsState(
        targetValue = when (variant) {
            ButtonVariant.PRIMARY -> colors.onPrimaryGradient
            ButtonVariant.SECONDARY, ButtonVariant.TERTIARY -> colors.onSurface
            ButtonVariant.GHOST -> colors.primary
            ButtonVariant.DANGER -> colors.error
        },
        animationSpec = MotionTokens.standardTween(),
        label = "ButtonContent",
    )
    val contentAlpha by animateFloatAsState(
        targetValue = if (enabled) 1f else DISABLED_ALPHA,
        animationSpec = MotionTokens.standardTween(),
        label = "ButtonAlpha",
    )

    val background: Modifier = when (variant) {
        ButtonVariant.PRIMARY -> Modifier.background(colors.primaryGradient, shape)
        ButtonVariant.SECONDARY, ButtonVariant.TERTIARY ->
            Modifier
                .background(colors.surface, shape)
                .border(Dimens.borderNormal, colors.outline, shape)
        ButtonVariant.GHOST -> Modifier
        ButtonVariant.DANGER -> Modifier.background(colors.errorContainer, shape)
    }

    Box(
        modifier = modifier
            .then(if (isFullWidth) Modifier.fillMaxWidth() else Modifier.wrapContentWidth())
            .height(size.height)
            .tactileClickable(
                enabled = enabled,
                haptic = if (variant == ButtonVariant.PRIMARY) HapticKind.Confirm else HapticKind.Tap,
                shape = shape,
                onClick = onClick,
            )
            .alpha(contentAlpha)
            .then(background),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = size.horizontalPadding),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    modifier = Modifier.size(size.iconSize),
                    tint = contentColor
                )
                Spacer(modifier = Modifier.width(Dimens.spacing8))
            }
            Text(
                text = text,
                style = AppTheme.typography.titleSmall,
                color = contentColor
            )
        }
    }
}

/** Kept for callers that need the resolved flat color of a variant. */
@Composable
internal fun buttonContainerColor(variant: ButtonVariant): Color = when (variant) {
    ButtonVariant.PRIMARY -> AppTheme.colors.primary
    ButtonVariant.SECONDARY, ButtonVariant.TERTIARY -> AppTheme.colors.surface
    ButtonVariant.GHOST -> Color.Transparent
    ButtonVariant.DANGER -> AppTheme.colors.errorContainer
}
