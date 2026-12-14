// Copyright (c) 2026 shyakdas

@file:Suppress("LongMethod")

package com.moneytrack.insights.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.NotificationImportant
import androidx.compose.material.icons.outlined.Sms
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.moneytrack.R
import ui.components.calm.AiCaption
import ui.components.calm.CalmCard
import ui.components.calm.CalmDivider
import ui.components.calm.IconTile
import ui.components.calm.TileTone
import ui.motion.tactileClickable
import ui.theme.AppTheme

/**
 * The MoneyTrack AI cards shown on Home under the week chart, under a small sparkle header.
 * Shows nothing when there's nothing to say.
 */
@Composable
fun HomeInsightCards(
    onOpenStatement: (monthKey: String) -> Unit,
    onAddDraft: (draftId: String) -> Unit,
) {
    val viewModel: HomeInsightsViewModel = hiltViewModel()
    val state = viewModel.uiState.collectAsStateWithLifecycle().value
    if (state.warning == null && state.summary == null && state.drafts.isEmpty()) return
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        AiCaption(
            text = stringResource(id = R.string.ai_brand_name),
            modifier = Modifier.padding(start = 4.dp),
        )
        state.warning?.let { warning ->
            WarningCard(banner = warning, onDismiss = { viewModel.dismissWarning(warning.key) })
        }
        state.summary?.let { summary ->
            SummaryCardView(
                summary = summary,
                onOpen = { onOpenStatement(summary.monthKey) },
                onDismiss = viewModel::dismissSummary,
            )
        }
        if (state.drafts.isNotEmpty()) {
            DraftsCard(drafts = state.drafts, onAdd = onAddDraft, onDismiss = viewModel::dismissDraft)
        }
    }
}

@Composable
private fun WarningCard(
    banner: InsightBanner,
    onDismiss: () -> Unit,
) {
    CalmCard(contentPadding = PaddingValues(start = 16.dp, top = 12.dp, bottom = 16.dp, end = 4.dp)) {
        Row(verticalAlignment = Alignment.Top) {
            IconTile(
                icon = Icons.Outlined.NotificationImportant,
                tone = TileTone.Expense,
                modifier = Modifier.padding(top = 4.dp),
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f).padding(top = 4.dp)) {
                Text(
                    text = banner.title,
                    style = AppTheme.typography.titleSmall,
                    color = AppTheme.colors.onSurface,
                )
                Text(
                    text = banner.body,
                    style = AppTheme.typography.bodySmall,
                    color = AppTheme.colors.onSurfaceVariant,
                )
            }
            DismissButton(onClick = onDismiss)
        }
    }
}

@Composable
private fun SummaryCardView(
    summary: SummaryCard,
    onOpen: () -> Unit,
    onDismiss: () -> Unit,
) {
    CalmCard(
        modifier = Modifier.tactileClickable(onClick = onOpen),
        contentPadding = PaddingValues(start = 16.dp, top = 12.dp, bottom = 12.dp, end = 4.dp),
    ) {
        Row(verticalAlignment = Alignment.Top) {
            IconTile(
                icon = Icons.Outlined.CalendarMonth,
                tone = TileTone.Primary,
                modifier = Modifier.padding(top = 4.dp),
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f).padding(top = 4.dp)) {
                Text(
                    text = summary.title,
                    style = AppTheme.typography.titleSmall,
                    color = AppTheme.colors.onSurface,
                )
                Text(
                    text = stringResource(id = R.string.home_summary_spent, summary.totalText, summary.changeText),
                    style = AppTheme.typography.bodySmall,
                    color = AppTheme.colors.onSurfaceVariant,
                )
                summary.firstNote?.let { note ->
                    Spacer(modifier = Modifier.size(6.dp))
                    Text(text = note, style = AppTheme.typography.bodySmall, color = AppTheme.colors.onSurface)
                }
                TextButton(onClick = onOpen, contentPadding = PaddingValues(0.dp)) {
                    Text(
                        text = stringResource(id = R.string.home_summary_open),
                        style = AppTheme.typography.labelLarge,
                        color = AppTheme.colors.primary,
                    )
                }
            }
            DismissButton(onClick = onDismiss)
        }
    }
}

@Composable
private fun DraftsCard(
    drafts: List<DraftItem>,
    onAdd: (String) -> Unit,
    onDismiss: (String) -> Unit,
) {
    CalmCard(contentPadding = PaddingValues(vertical = 8.dp)) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconTile(icon = Icons.Outlined.Sms, tone = TileTone.Primary)
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = stringResource(id = R.string.home_drafts_title),
                style = AppTheme.typography.titleSmall,
                color = AppTheme.colors.onSurface,
            )
        }
        drafts.take(MAX_DRAFTS_SHOWN).forEachIndexed { index, draft ->
            if (index > 0) CalmDivider(inset = 16.dp)
            Row(
                modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 8.dp, top = 6.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${draft.amountText} · ${draft.title}",
                        style = AppTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = AppTheme.colors.onSurface,
                        maxLines = 1,
                    )
                    Text(
                        text = draft.detail,
                        style = AppTheme.typography.bodySmall,
                        color = AppTheme.colors.onSurfaceVariant,
                    )
                }
                TextButton(onClick = { onDismiss(draft.id) }) {
                    Text(
                        text = stringResource(id = R.string.home_draft_dismiss),
                        color = AppTheme.colors.onSurfaceVariant,
                    )
                }
                TextButton(onClick = { onAdd(draft.id) }) {
                    Text(text = stringResource(id = R.string.home_draft_add), color = AppTheme.colors.primary)
                }
            }
        }
    }
}

@Composable
private fun DismissButton(onClick: () -> Unit) {
    IconButton(onClick = onClick) {
        Icon(
            imageVector = Icons.Outlined.Close,
            contentDescription = stringResource(id = R.string.home_insight_dismiss),
            tint = AppTheme.colors.onSurfaceVariant,
            modifier = Modifier.size(18.dp),
        )
    }
}

private const val MAX_DRAFTS_SHOWN = 5
