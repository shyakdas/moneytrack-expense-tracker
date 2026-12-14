// Copyright (c) 2026 shyakdas

package com.moneytrack.experiments

import com.moneytrack.experiments.data.FirebaseExposureLogger
import com.moneytrack.experiments.domain.Experiment
import com.moneytrack.experiments.domain.ExperimentAssignments
import com.moneytrack.experiments.domain.ExposureLogger
import org.junit.Assert.assertEquals
import org.junit.Test

class ExperimentAssignmentsTest {

    private val experiment = Experiment("home_tips", listOf("control", "tips"))
    private val values = mutableMapOf<String, String>()
    private val exposures = mutableListOf<Pair<String, String>>()
    private val logger = ExposureLogger { name, variant -> exposures += name to variant }
    private val assignments = ExperimentAssignments(config = { values[it] }, exposures = logger)

    @Test
    fun nothingPublished_givesTheControl() {
        assertEquals("control", assignments.variant(experiment))
    }

    @Test
    fun publishedVariant_isUsedAfterTrimming() {
        values["home_tips"] = " tips "

        assertEquals("tips", assignments.variant(experiment))
    }

    @Test
    fun unknownValue_fallsBackToTheControl() {
        values["home_tips"] = "something_else"

        assertEquals("control", assignments.variant(experiment))
    }

    @Test
    fun exposure_isLoggedOncePerLaunch() {
        values["home_tips"] = "tips"

        assignments.variant(experiment)
        assignments.variant(experiment)

        assertEquals(listOf("home_tips" to "tips"), exposures)
    }

    @Test
    fun userPropertyName_staysWithinFirebasesLimit() {
        assertEquals("exp_home_tips", FirebaseExposureLogger.userPropertyName("home_tips"))
        assertEquals(24, FirebaseExposureLogger.userPropertyName("a_very_long_experiment_key_name").length)
    }
}
