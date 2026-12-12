// Copyright (c) 2026 shyakdas

package com.moneytrack.expense.data.repository

import com.moneytrack.expense.domain.model.RepeatFrequency
import java.util.Calendar

/** When a repeating expense runs next. Shared by saving, editing and running a repeat. */
internal object RecurrenceCalculator {

    private const val MAX_STEPS = 100_000

    /**
     * The run after [fromEpochMillis]. Monthly and yearly repeats keep the day of the month of
     * [anchorEpochMillis] where the month has it, so a bill on the 31st runs on Feb 28 and then Mar 31,
     * instead of staying on the 28th for good.
     */
    fun nextRunAt(
        fromEpochMillis: Long,
        frequency: RepeatFrequency,
        anchorEpochMillis: Long = fromEpochMillis,
    ): Long {
        val calendar = Calendar.getInstance().apply { timeInMillis = fromEpochMillis }
        when (frequency) {
            RepeatFrequency.DAILY -> calendar.add(Calendar.DAY_OF_YEAR, 1)
            RepeatFrequency.WEEKLY -> calendar.add(Calendar.WEEK_OF_YEAR, 1)
            RepeatFrequency.MONTHLY -> calendar.addKeepingDay(Calendar.MONTH, anchorEpochMillis)
            RepeatFrequency.YEARLY -> calendar.addKeepingDay(Calendar.YEAR, anchorEpochMillis)
        }
        return calendar.timeInMillis
    }

    /**
     * The first run after [anchorEpochMillis] that is not earlier than [notBeforeEpochMillis]. Used when an
     * expense that already repeats is edited, so runs that were already added are not added again.
     */
    fun firstRunNotBefore(
        anchorEpochMillis: Long,
        frequency: RepeatFrequency,
        notBeforeEpochMillis: Long,
    ): Long {
        var run = nextRunAt(anchorEpochMillis, frequency, anchorEpochMillis)
        var steps = 0
        while (run < notBeforeEpochMillis && steps < MAX_STEPS) {
            run = nextRunAt(run, frequency, anchorEpochMillis)
            steps++
        }
        return run
    }

    private fun Calendar.addKeepingDay(field: Int, anchorEpochMillis: Long) {
        add(field, 1)
        val anchorDay = Calendar.getInstance().apply { timeInMillis = anchorEpochMillis }
            .get(Calendar.DAY_OF_MONTH)
        set(Calendar.DAY_OF_MONTH, minOf(anchorDay, getActualMaximum(Calendar.DAY_OF_MONTH)))
    }
}
