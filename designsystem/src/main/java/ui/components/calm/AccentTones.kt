// Copyright (c) 2026 shyakdas

@file:Suppress("MagicNumber")

package ui.components.calm

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import ui.theme.AppTheme

/** Friendly accent hues for icon tiles, so lists read at a glance instead of grey-on-grey. */
internal enum class Accent(val light: Color, val dark: Color) {
    Orange(Color(0xFFF76707), Color(0xFFFF922B)),
    Blue(Color(0xFF1C7ED6), Color(0xFF4DABF7)),
    Pink(Color(0xFFD6336C), Color(0xFFF783AC)),
    Violet(Color(0xFF7048E8), Color(0xFF9775FA)),
    Teal(Color(0xFF0C8599), Color(0xFF3BC9DB)),
    Green(Color(0xFF2B8A3E), Color(0xFF69DB7C)),
    Amber(Color(0xFFE67700), Color(0xFFFFC078)),
    Red(Color(0xFFE03131), Color(0xFFFF8787)),
    Indigo(Color(0xFF3B5BDB), Color(0xFF748FFC)),
}

private val keywordAccents = listOf(
    listOf("food", "dining", "restaurant", "grocer", "cafe", "coffee", "snack") to Accent.Orange,
    listOf("transport", "travel", "fuel", "taxi", "cab", "bus", "train", "flight", "car") to Accent.Blue,
    listOf("shop", "cloth", "fashion") to Accent.Pink,
    listOf("entertain", "movie", "game", "fun", "subscription") to Accent.Violet,
    listOf("health", "medic", "pharma", "fitness", "gym") to Accent.Red,
    listOf("bill", "utilit", "rent", "electric", "internet", "phone", "recharge") to Accent.Amber,
    listOf("salary", "income", "invest", "saving", "gift") to Accent.Green,
    listOf("educat", "book", "course", "learn") to Accent.Indigo,
    listOf("home", "house", "family", "personal") to Accent.Teal,
)

/** Picks a stable accent for a label: known categories get a fitting hue, anything else a hashed one. */
internal fun accentFor(key: String): Accent {
    val lower = key.lowercase()
    keywordAccents.firstOrNull { (words, _) -> words.any { lower.contains(it) } }?.let { return it.second }
    val entries = Accent.entries
    return entries[Math.floorMod(lower.hashCode(), entries.size)]
}

/** Background and icon colours for an accent tile in the current theme. */
@Composable
internal fun accentColors(accent: Accent): Pair<Color, Color> {
    val dark = AppTheme.colors.background.luminance() < 0.5f
    val fg = if (dark) accent.dark else accent.light
    return fg.copy(alpha = if (dark) 0.18f else 0.12f) to fg
}

/** The accent color for a category name, the same hue its icon tile uses, for charts and legends. */
@Composable
fun categoryAccentColor(key: String): Color = accentColors(accentFor(key)).second
