// Copyright (c) 2026 shyakdas

package com.moneytrack.settings

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.moneytrack.settings.domain.model.AppThemeMode
import com.moneytrack.settings.presentation.ThemeScreen
import com.moneytrack.settings.presentation.ThemeUiState
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import ui.theme.MoneyTrackTheme

@RunWith(AndroidJUnit4::class)
class ThemeScreenUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun show(selected: AppThemeMode, onSelected: (AppThemeMode) -> Unit = {}) {
        composeRule.setContent {
            MoneyTrackTheme {
                ThemeScreen(
                    uiState = ThemeUiState(selectedThemeMode = selected),
                    onBackClick = {},
                    onThemeModeSelected = onSelected,
                )
            }
        }
    }

    @Test
    fun allThemeOptions_areDisplayed() {
        show(AppThemeMode.SYSTEM)

        composeRule.onNodeWithText("Dark").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Light").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("System").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun selectedTheme_isAnnouncedAsSelected() {
        show(AppThemeMode.DARK)

        composeRule.onNodeWithText("Dark").assertIsSelected()
        composeRule.onNodeWithText("Light").assertIsNotSelected()
    }

    @Test
    fun tappingThemeOption_callsSelectionCallback() {
        var selectedThemeMode: AppThemeMode? = null
        show(AppThemeMode.SYSTEM) { selectedThemeMode = it }

        composeRule.onNodeWithText("Dark").performScrollTo().performClick()

        assertEquals(AppThemeMode.DARK, selectedThemeMode)
    }
}
