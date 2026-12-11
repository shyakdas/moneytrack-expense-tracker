// Copyright (c) 2026 shyakdas

@file:Suppress("LongMethod", "MagicNumber", "MatchingDeclarationName")

package com.moneytrack.profile.presentation

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.moneytrack.R
import com.moneytrack.profile.domain.model.CsvExportPayload
import com.moneytrack.profile.domain.model.ExportDataType
import com.moneytrack.profile.domain.model.ExportDateRange
import com.moneytrack.profile.domain.model.ExportFormat
import ui.components.calm.CalmCard
import ui.components.calm.CalmChip
import ui.components.calm.CalmDivider
import ui.components.calm.CalmListRow
import ui.components.calm.CalmTopBar
import ui.components.calm.collapsingTopBar
import ui.components.calm.rememberCollapsingTopBar
import ui.components.calm.HeroIcon
import ui.components.calm.ScreenPadding
import ui.components.calm.SectionLabel
import ui.components.navigation.button.LargeButton
import ui.motion.enterUp
import ui.theme.AppTheme

data class ExportDataActions(
    val onBackClick: () -> Unit,
    val onDataTypeSelected: (ExportDataType) -> Unit,
    val onDateRangeSelected: (ExportDateRange) -> Unit,
    val onFormatSelected: (ExportFormat) -> Unit,
    val onExportClick: () -> Unit,
)

@Composable
fun ExportDataRoute(
    onBackClick: () -> Unit,
) {
    val viewModel: ExportDataViewModel = hiltViewModel()
    val uiState = viewModel.uiState.collectAsStateWithLifecycle().value
    val context = LocalContext.current
    var pendingPayload by remember { mutableStateOf<CsvExportPayload?>(null) }

    val createDocumentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument(EXPORT_CSV_MIME_TYPE),
    ) { uri ->
        val payload = pendingPayload
        pendingPayload = null
        val isSuccess = if (uri != null && payload != null) {
            writeCsvToUri(
                context = context,
                uri = uri,
                content = payload.content,
            )
        } else {
            false
        }
        viewModel.onExportDocumentCreated(success = isSuccess)
    }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                ExportDataEvent.Completed -> onBackClick()
                is ExportDataEvent.RequestDocumentCreation -> {
                    pendingPayload = event.payload
                    createDocumentLauncher.launch(event.payload.fileName)
                }
            }
        }
    }

    ExportDataScreen(
        uiState = uiState,
        actions = ExportDataActions(
            onBackClick = onBackClick,
            onDataTypeSelected = viewModel::onDataTypeSelected,
            onDateRangeSelected = viewModel::onDateRangeSelected,
            onFormatSelected = viewModel::onFormatSelected,
            onExportClick = viewModel::onExportClick,
        ),
    )
}

@Composable
fun ExportDataScreen(
    uiState: ExportDataUiState,
    actions: ExportDataActions,
) {
    val ranges = listOf(
        ExportDateRange.LAST_30_DAYS to stringResource(id = R.string.export_data_range_30),
        ExportDateRange.LAST_60_DAYS to stringResource(id = R.string.export_data_range_60),
        ExportDateRange.LAST_90_DAYS to stringResource(id = R.string.export_data_range_90),
        ExportDateRange.LAST_120_DAYS to stringResource(id = R.string.export_data_range_120),
    )

    val topBar = rememberCollapsingTopBar()
    Scaffold(
        modifier = Modifier.collapsingTopBar(topBar),
        containerColor = AppTheme.colors.background,
        topBar = {
            CalmTopBar(
                collapsing = topBar,
                title = stringResource(id = R.string.export_data_title),
                onBack = actions.onBackClick,
            )
        },
        bottomBar = {
            LargeButton(
                text = stringResource(id = R.string.export_data_button),
                onClick = actions.onExportClick,
                leadingIcon = Icons.Outlined.FileDownload,
                enabled = !uiState.isExporting,
                modifier = Modifier
                    .navigationBarsPadding()
                    .padding(ScreenPadding),
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = ScreenPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Spacer(modifier = Modifier.height(8.dp))
            HeroIcon(icon = Icons.Outlined.FileDownload, size = 80.dp, modifier = Modifier.enterUp(0))
            Text(
                text = stringResource(id = R.string.export_data_intro),
                style = AppTheme.typography.bodyMedium,
                color = AppTheme.colors.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .padding(horizontal = 24.dp)
                    .enterUp(1),
            )
            Spacer(modifier = Modifier.height(4.dp))
            SectionLabel(
                text = stringResource(id = R.string.export_data_range_label),
                modifier = Modifier
                    .fillMaxWidth()
                    .enterUp(2),
            )
            Column(
                modifier = Modifier.enterUp(3),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ranges.chunked(2).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        row.forEach { (range, label) ->
                            CalmChip(
                                label = label,
                                selected = uiState.selectedDateRange == range,
                                onClick = { actions.onDateRangeSelected(range) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }
            SectionLabel(
                text = stringResource(id = R.string.export_data_scope_label),
                modifier = Modifier
                    .fillMaxWidth()
                    .enterUp(4),
            )
            CalmCard(modifier = Modifier.enterUp(5)) {
                CalmListRow(
                    title = stringResource(id = R.string.export_data_scope_all),
                    icon = Icons.AutoMirrored.Outlined.ReceiptLong,
                )
                CalmDivider(inset = 68.dp)
                CalmListRow(
                    title = stringResource(id = R.string.export_data_format_label),
                    icon = Icons.Outlined.Description,
                    value = stringResource(id = R.string.export_data_format_csv),
                )
            }
        }
    }
}
