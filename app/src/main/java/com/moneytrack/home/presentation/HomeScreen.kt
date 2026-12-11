// Copyright (c) 2026 shyakdas

@file:Suppress("LongParameterList", "LongMethod", "MagicNumber")

package com.moneytrack.home.presentation

import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.moneytrack.common.ui.MainTabScaffold
import com.moneytrack.common.ui.SwipeToDeleteRow
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import ui.components.calm.AnimatedNumberText
import ui.components.calm.CalmCard
import ui.components.calm.CalmProgressBar
import ui.components.calm.EmptyState
import ui.components.calm.IconTile
import ui.components.calm.MonthYearPickerSheet
import ui.components.calm.SectionHeader
import ui.components.calm.SelectorPill
import ui.components.calm.TileTone
import ui.components.calm.formatLike
import ui.components.card.transaction.TransactionCard
import ui.components.card.transaction.TransactionType
import ui.components.navigation.button.LargeButton
import ui.motion.enterUp
import ui.motion.isMotionReduced
import ui.motion.tactileClickable
import ui.theme.AppTheme
import ui.theme.MoneyTrackTheme
import ui.theme.MotionTokens
import com.moneytrack.R as AppR

private const val WEEK_DAYS = 7
private const val BAR_MAX_HEIGHT_DP = 64
private const val BAR_MIN_HEIGHT_DP = 6
private const val BAR_GROW_DURATION_MS = 600

@Composable
fun HomeScreen(
    uiState: HomeUiState,
    isBudgetLoaded: Boolean = true,
    onBottomRouteSelected: (String) -> Unit,
    onSeeAllTransactionsClick: () -> Unit,
    onExpensesClick: () -> Unit,
    onTransactionCardClick: (Long) -> Unit,
    onDeleteTransaction: (Long) -> Unit,
    onTimeRangeSelected: (String) -> Unit,
    onMonthSelected: (HomeMonthOption) -> Unit = {},
    onYearSelected: (Int) -> Unit = {},
    onSetBudgetClick: (Double?) -> Unit,
    onAddExpenseClick: () -> Unit = {},
    today: Calendar = remember { Calendar.getInstance() },
) {
    // The redesigned Home always shows the last 7 days, so make sure the week range is active.
    LaunchedEffect(uiState.selectedRange) {
        if (uiState.selectedRange != RANGE_WEEK_LABEL) onTimeRangeSelected(RANGE_WEEK_LABEL)
    }
    MainTabScaffold(
        selectedRoute = ROUTE_HOME,
        onTabSelected = onBottomRouteSelected,
        onAddExpenseClick = onAddExpenseClick,
    ) { innerPadding ->
        if (isBudgetLoaded) {
            HomeContent(
                innerPadding = innerPadding,
                uiState = uiState,
                onSeeAllTransactionsClick = onSeeAllTransactionsClick,
                onExpensesClick = onExpensesClick,
                onTransactionCardClick = onTransactionCardClick,
                onDeleteTransaction = onDeleteTransaction,
                onMonthSelected = onMonthSelected,
                onYearSelected = onYearSelected,
                onSetBudgetClick = onSetBudgetClick,
                today = today,
            )
        }
    }
}

