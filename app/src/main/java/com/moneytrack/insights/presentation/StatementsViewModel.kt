// Copyright (c) 2026 shyakdas

package com.moneytrack.insights.presentation

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.moneytrack.crash.FirebaseCrashReporter
import com.moneytrack.insights.monthly.MonthlyStatementGenerator
import com.moneytrack.insights.monthly.StatementText
import com.moneytrack.locale.CurrencyFormatter
import com.moneytrack.transaction.domain.model.TransactionRecordType
import com.moneytrack.transaction.domain.repository.TransactionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class StatementListItem(
    val monthKey: String,
    val label: String,
    val totalText: String,
    val changeText: String,
)

/** The newest statement's notes on where the user could save, shown above the list. */
data class LatestStatementNotes(
    val monthKey: String,
    val title: String,
    val notes: List<String>,
)

data class StatementsUiState(
    val isLoading: Boolean = true,
    val items: List<StatementListItem> = emptyList(),
    val latest: LatestStatementNotes? = null,
)

@HiltViewModel
class StatementsViewModel @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val statementGenerator: MonthlyStatementGenerator,
    private val transactionRepository: TransactionRepository,
    private val currencyFormatter: CurrencyFormatter,
) : ViewModel() {

    private val _uiState = MutableStateFlow(StatementsUiState())
    val uiState: StateFlow<StatementsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch { load() }
    }

    private suspend fun load() {
        runCatching { statementGenerator.catchUp() }
            .onFailure { FirebaseCrashReporter.recordNonFatal(it, where = "statements_screen") }
        val saved = statementGenerator.savedStatements()
        val oldest = saved.lastOrNull()?.month
        val records = oldest?.let { transactionRepository.getTransactionsFrom(it.previous().startEpochMillis) }
            .orEmpty()
        val items = saved.map { statement ->
            val review = statementGenerator.review(statement.month, records)
            val spent = records.filter {
                it.type == TransactionRecordType.EXPENSE && it.occurredAtEpochMillis in statement.month
            }.sumOf { it.amount }
            StatementListItem(
                monthKey = statement.month.key,
                label = statement.month.label(),
                totalText = currencyFormatter.format(spent),
                changeText = review?.let { StatementText.change(context, it) }.orEmpty(),
            )
        }
        val latest = saved.firstOrNull()?.let { statement ->
            statementGenerator.review(statement.month, records)?.let { review ->
                LatestStatementNotes(
                    monthKey = statement.month.key,
                    title = statement.month.label(),
                    notes = StatementText.hints(context, review) { currencyFormatter.format(it) },
                )
            }
        }
        _uiState.update { StatementsUiState(isLoading = false, items = items, latest = latest) }
    }
}
