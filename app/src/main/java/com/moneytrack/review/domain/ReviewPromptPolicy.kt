// Copyright (c) 2026 shyakdas

package com.moneytrack.review.domain

/**
 * When to ask for a rating: only after the user has saved a few expenses, has used the app on more than one day,
 * and has not been asked in the last four months. Google Play adds its own quota on top, so this only decides when
 * asking makes sense.
 */
object ReviewPromptPolicy {
    const val MIN_USE_MILLIS = 24L * 60 * 60 * 1000
    const val MIN_GAP_MILLIS = 120L * 24 * 60 * 60 * 1000

    fun shouldAsk(history: ReviewHistory, nowMillis: Long, minSavedExpenses: Long): Boolean {
        val firstSave = history.firstSaveAtMillis
        val lastPrompt = history.lastPromptAtMillis
        return firstSave != null &&
            history.savedExpenses >= minSavedExpenses &&
            nowMillis - firstSave >= MIN_USE_MILLIS &&
            (lastPrompt == null || nowMillis - lastPrompt >= MIN_GAP_MILLIS)
    }
}
