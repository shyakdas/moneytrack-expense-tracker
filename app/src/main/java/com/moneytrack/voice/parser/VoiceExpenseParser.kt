// Copyright (c) 2026 shyakdas

package com.moneytrack.voice.parser

import com.moneytrack.expense.domain.model.PaymentMethod
import java.util.Calendar
import java.util.TimeZone

/** What the parser understood from one spoken sentence. Fields it couldn't find are null. */
data class VoiceExpenseDraft(
    val amount: Double?,
    val categoryName: String?,
    val paymentMethod: PaymentMethod?,
    val occurredAtEpochMillis: Long,
    val dateWasSpoken: Boolean,
    val note: String,
    val language: VoiceLanguage,
    val isAmountUncertain: Boolean,
)

/**
 * Turns a sentence like "spent 250 on lunch via GPay yesterday" into expense fields. It runs on the phone with
 * simple word lists, no network and no AI model, and matches against the user's own category names.
 */
class VoiceExpenseParser(
    private val timeZone: TimeZone = TimeZone.getDefault(),
) {

    fun parse(
        transcript: String,
        categoryNames: List<String>,
        nowEpochMillis: Long,
    ): VoiceExpenseDraft {
        val normalized = SpokenText.normalize(transcript)
        val amount = SpokenAmount.find(SpokenText.tokens(normalized))
        val daysBack = findDaysBack(normalized, nowEpochMillis)
        return VoiceExpenseDraft(
            amount = amount?.value,
            categoryName = findCategory(normalized, categoryNames),
            paymentMethod = findPaymentMethod(normalized),
            occurredAtEpochMillis = shiftDays(nowEpochMillis, daysBack ?: 0),
            dateWasSpoken = daysBack != null,
            note = transcript.trim(),
            language = VoiceLanguage.fromScript(transcript),
            isAmountUncertain = amount != null && (amount.fromWords || amount.candidateCount > 1),
        )
    }

    private fun findCategory(normalized: String, categoryNames: List<String>): String? {
        val byOwnName = categoryNames
            .filter { name -> SpokenText.containsKeyword(normalized, name) }
            .maxByOrNull(String::length)
        if (byOwnName != null) return byOwnName

        return categoryNames
            .mapNotNull { name ->
                val synonyms = VoiceKeywords.categorySynonyms[name.trim().lowercase()] ?: return@mapNotNull null
                val longestHit = synonyms
                    .filter { keyword -> SpokenText.containsKeyword(normalized, keyword) }
                    .maxOfOrNull(String::length)
                longestHit?.let { name to it }
            }
            .maxByOrNull { (_, hitLength) -> hitLength }
            ?.first
    }

    private fun findPaymentMethod(normalized: String): PaymentMethod? =
        VoiceKeywords.paymentMethods.firstOrNull { (_, keywords) ->
            keywords.any { keyword -> SpokenText.containsKeyword(normalized, keyword) }
        }?.first

    private fun findDaysBack(normalized: String, nowEpochMillis: Long): Int? {
        val relativeDays = VoiceKeywords.relativeDays.firstOrNull { (keyword, _) ->
            SpokenText.containsKeyword(normalized, keyword)
        }?.second
        val weekday = VoiceKeywords.weekdays.firstOrNull { (_, keywords) ->
            keywords.any { keyword -> SpokenText.containsKeyword(normalized, keyword) }
        }?.first
        return relativeDays ?: weekday?.let { daysBackTo(it, nowEpochMillis) }
    }

    /** A spoken weekday means the most recent one before today, and today's weekday means a week ago. */
    private fun daysBackTo(weekday: Int, nowEpochMillis: Long): Int {
        val today = calendarAt(nowEpochMillis).get(Calendar.DAY_OF_WEEK)
        val daysBack = (today - weekday + DAYS_IN_WEEK) % DAYS_IN_WEEK
        return if (daysBack == 0) DAYS_IN_WEEK else daysBack
    }

    private fun shiftDays(epochMillis: Long, daysBack: Int): Long =
        calendarAt(epochMillis).apply { add(Calendar.DAY_OF_YEAR, -daysBack) }.timeInMillis

    private fun calendarAt(epochMillis: Long): Calendar =
        Calendar.getInstance(timeZone).apply { timeInMillis = epochMillis }

    private companion object {
        const val DAYS_IN_WEEK = 7
    }
}
