// Copyright (c) 2026 shyakdas

@file:Suppress("LongMethod", "MagicNumber")

package com.moneytrack.settings.presentation

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bedtime
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material.icons.outlined.WbTwilight
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.moneytrack.R
import com.moneytrack.reminder.notification.ExpenseReminderScheduler
import com.moneytrack.reminder.notification.ReminderSchedule
import ui.components.calm.CalmCard
import ui.components.calm.CalmTopBar
import ui.components.calm.OptionCard
import ui.components.calm.ScreenPadding
import ui.components.calm.collapsingTopBar
import ui.components.calm.rememberCollapsingTopBar
import ui.motion.enterUp
import ui.theme.AppTheme
import ui.theme.MoneyTrackTheme
import ui.theme.MotionTokens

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
            DayTimeline(
                notificationsPerDay = uiState.selectedNotificationsPerDay,
                modifier = Modifier.fillMaxWidth().enterUp(0),
            )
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
            options.forEachIndexed { index, option ->
                val selected = option.notificationsPerDay == uiState.selectedNotificationsPerDay
                CountOptionCard(
                    option = option,
                    selected = selected,
                    onClick = { onNotificationCountSelected(option.notificationsPerDay) },
                    modifier = Modifier.enterUp(index + 2),
                )
            }
        }
    }
}

/**
 * The reminder day at a glance: a sunrise-to-night track with a bell for each nudge.
 * Bells glide in or fade out when the count changes, so the effect of a choice is visible.
 */
@Composable
private fun DayTimeline(notificationsPerDay: Int, modifier: Modifier = Modifier) {
    val colors = AppTheme.colors
    val active = ReminderSchedule.timesFor(notificationsPerDay).map { it.hour }.toSet()
    val slots = ReminderSchedule.allSupportedTimes().map { it.hour }
    CalmCard(modifier = modifier, contentPadding = PaddingValues(horizontal = 16.dp, vertical = 18.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Outlined.WbSunny,
                contentDescription = null,
                tint = colors.warning,
                modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.weight(1f))
            Text(
                text = pluralStringResource(R.plurals.notification_timeline_title, active.size, active.size),
                style = AppTheme.typography.titleMedium,
                color = colors.onSurface,
            )
            Spacer(Modifier.weight(1f))
            Icon(
                imageVector = Icons.Outlined.DarkMode,
                contentDescription = null,
                tint = colors.primary,
                modifier = Modifier.size(18.dp),
            )
        }
        Spacer(Modifier.height(18.dp))
        BoxWithConstraints(modifier = Modifier.fillMaxWidth().height(64.dp)) {
            val width = maxWidth
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(top = 13.dp)
                    .fillMaxWidth()
                    .height(6.dp)
                    .background(
                        Brush.horizontalGradient(listOf(colors.warning.copy(alpha = 0.6f), colors.primaryGradientEnd)),
                        CircleShape,
                    ),
            )
            slots.forEach { hour ->
                val on = hour in active
                val show by animateFloatAsState(if (on) 1f else 0f, MotionTokens.pressSpring(), label = "bell$hour")
                val fraction = (hour - TIMELINE_START_HOUR) / (TIMELINE_END_HOUR - TIMELINE_START_HOUR).toFloat()
                Column(
                    modifier = Modifier
                        .offset(x = width * fraction - 24.dp)
                        .width(48.dp)
                        .graphicsLayer {
                            alpha = 0.25f + 0.75f * show
                            scaleX = 0.6f + 0.4f * show
                            scaleY = 0.6f + 0.4f * show
                        },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .background(
                                brush = if (on) colors.primaryGradient else SolidColor(colors.surfaceVariant),
                                shape = CircleShape,
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.NotificationsActive,
                            contentDescription = null,
                            tint = if (on) colors.onPrimaryGradient else colors.onSurfaceVariant,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                    Text(
                        text = hourLabel(hour),
                        style = AppTheme.typography.labelSmall,
                        color = colors.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

private fun hourLabel(hour: Int): String {
    val calendar = java.util.Calendar.getInstance().apply { set(java.util.Calendar.HOUR_OF_DAY, hour) }
    return java.text.SimpleDateFormat("h a", java.util.Locale.getDefault()).format(calendar.time)
}

private const val TIMELINE_START_HOUR = 7
private const val TIMELINE_END_HOUR = 23

@Composable
private fun CountOptionCard(
    option: NotificationOptionUiModel,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val icon = when (option.notificationsPerDay) {
        1 -> Icons.Outlined.Bedtime
        5 -> Icons.Outlined.Bolt
        else -> Icons.Outlined.WbTwilight
    }
    OptionCard(
        title = option.title,
        subtitle = option.subtitle,
        icon = icon,
        selected = selected,
        onClick = onClick,
        modifier = modifier,
    )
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
