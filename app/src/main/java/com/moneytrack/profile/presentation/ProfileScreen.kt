// Copyright (c) 2026 shyakdas

@file:Suppress("LongMethod", "MagicNumber")

package com.moneytrack.profile.presentation

import android.content.Context
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.moneytrack.R
import com.moneytrack.common.ui.MainTabScaffold
import com.moneytrack.common.ui.TabTopBar
import com.moneytrack.common.ui.TabTopBarCollapseDistance
import com.moneytrack.common.ui.topBarCollapsedFraction
import com.moneytrack.home.presentation.ROUTE_HOME
import com.moneytrack.home.presentation.ROUTE_PROFILE
import com.moneytrack.home.presentation.ROUTE_TRANSACTION
import com.moneytrack.profile.domain.repository.ProfilePhoto
import java.io.File
import ui.components.calm.CalmCard
import ui.components.calm.CalmChip
import ui.components.calm.CalmDivider
import ui.components.calm.CalmListRow
import ui.components.calm.HeroIcon
import ui.components.calm.PageHeader
import ui.components.calm.ScreenPadding
import ui.components.calm.SectionLabel
import ui.components.calm.TileTone
import ui.components.form.input.InputField
import ui.components.navigation.button.ButtonVariant
import ui.components.navigation.button.LargeButton
import ui.components.surface.MoneyTrackBottomSheet
import ui.motion.enterUp
import ui.theme.AppTheme

data class ProfileNavigationCallbacks(
    val onBottomRouteClick: (String) -> Unit,
    val onAddExpenseClick: () -> Unit,
)

data class ProfileActionCallbacks(
    val onEditClick: () -> Unit,
    val onSettingsClick: () -> Unit,
    val onExportClick: () -> Unit,
    val onDismissEditSheet: () -> Unit,
    val onEditNameChanged: (String) -> Unit,
    val onSaveName: () -> Unit,
    val onClearDataClick: () -> Unit,
    val onDismissClearDataSheet: () -> Unit,
    val onConfirmClearData: () -> Unit,
    val onPhotoClick: () -> Unit = {},
    val onDismissPhotoSheet: () -> Unit = {},
    val onTakePhoto: () -> Unit = {},
    val onChoosePhoto: () -> Unit = {},
    val onRemovePhoto: () -> Unit = {},
    val onStatementsClick: () -> Unit = {},
)

@Suppress("LongParameterList")
@Composable
fun ProfileRoute(
    onHomeClick: () -> Unit,
    onTransactionClick: () -> Unit,
    onAddExpenseClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onExportClick: () -> Unit,
    onStatementsClick: () -> Unit = {},
) {
    val viewModel: ProfileViewModel = hiltViewModel()
    val uiState = viewModel.uiState.collectAsStateWithLifecycle().value
    val context = LocalContext.current
    val photoFailedMessage = stringResource(R.string.profile_photo_failed)

    LaunchedEffect(uiState.clearDataCompleted) {
        if (uiState.clearDataCompleted) {
            viewModel.onClearDataHandled()
        }
    }
    LaunchedEffect(uiState.photoFailed) {
        if (uiState.photoFailed) {
            Toast.makeText(context, photoFailedMessage, Toast.LENGTH_SHORT).show()
            viewModel.onPhotoFailureShown()
        }
    }

    var pendingCameraUri by rememberSaveable { mutableStateOf<String?>(null) }
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri -> viewModel.onPhotoPicked(uri?.toString()) }
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture(),
    ) { isCaptured ->
        viewModel.onPhotoPicked(pendingCameraUri.takeIf { isCaptured })
        pendingCameraUri = null
    }

    ProfileScreen(
        uiState = uiState,
        navigationCallbacks = ProfileNavigationCallbacks(
            onBottomRouteClick = { route ->
                when (route) {
                    ROUTE_HOME -> onHomeClick()
                    ROUTE_TRANSACTION -> onTransactionClick()
                    else -> Unit
                }
            },
            onAddExpenseClick = onAddExpenseClick,
        ),
        actionCallbacks = ProfileActionCallbacks(
            onEditClick = viewModel::showEditSheet,
            onSettingsClick = onSettingsClick,
            onExportClick = onExportClick,
            onStatementsClick = onStatementsClick,
            onDismissEditSheet = viewModel::hideEditSheet,
            onEditNameChanged = viewModel::onNameChanged,
            onSaveName = viewModel::saveName,
            onClearDataClick = viewModel::showClearDataSheet,
            onDismissClearDataSheet = viewModel::hideClearDataSheet,
            onConfirmClearData = viewModel::clearLocalData,
            onPhotoClick = viewModel::showPhotoSheet,
            onDismissPhotoSheet = viewModel::hidePhotoSheet,
            onTakePhoto = {
                val uri = context.createProfileCameraUri()
                pendingCameraUri = uri.toString()
                runCatching { cameraLauncher.launch(uri) }.onFailure { viewModel.onPhotoPicked(null) }
            },
            onChoosePhoto = {
                galleryLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            },
            onRemovePhoto = viewModel::removePhoto,
        ),
    )
}

