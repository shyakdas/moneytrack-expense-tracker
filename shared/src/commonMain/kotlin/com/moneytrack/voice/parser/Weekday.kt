// Copyright (c) 2026 shyakdas

package com.moneytrack.voice.parser

/**
 * Day-of-week numbers used by the spoken word lists: 1 is Sunday and 7 is Saturday, the same numbers
 * java.util.Calendar uses, so stored values and older tests keep their meaning on every platform.
 */
object Weekday {
    const val SUNDAY = 1
    const val MONDAY = 2
    const val TUESDAY = 3
    const val WEDNESDAY = 4
    const val THURSDAY = 5
    const val FRIDAY = 6
    const val SATURDAY = 7

    internal const val MILLIS_PER_DAY = 86_400_000L
    private const val DAYS_IN_WEEK = 7

    /** The weekday of a moment already shifted to local time. 1 January 1970 was a Thursday. */
    fun of(localEpochMillis: Long): Int {
        val day = localEpochMillis.floorDiv(MILLIS_PER_DAY)
        return ((day + THURSDAY - 1).mod(DAYS_IN_WEEK.toLong())).toInt() + 1
    }
}
