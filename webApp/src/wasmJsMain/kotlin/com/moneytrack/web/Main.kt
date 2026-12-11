// Copyright (c) 2026 shyakdas

package com.moneytrack.web

import com.moneytrack.voice.parser.VoiceExpenseParser

private val parser = VoiceExpenseParser()

/** The categories a new MoneyTrack user starts with, so the demo matches what the phone app would pick. */
private val starterCategories =
    listOf(
        "Food",
        "Transport",
        "Shopping",
        "Bills",
        "Rent",
        "Health",
        "Entertainment",
        "Education",
        "Subscription",
        "Others",
    )

/** Hands the page a `moneytrackParse(text)` function once the WebAssembly module has loaded. */
@JsFun(
    "(parse) => { globalThis.moneytrackParse = parse; " +
        "if (globalThis.dispatchEvent) globalThis.dispatchEvent(new Event('moneytrack-ready')); }",
)
private external fun exposeParser(parse: (String) -> String)

fun main() {
    exposeParser(::describe)
}

/** One line per field, "key=value", which the page shows as a small card. */
internal fun describe(text: String): String {
    val draft = parser.parse(text, starterCategories, nowMillis().toLong())
    return listOf(
        "language" to draft.language.nativeName,
        "amount" to (draft.amount?.toString() ?: ""),
        "uncertain" to draft.isAmountUncertain.toString(),
        "category" to (draft.categoryName ?: ""),
        "newCategory" to (draft.newCategoryName ?: ""),
        "payment" to (draft.paymentMethod?.label ?: ""),
        "date" to if (draft.dateWasSpoken) dateLabel(draft.occurredAtEpochMillis.toDouble()) else "",
    ).joinToString("\n") { (key, value) -> "$key=$value" }
}

private fun nowMillis(): Double = js("Date.now()")

@Suppress("UnusedParameter")
private fun dateLabel(epochMillis: Double): String = js("new Date(epochMillis).toDateString()")
