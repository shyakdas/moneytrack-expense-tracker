// Copyright (c) 2026 shyakdas

package com.moneytrack.analytics

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class AnalyticsModule {

    @Binds
    abstract fun bindAnalyticsTracker(tracker: FirebaseAnalyticsTracker): AnalyticsTracker
}
