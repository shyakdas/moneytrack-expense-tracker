// Copyright (c) 2026 shyakdas

package com.moneytrack.experiments

import com.moneytrack.experiments.domain.Experiment
import com.moneytrack.experiments.domain.Experiments
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class ExperimentTest {

    @Test
    fun control_isTheFirstVariant() {
        assertEquals("control", Experiment("home_tips", listOf("control", "tips")).control)
    }

    @Test
    fun badKeysAndVariants_areRejected() {
        assertThrows(IllegalArgumentException::class.java) { Experiment("Home-Tips", listOf("a")) }
        assertThrows(IllegalArgumentException::class.java) { Experiment("home_tips", emptyList()) }
        assertThrows(IllegalArgumentException::class.java) { Experiment("home_tips", listOf("a", "a")) }
    }

    @Test
    fun knownExperiments_haveUniqueKeys() {
        val keys = Experiments.all.map { it.key }
        assertTrue(keys.toSet().size == keys.size)
    }
}
