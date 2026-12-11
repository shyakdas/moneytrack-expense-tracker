// Copyright (c) 2026 shyakdas

package com.moneytrack.home

import androidx.compose.material3.Surface
import app.cash.paparazzi.DeviceConfig
import app.cash.paparazzi.Paparazzi
import com.moneytrack.home.presentation.BudgetSetupBottomSheetContent
import com.moneytrack.home.presentation.BudgetSetupContentState
import com.moneytrack.home.presentation.NotificationPermissionContent
import com.moneytrack.home.presentation.budgetPresets
import com.moneytrack.profile.presentation.EditProfileNameContent
import org.junit.Rule
import org.junit.Test
import ui.theme.AppTheme
import ui.theme.MoneyTrackTheme

class SheetsScreenshotTest {

    @get:Rule
    val paparazzi = Paparazzi(deviceConfig = DeviceConfig.PIXEL_5)

    @Test
    fun budgetSheet_dark_inr() {
        paparazzi.snapshot {
            MoneyTrackTheme(darkTheme = true) {
                Surface(color = AppTheme.colors.surface) {
                    BudgetSetupBottomSheetContent(
                        state = BudgetSetupContentState(
                            monthLabel = "December 2026",
                            currencySymbol = "₹",
                            perDayText = "₹645",
                            presets = budgetPresets("₹").map { it to "₹%,d".format(it) },
                            canSave = true,
                            repeatMonthly = true,
                            budgetInput = "20000",
                        ),
                        onBudgetInputChange = {},
                        onRepeatMonthlyChange = {},
                        onSaveClick = {},
                    )
                }
            }
        }
    }

    @Test
    fun budgetSheet_light_eur_empty() {
        paparazzi.snapshot {
            MoneyTrackTheme(darkTheme = false) {
                Surface(color = AppTheme.colors.surface) {
                    BudgetSetupBottomSheetContent(
                        state = BudgetSetupContentState(
                            monthLabel = "December 2026",
                            currencySymbol = "€",
                            perDayText = null,
                            presets = budgetPresets("€").map { it to "€%,d".format(it) },
                            canSave = false,
                            repeatMonthly = true,
                            budgetInput = "",
                        ),
                        onBudgetInputChange = {},
                        onRepeatMonthlyChange = {},
                        onSaveClick = {},
                    )
                }
            }
        }
    }

    @Test
    fun notificationSheet_dark() {
        paparazzi.snapshot {
            MoneyTrackTheme(darkTheme = true) {
                Surface(color = AppTheme.colors.surface) {
                    NotificationPermissionContent(notificationsPerDay = 3, onAllowNotifications = {}, onNotNow = {})
                }
            }
        }
    }

    @Test
    fun nameSheet_light() {
        paparazzi.snapshot {
            MoneyTrackTheme(darkTheme = false) {
                Surface(color = AppTheme.colors.surface) {
                    EditProfileNameContent(value = "Saver", onValueChange = {}, onSave = {}, isSaveEnabled = true)
                }
            }
        }
    }
}
