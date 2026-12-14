// Copyright (c) 2026 shyakdas

package com.moneytrack.announcement.domain

/**
 * The announcement settings kept in Remote Config. Nothing shows while [ID] or [MESSAGE] is empty. Give each
 * announcement a new id: an id the user closed stays hidden.
 */
interface AnnouncementConfig {
    /** Fetches the newest values. Never throws: on failure the last fetched values stay in use. */
    suspend fun refresh()

    /** The value of [key], or "" when it was never published. */
    fun text(key: String): String

    companion object {
        const val ID = "announcement_id"
        const val MESSAGE = "announcement_message"

        /** "info" (the default) or "warning", which shows the banner in the error colors for outages. */
        const val LEVEL = "announcement_level"

        /** Optional https link the banner's button opens, with optional button text. */
        const val LINK_URL = "announcement_link_url"
        const val LINK_LABEL = "announcement_link_label"
    }
}
