// Copyright (c) 2026 shyakdas

@file:Suppress("MagicNumber")

package com.moneytrack.insights

import kotlin.math.ceil
import kotlin.math.log10
import kotlin.math.pow

/** One expense, as the monthly review needs it. */
data class Spend(
    val amount: Double,
    val category: String,
    val title: String,
    val occurredAtEpochMillis: Long,
)

data class CategoryTotal(
    val category: String,
    val amount: Double,
    val count: Int,
)

/** Something in a month's spending the user could act on to save next month. */
sealed interface SavingHint {
    /** A category grew compared with the month before. */
    data class CategoryGrew(
        val category: String,
        val now: Double,
        val before: Double,
    ) : SavingHint

    /** Many smaller purchases that added up. */
    data class SmallSpendsAddUp(
        val count: Int,
        val total: Double,
        val upTo: Double,
        val share: Int,
    ) : SavingHint

    /** The single largest expense of the month. */
    data class BiggestExpense(
        val title: String,
        val category: String,
        val amount: Double,
        val at: Long,
    ) : SavingHint

    /** The month ended over its budget. */
    data class OverBudget(
        val by: Double,
    ) : SavingHint

    /** The month ended under its budget. */
    data class UnderBudget(
        val by: Double,
    ) : SavingHint
}

/** A month in numbers, made at the start of the next month for the summary and the PDF statement. */
data class MonthlyReview(
    val total: Double,
    val count: Int,
    val previousTotal: Double?,
    val budget: Double?,
    val categories: List<CategoryTotal>,
    val dailyTotals: List<Double>,
    val hints: List<SavingHint>,
) {
    /** Change from last month in whole percent, or null with nothing to compare. */
    val changePercent: Int?
        get() = previousTotal?.takeIf { it > 0.0 }?.let { ((total - it) / it * 100).toInt() }
}

object MonthlyReviewBuilder {
    /**
     * Builds the review of a month from its expenses. [dayOfMonth] turns each expense's time into its day,
     * 1 to [daysInMonth], on the phone's own calendar.
     */
    fun build(
        thisMonth: List<Spend>,
        lastMonth: List<Spend>,
        budget: Double?,
        daysInMonth: Int,
        dayOfMonth: (epochMillis: Long) -> Int,
    ): MonthlyReview {
        val total = thisMonth.sumOf { it.amount }
        val categories = categoryTotals(thisMonth)
        val dailyTotals = MutableList(daysInMonth) { 0.0 }
        thisMonth.forEach { spend ->
            val index = (dayOfMonth(spend.occurredAtEpochMillis) - 1).coerceIn(0, daysInMonth - 1)
            dailyTotals[index] += spend.amount
        }
        return MonthlyReview(
            total = total,
            count = thisMonth.size,
            previousTotal = lastMonth.takeIf { it.isNotEmpty() }?.sumOf { it.amount },
            budget = budget?.takeIf { it > 0.0 },
            categories = categories,
            dailyTotals = dailyTotals,
            hints = hints(thisMonth, lastMonth, categories, total, budget),
        )
    }

    fun categoryTotals(spends: List<Spend>): List<CategoryTotal> =
        spends
            .groupBy { it.category.trim().ifBlank { UNCATEGORIZED } }
            .map { (name, items) -> CategoryTotal(name, items.sumOf { it.amount }, items.size) }
            .sortedByDescending { it.amount }

    private fun hints(
        thisMonth: List<Spend>,
        lastMonth: List<Spend>,
        categories: List<CategoryTotal>,
        total: Double,
        budget: Double?,
    ): List<SavingHint> {
        if (thisMonth.isEmpty()) return emptyList()
        val hints = mutableListOf<SavingHint>()
        if (budget != null && budget > 0.0) {
            hints +=
                if (total > budget) {
                    SavingHint.OverBudget(total - budget)
                } else {
                    SavingHint.UnderBudget(budget - total)
                }
        }
        hints += grewCategories(categories, lastMonth)
        smallSpends(thisMonth, total)?.let { hints += it }
        thisMonth.maxByOrNull { it.amount }?.let { top ->
            hints += SavingHint.BiggestExpense(top.title, top.category, top.amount, top.occurredAtEpochMillis)
        }
        return hints
    }

    private fun grewCategories(
        categories: List<CategoryTotal>,
        lastMonth: List<Spend>,
    ): List<SavingHint.CategoryGrew> {
        val before = categoryTotals(lastMonth).associate { it.category.lowercase() to it.amount }
        return categories
            .mapNotNull { category ->
                val previous = before[category.category.lowercase()] ?: return@mapNotNull null
                if (previous > 0.0 && category.amount >= previous * GROWTH_MARGIN) {
                    SavingHint.CategoryGrew(category.category, category.amount, previous)
                } else {
                    null
                }
            }.sortedByDescending { it.now - it.before }
            .take(MAX_GREW_HINTS)
    }

    /** Purchases up to the month's typical purchase that, together, are a real part of the month. */
    private fun smallSpends(
        thisMonth: List<Spend>,
        total: Double,
    ): SavingHint.SmallSpendsAddUp? {
        if (thisMonth.size < MIN_SMALL_SPENDS || total <= 0.0) return null
        val limit = roundUpNicely(BudgetCoach.median(thisMonth.map { it.amount }))
        val small = thisMonth.filter { it.amount <= limit }
        val smallTotal = small.sumOf { it.amount }
        val share = (smallTotal / total * 100).toInt()
        return if (small.size >= MIN_SMALL_SPENDS && share >= MIN_SMALL_SHARE) {
            SavingHint.SmallSpendsAddUp(count = small.size, total = smallTotal, upTo = limit, share = share)
        } else {
            null
        }
    }

    /** Rounds up to 1, 2 or 5 times a power of ten, so "under 200" reads better than "under 173.50". */
    internal fun roundUpNicely(value: Double): Double {
        if (value <= 0.0) return 1.0
        val magnitude = 10.0.pow(kotlin.math.floor(log10(value)))
        val step = listOf(1.0, 2.0, 5.0, 10.0).first { it * magnitude >= value }
        return ceil(step * magnitude)
    }

    private const val UNCATEGORIZED = "Other"
    private const val GROWTH_MARGIN = 1.2
    private const val MAX_GREW_HINTS = 2
    private const val MIN_SMALL_SPENDS = 8
    private const val MIN_SMALL_SHARE = 10
}
