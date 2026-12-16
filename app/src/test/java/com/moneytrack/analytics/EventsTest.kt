// Copyright (c) 2026 shyakdas

package com.moneytrack.analytics

import com.moneytrack.settings.domain.model.AppThemeMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class EventsTest {

    @Test
    fun countBucket_neverSendsAnExactFigure() {
        assertEquals("0", AnalyticsEvent.countBucket(0))
        assertEquals("1-5", AnalyticsEvent.countBucket(5))
        assertEquals("6-20", AnalyticsEvent.countBucket(6))
        assertEquals("21+", AnalyticsEvent.countBucket(300))
    }

    @Test
    fun eventName_mustFollowTheNamingScheme() {
        assertThrows(IllegalArgumentException::class.java) { AnalyticsEvent("Expense Saved") }
        assertThrows(IllegalArgumentException::class.java) { AnalyticsEvent("a".repeat(41)) }
        assertThrows(IllegalArgumentException::class.java) { AnalyticsEvent("ok_name", mapOf("Bad-Key" to "x")) }
    }

    @Test
    fun screenNameFor_dropsRouteArguments() {
        assertEquals("statement", screenNameFor("statement/{monthKey}"))
        assertEquals("expense", screenNameFor("expense?expenseId={expenseId}"))
        assertEquals("home", screenNameFor("home"))
    }

    @Test
    fun forScreen_matchesPicmorrowsSharedScreenEvents() {
        assertEquals(Events.settingsOpened, Events.forScreen("settings"))
        assertEquals(Events.aboutOpened, Events.forScreen("about"))
        assertEquals(Events.privacyPolicyOpened, Events.forScreen("privacy_policy"))
        assertNull(Events.forScreen("home"))
    }

    @Test
    fun valuesAreShortFixedWords() {
        assertEquals("system", Events.themeChanged(AppThemeMode.SYSTEM).params["mode"])
        assertEquals("INR", Events.currencyChanged("inr").params["currency"])
        assertEquals("21+", Events.reviewPromptRequested(42).params["saved_expenses"])
        assertEquals("failed", Events.exportFinished(AppThemeMode.DARK, success = false).params["result"])
        assertTrue(Events.transactionFiltered(filtered = true).params.values.all { it == "true" })
    }
}
