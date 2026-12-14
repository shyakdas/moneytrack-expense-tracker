// Copyright (c) 2026 shyakdas

package com.moneytrack.review.domain

/**
 * Shows Google Play's own rating sheet. Play decides whether it really appears (it caps how often) and never says
 * what the user chose.
 */
fun interface ReviewPrompter {
    /** Asks Play to show its rating sheet over the current screen. */
    fun requestReview()
}
