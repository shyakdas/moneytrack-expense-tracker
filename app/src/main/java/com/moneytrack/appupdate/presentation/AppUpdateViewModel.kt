// Copyright (c) 2026 shyakdas

package com.moneytrack.appupdate.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.moneytrack.analytics.AnalyticsTracker
import com.moneytrack.analytics.Events
import com.moneytrack.analytics.NoOpAnalyticsTracker
import com.moneytrack.appupdate.domain.AppUpdateConfig
import com.moneytrack.appupdate.domain.CheckForceUpdateUseCase
import com.moneytrack.appupdate.domain.RequiredUpdate
import com.moneytrack.appupdate.domain.SoftUpdateController
import com.moneytrack.appupdate.domain.SoftUpdateState
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

/**
 * Decides whether the app may be used (force update) and drives the "new version" banner (soft update). It checks
 * with the last fetched settings straight away, so an unsupported build is blocked even offline, then again once
 * fresh settings arrive.
 */
@HiltViewModel
class AppUpdateViewModel @Inject constructor(
    private val checkForceUpdate: CheckForceUpdateUseCase,
    private val config: AppUpdateConfig,
    private val softUpdates: SoftUpdateController,
    private val analytics: AnalyticsTracker = NoOpAnalyticsTracker,
) : ViewModel() {

    private val _requiredUpdate = MutableStateFlow(checkForceUpdate())
    val requiredUpdate: StateFlow<RequiredUpdate?> = _requiredUpdate.asStateFlow()

    val softUpdate: StateFlow<SoftUpdateState> = softUpdates.state

    init {
        if (_requiredUpdate.value != null) analytics.logEvent(Events.forceUpdateShown)
        // One soft_update_shown each time the "new version" card appears.
        softUpdates.state
            .map { it == SoftUpdateState.Available }
            .distinctUntilChanged()
            .onEach { shown -> if (shown) analytics.logEvent(Events.softUpdateShown) }
            .launchIn(viewModelScope)
        viewModelScope.launch {
            config.refresh()
            recheck()
        }
    }

    /** Called when the app comes back to the foreground, to pick up a finished download or a new minimum. */
    fun onAppForegrounded() {
        recheck()
    }

    fun onUpdate() {
        analytics.logEvent(Events.softUpdateAccepted)
        softUpdates.startUpdate()
    }

    fun onRestart() {
        analytics.logEvent(Events.softUpdateRestarted)
        softUpdates.completeUpdate()
    }

    fun onLater() {
        analytics.logEvent(Events.softUpdateLater)
        softUpdates.dismiss()
    }

    private fun recheck() {
        val required = checkForceUpdate()
        if (required != null && _requiredUpdate.value == null) analytics.logEvent(Events.forceUpdateShown)
        _requiredUpdate.value = required
        if (required == null) softUpdates.check()
    }
}
