// Copyright (c) 2026 shyakdas

package com.moneytrack.review.domain

/** Remote switches for the review prompt, so it can be turned off or tuned without a release. */
interface ReviewConfig {
    /** `review_prompt_enabled`; on when the key isn't set. */
    fun isEnabled(): Boolean

    /** `review_prompt_min_saved_expenses`; [DEFAULT_MIN_SAVED_EXPENSES] when the key isn't set. */
    fun minSavedExpenses(): Long

    companion object {
        const val DEFAULT_MIN_SAVED_EXPENSES = 5L
    }
}
