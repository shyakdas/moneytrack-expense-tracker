// Copyright (c) 2026 shyakdas

package com.moneytrack.analytics

class FakeAnalyticsTracker : AnalyticsTracker {
    val events = mutableListOf<AnalyticsEvent>()
    val screens = mutableListOf<String>()

    override fun logEvent(event: AnalyticsEvent) {
        events += event
    }

    override fun logScreen(screenName: String) {
        screens += screenName
    }

    fun names(): List<String> = events.map { it.name }
}
