// Copyright (c) 2026 shyakdas

@file:Suppress("LongMethod", "MagicNumber")

package com.moneytrack.profile.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.moneytrack.R
import com.moneytrack.common.ui.MainTabScaffold
import com.moneytrack.home.presentation.ROUTE_HOME
import com.moneytrack.home.presentation.ROUTE_PROFILE
import com.moneytrack.home.presentation.ROUTE_TRANSACTION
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
)

@Composable
fun ProfileRoute(
    onHomeClick: () -> Unit,
    onTransactionClick: () -> Unit,
    onAddExpenseClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onExportClick: () -> Unit,
) {
    val viewModel: ProfileViewModel = hiltViewModel()
    val uiState = viewModel.uiState.collectAsStateWithLifecycle().value

    LaunchedEffect(uiState.clearDataCompleted) {
        if (uiState.clearDataCompleted) {
            viewModel.onClearDataHandled()
        }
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
            onDismissEditSheet = viewModel::hideEditSheet,
            onEditNameChanged = viewModel::onNameChanged,
            onSaveName = viewModel::saveName,
            onClearDataClick = viewModel::showClearDataSheet,
            onDismissClearDataSheet = viewModel::hideClearDataSheet,
            onConfirmClearData = viewModel::clearLocalData,
        ),
    )
}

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
            innerPadding = innerPadding,
            actionCallbacks = actionCallbacks,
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
    innerPadding: PaddingValues,
    actionCallbacks: ProfileActionCallbacks,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = ScreenPadding),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        PageHeader(title = stringResource(R.string.nav_profile), horizontalPadding = 0.dp)
        ProfileIdentityCard(
            name = name,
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
}

@Composable
private fun ProfileIdentityCard(
    name: String,
    onEditClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth().padding(top = 8.dp, bottom = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        ProfileAvatar(name = name, size = 96.dp)
        Text(text = name, style = AppTheme.typography.headlineSmall, color = AppTheme.colors.onSurface)
        ProfileEditButton(onClick = onEditClick)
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
