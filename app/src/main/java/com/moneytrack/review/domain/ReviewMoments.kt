// Copyright (c) 2026 shyakdas

package com.moneytrack.review.domain

/** Happy moments that may lead to a review prompt. ViewModels report them; the rules live elsewhere. */
fun interface ReviewMoments {
    /** A new expense was saved. Returns at once; any prompt comes a moment later. */
    fun onExpenseSaved()
}

/** Ignores every moment. The default in ViewModels, so tests and previews never prompt. */
val NoReviewMoments = ReviewMoments {}
