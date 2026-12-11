// Copyright (c) 2026 shyakdas

package com.moneytrack.voice.parser

/** India is UTC+05:30 all year, so the tests don't depend on the machine's own time zone. */
internal const val INDIA_OFFSET_MILLIS = 19_800_000

/** Thursday, 10 December 2026, 14:30 in India. */
internal const val THURSDAY_10_DEC_2026_1430_IST = 1_796_893_200_000L

// JUnit-style assertions on top of kotlin.test, so the same tests run on Android, JVM, iOS and the web.

internal fun assertEquals(
    expected: Any?,
    actual: Any?,
) = kotlin.test.assertEquals(expected, actual)

internal fun assertEquals(
    message: String,
    expected: Any?,
    actual: Any?,
) = kotlin.test.assertEquals(expected, actual, message)

internal fun assertEquals(
    expected: Double,
    actual: Double,
    delta: Double,
) = kotlin.test.assertEquals(expected, actual, delta)

internal fun assertEquals(
    message: String,
    expected: Double,
    actual: Double,
    delta: Double,
) = kotlin.test.assertEquals(expected, actual, delta, message)

internal fun assertNull(actual: Any?) = kotlin.test.assertNull(actual)

internal fun assertNull(
    message: String,
    actual: Any?,
) = kotlin.test.assertNull(actual, message)

internal fun assertTrue(actual: Boolean) = kotlin.test.assertTrue(actual)

internal fun assertTrue(
    message: String,
    actual: Boolean,
) = kotlin.test.assertTrue(actual, message)

internal fun assertFalse(actual: Boolean) = kotlin.test.assertFalse(actual)

internal fun assertFalse(
    message: String,
    actual: Boolean,
) = kotlin.test.assertFalse(actual, message)
