// Copyright (c) 2026 shyakdas

package com.moneytrack.transaction.data.repository

import com.moneytrack.common.time.CurrentTimeProvider
import com.moneytrack.data.local.db.entity.TransactionEntity
import com.moneytrack.expense.data.repository.ExpenseRepositoryImpl
import com.moneytrack.expense.domain.model.PaymentMethod
import com.moneytrack.expense.domain.model.RepeatFrequency
import com.moneytrack.expense.domain.model.RepeatSchedule
import com.moneytrack.expense.domain.model.SubmitExpenseRequest
import com.moneytrack.testutil.FakeRecurringExpenseDao
import com.moneytrack.testutil.FakeTransactionDao
import com.moneytrack.transaction.domain.model.TransactionRecordType
import io.mockk.every
import io.mockk.mockk
import java.util.Calendar
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TransactionRepositoryImplTest {

    private val transactionDao = FakeTransactionDao()
    private val recurringDao = FakeRecurringExpenseDao()
    private var currentTime = date(2026, Calendar.JUNE, 10)
    private val clock = mockk<CurrentTimeProvider> { every { now() } answers { currentTime } }
    private val repository = TransactionRepositoryImpl(transactionDao, recurringDao, clock)
    private val expenses = ExpenseRepositoryImpl(transactionDao, recurringDao)

    @Test
    fun deleteTransaction_removesTheRow() = runTest {
        val id = expenses.submitExpense(request()).let { transactionDao.rows.value.single().id }

        repository.deleteTransaction(id)

        assertTrue(repository.observeTransactions().first().isEmpty())
    }

    @Test
    fun deletingARepeatingExpense_stopsTheRepeat() = runTest {
        expenses.submitExpense(request(repeat = monthlyUntilEndOfYear()))
        val id = transactionDao.rows.value.single().id

        repository.deleteTransaction(id)

        assertTrue(recurringDao.rows.isEmpty())
        assertTrue(expenses.getActiveRecurringSchedules().isEmpty())
    }

    @Test
    fun deletingOneRunOfARepeat_keepsTheRepeatGoing() = runTest {
        val result = expenses.submitExpense(request(repeat = monthlyUntilEndOfYear()))
        expenses.processRecurringExpense(result.recurringExpenseId!!)
        val run = transactionDao.rows.value.maxBy { it.occurredAtEpochMillis }

        repository.deleteTransaction(run.id)

        assertEquals(1, recurringDao.rows.size)
    }

    @Test
    fun editingAnExpense_updatesEveryField() = runTest {
        expenses.submitExpense(request())
        val id = transactionDao.rows.value.single().id
        val newDate = date(2026, Calendar.MAY, 2)

        repository.updateExpenseTransaction(
            id = id,
            amount = 999.0,
            note = " ",
            category = "Transport",
            attachmentUri = "content://bill",
            attachmentName = "bill.jpg",
            attachmentType = "IMAGE",
            occurredAtEpochMillis = newDate,
            repeatSchedule = null,
            paymentMethod = PaymentMethod.CASH,
        )

        val record = repository.getTransactionById(id)!!
        assertEquals(999.0, record.amount, 0.0)
        assertEquals("Transport", record.category)
        assertEquals("Transport", record.title)
        assertNull(record.note)
        assertEquals("content://bill", record.attachmentUri)
        assertEquals(newDate, record.occurredAtEpochMillis)
        assertEquals(PaymentMethod.CASH, record.paymentMethod)
        assertEquals(TransactionRecordType.EXPENSE, record.type)
    }

    @Test
    fun editingARepeatingExpense_doesNotAddPastRunsAgain() = runTest {
        // A monthly expense from Jan 15 that has already added its runs up to June 15.
        val start = date(2026, Calendar.JANUARY, 15)
        val result = expenses.submitExpense(request(occurredAt = start, repeat = monthlyUntilEndOfYear()))
        repeat(times = 5) { expenses.processRecurringExpense(result.recurringExpenseId!!) }
        val source = transactionDao.rows.value.minBy { it.occurredAtEpochMillis }
        currentTime = date(2026, Calendar.JUNE, 20)

        val edited = repository.updateExpenseTransaction(
            id = source.id,
            amount = 300.0,
            note = "New note",
            category = "Food",
            attachmentUri = null,
            attachmentName = null,
            attachmentType = null,
            occurredAtEpochMillis = start,
            repeatSchedule = monthlyUntilEndOfYear(),
            paymentMethod = null,
        )

        assertEquals(date(2026, Calendar.JULY, 15), edited.nextRunAtEpochMillis)
        assertEquals(date(2026, Calendar.JULY, 15), recurringDao.rows.single().nextRunAtEpochMillis)
        assertEquals(edited.recurringExpenseId, recurringDao.rows.single().id)
        assertEquals(source.id, recurringDao.rows.single().sourceTransactionId)
    }

    @Test
    fun editingARepeatThatMissedRuns_keepsTheMissedRunsDue() = runTest {
        val start = date(2026, Calendar.JANUARY, 15)
        expenses.submitExpense(request(occurredAt = start, repeat = monthlyUntilEndOfYear()))
        val sourceId = transactionDao.rows.value.single().id
        // The phone was off, so the Feb 15 run never happened.
        currentTime = date(2026, Calendar.MARCH, 20)

        val edited = repository.updateExpenseTransaction(
            id = sourceId,
            amount = 250.0,
            note = null,
            category = "Food",
            attachmentUri = null,
            attachmentName = null,
            attachmentType = null,
            occurredAtEpochMillis = start,
            repeatSchedule = monthlyUntilEndOfYear(),
            paymentMethod = null,
        )

        assertEquals(date(2026, Calendar.FEBRUARY, 15), edited.nextRunAtEpochMillis)
    }

    @Test
    fun addingARepeatWhileEditing_startsAfterTheExpenseDate_andReturnsTheScheduleToSetTheAlarm() = runTest {
        expenses.submitExpense(request(occurredAt = date(2026, Calendar.JUNE, 5)))
        val id = transactionDao.rows.value.single().id

        val edited = repository.updateExpenseTransaction(
            id = id,
            amount = 250.0,
            note = null,
            category = "Food",
            attachmentUri = null,
            attachmentName = null,
            attachmentType = null,
            occurredAtEpochMillis = date(2026, Calendar.JUNE, 5),
            repeatSchedule = RepeatSchedule(RepeatFrequency.WEEKLY, date(2026, Calendar.DECEMBER, 31)),
            paymentMethod = null,
        )

        assertEquals(date(2026, Calendar.JUNE, 12), edited.nextRunAtEpochMillis)
        assertEquals(recurringDao.rows.single().id, edited.recurringExpenseId)
        assertEquals(
            RepeatSchedule(RepeatFrequency.WEEKLY, date(2026, Calendar.DECEMBER, 31)),
            repository.getRepeatScheduleForTransaction(id),
        )
    }

    @Test
    fun removingTheRepeatWhileEditing_stopsIt() = runTest {
        expenses.submitExpense(request(repeat = monthlyUntilEndOfYear()))
        val id = transactionDao.rows.value.single().id

        val edited = repository.updateExpenseTransaction(
            id = id,
            amount = 250.0,
            note = null,
            category = "Food",
            attachmentUri = null,
            attachmentName = null,
            attachmentType = null,
            occurredAtEpochMillis = date(2026, Calendar.MARCH, 10),
            repeatSchedule = null,
            paymentMethod = null,
        )

        assertNull(edited.recurringExpenseId)
        assertTrue(recurringDao.rows.isEmpty())
        assertNull(repository.getRepeatScheduleForTransaction(id))
    }

    @Test
    fun rowsWithAnotherType_readAsIncome_andPaymentMethodFollowsSavedRows() = runTest {
        assertFalse(repository.observeHasPaymentMethod().first())
        transactionDao.insert(
            TransactionEntity(
                title = "Salary",
                amount = 50_000.0,
                type = "income",
                category = "Salary",
                occurredAtEpochMillis = currentTime,
                createdAtEpochMillis = currentTime,
            ),
        )
        expenses.submitExpense(request().copy(paymentMethod = PaymentMethod.GPAY))

        val types = repository.observeTransactions().first().map { it.type }.toSet()
        assertEquals(setOf(TransactionRecordType.INCOME, TransactionRecordType.EXPENSE), types)
        assertTrue(repository.observeHasPaymentMethod().first())
    }

    private fun monthlyUntilEndOfYear() = RepeatSchedule(RepeatFrequency.MONTHLY, date(2026, Calendar.DECEMBER, 31))

    private fun request(
        occurredAt: Long = date(2026, Calendar.MARCH, 10),
        repeat: RepeatSchedule? = null,
    ) = SubmitExpenseRequest(
        amount = 250.0,
        description = "Lunch",
        category = "Food",
        occurredAtEpochMillis = occurredAt,
        attachmentUri = null,
        attachmentName = null,
        attachmentType = null,
        repeatSchedule = repeat,
    )

    private fun date(year: Int, month: Int, day: Int): Long = Calendar.getInstance().apply {
        clear()
        set(year, month, day, 9, 30)
    }.timeInMillis
}
