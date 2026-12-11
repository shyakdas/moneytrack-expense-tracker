// Copyright (c) 2026 shyakdas

package com.moneytrack.transaction

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeLeft
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.moneytrack.transaction.presentation.ALL_CATEGORIES_FILTER
import com.moneytrack.transaction.presentation.RelativeDay
import com.moneytrack.transaction.presentation.TransactionItemUiState
import com.moneytrack.transaction.presentation.TransactionScreen
import com.moneytrack.transaction.presentation.TransactionSectionUiState
import com.moneytrack.transaction.presentation.TransactionSortOption
import com.moneytrack.transaction.presentation.TransactionUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import ui.components.card.transaction.TransactionType
import ui.theme.MoneyTrackTheme

@RunWith(AndroidJUnit4::class)
class TransactionScreenUiTest {
    @get:Rule
    val composeRule = createComposeRule()

    private var clickedTransactionId: Long? = null
    private var deletedTransactionId: Long? = null
    private var selectedRoute: String? = null
    private var selectedCategory: String? = null
    private var selectedSort: TransactionSortOption? = null

    @Test
    fun emptyState_isDisplayed() {
        setScreen(TransactionUiState(sections = emptyList()))

        composeRule.onNodeWithText("No transactions yet").assertIsDisplayed()
        composeRule.onNodeWithText("Your saved expenses will appear here.").assertIsDisplayed()
    }

    @Test
    fun populatedState_showsDayHeadersRowsAndSignedIncome() {
        setScreen(populatedState())

        composeRule.onNodeWithText("TODAY").assertIsDisplayed()
        composeRule.onNodeWithText("YESTERDAY").assertIsDisplayed()
        composeRule.onNodeWithText("Shopping").assertIsDisplayed()
        composeRule.onNodeWithText("Buy some grocery · 10:00 AM").assertIsDisplayed()
        composeRule.onNodeWithText("Salary").assertIsDisplayed()
        composeRule.onNodeWithText("+₹5,000").assertIsDisplayed()
    }

    @Test
    fun missingNote_showsOnlyTheTime() {
        setScreen(
            TransactionUiState(
                sections =
                    listOf(
                        TransactionSectionUiState(
                            title = "Today",
                            relativeDay = RelativeDay.TODAY,
                            items = listOf(item(id = 1L, title = "Expense", subtitle = null)),
                        ),
                    ),
            ),
        )

        composeRule.onNodeWithText("Expense").assertIsDisplayed()
        composeRule.onNodeWithText("10:00 AM").assertIsDisplayed()
        composeRule.onAllNodesWithText("No note added").assertCountEquals(0)
    }

    @Test
    fun expenseRow_clickOpensThatExpense() {
        setScreen(populatedState())

        composeRule.onNodeWithText("Shopping").performClick()

        assertEquals(1L, clickedTransactionId)
    }

    @Test
    fun incomeRow_isNotEditable() {
        setScreen(populatedState())

        composeRule.onNodeWithText("Salary").performClick()

        assertNull(clickedTransactionId)
    }

    @Test
    fun swipeLeftOnARow_deletesIt() {
        setScreen(populatedState())

        composeRule.onNodeWithText("Shopping").performTouchInput { swipeLeft() }
        composeRule.waitForIdle()

        assertEquals(1L, deletedTransactionId)
    }

    @Test
    fun categoryChip_filtersByThatCategory() {
        setScreen(populatedState())

        composeRule.onNodeWithText("Food").performClick()

        assertEquals("Food", selectedCategory)
    }

    @Test
    fun sortSheet_picksHighestFirst() {
        setScreen(populatedState())

        composeRule.onNodeWithContentDescription("Sort by").performClick()
        composeRule.onNodeWithText("Highest").performClick()

        assertEquals(TransactionSortOption.HIGHEST, selectedSort)
    }

    @Test
    fun homeBottomNav_clickCallsCallback() {
        setScreen(populatedState())

        composeRule.onNodeWithText("Home").performClick()

        assertEquals("home", selectedRoute)
    }

    private fun setScreen(uiState: TransactionUiState) {
        composeRule.setContent {
            MoneyTrackTheme {
                TransactionScreen(
                    uiState = uiState,
                    onBottomRouteClick = { selectedRoute = it },
                    onAddExpenseClick = {},
                    onTransactionCardClick = { clickedTransactionId = it },
                    onDeleteTransaction = { deletedTransactionId = it },
                    onMonthSelected = {},
                    onYearSelected = {},
                    onSortOptionSelected = { selectedSort = it },
                    onCategorySelected = { selectedCategory = it },
                )
            }
        }
    }

    private fun populatedState(): TransactionUiState =
        TransactionUiState(
            sections =
                listOf(
                    TransactionSectionUiState(
                        title = "Today",
                        relativeDay = RelativeDay.TODAY,
                        items = listOf(item(id = 1L, title = "Shopping", subtitle = "Buy some grocery")),
                    ),
                    TransactionSectionUiState(
                        title = "Yesterday",
                        relativeDay = RelativeDay.YESTERDAY,
                        items =
                            listOf(
                                item(
                                    id = 2L,
                                    title = "Salary",
                                    subtitle = null,
                                    amount = "₹5,000",
                                    type = TransactionType.INCOME,
                                ),
                            ),
                    ),
                ),
            categoryOptions = listOf(ALL_CATEGORIES_FILTER, "Food"),
        )

    private fun item(
        id: Long,
        title: String,
        subtitle: String?,
        amount: String = "-₹120",
        type: TransactionType = TransactionType.EXPENSE,
    ) = TransactionItemUiState(
        id = id,
        iconRes = com.moneytrack.designsystem.R.drawable.expense,
        category = title,
        title = title,
        subtitle = subtitle,
        amount = amount,
        date = "",
        time = "10:00 AM",
        type = type,
    )
}
