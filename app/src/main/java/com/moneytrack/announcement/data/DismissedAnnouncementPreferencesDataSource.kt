// Copyright (c) 2026 shyakdas

package com.moneytrack.announcement.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.moneytrack.announcement.domain.DismissedAnnouncementRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** Keeps the id of the last closed announcement in the app's settings DataStore. */
class DismissedAnnouncementPreferencesDataSource(private val dataStore: DataStore<Preferences>) :
    DismissedAnnouncementRepository {

    override val dismissedId: Flow<String?> = dataStore.data.map { preferences -> preferences[DISMISSED_ID_KEY] }

    override suspend fun dismiss(id: String) {
        dataStore.edit { preferences -> preferences[DISMISSED_ID_KEY] = id }
    }

    private companion object {
        val DISMISSED_ID_KEY = stringPreferencesKey("announcement_dismissed_id")
    }
}
