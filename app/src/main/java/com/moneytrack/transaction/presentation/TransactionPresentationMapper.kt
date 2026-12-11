@file:Suppress("TooManyFunctions")

// Copyright (c) 2026 shyakdas

package com.moneytrack.transaction.presentation

import com.moneytrack.locale.CurrencyFormatter
import com.moneytrack.transaction.domain.model.TransactionRecord
import com.moneytrack.transaction.domain.model.TransactionRecordType
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

fun List<TransactionRecord>.toTransactionSections(
    currencyFormatter: CurrencyFormatter,
    currencyCode: String,
): List<TransactionSectionUiState> {
    return groupBy { transaction ->
            sectionTitleFor(transaction.occurredAtEpochMillis)
        }
        .map { (title, items) ->
            val dayTotal = items.expenseTotal()
            TransactionSectionUiState(
                title = title,
                relativeDay = when (title) {
                    TODAY_LABEL -> RelativeDay.TODAY
                    YESTERDAY_LABEL -> RelativeDay.YESTERDAY
                    else -> RelativeDay.OTHER
                },
                totalText = if (dayTotal > 0.0) {
                    currencyFormatter.format(value = dayTotal, currencyCode = currencyCode)
                } else {
                    null
                },
                items = items.map { transaction ->
                    transaction.toTransactionItemUiState(
                        currencyFormatter = currencyFormatter,
                        currencyCode = currencyCode,
                    )
                },
            )
        }
}

fun List<TransactionRecord>.filterCurrentMonth(): List<TransactionRecord> {
    val now = Calendar.getInstance()
    return filter { transaction ->
        val calendar = Calendar.getInstance().apply {
            timeInMillis = transaction.occurredAtEpochMillis
        }
        calendar.get(Calendar.YEAR) == now.get(Calendar.YEAR) &&
            calendar.get(Calendar.MONTH) == now.get(Calendar.MONTH)
    }
}

fun List<TransactionRecord>.filterByMonth(selectedMonth: TransactionMonthOption): List<TransactionRecord> =
    filter { transaction ->
        val calendar = Calendar.getInstance().apply {
            timeInMillis = transaction.occurredAtEpochMillis
        }
        calendar.get(Calendar.YEAR) == selectedMonth.year &&
            calendar.get(Calendar.MONTH) == selectedMonth.monthIndex
    }

fun List<TransactionRecord>.filterByCategory(category: String): List<TransactionRecord> {
    if (category == ALL_CATEGORIES_FILTER) return this
    return filter { transaction ->
        transaction.category.equals(category, ignoreCase = true)
    }
}

fun List<TransactionRecord>.sortByOption(option: TransactionSortOption): List<TransactionRecord> =
    when (option) {
        TransactionSortOption.NEWEST -> sortedByDescending(TransactionRecord::occurredAtEpochMillis)
        TransactionSortOption.HIGHEST -> sortedByDescending(TransactionRecord::amount)
        TransactionSortOption.LOWEST -> sortedBy(TransactionRecord::amount)
    }

fun TransactionRecord.toTransactionItemUiState(
    currencyFormatter: CurrencyFormatter,
    currencyCode: String,
): TransactionItemUiState {
    val isExpense = type == TransactionRecordType.EXPENSE
    val signedAmount = if (isExpense) -amount else amount
    return TransactionItemUiState(
        id = id,
        iconRes = category.toTransactionIconRes(),
        category = category,
        title = title,
        subtitle = listOfNotNull(paymentMethod?.label, note?.trim()?.takeIf(String::isNotEmpty))
            .joinToString(separator = " · ")
            .ifEmpty { null },
        amount = currencyFormatter.format(value = signedAmount, currencyCode = currencyCode),
        date = sectionDateFormatter().format(occurredAtEpochMillis),
        time = transactionTimeFormatter().format(occurredAtEpochMillis),
        type = if (isExpense) {
            ui.components.card.transaction.TransactionType.EXPENSE
        } else {
            ui.components.card.transaction.TransactionType.INCOME
        },
    )
}

fun String.toTransactionIconRes(): Int {
    val normalized = lowercase(Locale.getDefault())
    return when {
        normalized.contains("shop") -> com.moneytrack.designsystem.R.drawable.shopping_bag
        normalized.contains("sub") -> com.moneytrack.designsystem.R.drawable.recurring_bill
        normalized.contains("food") || normalized.contains("meal") || normalized.contains("restaurant") ->
            com.moneytrack.designsystem.R.drawable.restaurant
        normalized.contains("transport") || normalized.contains("travel") || normalized.contains("car") ->
            com.moneytrack.designsystem.R.drawable.car
        normalized.contains("salary") || normalized.contains("income") ->
            com.moneytrack.designsystem.R.drawable.salary
        else -> com.moneytrack.designsystem.R.drawable.expense
    }
}

private fun sectionTitleFor(epochMillis: Long): String {
    val transactionCalendar = Calendar.getInstance().apply { timeInMillis = epochMillis }
    val todayCalendar = Calendar.getInstance()
    val yesterdayCalendar = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -1) }

    return when {
        transactionCalendar.isSameDayAs(todayCalendar) -> TODAY_LABEL
        transactionCalendar.isSameDayAs(yesterdayCalendar) -> YESTERDAY_LABEL
        else -> sectionDateFormatter().format(epochMillis)
    }
}

private fun Calendar.isSameDayAs(other: Calendar): Boolean =
    get(Calendar.YEAR) == other.get(Calendar.YEAR) &&
        get(Calendar.DAY_OF_YEAR) == other.get(Calendar.DAY_OF_YEAR)

private fun sectionDateFormatter(): SimpleDateFormat =
    SimpleDateFormat(SECTION_DATE_PATTERN, Locale.getDefault())

private fun transactionTimeFormatter(): SimpleDateFormat =
    SimpleDateFormat(TIME_PATTERN, Locale.getDefault())

private const val TODAY_LABEL = "Today"
private const val YESTERDAY_LABEL = "Yesterday"
private const val SECTION_DATE_PATTERN = "dd MMM yyyy"
private const val TIME_PATTERN = "hh:mm a"
