// Copyright (c) 2026 shyakdas
@file:Suppress("TooManyFunctions", "MagicNumber", "LongMethod")

package com.moneytrack.home.presentation

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Repeat
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.moneytrack.common.ui.AppIconMark
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlinx.coroutines.delay
import ui.components.calm.CalmCard
import ui.components.calm.CalmChip
import ui.components.calm.CalmListRow
import ui.components.calm.CalmSwitch
import ui.components.calm.formatLike
import ui.components.navigation.button.ButtonVariant
import ui.components.navigation.button.LargeButton
import ui.components.surface.MoneyTrackBottomSheet
import ui.motion.HapticKind
import ui.motion.isMotionReduced
import ui.motion.rememberHaptics
import ui.theme.AppTheme
import ui.theme.Dimens
import ui.theme.MoneyTrackTheme
import ui.theme.MotionTokens
import com.moneytrack.R as AppR

@Composable
internal fun NotificationPermissionBottomSheet(
    notificationsPerDay: Int,
    onAllowNotifications: () -> Unit,
    onNotNow: () -> Unit,
) {
    MoneyTrackBottomSheet(onDismissRequest = onNotNow) {
        NotificationPermissionContent(
            notificationsPerDay = notificationsPerDay,
            onAllowNotifications = onAllowNotifications,
            onNotNow = onNotNow,
        )
    }
}

/**
 * Permission ask that shows rather than tells: a ringing bell and a preview of the
 * reminder itself sliding in, so people see exactly what they are agreeing to.
 */
@Composable
internal fun NotificationPermissionContent(
    notificationsPerDay: Int,
    onAllowNotifications: () -> Unit,
    onNotNow: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Dimens.spacing24)
            .padding(bottom = Dimens.spacing24),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        ReminderPreview()
        Spacer(modifier = Modifier.height(20.dp))
        Text(
            text = stringResource(id = AppR.string.home_notification_sheet_title),
            style = AppTheme.typography.titleLarge,
            color = AppTheme.colors.onSurface,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = pluralStringResource(
                id = AppR.plurals.home_notification_sheet_desc,
                count = notificationsPerDay,
                notificationsPerDay,
            ),
            style = AppTheme.typography.bodyMedium,
            color = AppTheme.colors.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(24.dp))
        LargeButton(
            text = stringResource(id = AppR.string.home_notification_sheet_enable),
            onClick = onAllowNotifications,
        )
        Spacer(modifier = Modifier.height(4.dp))
        LargeButton(
            text = stringResource(id = AppR.string.home_notification_sheet_not_now),
            onClick = onNotNow,
            variant = ButtonVariant.GHOST,
        )
    }
}

