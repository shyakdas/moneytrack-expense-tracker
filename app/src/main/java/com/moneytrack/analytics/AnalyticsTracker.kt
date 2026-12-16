// Copyright (c) 2026 shyakdas

package com.moneytrack.analytics

/**
 * Sends Analytics events and screen views. Nothing goes out when the user turns off usage data in Settings, because
 * that turns Analytics collection off; the privacy switches themselves are never logged.
 */
interface AnalyticsTracker {
    fun logEvent(event: AnalyticsEvent)

    /** One screen_view per screen; [screenName] is the route without its arguments. */
    fun logScreen(screenName: String)
}

/** For previews and tests, and the default in ViewModels that Hilt gives the real tracker. */
object NoOpAnalyticsTracker : AnalyticsTracker {
    override fun logEvent(event: AnalyticsEvent) = Unit

    override fun logScreen(screenName: String) = Unit
}

/** The screen name for a navigation route: the route without its arguments ("statement/{monthKey}" -> "statement"). */
fun screenNameFor(route: String): String = route.substringBefore('?').substringBefore('/')
