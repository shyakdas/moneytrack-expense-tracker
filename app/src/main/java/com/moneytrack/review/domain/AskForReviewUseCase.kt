// Copyright (c) 2026 shyakdas

package com.moneytrack.review.domain

import android.util.Log
import com.moneytrack.analytics.AnalyticsTracker
import com.moneytrack.analytics.Events
import com.moneytrack.crash.FirebaseCrashReporter
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.delay

/**
 * Counts saved expenses and, when [ReviewPromptPolicy] says so, asks Play for a rating a moment after the save, so the
 * user sees the expense on the list first. Remote Config can turn it off (`review_prompt_enabled`) or change how many
 * saves come first (`review_prompt_min_saved_expenses`).
 */
@Suppress("LongParameterList")
class AskForReviewUseCase(
    private val history: ReviewHistoryRepository,
    private val prompter: ReviewPrompter,
    private val config: ReviewConfig,
    private val currentTimeMillis: () -> Long,
    private val promptDelayMillis: Long,
    private val logError: (Throwable) -> Unit,
    private val onAsked: (savedExpenses: Int) -> Unit = {}
) {
    @Inject
    constructor(
        history: ReviewHistoryRepository,
        prompter: ReviewPrompter,
        config: ReviewConfig,
        analytics: AnalyticsTracker
    ) : this(
        history = history,
        prompter = prompter,
        config = config,
        currentTimeMillis = System::currentTimeMillis,
        promptDelayMillis = DEFAULT_PROMPT_DELAY_MILLIS,
        logError = { error ->
            Log.w(LOG_TAG, "Could not decide on a review prompt", error)
            FirebaseCrashReporter.recordNonFatal(error, where = "review_prompt")
        },
        onAsked = { savedExpenses -> analytics.logEvent(Events.reviewPromptRequested(savedExpenses)) }
    )

    @Suppress("TooGenericExceptionCaught")
    suspend operator fun invoke() {
        try {
            val updated = history.recordSave(currentTimeMillis())
            if (config.isEnabled() &&
                ReviewPromptPolicy.shouldAsk(updated, currentTimeMillis(), config.minSavedExpenses())
            ) {
                delay(promptDelayMillis)
                history.markPrompted(currentTimeMillis())
                prompter.requestReview()
                onAsked(updated.savedExpenses)
            }
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            // A review prompt is never worth breaking a save for.
            logError(exception)
        }
    }

    private companion object {
        const val LOG_TAG = "ReviewPrompt"
        const val DEFAULT_PROMPT_DELAY_MILLIS = 1_200L
    }
}
