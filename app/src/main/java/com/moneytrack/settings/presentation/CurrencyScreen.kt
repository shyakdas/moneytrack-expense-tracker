// Copyright (c) 2026 shyakdas

@file:Suppress("LongMethod", "MagicNumber")

package com.moneytrack.settings.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.moneytrack.R
import com.moneytrack.settings.domain.model.CurrencyOption
import ui.components.calm.CalmDivider
import ui.components.calm.CalmTopBar
import ui.components.calm.RadioCheck
import ui.components.calm.ScreenPadding
import ui.components.calm.collapsingTopBar
import ui.components.calm.rememberCollapsingTopBar
import ui.motion.HapticKind
import ui.motion.tactileClickable
import ui.theme.AppTheme
import ui.theme.MoneyTrackTheme

private val FieldShape = RoundedCornerShape(16.dp)
private val ListShape = RoundedCornerShape(16.dp)

@Composable
fun CurrencyRoute(
    onBackClick: () -> Unit,
) {
    val viewModel: CurrencyViewModel = hiltViewModel()
    val uiState = viewModel.uiState.collectAsStateWithLifecycle().value

    CurrencyScreen(
        uiState = uiState,
        onBackClick = onBackClick,
        onSearchQueryChanged = viewModel::onSearchQueryChanged,
        onCurrencySelected = { currencyCode ->
            viewModel.onCurrencySelected(currencyCode)
            onBackClick()
        },
    )
}

@Composable
fun CurrencyScreen(
    uiState: CurrencyUiState,
    onBackClick: () -> Unit,
    onSearchQueryChanged: (String) -> Unit,
    onCurrencySelected: (String) -> Unit,
) {
    val topBar = rememberCollapsingTopBar()
    Scaffold(
        modifier = Modifier.collapsingTopBar(topBar),
        containerColor = AppTheme.colors.background,
        topBar = {
            CalmTopBar(
                collapsing = topBar,
                title = stringResource(id = R.string.currency_title),
                onBack = onBackClick,
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = ScreenPadding),
        ) {
            Spacer(modifier = Modifier.height(4.dp))
            CurrencySearchField(
                searchQuery = uiState.searchQuery,
                onSearchQueryChanged = onSearchQueryChanged,
            )
            Spacer(modifier = Modifier.height(12.dp))
            val selected = uiState.currencies.firstOrNull { it.code == uiState.selectedCurrencyCode }
            if (selected != null && uiState.searchQuery.isBlank()) {
                SelectedCurrencyCard(currency = selected)
                Spacer(modifier = Modifier.height(12.dp))
            }
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
                    .background(AppTheme.colors.surface, ListShape),
                contentPadding = PaddingValues(vertical = 4.dp),
            ) {
                itemsIndexed(
                    items = uiState.currencies,
                    key = { _, item -> item.code },
                ) { index, currency ->
                    CurrencyRow(
                        currency = currency,
                        isSelected = currency.code == uiState.selectedCurrencyCode,
                        onClick = { onCurrencySelected(currency.code) },
                    )
                    if (index != uiState.currencies.lastIndex) CalmDivider(inset = 68.dp)
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

/** The current currency, big and friendly: flag, symbol in the brand gradient, name and code. */
@Composable
private fun SelectedCurrencyCard(currency: CurrencyOption) {
    val colors = AppTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.primaryContainer.copy(alpha = 0.55f), ListShape)
            .border(1.5.dp, colors.primaryGradient, ListShape)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .background(colors.surface, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = currency.symbol,
                style = AppTheme.typography.headlineSmall.copy(brush = colors.primaryGradient),
                maxLines = 1,
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(id = R.string.currency_selected_label),
                style = AppTheme.typography.labelMedium,
                color = colors.primary,
            )
            Text(
                text = listOf(currency.flag, currency.countryName).filter { it.isNotEmpty() }.joinToString(" "),
                style = AppTheme.typography.titleMedium,
                color = colors.onSurface,
            )
            Text(text = currency.code, style = AppTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
        }
    }
}

@Composable
private fun CurrencySearchField(
    searchQuery: String,
    onSearchQueryChanged: (String) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .background(color = AppTheme.colors.surface, shape = FieldShape)
            .border(width = 1.dp, color = AppTheme.colors.outline, shape = FieldShape)
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(
            imageVector = Icons.Outlined.Search,
            contentDescription = null,
            tint = AppTheme.colors.onSurfaceVariant,
            modifier = Modifier.size(20.dp),
        )
        Box(modifier = Modifier.weight(1f)) {
            if (searchQuery.isBlank()) {
                Text(
                    text = stringResource(id = R.string.currency_search_hint),
                    style = AppTheme.typography.bodyMedium,
                    color = AppTheme.colors.onSurfaceVariant,
                )
            }
            BasicTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChanged,
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                cursorBrush = SolidColor(AppTheme.colors.primary),
                textStyle = AppTheme.typography.bodyMedium.copy(color = AppTheme.colors.onSurface),
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun CurrencyRow(
    currency: CurrencyOption,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .tactileClickable(haptic = HapticKind.Select, pressedScale = 0.985f, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .background(color = AppTheme.colors.surfaceVariant, shape = CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = currency.flag.ifEmpty { currency.code.take(2) },
                style = AppTheme.typography.titleLarge,
                color = AppTheme.colors.onSurface,
                maxLines = 1,
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = currency.countryName,
                style = AppTheme.typography.bodyLarge,
                color = AppTheme.colors.onSurface,
            )
            Text(
                text = currency.code,
                style = AppTheme.typography.bodyMedium,
                color = AppTheme.colors.onSurfaceVariant,
            )
        }
        Text(
            text = currency.symbol,
            style = AppTheme.typography.titleMedium,
            color = if (isSelected) AppTheme.colors.primary else AppTheme.colors.onSurfaceVariant,
            maxLines = 1,
        )
        RadioCheck(selected = isSelected)
    }
}

@Suppress("UnusedPrivateMember")
@Preview(showBackground = true, backgroundColor = 0xFFFFFFFF)
@Composable
private fun CurrencyScreenLightPreview() {
    MoneyTrackTheme(darkTheme = false) {
        CurrencyScreen(
            uiState = currencyPreviewState(),
            onBackClick = {},
            onSearchQueryChanged = {},
            onCurrencySelected = {},
        )
    }
}

private fun currencyPreviewState(): CurrencyUiState = CurrencyUiState(
    selectedCurrencyCode = "INR",
    searchQuery = "",
    currencies = listOf(
        CurrencyOption(countryName = "India", code = "INR", symbol = "₹", countryCode = "IN"),
        CurrencyOption(countryName = "United Kingdom", code = "GBP", symbol = "£", countryCode = "GB"),
        CurrencyOption(countryName = "United States", code = "USD", symbol = "$", countryCode = "US"),
        CurrencyOption(countryName = "Eurozone", code = "EUR", symbol = "€", countryCode = "EU"),
    ),
)
