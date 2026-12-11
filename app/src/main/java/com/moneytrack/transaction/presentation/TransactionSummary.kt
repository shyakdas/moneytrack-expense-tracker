// Copyright (c) 2026 shyakdas

package com.moneytrack.transaction.presentation

import com.moneytrack.locale.CurrencyFormatter
import com.moneytrack.transaction.domain.model.TransactionRecord
import com.moneytrack.transaction.domain.model.TransactionRecordType
import java.util.Calendar
import kotlin.math.roundToInt

/** The month at a glance, shown at the top of the Activity screen. */
data class TransactionSummaryUiState(
    val totalSpent: Double = 0.0,
    val totalSpentText: String = "",
    val expenseCount: Int = 0,
    val dailyAverageText: String = "",
    /** How this month compares with the month before, in whole percent. Positive means more was spent. */
    val changeFromPreviousMonthPercent: Int? = null,
    val categoryShares: List<CategoryShareUiState> = emptyList(),
) {
    val isEmpty: Boolean get() = expenseCount == 0
}

/** One slice of the month's spending, used by the spend ribbon. [fraction] is between 0 and 1. */
data class CategoryShareUiState(
    val category: String,
    val fraction: Float,
    val amountText: String,
    /** True for the slice that groups the smaller categories together. */
    val isOther: Boolean = false,
)

/** Which day a section stands for, so the screen can show "Today" and "Yesterday" in the user's language. */
enum class RelativeDay { TODAY, YESTERDAY, OTHER }

internal const val MAX_RIBBON_SLICES = 4
private const val PERCENT = 100

/**
 * Builds the month summary from every transaction the user has. Only expenses count towards the totals.
 * [now] decides how many days of the month have passed, for the daily average.
 */
internal fun List<TransactionRecord>.toTransactionSummary(
    selectedMonth: TransactionMonthOption,
    currencyFormatter: CurrencyFormatter,
    currencyCode: String,
    now: Calendar = Calendar.getInstance(),
): TransactionSummaryUiState {
    val expenses = filter { it.type == TransactionRecordType.EXPENSE }
    val monthExpenses = expenses.filterByMonth(selectedMonth)
    val total = monthExpenses.sumOf(TransactionRecord::amount)
    val previousTotal = expenses.filterByMonth(selectedMonth.previous()).sumOf(TransactionRecord::amount)
    val change = if (previousTotal > 0.0 && monthExpenses.isNotEmpty()) {
        (((total - previousTotal) / previousTotal) * PERCENT).roundToInt()
    } else {
        null
    }
    val format: (Double) -> String = { value -> currencyFormatter.format(value = value, currencyCode = currencyCode) }
    return TransactionSummaryUiState(
        totalSpent = total,
        totalSpentText = format(total),
        expenseCount = monthExpenses.size,
        dailyAverageText = format(total / daysCounted(selectedMonth, now)),
        changeFromPreviousMonthPercent = change,
        categoryShares = monthExpenses.categoryShares(total, format),
    )
}

/** The biggest categories first; anything past [MAX_RIBBON_SLICES] is grouped into one "other" slice. */
internal fun List<TransactionRecord>.categoryShares(
    total: Double,
    format: (Double) -> String,
): List<CategoryShareUiState> {
    if (total <= 0.0) return emptyList()
    val byCategory = groupBy { it.category.trim().ifEmpty { it.title } }
        .map { (category, items) -> category to items.sumOf(TransactionRecord::amount) }
        .sortedByDescending { it.second }
    val top = byCategory.take(MAX_RIBBON_SLICES)
    val rest = byCategory.drop(MAX_RIBBON_SLICES).sumOf { it.second }
    return buildList {
        top.forEach { (category, amount) ->
            add(CategoryShareUiState(category, (amount / total).toFloat(), format(amount)))
        }
        if (rest > 0.0) {
            add(
                CategoryShareUiState(
                    category = "",
                    fraction = (rest / total).toFloat(),
                    amountText = format(rest),
                    isOther = true,
                ),
            )
        }
    }
}

/** Total spent in a list of transactions; income is left out. */
internal fun List<TransactionRecord>.expenseTotal(): Double =
    filter { it.type == TransactionRecordType.EXPENSE }.sumOf(TransactionRecord::amount)

internal fun TransactionMonthOption.previous(): TransactionMonthOption {
    val calendar = Calendar.getInstance().apply {
        clear()
        set(year, monthIndex, 1)
        add(Calendar.MONTH, -1)
    }
    return copy(monthIndex = calendar.get(Calendar.MONTH), year = calendar.get(Calendar.YEAR))
}

/** Days passed so far for the current month, the whole month for a past one, and 1 for a future one. */
private fun daysCounted(month: TransactionMonthOption, now: Calendar): Int {
    val nowYear = now.get(Calendar.YEAR)
    val nowMonth = now.get(Calendar.MONTH)
    val isCurrent = month.year == nowYear && month.monthIndex == nowMonth
    val isFuture = month.year > nowYear || (month.year == nowYear && month.monthIndex > nowMonth)
    return when {
        isCurrent -> now.get(Calendar.DAY_OF_MONTH)
        isFuture -> 1
        else -> Calendar.getInstance().apply {
            clear()
            set(month.year, month.monthIndex, 1)
        }.getActualMaximum(Calendar.DAY_OF_MONTH)
    }.coerceAtLeast(1)
}
