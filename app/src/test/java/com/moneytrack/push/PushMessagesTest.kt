// Copyright (c) 2026 shyakdas

package com.moneytrack.push

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PushMessagesTest {

    @Test
    fun notificationText_winsOverData() {
        val content = PushMessages.contentOf(
            notificationTitle = "New in MoneyTrack",
            notificationBody = "Monthly statements",
            data = mapOf("title" to "Other", "body" to "Other body")
        )

        assertEquals(PushContent("New in MoneyTrack", "Monthly statements"), content)
    }

    @Test
    fun dataOnlyMessage_usesTheDataKeys() {
        val content = PushMessages.contentOf(
            notificationTitle = null,
            notificationBody = null,
            data = mapOf("title" to "Budget tip", "body" to "Set a monthly budget")
        )

        assertEquals(PushContent("Budget tip", "Set a monthly budget"), content)
    }

    @Test
    fun bodyOnly_stillShows() {
        val content = PushMessages.contentOf(notificationTitle = null, notificationBody = "Hi", data = emptyMap())

        assertEquals(PushContent("", "Hi"), content)
    }

    @Test
    fun emptyMessage_showsNothing() {
        assertNull(PushMessages.contentOf(notificationTitle = " ", notificationBody = null, data = emptyMap()))
    }
}
