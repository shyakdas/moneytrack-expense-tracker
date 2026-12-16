// Copyright (c) 2026 shyakdas

package com.moneytrack.links

import com.moneytrack.navigation.AppDestination

/**
 * Web links that open the app as verified Android App Links under [BaseUrl]. When the app is not
 * installed, the same link opens the page at `shyakdas.github.io/moneytrack/open/`.
 *
 * | Link | Opens |
 * | --- | --- |
 * | `/open` | the app as usual |
 * | `/open/add` | a new expense |
 * | `/open/transactions` | Transactions |
 * | `/open/statements` | monthly statements |
 * | `/open/export` | Export data |
 * | `/open/settings` | Settings |
 * | `/open/profile` | Profile |
 *
 * Changing the host or path also needs the manifest intent filter and the site's
 * `.well-known/assetlinks.json` to match.
 */
object WebLinks {
    const val HOST = "shyakdas.github.io"
    const val PATH_PREFIX = "/moneytrack/open"
    const val BASE_URL = "https://$HOST$PATH_PREFIX"

    private val routes = mapOf(
        "add" to AppDestination.Expense.route,
        "transactions" to AppDestination.Transaction.route,
        "statements" to AppDestination.Statements.route,
        "export" to AppDestination.ExportData.route,
        "settings" to AppDestination.Settings.route,
        "profile" to AppDestination.Profile.route
    )

    /** The link that opens [segment] (one of the table above), for sharing. */
    fun linkTo(segment: String): String = "$BASE_URL/$segment"

    /**
     * The in-app route for [url], or null when the link is not one of ours or names nothing more than
     * the app itself (the app then opens as usual). Query strings, fragments and a trailing slash are
     * ignored.
     */
    fun routeFor(url: String?): String? {
        val segments = url?.let(::pathAfterPrefix)
            ?.split('/')
            ?.filter { it.isNotEmpty() }
            ?: return null
        return segments.singleOrNull()?.lowercase()?.let(routes::get)
    }

    /** The path below [PATH_PREFIX] ("" for the prefix itself), or null for any other address. */
    private fun pathAfterPrefix(url: String): String? {
        val address = url.trim().substringBefore('#').substringBefore('?')
        val origin = "https://$HOST"
        if (!address.startsWith(origin, ignoreCase = true)) return null
        val path = address.substring(origin.length)
        return when {
            path == PATH_PREFIX -> ""
            path.startsWith("$PATH_PREFIX/") -> path.removePrefix("$PATH_PREFIX/")
            else -> null
        }
    }
}