@Composable
private fun HomeContent(
    innerPadding: PaddingValues,
    uiState: HomeUiState,
    onSeeAllTransactionsClick: () -> Unit,
    onExpensesClick: () -> Unit,
    onTransactionCardClick: (Long) -> Unit,
    onDeleteTransaction: (Long) -> Unit,
    onMonthSelected: (HomeMonthOption) -> Unit,
    onYearSelected: (Int) -> Unit,
    onSetBudgetClick: (Double?) -> Unit,
    today: Calendar,
) {
    var isPickerVisible by rememberSaveable { mutableStateOf(false) }
    val monthLabel = uiState.selectedMonth.label.ifBlank { uiState.selectedMonth.shortLabel }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
            .verticalScroll(rememberScrollState()),
    ) {
        HomeHeader(
            uiState = uiState,
            today = today,
            trailing = {
                SelectorPill(
                    label = "${uiState.selectedMonth.shortLabel.ifBlank { monthLabel }} ${uiState.selectedMonth.year}",
                    expanded = isPickerVisible,
                    onClick = { isPickerVisible = true },
                )
            },
        )
            },
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            AnimatedContent(
                targetState = uiState.hasBudget,
                transitionSpec = {
                    fadeIn(MotionTokens.standardTween()) togetherWith fadeOut(MotionTokens.standardTween())
                },
                label = "BudgetCard",
            ) { hasBudget ->
                if (hasBudget) {
                    BudgetSummaryCard(
                        uiState = uiState,
                        monthLabel = monthLabel,
                        onClick = onExpensesClick,
                        onEditBudget = { onSetBudgetClick(uiState.budgetAmount) },
                        modifier = Modifier.enterUp(0),
                    )
                } else {
                    SetBudgetCard(
                        monthLabel = monthLabel,
                        onSetBudgetClick = { onSetBudgetClick(null) },
                        modifier = Modifier.enterUp(0),
                    )
                }
            }
            if (uiState.hasBudget || uiState.hasSpendFrequencyData) {
                WeekCard(points = uiState.spendFrequencyPoints, modifier = Modifier.enterUp(1))
            }
            SectionHeader(
                title = stringResource(AppR.string.home_recent),
                actionLabel = if (uiState.transactions.isNotEmpty()) stringResource(AppR.string.home_see_all) else null,
                onAction = onSeeAllTransactionsClick,
                modifier = Modifier
                    .padding(top = 8.dp)
                    .enterUp(2),
            )
            if (uiState.transactions.isEmpty()) {
                EmptyState(
                    icon = Icons.AutoMirrored.Outlined.ReceiptLong,
                    title = stringResource(AppR.string.home_no_expenses_title),
                    message = stringResource(AppR.string.home_empty_transactions_desc),
                    modifier = Modifier.enterUp(3),
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    uiState.transactions.forEachIndexed { index, transaction ->
                        key(transaction.id) {
                            SwipeToDeleteRow(
                                onDelete = { onDeleteTransaction(transaction.id) },
                                modifier = Modifier.enterUp(index + 3),
                            ) {
                                TransactionCard(
                                    icon = ImageVector.vectorResource(id = transaction.icon),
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
            // Leaves room so the floating Add expense button never covers the last row.
            Spacer(modifier = Modifier.height(72.dp))
        }
    }

    if (isPickerVisible) {
        MonthYearPickerSheet(
            title = stringResource(AppR.string.month_picker_title),
            monthLabels = uiState.monthOptions.map { it.shortLabel.ifBlank { it.label } },
            selectedMonthIndex = uiState.monthOptions.indexOfFirst {
                it.monthIndex == uiState.selectedMonth.monthIndex
            },
            years = uiState.yearOptions,
            selectedYear = uiState.selectedMonth.year,
            onMonthSelected = { index ->
                uiState.monthOptions.getOrNull(index)?.let(onMonthSelected)
                isPickerVisible = false
            },
            onYearSelected = onYearSelected,
            onDismiss = { isPickerVisible = false },
        )
    }
}

@Composable
private fun BudgetSummaryCard(
    uiState: HomeUiState,
    monthLabel: String,
    onClick: () -> Unit,
    onEditBudget: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val budget = uiState.budgetAmount ?: 0.0
    val left = budget - uiState.expensesAmount
    val isOver = left < 0
    val progress = if (budget > 0) (uiState.expensesAmount / budget).toFloat() else 0f

    CalmCard(
        modifier = modifier.tactileClickable(
            pressedScale = 0.985f,
            shape = RoundedCornerShape(16.dp),
            onClick = onClick,
        ),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = stringResource(
                    if (isOver) AppR.string.home_over_budget else AppR.string.home_left_to_spend,
                    monthLabel,
                ),
                style = AppTheme.typography.labelLarge,
                color = AppTheme.colors.onSurfaceVariant,
            )
            Text(
                text = stringResource(AppR.string.home_edit_budget),
                style = AppTheme.typography.labelLarge,
                color = AppTheme.colors.primary,
                modifier = Modifier
                    .tactileClickable(shape = RoundedCornerShape(8.dp), onClick = onEditBudget)
                    .padding(horizontal = 8.dp, vertical = 4.dp),
            )
        }
        AnimatedNumberText(
            value = left,
            text = uiState.accountBalanceText,
            format = remember(uiState.accountBalanceText) { formatLike(uiState.accountBalanceText) },
            style = AppTheme.typography.headlineLarge,
            color = if (isOver) AppTheme.colors.error else AppTheme.colors.onSurface,
        )
        Spacer(modifier = Modifier.height(8.dp))
        CalmProgressBar(
            progress = progress,
            color = if (isOver) AppTheme.colors.error else AppTheme.colors.primary,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(
                text = stringResource(AppR.string.home_spent_value, uiState.expensesText),
                style = AppTheme.typography.bodySmall,
                color = AppTheme.colors.onSurfaceVariant,
            )
            Text(
                text = stringResource(AppR.string.home_budget_value, uiState.budgetText.orEmpty()),
                style = AppTheme.typography.bodySmall,
                color = AppTheme.colors.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun SetBudgetCard(
    monthLabel: String,
    onSetBudgetClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    CalmCard(
        modifier = modifier,
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        IconTile(icon = Icons.Outlined.AccountBalanceWallet, tone = TileTone.Primary)
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = stringResource(AppR.string.home_set_budget_title),
            style = AppTheme.typography.titleMedium,
            color = AppTheme.colors.onSurface,
        )
        Text(
            text = stringResource(AppR.string.home_set_budget_body, monthLabel),
            style = AppTheme.typography.bodyMedium,
            color = AppTheme.colors.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(8.dp))
        LargeButton(text = stringResource(AppR.string.home_set_budget_button), onClick = onSetBudgetClick)
    }
}

/** Seven soft bars for the last 7 days; today is the solid one. Bars grow in on first show. */
@Composable
private fun WeekCard(points: List<Float>, modifier: Modifier = Modifier) {
    val values = points.takeLast(WEEK_DAYS).let { list -> List(WEEK_DAYS - list.size) { 0f } + list }
    val max = values.maxOrNull()?.takeIf { it > 0f } ?: 1f
    val labels = remember { lastSevenDayInitials() }
    val isPreview = isMotionReduced()
    val grow = remember { Animatable(if (isPreview) 1f else 0f) }
    LaunchedEffect(Unit) {
        grow.animateTo(1f, tween(BAR_GROW_DURATION_MS, easing = MotionTokens.EmphasizedEasing))
    }

    CalmCard(
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = stringResource(AppR.string.home_last_7_days),
            style = AppTheme.typography.titleSmall,
            color = AppTheme.colors.onSurface,
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom,
        ) {
            values.forEachIndexed { index, value ->
                val isToday = index == WEEK_DAYS - 1
                val target = BAR_MIN_HEIGHT_DP + (BAR_MAX_HEIGHT_DP - BAR_MIN_HEIGHT_DP) * (value / max)
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .height(BAR_MAX_HEIGHT_DP.dp)
                            .width(24.dp),
                        contentAlignment = Alignment.BottomCenter,
                    ) {
                        Box(
                            modifier = Modifier
                                .width(24.dp)
                                .height(target.dp)
                                .graphicsLayer {
                                    transformOrigin = TransformOrigin(0.5f, 1f)
                                    scaleY = grow.value
                                }
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (isToday) AppTheme.colors.primary else AppTheme.colors.primaryContainer),
                        )
                    }
                    Text(
                        text = labels[index],
                        style = AppTheme.typography.bodySmall,
                        color = if (isToday) AppTheme.colors.onSurface else AppTheme.colors.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

private fun lastSevenDayInitials(): List<String> {
    val calendar = Calendar.getInstance()
    calendar.add(Calendar.DAY_OF_YEAR, -(WEEK_DAYS - 1))
    return List(WEEK_DAYS) {
        val label = calendar.getDisplayName(Calendar.DAY_OF_WEEK, Calendar.SHORT, Locale.getDefault())
            ?.take(1)
            .orEmpty()
        calendar.add(Calendar.DAY_OF_YEAR, 1)
        label
    }
}

/**
 * Home header: today's date, then one line that tells you something useful right now
 * (daily allowance to stay on budget, how far over you are, or what you've spent),
 * with the amount picked out in the brand gradient.
 */
@Composable
private fun HomeHeader(
    uiState: HomeUiState,
    today: Calendar,
    trailing: @Composable () -> Unit,
) {
    val colors = AppTheme.colors
    val dateLabel = remember(today) {
        SimpleDateFormat("EEEE, d MMM", Locale.getDefault()).format(today.time)
    }
    val format = remember(uiState.accountBalanceText) { formatLike(uiState.accountBalanceText) }
    val isCurrentMonth = uiState.selectedMonth.year == today.get(Calendar.YEAR) &&
        uiState.selectedMonth.monthIndex == today.get(Calendar.MONTH)
    val budget = uiState.budgetAmount ?: 0.0
    val left = budget - uiState.expensesAmount
    val daysLeft = today.getActualMaximum(Calendar.DAY_OF_MONTH) - today.get(Calendar.DAY_OF_MONTH) + 1
    val insight = when {
        !isCurrentMonth -> HeaderInsight(AppR.string.home_header_past, uiState.expensesText)
        uiState.hasBudget && budget > 0 && left < 0 -> HeaderInsight(AppR.string.home_header_over, format(-left))
        uiState.hasBudget && budget > 0 -> HeaderInsight(AppR.string.home_header_per_day, format(left / daysLeft))
        uiState.expensesAmount > 0 -> HeaderInsight(AppR.string.home_header_spent, uiState.expensesText)
        else -> HeaderInsight(AppR.string.home_header_fresh, null)
    }
    val template = if (insight.amount != null) {
        stringResource(insight.text, AMOUNT_TOKEN)
    } else {
        stringResource(insight.text)
    }
    val highlight = SpanStyle(brush = colors.primaryGradient, fontWeight = FontWeight.Medium)
    val title = remember(template, insight.amount, highlight) {
        buildAnnotatedString {
            val at = template.indexOf(AMOUNT_TOKEN)
            if (at < 0 || insight.amount == null) {
                append(template)
            } else {
                append(template.substring(0, at))
                withStyle(highlight) { append(insight.amount) }
                append(template.substring(at + AMOUNT_TOKEN.length))
            }
        }
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(text = dateLabel, style = AppTheme.typography.labelLarge, color = colors.onSurfaceVariant)
            AnimatedContent(
                targetState = title,
                transitionSpec = {
                    fadeIn(MotionTokens.standardTween()) togetherWith fadeOut(MotionTokens.standardTween())
                },
                label = "HomeHeaderInsight",
            ) { text ->
                Text(text = text, style = AppTheme.typography.titleLarge, color = colors.onSurface)
            }
        }
        trailing()
    }
}

private data class HeaderInsight(@StringRes val text: Int, val amount: String?)

private const val AMOUNT_TOKEN = "\u0000"

private const val RANGE_WEEK_LABEL = "Week"

@Suppress("UnusedPrivateMember")
@Preview(showBackground = true)
@Composable
private fun HomeScreenPreview() {
    MoneyTrackTheme(darkTheme = false) {
        HomeScreen(
            uiState = HomeUiState(
                accountBalanceText = "₹38,800",
                hasBudget = true,
                budgetAmount = 40000.0,
                budgetText = "₹40,000",
                hasExpenses = true,
                expensesAmount = 1200.0,
                expensesText = "₹1,200",
                spendFrequencyPoints = listOf(120f, 280f, 60f, 360f, 240f, 40f, 180f),
                hasSpendFrequencyData = true,
                transactions = emptyList(),
                selectedBottomRoute = ROUTE_HOME,
                selectedRange = "Week",
                selectedMonth = currentHomeMonthOption(),
                monthOptions = homeMonthOptions(),
                yearOptions = homeYearOptions(),
            ),
            onBottomRouteSelected = {},
            onSeeAllTransactionsClick = {},
            onExpensesClick = {},
            onTransactionCardClick = {},
            onDeleteTransaction = {},
            onTimeRangeSelected = {},
            onSetBudgetClick = {},
        )
    }
}
