// Copyright (c) 2026 shyakdas

package com.moneytrack

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ExampleInstrumentedTest {
    @Test
    fun useAppContext() {
        // The dev build adds a ".dev" suffix, so only the base package is fixed.
        val packageName = InstrumentationRegistry.getInstrumentation().targetContext.packageName
        assertTrue(packageName, packageName.startsWith("io.github.shyakdas.moneytrack"))
    }
}
