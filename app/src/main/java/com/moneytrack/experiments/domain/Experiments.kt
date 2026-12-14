// Copyright (c) 2026 shyakdas

package com.moneytrack.experiments.domain

/**
 * Every experiment the app knows. Empty until the first real test: add an [Experiment] here, read it with
 * [ExperimentAssignments.variant] where the UI branches, then start the test in the Firebase console
 * (docs/ab-testing.md). Remove it once a variant wins and ship that variant as plain code.
 */
object Experiments {
    val all: List<Experiment> = emptyList()
}
