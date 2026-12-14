// Copyright (c) 2026 shyakdas

package com.moneytrack.experiments.data

import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.moneytrack.experiments.domain.ExperimentConfig
import javax.inject.Inject

/** Reads experiment values from Remote Config; a key that was never published (static source) reads as null. */
class FirebaseExperimentConfig @Inject constructor(private val remoteConfig: FirebaseRemoteConfig) : ExperimentConfig {

    override fun value(key: String): String? {
        val value = remoteConfig.getValue(key)
        return if (value.source == FirebaseRemoteConfig.VALUE_SOURCE_STATIC) null else value.asString()
    }
}
