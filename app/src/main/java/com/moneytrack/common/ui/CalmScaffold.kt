// Copyright (c) 2026 shyakdas

@file:Suppress("LongMethod", "MagicNumber")

package com.moneytrack.common.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.moneytrack.R as AppR
import com.moneytrack.designsystem.R
import com.moneytrack.home.presentation.ROUTE_HOME
import com.moneytrack.home.presentation.ROUTE_PROFILE
import com.moneytrack.home.presentation.ROUTE_TRANSACTION
import ui.components.calm.AddExpenseButton
import ui.components.calm.VoiceAddButton
import ui.components.navigation.bottomNav.BottomNavItem
import ui.components.navigation.bottomNav.PrimaryBottomNavigation
import ui.motion.HapticKind
import ui.motion.rememberHaptics
import ui.theme.AppTheme

/**
 * Scaffold shared by the three top-level tabs: flat background, floating glass 3-tab bar,
 * the round floating "Add expense" button when [onAddExpenseClick] is set, and a round mic
 * button beside it when [onVoiceClick] is set.
 */
@Composable
fun MainTabScaffold(
    selectedRoute: String,
    onTabSelected: (String) -> Unit,
    onAddExpenseClick: (() -> Unit)?,
    onVoiceClick: (() -> Unit)? = null,
    content: @Composable (PaddingValues) -> Unit,
) {
    val items = listOf(
        BottomNavItem(ROUTE_HOME, R.drawable.home, stringResource(AppR.string.nav_home)),
        BottomNavItem(ROUTE_TRANSACTION, R.drawable.transaction, stringResource(AppR.string.nav_activity)),
        BottomNavItem(ROUTE_PROFILE, R.drawable.user, stringResource(AppR.string.nav_profile)),
    )
    Scaffold(
        containerColor = AppTheme.colors.background,
        bottomBar = {
            Box(modifier = Modifier.navigationBarsPadding()) {
                PrimaryBottomNavigation(
                    items = items,
                    selectedRoute = selectedRoute,
                    onItemClick = { item -> if (item.route != selectedRoute) onTabSelected(item.route) },
                )
            }
        },
        floatingActionButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                if (onVoiceClick != null) {
                    VoiceAddButton(
                        onClick = onVoiceClick,
                        label = stringResource(AppR.string.voice_mic_content_desc),
                    )
                }
                if (onAddExpenseClick != null) {
                    AddExpenseButton(
                        onClick = onAddExpenseClick,
                        label = stringResource(AppR.string.add_expense),
                    )
                }
            }
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(AppTheme.colors.background),
        ) {
            content(innerPadding)
        }
    }
}

/** Swipe a row to the left to delete it, with a soft red background and a haptic buzz. */
@Composable
fun SwipeToDeleteRow(
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val haptics = rememberHaptics()
    var deleteHandled by remember { mutableStateOf(false) }
    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { value -> value == SwipeToDismissBoxValue.EndToStart },
    )
    LaunchedEffect(dismissState.currentValue) {
        if (dismissState.currentValue == SwipeToDismissBoxValue.EndToStart && !deleteHandled) {
            deleteHandled = true
            haptics.perform(HapticKind.Reject)
            onDelete()
            dismissState.reset()
            deleteHandled = false
        }
    }
    val deleteLabel = stringResource(AppR.string.delete)
    SwipeToDismissBox(
        state = dismissState,
        // Swiping is hard with TalkBack, so delete is also offered as an accessibility action.
        modifier = modifier.semantics {
            customActions = listOf(
                CustomAccessibilityAction(deleteLabel) {
                    haptics.perform(HapticKind.Reject)
                    onDelete()
                    true
                },
            )
        },
        enableDismissFromStartToEnd = false,
        backgroundContent = {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(AppTheme.colors.errorContainer, RoundedCornerShape(16.dp))
                    .padding(horizontal = 20.dp),
                contentAlignment = Alignment.CenterEnd,
            ) {
                Icon(
                    imageVector = ImageVector.vectorResource(id = R.drawable.trash),
                    contentDescription = stringResource(AppR.string.delete),
                    tint = AppTheme.colors.error,
                )
            }
        },
    ) {
        content()
    }
}
