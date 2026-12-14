// Copyright (c) 2026 shyakdas

package com.moneytrack.announcement

import com.moneytrack.announcement.domain.AnnouncementConfig
import com.moneytrack.announcement.domain.DismissedAnnouncementRepository
import kotlinx.coroutines.flow.MutableStateFlow

class FakeAnnouncementConfig(
    values: Map<String, String> = emptyMap(),
    private val afterRefresh: (FakeAnnouncementConfig) -> Unit = {}
) : AnnouncementConfig {
    val values = values.toMutableMap()
    var refreshCount = 0
        private set

    override suspend fun refresh() {
        refreshCount++
        afterRefresh(this)
    }

    override fun text(key: String): String = values[key].orEmpty()
}

class FakeDismissedAnnouncementRepository(dismissed: String? = null) : DismissedAnnouncementRepository {
    override val dismissedId = MutableStateFlow(dismissed)

    override suspend fun dismiss(id: String) {
        dismissedId.value = id
    }
}
