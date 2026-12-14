// Copyright (c) 2026 shyakdas

package com.moneytrack.push

/**
 * Push messages for re-engagement and update news, sent from the Firebase console to [UPDATES_TOPIC]. Tapping one
 * opens the app.
 */
object PushMessages {
    /** The topic every install subscribes to. Send campaigns to this topic in the Firebase console. */
    const val UPDATES_TOPIC = "updates"

    /** The notification channel for these messages, named in the manifest so Firebase uses it in the background. */
    const val CHANNEL_ID = "updates_news"

    // Data-only messages (sent with the Admin SDK) carry their text in these keys.
    const val TITLE_KEY = "title"
    const val BODY_KEY = "body"

    /** The text to show, or null when the message carries neither a title nor a body. */
    fun contentOf(notificationTitle: String?, notificationBody: String?, data: Map<String, String>): PushContent? {
        val title = notificationTitle ?: data[TITLE_KEY]
        val body = notificationBody ?: data[BODY_KEY]
        if (title.isNullOrBlank() && body.isNullOrBlank()) return null
        return PushContent(title = title.orEmpty(), body = body.orEmpty())
    }
}

data class PushContent(val title: String, val body: String)
