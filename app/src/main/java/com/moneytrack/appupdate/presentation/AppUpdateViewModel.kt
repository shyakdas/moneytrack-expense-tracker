// Copyright (c) 2026 shyakdas

package com.moneytrack.appupdate.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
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
    private val softUpdates: SoftUpdateController
) : ViewModel() {

    private val _requiredUpdate = MutableStateFlow(checkForceUpdate())
    val requiredUpdate: StateFlow<RequiredUpdate?> = _requiredUpdate.asStateFlow()

    val softUpdate: StateFlow<SoftUpdateState> = softUpdates.state

    init {
        viewModelScope.launch {
            config.refresh()
            recheck()
        }
    }

    /** Called when the app comes back to the foreground, to pick up a finished download or a new minimum. */
    fun onAppForegrounded() {
        recheck()
    }

    fun onUpdate() = softUpdates.startUpdate()

    fun onRestart() = softUpdates.completeUpdate()

    fun onLater() = softUpdates.dismiss()

    private fun recheck() {
        _requiredUpdate.value = checkForceUpdate()
        if (_requiredUpdate.value == null) softUpdates.check()
    }
}
