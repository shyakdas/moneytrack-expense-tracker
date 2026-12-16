// Copyright (c) 2026 shyakdas

package com.moneytrack.experiments.domain

/** Where an experiment's variant comes from (Remote Config, set by Firebase A/B Testing). */
fun interface ExperimentConfig {
    /** The value Remote Config holds for [key], or null when it was never published. */
    fun value(key: String): String?
}

/** Reports which variant someone saw, so A/B Testing can count only exposed people. */
fun interface ExposureLogger {
    fun logExposure(experiment: String, variant: String)
}
