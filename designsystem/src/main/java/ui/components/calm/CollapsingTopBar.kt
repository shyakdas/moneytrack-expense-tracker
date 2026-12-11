// Copyright (c) 2026 shyakdas

@file:OptIn(ExperimentalMaterial3Api::class)
@file:Suppress("MagicNumber")

package ui.components.calm

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll

/**
 * Scroll state for a collapsing [CalmTopBar]. Create it with [rememberCollapsingTopBar],
 * hook the screen up with [Modifier.collapsingTopBar], and pass it to the top bar.
 */
@Stable
class CollapsingTopBarState internal constructor(internal val behavior: TopAppBarScrollBehavior) {
    /** 0 when the large title is fully shown, 1 when the bar has collapsed to one line. */
    val collapsedFraction: Float get() = behavior.state.collapsedFraction

    /** Current offset in px, from 0 (expanded) down to the limit (collapsed). */
    internal val heightOffset: Float get() = behavior.state.heightOffset

    internal fun setCollapseDistance(px: Float) {
        if (behavior.state.heightOffsetLimit != -px) behavior.state.heightOffsetLimit = -px
    }
}

@Composable
fun rememberCollapsingTopBar(): CollapsingTopBarState =
    CollapsingTopBarState(TopAppBarDefaults.exitUntilCollapsedScrollBehavior())

/** Lets the screen's scrolling content drive the collapsing top bar. Put it on the Scaffold. */
fun Modifier.collapsingTopBar(state: CollapsingTopBarState): Modifier =
    nestedScroll(state.behavior.nestedScrollConnection)
