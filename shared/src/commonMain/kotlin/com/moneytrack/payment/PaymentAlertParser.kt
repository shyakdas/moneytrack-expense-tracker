// Copyright (c) 2026 shyakdas

@file:Suppress("MagicNumber")

package com.moneytrack.payment

import com.moneytrack.expense.domain.model.PaymentMethod

/** A payment that a bank or payments app reported: what left the account, where it went and how. */
data class PaymentAlert(
    val amount: Double,
    val merchant: String?,
    val paymentMethod: PaymentMethod?,
)

/**
 * Reads the text of a bank or payments app notification ("Rs.250.00 debited from A/c XX1234 to swiggy@icici")
 * and returns the payment when money went out. Money coming in, one-time codes, requests, reminders and failed
 * payments return null, so only real spending turns into a draft expense.
 */
object PaymentAlertParser {
    fun parse(
        title: String?,
        text: String?,
        sourceMethod: PaymentMethod? = null,
    ): PaymentAlert? {
        val message = listOfNotNull(title?.trimEnd('.'), text).joinToString(". ").replace(Regex("\\s+"), " ").trim()
        val lower = message.lowercase()
        val isSpending =
            message.isNotEmpty() &&
                !NOT_A_PAYMENT.containsMatchIn(lower) &&
                MONEY_OUT.containsMatchIn(lower)
        val amount = findAmount(message)?.takeIf { isSpending } ?: return null
        return PaymentAlert(
            amount = amount,
            merchant = findMerchant(message),
            paymentMethod = sourceMethod ?: findMethod(lower),
        )
    }

    private fun findAmount(message: String): Double? {
        val match = AMOUNT_BEFORE.find(message) ?: AMOUNT_AFTER.find(message) ?: return null
        return match.groupValues[1]
            .replace(",", "")
            .toDoubleOrNull()
            ?.takeIf { it > 0.0 && it < MAX_AMOUNT }
    }

    private fun findMerchant(message: String): String? {
        VPA.find(message)?.let { match -> return prettyHandle(match.groupValues[1]) }
        return MERCHANT
            .findAll(message)
            .map { it.groupValues[1].trim().trimEnd('.', ',', '-') }
            .firstOrNull { name -> name.count { it.isLetter() } >= 2 && !NOT_A_NAME.containsMatchIn(name.lowercase()) }
            ?.take(MAX_MERCHANT_LENGTH)
            ?.trim()
    }

    /** "swiggy.stores@axisbank" reads as "Swiggy Stores". */
    private fun prettyHandle(handle: String): String =
        handle
            .substringBefore('@')
            .split('.', '_', '-')
            .filter { part -> part.any { it.isLetter() } }
            .joinToString(" ") { part -> part.lowercase().replaceFirstChar { it.uppercaseChar() } }
            .ifBlank { handle }
            .take(MAX_MERCHANT_LENGTH)

    private fun findMethod(lower: String): PaymentMethod? =
        when {
            lower.contains("upi") || VPA.containsMatchIn(lower) -> PaymentMethod.UPI
            CARD.containsMatchIn(lower) -> PaymentMethod.CARD
            else -> null
        }

    private const val MAX_AMOUNT = 10_000_000.0
    private const val MAX_MERCHANT_LENGTH = 40

    /** Words that say money went out of the account. */
    private val MONEY_OUT =
        Regex(
            "\\b(debited|debit|spent|paid|sent|withdrawn|withdrawal|purchase|deducted|transferred|txn of|" +
                "payment of|payment successful|payment done|used at|used for|charged)\\b",
        )

    /**
     * Messages that mention money but aren't a payment that happened: codes, money coming in, requests,
     * reminders, refunds, failures and payments that are only scheduled.
     */
    private val NOT_A_PAYMENT =
        Regex(
            "\\b(otp|one time password|verification code|refund|refunded|reversed|reversal|failed|declined|" +
                "unsuccessful|requested|requesting|request|collect|will be debited|to be debited|due on|is due|" +
                "due date|reminder|mandate|autopay set|cashback|offer|eligible|pre-approved)\\b",
        )

    private val CARD = Regex("\\b(card|credit card|debit card|cc|dc)\\b")

    /** A number with Indian ("1,23,456.00") or western ("123,456.00") grouping and up to two decimals. */
    private const val NUMBER = "(\\d{1,3}(?:,\\d{2,3})+(?:\\.\\d{1,2})?|\\d+(?:\\.\\d{1,2})?)"
    private val AMOUNT_BEFORE =
        Regex(
            "(?<![A-Za-z])(?:₹|rs\\.?|inr|usd|\\$|€|£|eur|gbp)\\s*$NUMBER",
            RegexOption.IGNORE_CASE,
        )
    private val AMOUNT_AFTER = Regex("$NUMBER\\s*(?:rs|inr|rupees|usd|eur|gbp)\\b", RegexOption.IGNORE_CASE)

    /** A UPI handle like "name@bank". */
    private val VPA = Regex("\\b([a-z0-9._-]{2,}@[a-z]{2,})\\b", RegexOption.IGNORE_CASE)

    /** The name after "to", "at", "for" or "Info:", up to where the sentence moves on. */
    private val MERCHANT =
        Regex(
            "(?:\\bto|\\bat|\\bInfo:?|\\btowards|\\bfor)\\s+([A-Za-z][A-Za-z0-9 &'._-]{1,40}?)" +
                "(?=\\s+(?:on|via|ref|upi|using|from|with|avl|avbl|bal|is|has|was|thru|through)\\b|[.,;:(]|\\s*$)",
            RegexOption.IGNORE_CASE,
        )

    /** Words that can follow "to" or "for" without being a payee. */
    private val NOT_A_NAME = Regex("\\b(a/c|ac|account|acct|your|you|rs|inr|the|xx\\d*|card|wallet|bank)\\b")
}
