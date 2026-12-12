// Copyright (c) 2026 shyakdas

@file:Suppress("LongParameterList", "LongMethod", "MagicNumber")

package com.moneytrack.transaction.presentation

import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.moneytrack.R
import com.moneytrack.common.ui.MainTabScaffold
import com.moneytrack.common.ui.SwipeToDeleteRow
import com.moneytrack.common.ui.TabTopBar
import com.moneytrack.common.ui.TabTopBarCollapseDistance
import com.moneytrack.common.ui.topBarCollapsedFraction
import com.moneytrack.home.presentation.ROUTE_HOME
import com.moneytrack.home.presentation.ROUTE_PROFILE
import ui.components.calm.CalmCard
import ui.components.calm.CalmChip
import ui.components.calm.CalmDivider
import ui.components.calm.CalmOptionRow
import ui.components.calm.EmptyState
import ui.components.calm.MonthYearPickerSheet
import ui.components.calm.PageHeader
import ui.components.calm.SelectorPill
import ui.components.card.transaction.TransactionCard
import ui.components.card.transaction.TransactionType
import ui.motion.enterUp
import ui.motion.tactileClickable
import ui.theme.AppTheme

@Composable
fun TransactionRoute(
    onHomeClick: () -> Unit,
    onProfileClick: () -> Unit,
    onAddExpenseClick: () -> Unit,
    onEditExpenseClick: (Long) -> Unit = {},
) {
    val viewModel: TransactionViewModel = hiltViewModel()
    val uiState = viewModel.uiState.collectAsStateWithLifecycle().value

    TransactionScreen(
        uiState = uiState,
        onBottomRouteClick = { route ->
            when (route) {
                ROUTE_HOME -> onHomeClick()
                ROUTE_PROFILE -> onProfileClick()
                else -> Unit
            }
        },
        onAddExpenseClick = onAddExpenseClick,
        onTransactionCardClick = onEditExpenseClick,
        onDeleteTransaction = viewModel::deleteTransaction,
        onMonthSelected = viewModel::onMonthSelected,
        onYearSelected = viewModel::onYearSelected,
        onSortOptionSelected = viewModel::onSortOptionSelected,
        onCategorySelected = viewModel::onCategorySelected,
    )
}

