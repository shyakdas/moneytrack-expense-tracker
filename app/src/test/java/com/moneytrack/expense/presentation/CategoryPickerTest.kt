// Copyright (c) 2026 shyakdas

package com.moneytrack.expense.presentation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Cable
import androidx.compose.material.icons.outlined.Laptop
import androidx.compose.material.icons.outlined.SmokingRooms
import com.moneytrack.expense.domain.model.ExpenseCategory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CategoryPickerTest {

    private val defaultNames = listOf(
        "Food",
        "Transport",
        "Shopping",
        "Bills",
        "Rent",
        "Health",
        "Entertainment",
        "Education",
        "Subscription",
        "Others",
    )

    private val defaults = defaultNames
        .mapIndexed { index, name -> category(id = index + 1L, name = name, sortOrder = index, isDefault = true) }

    private val voiceAdded = (1..500).map { index ->
        category(id = 1_000L + index, name = "Voice $index", sortOrder = 100 + index, isDefault = false)
    }

    @Test
    fun quickPicks_stayAtSevenTiles_evenWithHundredsOfCategories() {
        val picks = quickPickCategories(
            categories = defaults + voiceAdded,
            selectedCategory = null,
            recentCategoryNames = emptyList(),
        )

        assertEquals(7, picks.size)
        assertEquals(defaults.take(7).map { it.name }, picks.map { it.name })
    }

    @Test
    fun quickPicks_putTheSelectedOneFirst_thenTheMostUsed() {
        val charger = voiceAdded[41]
        val picks = quickPickCategories(
            categories = defaults + voiceAdded,
            selectedCategory = charger,
            recentCategoryNames = listOf("voice 7", "Rent", charger.name),
        )

        assertEquals(
            listOf(charger.name, "Voice 7", "Rent", "Food", "Transport", "Shopping", "Bills"),
            picks.map { it.name },
        )
    }

    @Test
    fun quickPicks_skipRecentNamesThatNoLongerExist() {
        val picks = quickPickCategories(defaults, selectedCategory = null, recentCategoryNames = listOf("Deleted"))

        assertEquals("Food", picks.first().name)
    }

    @Test
    fun search_matchesAnywhereInTheName_withPrefixMatchesFirst() {
        val categories = listOf(
            category(1L, "Bike Repair"),
            category(2L, "Repair"),
            category(3L, "Food"),
        )

        assertEquals(listOf("Repair", "Bike Repair"), categories.filterByQuery("rep").map { it.name })
        assertEquals(categories, categories.filterByQuery("  "))
    }

    @Test
    fun voiceCategories_getAnIconThatFitsTheirName() {
        assertEquals(Icons.Outlined.SmokingRooms, keywordIconFor("Cigarette"))
        assertEquals(Icons.Outlined.Build, keywordIconFor("Bike Repair"))
        assertEquals(Icons.Outlined.Laptop, keywordIconFor("Apple Laptop"))
        assertEquals(Icons.Outlined.Cable, keywordIconFor("Charger"))
        assertNull(keywordIconFor("Business"))
        assertNull(keywordIconFor(""))
    }

    private fun category(
        id: Long,
        name: String,
        sortOrder: Int = 0,
        isDefault: Boolean = false,
    ) = ExpenseCategory(id = id, name = name, colorHex = "#7F3DFF", sortOrder = sortOrder, isDefault = isDefault)
}
