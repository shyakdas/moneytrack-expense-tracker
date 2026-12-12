// Copyright (c) 2026 shyakdas

package ui.components.calm

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ui.motion.HapticKind
import ui.motion.isMotionReduced
import ui.motion.rememberHaptics
import ui.motion.tactileClickable
import ui.theme.AppTheme
import ui.theme.Dimens
import ui.theme.MotionTokens

/** Tones for [IconTile]. Color is only used where it carries meaning. */
/** [Auto] colours the tile from its label, so every category or setting gets its own hue. */
enum class TileTone { Primary, Neutral, Expense, Income, Auto }

private val CardShape = RoundedCornerShape(16.dp)

/** Flat rounded surface that groups related rows. No border, no shadow. */
@Composable
fun CalmCard(
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    verticalArrangement: Arrangement.Vertical = Arrangement.Top,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(CardShape)
            .background(AppTheme.colors.surface)
            .padding(contentPadding),
        verticalArrangement = verticalArrangement,
        content = content,
    )
}

@Composable
fun CalmDivider(modifier: Modifier = Modifier, inset: Dp = 0.dp) {
    HorizontalDivider(
        modifier = modifier.padding(start = inset),
        thickness = 1.dp,
        color = AppTheme.colors.outline,
    )
}

/** Small uppercase label that introduces a group of cards. */
@Composable
fun SectionLabel(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text.uppercase(),
        style = AppTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp),
        color = AppTheme.colors.onSurfaceVariant,
        modifier = modifier
            .padding(start = 4.dp, top = 4.dp)
            .semantics {
                // Read the label in its own case so screen readers don't spell it out letter by letter.
                contentDescription = text
                heading()
            },
    )
}

/** A heading with an optional text action on the right, like "Recent · See all". */
@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: () -> Unit = {},
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = title,
            style = AppTheme.typography.titleMedium,
            color = AppTheme.colors.onSurface,
            modifier = Modifier.semantics { heading() },
        )
        if (actionLabel != null) {
            Text(
                text = actionLabel,
                style = AppTheme.typography.labelLarge,
                color = AppTheme.colors.primary,
                modifier = Modifier
                    .tactileClickable(shape = RoundedCornerShape(8.dp), onClick = onAction)
                    .padding(horizontal = 8.dp, vertical = 4.dp),
            )
        }
    }
}

/** Soft rounded square that holds a 20dp icon. */
@Composable
fun IconTile(
    icon: ImageVector,
    modifier: Modifier = Modifier,
    tone: TileTone = TileTone.Neutral,
    size: Dp = 40.dp,
    iconSize: Dp = 20.dp,
    key: String? = null,
) {
    val (bg, fg) = toneColors(tone, key)
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(size * 0.3f))
            .background(bg),
        contentAlignment = Alignment.Center,
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = fg, modifier = Modifier.size(iconSize))
    }
}

/** Large circle with an icon, used as the hero on onboarding, PIN and empty states. */
@Composable
fun HeroIcon(
    icon: ImageVector,
    modifier: Modifier = Modifier,
    tone: TileTone = TileTone.Primary,
    size: Dp = 96.dp,
) {
    val (bg, fg) = toneColors(tone)
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(bg),
        contentAlignment = Alignment.Center,
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = fg, modifier = Modifier.size(size * 0.45f))
    }
}

@Composable
private fun toneColors(tone: TileTone, key: String? = null): Pair<Color, Color> {
    val c = AppTheme.colors
    return when (tone) {
        TileTone.Auto -> if (key.isNullOrBlank()) c.primaryContainer to c.primary else accentColors(accentFor(key))
        TileTone.Primary -> c.primaryContainer to c.primary
        TileTone.Neutral -> c.surfaceVariant to c.onSurface
        TileTone.Expense -> c.errorContainer to c.error
        TileTone.Income -> c.successContainer to c.success
    }
}

/**
 * Tappable row: optional icon tile, title, optional subtitle, optional trailing value or slot, chevron.
 * Used in Profile, Settings and Add expense.
 */
