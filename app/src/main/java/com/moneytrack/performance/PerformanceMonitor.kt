// Copyright (c) 2026 shyakdas

package com.moneytrack.performance

/**
 * Times slow work on the device with Firebase Performance Monitoring. App start, screen rendering and frozen frames
 * are measured on their own; this is for custom traces. Never put amounts, notes, shop names or any other text the
 * user typed or scanned in a trace name, metric or attribute.
 */
interface PerformanceMonitor {
    /** A trace that is not running yet: call [PerformanceTrace.start], or use [measure]. */
    fun createTrace(name: String): PerformanceTrace

    fun setCollectionEnabled(enabled: Boolean)
}

/** One timed piece of work, with optional counts ([putMetric]) and labels ([putAttribute]). */
interface PerformanceTrace {
    fun start()

    fun putMetric(name: String, value: Long)

    fun putAttribute(name: String, value: String)

    fun stop()
}

/** Starts this trace, runs [block] and stops the trace, even when [block] throws. */
inline fun <T> PerformanceTrace.measure(block: (PerformanceTrace) -> T): T {
    start()
    try {
        return block(this)
    } finally {
        stop()
    }
}

/** Measures nothing. Used in tests and wherever Firebase isn't set up. */
object NoOpPerformanceMonitor : PerformanceMonitor {
    override fun createTrace(name: String): PerformanceTrace = NoOpPerformanceTrace

    override fun setCollectionEnabled(enabled: Boolean) = Unit
}

private object NoOpPerformanceTrace : PerformanceTrace {
    override fun start() = Unit

    override fun putMetric(name: String, value: Long) = Unit

    override fun putAttribute(name: String, value: String) = Unit

    override fun stop() = Unit
}

/** Custom trace names, as they appear in the Firebase console. */
object TraceName {
    /** Copying a scanned receipt and reading its text on the device (ML Kit). */
    const val RECEIPT_READ = "receipt_read"

    /** Writing any missing monthly statement PDFs. */
    const val STATEMENTS_CATCH_UP = "statements_catch_up"

    /** Building a CSV or PDF export of transactions. */
    const val EXPORT_BUILD = "export_build"
}

/** Custom metric and attribute names. */
object TraceKey {
    /** 1 when the receipt's total was found, 0 when not. */
    const val AMOUNT_FOUND = "amount_found"

    /** 1 when the Hindi (Devanagari) reader had to run after the Latin one. */
    const val DEVANAGARI_PASS = "devanagari_pass"

    /** How many statement PDFs were written. */
    const val STATEMENTS_WRITTEN = "statements_written"

    /** How many transactions went into an export. */
    const val TRANSACTIONS = "transactions"

    /** csv or pdf. */
    const val FORMAT = "format"
}
