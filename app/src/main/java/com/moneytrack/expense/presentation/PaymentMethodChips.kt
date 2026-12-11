// Copyright (c) 2026 shyakdas

@file:Suppress("MagicNumber")

package com.moneytrack.expense.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.moneytrack.R
import com.moneytrack.expense.domain.model.PaymentMethod
import ui.components.calm.CalmChip
import ui.components.calm.SectionLabel
import ui.motion.tactileClickable
import ui.theme.AppTheme

/**
 * The optional "Paid with" row. It stays hidden until it has been used once; until then a small link reveals it.
 * Tapping the selected chip again clears it.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PaidWithSection(
    selected: PaymentMethod?,
    isRowVisible: Boolean,
    onSelected: (PaymentMethod) -> Unit,
    onShowRow: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (!isRowVisible) {
        Text(
            text = stringResource(id = R.string.paid_with_add),
            style = AppTheme.typography.labelLarge,
            color = AppTheme.colors.primary,
            modifier = modifier
                .tactileClickable(onClick = onShowRow)
                .padding(vertical = 6.dp),
        )
        return
    }
    SectionLabel(text = stringResource(id = R.string.paid_with_label), modifier = modifier)
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        PaymentMethod.entries.forEach { method ->
            CalmChip(
                label = method.label,
                selected = method == selected,
                onClick = { onSelected(method) },
            )
        }
    }
}
