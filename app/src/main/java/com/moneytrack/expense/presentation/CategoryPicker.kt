// Copyright (c) 2026 shyakdas

@file:Suppress("MagicNumber", "LongMethod", "LongParameterList")

package com.moneytrack.expense.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.moneytrack.R
import com.moneytrack.expense.domain.model.ExpenseCategory
import ui.components.calm.IconTile
import ui.components.calm.SectionLabel
import ui.components.calm.TileTone
import ui.components.surface.MoneyTrackBottomSheet
import ui.motion.HapticKind
import ui.motion.tactileClickable
import ui.theme.AppTheme

/** How many category tiles fit on the form before the rest move into the "All" sheet: two rows of four. */
internal const val QUICK_PICK_COLUMNS = 4
internal const val QUICK_PICK_ROWS = 2
private const val QUICK_PICK_CATEGORY_COUNT = QUICK_PICK_COLUMNS * QUICK_PICK_ROWS - 1
private const val SELECTED_TILE_ALPHA = 0.12f
private val TILE_LABEL_MIN_SIZE = 9.sp
private val TileShape = RoundedCornerShape(16.dp)
private val FieldShape = RoundedCornerShape(14.dp)

/**
 * The categories worth showing on the form itself: the selected one first, then the most used, then the
 * built-in ones in their order, then the rest. However many categories voice has added, the form shows
 * [QUICK_PICK_CATEGORY_COUNT] of them and the "All" tile opens the full, searchable list.
 */
internal fun quickPickCategories(
    categories: List<ExpenseCategory>,
    selectedCategory: ExpenseCategory?,
    recentCategoryNames: List<String>,
    limit: Int = QUICK_PICK_CATEGORY_COUNT,
): List<ExpenseCategory> {
    val byName = categories.associateBy { it.name.trim().lowercase() }
    val ordered = LinkedHashMap<String, ExpenseCategory>()
    fun add(category: ExpenseCategory?) {
        category ?: return
        ordered.putIfAbsent(category.name.trim().lowercase(), category)
    }
    add(selectedCategory)
    recentCategoryNames.forEach { name -> add(byName[name.trim().lowercase()]) }
    categories.filter(ExpenseCategory::isDefault).sortedBy(ExpenseCategory::sortOrder).forEach(::add)
    categories.sortedBy(ExpenseCategory::sortOrder).forEach(::add)
    return ordered.values.take(limit)
}

/**
 * Category choice that stays the same size with 10 categories or 500: two rows of tiles for the ones in use,
 * and an "All" tile that opens a sheet where every category can be searched, and a new one added.
 */
@Composable
fun CategoryPicker(
    categories: List<ExpenseCategory>,
    selectedCategory: ExpenseCategory?,
    selectedCategoryId: Long?,
    recentCategoryNames: List<String>,
    onCategorySelected: (Long) -> Unit,
    onCreateCategory: (String) -> Unit,
    modifier: Modifier = Modifier,
    pendingCategoryName: String? = null,
) {
    var isSheetVisible by rememberSaveable { mutableStateOf(false) }
    val activeCategoryId = selectedCategoryId ?: selectedCategory?.id
    val allCategories = remember(categories, selectedCategory) {
        if (selectedCategory != null && categories.none { it.id == selectedCategory.id }) {
            listOf(selectedCategory) + categories
        } else {
            categories
        }
    }
    val quickPicks = remember(allCategories, selectedCategory, recentCategoryNames) {
        quickPickCategories(allCategories, selectedCategory, recentCategoryNames)
    }

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionLabel(text = stringResource(id = R.string.expense_category_placeholder))
        val tiles = buildList<QuickTile> {
            if (pendingCategoryName != null && activeCategoryId == null) {
                // Voice or the search named a category that is still being saved: show it as chosen right away.
                add(QuickTile.Pending(pendingCategoryName))
            }
            quickPicks.forEach { category -> add(QuickTile.Category(category)) }
        }.take(QUICK_PICK_CATEGORY_COUNT) + QuickTile.All
        tiles.chunked(QUICK_PICK_COLUMNS).forEach { row ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { tile ->
                    val tileModifier = Modifier.weight(1f)
                    when (tile) {
                        is QuickTile.Pending -> CategoryTile(
                            label = tile.name,
                            icon = categoryIcon(tile.name),
                            selected = true,
                            onClick = {},
                            modifier = tileModifier,
                        )
                        is QuickTile.Category -> CategoryTile(
                            label = tile.category.name,
                            icon = categoryIcon(tile.category.name),
                            selected = tile.category.id == activeCategoryId,
                            onClick = { onCategorySelected(tile.category.id) },
                            modifier = tileModifier,
                        )
                        QuickTile.All -> AllCategoriesTile(
                            count = allCategories.size,
                            onClick = { isSheetVisible = true },
                            modifier = tileModifier,
                        )
                    }
                }
                repeat(QUICK_PICK_COLUMNS - row.size) { Spacer(modifier = Modifier.weight(1f)) }
            }
        }
    }

    if (isSheetVisible) {
        CategorySearchSheet(
            categories = allCategories,
            activeCategoryId = activeCategoryId,
            onCategorySelected = { id ->
                onCategorySelected(id)
                isSheetVisible = false
            },
            onCreateCategory = { name ->
                onCreateCategory(name)
                isSheetVisible = false
            },
            onDismiss = { isSheetVisible = false },
        )
    }
}

private sealed interface QuickTile {
    data class Pending(val name: String) : QuickTile

    data class Category(val category: ExpenseCategory) : QuickTile

    data object All : QuickTile
}

