// Copyright (c) 2026 shyakdas

package com.moneytrack.appupdate.data

import android.util.Log
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.IntentSenderRequest
import com.google.android.play.core.appupdate.AppUpdateInfo
import com.google.android.play.core.appupdate.AppUpdateManager
import com.google.android.play.core.appupdate.AppUpdateOptions
import com.google.android.play.core.install.InstallStateUpdatedListener
import com.google.android.play.core.install.model.AppUpdateType
import com.google.android.play.core.install.model.InstallStatus
import com.google.android.play.core.install.model.UpdateAvailability
import com.moneytrack.appupdate.domain.SoftUpdateController
import com.moneytrack.appupdate.domain.SoftUpdateState
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Soft update through Google Play's in-app updates (flexible flow): "Update" shows Play's own download prompt, the app
 * stays usable while it downloads, and "Restart" installs it. Only builds installed from Google Play ever see an
 * update; debug and sideloaded builds never do. [MainActivity][com.moneytrack.MainActivity] attaches the result
 * launcher Play's prompt needs.
 */
@Singleton
class PlayInAppUpdateController @Inject constructor(private val appUpdateManager: AppUpdateManager) :
    SoftUpdateController {
    private val _state = MutableStateFlow<SoftUpdateState>(SoftUpdateState.None)
    override val state: StateFlow<SoftUpdateState> = _state.asStateFlow()

    private var launcher: ActivityResultLauncher<IntentSenderRequest>? = null
    private var availableUpdate: AppUpdateInfo? = null
    private var dismissed = false

    private val installListener = InstallStateUpdatedListener { installState ->
        if (installState.installStatus() == InstallStatus.DOWNLOADED) {
            _state.value = SoftUpdateState.ReadyToInstall
        }
    }

    init {
        appUpdateManager.registerListener(installListener)
    }

    /** Called by MainActivity in onCreate, because Play's prompt needs an Activity result launcher. */
    fun attach(resultLauncher: ActivityResultLauncher<IntentSenderRequest>) {
        launcher = resultLauncher
    }

    /** Called by MainActivity in onDestroy, so a finished Activity is never kept. */
    fun detach(resultLauncher: ActivityResultLauncher<IntentSenderRequest>) {
        if (launcher === resultLauncher) launcher = null
    }

    override fun check() {
        appUpdateManager.appUpdateInfo
            .addOnSuccessListener { info ->
                when {
                    // Downloaded earlier but never installed: offer the restart again.
                    info.installStatus() == InstallStatus.DOWNLOADED -> _state.value = SoftUpdateState.ReadyToInstall
                    dismissed -> Unit
                    info.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE &&
                        info.isUpdateTypeAllowed(AppUpdateType.FLEXIBLE) -> {
                        availableUpdate = info
                        _state.value = SoftUpdateState.Available
                    }
                }
            }
            .addOnFailureListener { error -> Log.i(LOG_TAG, "No in-app update info (not a Play install?)", error) }
    }

    override fun startUpdate() {
        val info = availableUpdate ?: return
        val resultLauncher = launcher ?: return
        _state.value = SoftUpdateState.None
        appUpdateManager.startUpdateFlowForResult(
            info,
            resultLauncher,
            AppUpdateOptions.newBuilder(AppUpdateType.FLEXIBLE).build()
        )
    }

    override fun completeUpdate() {
        appUpdateManager.completeUpdate()
    }

    override fun dismiss() {
        dismissed = true
        _state.value = SoftUpdateState.None
    }

    private companion object {
        const val LOG_TAG = "InAppUpdate"
    }
}
