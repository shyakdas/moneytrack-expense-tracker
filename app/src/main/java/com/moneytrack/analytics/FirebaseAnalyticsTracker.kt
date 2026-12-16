// Copyright (c) 2026 shyakdas

package com.moneytrack.analytics

import android.content.Context
import android.os.Bundle
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.crashlytics.FirebaseCrashlytics
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Logs to Firebase Analytics and leaves a Crashlytics breadcrumb ("event: <name>", "screen: <name>") plus the
 * `screen` and `last_event` keys, so a crash report shows what led up to it. Never throws: telemetry must not break
 * the app.
 */
@Singleton
class FirebaseAnalyticsTracker @Inject constructor(@param:ApplicationContext private val context: Context) :
    AnalyticsTracker {

    private val analytics by lazy { FirebaseAnalytics.getInstance(context) }

    override fun logEvent(event: AnalyticsEvent) {
        runCatching {
            analytics.logEvent(
                event.name,
                Bundle().apply {
                    event.params.forEach { (key, value) -> putString(key, value.take(MAX_VALUE_LENGTH)) }
                }
            )
        }
        runCatching {
            FirebaseCrashlytics.getInstance().apply {
                log("event: ${event.name}")
                setCustomKey(KEY_LAST_EVENT, event.name)
            }
        }
    }

    override fun logScreen(screenName: String) {
        runCatching {
            analytics.logEvent(
                FirebaseAnalytics.Event.SCREEN_VIEW,
                Bundle().apply {
                    putString(FirebaseAnalytics.Param.SCREEN_NAME, screenName)
                    putString(FirebaseAnalytics.Param.SCREEN_CLASS, screenName)
                }
            )
        }
        runCatching {
            FirebaseCrashlytics.getInstance().apply {
                log("screen: $screenName")
                setCustomKey(KEY_SCREEN, screenName)
            }
        }
    }

    private companion object {
        const val MAX_VALUE_LENGTH = 100
        const val KEY_SCREEN = "screen"
        const val KEY_LAST_EVENT = "last_event"
    }
}
