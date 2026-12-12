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
    fun encode(): String =
        listOf(
            id,
            amount.toString(),
            merchant.orEmpty().replace(SEPARATOR.toString(), " "),
            paymentMethod?.name.orEmpty(),
            postedAtEpochMillis.toString(),
        ).joinToString(SEPARATOR.toString())

    companion object {
        private const val SEPARATOR = '\u001F'
        private const val FIELD_COUNT = 5
        private const val ID_FIELD = 0
        private const val AMOUNT_FIELD = 1
        private const val MERCHANT_FIELD = 2
        private const val METHOD_FIELD = 3
        private const val POSTED_AT_FIELD = 4

        fun decode(value: String): PaymentDraft? {
            val fields = value.split(SEPARATOR).takeIf { it.size == FIELD_COUNT } ?: return null
            val amount = fields[AMOUNT_FIELD].toDoubleOrNull()
            val postedAt = fields[POSTED_AT_FIELD].toLongOrNull()
            return if (amount != null && postedAt != null) {
                PaymentDraft(
                    id = fields[ID_FIELD],
                    amount = amount,
                    merchant = fields[MERCHANT_FIELD].ifBlank { null },
                    paymentMethod = PaymentMethod.fromStoredValue(fields[METHOD_FIELD].ifBlank { null }),
                    postedAtEpochMillis = postedAt,
                )
            } else {
                null
            }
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
): Boolean =
    any { draft ->
        draft.amount == amount && kotlin.math.abs(draft.postedAtEpochMillis - postedAtEpochMillis) <= windowMillis
    }

private const val DUPLICATE_WINDOW_MILLIS = 5 * 60 * 1000L
