// Copyright (c) 2026 shyakdas

package com.moneytrack.debug

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/**
 * Debug builds only: crashes the app on purpose so you can check that Crashlytics reports arrive. Only adb can send
 * it (the DUMP permission belongs to the shell):
 * `adb shell am broadcast -a com.moneytrack.debug.TEST_CRASH -p com.moneytrack.dev`, then open the app again so the
 * report is uploaded.
 */
class TestCrashReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent): Unit = throw TestCrashException()
}

/** The exception behind a test crash, so it is easy to find and ignore in Crashlytics. */
class TestCrashException : RuntimeException("Test crash from a MoneyTrack debug build")
