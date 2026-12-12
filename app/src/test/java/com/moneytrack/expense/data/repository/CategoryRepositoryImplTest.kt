// Copyright (c) 2026 shyakdas

package com.moneytrack.expense.data.repository

import com.moneytrack.expense.domain.usecase.AddCategoryUseCase
import com.moneytrack.expense.domain.usecase.EnsureDefaultCategoriesUseCase
import com.moneytrack.expense.domain.usecase.MoveCategoryDownUseCase
import com.moneytrack.expense.domain.usecase.MoveCategoryUpUseCase
import com.moneytrack.expense.domain.usecase.ObserveCategoriesUseCase
import com.moneytrack.expense.domain.usecase.ReorderCategoriesUseCase
import com.moneytrack.testutil.FakeCategoryDao
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CategoryRepositoryImplTest {

    private val dao = FakeCategoryDao()
    private val repository = CategoryRepositoryImpl(dao)
    private val observe = ObserveCategoriesUseCase(repository)

    private suspend fun names() = observe().first().map { it.name }

    @Test
    fun defaults_areAddedOnce_inTheirOrder() = runTest {
        val ensureDefaults = EnsureDefaultCategoriesUseCase(repository)

        ensureDefaults()
        ensureDefaults()

        assertEquals(
            listOf(
                "Food", "Transport", "Shopping", "Bills", "Rent",
                "Health", "Entertainment", "Education", "Subscription", "Others",
            ),
            names(),
        )
        assertTrue(observe().first().all { it.isDefault })
    }

    @Test
    fun defaults_areNotAddedBack_whenTheUserAlreadyHasCategories() = runTest {
        AddCategoryUseCase(repository)("Cigarette")

        EnsureDefaultCategoriesUseCase(repository)()

        assertEquals(listOf("Cigarette"), names())
    }

    @Test
    fun addCategory_trimsTheName_andPutsItLast() = runTest {
        EnsureDefaultCategoriesUseCase(repository)()

        AddCategoryUseCase(repository)("  Cigarette  ")

        val added = observe().first().last()
        assertEquals("Cigarette", added.name)
        assertEquals(false, added.isDefault)
    }

    @Test
    fun addCategory_ignoresBlankNames() = runTest {
        AddCategoryUseCase(repository)("   ")

        assertTrue(names().isEmpty())
    }

    @Test
    fun addCategory_doesNotAddTheSameNameTwice_inAnyLetterCase() = runTest {
        val add = AddCategoryUseCase(repository)
        EnsureDefaultCategoriesUseCase(repository)()

        add("Cigarette")
        add("cigarette")
        add("CIGARETTE ")
        add("food")

        assertEquals(1, names().count { it.equals("cigarette", ignoreCase = true) })
        assertEquals(1, names().count { it.equals("food", ignoreCase = true) })
    }

    @Test
    fun moveUpAndDown_swapNeighbours_andStopAtTheEnds() = runTest {
        val add = AddCategoryUseCase(repository)
        add("A")
        add("B")
        add("C")
        val ids = observe().first().associate { it.name to it.id }

        MoveCategoryUpUseCase(repository)(ids.getValue("C"))
        assertEquals(listOf("A", "C", "B"), names())

        MoveCategoryDownUseCase(repository)(ids.getValue("A"))
        assertEquals(listOf("C", "A", "B"), names())

        MoveCategoryUpUseCase(repository)(ids.getValue("C"))
        MoveCategoryDownUseCase(repository)(ids.getValue("B"))
        MoveCategoryUpUseCase(repository)(categoryId = 999L)
        assertEquals(listOf("C", "A", "B"), names())
    }

    @Test
    fun reorder_followsTheGivenOrder() = runTest {
        val add = AddCategoryUseCase(repository)
        add("A")
        add("B")
        add("C")
        val ids = observe().first().associate { it.name to it.id }

        ReorderCategoriesUseCase(repository)(listOf(ids.getValue("B"), ids.getValue("C"), ids.getValue("A")))

        assertEquals(listOf("B", "C", "A"), names())
    }
}
