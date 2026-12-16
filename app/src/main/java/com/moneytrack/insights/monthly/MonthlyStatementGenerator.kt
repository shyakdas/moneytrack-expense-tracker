// Copyright (c) 2026 shyakdas

package com.moneytrack.insights.monthly

import android.content.Context
import com.moneytrack.R
import com.moneytrack.home.domain.repository.BudgetRepository
import com.moneytrack.insights.MonthlyReview
import com.moneytrack.insights.MonthlyReviewBuilder
import com.moneytrack.insights.Spend
import com.moneytrack.insights.data.InsightsSettingsRepository
import com.moneytrack.insights.notification.InsightNotifications
import com.moneytrack.locale.CurrencyFormatter
import com.moneytrack.performance.PerformanceMonitor
import com.moneytrack.performance.TraceKey
import com.moneytrack.performance.TraceName
import com.moneytrack.performance.measure
import com.moneytrack.profile.domain.model.ExportCategoryTotal
import com.moneytrack.profile.domain.model.ExportReport
import com.moneytrack.profile.presentation.StatementPdfContent
import com.moneytrack.profile.presentation.writeStatementPdf
import com.moneytrack.transaction.domain.model.TransactionRecord
import com.moneytrack.transaction.domain.model.TransactionRecordType
import com.moneytrack.transaction.domain.repository.TransactionRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

/** A month that has a saved statement, with the numbers shown in the list. */
data class SavedStatement(
    val month: StatementMonth,
    val file: File,
)

/**
 * Makes a PDF statement for each finished month that had spending, on the phone, whether or not the app was opened
 * that day. It runs from the month-end alarm and again whenever the app starts, so a missed alarm is caught up.
 */
@Singleton
class MonthlyStatementGenerator @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val transactionRepository: TransactionRepository,
    private val budgetRepository: BudgetRepository,
    private val settingsRepository: InsightsSettingsRepository,
    private val currencyFormatter: CurrencyFormatter,
    private val performance: PerformanceMonitor,
) {
    private val mutex = Mutex()

    val directory: File
        get() = File(context.filesDir, STATEMENTS_DIRECTORY)

    fun fileFor(month: StatementMonth): File = File(directory, "${month.key}.pdf")

    /** Saved statements, newest first. */
    fun savedStatements(): List<SavedStatement> =
        directory.listFiles { file -> file.extension == "pdf" }
            .orEmpty()
            .mapNotNull { file -> StatementMonth.fromKey(file.nameWithoutExtension)?.let { SavedStatement(it, file) } }
            .sortedByDescending { it.month }

    /** Writes any missing statements for the last [MONTHS_BACK] finished months and announces last month's. */
    suspend fun catchUp(nowEpochMillis: Long = System.currentTimeMillis()) = mutex.withLock {
        withContext(Dispatchers.IO) {
            val lastMonth = StatementMonth.of(nowEpochMillis).previous()
            val months = generateSequence(lastMonth) { it.previous() }.take(MONTHS_BACK).toList()
            val missing = months.filterNot { fileFor(it).exists() }
            if (missing.isEmpty()) return@withContext
            performance.createTrace(TraceName.STATEMENTS_CATCH_UP).measure { trace ->
                val records = transactionRepository.getTransactionsFrom(months.last().previous().startEpochMillis)
                var writtenCount = 0L
                missing.forEach { month ->
                    val review = review(month, records) ?: return@forEach
                    val written = write(month, records.filter { it.occurredAtEpochMillis in month }, review)
                    if (written) writtenCount++
                    if (written && month == lastMonth) announce(month, review)
                }
                trace.putMetric(TraceKey.STATEMENTS_WRITTEN, writtenCount)
            }
        }
    }

    /** Builds a month's review from its expenses, or null when the month had none. */
    suspend fun review(month: StatementMonth, records: List<TransactionRecord>): MonthlyReview? {
        val expenses = records.filter { it.type == TransactionRecordType.EXPENSE }
        val thisMonth = expenses.filter { it.occurredAtEpochMillis in month }
        if (thisMonth.isEmpty()) return null
        val previous = month.previous()
        val lastMonth = expenses.filter { it.occurredAtEpochMillis in previous }
        return MonthlyReviewBuilder.build(
            thisMonth = thisMonth.map { it.toSpend() },
            lastMonth = lastMonth.map { it.toSpend() },
            budget = budgetRepository.observeBudget(month.month, month.year).first()?.amount,
            daysInMonth = month.daysInMonth,
            dayOfMonth = StatementMonth::dayOfMonth,
        ).let { review -> if (lastMonth.isEmpty()) review.copy(previousTotal = null) else review }
    }

    fun deleteAll() {
        directory.deleteRecursively()
    }

    private fun write(
        month: StatementMonth,
        records: List<TransactionRecord>,
        review: MonthlyReview,
    ): Boolean {
        val sorted = records.sortedBy { it.occurredAtEpochMillis }
        val report = ExportReport(
            fromEpochMillis = month.startEpochMillis,
            toEpochMillis = month.endEpochMillisExclusive - 1,
            totalSpent = review.total,
            totalIncome = sorted.filter { it.type == TransactionRecordType.INCOME }.sumOf { it.amount },
            categories = review.categories.map { ExportCategoryTotal(it.category, it.amount, it.count) },
            transactions = sorted,
        )
        val content = StatementPdfContent(
            title = StatementText.title(context, month),
            changeText = StatementText.change(context, review),
            budgetUsedText = StatementText.budgetUsed(context, review),
            dailyTotals = review.dailyTotals,
            savingNotes = StatementText.hints(context, review, ::format),
        )
        return writeStatementPdf(context, fileFor(month), report, content, ::format)
    }

    private suspend fun announce(month: StatementMonth, review: MonthlyReview) {
        if (settingsRepository.summary.first().monthKey == month.key) return
        settingsRepository.setLatestSummary(month.key)
        if (!settingsRepository.settings.first().monthlySummary) return
        InsightNotifications.showSummary(
            context = context,
            title = context.getString(R.string.summary_notification_title, month.monthName()),
            body = context.getString(R.string.summary_notification_body, format(review.total), month.monthName()),
        )
    }

    private fun format(amount: Double): String = currencyFormatter.format(amount)

    private fun TransactionRecord.toSpend(): Spend = Spend(
        amount = amount,
        category = category.trim(),
        title = note?.takeIf { it.isNotBlank() } ?: title,
        occurredAtEpochMillis = occurredAtEpochMillis,
    )

    private companion object {
        const val STATEMENTS_DIRECTORY = "statements"
        const val MONTHS_BACK = 12
    }
}
