// Copyright (c) 2026 shyakdas

package com.moneytrack.experiments.di

import com.moneytrack.experiments.data.FirebaseExperimentConfig
import com.moneytrack.experiments.data.FirebaseExposureLogger
import com.moneytrack.experiments.domain.ExperimentConfig
import com.moneytrack.experiments.domain.ExposureLogger
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class ExperimentsModule {

    @Binds
    abstract fun bindExperimentConfig(config: FirebaseExperimentConfig): ExperimentConfig

    @Binds
    abstract fun bindExposureLogger(logger: FirebaseExposureLogger): ExposureLogger
}
