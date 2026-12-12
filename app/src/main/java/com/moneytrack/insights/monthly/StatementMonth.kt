// Copyright (c) 2026 shyakdas

package com.moneytrack.insights.monthly

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

/** A calendar month on the phone's own clock. [month] runs 1 to 12. */
data class StatementMonth(
    val year: Int,
    val month: Int,
) : Comparable<StatementMonth> {

    /** "2026-12": the statement's file name and storage key. */
    val key: String
        get() = String.format(Locale.ROOT, "%04d-%02d", year, month)

    val startEpochMillis: Long
        get() = calendarAtStart().timeInMillis

    val endEpochMillisExclusive: Long
        get() = next().startEpochMillis

    val daysInMonth: Int
        get() = calendarAtStart().getActualMaximum(Calendar.DAY_OF_MONTH)

    fun previous(): StatementMonth =
        if (month == 1) StatementMonth(year - 1, MONTHS_IN_YEAR) else copy(month = month - 1)

    fun next(): StatementMonth =
        if (month == MONTHS_IN_YEAR) StatementMonth(year + 1, 1) else copy(month = month + 1)

    operator fun contains(epochMillis: Long): Boolean = epochMillis in startEpochMillis until endEpochMillisExclusive

    /** "December 2026" in [locale]. */
    fun label(locale: Locale = Locale.getDefault()): String =
        SimpleDateFormat(android.text.format.DateFormat.getBestDateTimePattern(locale, "MMMMyyyy"), locale)
            .format(calendarAtStart().time)

    /** "December" in [locale]. */
    fun monthName(locale: Locale = Locale.getDefault()): String =
        SimpleDateFormat(android.text.format.DateFormat.getBestDateTimePattern(locale, "LLLL"), locale)
            .format(calendarAtStart().time)

    override fun compareTo(other: StatementMonth): Int = compareValuesBy(this, other, { it.year }, { it.month })

    private fun calendarAtStart(): Calendar = Calendar.getInstance().apply {
        clear()
        set(year, month - 1, 1, 0, 0, 0)
    }

    companion object {
        private const val MONTHS_IN_YEAR = 12

        fun of(epochMillis: Long): StatementMonth {
            val calendar = Calendar.getInstance().apply { timeInMillis = epochMillis }
            return StatementMonth(calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH) + 1)
        }

        fun fromKey(key: String): StatementMonth? {
            val parts = key.split("-")
            val year = parts.getOrNull(0)?.toIntOrNull()
            val month = parts.getOrNull(1)?.toIntOrNull()?.takeIf { it in 1..MONTHS_IN_YEAR }
            return if (year != null && month != null) StatementMonth(year, month) else null
        }

        /** The day of the month, 1 to 31, of [epochMillis] on the phone's clock. */
        fun dayOfMonth(epochMillis: Long): Int =
            Calendar.getInstance().apply { timeInMillis = epochMillis }.get(Calendar.DAY_OF_MONTH)
    }
}
