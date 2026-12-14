// Copyright (c) 2026 shyakdas

package com.moneytrack.announcement.di

import android.content.Context
import com.moneytrack.announcement.data.DismissedAnnouncementPreferencesDataSource
import com.moneytrack.announcement.data.FirebaseAnnouncementConfig
import com.moneytrack.announcement.domain.AnnouncementConfig
import com.moneytrack.announcement.domain.DismissedAnnouncementRepository
import com.moneytrack.data.local.appDataStore
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class AnnouncementModule {

    @Binds
    abstract fun bindAnnouncementConfig(config: FirebaseAnnouncementConfig): AnnouncementConfig

    companion object {
        @Provides
        @Singleton
        fun provideDismissedAnnouncementRepository(
            @ApplicationContext context: Context
        ): DismissedAnnouncementRepository = DismissedAnnouncementPreferencesDataSource(context.appDataStore)
    }
}
