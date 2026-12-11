// Copyright (c) 2026 shyakdas

package ui.components.card.transaction

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.moneytrack.designsystem.R
import ui.components.calm.IconTile
import ui.components.calm.TileTone
import ui.theme.AppTheme
import ui.theme.MoneyTrackTheme

/**
 * One transaction as a calm row: category tile, title, note and time, amount.
 * Expenses keep the normal text color with a minus sign; only income is colored. No type badges.
 */
@Composable
fun TransactionCard(
    icon: ImageVector,
    category: String? = null,
    title: String,
    subtitle: String?,
    amount: String,
    date: String? = null,
    time: String,
    type: TransactionType,
    modifier: Modifier = Modifier
) {
    val isIncome = type == TransactionType.INCOME
    val amountText = if (isIncome && !amount.trimStart().startsWith("+")) "+$amount" else amount
    val detail = listOfNotNull(subtitle?.takeIf { it.isNotBlank() }, time.takeIf { it.isNotBlank() })
        .joinToString(separator = " · ")

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(AppTheme.colors.surface)
            // TalkBack reads the row as one item: title, note, time and amount.
            .semantics(mergeDescendants = true) {}
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        IconTile(
            icon = icon,
            tone = if (isIncome) TileTone.Income else TileTone.Auto,
            key = category ?: title,
        )
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = title.ifBlank { category.orEmpty() },
                style = AppTheme.typography.titleSmall,
                color = AppTheme.colors.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (detail.isNotEmpty()) {
                Text(
                    text = detail,
                    style = AppTheme.typography.bodySmall,
                    color = AppTheme.colors.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Text(
            text = amountText,
            style = AppTheme.typography.titleSmall,
            color = if (isIncome) AppTheme.colors.income else AppTheme.colors.expense,
        )
    }
}

@Preview(name = "Transaction Card – Light & Dark")
@Composable
private fun TransactionCardPreview() {
    Column {
        MoneyTrackTheme(darkTheme = false) { TransactionPreviewContent() }
        MoneyTrackTheme(darkTheme = true) { TransactionPreviewContent() }
    }
}

@Composable
private fun TransactionPreviewContent() {
    Column(
        modifier = Modifier
            .background(AppTheme.colors.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        TransactionCard(
            icon = ImageVector.vectorResource(R.drawable.shopping_bag),
            category = "Shopping",
            title = "Groceries",
            subtitle = "Weekly shop",
            amount = "-₹120",
            time = "10:00 AM",
            type = TransactionType.EXPENSE,
        )
        TransactionCard(
            icon = ImageVector.vectorResource(R.drawable.salary),
            category = "Salary",
            title = "Salary",
            subtitle = null,
            amount = "₹5,000",
            time = "4:30 PM",
            type = TransactionType.INCOME,
        )
    }
}
