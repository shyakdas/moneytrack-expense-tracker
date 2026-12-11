// Copyright (c) 2026 shyakdas

@file:Suppress("LongMethod", "MagicNumber")

package com.moneytrack.settings.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.outlined.PhoneAndroid
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.moneytrack.R
import ui.components.calm.CalmCard
import ui.components.calm.CalmDivider
import ui.components.calm.CalmListRow
import ui.components.calm.CalmTopBar
import ui.components.calm.collapsingTopBar
import ui.components.calm.rememberCollapsingTopBar
import ui.components.calm.HeroIcon
import ui.components.calm.ScreenPadding
import ui.motion.enterUp
import ui.theme.AppTheme
import ui.theme.MoneyTrackTheme

private data class AboutSectionUiModel(
    val title: String,
    val description: String,
    val icon: ImageVector,
)

@Composable
fun AboutRoute(
    onBackClick: () -> Unit,
) {
    val viewModel: AboutViewModel = hiltViewModel()
    val uiState = viewModel.uiState.collectAsStateWithLifecycle().value

    AboutScreen(
        uiState = uiState,
        onBackClick = onBackClick,
    )
}

@Composable
fun AboutScreen(
    uiState: AboutUiState,
    onBackClick: () -> Unit,
) {
    val sections = listOf(
        AboutSectionUiModel(
            title = stringResource(id = R.string.about_version_title),
            description = stringResource(id = R.string.about_version_desc, uiState.versionName),
            icon = Icons.Outlined.Info,
        ),
        AboutSectionUiModel(
            title = stringResource(id = R.string.about_privacy_title),
            description = stringResource(id = R.string.about_privacy_desc),
            icon = Icons.Outlined.Shield,
        ),
        AboutSectionUiModel(
            title = stringResource(id = R.string.about_storage_title),
            description = stringResource(id = R.string.about_storage_desc),
            icon = Icons.Outlined.PhoneAndroid,
        ),
        AboutSectionUiModel(
            title = stringResource(id = R.string.about_reminders_title),
            description = stringResource(id = R.string.about_reminders_desc),
            icon = Icons.Outlined.NotificationsNone,
        ),
    )

    val topBar = rememberCollapsingTopBar()
    Scaffold(
        modifier = Modifier.collapsingTopBar(topBar),
        containerColor = AppTheme.colors.background,
        topBar = {
            CalmTopBar(
                collapsing = topBar,
                title = stringResource(id = R.string.about_title),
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
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Spacer(modifier = Modifier.height(8.dp))
            HeroIcon(icon = Icons.Outlined.AccountBalanceWallet, size = 80.dp, modifier = Modifier.enterUp(0))
            Text(
                text = stringResource(id = R.string.app_name),
                style = AppTheme.typography.headlineSmall,
                color = AppTheme.colors.onSurface,
                modifier = Modifier.enterUp(1),
            )
            Text(
                text = stringResource(id = R.string.about_summary),
                style = AppTheme.typography.bodyMedium,
                color = AppTheme.colors.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .padding(horizontal = 24.dp)
                    .enterUp(2),
            )
            Spacer(modifier = Modifier.height(8.dp))
            CalmCard(modifier = Modifier.fillMaxWidth().enterUp(3)) {
                sections.forEachIndexed { index, section ->
                    CalmListRow(
                        title = section.title,
                        subtitle = section.description,
                        icon = section.icon,
                    )
                    if (index != sections.lastIndex) CalmDivider(inset = 68.dp)
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Suppress("UnusedPrivateMember")
@Preview(showBackground = true, backgroundColor = 0xFFFFFFFF)
@Composable
private fun AboutScreenLightPreview() {
    MoneyTrackTheme(darkTheme = false) {
        AboutScreen(
            uiState = AboutUiState(versionName = "1.0.0-dev"),
            onBackClick = {},
        )
    }
}
