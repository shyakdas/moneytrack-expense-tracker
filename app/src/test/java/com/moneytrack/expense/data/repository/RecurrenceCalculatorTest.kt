// Copyright (c) 2026 shyakdas

package com.moneytrack.expense.data.repository

import com.moneytrack.expense.domain.model.RepeatFrequency
import java.util.Calendar
import org.junit.Assert.assertEquals
import org.junit.Test

class RecurrenceCalculatorTest {

    @Test
    fun daily_weekly_monthly_yearly_moveByOnePeriod() {
        val start = date(2026, Calendar.MARCH, 10)

        assertEquals(date(2026, Calendar.MARCH, 11), RecurrenceCalculator.nextRunAt(start, RepeatFrequency.DAILY))
        assertEquals(date(2026, Calendar.MARCH, 17), RecurrenceCalculator.nextRunAt(start, RepeatFrequency.WEEKLY))
        assertEquals(date(2026, Calendar.APRIL, 10), RecurrenceCalculator.nextRunAt(start, RepeatFrequency.MONTHLY))
        assertEquals(date(2027, Calendar.MARCH, 10), RecurrenceCalculator.nextRunAt(start, RepeatFrequency.YEARLY))
    }

    @Test
    fun daily_crossesMonthAndYearEnds() {
        assertEquals(
            date(2027, Calendar.JANUARY, 1),
            RecurrenceCalculator.nextRunAt(date(2026, Calendar.DECEMBER, 31), RepeatFrequency.DAILY),
        )
    }

    @Test
    fun monthlyOnThe31st_landsOnTheLastDayOfShortMonths_andGoesBackToThe31st() {
        val anchor = date(2027, Calendar.JANUARY, 31)

        val february = RecurrenceCalculator.nextRunAt(anchor, RepeatFrequency.MONTHLY, anchor)
        val march = RecurrenceCalculator.nextRunAt(february, RepeatFrequency.MONTHLY, anchor)
        val april = RecurrenceCalculator.nextRunAt(march, RepeatFrequency.MONTHLY, anchor)

        assertEquals(date(2027, Calendar.FEBRUARY, 28), february)
        assertEquals(date(2027, Calendar.MARCH, 31), march)
        assertEquals(date(2027, Calendar.APRIL, 30), april)
    }

    @Test
    fun monthlyOnThe30th_keepsTheLeapDayInFebruary() {
        val anchor = date(2027, Calendar.DECEMBER, 30)

        val january = RecurrenceCalculator.nextRunAt(anchor, RepeatFrequency.MONTHLY, anchor)
        val february = RecurrenceCalculator.nextRunAt(january, RepeatFrequency.MONTHLY, anchor)
        val march = RecurrenceCalculator.nextRunAt(february, RepeatFrequency.MONTHLY, anchor)

        assertEquals(date(2028, Calendar.JANUARY, 30), january)
        assertEquals(date(2028, Calendar.FEBRUARY, 29), february)
        assertEquals(date(2028, Calendar.MARCH, 30), march)
    }

    @Test
    fun yearlyOnLeapDay_usesFeb28_thenFeb29InTheNextLeapYear() {
        val anchor = date(2028, Calendar.FEBRUARY, 29)

        val y2029 = RecurrenceCalculator.nextRunAt(anchor, RepeatFrequency.YEARLY, anchor)
        val y2030 = RecurrenceCalculator.nextRunAt(y2029, RepeatFrequency.YEARLY, anchor)
        val y2031 = RecurrenceCalculator.nextRunAt(y2030, RepeatFrequency.YEARLY, anchor)
        val y2032 = RecurrenceCalculator.nextRunAt(y2031, RepeatFrequency.YEARLY, anchor)

        assertEquals(date(2029, Calendar.FEBRUARY, 28), y2029)
        assertEquals(date(2032, Calendar.FEBRUARY, 29), y2032)
    }

    @Test
    fun firstRunNotBefore_skipsRunsThatAlreadyHappened() {
        val anchor = date(2026, Calendar.JANUARY, 15)

        val next = RecurrenceCalculator.firstRunNotBefore(
            anchorEpochMillis = anchor,
            frequency = RepeatFrequency.MONTHLY,
            notBeforeEpochMillis = date(2026, Calendar.JUNE, 20),
        )

        assertEquals(date(2026, Calendar.JULY, 15), next)
    }

    @Test
    fun firstRunNotBefore_includesARunExactlyOnTheBoundary_andNeverReturnsTheAnchorItself() {
        val anchor = date(2026, Calendar.JANUARY, 15)

        assertEquals(
            date(2026, Calendar.JUNE, 15),
            RecurrenceCalculator.firstRunNotBefore(anchor, RepeatFrequency.MONTHLY, date(2026, Calendar.JUNE, 15)),
        )
        assertEquals(
            date(2026, Calendar.FEBRUARY, 15),
            RecurrenceCalculator.firstRunNotBefore(anchor, RepeatFrequency.MONTHLY, anchor),
        )
    }

    private fun date(year: Int, month: Int, day: Int): Long = Calendar.getInstance().apply {
        clear()
        set(year, month, day, 9, 30)
    }.timeInMillis
}