@Composable
fun CalmListRow(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    icon: ImageVector? = null,
    tone: TileTone = TileTone.Auto,
    value: String? = null,
    titleColor: Color = AppTheme.colors.onSurface,
    showChevron: Boolean = true,
    enabled: Boolean = true,
    onClick: (() -> Unit)? = null,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable RowScope.() -> Unit)? = null,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (onClick != null) {
                    Modifier.tactileClickable(enabled = enabled, pressedScale = 0.985f, onClick = onClick)
                } else {
                    Modifier
                },
            )
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (leading != null) {
            leading()
        } else if (icon != null) {
            IconTile(icon = icon, tone = tone, key = title)
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = title,
                style = AppTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                color = titleColor,
            )
            if (subtitle != null) {
                Text(text = subtitle, style = AppTheme.typography.bodyMedium, color = AppTheme.colors.onSurfaceVariant)
            }
        }
        if (value != null) {
            Text(
                text = value,
                style = AppTheme.typography.bodyMedium,
                color = AppTheme.colors.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        trailing?.invoke(this)
        if (showChevron && onClick != null && trailing == null) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = AppTheme.colors.onSurfaceVariant,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

/** Single-choice row with an animated radio check. */
@Composable
fun CalmOptionRow(
    title: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .tactileClickable(haptic = HapticKind.Select, pressedScale = 0.985f, role = Role.RadioButton, onClick = onClick)
            .semantics(mergeDescendants = true) { this.selected = selected }
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = title,
                style = AppTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                color = AppTheme.colors.onSurface,
            )
            if (subtitle != null) {
                Text(text = subtitle, style = AppTheme.typography.bodyMedium, color = AppTheme.colors.onSurfaceVariant)
            }
        }
        RadioCheck(selected = selected)
    }
}

@Composable
fun RadioCheck(selected: Boolean, modifier: Modifier = Modifier) {
    val ring by animateColorAsState(
        targetValue = if (selected) AppTheme.colors.primary else AppTheme.colors.outline,
        animationSpec = MotionTokens.standardTween(),
        label = "RadioRing",
    )
    Box(
        modifier = modifier
            .size(22.dp)
            .clip(CircleShape)
            .border(2.dp, ring, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        AnimatedVisibility(
            visible = selected,
            enter = scaleIn(MotionTokens.pressSpring()) + fadeIn(),
            exit = scaleOut(tween(MotionTokens.DurationShort)) + fadeOut(),
        ) {
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .background(AppTheme.colors.primary, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    tint = AppTheme.colors.onPrimary,
                    modifier = Modifier.size(14.dp),
                )
            }
        }
    }
}

/** Pill chip. Selected chips fill with the accent color. */
@Composable
fun CalmChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
) {
    val bg by animateColorAsState(
        targetValue = if (selected) AppTheme.colors.primary else AppTheme.colors.surface,
        animationSpec = MotionTokens.standardTween(),
        label = "ChipBg",
    )
    val fg by animateColorAsState(
        targetValue = if (selected) AppTheme.colors.onPrimary else AppTheme.colors.onSurface,
        animationSpec = MotionTokens.standardTween(),
        label = "ChipFg",
    )
    val border by animateColorAsState(
        targetValue = if (selected) Color.Transparent else AppTheme.colors.outline,
        animationSpec = MotionTokens.standardTween(),
        label = "ChipBorder",
    )
    Row(
        modifier = modifier
            .tactileClickable(haptic = HapticKind.Select, pressedScale = 0.94f, role = Role.Tab, shape = CircleShape, onClick = onClick)
            .semantics { this.selected = selected }
            .background(bg)
            .border(1.dp, border, CircleShape)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
    ) {
        if (leadingIcon != null) {
            Icon(imageVector = leadingIcon, contentDescription = null, tint = fg, modifier = Modifier.size(16.dp))
        }
        Text(text = label, style = AppTheme.typography.labelLarge, color = fg)
    }
}

