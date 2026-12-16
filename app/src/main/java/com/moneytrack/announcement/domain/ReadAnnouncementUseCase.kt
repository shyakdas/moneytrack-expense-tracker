// Copyright (c) 2026 shyakdas

package com.moneytrack.announcement.domain

import javax.inject.Inject

/**
 * The announcement Remote Config currently holds, or null when there is none. A link is kept only when it is
 * https, so a typo in the console can't open something unexpected.
 */
class ReadAnnouncementUseCase @Inject constructor(private val config: AnnouncementConfig) {

    operator fun invoke(): Announcement? {
        val id = config.text(AnnouncementConfig.ID).trim()
        val message = config.text(AnnouncementConfig.MESSAGE).trim()
        if (id.isEmpty() || message.isEmpty()) return null
        val isWarning = config.text(AnnouncementConfig.LEVEL).trim().equals(WARNING_LEVEL, ignoreCase = true)
        return Announcement(
            id = id,
            message = message,
            level = if (isWarning) AnnouncementLevel.WARNING else AnnouncementLevel.INFO,
            link = readLink()
        )
    }

    private fun readLink(): AnnouncementLink? {
        val url = config.text(AnnouncementConfig.LINK_URL).trim()
        val isHttps = url.startsWith(HTTPS_PREFIX, ignoreCase = true) && url.length > HTTPS_PREFIX.length
        if (!isHttps) return null
        val label = config.text(AnnouncementConfig.LINK_LABEL).trim().ifEmpty { null }
        return AnnouncementLink(url = url, label = label)
    }

    private companion object {
        const val WARNING_LEVEL = "warning"
        const val HTTPS_PREFIX = "https://"
    }
}
