// Copyright (c) 2026 shyakdas

package com.moneytrack.performance

import com.google.firebase.perf.FirebasePerformance
import com.google.firebase.perf.metrics.Trace

/**
 * Firebase Performance Monitoring. Every call is guarded, so a build or test without Firebase measures nothing
 * instead of crashing, and a trace never gets in the way of the work it times.
 */
object FirebasePerformanceMonitor : PerformanceMonitor {

    private val performance: FirebasePerformance? by lazy {
        runCatching { FirebasePerformance.getInstance() }.getOrNull()
    }

    override fun createTrace(name: String): PerformanceTrace =
        performance?.let { firebase -> runCatching { FirebaseTrace(firebase.newTrace(name)) }.getOrNull() }
            ?: NoOpPerformanceMonitor.createTrace(name)

    override fun setCollectionEnabled(enabled: Boolean) {
        runCatching { performance?.isPerformanceCollectionEnabled = enabled }
    }
}

private class FirebaseTrace(private val trace: Trace) : PerformanceTrace {
    override fun start() {
        runCatching { trace.start() }
    }

    override fun putMetric(name: String, value: Long) {
        runCatching { trace.putMetric(name, value) }
    }

    override fun putAttribute(name: String, value: String) {
        runCatching { trace.putAttribute(name, value) }
    }

    override fun stop() {
        runCatching { trace.stop() }
    }
}
