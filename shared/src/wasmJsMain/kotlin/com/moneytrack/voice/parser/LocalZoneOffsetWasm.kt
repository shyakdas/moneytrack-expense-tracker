// Copyright (c) 2026 shyakdas

package com.moneytrack.voice.parser

private const val MILLIS_PER_MINUTE = 60_000

/** JavaScript reports minutes *behind* UTC (India is -330), so the sign flips. */
@Suppress("UnusedParameter")
private fun browserOffsetMinutes(epochMillis: Double): Int = js("new Date(epochMillis).getTimezoneOffset()")

actual fun localZoneOffsetMillis(epochMillis: Long): Int =
    -browserOffsetMinutes(epochMillis.toDouble()) * MILLIS_PER_MINUTE
