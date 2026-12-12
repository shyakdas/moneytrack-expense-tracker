// Copyright (c) 2026 shyakdas

@file:Suppress("LongMethod", "MagicNumber")

package com.moneytrack.settings.presentation

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BugReport
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.NotificationImportant
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.Sms
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.moneytrack.R
import com.moneytrack.settings.domain.model.AppThemeMode
import ui.components.calm.CalmCard
import ui.components.calm.CalmDivider
import ui.components.calm.CalmListRow
import ui.components.calm.CalmSwitch
import ui.components.calm.CalmTopBar
import ui.components.calm.collapsingTopBar
import ui.components.calm.rememberCollapsingTopBar
import ui.components.calm.ScreenPadding
import ui.components.calm.SectionLabel
import ui.motion.enterUp
import ui.theme.AppTheme
import ui.theme.MoneyTrackTheme

private val RowDividerInset = 68.dp

@Composable
fun SettingsRoute(
    actions: SettingsScreenActions,
) {
    val viewModel: SettingsViewModel = hiltViewModel()
    val uiState = viewModel.uiState.collectAsStateWithLifecycle().value

    SettingsScreen(
        uiState = uiState,
        actions = actions.copy(
            onBudgetWarningsChange = viewModel::setBudgetWarnings,
            onMonthlySummaryChange = viewModel::setMonthlySummary,
            onUsageDataChange = viewModel::setUsageData,
            onCrashReportsChange = viewModel::setCrashReports,
        ),
    )
}

data class SettingsScreenActions(
    val onBackClick: () -> Unit,
    val onCurrencyClick: () -> Unit,
    val onThemeClick: () -> Unit,
    val onSecurityClick: () -> Unit,
    val onNotificationClick: () -> Unit,
    val onAboutClick: () -> Unit,
    val onPaymentAlertsClick: () -> Unit = {},
    val onBudgetWarningsChange: (Boolean) -> Unit = {},
    val onMonthlySummaryChange: (Boolean) -> Unit = {},
    val onUsageDataChange: (Boolean) -> Unit = {},
    val onCrashReportsChange: (Boolean) -> Unit = {},
)

