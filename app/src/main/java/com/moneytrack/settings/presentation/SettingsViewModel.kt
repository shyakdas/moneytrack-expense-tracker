// Copyright (c) 2026 shyakdas

package com.moneytrack.settings.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.moneytrack.analytics.AnalyticsTracker
import com.moneytrack.analytics.Events
import com.moneytrack.analytics.NoOpAnalyticsTracker
import com.moneytrack.insights.data.InsightsSettings
import com.moneytrack.insights.data.InsightsSettingsRepository
import com.moneytrack.locale.CurrencyCatalog
import com.moneytrack.reminder.domain.usecase.ObserveReminderNotificationSettingsUseCase
import com.moneytrack.security.domain.model.PinSetupStatus
import com.moneytrack.security.domain.usecase.GetPinSetupStatusUseCase
import com.moneytrack.settings.domain.model.AppThemeMode
import com.moneytrack.settings.domain.usecase.ObserveAppCurrencyCodeUseCase
import com.moneytrack.settings.domain.usecase.ObserveAppThemeModeUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import java.util.Locale
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
@Suppress("LongParameterList")
class SettingsViewModel @Inject constructor(
    observeReminderNotificationSettingsUseCase: ObserveReminderNotificationSettingsUseCase,
    getPinSetupStatusUseCase: GetPinSetupStatusUseCase,
    observeAppCurrencyCodeUseCase: ObserveAppCurrencyCodeUseCase,
    observeAppThemeModeUseCase: ObserveAppThemeModeUseCase,
    private val currencyCatalog: CurrencyCatalog,
    private val insightsSettingsRepository: InsightsSettingsRepository,
    private val analytics: AnalyticsTracker = NoOpAnalyticsTracker,
) : ViewModel() {

    private val baseState = SettingsUiState(
        currencySymbol = DEFAULT_CURRENCY_SYMBOL,
        language = Locale.getDefault().displayLanguage.replaceFirstCharIfNeeded(),
        themeMode = AppThemeMode.SYSTEM,
        notificationsPerDay = DEFAULT_NOTIFICATIONS_PER_DAY,
    )

    val uiState: StateFlow<SettingsUiState> = combine(
        observeReminderNotificationSettingsUseCase(),
        getPinSetupStatusUseCase(),
        observeAppCurrencyCodeUseCase(),
        observeAppThemeModeUseCase(),
        insightsSettingsRepository.settings,
    ) { reminderSettings, pinStatus, currencyCode, themeMode, insights ->
        baseState.copy(
            insights = insights,
            currencySymbol = currencyCatalog.find(currencyCode)?.symbol ?: currencyCode,
            themeMode = themeMode,
            securityType = pinStatus.toSettingsSecurityType(),
            notificationsPerDay = reminderSettings.notificationsPerDay,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(WHILE_SUBSCRIBED_TIMEOUT_MS),
        initialValue = baseState,
    )

    fun setBudgetWarnings(enabled: Boolean) {
        viewModelScope.launch { insightsSettingsRepository.setBudgetWarnings(enabled) }
        analytics.logEvent(Events.budgetWarningsToggled(enabled))
    }

    fun setMonthlySummary(enabled: Boolean) {
        viewModelScope.launch { insightsSettingsRepository.setMonthlySummary(enabled) }
        analytics.logEvent(Events.monthlySummaryToggled(enabled))
    }

    // The two privacy switches are never logged, so turning tracking off sends nothing.
    fun setUsageData(enabled: Boolean) {
        viewModelScope.launch { insightsSettingsRepository.setUsageData(enabled) }
    }

    fun setCrashReports(enabled: Boolean) {
        viewModelScope.launch { insightsSettingsRepository.setCrashReports(enabled) }
    }

    private companion object {
        private const val DEFAULT_CURRENCY_SYMBOL = "$"
        private const val WHILE_SUBSCRIBED_TIMEOUT_MS = 5_000L
        private const val DEFAULT_NOTIFICATIONS_PER_DAY = 5
    }
}

data class SettingsUiState(
    val currencySymbol: String,
    val language: String,
    val themeMode: AppThemeMode,
    val securityType: SettingsSecurityType = SettingsSecurityType.NOT_SET,
    val notificationsPerDay: Int,
    val insights: InsightsSettings = InsightsSettings(),
)

enum class SettingsSecurityType {
    PIN,
    BIOMETRIC,
    NOT_SET,
}

private fun PinSetupStatus.toSettingsSecurityType(): SettingsSecurityType =
    when (this) {
        PinSetupStatus.PIN_ENABLED -> SettingsSecurityType.PIN
        PinSetupStatus.BIOMETRIC_ENABLED -> SettingsSecurityType.BIOMETRIC
        PinSetupStatus.NOT_STARTED,
        PinSetupStatus.SKIPPED,
            -> SettingsSecurityType.NOT_SET
    }

private fun String.replaceFirstCharIfNeeded(): String {
    return replaceFirstChar { char ->
        if (char.isLowerCase()) {
            char.titlecase(Locale.getDefault())
        } else {
            char.toString()
        }
    }
}
