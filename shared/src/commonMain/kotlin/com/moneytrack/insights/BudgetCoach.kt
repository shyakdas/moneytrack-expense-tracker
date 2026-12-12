// Copyright (c) 2026 shyakdas

@file:Suppress("MagicNumber")

package com.moneytrack.insights

/** A heads-up about this month's spending, worked out on the phone from the user's own expenses. */
sealed interface BudgetWarning {
    /** A stable name for this warning in this month, so each one is sent once. */
    val key: String

    /** Spending has passed the monthly budget. */
    data class OverBudget(
        val spent: Double,
        val budget: Double,
    ) : BudgetWarning {
        override val key: String = "over"
    }

    /** Most of the budget is gone with days still left. */
    data class NearlyUsed(
        val percentUsed: Int,
        val daysLeft: Int,
    ) : BudgetWarning {
        override val key: String = "nearly"
    }

    /** At this month's pace the total will pass the budget. */
    data class AheadOfPace(
        val projected: Double,
        val budget: Double,
    ) : BudgetWarning {
        override val key: String = "pace"
    }

    /** One category is well above what the user usually spends on it in a month. */
    data class CategoryAboveUsual(
        val category: String,
        val spent: Double,
        val usual: Double,
    ) : BudgetWarning {
        override val key: String = "category:${category.lowercase()}"
    }
}

/**
 * Compares this month's spending with the budget and with the user's own past months. It warns only when the
 * numbers are clear: a quarter ahead of the budget's pace, most of the budget used early, or a category a quarter
 * above its usual month.
 */
object BudgetCoach {
    /** The one budget warning that matters most right now, or null when spending is on track. */
    fun budgetWarning(
        budget: Double?,
        spent: Double,
        dayOfMonth: Int,
        daysInMonth: Int,
    ): BudgetWarning? {
        if (budget == null || budget <= 0.0 || spent <= 0.0) return null
        val daysLeft = daysInMonth - dayOfMonth
        val used = spent / budget
        val projected = spent / dayOfMonth * daysInMonth
        return when {
            used >= 1.0 -> BudgetWarning.OverBudget(spent = spent, budget = budget)
            used >= NEARLY_USED && daysLeft >= MIN_DAYS_LEFT ->
                BudgetWarning.NearlyUsed(percentUsed = (used * 100).toInt(), daysLeft = daysLeft)
            dayOfMonth >= MIN_DAYS_FOR_PACE && projected >= budget * PACE_MARGIN ->
                BudgetWarning.AheadOfPace(projected = projected, budget = budget)
            else -> null
        }
    }

    /**
     * Categories this month that are a quarter above their usual month. Usual is the middle value of the past
     * months that had spending in that category, and needs at least two such months to count.
     */
    fun categoriesAboveUsual(
        thisMonth: Map<String, Double>,
        pastMonths: List<Map<String, Double>>,
    ): List<BudgetWarning.CategoryAboveUsual> =
        thisMonth
            .mapNotNull { (category, spent) ->
                val history = pastMonths.mapNotNull { month -> month[category]?.takeIf { it > 0.0 } }
                if (history.size < MIN_MONTHS_OF_HISTORY) return@mapNotNull null
                val usual = median(history)
                if (spent >= usual * CATEGORY_MARGIN) {
                    BudgetWarning.CategoryAboveUsual(category = category, spent = spent, usual = usual)
                } else {
                    null
                }
            }.sortedByDescending { it.spent - it.usual }

    internal fun median(values: List<Double>): Double {
        val sorted = values.sorted()
        val middle = sorted.size / 2
        return if (sorted.size % 2 == 1) sorted[middle] else (sorted[middle - 1] + sorted[middle]) / 2
    }

    private const val NEARLY_USED = 0.8
    private const val MIN_DAYS_LEFT = 5
    private const val MIN_DAYS_FOR_PACE = 5
    private const val PACE_MARGIN = 1.25
    private const val CATEGORY_MARGIN = 1.25
    private const val MIN_MONTHS_OF_HISTORY = 2
}
