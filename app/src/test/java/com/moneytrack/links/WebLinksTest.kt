// Copyright (c) 2026 shyakdas

package com.moneytrack.links

import com.moneytrack.navigation.AppDestination
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class WebLinksTest {
    @Test
    fun routeFor_mapsEachLinkToItsScreen() {
        assertEquals(AppDestination.Expense.route, WebLinks.routeFor("https://shyakdas.github.io/moneytrack/open/add"))
        assertEquals(
            AppDestination.Transaction.route,
            WebLinks.routeFor("https://shyakdas.github.io/moneytrack/open/transactions")
        )
        assertEquals(
            AppDestination.Statements.route,
            WebLinks.routeFor("https://shyakdas.github.io/moneytrack/open/statements")
        )
        assertEquals(
            AppDestination.ExportData.route,
            WebLinks.routeFor("https://shyakdas.github.io/moneytrack/open/export")
        )
        assertEquals(
            AppDestination.Settings.route,
            WebLinks.routeFor("https://shyakdas.github.io/moneytrack/open/settings")
        )
        assertEquals(
            AppDestination.Profile.route,
            WebLinks.routeFor("https://shyakdas.github.io/moneytrack/open/profile")
        )
    }

    @Test
    fun routeFor_ignoresQueryFragmentCaseAndTrailingSlash() {
        assertEquals(
            AppDestination.Expense.route,
            WebLinks.routeFor("https://SHYAKDAS.github.io/moneytrack/open/Add/?utm_source=mail#top")
        )
    }

    @Test
    fun routeFor_returnsNullForTheAppItself() {
        assertNull(WebLinks.routeFor("https://shyakdas.github.io/moneytrack/open"))
        assertNull(WebLinks.routeFor("https://shyakdas.github.io/moneytrack/open/"))
    }

    @Test
    fun routeFor_returnsNullForOtherAddresses() {
        assertNull(WebLinks.routeFor(null))
        assertNull(WebLinks.routeFor(""))
        assertNull(WebLinks.routeFor("http://shyakdas.github.io/moneytrack/open/add"))
        assertNull(WebLinks.routeFor("https://example.com/moneytrack/open/add"))
        assertNull(WebLinks.routeFor("https://shyakdas.github.io.example.com/moneytrack/open/add"))
        assertNull(WebLinks.routeFor("https://shyakdas.github.io/moneytrack/opener/add"))
        assertNull(WebLinks.routeFor("https://shyakdas.github.io/Picmorrow-Photo-Tasks/open/camera"))
    }

    @Test
    fun routeFor_returnsNullForUnknownOrLongerPaths() {
        assertNull(WebLinks.routeFor("https://shyakdas.github.io/moneytrack/open/unknown"))
        assertNull(WebLinks.routeFor("https://shyakdas.github.io/moneytrack/open/add/42"))
        assertNull(WebLinks.routeFor("https://shyakdas.github.io/moneytrack/open/pin_auth"))
    }

    @Test
    fun linkTo_buildsTheSharedAddress() {
        assertEquals("https://shyakdas.github.io/moneytrack/open/add", WebLinks.linkTo("add"))
    }
}