@Composable
fun TransactionScreen(
    uiState: TransactionUiState,
    onBottomRouteClick: (String) -> Unit,
    onAddExpenseClick: () -> Unit,
    onTransactionCardClick: (Long) -> Unit,
    onDeleteTransaction: (Long) -> Unit,
    onMonthSelected: (TransactionMonthOption) -> Unit,
    onYearSelected: (Int) -> Unit,
    onSortOptionSelected: (TransactionSortOption) -> Unit,
    onCategorySelected: (String) -> Unit,
) {
    var isMonthPickerVisible by rememberSaveable { mutableStateOf(false) }
    var isSortSheetVisible by rememberSaveable { mutableStateOf(false) }
    val listState = rememberLazyListState()
    val collapseDistancePx = with(LocalDensity.current) { TabTopBarCollapseDistance.toPx() }
    val topBarFraction by remember(listState, collapseDistancePx) {
        derivedStateOf { listState.topBarCollapsedFraction(collapseDistancePx) }
    }

    MainTabScaffold(
        selectedRoute = com.moneytrack.home.presentation.ROUTE_TRANSACTION,
        onTabSelected = onBottomRouteClick,
        onAddExpenseClick = onAddExpenseClick,
    ) { innerPadding ->
        val layoutDirection = LocalLayoutDirection.current
        Box(modifier = Modifier.fillMaxSize()) {
            LazyColumn(
                state = listState,
                // The list runs up under the status bar, behind the see-through top bar.
                modifier = Modifier
                    .fillMaxSize()
                    .padding(
                        start = innerPadding.calculateStartPadding(layoutDirection),
                        end = innerPadding.calculateEndPadding(layoutDirection),
                        bottom = innerPadding.calculateBottomPadding(),
                    ),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = innerPadding.calculateTopPadding(),
                    bottom = 96.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                item(key = "header") {
                    PageHeader(
                        title = stringResource(R.string.nav_activity),
                        horizontalPadding = 0.dp,
                        trailing = {
                            SelectorPill(
                                label = "${uiState.selectedMonth.shortLabel.ifBlank { uiState.selectedMonth.label }} " +
                                    "${uiState.selectedMonth.year}",
                                expanded = isMonthPickerVisible,
                                onClick = { isMonthPickerVisible = true },
                            )
                        },
                    )
                }
                item(key = "pulse") {
                    MonthPulseCard(
                        summary = uiState.summary,
                        monthLabel = uiState.selectedMonth.label.ifBlank { uiState.selectedMonth.shortLabel },
                        selectedCategory = uiState.selectedCategory,
                        onCategorySelected = onCategorySelected,
                        modifier = Modifier.enterUp(0),
                    )
                }
                item(key = "filters") {
                    FilterRow(
                        categories = uiState.categoryOptions,
                        selectedCategory = uiState.selectedCategory,
                        onCategorySelected = onCategorySelected,
                        onSortClick = { isSortSheetVisible = true },
                    )
                }
                if (uiState.sections.isEmpty()) {
                    item(key = "empty") {
                        EmptyState(
                            icon = Icons.AutoMirrored.Outlined.ReceiptLong,
                            title = stringResource(R.string.transaction_empty_title),
                            message = stringResource(R.string.transaction_empty_desc),
                            modifier = Modifier
                                .padding(top = 8.dp)
                                .enterUp(),
                        )
                    }
                } else {
                    uiState.sections.forEachIndexed { sectionIndex, section ->
                        item(key = "section-${section.title}") {
                            DaySectionHeader(
                                section = section,
                                modifier = Modifier
                                    .animateItem()
                                    .padding(top = 12.dp)
                                    .enterUp(sectionIndex + 1),
                            )
                        }
                        itemsIndexed(section.items, key = { _, item -> item.id }) { itemIndex, transaction ->
                            SwipeToDeleteRow(
                                    onDelete = { onDeleteTransaction(transaction.id) },
                                    modifier = Modifier
                                        .animateItem()
                                        .enterUp(sectionIndex + itemIndex + 2),
                                ) {
                                    TransactionCard(
                                        icon = ImageVector.vectorResource(id = transaction.iconRes),
                                        category = transaction.category,
                                        title = transaction.title,
                                        subtitle = transaction.subtitle,
                                        amount = transaction.amount,
                                        date = transaction.date,
                                        time = transaction.time,
                                        type = transaction.type,
                                        modifier = Modifier.tactileClickable(
                                            enabled = transaction.type == TransactionType.EXPENSE,
                                            pressedScale = 0.98f,
                                            shape = RoundedCornerShape(16.dp),
                                            onClick = { onTransactionCardClick(transaction.id) },
                                        ),
                                    )
                                }
                        }
                    }
                }
            }
            TabTopBar(
                title = stringResource(R.string.nav_activity),
                collapsedFraction = topBarFraction,
            )
        }
    }

    if (isMonthPickerVisible) {
        MonthYearPickerSheet(
            title = stringResource(R.string.month_picker_title),
            monthLabels = uiState.monthOptions.map { it.shortLabel.ifBlank { it.label } },
            selectedMonthIndex = uiState.monthOptions.indexOfFirst {
                it.monthIndex == uiState.selectedMonth.monthIndex
            },
            years = uiState.yearOptions,
            selectedYear = uiState.selectedMonth.year,
            onMonthSelected = { index ->
                uiState.monthOptions.getOrNull(index)?.let(onMonthSelected)
                isMonthPickerVisible = false
            },
            onYearSelected = onYearSelected,
            onDismiss = { isMonthPickerVisible = false },
        )
    }
    if (isSortSheetVisible) {
        SortSheet(
            selected = uiState.selectedSortOption,
            onSelected = {
                onSortOptionSelected(it)
                isSortSheetVisible = false
            },
            onDismiss = { isSortSheetVisible = false },
        )
    }
}

@Composable
private fun FilterRow(
    categories: List<String>,
    selectedCategory: String,
    onCategorySelected: (String) -> Unit,
    onSortClick: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            categories.forEach { category ->
                CalmChip(
                    label = if (category == ALL_CATEGORIES_FILTER) {
                        stringResource(R.string.transaction_filter_all)
                    } else {
                        category
                    },
                    selected = category == selectedCategory,
                    onClick = { onCategorySelected(category) },
                    // Keeps the pill's look and reserves a 48dp tap area, like Material's own filter chips.
                    modifier = Modifier.minimumInteractiveComponentSize(),
                )
            }
        }
        Box(
            modifier = Modifier
                .size(48.dp)
                .tactileClickable(
                    pressedScale = 0.9f,
                    shape = CircleShape,
                    onClickLabel = stringResource(R.string.transaction_sort),
                    onClick = onSortClick,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.Sort,
                contentDescription = stringResource(R.string.transaction_sort),
                tint = AppTheme.colors.onSurface,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SortSheet(
    selected: TransactionSortOption,
    onSelected: (TransactionSortOption) -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = AppTheme.colors.surface,
    ) {
        Column(
            modifier = Modifier
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = stringResource(R.string.transaction_sort),
                style = AppTheme.typography.titleLarge,
                color = AppTheme.colors.onSurface,
            )
            CalmCard {
                TransactionSortOption.entries.forEachIndexed { index, option ->
                    if (index > 0) CalmDivider()
                    CalmOptionRow(
                        title = stringResource(option.labelRes),
                        selected = option == selected,
                        onClick = { onSelected(option) },
                    )
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
        }
    }
}
