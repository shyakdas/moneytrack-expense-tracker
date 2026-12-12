// Copyright (c) 2026 shyakdas

package com.moneytrack.transaction.data.repository

import com.moneytrack.common.time.CurrentTimeProvider
import com.moneytrack.data.local.db.dao.RecurringExpenseDao
import com.moneytrack.data.local.db.dao.TransactionDao
import com.moneytrack.data.local.db.entity.RecurringExpenseEntity
import com.moneytrack.data.local.db.entity.TransactionEntity
import com.moneytrack.expense.data.repository.RecurrenceCalculator
import com.moneytrack.expense.domain.model.ExpenseSubmissionResult
import com.moneytrack.expense.domain.model.PaymentMethod
import com.moneytrack.expense.domain.model.RepeatFrequency
import com.moneytrack.expense.domain.model.RepeatSchedule
import com.moneytrack.transaction.domain.model.TransactionRecord
import com.moneytrack.transaction.domain.model.TransactionRecordType
import com.moneytrack.transaction.domain.repository.TransactionRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

@Singleton
class TransactionRepositoryImpl @Inject constructor(
    private val transactionDao: TransactionDao,
    private val recurringExpenseDao: RecurringExpenseDao,
    private val currentTimeProvider: CurrentTimeProvider,
) : TransactionRepository {

    override fun observeTransactions(): Flow<List<TransactionRecord>> =
        transactionDao.observeTransactions().map { transactions ->
            transactions.map(TransactionEntity::toDomain)
        }

    override fun observeRecentTransactions(limit: Int): Flow<List<TransactionRecord>> =
        transactionDao.observeRecentTransactions(limit = limit).map { transactions ->
            transactions.map(TransactionEntity::toDomain)
        }

    override suspend fun getTransactionsFrom(fromEpochMillis: Long): List<TransactionRecord> =
        transactionDao.getTransactionsFrom(fromEpochMillis = fromEpochMillis)
            .map(TransactionEntity::toDomain)

    override suspend fun getTransactionById(id: Long): TransactionRecord? =
        transactionDao.getById(id)?.toDomain()

    override suspend fun getRepeatScheduleForTransaction(id: Long): RepeatSchedule? {
        val recurringExpense = recurringExpenseDao.getBySourceTransactionId(id) ?: return null
        return RepeatSchedule(
            frequency = RepeatFrequency.valueOf(recurringExpense.frequency),
            endAtEpochMillis = recurringExpense.endAtEpochMillis,
        )
    }

    override suspend fun updateExpenseTransaction(
        id: Long,
        amount: Double,
        note: String?,
        category: String,
        attachmentUri: String?,
        attachmentName: String?,
        attachmentType: String?,
        occurredAtEpochMillis: Long,
        repeatSchedule: RepeatSchedule?,
        paymentMethod: PaymentMethod?,
    ): ExpenseSubmissionResult {
        transactionDao.updateExpenseById(
            id = id,
            title = category,
            note = note?.takeIf(String::isNotBlank),
            amount = amount,
            category = category,
            attachmentUri = attachmentUri?.takeIf(String::isNotBlank),
            attachmentName = attachmentName?.takeIf(String::isNotBlank),
            attachmentType = attachmentType?.takeIf(String::isNotBlank),
            occurredAtEpochMillis = occurredAtEpochMillis,
            paymentMethod = paymentMethod?.name,
        )

        val existingRepeat = recurringExpenseDao.getBySourceTransactionId(id)
        recurringExpenseDao.deleteBySourceTransactionId(sourceTransactionId = id)
        if (repeatSchedule == null) return ExpenseSubmissionResult()

        val nextRunAtEpochMillis = if (existingRepeat == null) {
            RecurrenceCalculator.nextRunAt(
                fromEpochMillis = occurredAtEpochMillis,
                frequency = repeatSchedule.frequency,
            )
        } else {
            // The repeat was already running and has added its past runs, so carry on from where it was
            // (or from now) instead of starting again after the first date and adding those runs twice.
            RecurrenceCalculator.firstRunNotBefore(
                anchorEpochMillis = occurredAtEpochMillis,
                frequency = repeatSchedule.frequency,
                notBeforeEpochMillis = minOf(existingRepeat.nextRunAtEpochMillis, currentTimeProvider.now()),
            )
        }
        val recurringExpenseId = recurringExpenseDao.insert(
            RecurringExpenseEntity(
                amount = amount,
                note = note?.takeIf(String::isNotBlank),
                category = category,
                frequency = repeatSchedule.frequency.name,
                endAtEpochMillis = repeatSchedule.endAtEpochMillis,
                nextRunAtEpochMillis = nextRunAtEpochMillis,
                createdAtEpochMillis = currentTimeProvider.now(),
                sourceTransactionId = id,
                paymentMethod = paymentMethod?.name,
            ),
        )
        return ExpenseSubmissionResult(
            recurringExpenseId = recurringExpenseId,
            nextRunAtEpochMillis = nextRunAtEpochMillis,
        )
    }

    override suspend fun deleteTransaction(id: Long) {
        transactionDao.deleteById(id)
        // Deleting an expense that repeats stops the repeat too; its alarm finds nothing and cancels itself.
        recurringExpenseDao.deleteBySourceTransactionId(sourceTransactionId = id)
    }

    override fun observeHasPaymentMethod(): Flow<Boolean> = transactionDao.observeHasPaymentMethod()
}


private fun TransactionEntity.toDomain(): TransactionRecord = TransactionRecord(
    id = id,
    title = title,
    note = note,
    amount = amount,
    type = if (type.equals(EXPENSE_TYPE, ignoreCase = true)) {
        TransactionRecordType.EXPENSE
    } else {
        TransactionRecordType.INCOME
    },
    category = category,
    attachmentUri = attachmentUri,
    attachmentName = attachmentName,
    attachmentType = attachmentType,
    occurredAtEpochMillis = occurredAtEpochMillis,
    paymentMethod = PaymentMethod.fromStoredValue(paymentMethod),
)

private const val EXPENSE_TYPE = "expense"
