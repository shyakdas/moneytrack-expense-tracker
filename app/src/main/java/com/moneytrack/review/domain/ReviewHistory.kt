// Copyright (c) 2026 shyakdas

package com.moneytrack.review.domain

/** What the review rules need to know, kept on the device only. */
data class ReviewHistory(
    val savedExpenses: Int = 0,
    val firstSaveAtMillis: Long? = null,
    val lastPromptAtMillis: Long? = null
)

interface ReviewHistoryRepository {
    /** Counts one more saved expense and returns the updated history. */
    suspend fun recordSave(nowMillis: Long): ReviewHistory

    /** Remembers that the rating sheet was requested. */
    suspend fun markPrompted(nowMillis: Long)
}
