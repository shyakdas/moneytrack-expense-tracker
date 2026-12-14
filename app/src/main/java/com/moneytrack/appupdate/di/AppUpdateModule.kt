// Copyright (c) 2026 shyakdas

package com.moneytrack.appupdate.di

import android.content.Context
import com.google.android.play.core.appupdate.AppUpdateManager
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.moneytrack.BuildConfig
import com.moneytrack.appupdate.data.FirebaseAppUpdateConfig
import com.moneytrack.appupdate.data.PlayInAppUpdateController
import com.moneytrack.appupdate.domain.AppUpdateConfig
import com.moneytrack.appupdate.domain.InstalledApp
import com.moneytrack.appupdate.domain.SoftUpdateController
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class AppUpdateModule {

    @Binds
    abstract fun bindAppUpdateConfig(impl: FirebaseAppUpdateConfig): AppUpdateConfig

    @Binds
    abstract fun bindSoftUpdateController(impl: PlayInAppUpdateController): SoftUpdateController

    companion object {
        @Provides
        @Singleton
        fun provideAppUpdateManager(@ApplicationContext context: Context): AppUpdateManager =
            AppUpdateManagerFactory.create(context)

        @Provides
        fun provideInstalledApp(): InstalledApp = InstalledApp(
            versionCode = BuildConfig.VERSION_CODE.toLong(),
            packageName = BuildConfig.APPLICATION_ID
        )
    }
}
