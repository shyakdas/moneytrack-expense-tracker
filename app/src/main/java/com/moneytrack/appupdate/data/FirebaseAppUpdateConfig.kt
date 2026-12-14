// Copyright (c) 2026 shyakdas

package com.moneytrack.appupdate.data

import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.moneytrack.appupdate.domain.AppUpdateConfig
import javax.inject.Inject
import kotlin.coroutines.resume
import kotlinx.coroutines.suspendCancellableCoroutine

/** Reads the update settings from Firebase Remote Config. Keys that were never published read as 0 and "". */
class FirebaseAppUpdateConfig @Inject constructor(private val remoteConfig: FirebaseRemoteConfig) : AppUpdateConfig {

    override suspend fun refresh() = suspendCancellableCoroutine<Unit> { continuation ->
        // Success or failure, the activated values are what the app goes by, so both simply resume.
        remoteConfig.fetchAndActivate().addOnCompleteListener {
            if (continuation.isActive) continuation.resume(Unit)
        }
    }

    override fun minSupportedVersionCode(): Long = remoteConfig.getLong(KEY_MIN_SUPPORTED_VERSION_CODE)

    override fun storeUrl(): String = remoteConfig.getString(KEY_STORE_URL)

    companion object {
        const val KEY_MIN_SUPPORTED_VERSION_CODE = "min_supported_version_code_android"
        const val KEY_STORE_URL = "store_url_android"
    }
}