@Composable
private fun ReminderPreview() {
    val colors = AppTheme.colors
    val reduced = isMotionReduced()
    val slide = remember { Animatable(if (reduced) 1f else 0f) }
    LaunchedEffect(reduced) {
        if (!reduced) {
            delay(350)
            slide.animateTo(1f, tween(650, easing = MotionTokens.EmphasizedEasing))
        }
    }
    val ring = if (reduced) {
        0f
    } else {
        val transition = rememberInfiniteTransition(label = "bell")
        val angle by transition.animateFloat(
            initialValue = 0f,
            targetValue = 0f,
            animationSpec = infiniteRepeatable(
                keyframes {
                    durationMillis = 2600
                    0f at 0
                    14f at 90
                    -12f at 180
                    9f at 270
                    -6f at 360
                    0f at 450
                },
                RepeatMode.Restart,
            ),
            label = "bellAngle",
        )
        angle
    }
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .padding(top = 8.dp)
                .size(72.dp)
                .shadow(12.dp, CircleShape, clip = false, spotColor = colors.primary)
                .background(colors.primaryGradient, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Rounded.NotificationsActive,
                contentDescription = null,
                tint = colors.onPrimaryGradient,
                modifier = Modifier
                    .size(34.dp)
                    .graphicsLayer {
                        rotationZ = ring
                        transformOrigin = TransformOrigin(0.5f, 0.1f)
                    },
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer {
                    alpha = slide.value
                    translationY = (1f - slide.value) * -24.dp.toPx()
                }
                .background(colors.surfaceVariant, RoundedCornerShape(18.dp))
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            AppIconMark(size = 36.dp)
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = stringResource(id = AppR.string.app_name),
                        style = AppTheme.typography.labelLarge,
                        color = colors.onSurface,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = stringResource(id = AppR.string.home_notification_preview_time),
                        style = AppTheme.typography.labelMedium,
                        color = colors.onSurfaceVariant,
                    )
                }
                Text(
                    text = stringResource(id = AppR.string.home_notification_preview_text),
                    style = AppTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
internal fun BudgetSetupBottomSheet(
    onDismiss: () -> Unit,
    initialBudgetAmount: Double?,
    selectedMonth: HomeMonthOption,
    formatAmount: (Double) -> String,
    onSaveBudget: (Double, String?) -> Unit,
) {
    var budgetInput by remember(initialBudgetAmount) {
        mutableStateOf(initialBudgetAmount?.toLong()?.toString().orEmpty())
    }
    var repeatMonthly by remember { mutableStateOf(true) }
    val parsedBudget = budgetInput.toDoubleOrNull()
    val canSave = parsedBudget != null && parsedBudget > 0.0
    val sample = formatAmount(0.0)
    val symbol = sample.takeWhile { !it.isDigit() }.trim().ifEmpty { "$" }
    val presets = budgetPresets(symbol)
    val days = selectedMonth.daysInMonth()

    MoneyTrackBottomSheet(onDismissRequest = onDismiss) {
        BudgetSetupBottomSheetContent(
            state = BudgetSetupContentState(
                budgetInput = budgetInput,
                currencySymbol = symbol,
                perDayText = parsedBudget?.takeIf { it > 0 }?.let { formatAmount(it / days) },
                presets = presets.map { it to formatAmount(it.toDouble()) },
                canSave = canSave,
                repeatMonthly = repeatMonthly,
                monthLabel = selectedMonth.toBudgetMonthLabel(),
            ),
            onBudgetInputChange = { input ->
                budgetInput = input.filter { char -> char.isDigit() }.trimStart('0').take(MAX_BUDGET_INPUT_LENGTH)
            },
            onRepeatMonthlyChange = { repeatMonthly = it },
            onSaveClick = {
                parsedBudget?.let { budgetValue ->
                    onSaveBudget(budgetValue, null)
                    onDismiss()
                }
            },
        )
    }
}

/**
 * Budget sheet built around one big, friendly number in the user's own currency.
 * Quick amounts fill it in one tap, and a live "about X a day" line turns the monthly
 * figure into something people can feel.
 */
@Composable
internal fun BudgetSetupBottomSheetContent(
    state: BudgetSetupContentState,
    onBudgetInputChange: (String) -> Unit,
    onRepeatMonthlyChange: (Boolean) -> Unit,
    onSaveClick: () -> Unit,
) {
    val colors = AppTheme.colors
    val haptics = rememberHaptics()
    var focused by remember { mutableStateOf(false) }
    val underline by animateFloatAsState(
        targetValue = if (focused || state.budgetInput.isNotEmpty()) 1f else 0.35f,
        animationSpec = MotionTokens.standardTween(),
        label = "budgetUnderline",
    )
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Dimens.spacing24)
            .padding(bottom = Dimens.spacing24),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = stringResource(id = AppR.string.home_budget_sheet_title),
            style = AppTheme.typography.titleLarge,
            color = colors.onSurface,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = stringResource(id = AppR.string.home_budget_sheet_subtitle, state.monthLabel),
            style = AppTheme.typography.bodyMedium,
            color = colors.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(28.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = state.currencySymbol,
                style = AppTheme.typography.headlineMedium,
                color = colors.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.width(6.dp))
            Box(contentAlignment = Alignment.CenterStart) {
                if (state.budgetInput.isEmpty()) {
                    Text(text = "0", style = AppTheme.typography.displayMedium, color = colors.outline)
                }
                BasicTextField(
                    value = state.budgetInput,
                    onValueChange = onBudgetInputChange,
                    textStyle = AppTheme.typography.displayMedium.copy(color = colors.onSurface),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    cursorBrush = SolidColor(colors.primary),
                    modifier = Modifier
                        .widthIn(min = 32.dp, max = 260.dp)
                        .width(((state.budgetInput.length.coerceAtLeast(1)) * 28 + 8).dp)
                        .onFocusChanged { focused = it.isFocused },
                )
            }
        }
        Box(
            modifier = Modifier
                .padding(top = 6.dp)
                .width(160.dp * underline)
                .height(3.dp)
                .background(colors.primaryGradient, CircleShape),
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = state.perDayText?.let { stringResource(AppR.string.home_budget_sheet_per_day, it) }
                ?: stringResource(AppR.string.home_budget_sheet_amount_hint),
            style = AppTheme.typography.bodyMedium,
            color = colors.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(20.dp))
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            state.presets.forEach { (value, label) ->
                CalmChip(
                    label = label,
                    selected = state.budgetInput == value.toString(),
                    onClick = {
                        haptics.perform(HapticKind.Select)
                        onBudgetInputChange(value.toString())
                    },
                )
            }
        }
        Spacer(modifier = Modifier.height(20.dp))
        CalmCard {
            CalmListRow(
                title = stringResource(id = AppR.string.home_budget_sheet_repeat_title),
                subtitle = stringResource(id = AppR.string.home_budget_sheet_repeat_subtitle),
                icon = Icons.Outlined.Repeat,
                showChevron = false,
                trailing = {
                    CalmSwitch(checked = state.repeatMonthly, onCheckedChange = onRepeatMonthlyChange)
                },
            )
        }
        Spacer(modifier = Modifier.height(20.dp))
        LargeButton(
            text = stringResource(id = AppR.string.home_budget_sheet_save),
            onClick = onSaveClick,
            enabled = state.canSave,
        )
    }
}

