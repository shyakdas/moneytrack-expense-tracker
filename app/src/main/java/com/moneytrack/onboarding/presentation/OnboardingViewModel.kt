// Copyright (c) 2026 shyakdas

package com.moneytrack.onboarding.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.moneytrack.analytics.AnalyticsTracker
import com.moneytrack.analytics.Events
import com.moneytrack.analytics.NoOpAnalyticsTracker
import com.moneytrack.onboarding.domain.usecase.SetOnboardingCompletedUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val setOnboardingCompletedUseCase: SetOnboardingCompletedUseCase,
    private val analytics: AnalyticsTracker = NoOpAnalyticsTracker,
) : ViewModel() {
    private val _events = Channel<OnboardingEvent>(capacity = Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    fun onAction(action: OnboardingAction) {
        viewModelScope.launch {
            when (action) {
                OnboardingAction.OnFinishedClick -> {
                    setOnboardingCompletedUseCase()
                    analytics.logEvent(Events.onboardingCompleted)
                    _events.send(OnboardingEvent.Completed)
                }
            }
        }
    }
}
