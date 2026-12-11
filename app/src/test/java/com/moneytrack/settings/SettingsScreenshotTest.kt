// Copyright (c) 2026 shyakdas

package com.moneytrack.settings

import app.cash.paparazzi.DeviceConfig
import app.cash.paparazzi.Paparazzi
import com.moneytrack.settings.domain.model.AppThemeMode
import com.moneytrack.settings.presentation.SettingsScreen
import com.moneytrack.settings.presentation.SettingsScreenActions
import com.moneytrack.settings.presentation.SettingsSecurityType
import com.moneytrack.settings.presentation.SettingsUiState
import org.junit.Rule
import org.junit.Test
import ui.theme.MoneyTrackTheme

class SettingsScreenshotTest {

    @get:Rule
    val paparazzi = Paparazzi(deviceConfig = DeviceConfig.PIXEL_5)

    @Test
    fun settings_light_default() {
        paparazzi.snapshot {
            MoneyTrackTheme(darkTheme = false) {
                SettingsScreen(uiState = state(), actions = actions())
            }
        }
    }

    @Test
    fun settings_dark_default() {
        paparazzi.snapshot {
            MoneyTrackTheme(darkTheme = true) {
                SettingsScreen(uiState = state(), actions = actions())
            }
        }
    }

    private fun state() = SettingsUiState(
        currencySymbol = "₹",
        language = "English",
        themeMode = AppThemeMode.SYSTEM,
        securityType = SettingsSecurityType.PIN,
        notificationsPerDay = 3,
    )

    private fun actions() = SettingsScreenActions(
        onBackClick = {},
        onCurrencyClick = {},
        onThemeClick = {},
        onSecurityClick = {},
        onNotificationClick = {},
        onAboutClick = {},
    )
}
