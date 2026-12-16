// Copyright (c) 2026 shyakdas

package com.moneytrack.performance

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PerformanceMonitorTest {

    @Test
    fun measure_startsAndStopsAroundTheWork() {
        val trace = RecordingTrace()

        val result = trace.measure {
            trace.events += "work"
            42
        }

        assertEquals(42, result)
        assertEquals(listOf("start", "work", "stop"), trace.events)
    }

    @Test
    fun measure_stopsEvenWhenTheWorkFails() {
        val trace = RecordingTrace()

        runCatching { trace.measure { error("scan failed") } }

        assertEquals(listOf("start", "stop"), trace.events)
    }

    @Test
    fun firebaseMonitor_withoutFirebase_measuresNothingAndDoesNotThrow() {
        val trace = FirebasePerformanceMonitor.createTrace(TraceName.RECEIPT_READ)

        val result = trace.measure { it.putMetric(TraceKey.AMOUNT_FOUND, 1) }
        FirebasePerformanceMonitor.setCollectionEnabled(false)

        assertTrue(result == Unit)
    }

    private class RecordingTrace : PerformanceTrace {
        val events = mutableListOf<String>()

        override fun start() {
            events += "start"
        }

        override fun putMetric(name: String, value: Long) {
            events += "$name=$value"
        }

        override fun putAttribute(name: String, value: String) {
            events += "$name=$value"
        }

        override fun stop() {
            events += "stop"
        }
    }
}