/** A fresh file the camera app can write the new photo into, shared through the app's file provider. */
private fun Context.createProfileCameraUri(): Uri {
    val directory = File(cacheDir, PROFILE_CAMERA_DIRECTORY).apply { mkdirs() }
    val file = File.createTempFile("profile_", ".jpg", directory)
    return FileProvider.getUriForFile(this, "$packageName.fileprovider", file)
}

private const val PROFILE_CAMERA_DIRECTORY = "profile_camera"

@Composable
fun ProfileScreen(
    uiState: ProfileUiState,
    navigationCallbacks: ProfileNavigationCallbacks,
    actionCallbacks: ProfileActionCallbacks,
) {
    MainTabScaffold(
        selectedRoute = ROUTE_PROFILE,
        onTabSelected = navigationCallbacks.onBottomRouteClick,
        onAddExpenseClick = null,
    ) { innerPadding ->
        ProfileContent(
            name = uiState.name,
            photo = uiState.photo,
            isPhotoSaving = uiState.isPhotoSaving,
            innerPadding = innerPadding,
            actionCallbacks = actionCallbacks,
        )
    }

    if (uiState.isPhotoSheetVisible) {
        ProfilePhotoBottomSheet(
            hasPhoto = uiState.photo != null,
            onDismiss = actionCallbacks.onDismissPhotoSheet,
            onTakePhoto = actionCallbacks.onTakePhoto,
            onChoosePhoto = actionCallbacks.onChoosePhoto,
            onRemovePhoto = actionCallbacks.onRemovePhoto,
        )
    }

    if (uiState.isEditSheetVisible) {
        EditProfileNameBottomSheet(
            value = uiState.editName,
            onValueChange = actionCallbacks.onEditNameChanged,
            onDismiss = actionCallbacks.onDismissEditSheet,
            onSave = actionCallbacks.onSaveName,
            isSaveEnabled = uiState.isSaveEnabled,
        )
    }

    if (uiState.isClearDataSheetVisible) {
        ClearDataBottomSheet(
            onDismiss = actionCallbacks.onDismissClearDataSheet,
            onConfirm = actionCallbacks.onConfirmClearData,
        )
    }
}

