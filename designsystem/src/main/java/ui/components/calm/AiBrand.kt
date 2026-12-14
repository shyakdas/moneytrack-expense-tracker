// Copyright (c) 2026 shyakdas

package ui.components.calm

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ui.theme.AppColors
import ui.theme.AppTheme

/**
 * The AI look: one diagonal blue-to-violet gradient and a sparkle, used only on features that
 * read receipts, understand speech or work things out for the user. It reuses the primary
 * gradient stops, so it follows the light and dark themes with no new colors.
 */
val AppColors.aiGradient: Brush
    get() = Brush.linearGradient(listOf(primaryGradientStart, primaryGradientEnd))

/** Small gradient pill with a sparkle and a short [label], like "AI". */
@Composable
fun AiBadge(
    label: String,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
) {
    val colors = AppTheme.colors
    val description = contentDescription ?: label
    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(colors.aiGradient)
            .padding(start = 6.dp, end = 8.dp, top = 2.dp, bottom = 2.dp)
            .clearAndSetSemantics { this.contentDescription = description },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        Icon(
            imageVector = Icons.Rounded.AutoAwesome,
            contentDescription = null,
            tint = colors.onPrimaryGradient,
            modifier = Modifier.size(12.dp),
        )
        Text(
            text = label,
            style = AppTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.4.sp),
            color = colors.onPrimaryGradient,
        )
    }
}

/** One quiet line with a sparkle in front, like "Powered by on-device AI". */
@Composable
fun AiCaption(text: String, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Icon(
            imageVector = Icons.Rounded.AutoAwesome,
            contentDescription = null,
            tint = AppTheme.colors.primary,
            modifier = Modifier.size(14.dp),
        )
        Text(
            text = text,
            style = AppTheme.typography.labelMedium,
            color = AppTheme.colors.onSurfaceVariant,
        )
    }
}

/** Rounded square in the AI gradient that holds an icon, the AI version of [IconTile]. */
@Composable
fun AiIconTile(
    icon: ImageVector,
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
    iconSize: Dp = 20.dp,
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(size * 0.3f))
            .background(AppTheme.colors.aiGradient),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = AppTheme.colors.onPrimaryGradient,
            modifier = Modifier.size(iconSize),
        )
    }
}