internal data class BudgetSetupContentState(
    val monthLabel: String,
    val currencySymbol: String,
    val perDayText: String?,
    val presets: List<Pair<Long, String>>,
    val canSave: Boolean,
    val repeatMonthly: Boolean,
    val budgetInput: String,
)

/** Round amounts that make sense for the currency: bigger steps for rupee, yen and similar. */
internal fun budgetPresets(symbol: String): List<Long> =
    if (symbol in LARGE_UNIT_SYMBOLS) {
        listOf(10_000L, 20_000L, 30_000L, 50_000L)
    } else {
        listOf(500L, 1_000L, 2_000L, 3_000L)
    }

private val LARGE_UNIT_SYMBOLS = setOf("₹", "¥", "₩", "Rp", "₫", "₱", "৳", "Rs", "₨", "Ft", "₦", "KSh")

private fun HomeMonthOption.daysInMonth(): Int = Calendar.getInstance().apply {
    set(Calendar.YEAR, year)
    set(Calendar.MONTH, monthIndex)
    set(Calendar.DAY_OF_MONTH, 1)
}.getActualMaximum(Calendar.DAY_OF_MONTH)

private fun HomeMonthOption.toBudgetMonthLabel(): String {
    val calendar = Calendar.getInstance().apply {
        set(Calendar.YEAR, year)
        set(Calendar.MONTH, monthIndex)
        set(Calendar.DAY_OF_MONTH, 1)
    }
    return SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(calendar.time)
}

private const val MAX_BUDGET_INPUT_LENGTH = 8

@Suppress("UnusedPrivateMember")
@Preview(showBackground = true, backgroundColor = 0xFFFFFFFF)
@Composable
private fun BudgetSetupBottomSheetPreview() {
    MoneyTrackTheme(darkTheme = false) {
        Surface(color = AppTheme.colors.surface) {
            BudgetSetupBottomSheetContent(
                state = BudgetSetupContentState(
                    monthLabel = "May 2026",
                    currencySymbol = "₹",
                    perDayText = "₹645",
                    presets = budgetPresets("₹").map { it to formatLike("₹0")(it.toDouble()) },
                    canSave = true,
                    repeatMonthly = true,
                    budgetInput = "20000",
                ),
                onBudgetInputChange = {},
                onRepeatMonthlyChange = {},
                onSaveClick = {},
            )
        }
    }
}
