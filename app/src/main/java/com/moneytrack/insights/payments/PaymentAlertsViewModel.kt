// Copyright (c) 2026 shyakdas

package com.moneytrack.insights.payments

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.moneytrack.analytics.AnalyticsTracker
import com.moneytrack.analytics.Events
import com.moneytrack.analytics.NoOpAnalyticsTracker
import com.moneytrack.insights.data.InsightsSettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class PaymentAlertsViewModel @Inject constructor(
    private val settingsRepository: InsightsSettingsRepository,
    private val analytics: AnalyticsTracker = NoOpAnalyticsTracker,
) : ViewModel() {

    val isEnabled: StateFlow<Boolean> = settingsRepository.settings
        .map { it.paymentAlerts }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), false)

    fun setEnabled(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setPaymentAlerts(enabled) }
        analytics.logEvent(Events.paymentAlertsToggled(enabled))
    }

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
