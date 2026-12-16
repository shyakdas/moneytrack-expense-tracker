// Copyright (c) 2026 shyakdas

package com.moneytrack.announcement

import com.moneytrack.announcement.domain.Announcement
import com.moneytrack.announcement.domain.AnnouncementConfig
import com.moneytrack.announcement.domain.AnnouncementLevel
import com.moneytrack.announcement.domain.AnnouncementLink
import com.moneytrack.announcement.domain.ReadAnnouncementUseCase
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ReadAnnouncementUseCaseTest {

    private fun read(vararg values: Pair<String, String>) =
        ReadAnnouncementUseCase(FakeAnnouncementConfig(values.toMap()))()

    @Test
    fun nothingPublished_showsNothing() {
        assertNull(read())
    }

    @Test
    fun idOrMessageMissing_showsNothing() {
        assertNull(read(AnnouncementConfig.ID to "news-1"))
        assertNull(read(AnnouncementConfig.MESSAGE to "Hello"))
        assertNull(read(AnnouncementConfig.ID to "  ", AnnouncementConfig.MESSAGE to "Hello"))
    }

    @Test
    fun plainAnnouncement_isAnInfoWithoutLink() {
        assertEquals(
            Announcement(id = "news-1", message = "Hello"),
            read(AnnouncementConfig.ID to " news-1 ", AnnouncementConfig.MESSAGE to " Hello ")
        )
    }

    @Test
    fun warningLevel_isReadInAnyCase() {
        val announcement = read(
            AnnouncementConfig.ID to "outage",
            AnnouncementConfig.MESSAGE to "Slow today",
            AnnouncementConfig.LEVEL to "WARNING"
        )
        assertEquals(AnnouncementLevel.WARNING, announcement?.level)
    }

    @Test
    fun unknownLevel_fallsBackToInfo() {
        val announcement = read(
            AnnouncementConfig.ID to "news",
            AnnouncementConfig.MESSAGE to "Hi",
            AnnouncementConfig.LEVEL to "urgent"
        )
        assertEquals(AnnouncementLevel.INFO, announcement?.level)
    }

    @Test
    fun httpsLink_isKeptWithItsLabel() {
        val announcement = read(
            AnnouncementConfig.ID to "news",
            AnnouncementConfig.MESSAGE to "Hi",
            AnnouncementConfig.LINK_URL to "https://shyakdas.github.io/moneytrack/",
            AnnouncementConfig.LINK_LABEL to "See what's new"
        )
        assertEquals(AnnouncementLink("https://shyakdas.github.io/moneytrack/", "See what's new"), announcement?.link)
    }

    @Test
    fun linkWithoutLabel_usesTheBannersOwnText() {
        val announcement = read(
            AnnouncementConfig.ID to "news",
            AnnouncementConfig.MESSAGE to "Hi",
            AnnouncementConfig.LINK_URL to "https://example.com"
        )
        assertNull(announcement?.link?.label)
    }

    @Test
    fun nonHttpsLink_isDropped() {
        listOf("http://example.com", "javascript:alert(1)", "https://", "example.com").forEach { url ->
            val announcement = read(
                AnnouncementConfig.ID to "news",
                AnnouncementConfig.MESSAGE to "Hi",
                AnnouncementConfig.LINK_URL to url
            )
            assertNull(url, announcement?.link)
        }
    }
}
