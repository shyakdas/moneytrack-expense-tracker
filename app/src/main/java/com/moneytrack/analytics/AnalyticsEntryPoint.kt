// Copyright (c) 2026 shyakdas

package com.moneytrack.analytics

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent

@EntryPoint
@InstallIn(SingletonComponent::class)
interface AnalyticsEntryPoint {
    fun analyticsTracker(): AnalyticsTracker
}

/**
 * The app's tracker, for a composable that reports a tap itself (opening a link, a screen view). Previews and
 * screenshot tests have no Hilt app, so they get [NoOpAnalyticsTracker].
 */
@Composable
fun rememberAnalyticsTracker(): AnalyticsTracker {
    val context = LocalContext.current
    val inPreview = LocalInspectionMode.current
    return remember(context, inPreview) {
        if (inPreview) {
            NoOpAnalyticsTracker
        } else {
            runCatching {
                EntryPointAccessors.fromApplication(context.applicationContext, AnalyticsEntryPoint::class.java)
                    .analyticsTracker()
            }.getOrDefault(NoOpAnalyticsTracker)
        }
    }
}
