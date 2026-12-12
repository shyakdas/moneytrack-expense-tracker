// Copyright (c) 2026 shyakdas

package com.moneytrack.insights.di

import com.moneytrack.insights.data.InsightsPreferences
import com.moneytrack.insights.data.InsightsSettingsRepository
import com.moneytrack.insights.data.PaymentDraftRepository
import com.moneytrack.insights.data.PaymentDraftStore
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class InsightsModule {

    @Binds
    @Singleton
    abstract fun bindInsightsSettings(impl: InsightsPreferences): InsightsSettingsRepository

    @Binds
    @Singleton
    abstract fun bindPaymentDrafts(impl: PaymentDraftStore): PaymentDraftRepository
}
