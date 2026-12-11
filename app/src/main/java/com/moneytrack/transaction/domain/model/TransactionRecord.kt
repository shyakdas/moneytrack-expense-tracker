// Copyright (c) 2026 shyakdas

package com.moneytrack.transaction.domain.model

import com.moneytrack.expense.domain.model.PaymentMethod

data class TransactionRecord(
    val id: Long,
    val title: String,
    val note: String?,
    val amount: Double,
    val type: TransactionRecordType,
    val category: String,
    val attachmentUri: String?,
    val attachmentName: String?,
    val attachmentType: String?,
    val occurredAtEpochMillis: Long,
    val paymentMethod: PaymentMethod? = null,
)

enum class TransactionRecordType {
    EXPENSE,
    INCOME,
}
