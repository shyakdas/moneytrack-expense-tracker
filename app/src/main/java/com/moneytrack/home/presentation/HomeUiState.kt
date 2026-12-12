// Copyright (c) 2026 shyakdas

package com.moneytrack.home.presentation

import ui.components.card.transaction.TransactionType

data class HomeTransaction(
    val id: Long,
    val icon: Int,
    val category: String,
    val title: String,
    val subtitle: String?,
    val amount: String,
    val date: String,
    val time: String,
    val type: TransactionType,
)

data class HomeUiState(
    val accountBalanceText: String,
    val hasBudget: Boolean,
    val budgetAmount: Double?,
    val budgetText: String?,
    val hasExpenses: Boolean,
    val expensesAmount: Double,
    val expensesText: String,
    val spendFrequencyPoints: List<Float>,
    /** The same days as [spendFrequencyPoints], as money text for screen readers. */
    val spendFrequencyAmountTexts: List<String> = emptyList(),
    val hasSpendFrequencyData: Boolean,
    val transactions: List<HomeTransaction>,
    val selectedBottomRoute: String,
    val selectedRange: String,
    val selectedMonth: HomeMonthOption,
    val monthOptions: List<HomeMonthOption>,
    val yearOptions: List<Int>,
)
