// Copyright (c) 2026 shyakdas

package com.moneytrack.settings

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.moneytrack.settings.presentation.NotificationScreen
import com.moneytrack.settings.presentation.NotificationUiState
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import ui.theme.MoneyTrackTheme

@RunWith(AndroidJUnit4::class)
class NotificationScreenUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun show(onSelected: (Int) -> Unit = {}) {
        composeRule.setContent {
            MoneyTrackTheme {
                NotificationScreen(
                    uiState = NotificationUiState(selectedNotificationsPerDay = 3),
                    onBackClick = {},
                    onNotificationCountSelected = onSelected,
                )
            }
        }
    }

    @Test
    fun allNotificationOptions_areDisplayed() {
        show()

        composeRule.onNodeWithText("Once a day").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("3 times a day").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("5 times a day").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun tappingNotificationOption_callsSelectionCallback() {
        var selectedNotificationsPerDay: Int? = null
        show { selectedNotificationsPerDay = it }

        composeRule.onNodeWithText("5 times a day").performScrollTo().performClick()

        assertEquals(5, selectedNotificationsPerDay)
    }
}
