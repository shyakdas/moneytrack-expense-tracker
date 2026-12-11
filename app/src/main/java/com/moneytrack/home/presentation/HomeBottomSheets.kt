// Copyright (c) 2026 shyakdas
@file:Suppress("TooManyFunctions")

package com.moneytrack.home.presentation

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Repeat
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import ui.components.calm.CalmCard
import ui.components.calm.CalmListRow
import ui.components.calm.CalmSwitch
import ui.components.navigation.button.ButtonVariant
import ui.components.navigation.button.LargeButton
import ui.components.surface.MoneyTrackBottomSheet
import ui.theme.AppTheme
import ui.theme.Dimens
import ui.theme.MoneyTrackTheme
import com.moneytrack.R as AppR

@Composable
internal fun NotificationPermissionBottomSheet(
    notificationsPerDay: Int,
    onAllowNotifications: () -> Unit,
    onNotNow: () -> Unit,
) {
    MoneyTrackBottomSheet(
        onDismissRequest = onNotNow,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Dimens.spacing24)
                .padding(bottom = Dimens.spacing24),
            verticalArrangement = Arrangement.spacedBy(Dimens.spacing16),
        ) {
            Text(
                text = stringResource(id = AppR.string.home_notification_sheet_title),
                style = AppTheme.typography.titleMedium,
                color = AppTheme.colors.onSurface,
            )
            Text(
                text = pluralStringResource(
                    id = AppR.plurals.home_notification_sheet_desc,
                    count = notificationsPerDay,
                    notificationsPerDay,
                ),
                style = AppTheme.typography.bodySmall,
                color = AppTheme.colors.onSurfaceVariant,
            )
            LargeButton(
                text = stringResource(id = AppR.string.home_notification_sheet_enable),
                onClick = onAllowNotifications,
            )
            LargeButton(
                text = stringResource(id = AppR.string.home_notification_sheet_not_now),
                onClick = onNotNow,
                variant = ButtonVariant.GHOST,
            )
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

    MoneyTrackBottomSheet(
        onDismissRequest = onDismiss,
    ) {
        BudgetSetupBottomSheetContent(
            state = BudgetSetupContentState(
                budgetInput = budgetInput,
                formattedAmount = formatAmount(parsedBudget ?: 0.0),
                canSave = canSave,
                repeatMonthly = repeatMonthly,
                monthLabel = selectedMonth.toBudgetMonthLabel(),
            ),
            onBudgetInputChange = { input ->
                budgetInput = input.filter { char -> char.isDigit() }.take(MAX_BUDGET_INPUT_LENGTH)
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

@Composable
private fun BudgetSetupBottomSheetContent(
    state: BudgetSetupContentState,
    onBudgetInputChange: (String) -> Unit,
    onRepeatMonthlyChange: (Boolean) -> Unit,
    onSaveClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Dimens.spacing24)
            .padding(bottom = Dimens.spacing24),
        verticalArrangement = Arrangement.spacedBy(Dimens.spacing16),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(Dimens.spacing4)) {
            Text(
                text = stringResource(id = AppR.string.home_budget_sheet_title),
                style = AppTheme.typography.titleLarge,
                color = AppTheme.colors.onSurface,
            )
            Text(
                text = stringResource(id = AppR.string.home_budget_sheet_subtitle),
                style = AppTheme.typography.bodyMedium,
                color = AppTheme.colors.onSurfaceVariant,
            )
        }
        CalmCard {
            CalmListRow(
                title = stringResource(id = AppR.string.home_budget_sheet_month_label),
                icon = Icons.Outlined.CalendarMonth,
                value = state.monthLabel,
            )
        }
        Text(
            text = stringResource(id = AppR.string.home_budget_sheet_amount_hint),
            style = AppTheme.typography.labelLarge,
            color = AppTheme.colors.onSurfaceVariant,
        )
        BudgetAmountInput(
            currencySymbol = state.formattedAmount.takeWhile { !it.isDigit() }.trim().ifEmpty { "$" },
            amountInput = state.budgetInput,
            onAmountInputChange = onBudgetInputChange,
        )
        CalmCard {
            CalmListRow(
                title = stringResource(id = AppR.string.home_budget_sheet_repeat_title),
                subtitle = stringResource(id = AppR.string.home_budget_sheet_repeat_subtitle),
                icon = Icons.Outlined.Repeat,
                trailing = {
                    CalmSwitch(checked = state.repeatMonthly, onCheckedChange = onRepeatMonthlyChange)
                },
            )
        }
        LargeButton(
            text = stringResource(id = AppR.string.home_budget_sheet_save),
            onClick = onSaveClick,
            enabled = state.canSave,
        )
    }
}

@Composable
private fun BudgetAmountInput(
    currencySymbol: String,
    amountInput: String,
    onAmountInputChange: (String) -> Unit,
) {
    val focused = remember { mutableStateOf(false) }
    val borderColor by animateColorAsState(
        targetValue = if (focused.value) AppTheme.colors.primary else AppTheme.colors.outline,
        label = "budgetBorder",
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(AppTheme.colors.surface, RoundedCornerShape(Dimens.radius16))
            .border(width = 1.5.dp, color = borderColor, shape = RoundedCornerShape(Dimens.radius16))
            .padding(horizontal = Dimens.spacing16, vertical = Dimens.spacing16),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Dimens.spacing8),
    ) {
        Text(
            text = currencySymbol,
            style = AppTheme.typography.headlineSmall,
            color = AppTheme.colors.onSurfaceVariant,
        )
        BasicTextField(
            value = amountInput,
            onValueChange = onAmountInputChange,
            textStyle = AppTheme.typography.headlineSmall.copy(color = AppTheme.colors.onSurface),
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            cursorBrush = SolidColor(AppTheme.colors.primary),
            modifier = Modifier
                .weight(1f)
                .onFocusChanged { focused.value = it.isFocused },
        )
    }
}

private data class BudgetSetupContentState(
    val monthLabel: String,
    val formattedAmount: String,
    val canSave: Boolean,
    val repeatMonthly: Boolean,
    val budgetInput: String,
)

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
                    formattedAmount = "$5,200",
                    canSave = true,
                    repeatMonthly = true,
                    budgetInput = "5200",
                ),
                onBudgetInputChange = {},
                onRepeatMonthlyChange = {},
                onSaveClick = {},
            )
        }
    }
}