/** Outlined pill with a down arrow, used to pick the month. */
@Composable
fun SelectorPill(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    expanded: Boolean = false,
) {
    val rotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = MotionTokens.standardTween(),
        label = "PillArrow",
    )
    Row(
        modifier = modifier
            .tactileClickable(pressedScale = 0.95f, shape = CircleShape, onClick = onClick)
            .background(AppTheme.colors.surface)
            .border(1.dp, AppTheme.colors.outline, CircleShape)
            .padding(start = 14.dp, end = 10.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(text = label, style = AppTheme.typography.labelLarge, color = AppTheme.colors.onSurface)
        Icon(
            imageVector = Icons.Rounded.KeyboardArrowDown,
            contentDescription = null,
            tint = AppTheme.colors.onSurfaceVariant,
            modifier = Modifier
                .size(18.dp)
                .rotate(rotation),
        )
    }
}

/**
 * Transparent top bar for secondary screens.
 *
 * Without [collapsing] it is a single 56dp row: back arrow, centered title, actions.
 * With [collapsing] it starts tall with a large left-aligned title over the page; as the
 * content scrolls the large title slides away, the small centered title fades in, and a
 * frosted backdrop with a hairline appears so content reads cleanly underneath.
 */
@Composable
fun CalmTopBar(
    title: String,
    onBack: (() -> Unit)?,
    modifier: Modifier = Modifier,
    backContentDescription: String = "Back",
    collapsing: CollapsingTopBarState? = null,
    actions: (@Composable RowScope.() -> Unit)? = null,
) {
    val colors = AppTheme.colors
    val density = LocalDensity.current
    val expandedExtra = 52.dp
    if (collapsing != null) {
        val distance = with(density) { expandedExtra.toPx() }
        SideEffect { collapsing.setCollapseDistance(distance) }
    }
    val fraction = collapsing?.collapsedFraction ?: 1f
    val extra = if (collapsing == null) 0.dp else with(density) {
        (expandedExtra.toPx() + collapsing.heightOffset).coerceAtLeast(0f).toDp()
    }
    Column(
        modifier = modifier
            .fillMaxWidth()
            .drawBehind {
                if (collapsing != null && fraction > 0f) {
                    drawRect(colors.background.copy(alpha = 0.92f * fraction))
                    drawRect(
                        color = colors.outline.copy(alpha = fraction),
                        topLeft = Offset(0f, size.height - 1.dp.toPx()),
                        size = Size(size.width, 1.dp.toPx()),
                    )
                }
            }
            .statusBarsPadding(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(modifier = Modifier.size(48.dp), contentAlignment = Alignment.Center) {
                if (onBack != null) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .tactileClickable(
                                pressedScale = 0.9f,
                                onClickLabel = backContentDescription,
                                shape = CircleShape,
                                onClick = onBack,
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = backContentDescription,
                            tint = colors.onSurface,
                        )
                    }
                }
            }
            Text(
                text = title,
                style = AppTheme.typography.titleLarge,
                color = colors.onSurface,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .weight(1f)
                    .semantics { heading() }
                    .graphicsLayer { alpha = ((fraction - 0.5f) * 2f).coerceIn(0f, 1f) },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Row(modifier = Modifier.width(48.dp), horizontalArrangement = Arrangement.End) {
                actions?.invoke(this)
            }
        }
        if (collapsing != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(extra)
                    .clipToBounds(),
                contentAlignment = Alignment.BottomStart,
            ) {
                Text(
                    text = title,
                    style = AppTheme.typography.headlineMedium,
                    color = colors.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .padding(start = 20.dp, end = 20.dp, bottom = 8.dp)
                        // The small title above already announces this page, so read it only once.
                        .clearAndSetSemantics { }
                        .graphicsLayer {
                            alpha = (1f - fraction * 1.6f).coerceIn(0f, 1f)
                            translationY = fraction * -12.dp.toPx()
                        },
                )
            }
        }
    }
}

