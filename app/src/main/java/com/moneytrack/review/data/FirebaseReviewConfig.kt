// Copyright (c) 2026 shyakdas

package com.moneytrack.review.data

import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.moneytrack.review.domain.ReviewConfig
import javax.inject.Inject

/** Reads the review switches from Remote Config, falling back to the defaults when a key isn't set there. */
class FirebaseReviewConfig @Inject constructor(private val remoteConfig: FirebaseRemoteConfig) : ReviewConfig {

    override fun isEnabled(): Boolean {
        val value = remoteConfig.getValue(KEY_ENABLED)
        return value.source == FirebaseRemoteConfig.VALUE_SOURCE_STATIC || value.asBoolean()
    }

    override fun minSavedExpenses(): Long {
        val value = remoteConfig.getValue(KEY_MIN_SAVED_EXPENSES)
        return if (value.source == FirebaseRemoteConfig.VALUE_SOURCE_STATIC) {
            ReviewConfig.DEFAULT_MIN_SAVED_EXPENSES
        } else {
            value.asLong()
        }
    }

    private companion object {
        const val KEY_ENABLED = "review_prompt_enabled"
        const val KEY_MIN_SAVED_EXPENSES = "review_prompt_min_saved_expenses"
    }
}
