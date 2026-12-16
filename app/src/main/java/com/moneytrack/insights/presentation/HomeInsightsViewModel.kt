// Copyright (c) 2026 shyakdas

package com.moneytrack.insights.presentation

import android.content.Context
import android.text.format.DateUtils
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.moneytrack.R
import com.moneytrack.analytics.AnalyticsTracker
import com.moneytrack.analytics.Events
import com.moneytrack.analytics.NoOpAnalyticsTracker
import com.moneytrack.home.domain.repository.BudgetRepository
import com.moneytrack.insights.budget.BudgetWarningChecker
import com.moneytrack.insights.budget.BudgetWarningText
import com.moneytrack.insights.data.InsightsSettings
import com.moneytrack.insights.data.InsightsSettingsRepository
import com.moneytrack.insights.data.PaymentDraftRepository
import com.moneytrack.insights.data.SummaryState
import com.moneytrack.insights.monthly.MonthlyStatementGenerator
import com.moneytrack.insights.monthly.StatementMonth
import com.moneytrack.insights.monthly.StatementText
import com.moneytrack.locale.CurrencyFormatter
import com.moneytrack.payment.PaymentDraft
import com.moneytrack.transaction.domain.model.TransactionRecord
import com.moneytrack.transaction.domain.model.TransactionRecordType
import com.moneytrack.transaction.domain.repository.TransactionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class InsightBanner(
    val key: String,
    val title: String,
    val body: String,
)

data class SummaryCard(
    val monthKey: String,
    val title: String,
    val totalText: String,
    val changeText: String,
    val firstNote: String?,
)

data class DraftItem(
    val id: String,
    val title: String,
    val amountText: String,
    val detail: String,
)

/** The smart cards on Home: this month's budget warning, last month's summary and payments waiting for review. */
data class HomeInsightsState(
    val warning: InsightBanner? = null,
    val summary: SummaryCard? = null,
    val drafts: List<DraftItem> = emptyList(),
)

@OptIn(ExperimentalCoroutinesApi::class)
@Suppress("LongParameterList")
@HiltViewModel
class HomeInsightsViewModel @Inject constructor(
    @param:ApplicationContext private val context: Context,
    transactionRepository: TransactionRepository,
    private val budgetRepository: BudgetRepository,
    private val settingsRepository: InsightsSettingsRepository,
    private val draftRepository: PaymentDraftRepository,
    private val statementGenerator: MonthlyStatementGenerator,
    private val currencyFormatter: CurrencyFormatter,
    private val analytics: AnalyticsTracker = NoOpAnalyticsTracker,
) : ViewModel() {

    private val dismissedWarnings = MutableStateFlow<Set<String>>(emptySet())
    private val month = StatementMonth.of(System.currentTimeMillis())
    private val transactions = transactionRepository.observeTransactions()

    private val warning = combine(
        settingsRepository.settings,
        transactions,
        budgetRepository.observeBudget(month.month, month.year),
        dismissedWarnings,
    ) { settings, records, budget, dismissed ->
        if (!settings.budgetWarnings) return@combine null
        val expenses = records.filter { it.type == TransactionRecordType.EXPENSE }
        BudgetWarningChecker.warningsFor(month, expenses, budget?.amount, System.currentTimeMillis())
            .firstOrNull { it.key !in dismissed }
            ?.let { warning ->
                val (title, body) = BudgetWarningText.titleAndBody(context, warning, month, ::format)
                InsightBanner(warning.key, title, body)
            }
    }

    private val summary = combine(settingsRepository.settings, settingsRepository.summary) { settings, state ->
        settings to state
    }.flatMapLatest { (settings, state) -> summaryFor(settings, state) }

    private val drafts = draftRepository.drafts.map { list -> list.map { it.toItem() } }

    val uiState: StateFlow<HomeInsightsState> = combine(warning, summary, drafts) { warning, summary, drafts ->
        HomeInsightsState(warning = warning, summary = summary, drafts = drafts)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), HomeInsightsState())

    fun dismissWarning(key: String) {
        dismissedWarnings.update { it + key }
        analytics.logEvent(Events.insightDismissed("budget_warning"))
    }

    fun dismissSummary() {
        viewModelScope.launch { settingsRepository.dismissSummary() }
        analytics.logEvent(Events.insightDismissed("monthly_summary"))
    }

    fun dismissDraft(id: String) {
        viewModelScope.launch { draftRepository.remove(id) }
        analytics.logEvent(Events.insightDismissed("payment_alert"))
    }

    private fun summaryFor(settings: InsightsSettings, state: SummaryState) =
        if (!settings.monthlySummary || state.isDismissed || state.monthKey != month.previous().key) {
            flowOf(null)
        } else {
            transactions.mapLatest { records -> summaryCard(month.previous(), records) }
        }

    private suspend fun summaryCard(lastMonth: StatementMonth, records: List<TransactionRecord>): SummaryCard? {
        val review = statementGenerator.review(lastMonth, records)
            ?.takeIf { statementGenerator.fileFor(lastMonth).exists() }
            ?: return null
        return SummaryCard(
            monthKey = lastMonth.key,
            title = context.getString(R.string.home_summary_title, lastMonth.monthName()),
            totalText = format(review.total),
            changeText = StatementText.change(context, review),
            firstNote = review.hints.firstOrNull()?.let { StatementText.hint(context, it, ::format) },
        )
    }

    private fun PaymentDraft.toItem(): DraftItem {
        val method = paymentMethod?.label
        val time = DateUtils.getRelativeTimeSpanString(
            postedAtEpochMillis,
            System.currentTimeMillis(),
            DateUtils.MINUTE_IN_MILLIS,
        ).toString()
        return DraftItem(
            id = id,
            title = merchant ?: context.getString(R.string.home_draft_unknown_payee),
            amountText = format(amount),
            detail = listOfNotNull(method, time).joinToString(" · "),
        )
    }

    private fun format(amount: Double): String = currencyFormatter.format(amount)

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
