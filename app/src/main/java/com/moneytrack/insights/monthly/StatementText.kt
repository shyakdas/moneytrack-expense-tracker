// Copyright (c) 2026 shyakdas

package com.moneytrack.insights.monthly

import android.content.Context
import com.moneytrack.R
import com.moneytrack.insights.MonthlyReview
import com.moneytrack.insights.SavingHint
import java.text.DateFormat
import java.util.Date
import kotlin.math.abs
import kotlin.math.roundToInt

/** The words for a month's review, shared by the PDF statement, the notification and the screens. */
object StatementText {

    fun title(context: Context, month: StatementMonth): String =
        context.getString(R.string.statement_title, month.label())

    /** "12% more", "8% less", "Same as last month" or "Not available". */
    fun change(context: Context, review: MonthlyReview): String {
        val percent = review.changePercent ?: return context.getString(R.string.statement_not_available)
        return when {
            percent > 0 -> context.getString(R.string.statement_change_more, percent)
            percent < 0 -> context.getString(R.string.statement_change_less, abs(percent))
            else -> context.getString(R.string.statement_change_same)
        }
    }

    /** "84%" of the budget, or "No budget". */
    fun budgetUsed(context: Context, review: MonthlyReview): String {
        val budget = review.budget?.takeIf { it > 0.0 } ?: return context.getString(R.string.statement_no_budget)
        return context.getString(R.string.statement_percent, (review.total / budget * PERCENT).roundToInt())
    }

    fun hints(
        context: Context,
        review: MonthlyReview,
        formatAmount: (Double) -> String,
    ): List<String> = review.hints.map { hint -> hint(context, hint, formatAmount) }

    fun hint(
        context: Context,
        hint: SavingHint,
        formatAmount: (Double) -> String,
    ): String = when (hint) {
        is SavingHint.CategoryGrew -> context.getString(
            R.string.statement_hint_category_grew,
            formatAmount(hint.now),
            hint.category,
            formatAmount(hint.before),
        )
        is SavingHint.SmallSpendsAddUp -> context.resources.getQuantityString(
            R.plurals.statement_hint_small_spends,
            hint.count,
            hint.count,
            formatAmount(hint.upTo),
            formatAmount(hint.total),
            hint.share,
        )
        is SavingHint.BiggestExpense -> context.getString(
            R.string.statement_hint_biggest,
            hint.title,
            formatAmount(hint.amount),
            DateFormat.getDateInstance(DateFormat.MEDIUM).format(Date(hint.at)),
        )
        is SavingHint.OverBudget -> context.getString(R.string.statement_hint_over_budget, formatAmount(hint.by))
        is SavingHint.UnderBudget -> context.getString(R.string.statement_hint_under_budget, formatAmount(hint.by))
    }

    private const val PERCENT = 100
}
