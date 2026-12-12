// Copyright (c) 2026 shyakdas

@file:Suppress("MagicNumber")

package com.moneytrack.expense.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.QrCode2
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.moneytrack.R
import com.moneytrack.expense.domain.model.PaymentMethod
import ui.components.calm.CalmChip
import ui.components.calm.SectionLabel

/**
 * The "Paid with" row: always on the form, as one line that scrolls sideways, so it never pushes the rest of the
 * form down. It stays optional: tapping the selected chip again clears it.
 */
@Composable
fun PaidWithSection(
    selected: PaymentMethod?,
    onSelected: (PaymentMethod) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionLabel(text = stringResource(id = R.string.paid_with_label))
        // Opens scrolled to the chosen method, so an edited expense paid by card or cash shows its choice.
        val listState = rememberLazyListState(
            initialFirstVisibleItemIndex = ((selected?.ordinal ?: 0) - 1).coerceAtLeast(0),
        )
        LazyRow(
            state = listState,
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(items = PaymentMethod.entries, key = { it.name }) { method ->
                CalmChip(
                    label = method.label,
                    selected = method == selected,
                    onClick = { onSelected(method) },
                    leadingIcon = method.icon,
                )
            }
        }
    }
}

internal val PaymentMethod.icon: ImageVector
    get() = when (this) {
        PaymentMethod.CASH -> Icons.Outlined.Payments
        PaymentMethod.CARD -> Icons.Outlined.CreditCard
        PaymentMethod.GPAY, PaymentMethod.PHONEPE, PaymentMethod.PAYTM, PaymentMethod.UPI -> Icons.Outlined.QrCode2
    }