@Composable
private fun ProfileContent(
    name: String,
    photo: ProfilePhoto?,
    isPhotoSaving: Boolean,
    innerPadding: PaddingValues,
    actionCallbacks: ProfileActionCallbacks,
) {
    val scrollState = rememberScrollState()
    val collapseDistancePx = with(LocalDensity.current) { TabTopBarCollapseDistance.toPx() }
    val topBarFraction by remember(scrollState, collapseDistancePx) {
        derivedStateOf { scrollState.topBarCollapsedFraction(collapseDistancePx) }
    }
    val layoutDirection = LocalLayoutDirection.current
    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            // The page runs up under the status bar, behind the see-through top bar.
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    start = innerPadding.calculateStartPadding(layoutDirection),
                    end = innerPadding.calculateEndPadding(layoutDirection),
                    bottom = innerPadding.calculateBottomPadding(),
                )
                .verticalScroll(scrollState)
                .padding(top = innerPadding.calculateTopPadding())
                .padding(horizontal = ScreenPadding),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            PageHeader(title = stringResource(R.string.nav_profile), horizontalPadding = 0.dp)
            ProfileIdentityCard(
                name = name,
                photo = photo,
                isPhotoSaving = isPhotoSaving,
                onPhotoClick = actionCallbacks.onPhotoClick,
                onEditClick = actionCallbacks.onEditClick,
                modifier = Modifier.enterUp(0),
            )
            SectionLabel(text = stringResource(R.string.profile_section_app), modifier = Modifier.enterUp(1))
            CalmCard(modifier = Modifier.enterUp(2)) {
                CalmListRow(
                    title = stringResource(R.string.profile_action_settings),
                    subtitle = stringResource(R.string.profile_action_settings_desc),
                    icon = Icons.Outlined.Settings,
                    onClick = actionCallbacks.onSettingsClick,
                )
                CalmDivider(inset = 68.dp)
                CalmListRow(
                    title = stringResource(R.string.profile_action_export),
                    subtitle = stringResource(R.string.profile_action_export_desc),
                    icon = Icons.Outlined.FileDownload,
                    onClick = actionCallbacks.onExportClick,
                )
                CalmDivider(inset = 68.dp)
                CalmListRow(
                    title = stringResource(R.string.profile_action_statements),
                    subtitle = stringResource(R.string.profile_action_statements_desc),
                    icon = Icons.Outlined.Description,
                    onClick = actionCallbacks.onStatementsClick,
                )
            }
            SectionLabel(text = stringResource(R.string.profile_section_data), modifier = Modifier.enterUp(3))
            CalmCard(modifier = Modifier.enterUp(4)) {
                CalmListRow(
                    title = stringResource(R.string.profile_action_logout),
                    subtitle = stringResource(R.string.profile_action_clear_desc),
                    icon = Icons.Outlined.DeleteOutline,
                    tone = TileTone.Expense,
                    titleColor = AppTheme.colors.error,
                    onClick = actionCallbacks.onClearDataClick,
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
                    .enterUp(5),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    modifier = Modifier
                        .background(AppTheme.colors.successContainer, CircleShape)
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Lock,
                        contentDescription = null,
                        tint = AppTheme.colors.success,
                        modifier = Modifier.size(14.dp),
                    )
                    Text(
                        text = stringResource(R.string.profile_privacy_note),
                        style = AppTheme.typography.labelMedium,
                        color = AppTheme.colors.success,
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
        TabTopBar(
            title = stringResource(R.string.nav_profile),
            collapsedFraction = topBarFraction,
        )
    }
}

@Composable
@Suppress("LongParameterList")
private fun ProfileIdentityCard(
    name: String,
    photo: ProfilePhoto?,
    isPhotoSaving: Boolean,
    onPhotoClick: () -> Unit,
    onEditClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth().padding(top = 8.dp, bottom = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        ProfilePhotoButton(
            name = name,
            photo = photo,
            isSaving = isPhotoSaving,
            onClick = onPhotoClick,
        )
        Text(
            text = name,
            style = AppTheme.typography.headlineSmall,
            color = AppTheme.colors.onSurface,
            modifier = Modifier.semantics { heading() },
        )
        ProfileEditButton(onClick = onEditClick)
    }
}

/** Lets the user take a new profile photo, pick one from the gallery, or remove the one they have. */
@Composable
private fun ProfilePhotoBottomSheet(
    hasPhoto: Boolean,
    onDismiss: () -> Unit,
    onTakePhoto: () -> Unit,
    onChoosePhoto: () -> Unit,
    onRemovePhoto: () -> Unit,
) {
    MoneyTrackBottomSheet(onDismissRequest = onDismiss) {
        ProfilePhotoSheetContent(
            hasPhoto = hasPhoto,
            onTakePhoto = onTakePhoto,
            onChoosePhoto = onChoosePhoto,
            onRemovePhoto = onRemovePhoto,
        )
    }
}

