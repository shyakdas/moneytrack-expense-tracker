// Copyright (c) 2026 shyakdas

package com.moneytrack.profile.domain.usecase

import com.moneytrack.common.time.CurrentTimeProvider
import com.moneytrack.expense.domain.model.PaymentMethod
import com.moneytrack.profile.domain.model.ExportDateRange
import com.moneytrack.testutil.MainDispatcherRule
import com.moneytrack.transaction.domain.model.TransactionRecord
import com.moneytrack.transaction.domain.model.TransactionRecordType
import com.moneytrack.transaction.domain.repository.TransactionRepository
import io.mockk.every
import io.mockk.mockk
import java.time.Instant
import java.time.ZoneId
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class BuildTransactionExportUseCaseTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun invoke_usesSelectedDateRangeToQueryTransactions() = runTest {
        val currentTimeProvider = mockk<CurrentTimeProvider>()
        every { currentTimeProvider.now() } returns 1_774_692_000_000L
        val repository = FakeTransactionRepository()
        val useCase = BuildTransactionExportUseCase(
            transactionRepository = repository,
            currentTimeProvider = currentTimeProvider,
        )

        useCase(ExportDateRange.LAST_60_DAYS)

        val expectedStart = Instant.ofEpochMilli(1_774_692_000_000L)
            .atZone(ZoneId.systemDefault())
            .toLocalDate()
            .minusDays(59)
            .atStartOfDay(ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()
        assertEquals(expectedStart, repository.requestedFromEpochMillis)
    }

    @Test
    fun invoke_buildsCsvWithHeaderAndEscapedValues() = runTest {
        val currentTimeProvider = mockk<CurrentTimeProvider>()
        every { currentTimeProvider.now() } returns 1_774_692_000_000L
        val repository = FakeTransactionRepository(
            transactions = listOf(
                TransactionRecord(
                    id = 7,
                    title = "Dinner",
                    note = "Pizza, \"movie\" night",
                    amount = 450.0,
                    type = TransactionRecordType.EXPENSE,
                    category = "Food",
                    attachmentUri = null,
                    attachmentName = null,
                    attachmentType = null,
                    occurredAtEpochMillis = 1_774_688_400_000L,
                ),
            ),
        )
        val useCase = BuildTransactionExportUseCase(
            transactionRepository = repository,
            currentTimeProvider = currentTimeProvider,
        )

        val payload = useCase(ExportDateRange.LAST_30_DAYS)

        assertTrue(payload.fileName.startsWith("moneytrack-export-30-days-"))
        assertTrue(payload.content.contains("id,date,time,type,title,category,amount,note"))
        assertTrue(payload.content.contains("7,"))
        assertTrue(payload.content.contains("Dinner"))
        assertTrue(payload.content.contains("\"Pizza, \"\"movie\"\" night\""))
    }

    @Test
    fun invoke_addsPaidWithColumn() = runTest {
        val currentTimeProvider = mockk<CurrentTimeProvider>()
        every { currentTimeProvider.now() } returns 1_774_692_000_000L
        val repository = FakeTransactionRepository(
            transactions = listOf(
                TransactionRecord(
                    id = 8,
                    title = "Lunch",
                    note = null,
                    amount = 250.0,
                    type = TransactionRecordType.EXPENSE,
                    category = "Food",
                    attachmentUri = null,
                    attachmentName = null,
                    attachmentType = null,
                    occurredAtEpochMillis = 1_774_688_400_000L,
                    paymentMethod = PaymentMethod.GPAY,
                ),
            ),
        )
        val useCase = BuildTransactionExportUseCase(
            transactionRepository = repository,
            currentTimeProvider = currentTimeProvider,
        )

        val payload = useCase(ExportDateRange.LAST_30_DAYS)

        assertTrue(payload.content.contains("note,paid_with"))
        assertTrue(payload.content.lines().any { line -> line.startsWith("8,") && line.endsWith(",GPay") })
    }

    @Test
    fun report_totalsSpendingAndIncome_andGroupsCategoriesBiggestFirst() = runTest {
        val currentTimeProvider = mockk<CurrentTimeProvider>()
        every { currentTimeProvider.now() } returns 1_774_692_000_000L
        val repository = FakeTransactionRepository(
            transactions = listOf(
                record(id = 3, amount = 120.0, category = "food", occurredAt = 1_774_688_400_000L),
                record(id = 2, amount = 900.0, category = "Rent", occurredAt = 1_774_600_000_000L),
                record(id = 1, amount = 80.0, category = "Food", occurredAt = 1_774_500_000_000L),
                record(
                    id = 4,
                    amount = 5_000.0,
                    category = "Salary",
                    occurredAt = 1_774_400_000_000L,
                    type = TransactionRecordType.INCOME,
                ),
            ),
        )
        val useCase = BuildTransactionExportUseCase(
            transactionRepository = repository,
            currentTimeProvider = currentTimeProvider,
        )

        val payload = useCase.report(ExportDateRange.LAST_30_DAYS)

        assertTrue(payload.fileName.startsWith("moneytrack-report-30-days-"))
        assertTrue(payload.fileName.endsWith(".pdf"))
        assertEquals(1_100.0, payload.report.totalSpent, 0.0)
        assertEquals(5_000.0, payload.report.totalIncome, 0.0)
        assertEquals(listOf("Rent", "Food"), payload.report.categories.map { it.name })
        assertEquals(listOf(900.0, 200.0), payload.report.categories.map { it.amount })
        assertEquals(2, payload.report.categories.last().count)
        assertEquals(listOf(4L, 1L, 2L, 3L), payload.report.transactions.map { it.id })
    }

    private fun record(
        id: Long,
        amount: Double,
        category: String,
        occurredAt: Long,
        type: TransactionRecordType = TransactionRecordType.EXPENSE,
    ) = TransactionRecord(
        id = id,
        title = category,
        note = null,
        amount = amount,
        type = type,
        category = category,
        attachmentUri = null,
        attachmentName = null,
        attachmentType = null,
        occurredAtEpochMillis = occurredAt,
    )

    private class FakeTransactionRepository(
        private val transactions: List<TransactionRecord> = emptyList(),
    ) : TransactionRepository {
        var requestedFromEpochMillis: Long = Long.MIN_VALUE
            private set

        override fun observeTransactions(): Flow<List<TransactionRecord>> = emptyFlow()

        override fun observeRecentTransactions(limit: Int): Flow<List<TransactionRecord>> = emptyFlow()

        override suspend fun getTransactionsFrom(fromEpochMillis: Long): List<TransactionRecord> {
            requestedFromEpochMillis = fromEpochMillis
            return transactions
        }
    }
}
