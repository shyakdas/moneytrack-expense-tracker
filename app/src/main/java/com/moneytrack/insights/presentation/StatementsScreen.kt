// Copyright (c) 2026 shyakdas

@file:Suppress("LongMethod")

package com.moneytrack.insights.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.background
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.moneytrack.R
import ui.components.calm.CalmCard
import ui.components.calm.CalmDivider
import ui.components.calm.CalmListRow
import ui.components.calm.CalmTopBar
import ui.components.calm.EmptyState
import ui.components.calm.IconTile
import ui.components.calm.ScreenPadding
import ui.components.calm.SectionLabel
import ui.components.calm.TileTone
import ui.components.calm.collapsingTopBar
import ui.components.calm.rememberCollapsingTopBar
import ui.motion.enterUp
import ui.theme.AppTheme

@Composable
fun StatementsRoute(
    onBackClick: () -> Unit,
    onStatementClick: (monthKey: String) -> Unit,
) {
    val viewModel: StatementsViewModel = hiltViewModel()
    val uiState = viewModel.uiState.collectAsStateWithLifecycle().value
    StatementsScreen(uiState = uiState, onBackClick = onBackClick, onStatementClick = onStatementClick)
}

@Composable
fun StatementsScreen(
    uiState: StatementsUiState,
    onBackClick: () -> Unit,
    onStatementClick: (monthKey: String) -> Unit,
) {
    val topBar = rememberCollapsingTopBar()
    Scaffold(
        modifier = Modifier.collapsingTopBar(topBar),
        containerColor = AppTheme.colors.background,
        topBar = {
            CalmTopBar(
                collapsing = topBar,
                title = stringResource(id = R.string.statements_title),
                onBack = onBackClick,
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = ScreenPadding),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Spacer(modifier = Modifier.height(4.dp))
            when {
                uiState.isLoading -> Box(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 48.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(color = AppTheme.colors.primary)
                }
                uiState.items.isEmpty() -> EmptyState(
                    icon = Icons.Outlined.Description,
                    title = stringResource(id = R.string.statements_empty_title),
                    message = stringResource(id = R.string.statements_empty_message),
                    modifier = Modifier.enterUp(0),
                )
                else -> {
                    uiState.latest?.takeIf { it.notes.isNotEmpty() }?.let { latest ->
                        SectionLabel(
                            text = stringResource(id = R.string.statements_tips_label, latest.title),
                            modifier = Modifier.enterUp(0),
                        )
                        SavingNotesCard(notes = latest.notes, modifier = Modifier.enterUp(1))
                    }
                    SectionLabel(
                        text = stringResource(id = R.string.statements_all_label),
                        modifier = Modifier.enterUp(2),
                    )
                    CalmCard(modifier = Modifier.enterUp(LIST_CARD_ORDER)) {
                        uiState.items.forEachIndexed { index, item ->
                            if (index > 0) CalmDivider(inset = 68.dp)
                            CalmListRow(
                                title = item.label,
                                subtitle = item.changeText.takeIf { it.isNotBlank() },
                                icon = Icons.Outlined.Description,
                                value = item.totalText,
                                onClick = { onStatementClick(item.monthKey) },
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

/** Short notes on where the user could save, one per line with a dot in front. */
@Composable
fun SavingNotesCard(
    notes: List<String>,
    modifier: Modifier = Modifier,
) {
    CalmCard(modifier = modifier, contentPadding = PaddingValues(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconTile(icon = Icons.Outlined.Savings, tone = TileTone.Income)
            Spacer(modifier = Modifier.size(12.dp))
            Text(
                text = stringResource(id = R.string.statement_pdf_where_to_save),
                style = AppTheme.typography.titleSmall,
                color = AppTheme.colors.onSurface,
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            notes.forEach { note ->
                Row {
                    Box(
                        modifier = Modifier
                            .padding(top = 7.dp, end = 10.dp)
                            .size(6.dp)
                            .background(AppTheme.colors.primary, CircleShape),
                    )
                    Text(
                        text = note,
                        style = AppTheme.typography.bodyMedium,
                        color = AppTheme.colors.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

private const val LIST_CARD_ORDER = 3