@Composable
internal fun ProfilePhotoSheetContent(
    hasPhoto: Boolean,
    onTakePhoto: () -> Unit,
    onChoosePhoto: () -> Unit,
    onRemovePhoto: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
            .padding(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = stringResource(id = R.string.profile_photo_title),
            style = AppTheme.typography.titleLarge,
            color = AppTheme.colors.onSurface,
            modifier = Modifier
                .fillMaxWidth()
                .semantics { heading() },
            textAlign = TextAlign.Center,
        )
        CalmCard {
            CalmListRow(
                title = stringResource(id = R.string.profile_photo_camera),
                icon = Icons.Outlined.PhotoCamera,
                onClick = onTakePhoto,
            )
            CalmDivider(inset = 68.dp)
            CalmListRow(
                title = stringResource(id = R.string.profile_photo_gallery),
                icon = Icons.Outlined.PhotoLibrary,
                onClick = onChoosePhoto,
            )
            if (hasPhoto) {
                CalmDivider(inset = 68.dp)
                CalmListRow(
                    title = stringResource(id = R.string.profile_photo_remove),
                    icon = Icons.Outlined.DeleteOutline,
                    tone = TileTone.Expense,
                    titleColor = AppTheme.colors.error,
                    onClick = onRemovePhoto,
                )
            }
        }
    }
}

@Composable
private fun EditProfileNameBottomSheet(
    value: String,
    onValueChange: (String) -> Unit,
    onDismiss: () -> Unit,
    onSave: () -> Unit,
    isSaveEnabled: Boolean,
) {
    MoneyTrackBottomSheet(onDismissRequest = onDismiss) {
        EditProfileNameContent(
            value = value,
            onValueChange = onValueChange,
            onSave = onSave,
            isSaveEnabled = isSaveEnabled,
        )
    }
}

/** Name sheet with a live avatar preview and a few playful name ideas to tap. */
@Composable
internal fun EditProfileNameContent(
    value: String,
    onValueChange: (String) -> Unit,
    onSave: () -> Unit,
    isSaveEnabled: Boolean,
) {
    val suggestions = listOf(
        stringResource(R.string.profile_name_idea_saver),
        stringResource(R.string.profile_name_idea_boss),
        stringResource(R.string.profile_name_idea_smart),
    )
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
            .padding(bottom = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        ProfileAvatar(name = value, size = 72.dp)
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = stringResource(id = R.string.profile_edit_sheet_title),
                style = AppTheme.typography.titleLarge,
                color = AppTheme.colors.onSurface,
            )
            Text(
                text = stringResource(id = R.string.profile_edit_sheet_desc),
                style = AppTheme.typography.bodyMedium,
                color = AppTheme.colors.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
        InputField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = stringResource(id = R.string.profile_edit_name_placeholder),
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        ) {
            suggestions.forEach { idea ->
                CalmChip(label = idea, selected = value == idea, onClick = { onValueChange(idea) })
            }
        }
        LargeButton(
            text = stringResource(id = R.string.profile_edit_save),
            onClick = onSave,
            enabled = isSaveEnabled,
        )
    }
}

@Composable
private fun ClearDataBottomSheet(
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    MoneyTrackBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            HeroIcon(icon = Icons.Outlined.DeleteOutline, tone = TileTone.Expense, size = 72.dp)
            Text(
                text = stringResource(id = R.string.profile_clear_data_title),
                style = AppTheme.typography.titleLarge,
                color = AppTheme.colors.onSurface,
                textAlign = TextAlign.Center,
            )
            Text(
                text = stringResource(id = R.string.profile_clear_data_desc),
                style = AppTheme.typography.bodyMedium,
                color = AppTheme.colors.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            Text(
                text = stringResource(id = R.string.profile_clear_data_export_hint),
                style = AppTheme.typography.bodySmall,
                color = AppTheme.colors.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            LargeButton(
                text = stringResource(id = R.string.profile_clear_data_yes),
                onClick = onConfirm,
                variant = ButtonVariant.DANGER,
            )
            LargeButton(
                text = stringResource(id = R.string.profile_clear_data_no),
                onClick = onDismiss,
                variant = ButtonVariant.GHOST,
            )
        }
    }
}
