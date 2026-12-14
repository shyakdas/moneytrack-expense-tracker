// Copyright (c) 2026 shyakdas

package com.moneytrack.appupdate.domain

import kotlinx.coroutines.flow.StateFlow

/**
 * Offers a newer version without blocking the app (a "soft" update) through Google Play's in-app updates, which
 * download in the background while the app stays usable.
 */
interface SoftUpdateController {
    val state: StateFlow<SoftUpdateState>

    /** Looks for a newer version. Safe to call more than once. */
    fun check()

    /** The user tapped "Update". */
    fun startUpdate()

    /** The user tapped "Restart" after the download finished. */
    fun completeUpdate()

    /** The user tapped "Later": hide the offer until the next launch. */
    fun dismiss()
}

sealed interface SoftUpdateState {
    /** Nothing to offer, or the user said "Later". */
    data object None : SoftUpdateState

    /** A newer version is on Google Play. */
    data object Available : SoftUpdateState

    /** Google Play finished downloading the update; restarting installs it. */
    data object ReadyToInstall : SoftUpdateState
}
