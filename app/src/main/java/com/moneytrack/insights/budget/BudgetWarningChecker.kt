// Copyright (c) 2026 shyakdas

package com.moneytrack.insights.budget

import android.content.Context
import com.moneytrack.R
import com.moneytrack.home.domain.repository.BudgetRepository
import com.moneytrack.insights.BudgetCoach
import com.moneytrack.insights.BudgetWarning
import com.moneytrack.insights.data.InsightsPreferences
import com.moneytrack.insights.data.InsightsSettingsRepository
import com.moneytrack.insights.monthly.StatementMonth
import com.moneytrack.insights.notification.InsightNotifications
import com.moneytrack.locale.CurrencyFormatter
import com.moneytrack.transaction.domain.model.TransactionRecord
import com.moneytrack.transaction.domain.model.TransactionRecordType
import com.moneytrack.transaction.domain.repository.TransactionRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.first
import java.util.Calendar
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Looks at this month's spending after each change and sends a budget warning when one is new this month: over
 * budget, most of it used early, ahead of the budget's pace, or a category well above its usual month.
 */
@Singleton
class BudgetWarningChecker @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val transactionRepository: TransactionRepository,
    private val budgetRepository: BudgetRepository,
    private val settingsRepository: InsightsSettingsRepository,
    private val currencyFormatter: CurrencyFormatter,
) {
    suspend fun check(nowEpochMillis: Long = System.currentTimeMillis()) {
        if (!settingsRepository.settings.first().budgetWarnings) return
        val month = StatementMonth.of(nowEpochMillis)
        val historyStart = month.previous().previous().previous().startEpochMillis
        val expenses = transactionRepository.getTransactionsFrom(historyStart)
            .filter { it.type == TransactionRecordType.EXPENSE }
        val budget = budgetRepository.observeBudget(month.month, month.year).first()?.amount
        warningsFor(month, expenses, budget, nowEpochMillis).forEach { warning ->
            val key = month.key + InsightsPreferences.KEY_SEPARATOR + warning.key
            if (settingsRepository.markWarningSent(key)) notify(key, warning, month)
        }
    }

    private fun notify(
        key: String,
        warning: BudgetWarning,
        month: StatementMonth,
    ) {
        val (title, body) = BudgetWarningText.titleAndBody(context, warning, month, currencyFormatter::format)
        InsightNotifications.showBudgetWarning(context, key, title, body)
    }

    companion object {
        /** The budget warning for this month, then any categories above their usual month. */
        fun warningsFor(
            month: StatementMonth,
            expenses: List<TransactionRecord>,
            budget: Double?,
            nowEpochMillis: Long,
        ): List<BudgetWarning> {
            val thisMonth = expenses.filter { it.occurredAtEpochMillis in month }
            val day = Calendar.getInstance().apply { timeInMillis = nowEpochMillis }.get(Calendar.DAY_OF_MONTH)
            val overall = BudgetCoach.budgetWarning(
                budget = budget,
                spent = thisMonth.sumOf { it.amount },
                dayOfMonth = day,
                daysInMonth = month.daysInMonth,
            )
            val past = listOf(month.previous(), month.previous().previous(), month.previous().previous().previous())
                .map { pastMonth -> expenses.filter { it.occurredAtEpochMillis in pastMonth }.byCategory() }
            val categories = BudgetCoach.categoriesAboveUsual(thisMonth.byCategory(), past)
            return listOfNotNull(overall) + categories
        }

        private fun List<TransactionRecord>.byCategory(): Map<String, Double> =
            groupBy { it.category.trim() }.mapValues { (_, items) -> items.sumOf { it.amount } }
    }
}

/** The words for a budget warning, shared by the notification and the card on Home. */
object BudgetWarningText {
    fun titleAndBody(
        context: Context,
        warning: BudgetWarning,
        month: StatementMonth,
        format: (Double) -> String,
    ): Pair<String, String> = when (warning) {
        is BudgetWarning.OverBudget -> context.getString(R.string.budget_warning_over_title) to
            context.getString(
                R.string.budget_warning_over_body,
                month.monthName(),
                format(warning.spent - warning.budget),
            )
        is BudgetWarning.NearlyUsed -> context.getString(R.string.budget_warning_nearly_title) to
            context.resources.getQuantityString(
                R.plurals.budget_warning_nearly_body,
                warning.daysLeft,
                warning.percentUsed,
                month.monthName(),
                warning.daysLeft,
            )
        is BudgetWarning.AheadOfPace -> context.getString(R.string.budget_warning_pace_title) to
            context.getString(
                R.string.budget_warning_pace_body,
                format(warning.projected),
                month.monthName(),
                format(warning.budget),
            )
        is BudgetWarning.CategoryAboveUsual ->
            context.getString(R.string.budget_warning_category_title, warning.category) to
                context.getString(
                    R.string.budget_warning_category_body,
                    format(warning.spent),
                    warning.category,
                    format(warning.usual),
                )
    }
}