@Composable
private fun CategoryTile(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = AppTheme.colors
    Column(
        modifier = modifier
            .tactileClickable(
                haptic = HapticKind.Select,
                pressedScale = 0.94f,
                role = Role.RadioButton,
                shape = TileShape,
                onClick = onClick,
            )
            .semantics { this.selected = selected }
            .background(
                color = if (selected) colors.primary.copy(alpha = SELECTED_TILE_ALPHA) else Color.Transparent,
                shape = TileShape,
            )
            .border(
                width = if (selected) 1.5.dp else 0.dp,
                color = if (selected) colors.primary else Color.Transparent,
                shape = TileShape,
            )
            .padding(vertical = 10.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        IconTile(icon = icon, tone = TileTone.Auto, key = label, size = 44.dp, iconSize = 22.dp)
        val labelStyle = AppTheme.typography.labelMedium.copy(
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) colors.primary else colors.onSurface,
            textAlign = TextAlign.Center,
        )
        // Long names like "Subscription" shrink a little to fit on one line, and only the very long ones get "…".
        BasicText(
            text = label,
            style = labelStyle,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            autoSize = TextAutoSize.StepBased(
                minFontSize = TILE_LABEL_MIN_SIZE,
                maxFontSize = labelStyle.fontSize,
                stepSize = 0.5.sp,
            ),
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun AllCategoriesTile(
    count: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = AppTheme.colors
    val description = stringResource(id = R.string.category_picker_all_content_desc)
    Column(
        modifier = modifier
            .tactileClickable(haptic = HapticKind.Tap, pressedScale = 0.94f, shape = TileShape, onClick = onClick)
            .semantics(mergeDescendants = true) { contentDescription = description }
            .testTag("CategoryPickerAll")
            .padding(vertical = 10.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .border(width = 1.dp, color = colors.outline, shape = RoundedCornerShape(13.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Outlined.GridView,
                contentDescription = null,
                tint = colors.onSurfaceVariant,
                modifier = Modifier.size(20.dp),
            )
        }
        Text(
            text = "${stringResource(id = R.string.category_picker_all)} · $count",
            style = AppTheme.typography.labelMedium,
            color = colors.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

/** Every category, searchable, with a way to add the typed name when nothing matches it exactly. */
@Composable
private fun CategorySearchSheet(
    categories: List<ExpenseCategory>,
    activeCategoryId: Long?,
    onCategorySelected: (Long) -> Unit,
    onCreateCategory: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    var query by rememberSaveable { mutableStateOf("") }
    val trimmedQuery = query.trim()
    val matches = remember(categories, trimmedQuery) { categories.filterByQuery(trimmedQuery) }
    val canCreate = trimmedQuery.isNotEmpty() &&
        categories.none { it.name.trim().equals(trimmedQuery, ignoreCase = true) }

    MoneyTrackBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = stringResource(id = R.string.category_picker_sheet_title),
                style = AppTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = AppTheme.colors.onSurface,
            )
            CategorySearchField(
                query = query,
                onQueryChange = { query = it },
                onDone = {
                    when {
                        matches.size == 1 && !canCreate -> onCategorySelected(matches.first().id)
                        canCreate -> onCreateCategory(trimmedQuery)
                    }
                },
            )
            if (canCreate) {
                CreateCategoryRow(name = trimmedQuery, onClick = { onCreateCategory(trimmedQuery) })
            }
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 84.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp)
                    .testTag("CategoryPickerGrid"),
                contentPadding = PaddingValues(bottom = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(items = matches, key = ExpenseCategory::id) { category ->
                    CategoryTile(
                        label = category.name,
                        icon = categoryIcon(category.name),
                        selected = category.id == activeCategoryId,
                        onClick = { onCategorySelected(category.id) },
                    )
                }
            }
        }
    }
}

internal fun List<ExpenseCategory>.filterByQuery(query: String): List<ExpenseCategory> {
    if (query.isBlank()) return this
    val needle = query.trim().lowercase()
    return filter { it.name.lowercase().contains(needle) }
        .sortedWith(
            compareBy<ExpenseCategory> { !it.name.lowercase().startsWith(needle) }.thenBy { it.name.lowercase() },
        )
}

@Composable
private fun CategorySearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    onDone: () -> Unit,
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
            if (query.isEmpty()) {
                Text(
                    text = stringResource(id = R.string.category_picker_search_hint),
                    style = AppTheme.typography.bodyMedium,
                    color = AppTheme.colors.onSurfaceVariant,
                )
            }
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Words,
                    imeAction = ImeAction.Done,
                ),
                keyboardActions = KeyboardActions(onDone = { onDone() }),
                cursorBrush = SolidColor(AppTheme.colors.primary),
                textStyle = AppTheme.typography.bodyMedium.copy(color = AppTheme.colors.onSurface),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("CategoryPickerSearch"),
            )
        }
    }
}

@Composable
private fun CreateCategoryRow(
    name: String,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .tactileClickable(haptic = HapticKind.Select, shape = FieldShape, onClick = onClick)
            .background(AppTheme.colors.primary.copy(alpha = SELECTED_TILE_ALPHA), FieldShape)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        IconTile(icon = categoryIcon(name), tone = TileTone.Auto, key = name, size = 36.dp, iconSize = 18.dp)
        Text(
            text = stringResource(id = R.string.category_picker_create, name),
            style = AppTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            color = AppTheme.colors.primary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        Icon(
            imageVector = Icons.Rounded.Add,
            contentDescription = null,
            tint = AppTheme.colors.primary,
            modifier = Modifier.size(20.dp),
        )
    }
}
