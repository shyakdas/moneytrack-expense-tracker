// Copyright (c) 2026 shyakdas

package com.moneytrack.review

import com.moneytrack.review.domain.AskForReviewUseCase
import com.moneytrack.review.domain.ReviewConfig
import com.moneytrack.review.domain.ReviewHistory
import com.moneytrack.review.domain.ReviewHistoryRepository
import com.moneytrack.review.domain.ReviewPromptPolicy
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AskForReviewUseCaseTest {

    private val history = FakeReviewHistory()
    private val config = FakeReviewConfig()
    private var prompts = 0
    private var now = 0L
    private val errors = mutableListOf<Throwable>()

    private val askForReview = AskForReviewUseCase(
        history = history,
        prompter = { prompts++ },
        config = config,
        currentTimeMillis = { now },
        promptDelayMillis = 1_200L,
        logError = { errors += it }
    )

    @Test
    fun prompts_onceTheRulesAreMet() = runTest {
        saveOnFirstDayThenNextDay(savesOnFirstDay = 4)

        assertEquals(1, prompts)
        assertEquals(now, history.current.lastPromptAtMillis)
    }

    @Test
    fun doesNotPrompt_beforeEnoughSaves() = runTest {
        saveOnFirstDayThenNextDay(savesOnFirstDay = 2)

        assertEquals(0, prompts)
        assertNull(history.current.lastPromptAtMillis)
    }

    @Test
    fun doesNotPrompt_whenTurnedOffRemotely() = runTest {
        config.enabled = false

        saveOnFirstDayThenNextDay(savesOnFirstDay = 10)

        assertEquals(0, prompts)
    }

    @Test
    fun followsTheRemoteMinimum() = runTest {
        config.minSaved = 2

        saveOnFirstDayThenNextDay(savesOnFirstDay = 1)

        assertEquals(1, prompts)
    }

    @Test
    fun aStorageError_isLoggedAndNotThrown() = runTest {
        history.failNext = true

        askForReview()

        assertEquals(1, errors.size)
        assertEquals(0, prompts)
    }

    private suspend fun saveOnFirstDayThenNextDay(savesOnFirstDay: Int) {
        repeat(savesOnFirstDay) { askForReview() }
        now += ReviewPromptPolicy.MIN_USE_MILLIS
        askForReview()
    }

    private class FakeReviewHistory : ReviewHistoryRepository {
        var current = ReviewHistory()
        var failNext = false

        override suspend fun recordSave(nowMillis: Long): ReviewHistory {
            if (failNext) {
                failNext = false
                error("disk full")
            }
            current = current.copy(
                savedExpenses = current.savedExpenses + 1,
                firstSaveAtMillis = current.firstSaveAtMillis ?: nowMillis
            )
            return current
        }

        override suspend fun markPrompted(nowMillis: Long) {
            current = current.copy(lastPromptAtMillis = nowMillis)
        }
    }

    private class FakeReviewConfig : ReviewConfig {
        var enabled = true
        var minSaved = ReviewConfig.DEFAULT_MIN_SAVED_EXPENSES

        override fun isEnabled() = enabled

        override fun minSavedExpenses() = minSaved
    }
}