@Composable
fun SettingsScreen(
    uiState: SettingsUiState,
    actions: SettingsScreenActions,
) {
    val topBar = rememberCollapsingTopBar()
    Scaffold(
        modifier = Modifier.collapsingTopBar(topBar),
        containerColor = AppTheme.colors.background,
        topBar = {
            CalmTopBar(
                collapsing = topBar,
                title = stringResource(id = R.string.settings_title),
                onBack = actions.onBackClick,
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = ScreenPadding),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Spacer(modifier = Modifier.height(4.dp))
            SectionLabel(text = stringResource(R.string.settings_section_general), modifier = Modifier.enterUp(0))
            CalmCard(modifier = Modifier.enterUp(1)) {
                CalmListRow(
                    title = stringResource(id = R.string.settings_currency),
                    icon = Icons.Outlined.Payments,
                    value = uiState.currencySymbol,
                    onClick = actions.onCurrencyClick,
                )
                CalmDivider(inset = RowDividerInset)
                val context = LocalContext.current
                CalmListRow(
                    title = stringResource(id = R.string.settings_language),
                    icon = Icons.Outlined.Translate,
                    value = currentLanguageName(),
                    onClick = { openLanguageSettings(context) },
                )
                CalmDivider(inset = RowDividerInset)
                CalmListRow(
                    title = stringResource(id = R.string.settings_theme),
                    icon = Icons.Outlined.DarkMode,
                    value = uiState.themeLabel(),
                    onClick = actions.onThemeClick,
                )
            }
            SectionLabel(text = stringResource(R.string.settings_section_smart), modifier = Modifier.enterUp(2))
            CalmCard(modifier = Modifier.enterUp(2)) {
                SwitchRow(
                    title = stringResource(id = R.string.settings_budget_warnings),
                    subtitle = stringResource(id = R.string.settings_budget_warnings_desc),
                    icon = Icons.Outlined.NotificationImportant,
                    checked = uiState.insights.budgetWarnings,
                    onCheckedChange = actions.onBudgetWarningsChange,
                )
                CalmDivider(inset = RowDividerInset)
                SwitchRow(
                    title = stringResource(id = R.string.settings_monthly_summary),
                    subtitle = stringResource(id = R.string.settings_monthly_summary_desc),
                    icon = Icons.Outlined.CalendarMonth,
                    checked = uiState.insights.monthlySummary,
                    onCheckedChange = actions.onMonthlySummaryChange,
                )
                CalmDivider(inset = RowDividerInset)
                CalmListRow(
                    title = stringResource(id = R.string.settings_payment_alerts),
                    subtitle = stringResource(id = R.string.settings_payment_alerts_desc),
                    icon = Icons.Outlined.Sms,
                    value = stringResource(
                        id = if (uiState.insights.paymentAlerts) R.string.settings_on else R.string.settings_off,
                    ),
                    onClick = actions.onPaymentAlertsClick,
                )
            }
            SectionLabel(text = stringResource(R.string.settings_section_privacy), modifier = Modifier.enterUp(3))
            CalmCard(modifier = Modifier.enterUp(3)) {
                CalmListRow(
                    title = stringResource(id = R.string.settings_security),
                    icon = Icons.Outlined.Lock,
                    value = uiState.securityLabel(),
                    onClick = actions.onSecurityClick,
                )
                CalmDivider(inset = RowDividerInset)
                CalmListRow(
                    title = stringResource(id = R.string.settings_notification),
                    icon = Icons.Outlined.NotificationsNone,
                    value = pluralStringResource(
                        id = R.plurals.settings_notification_summary,
                        uiState.notificationsPerDay,
                        uiState.notificationsPerDay,
                    ),
                    onClick = actions.onNotificationClick,
                )
                CalmDivider(inset = RowDividerInset)
                SwitchRow(
                    title = stringResource(id = R.string.settings_usage_data),
                    subtitle = stringResource(id = R.string.settings_usage_data_desc),
                    icon = Icons.Outlined.Insights,
                    checked = uiState.insights.usageData,
                    onCheckedChange = actions.onUsageDataChange,
                )
                CalmDivider(inset = RowDividerInset)
                SwitchRow(
                    title = stringResource(id = R.string.settings_crash_reports),
                    subtitle = stringResource(id = R.string.settings_crash_reports_desc),
                    icon = Icons.Outlined.BugReport,
                    checked = uiState.insights.crashReports,
                    onCheckedChange = actions.onCrashReportsChange,
                )
            }
            CalmCard(modifier = Modifier.enterUp(4)) {
                CalmListRow(
                    title = stringResource(id = R.string.settings_about),
                    icon = Icons.Outlined.Info,
                    onClick = actions.onAboutClick,
                )
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

/** A settings row whose switch, or the row itself, turns the option on and off. */
@Composable
private fun SwitchRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    CalmListRow(
        title = title,
        subtitle = subtitle,
        icon = icon,
        showChevron = false,
        onClick = { onCheckedChange(!checked) },
        trailing = { CalmSwitch(checked = checked, onCheckedChange = onCheckedChange) },
    )
}

@Suppress("UnusedPrivateMember")
@Preview(showBackground = true, backgroundColor = 0xFFFFFFFF)
@Composable
private fun SettingsScreenPreview() {
    MoneyTrackTheme(darkTheme = false) {
        SettingsScreen(
            uiState = SettingsUiState(
                currencySymbol = "₹",
                language = "English",
                themeMode = AppThemeMode.SYSTEM,
                securityType = SettingsSecurityType.BIOMETRIC,
                notificationsPerDay = 3,
            ),
            actions = SettingsScreenActions(
                onBackClick = {},
                onCurrencyClick = {},
                onThemeClick = {},
                onSecurityClick = {},
                onNotificationClick = {},
                onAboutClick = {},
            ),
        )
    }
}

@Composable
private fun SettingsUiState.themeLabel(): String =
    when (themeMode) {
        AppThemeMode.SYSTEM -> stringResource(id = R.string.settings_theme_system)
        AppThemeMode.LIGHT -> stringResource(id = R.string.settings_theme_light)
        AppThemeMode.DARK -> stringResource(id = R.string.settings_theme_dark)
    }

@Composable
private fun SettingsUiState.securityLabel(): String =
    when (securityType) {
        SettingsSecurityType.PIN -> stringResource(id = R.string.settings_security_pin)
        SettingsSecurityType.BIOMETRIC -> stringResource(id = R.string.settings_security_biometric)
        SettingsSecurityType.NOT_SET -> stringResource(id = R.string.settings_security_none)
    }

/** The language the app shows now, named in that language ("हिन्दी", "Español"). */
@Composable
private fun currentLanguageName(): String {
    val locale = LocalConfiguration.current.locales[0]
    return locale.getDisplayLanguage(locale).replaceFirstChar { it.titlecase(locale) }
}

/**
 * Opens Android's own language page for this app on Android 13 and later, where each app can have its own
 * language. Older versions follow the phone's language, so this opens the phone's language settings instead.
 */
private fun openLanguageSettings(context: Context) {
    val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        Intent(Settings.ACTION_APP_LOCALE_SETTINGS, Uri.fromParts("package", context.packageName, null))
    } else {
        Intent(Settings.ACTION_LOCALE_SETTINGS)
    }
    runCatching { context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
}
