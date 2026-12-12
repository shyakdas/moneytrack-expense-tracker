// Copyright (c) 2026 shyakdas

package com.moneytrack.payment

import com.moneytrack.expense.domain.model.PaymentMethod

/**
 * A payment read from a notification and waiting for the user to add it as an expense or dismiss it. Nothing is
 * saved as an expense until they confirm it.
 */
data class PaymentDraft(
    val id: String,
    val amount: Double,
    val merchant: String?,
    val paymentMethod: PaymentMethod?,
    val postedAtEpochMillis: Long,
) {
    /** One line for storage, the fields split by a control character that names can't contain. */
    fun encode(): String = listOf(
        id,
        amount.toString(),
        merchant.orEmpty().replace(SEPARATOR.toString(), " "),
        paymentMethod?.name.orEmpty(),
        postedAtEpochMillis.toString(),
    ).joinToString(SEPARATOR.toString())

    companion object {
        private const val SEPARATOR = '\u001F'
        private const val FIELD_COUNT = 5

        fun decode(value: String): PaymentDraft? {
            val fields = value.split(SEPARATOR)
            if (fields.size != FIELD_COUNT) return null
            val amount = fields[1].toDoubleOrNull() ?: return null
            val postedAt = fields[4].toLongOrNull() ?: return null
            return PaymentDraft(
                id = fields[0],
                amount = amount,
                merchant = fields[2].ifBlank { null },
                paymentMethod = PaymentMethod.fromStoredValue(fields[3].ifBlank { null }),
                postedAtEpochMillis = postedAt,
            )
        }
    }
}

/**
 * Banks and payments apps often both announce the same payment. A new draft is a repeat when one with the same
 * amount arrived within [windowMillis] of it.
 */
fun List<PaymentDraft>.hasRepeatOf(
    amount: Double,
    postedAtEpochMillis: Long,
    windowMillis: Long = DUPLICATE_WINDOW_MILLIS,
): Boolean = any { draft ->
    draft.amount == amount && kotlin.math.abs(draft.postedAtEpochMillis - postedAtEpochMillis) <= windowMillis
}

private const val DUPLICATE_WINDOW_MILLIS = 5 * 60 * 1000L
