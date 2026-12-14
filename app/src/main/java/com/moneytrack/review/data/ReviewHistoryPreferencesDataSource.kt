// Copyright (c) 2026 shyakdas

package com.moneytrack.review.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import com.moneytrack.review.domain.ReviewHistory
import com.moneytrack.review.domain.ReviewHistoryRepository

/** Keeps the review prompt history in the app's settings DataStore. */
class ReviewHistoryPreferencesDataSource(private val dataStore: DataStore<Preferences>) : ReviewHistoryRepository {

    override suspend fun recordSave(nowMillis: Long): ReviewHistory {
        var history = ReviewHistory()
        dataStore.edit { preferences ->
            val savedExpenses = (preferences[SAVED_EXPENSES_KEY] ?: 0) + 1
            val firstSave = preferences[FIRST_SAVE_KEY] ?: nowMillis
            preferences[SAVED_EXPENSES_KEY] = savedExpenses
            preferences[FIRST_SAVE_KEY] = firstSave
            history = ReviewHistory(savedExpenses, firstSave, preferences[LAST_PROMPT_KEY])
        }
        return history
    }

    override suspend fun markPrompted(nowMillis: Long) {
        dataStore.edit { preferences -> preferences[LAST_PROMPT_KEY] = nowMillis }
    }

    private companion object {
        val SAVED_EXPENSES_KEY = intPreferencesKey("review_saved_expenses")
        val FIRST_SAVE_KEY = longPreferencesKey("review_first_save_at")
        val LAST_PROMPT_KEY = longPreferencesKey("review_last_prompt_at")
    }
}
