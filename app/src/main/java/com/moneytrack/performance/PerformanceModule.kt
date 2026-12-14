// Copyright (c) 2026 shyakdas

package com.moneytrack.performance

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
object PerformanceModule {
    @Provides
    fun providePerformanceMonitor(): PerformanceMonitor = FirebasePerformanceMonitor
}
