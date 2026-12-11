// Copyright (c) 2026 shyakdas

package com.moneytrack.voice.parser

import kotlin.test.Test

class WeekdayTest {

    @Test
    fun of_knownDates() {
        assertEquals(Weekday.THURSDAY, Weekday.of(0L))
        assertEquals(Weekday.THURSDAY, Weekday.of(THURSDAY_10_DEC_2026_1430_IST + INDIA_OFFSET_MILLIS))
        // 13 December 2026, launch day, is a Sunday.
        assertEquals(Weekday.SUNDAY, Weekday.of(THURSDAY_10_DEC_2026_1430_IST + INDIA_OFFSET_MILLIS + 3 * DAY))
        // Before 1970 still works: 31 December 1969 was a Wednesday.
        assertEquals(Weekday.WEDNESDAY, Weekday.of(-1L))
    }

    @Test
    fun localZoneOffset_isAWholeNumberOfMinutesWithinADay() {
        val offset = localZoneOffsetMillis(THURSDAY_10_DEC_2026_1430_IST)
        assertTrue(offset % 60_000 == 0)
        assertTrue(offset in -14 * HOUR..14 * HOUR)
    }

    @Test
    fun parser_usesTheZoneItIsGiven() {
        // 20:00 UTC on Thursday is already Friday 01:30 in India, so "Thursday" means a week ago there.
        val utcEvening = 1_796_932_800_000L
        val sentence = "100 for food on friday"
        val inIndia = VoiceExpenseParser { INDIA_OFFSET_MILLIS }.parse(sentence, listOf("Food"), utcEvening)
        val inLondon = VoiceExpenseParser { 0 }.parse(sentence, listOf("Food"), utcEvening)
        assertEquals(7, ((utcEvening - inIndia.occurredAtEpochMillis) / DAY).toInt())
        assertEquals(6, ((utcEvening - inLondon.occurredAtEpochMillis) / DAY).toInt())
    }

    private companion object {
        const val DAY = 86_400_000L
        const val HOUR = 3_600_000
    }
}
