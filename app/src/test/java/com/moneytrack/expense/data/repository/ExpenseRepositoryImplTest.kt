// Copyright (c) 2026 shyakdas

package com.moneytrack.expense.data.repository

import com.moneytrack.expense.domain.model.PaymentMethod
import com.moneytrack.expense.domain.model.RepeatFrequency
import com.moneytrack.expense.domain.model.RepeatSchedule
import com.moneytrack.expense.domain.model.SubmitExpenseRequest
import com.moneytrack.testutil.FakeRecurringExpenseDao
import com.moneytrack.testutil.FakeTransactionDao
import java.util.Calendar
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExpenseRepositoryImplTest {

    private val transactionDao = FakeTransactionDao()
    private val recurringDao = FakeRecurringExpenseDao()
    private val repository = ExpenseRepositoryImpl(transactionDao, recurringDao)

    @Test
    fun submitExpense_savesAnExpenseRow_withBlankNoteStoredAsNull() = runTest {
        val result = repository.submitExpense(request(description = "  ", paymentMethod = PaymentMethod.UPI))

        val row = transactionDao.rows.value.single()
        assertEquals("expense", row.type)
        assertEquals("Food", row.category)
        assertEquals("Food", row.title)
        assertEquals(250.0, row.amount, 0.0)
        assertNull(row.note)
        assertEquals("UPI", row.paymentMethod)
        assertNull(result.recurringExpenseId)
        assertTrue(recurringDao.rows.isEmpty())
    }

    @Test
    fun submitExpense_withRepeat_createsTheScheduleForTheNextRun() = runTest {
        val start = date(2026, Calendar.JANUARY, 31)
        val result = repository.submitExpense(
            request(
                occurredAt = start,
                repeat = RepeatSchedule(RepeatFrequency.MONTHLY, endAtEpochMillis = date(2026, Calendar.DECEMBER, 31)),
            ),
        )

        val schedule = recurringDao.rows.single()
        assertEquals(date(2026, Calendar.FEBRUARY, 28), schedule.nextRunAtEpochMillis)
        assertEquals(transactionDao.rows.value.single().id, schedule.sourceTransactionId)
        assertEquals(schedule.id, result.recurringExpenseId)
        assertEquals(schedule.nextRunAtEpochMillis, result.nextRunAtEpochMillis)
    }

    @Test
    fun processRecurringExpense_addsTheRun_andKeepsTheBillOnThe31st() = runTest {
        val start = date(2026, Calendar.JANUARY, 31)
        val result = repository.submitExpense(
            request(
                occurredAt = start,
                repeat = RepeatSchedule(RepeatFrequency.MONTHLY, endAtEpochMillis = date(2026, Calendar.DECEMBER, 31)),
            ),
        )
        val id = result.recurringExpenseId!!

        val afterFebruary = repository.processRecurringExpense(id)
        val afterMarch = repository.processRecurringExpense(id)

        val runDates = transactionDao.rows.value.map { it.occurredAtEpochMillis }.sorted()
        assertEquals(
            listOf(start, date(2026, Calendar.FEBRUARY, 28), date(2026, Calendar.MARCH, 31)),
            runDates,
        )
        assertEquals(date(2026, Calendar.MARCH, 31), afterFebruary?.nextRunAtEpochMillis)
        assertEquals(date(2026, Calendar.APRIL, 30), afterMarch?.nextRunAtEpochMillis)
    }

    @Test
    fun processRecurringExpense_pastTheEndDate_addsTheLastRunAndStops() = runTest {
        val start = date(2026, Calendar.MARCH, 1)
        val result = repository.submitExpense(
            request(
                occurredAt = start,
                repeat = RepeatSchedule(RepeatFrequency.WEEKLY, endAtEpochMillis = date(2026, Calendar.MARCH, 10)),
            ),
        )

        val next = repository.processRecurringExpense(result.recurringExpenseId!!)

        assertNull(next)
        assertTrue(recurringDao.rows.isEmpty())
        assertEquals(2, transactionDao.rows.value.size)
    }

    @Test
    fun processRecurringExpense_forARemovedSchedule_doesNothing() = runTest {
        assertNull(repository.processRecurringExpense(recurringExpenseId = 42L))
        assertTrue(transactionDao.rows.value.isEmpty())
    }

    @Test
    fun activeSchedules_areListedSoonestFirst() = runTest {
        repository.submitExpense(
            request(
                occurredAt = date(2026, Calendar.MARCH, 1),
                repeat = RepeatSchedule(RepeatFrequency.MONTHLY, date(2027, Calendar.MARCH, 1)),
            ),
        )
        repository.submitExpense(
            request(
                occurredAt = date(2026, Calendar.MARCH, 1),
                repeat = RepeatSchedule(RepeatFrequency.DAILY, date(2027, Calendar.MARCH, 1)),
            ),
        )

        val schedules = repository.getActiveRecurringSchedules()

        assertEquals(
            listOf(date(2026, Calendar.MARCH, 2), date(2026, Calendar.APRIL, 1)),
            schedules.map { it.nextRunAtEpochMillis },
        )
    }

    private fun request(
        occurredAt: Long = date(2026, Calendar.MARCH, 10),
        description: String? = "Lunch",
        repeat: RepeatSchedule? = null,
        paymentMethod: PaymentMethod? = null,
    ) = SubmitExpenseRequest(
        amount = 250.0,
        description = description,
        category = "Food",
        occurredAtEpochMillis = occurredAt,
        attachmentUri = null,
        attachmentName = null,
        attachmentType = null,
        repeatSchedule = repeat,
        paymentMethod = paymentMethod,
    )

    private fun date(year: Int, month: Int, day: Int): Long = Calendar.getInstance().apply {
        clear()
        set(year, month, day, 9, 30)
    }.timeInMillis
}
