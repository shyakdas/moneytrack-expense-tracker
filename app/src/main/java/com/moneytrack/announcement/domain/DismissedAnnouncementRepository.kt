// Copyright (c) 2026 shyakdas

package com.moneytrack.announcement.domain

import kotlinx.coroutines.flow.Flow

/** Remembers the last announcement the user closed, so it doesn't come back. */
interface DismissedAnnouncementRepository {
    val dismissedId: Flow<String?>

    suspend fun dismiss(id: String)
}