/** Large page title for top-level tabs, with an optional trailing slot (for example the month picker). */
@Composable
fun PageHeader(
    title: String,
    modifier: Modifier = Modifier,
    eyebrow: String? = null,
    horizontalPadding: Dp = 16.dp,
    trailing: (@Composable () -> Unit)? = null,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = horizontalPadding, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column {
            if (eyebrow != null) {
                Text(text = eyebrow, style = AppTheme.typography.bodySmall, color = AppTheme.colors.onSurfaceVariant)
            }
            Text(
                text = title,
                style = AppTheme.typography.headlineSmall,
                color = AppTheme.colors.onSurface,
                modifier = Modifier.semantics { heading() },
            )
        }
        trailing?.invoke()
    }
}

/** Round "Add expense" action, floating above the tab bar. [label] is read out by screen readers. */
@Composable
fun AddExpenseButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    label: String = "Add expense",
) {
    RoundGradientButton(
        icon = Icons.Rounded.Add,
        label = label,
        brush = AppTheme.colors.primaryGradient,
        onClick = onClick,
        modifier = modifier,
    )
}

/** Round mic action that sits beside [AddExpenseButton], in its own gradient so the two read apart. */
@Composable
fun VoiceAddButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    label: String = "Add by voice",
) {
    RoundGradientButton(
        icon = Icons.Rounded.Mic,
        label = label,
        brush = AppTheme.colors.voiceGradient,
        onClick = onClick,
        modifier = modifier,
    )
}

@Composable
private fun RoundGradientButton(
    icon: ImageVector,
    label: String,
    brush: Brush,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(56.dp)
            .shadow(elevation = 8.dp, shape = CircleShape, clip = false)
            .tactileClickable(
                haptic = HapticKind.Confirm,
                pressedScale = 0.92f,
                onClickLabel = label,
                shape = CircleShape,
                onClick = onClick,
            )
            .background(brush)
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = AppTheme.colors.onPrimaryGradient,
            modifier = Modifier.size(26.dp),
        )
    }
}

/** Switch in the app's colors that gives a haptic tick when flipped. */
@Composable
fun CalmSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val haptics = rememberHaptics()
    Switch(
        checked = checked,
        onCheckedChange = {
            haptics.perform(HapticKind.Select)
            onCheckedChange(it)
        },
        modifier = modifier,
        enabled = enabled,
        colors = SwitchDefaults.colors(
            checkedThumbColor = AppTheme.colors.onPrimary,
            checkedTrackColor = AppTheme.colors.primary,
            checkedBorderColor = AppTheme.colors.primary,
            uncheckedThumbColor = AppTheme.colors.surface,
            uncheckedTrackColor = AppTheme.colors.outline,
            uncheckedBorderColor = AppTheme.colors.outline,
        ),
        thumbContent = null,
    )
}

/** Thin rounded progress bar whose fill animates to [progress]. */
@Composable
fun CalmProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    color: Color = AppTheme.colors.primary,
) {
    val target = progress.coerceIn(0f, 1f)
    val animated by animateFloatAsState(
        targetValue = target,
        animationSpec = tween(durationMillis = 700, easing = MotionTokens.EmphasizedEasing),
        label = "Progress",
    )
    val shown = if (isMotionReduced()) target else animated
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(8.dp)
            .clip(CircleShape)
            .background(AppTheme.colors.surfaceVariant),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(shown)
                .height(8.dp)
                .clip(CircleShape)
                .background(color),
        )
    }
}

/** Centered empty state inside a card. */
@Composable
fun EmptyState(
    icon: ImageVector,
    title: String,
    message: String,
    modifier: Modifier = Modifier,
) {
    CalmCard(modifier = modifier, contentPadding = PaddingValues(horizontal = 20.dp, vertical = 32.dp)) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            IconTile(icon = icon, size = 48.dp, iconSize = 22.dp)
            Text(
                text = title,
                style = AppTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                color = AppTheme.colors.onSurface,
            )
            Text(
                text = message,
                style = AppTheme.typography.bodyMedium,
                color = AppTheme.colors.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }
}

/** Default horizontal screen padding used by all redesigned screens. */
val ScreenPadding: Dp = Dimens.spacing16

/** Shared text style shortcut for big money amounts. */
val AmountStyle: TextStyle
    @Composable get() = AppTheme.typography.headlineLarge
