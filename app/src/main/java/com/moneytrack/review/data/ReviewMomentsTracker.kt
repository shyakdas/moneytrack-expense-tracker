// Copyright (c) 2026 shyakdas

package com.moneytrack.review.data

import com.moneytrack.review.domain.AskForReviewUseCase
import com.moneytrack.review.domain.ReviewMoments
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Runs [AskForReviewUseCase] outside the screen's ViewModel, because saving an expense closes the screen and would
 * otherwise cancel the prompt before it appears.
 */
@Singleton
class ReviewMomentsTracker @Inject constructor(private val askForReview: AskForReviewUseCase) : ReviewMoments {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    override fun onExpenseSaved() {
        scope.launch { askForReview() }
    }
}
