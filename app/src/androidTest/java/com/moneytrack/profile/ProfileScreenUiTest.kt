// Copyright (c) 2026 shyakdas

package com.moneytrack.profile

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.moneytrack.profile.domain.repository.ProfilePhoto
import com.moneytrack.profile.presentation.ProfileActionCallbacks
import com.moneytrack.profile.presentation.ProfileNavigationCallbacks
import com.moneytrack.profile.presentation.ProfileScreen
import com.moneytrack.profile.presentation.ProfileUiState
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import ui.theme.MoneyTrackTheme

@RunWith(AndroidJUnit4::class)
class ProfileScreenUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun defaultState_showsNameAndActions() {
        composeRule.setContent {
            MoneyTrackTheme {
                ProfileScreen(
                    uiState = baseState(),
                    navigationCallbacks = baseNavigationCallbacks(),
                    actionCallbacks = baseActionCallbacks(),
                )
            }
        }

        composeRule.onNodeWithText("Saver").assertIsDisplayed()
        composeRule.onNodeWithText("Settings").assertIsDisplayed()
        composeRule.onNodeWithText("Export data").assertIsDisplayed()
        composeRule.onNodeWithText("Clear all data").assertIsDisplayed()
    }

    @Test
    fun editButton_clickCallsCallback() {
        var editClicks = 0
        composeRule.setContent {
            MoneyTrackTheme {
                ProfileScreen(
                    uiState = baseState(),
                    navigationCallbacks = baseNavigationCallbacks(),
                    actionCallbacks = baseActionCallbacks(
                        onEditClick = { editClicks++ },
                    ),
                )
            }
        }

        composeRule.onNodeWithText("Edit name").performScrollTo().performClick()

        assertEquals(1, editClicks)
    }

    @Test
    fun editSheet_showsFieldsAndSaveButton() {
        composeRule.setContent {
            MoneyTrackTheme {
                ProfileScreen(
                    uiState = baseState().copy(
                        isEditSheetVisible = true,
                        editName = "Nova",
                        isSaveEnabled = true,
                    ),
                    navigationCallbacks = baseNavigationCallbacks(),
                    actionCallbacks = baseActionCallbacks(),
                )
            }
        }

        composeRule.onNodeWithText("What should we call you?").assertIsDisplayed()
        composeRule.onNodeWithText("Your name stays on this phone. Pick one of ours or type your own.").assertExists()
        composeRule.onNodeWithText("Nova").assertExists()
        composeRule.onNodeWithText("Save").assertExists()
    }

    @Test
    fun clearDataRow_clickCallsCallback() {
        var clearDataClicks = 0
        composeRule.setContent {
            MoneyTrackTheme {
                ProfileScreen(
                    uiState = baseState(),
                    navigationCallbacks = baseNavigationCallbacks(),
                    actionCallbacks = baseActionCallbacks(
                        onClearDataClick = { clearDataClicks++ },
                    ),
                )
            }
        }

        composeRule.onNodeWithText("Clear all data").performClick()

        assertEquals(1, clearDataClicks)
    }

    @Test
    fun exportRow_clickCallsCallback() {
        var exportClicks = 0
        composeRule.setContent {
            MoneyTrackTheme {
                ProfileScreen(
                    uiState = baseState(),
                    navigationCallbacks = baseNavigationCallbacks(),
                    actionCallbacks = baseActionCallbacks(
                        onExportClick = { exportClicks++ },
                    ),
                )
            }
        }

        composeRule.onNodeWithText("Export data").performClick()

        assertEquals(1, exportClicks)
    }

    @Test
    fun clearDataSheet_buttonsTriggerCallbacks() {
        var dismissClicks = 0
        var confirmClicks = 0
        composeRule.setContent {
            MoneyTrackTheme {
                ProfileScreen(
                    uiState = baseState().copy(isClearDataSheetVisible = true),
                    navigationCallbacks = baseNavigationCallbacks(),
                    actionCallbacks = baseActionCallbacks(
                        onDismissClearDataSheet = { dismissClicks++ },
                        onConfirmClearData = { confirmClicks++ },
                    ),
                )
            }
        }

        composeRule.onNodeWithText("Clear all data?").assertIsDisplayed()
        composeRule.onNodeWithText("Cancel").performClick()
        composeRule.onNodeWithText("Clear everything").performClick()

        assertEquals(1, dismissClicks)
        assertEquals(1, confirmClicks)
    }

    @Test
    fun photoButton_isAnnouncedAndOpensThePhotoOptions() {
        var photoClicks = 0
        composeRule.setContent {
            MoneyTrackTheme {
                ProfileScreen(
                    uiState = baseState(),
                    navigationCallbacks = baseNavigationCallbacks(),
                    actionCallbacks = baseActionCallbacks().copy(onPhotoClick = { photoClicks++ }),
                )
            }
        }

        composeRule.onNodeWithContentDescription("Change profile photo")
            .assertHasClickAction()
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "No photo yet"))
            .performClick()

        assertEquals(1, photoClicks)
    }

    @Test
    fun photoSheet_withoutPhoto_offersCameraAndGalleryOnly() {
        var cameraClicks = 0
        var galleryClicks = 0
        composeRule.setContent {
            MoneyTrackTheme {
                ProfileScreen(
                    uiState = baseState().copy(isPhotoSheetVisible = true),
                    navigationCallbacks = baseNavigationCallbacks(),
                    actionCallbacks = baseActionCallbacks().copy(
                        onTakePhoto = { cameraClicks++ },
                        onChoosePhoto = { galleryClicks++ },
                    ),
                )
            }
        }

        composeRule.onNodeWithText("Profile photo").assertIsDisplayed()
        composeRule.onNodeWithText("Remove photo").assertDoesNotExist()
        composeRule.onNodeWithText("Take a photo").performClick()
        composeRule.onNodeWithText("Choose from gallery").performClick()

        assertEquals(1, cameraClicks)
        assertEquals(1, galleryClicks)
    }

    @Test
    fun photoSheet_withPhoto_canRemoveIt() {
        var removeClicks = 0
        composeRule.setContent {
            MoneyTrackTheme {
                ProfileScreen(
                    uiState = baseState().copy(
                        isPhotoSheetVisible = true,
                        photo = ProfilePhoto(path = "/missing/photo.jpg", version = 1L),
                    ),
                    navigationCallbacks = baseNavigationCallbacks(),
                    actionCallbacks = baseActionCallbacks().copy(onRemovePhoto = { removeClicks++ }),
                )
            }
        }

        composeRule.onNodeWithText("Remove photo").performClick()

        assertEquals(1, removeClicks)
    }

    private fun baseState(): ProfileUiState = ProfileUiState(
        name = "Saver",
        editName = "",
        isEditSheetVisible = false,
        isClearDataSheetVisible = false,
        clearDataCompleted = false,
        isSaveEnabled = false,
    )

    private fun baseNavigationCallbacks(): ProfileNavigationCallbacks = ProfileNavigationCallbacks(
        onBottomRouteClick = {},
        onAddExpenseClick = {},
    )

    private fun baseActionCallbacks(
        onEditClick: () -> Unit = {},
        onExportClick: () -> Unit = {},
        onDismissEditSheet: () -> Unit = {},
        onEditNameChanged: (String) -> Unit = {},
        onSaveName: () -> Unit = {},
        onClearDataClick: () -> Unit = {},
        onDismissClearDataSheet: () -> Unit = {},
        onConfirmClearData: () -> Unit = {},
    ): ProfileActionCallbacks = ProfileActionCallbacks(
        onEditClick = onEditClick,
        onSettingsClick = {},
        onExportClick = onExportClick,
        onDismissEditSheet = onDismissEditSheet,
        onEditNameChanged = onEditNameChanged,
        onSaveName = onSaveName,
        onClearDataClick = onClearDataClick,
        onDismissClearDataSheet = onDismissClearDataSheet,
        onConfirmClearData = onConfirmClearData,
    )
}
