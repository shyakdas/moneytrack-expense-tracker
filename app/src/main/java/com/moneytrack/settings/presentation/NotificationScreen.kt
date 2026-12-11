// Copyright (c) 2026 shyakdas

@file:Suppress("LongMethod", "MagicNumber")

package com.moneytrack.settings.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.moneytrack.R
import com.moneytrack.reminder.notification.ExpenseReminderScheduler
import ui.components.calm.CalmCard
import ui.components.calm.CalmDivider
import ui.components.calm.CalmListRow
import ui.components.calm.CalmTopBar
import ui.components.calm.collapsingTopBar
import ui.components.calm.rememberCollapsingTopBar
import ui.components.calm.HeroIcon
import ui.components.calm.RadioCheck
import ui.components.calm.ScreenPadding
import ui.motion.enterUp
import ui.theme.AppTheme
import ui.theme.MoneyTrackTheme

private data class NotificationOptionUiModel(
    val notificationsPerDay: Int,
    val title: String,
    val subtitle: String,
)

@Composable
fun NotificationRoute(
    onBackClick: () -> Unit,
) {
    val viewModel: NotificationViewModel = hiltViewModel()
    val context = LocalContext.current
    val uiState = viewModel.uiState.collectAsStateWithLifecycle().value

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                NotificationEvent.Completed -> {
                    ExpenseReminderScheduler.scheduleAll(context)
                    onBackClick()
                }
            }
        }
    }

    NotificationScreen(
        uiState = uiState,
        onBackClick = onBackClick,
        onNotificationCountSelected = viewModel::onNotificationCountSelected,
    )
}

@Composable
fun NotificationScreen(
    uiState: NotificationUiState,
    onBackClick: () -> Unit,
    onNotificationCountSelected: (Int) -> Unit,
) {
    val options = notificationOptions()
    val topBar = rememberCollapsingTopBar()
    Scaffold(
        modifier = Modifier.collapsingTopBar(topBar),
        containerColor = AppTheme.colors.background,
        topBar = {
            CalmTopBar(
                collapsing = topBar,
                title = stringResource(id = R.string.notification_title),
                onBack = onBackClick,
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = ScreenPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Spacer(modifier = Modifier.height(8.dp))
            HeroIcon(icon = Icons.Outlined.NotificationsNone, size = 80.dp, modifier = Modifier.enterUp(0))
            Text(
                text = stringResource(id = R.string.notification_intro),
                style = AppTheme.typography.bodyMedium,
                color = AppTheme.colors.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .padding(horizontal = 24.dp)
                    .enterUp(1),
            )
            Spacer(modifier = Modifier.height(4.dp))
            CalmCard(modifier = Modifier.fillMaxWidth().enterUp(2)) {
                options.forEachIndexed { index, option ->
                    val selected = option.notificationsPerDay == uiState.selectedNotificationsPerDay
                    CalmListRow(
                        title = option.title,
                        subtitle = option.subtitle,
                        onClick = { onNotificationCountSelected(option.notificationsPerDay) },
                        leading = { CountTile(count = option.notificationsPerDay, selected = selected) },
                        trailing = { RadioCheck(selected = selected) },
                    )
                    if (index != options.lastIndex) CalmDivider(inset = 68.dp)
                }
            }
        }
    }
}

@Composable
private fun CountTile(count: Int, selected: Boolean) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .background(
                color = if (selected) AppTheme.colors.primaryContainer else AppTheme.colors.surfaceVariant,
                shape = RoundedCornerShape(12.dp),
            ),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = count.toString(),
            style = AppTheme.typography.titleMedium,
            color = if (selected) AppTheme.colors.primary else AppTheme.colors.onSurface,
        )
    }
}

@Composable
private fun notificationOptions(): List<NotificationOptionUiModel> = listOf(
    NotificationOptionUiModel(
        notificationsPerDay = 1,
        title = stringResource(id = R.string.settings_notification_one),
        subtitle = stringResource(id = R.string.notification_one_desc),
    ),
    NotificationOptionUiModel(
        notificationsPerDay = 3,
        title = stringResource(id = R.string.settings_notification_three),
        subtitle = stringResource(id = R.string.notification_three_desc),
    ),
    NotificationOptionUiModel(
        notificationsPerDay = 5,
        title = stringResource(id = R.string.settings_notification_five),
        subtitle = stringResource(id = R.string.notification_five_desc),
    ),
)

@Suppress("UnusedPrivateMember")
@Preview(showBackground = true, backgroundColor = 0xFFFFFFFF)
@Composable
private fun NotificationScreenLightPreview() {
    MoneyTrackTheme(darkTheme = false) {
        NotificationScreen(
            uiState = NotificationUiState(selectedNotificationsPerDay = 3),
            onBackClick = {},
            onNotificationCountSelected = {},
        )
    }
}
