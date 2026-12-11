// Copyright (c) 2026 shyakdas

package com.moneytrack.voice.parser

/**
 * Swift-friendly front door to the shared voice parser. Swift can't use Kotlin's default arguments,
 * so this reads the iPhone's own time zone and needs only the sentence, the categories and the time:
 * `VoiceExpenseReader().read(text: text, categories: names, nowEpochMillis: now)`.
 */
class VoiceExpenseReader {
    private val parser = VoiceExpenseParser()

    fun read(
        text: String,
        categories: List<String>,
        nowEpochMillis: Long,
    ): VoiceExpenseDraft = parser.parse(text, categories, nowEpochMillis)
}
