// Copyright (c) 2026 shyakdas

package com.moneytrack.crash

import com.google.firebase.crashlytics.FirebaseCrashlytics
import kotlinx.coroutines.CancellationException

/**
 * Crashlytics behind [CrashReporter]. An object, so a broadcast receiver or a composable can report too. Never
 * throws: a crash report must not cause a crash.
 */
object FirebaseCrashReporter : CrashReporter {

    override fun recordNonFatal(throwable: Throwable, where: String) {
        if (throwable is CancellationException) return
        runCatching {
            FirebaseCrashlytics.getInstance().apply {
                log("error: $where")
                setCustomKey(KEY_LAST_ERROR, where)
                recordException(throwable)
            }
        }
    }

    /** Keys every report carries, so a crash can be matched to the build it came from. */
    fun setBuildKeys(versionName: String, versionCode: Int, buildType: String, environment: String) {
        runCatching {
            FirebaseCrashlytics.getInstance().apply {
                setCustomKey("version_name", versionName)
                setCustomKey("version_code", versionCode)
                setCustomKey("build_type", buildType)
                setCustomKey("environment", environment.lowercase())
            }
        }
    }

    private const val KEY_LAST_ERROR = "last_error"
}
