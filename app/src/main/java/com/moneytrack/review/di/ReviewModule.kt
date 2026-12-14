// Copyright (c) 2026 shyakdas

package com.moneytrack.review.di

import android.content.Context
import com.google.android.play.core.review.ReviewManager
import com.google.android.play.core.review.ReviewManagerFactory
import com.moneytrack.data.local.appDataStore
import com.moneytrack.review.data.FirebaseReviewConfig
import com.moneytrack.review.data.PlayReviewPrompter
import com.moneytrack.review.data.ReviewHistoryPreferencesDataSource
import com.moneytrack.review.data.ReviewMomentsTracker
import com.moneytrack.review.domain.ReviewConfig
import com.moneytrack.review.domain.ReviewHistoryRepository
import com.moneytrack.review.domain.ReviewMoments
import com.moneytrack.review.domain.ReviewPrompter
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class ReviewModule {

    @Binds
    abstract fun bindReviewPrompter(prompter: PlayReviewPrompter): ReviewPrompter

    @Binds
    abstract fun bindReviewConfig(config: FirebaseReviewConfig): ReviewConfig

    @Binds
    abstract fun bindReviewMoments(tracker: ReviewMomentsTracker): ReviewMoments

    companion object {
        @Provides
        @Singleton
        fun provideReviewManager(@ApplicationContext context: Context): ReviewManager =
            ReviewManagerFactory.create(context)

        @Provides
        @Singleton
        fun provideReviewHistoryRepository(@ApplicationContext context: Context): ReviewHistoryRepository =
            ReviewHistoryPreferencesDataSource(context.appDataStore)
    }
}
