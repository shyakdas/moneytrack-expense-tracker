// Copyright (c) 2026 shyakdas

package com.moneytrack.crash

/**
 * Sends caught errors to Crashlytics as non-fatals; crashes are captured on their own. Nothing is sent when the user
 * turns off crash reports in Settings, because that turns Crashlytics collection off.
 */
interface CrashReporter {
    /** Leaves a breadcrumb ("error: [where]") and records [throwable]. A cancelled coroutine is never reported. */
    fun recordNonFatal(throwable: Throwable, where: String)
}

/** For tests, and the default where Hilt gives the real reporter. */
object NoOpCrashReporter : CrashReporter {
    override fun recordNonFatal(throwable: Throwable, where: String) = Unit
}
