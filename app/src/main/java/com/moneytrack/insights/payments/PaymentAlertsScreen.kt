// Copyright (c) 2026 shyakdas

@file:Suppress("LongMethod")

package com.moneytrack.insights.payments

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Sms
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.moneytrack.R
import ui.components.calm.CalmCard
import ui.components.calm.CalmDivider
import ui.components.calm.CalmListRow
import ui.components.calm.CalmSwitch
import ui.components.calm.CalmTopBar
import ui.components.calm.HeroIcon
import ui.components.calm.ScreenPadding
import ui.components.calm.collapsingTopBar
import ui.components.calm.rememberCollapsingTopBar
import ui.components.navigation.button.LargeButton
import ui.motion.enterUp
import ui.theme.AppTheme

@Composable
fun PaymentAlertsRoute(onBackClick: () -> Unit) {
    val viewModel: PaymentAlertsViewModel = hiltViewModel()
    val context = LocalContext.current
    val isEnabled by viewModel.isEnabled.collectAsStateWithLifecycle()
    var isAllowed by remember { mutableStateOf(PaymentAlertsAccess.isAllowed(context)) }
    LifecycleResumeEffect(Unit) {
        isAllowed = PaymentAlertsAccess.isAllowed(context)
        onPauseOrDispose { }
    }
    PaymentAlertsScreen(
        isEnabled = isEnabled,
        isAccessAllowed = isAllowed,
        onBackClick = onBackClick,
        onEnabledChange = { enabled ->
            viewModel.setEnabled(enabled)
            PaymentAlertsAccess.setListenerEnabled(context, enabled)
            if (enabled && !isAllowed) PaymentAlertsAccess.openSettings(context)
        },
        onAllowAccessClick = { PaymentAlertsAccess.openSettings(context) },
    )
}

@Composable
fun PaymentAlertsScreen(
    isEnabled: Boolean,
    isAccessAllowed: Boolean,
    onBackClick: () -> Unit,
    onEnabledChange: (Boolean) -> Unit,
    onAllowAccessClick: () -> Unit,
) {
    val topBar = rememberCollapsingTopBar()
    Scaffold(
        modifier = Modifier.collapsingTopBar(topBar),
        containerColor = AppTheme.colors.background,
        topBar = {
            CalmTopBar(
                collapsing = topBar,
                title = stringResource(id = R.string.settings_payment_alerts),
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
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Spacer(modifier = Modifier.height(4.dp))
            HeroIcon(icon = Icons.Outlined.Sms, modifier = Modifier.enterUp(0))
            Text(
                text = stringResource(id = R.string.payment_alerts_intro),
                style = AppTheme.typography.bodyMedium,
                color = AppTheme.colors.onSurfaceVariant,
                modifier = Modifier.enterUp(1),
            )
            CalmCard(modifier = Modifier.enterUp(2)) {
                CalmListRow(
                    title = stringResource(id = R.string.payment_alerts_switch),
                    icon = Icons.Outlined.Sms,
                    showChevron = false,
                    onClick = { onEnabledChange(!isEnabled) },
                    trailing = { CalmSwitch(checked = isEnabled, onCheckedChange = onEnabledChange) },
                )
                if (isEnabled) {
                    CalmDivider(inset = 68.dp)
                    CalmListRow(
                        title = stringResource(id = R.string.payment_alerts_access),
                        icon = Icons.Outlined.NotificationsActive,
                        value = stringResource(
                            id = if (isAccessAllowed) {
                                R.string.payment_alerts_access_allowed
                            } else {
                                R.string.payment_alerts_access_needed
                            },
                        ),
                        onClick = onAllowAccessClick,
                    )
                }
            }
            if (isEnabled && !isAccessAllowed) {
                LargeButton(
                    text = stringResource(id = R.string.payment_alerts_allow_button),
                    onClick = onAllowAccessClick,
                    modifier = Modifier.fillMaxWidth().enterUp(ALLOW_BUTTON_ORDER),
                )
            }
            CalmCard(modifier = Modifier.enterUp(PRIVACY_CARD_ORDER), contentPadding = PaddingValues(16.dp)) {
                Text(
                    text = stringResource(id = R.string.payment_alerts_privacy_title),
                    style = AppTheme.typography.titleSmall,
                    color = AppTheme.colors.onSurface,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = stringResource(id = R.string.payment_alerts_privacy_body),
                    style = AppTheme.typography.bodySmall,
                    color = AppTheme.colors.onSurfaceVariant,
                )
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

private const val ALLOW_BUTTON_ORDER = 3
private const val PRIVACY_CARD_ORDER = 4
