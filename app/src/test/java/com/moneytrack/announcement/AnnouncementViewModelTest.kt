// Copyright (c) 2026 shyakdas

package com.moneytrack.announcement

import com.moneytrack.announcement.domain.AnnouncementConfig
import com.moneytrack.announcement.domain.ReadAnnouncementUseCase
import com.moneytrack.announcement.presentation.AnnouncementViewModel
import com.moneytrack.testutil.MainDispatcherRule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

class AnnouncementViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val news = mapOf(AnnouncementConfig.ID to "news-1", AnnouncementConfig.MESSAGE to "Statements are here")

    private fun viewModel(config: FakeAnnouncementConfig, repository: FakeDismissedAnnouncementRepository) =
        AnnouncementViewModel(ReadAnnouncementUseCase(config), config, repository)

    @Test
    fun storedAnnouncement_showsAndSettingsAreRefreshed() {
        val config = FakeAnnouncementConfig(news)

        val viewModel = viewModel(config, FakeDismissedAnnouncementRepository())

        assertEquals("news-1", viewModel.announcement.value?.id)
        assertEquals(1, config.refreshCount)
    }

    @Test
    fun freshAnnouncement_showsAfterTheRefresh() {
        val config = FakeAnnouncementConfig(afterRefresh = { it.values.putAll(news) })

        val viewModel = viewModel(config, FakeDismissedAnnouncementRepository())

        assertEquals("Statements are here", viewModel.announcement.value?.message)
    }

    @Test
    fun closedAnnouncement_staysHidden() {
        val viewModel = viewModel(FakeAnnouncementConfig(news), FakeDismissedAnnouncementRepository("news-1"))

        assertNull(viewModel.announcement.value)
    }

    @Test
    fun newIdAfterAClosedOne_shows() {
        val viewModel = viewModel(FakeAnnouncementConfig(news), FakeDismissedAnnouncementRepository("news-0"))

        assertEquals("news-1", viewModel.announcement.value?.id)
    }

    @Test
    fun onDismiss_hidesTheBannerForGood() {
        val repository = FakeDismissedAnnouncementRepository()
        val viewModel = viewModel(FakeAnnouncementConfig(news), repository)

        viewModel.onDismiss(viewModel.announcement.value!!)

        assertNull(viewModel.announcement.value)
        assertEquals("news-1", repository.dismissedId.value)
    }
}
