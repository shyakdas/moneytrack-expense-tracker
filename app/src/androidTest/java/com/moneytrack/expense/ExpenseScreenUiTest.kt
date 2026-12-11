// Copyright (c) 2026 shyakdas

package com.moneytrack.expense

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.moneytrack.expense.domain.model.ExpenseCategory
import com.moneytrack.expense.domain.model.RepeatFrequency
import com.moneytrack.expense.presentation.ExpenseAttachmentType
import com.moneytrack.expense.presentation.ExpenseAttachmentUiState
import com.moneytrack.expense.presentation.ExpenseRepeatUiState
import com.moneytrack.expense.presentation.ExpenseScreen
import com.moneytrack.expense.presentation.ExpenseUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import ui.theme.MoneyTrackTheme

@RunWith(AndroidJUnit4::class)
class ExpenseScreenUiTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun emptyExpense_showsDetailRowsAndDisablesSave() {
        setScreen(ExpenseUiState(amountText = "$0", isSubmitEnabled = false))

        composeRule.onNodeWithText("Add a short note").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Receipt photo or file").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Make this a recurring expense").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Save").assertIsNotEnabled()
    }

    @Test
    fun amountField_isAnnouncedAsAmountForScreenReaders() {
        setScreen(ExpenseUiState(amountText = "$0", isSubmitEnabled = false))

        composeRule.onNodeWithContentDescription("Amount").assertIsDisplayed()
    }

    @Test
    fun amountReady_saveIsEnabledAndInvokesCallback() {
        var saveClicks = 0
        setScreen(
            uiState = ExpenseUiState(amountInput = "2400", amountText = "$2,400", isSubmitEnabled = true),
            onContinueClick = { saveClicks++ },
        )

        composeRule.onNodeWithText("Save").assertIsEnabled().performClick()

        assertEquals(1, saveClicks)
    }

    @Test
    fun backButton_invokesCallback() {
        var backClicked = false
        setScreen(
            uiState = ExpenseUiState(amountText = "$0"),
            onBackClick = { backClicked = true },
        )

        composeRule.onNodeWithContentDescription("Back").performClick()

        assertTrue(backClicked)
    }

    @Test
    fun configuredExpense_showsCategoryNoteAttachmentAndRepeatSummary() {
        var selectedCategoryId: Long? = null
        setScreen(
            uiState =
                ExpenseUiState(
                    amountInput = "5200",
                    amountText = "$5,200",
                    isSubmitEnabled = true,
                    description = "Monthly plan",
                    attachment =
                        ExpenseAttachmentUiState(
                            uriString = "content://receipt",
                            name = "invoice.pdf",
                            type = ExpenseAttachmentType.DOCUMENT,
                        ),
                    repeatSchedule =
                        ExpenseRepeatUiState(
                            frequency = RepeatFrequency.MONTHLY,
                            endAtEpochMillis = 1_767_225_599_999L,
                        ),
                    selectedCategory =
                        ExpenseCategory(
                            id = 1L,
                            name = "Subscription",
                            colorHex = "#7F3DFF",
                            sortOrder = 0,
                            isDefault = true,
                        ),
                ),
            onCategorySelected = { selectedCategoryId = it },
        )

        composeRule.onNodeWithText("Monthly plan").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("invoice.pdf").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Monthly, until", substring = true).performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Subscription").assertIsDisplayed().performClick()

        assertEquals(1L, selectedCategoryId)
    }

    @Test
    fun attachment_canBeRemoved() {
        var removed = false
        setScreen(
            uiState =
                ExpenseUiState(
                    amountText = "$10",
                    attachment =
                        ExpenseAttachmentUiState(
                            uriString = "content://receipt",
                            name = "receipt.jpg",
                            type = ExpenseAttachmentType.IMAGE,
                        ),
                ),
            onAttachmentRemoved = { removed = true },
        )

        composeRule.onNodeWithContentDescription("Remove attachment").performScrollTo().performClick()

        assertTrue(removed)
    }

    @Suppress("LongParameterList")
    private fun setScreen(
        uiState: ExpenseUiState,
        onBackClick: () -> Unit = {},
        onContinueClick: () -> Unit = {},
        onAttachmentRemoved: () -> Unit = {},
        onCategorySelected: (Long) -> Unit = {},
    ) {
        composeRule.setContent {
            MoneyTrackTheme {
                ExpenseScreen(
                    uiState = uiState,
                    onBackClick = onBackClick,
                    onContinueClick = onContinueClick,
                    onAmountChanged = {},
                    onDescriptionChanged = {},
                    onAttachmentSelected = { _, _, _ -> },
                    onAttachmentRemoved = onAttachmentRemoved,
                    onRepeatConfigured = { _, _ -> },
                    onRepeatRemoved = {},
                    onCategorySelected = onCategorySelected,
                    onOccurredAtChanged = {},
                )
            }
        }
    }
}
