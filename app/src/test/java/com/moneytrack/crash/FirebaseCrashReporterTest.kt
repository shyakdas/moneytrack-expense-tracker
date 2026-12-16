// Copyright (c) 2026 shyakdas

package com.moneytrack.crash

import kotlinx.coroutines.CancellationException
import org.junit.Test

class FirebaseCrashReporterTest {

    // Unit tests have no Firebase app, which is the worst case: reporting must still never throw.
    @Test
    fun recordNonFatal_neverThrowsWithoutFirebase() {
        FirebaseCrashReporter.recordNonFatal(IllegalStateException("disk full"), where = "export_build")
        FirebaseCrashReporter.recordNonFatal(CancellationException("left the screen"), where = "statements_screen")
    }

    @Test
    fun setBuildKeys_neverThrowsWithoutFirebase() {
        FirebaseCrashReporter.setBuildKeys(
            versionName = "2.0",
            versionCode = 2,
            buildType = "debug",
            environment = "DEV"
        )
    }
}
