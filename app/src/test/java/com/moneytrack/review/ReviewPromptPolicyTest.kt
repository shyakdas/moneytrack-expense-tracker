// Copyright (c) 2026 shyakdas

package com.moneytrack.review

import com.moneytrack.review.domain.ReviewHistory
import com.moneytrack.review.domain.ReviewPromptPolicy
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ReviewPromptPolicyTest {

    private val firstSave = 1_000_000L
    private val aDayLater = firstSave + ReviewPromptPolicy.MIN_USE_MILLIS

    @Test
    fun asks_afterEnoughSavesOnASecondDay() {
        val history = ReviewHistory(savedExpenses = 5, firstSaveAtMillis = firstSave)

        assertTrue(ReviewPromptPolicy.shouldAsk(history, aDayLater, minSavedExpenses = 5))
    }

    @Test
    fun waits_untilEnoughExpensesAreSaved() {
        val history = ReviewHistory(savedExpenses = 4, firstSaveAtMillis = firstSave)

        assertFalse(ReviewPromptPolicy.shouldAsk(history, aDayLater, minSavedExpenses = 5))
    }

    @Test
    fun waits_onTheFirstDay() {
        val history = ReviewHistory(savedExpenses = 20, firstSaveAtMillis = firstSave)

        assertFalse(ReviewPromptPolicy.shouldAsk(history, aDayLater - 1, minSavedExpenses = 5))
    }

    @Test
    fun waits_fourMonthsAfterTheLastPrompt() {
        val history = ReviewHistory(savedExpenses = 20, firstSaveAtMillis = firstSave, lastPromptAtMillis = aDayLater)
        val justBefore = aDayLater + ReviewPromptPolicy.MIN_GAP_MILLIS - 1

        assertFalse(ReviewPromptPolicy.shouldAsk(history, justBefore, minSavedExpenses = 5))
        assertTrue(ReviewPromptPolicy.shouldAsk(history, justBefore + 1, minSavedExpenses = 5))
    }
}
