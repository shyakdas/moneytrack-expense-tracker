// Copyright (c) 2026 shyakdas

package com.moneytrack.home

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.moneytrack.home.presentation.HomeMonthOption
import com.moneytrack.home.presentation.HomeScreen
import com.moneytrack.home.presentation.HomeTransaction
import com.moneytrack.home.presentation.HomeUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import ui.components.card.transaction.TransactionType
import ui.theme.MoneyTrackTheme

@RunWith(AndroidJUnit4::class)
class HomeScreenUiTest {
    @get:Rule
    val composeRule = createComposeRule()

    private var seeAllClicks = 0
    private var clickedTransactionId: Long? = null
    private var budgetClicked = false
    private var budgetClickAmount: Double? = null
    private var selectedRange: String? = null
    private var selectedMonth: HomeMonthOption? = null
    private var selectedYear: Int? = null

    @Test
    fun withoutBudget_offersToSetOne() {
        setScreen(baseState(hasBudget = false))

        composeRule.onNodeWithText("Set a monthly budget").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Set budget").performScrollTo().performClick()

        assertEquals(true, budgetClicked)
        assertNull(budgetClickAmount)
    }

    @Test
    fun withBudget_showsWhatIsLeftSpentAndBudget() {
        setScreen(baseState(hasBudget = true, budgetAmount = 40_000.0, expensesAmount = 1_200.0))

        composeRule.onNodeWithText("Left to spend in May").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Spent ₹1,200").assertIsDisplayed()
        composeRule.onNodeWithText("Budget ₹40,000").assertIsDisplayed()
        composeRule.onNodeWithText("Last 7 days").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun overBudget_saysSo() {
        setScreen(baseState(hasBudget = true, budgetAmount = 1_000.0, expensesAmount = 1_200.0))

        composeRule.onNodeWithText("Over budget in May").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun editBudget_passesTheCurrentBudget() {
        setScreen(baseState(hasBudget = true, budgetAmount = 40_000.0, expensesAmount = 1_200.0))

        composeRule.onNodeWithText("Edit").performScrollTo().performClick()

        assertEquals(40_000.0, budgetClickAmount)
    }

    @Test
    fun noTransactions_showsEmptyStateWithoutSeeAll() {
        setScreen(baseState(transactions = emptyList()))

        composeRule.onNodeWithText("No expenses yet").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Add an expense to see recent transactions.").performScrollTo().assertIsDisplayed()
        composeRule.onAllNodesWithText("See all").assertCountEquals(0)
    }

    @Test
    fun withTransactions_showsRowsAndSeeAllOpensActivity() {
        setScreen(baseState(transactions = listOf(transaction())))

        composeRule.onNodeWithText("Lunch").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("With Priya · 1:30 PM").assertIsDisplayed()
        composeRule.onNodeWithText("See all").performScrollTo().performClick()

        assertEquals(1, seeAllClicks)
    }

    @Test
    fun transactionRow_clickOpensThatExpense() {
        setScreen(baseState(transactions = listOf(transaction())))

        composeRule.onNodeWithText("Lunch").performScrollTo().performClick()

        assertEquals(42L, clickedTransactionId)
    }

    @Test
    fun budgetStillLoading_showsNoBudgetCard() {
        setScreen(baseState(hasBudget = false), isBudgetLoaded = false)

        composeRule.onAllNodesWithText("Set a monthly budget").assertCountEquals(0)
    }

    @Test
    fun home_alwaysShowsTheLastSevenDays() {
        setScreen(baseState(selectedRange = "Today"))

        composeRule.waitForIdle()

        assertEquals("Week", selectedRange)
    }

    @Test
    fun monthPicker_selectsMonthAndCloses() {
        setScreen(baseState())

        composeRule.onNodeWithContentDescription("Showing May 2026", substring = true).performClick()
        composeRule.onNodeWithText("Choose month").assertIsDisplayed()
        composeRule.onNodeWithText("Mar").performClick()

        assertEquals("March", selectedMonth?.label)
        composeRule.onAllNodesWithText("Choose month").assertCountEquals(0)
    }

    @Test
    fun monthPicker_selectsYear() {
        setScreen(baseState())

        composeRule.onNodeWithContentDescription("Showing May 2026", substring = true).performClick()
        composeRule.onNodeWithText("2027").performClick()

        assertEquals(2027, selectedYear)
    }

    private fun setScreen(
        uiState: HomeUiState,
        isBudgetLoaded: Boolean = true,
    ) {
        composeRule.setContent {
            MoneyTrackTheme {
                HomeScreen(
                    uiState = uiState,
                    isBudgetLoaded = isBudgetLoaded,
                    onBottomRouteSelected = {},
                    onSeeAllTransactionsClick = { seeAllClicks++ },
                    onExpensesClick = {},
                    onTransactionCardClick = { clickedTransactionId = it },
                    onDeleteTransaction = {},
                    onTimeRangeSelected = { selectedRange = it },
                    onMonthSelected = { selectedMonth = it },
                    onYearSelected = { selectedYear = it },
                    onSetBudgetClick = {
                        budgetClicked = true
                        budgetClickAmount = it
                    },
                )
            }
        }
    }

    private fun transaction() =
        HomeTransaction(
            id = 42L,
            icon = com.moneytrack.designsystem.R.drawable.expense,
            category = "Food",
            title = "Lunch",
            subtitle = "With Priya",
            amount = "-₹250",
            date = "",
            time = "1:30 PM",
            type = TransactionType.EXPENSE,
        )

    private fun baseState(
        hasBudget: Boolean = false,
        budgetAmount: Double? = null,
        expensesAmount: Double = 0.0,
        selectedRange: String = "Week",
        transactions: List<HomeTransaction> = emptyList(),
    ): HomeUiState {
        val months =
            MONTHS.mapIndexed { index, name ->
                HomeMonthOption(monthIndex = index, year = 2026, label = name, shortLabel = name.take(3))
            }
        return HomeUiState(
            accountBalanceText = "₹38,800",
            hasBudget = hasBudget,
            budgetAmount = budgetAmount,
            budgetText = budgetAmount?.let { if (it >= 40_000.0) "₹40,000" else "₹1,000" },
            hasExpenses = expensesAmount > 0.0,
            expensesAmount = expensesAmount,
            expensesText = "₹1,200",
            spendFrequencyPoints = listOf(120f, 280f, 60f, 360f, 240f, 40f, 180f),
            hasSpendFrequencyData = expensesAmount > 0.0,
            transactions = transactions,
            selectedBottomRoute = "home",
            selectedRange = selectedRange,
            selectedMonth = months[4],
            monthOptions = months,
            yearOptions = (2026..2031).toList(),
        )
    }

    private companion object {
        val MONTHS =
            listOf(
                "January",
                "February",
                "March",
                "April",
                "May",
                "June",
                "July",
                "August",
                "September",
                "October",
                "November",
                "December",
            )
    }
}
