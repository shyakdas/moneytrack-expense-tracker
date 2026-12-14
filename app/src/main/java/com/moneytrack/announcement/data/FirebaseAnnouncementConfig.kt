// Copyright (c) 2026 shyakdas

package com.moneytrack.announcement.data

import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.moneytrack.announcement.domain.AnnouncementConfig
import javax.inject.Inject
import kotlin.coroutines.resume
import kotlinx.coroutines.suspendCancellableCoroutine

/** Reads the announcement from Firebase Remote Config. Keys that were never published read as "". */
class FirebaseAnnouncementConfig @Inject constructor(private val remoteConfig: FirebaseRemoteConfig) :
    AnnouncementConfig {

    override suspend fun refresh() = suspendCancellableCoroutine<Unit> { continuation ->
        // Success or failure, the activated values are what the app goes by, so both simply resume.
        remoteConfig.fetchAndActivate().addOnCompleteListener {
            if (continuation.isActive) continuation.resume(Unit)
        }
    }

    override fun text(key: String): String = remoteConfig.getString(key)
}
