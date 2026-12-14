// Copyright (c) 2026 shyakdas

package com.moneytrack.experiments.domain

import javax.inject.Inject
import javax.inject.Singleton

/**
 * Tells which variant of an [Experiment] this install is in, and logs `experiment_exposure` the first time each
 * experiment is read in a launch, so reports count only people who actually saw a variant. Read it where the UI
 * branches, not up front.
 */
@Singleton
class ExperimentAssignments @Inject constructor(
    private val config: ExperimentConfig,
    private val exposures: ExposureLogger
) {
    private val exposed = mutableSetOf<String>()

    fun variant(experiment: Experiment): String {
        val value = config.value(experiment.key)?.trim()
        val variant = value?.takeIf { it in experiment.variants } ?: experiment.control
        val firstRead = synchronized(exposed) { exposed.add(experiment.key) }
        if (firstRead) exposures.logExposure(experiment = experiment.key, variant = variant)
        return variant
    }
}
