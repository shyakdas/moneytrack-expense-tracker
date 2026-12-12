// Copyright (c) 2026 shyakdas

package com.moneytrack.insights

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

class InsightsTest {
    @Test
    fun budgetWarning_onTrack_isNull() {
        assertNull(BudgetCoach.budgetWarning(budget = 30_000.0, spent = 9_000.0, dayOfMonth = 10, daysInMonth = 30))
        assertNull(BudgetCoach.budgetWarning(budget = null, spent = 9_000.0, dayOfMonth = 10, daysInMonth = 30))
    }

    @Test
    fun budgetWarning_aheadOfPace_projectsTheMonth() {
        val warning = BudgetCoach.budgetWarning(budget = 30_000.0, spent = 15_000.0, dayOfMonth = 10, daysInMonth = 30)
        assertEquals(BudgetWarning.AheadOfPace(projected = 45_000.0, budget = 30_000.0), warning)
    }

    @Test
    fun budgetWarning_paceWaitsForTheFifthDay() {
        assertNull(BudgetCoach.budgetWarning(budget = 30_000.0, spent = 5_000.0, dayOfMonth = 2, daysInMonth = 30))
    }

    @Test
    fun budgetWarning_nearlyUsedAndOver() {
        assertEquals(
            BudgetWarning.NearlyUsed(percentUsed = 85, daysLeft = 10),
            BudgetCoach.budgetWarning(budget = 20_000.0, spent = 17_000.0, dayOfMonth = 20, daysInMonth = 30),
        )
        assertEquals(
            BudgetWarning.OverBudget(spent = 21_000.0, budget = 20_000.0),
            BudgetCoach.budgetWarning(budget = 20_000.0, spent = 21_000.0, dayOfMonth = 28, daysInMonth = 30),
        )
    }

    @Test
    fun categoriesAboveUsual_needTwoMonthsAndAQuarterMore() {
        val warnings =
            BudgetCoach.categoriesAboveUsual(
                thisMonth = mapOf("Food" to 6_000.0, "Travel" to 1_000.0, "Gifts" to 5_000.0),
                pastMonths =
                    listOf(
                        mapOf("Food" to 4_000.0, "Travel" to 1_000.0, "Gifts" to 500.0),
                        mapOf("Food" to 4_400.0, "Travel" to 1_200.0),
                        mapOf("Food" to 3_800.0),
                    ),
            )
        assertEquals(listOf(BudgetWarning.CategoryAboveUsual("Food", 6_000.0, 4_000.0)), warnings)
    }

    @Test
    fun monthlyReview_totalsCategoriesDaysAndHints() {
        val day = 86_400_000L
        val thisMonth =
            List(10) { index -> Spend(100.0, "Snacks", "Snack", index * day) } +
                listOf(
                    Spend(5_000.0, "Rent", "Rent", 0L),
                    Spend(3_000.0, "Food", "Dinner out", 3 * day),
                )
        val lastMonth = listOf(Spend(2_000.0, "Food", "Groceries", 0L), Spend(5_000.0, "Rent", "Rent", 0L))
        val review =
            MonthlyReviewBuilder.build(
                thisMonth = thisMonth,
                lastMonth = lastMonth,
                budget = 8_000.0,
                daysInMonth = 31,
                dayOfMonth = { epoch -> (epoch / day).toInt() + 1 },
            )
        assertEquals(9_000.0, review.total)
        assertEquals(12, review.count)
        assertEquals(28, review.changePercent)
        assertEquals("Rent", review.categories.first().category)
        assertEquals(5_100.0, review.dailyTotals[0])
        assertEquals(31, review.dailyTotals.size)
        assertEquals(SavingHint.OverBudget(1_000.0), review.hints[0])
        assertEquals(SavingHint.CategoryGrew("Food", 3_000.0, 2_000.0), review.hints[1])
        val small = review.hints.filterIsInstance<SavingHint.SmallSpendsAddUp>().single()
        assertEquals(10, small.count)
        assertEquals(1_000.0, small.total)
        val biggest = review.hints.last()
        assertIs<SavingHint.BiggestExpense>(biggest)
        assertEquals("Rent", biggest.title)
    }

    @Test
    fun emptyMonth_hasNoHints() {
        val review = MonthlyReviewBuilder.build(emptyList(), emptyList(), null, 30) { 1 }
        assertEquals(0.0, review.total)
        assertNull(review.previousTotal)
        assertTrue(review.hints.isEmpty())
    }

    @Test
    fun roundUpNicely_givesReadableLimits() {
        assertEquals(200.0, MonthlyReviewBuilder.roundUpNicely(173.5))
        assertEquals(500.0, MonthlyReviewBuilder.roundUpNicely(240.0))
        assertEquals(100.0, MonthlyReviewBuilder.roundUpNicely(100.0))
        assertEquals(1_000.0, MonthlyReviewBuilder.roundUpNicely(501.0))
    }
}
