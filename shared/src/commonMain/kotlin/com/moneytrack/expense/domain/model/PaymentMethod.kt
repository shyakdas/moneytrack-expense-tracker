// Copyright (c) 2026 shyakdas

package com.moneytrack.expense.domain.model

/** How an expense was paid. Stored by [name], so the order and labels can change safely. */
enum class PaymentMethod(
    val label: String,
) {
    GPAY("GPay"),
    PHONEPE("PhonePe"),
    PAYTM("Paytm"),
    UPI("UPI"),
    CARD("Card"),
    CASH("Cash"),
    ;

    companion object {
        fun fromStoredValue(value: String?): PaymentMethod? =
            value?.let { stored -> entries.firstOrNull { it.name == stored } }
    }
}
