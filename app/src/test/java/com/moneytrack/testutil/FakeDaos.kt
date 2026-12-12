// Copyright (c) 2026 shyakdas

package com.moneytrack.testutil

import com.moneytrack.data.local.db.dao.CategoryDao
import com.moneytrack.data.local.db.dao.RecurringExpenseDao
import com.moneytrack.data.local.db.dao.TransactionDao
import com.moneytrack.data.local.db.entity.CategoryEntity
import com.moneytrack.data.local.db.entity.RecurringExpenseEntity
import com.moneytrack.data.local.db.entity.TransactionEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

/** In-memory DAOs that behave like the Room ones for the queries the repositories use. */
class FakeTransactionDao : TransactionDao {
    val rows = MutableStateFlow<List<TransactionEntity>>(emptyList())
    private var nextId = 1L

    override fun observeTransactions(): Flow<List<TransactionEntity>> =
        rows.map { list -> list.sortedByDescending(TransactionEntity::occurredAtEpochMillis) }

    override fun observeRecentTransactions(limit: Int): Flow<List<TransactionEntity>> =
        rows.map { list -> list.sortedByDescending(TransactionEntity::occurredAtEpochMillis).take(limit) }

    override suspend fun getById(id: Long): TransactionEntity? = rows.value.firstOrNull { it.id == id }

    override suspend fun getTransactionsFrom(fromEpochMillis: Long): List<TransactionEntity> =
        rows.value.filter { it.occurredAtEpochMillis >= fromEpochMillis }
            .sortedByDescending(TransactionEntity::occurredAtEpochMillis)

    override suspend fun insert(transaction: TransactionEntity): Long {
        val id = if (transaction.id == 0L) nextId++ else transaction.id
        rows.value = rows.value.filterNot { it.id == id } + transaction.copy(id = id)
        return id
    }

    override suspend fun insertAll(transactions: List<TransactionEntity>) {
        transactions.forEach { insert(it) }
    }

    override suspend fun update(transaction: TransactionEntity) {
        rows.value = rows.value.map { if (it.id == transaction.id) transaction else it }
    }

    override suspend fun delete(transaction: TransactionEntity) = deleteById(transaction.id)

    override suspend fun deleteById(id: Long) {
        rows.value = rows.value.filterNot { it.id == id }
    }

    override suspend fun updateExpenseById(
        id: Long,
        title: String,
        note: String?,
        amount: Double,
        category: String,
        attachmentUri: String?,
        attachmentName: String?,
        attachmentType: String?,
        occurredAtEpochMillis: Long,
        paymentMethod: String?,
    ) {
        rows.value = rows.value.map { row ->
            if (row.id != id) {
                row
            } else {
                row.copy(
                    title = title,
                    note = note,
                    amount = amount,
                    category = category,
                    attachmentUri = attachmentUri,
                    attachmentName = attachmentName,
                    attachmentType = attachmentType,
                    occurredAtEpochMillis = occurredAtEpochMillis,
                    paymentMethod = paymentMethod,
                )
            }
        }
    }

    override fun observeHasPaymentMethod(): Flow<Boolean> = rows.map { list -> list.any { it.paymentMethod != null } }

    override suspend fun clearAll() {
        rows.value = emptyList()
    }
}

class FakeRecurringExpenseDao : RecurringExpenseDao {
    val rows = mutableListOf<RecurringExpenseEntity>()
    private var nextId = 1L

    override suspend fun insert(recurringExpense: RecurringExpenseEntity): Long {
        val id = if (recurringExpense.id == 0L) nextId++ else recurringExpense.id
        rows.removeAll { it.id == id }
        rows += recurringExpense.copy(id = id)
        return id
    }

    override suspend fun getById(id: Long): RecurringExpenseEntity? = rows.firstOrNull { it.id == id }

    override suspend fun getAll(): List<RecurringExpenseEntity> =
        rows.sortedBy(RecurringExpenseEntity::nextRunAtEpochMillis)

    override suspend fun getBySourceTransactionId(sourceTransactionId: Long): RecurringExpenseEntity? =
        rows.firstOrNull { it.sourceTransactionId == sourceTransactionId }

    override suspend fun updateNextRunAt(id: Long, nextRunAtEpochMillis: Long) {
        val index = rows.indexOfFirst { it.id == id }
        if (index >= 0) rows[index] = rows[index].copy(nextRunAtEpochMillis = nextRunAtEpochMillis)
    }

    override suspend fun deleteById(id: Long) {
        rows.removeAll { it.id == id }
    }

    override suspend fun deleteBySourceTransactionId(sourceTransactionId: Long) {
        rows.removeAll { it.sourceTransactionId == sourceTransactionId }
    }
}

/** Like Room: the name index is unique and case-sensitive, and a clashing insert is ignored. */
class FakeCategoryDao : CategoryDao {
    val rows = MutableStateFlow<List<CategoryEntity>>(emptyList())
    private var nextId = 1L

    private fun ordered(list: List<CategoryEntity>) = list.sortedWith(compareBy({ it.sortOrder }, { it.id }))

    override fun observeCategories(): Flow<List<CategoryEntity>> = rows.map(::ordered)

    override suspend fun countCategories(): Int = rows.value.size

    override suspend fun maxSortOrder(): Int? = rows.value.maxOfOrNull(CategoryEntity::sortOrder)

    override suspend fun insert(category: CategoryEntity): Long {
        if (rows.value.any { it.name == category.name }) return -1L
        val id = nextId++
        rows.value = rows.value + category.copy(id = id)
        return id
    }

    override suspend fun insertAll(categories: List<CategoryEntity>) {
        categories.forEach { insert(it) }
    }

    override suspend fun getOrderedCategories(): List<CategoryEntity> = ordered(rows.value)

    override suspend fun updateSortOrder(categoryId: Long, sortOrder: Int) {
        rows.value = rows.value.map { if (it.id == categoryId) it.copy(sortOrder = sortOrder) else it }
    }
}
