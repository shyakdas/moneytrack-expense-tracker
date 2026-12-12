// Copyright (c) 2026 shyakdas

package com.moneytrack.expense.data.repository

import com.moneytrack.data.local.db.dao.RecurringExpenseDao
import com.moneytrack.data.local.db.dao.TransactionDao
import com.moneytrack.data.local.db.entity.RecurringExpenseEntity
import com.moneytrack.data.local.db.entity.TransactionEntity
import com.moneytrack.expense.domain.model.ExpenseSubmissionResult
import com.moneytrack.expense.domain.model.RecurringExpenseSchedule
import com.moneytrack.expense.domain.model.RepeatFrequency
import com.moneytrack.expense.domain.model.RepeatSchedule
import com.moneytrack.expense.domain.model.SubmitExpenseRequest
import com.moneytrack.expense.domain.repository.ExpenseRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ExpenseRepositoryImpl @Inject constructor(
    private val transactionDao: TransactionDao,
    private val recurringExpenseDao: RecurringExpenseDao,
) : ExpenseRepository {

    override suspend fun submitExpense(request: SubmitExpenseRequest): ExpenseSubmissionResult {
        val now = System.currentTimeMillis()
        val transactionId = transactionDao.insert(
            request.toTransactionEntity(
                occurredAtEpochMillis = request.occurredAtEpochMillis,
                createdAtEpochMillis = now,
            ),
        )

        return createRecurringExpenseResult(
            request = request,
            createdAtEpochMillis = now,
            sourceTransactionId = transactionId,
        )
            ?: ExpenseSubmissionResult()
    }

    override suspend fun processRecurringExpense(recurringExpenseId: Long): RecurringExpenseSchedule? {
        val recurringExpense = recurringExpenseDao.getById(recurringExpenseId) ?: return null
        transactionDao.insert(
            recurringExpense.toTransactionEntity(
                occurredAtEpochMillis = recurringExpense.nextRunAtEpochMillis,
                createdAtEpochMillis = System.currentTimeMillis(),
            ),
        )
        // The original expense's date keeps a monthly repeat on its day, like the 31st.
        val anchorEpochMillis = recurringExpense.sourceTransactionId
            ?.let { sourceId -> transactionDao.getById(sourceId)?.occurredAtEpochMillis }
            ?: recurringExpense.nextRunAtEpochMillis
        val nextRunAtEpochMillis = RecurrenceCalculator.nextRunAt(
            fromEpochMillis = recurringExpense.nextRunAtEpochMillis,
            frequency = RepeatFrequency.valueOf(recurringExpense.frequency),
            anchorEpochMillis = anchorEpochMillis,
        )
        return if (nextRunAtEpochMillis <= recurringExpense.endAtEpochMillis) {
            recurringExpenseDao.updateNextRunAt(
                id = recurringExpense.id,
                nextRunAtEpochMillis = nextRunAtEpochMillis,
            )
            RecurringExpenseSchedule(
                id = recurringExpense.id,
                nextRunAtEpochMillis = nextRunAtEpochMillis,
            )
        } else {
            recurringExpenseDao.deleteById(recurringExpense.id)
            null
        }
    }

    override suspend fun getActiveRecurringSchedules(): List<RecurringExpenseSchedule> =
        recurringExpenseDao.getAll().map { recurringExpense ->
            RecurringExpenseSchedule(
                id = recurringExpense.id,
                nextRunAtEpochMillis = recurringExpense.nextRunAtEpochMillis,
            )
        }


    private suspend fun createRecurringExpenseResult(
        request: SubmitExpenseRequest,
        createdAtEpochMillis: Long,
        sourceTransactionId: Long,
    ): ExpenseSubmissionResult? {
        val repeatSchedule = request.repeatSchedule ?: return null
        val nextRunAtEpochMillis = RecurrenceCalculator.nextRunAt(
            fromEpochMillis = request.occurredAtEpochMillis,
            frequency = repeatSchedule.frequency,
        )
        val recurringExpenseId = recurringExpenseDao.insert(
            RecurringExpenseEntity(
                amount = request.amount,
                note = request.description,
                category = request.category,
                frequency = repeatSchedule.frequency.name,
                endAtEpochMillis = repeatSchedule.endAtEpochMillis,
                nextRunAtEpochMillis = nextRunAtEpochMillis,
                createdAtEpochMillis = createdAtEpochMillis,
                sourceTransactionId = sourceTransactionId,
                paymentMethod = request.paymentMethod?.name,
            ),
        )
        return ExpenseSubmissionResult(
            recurringExpenseId = recurringExpenseId,
            nextRunAtEpochMillis = nextRunAtEpochMillis,
        )
    }
}

private fun SubmitExpenseRequest.toTransactionEntity(
    occurredAtEpochMillis: Long,
    createdAtEpochMillis: Long,
): TransactionEntity = TransactionEntity(
    title = category,
    note = description?.takeIf { it.isNotBlank() },
    amount = amount,
    type = EXPENSE_TYPE,
    category = category,
    attachmentUri = attachmentUri,
    attachmentName = attachmentName,
    attachmentType = attachmentType,
    occurredAtEpochMillis = occurredAtEpochMillis,
    createdAtEpochMillis = createdAtEpochMillis,
    paymentMethod = paymentMethod?.name,
)

private fun RecurringExpenseEntity.toTransactionEntity(
    occurredAtEpochMillis: Long,
    createdAtEpochMillis: Long,
): TransactionEntity = TransactionEntity(
    title = category,
    note = note?.takeIf { it.isNotBlank() },
    amount = amount,
    type = EXPENSE_TYPE,
    category = category,
    occurredAtEpochMillis = occurredAtEpochMillis,
    createdAtEpochMillis = createdAtEpochMillis,
    paymentMethod = paymentMethod,
)

private const val EXPENSE_TYPE = "expense"
