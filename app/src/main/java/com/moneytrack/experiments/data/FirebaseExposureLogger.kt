// Copyright (c) 2026 shyakdas

package com.moneytrack.experiments.data

import android.content.Context
import android.os.Bundle
import com.google.firebase.analytics.FirebaseAnalytics
import com.moneytrack.experiments.domain.ExposureLogger
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

/**
 * Logs `experiment_exposure` and sets an `exp_<key>` user property, so reports can be split by variant. Both stop
 * when the user turns off usage data, because that turns Analytics collection off.
 */
class FirebaseExposureLogger @Inject constructor(@ApplicationContext private val context: Context) : ExposureLogger {

    override fun logExposure(experiment: String, variant: String) {
        runCatching {
            val analytics = FirebaseAnalytics.getInstance(context)
            analytics.logEvent(
                EVENT,
                Bundle().apply {
                    putString(PARAM_EXPERIMENT, experiment)
                    putString(PARAM_VARIANT, variant.take(MAX_VALUE_LENGTH))
                }
            )
            analytics.setUserProperty(userPropertyName(experiment), variant.take(MAX_USER_PROPERTY_LENGTH))
        }
    }

    companion object {
        const val EVENT = "experiment_exposure"
        private const val PARAM_EXPERIMENT = "experiment"
        private const val PARAM_VARIANT = "variant"
        private const val MAX_VALUE_LENGTH = 100
        private const val MAX_USER_PROPERTY_LENGTH = 36
        private const val MAX_USER_PROPERTY_NAME_LENGTH = 24
        private const val USER_PROPERTY_PREFIX = "exp_"

        /** Firebase user property names are at most 24 characters. */
        fun userPropertyName(experiment: String): String =
            (USER_PROPERTY_PREFIX + experiment).take(MAX_USER_PROPERTY_NAME_LENGTH)
    }
}
