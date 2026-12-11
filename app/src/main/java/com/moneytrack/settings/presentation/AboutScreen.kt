// Copyright (c) 2026 shyakdas

@file:Suppress("LongMethod", "MagicNumber")

package com.moneytrack.settings.presentation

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Block
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.NoAccounts
import androidx.compose.material.icons.outlined.PhoneAndroid
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.SupportAgent
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.moneytrack.R
import com.moneytrack.common.AppLinks
import com.moneytrack.common.ui.AppIconMark
import com.moneytrack.common.ui.rememberFloat
import ui.components.calm.CalmCard
import ui.components.calm.CalmDivider
import ui.components.calm.CalmListRow
import ui.components.calm.CalmTopBar
import ui.components.calm.IconTile
import ui.components.calm.ScreenPadding
import ui.components.calm.TileTone
import ui.components.calm.collapsingTopBar
import ui.components.calm.rememberCollapsingTopBar
import ui.motion.enterUp
import ui.theme.AppTheme
import ui.theme.MoneyTrackTheme

@Composable
fun AboutRoute(
    onBackClick: () -> Unit,
    onPrivacyPolicyClick: () -> Unit = {},
) {
    val viewModel: AboutViewModel = hiltViewModel()
    val uiState = viewModel.uiState.collectAsStateWithLifecycle().value

    AboutScreen(
        uiState = uiState,
        onBackClick = onBackClick,
        onPrivacyPolicyClick = onPrivacyPolicyClick,
    )
}

/**
 * About: the real app icon floating over a soft glow, a version pill, three colourful
 * promises (on device, no account, no ads), then links to the privacy policy, the source
 * code and support.
 */
@Composable
fun AboutScreen(
    uiState: AboutUiState,
    onBackClick: () -> Unit,
    onPrivacyPolicyClick: () -> Unit = {},
) {
    val uriHandler = LocalUriHandler.current
    val colors = AppTheme.colors
    val drift = rememberFloat(periodMs = 2800, distance = 5f)
    val topBar = rememberCollapsingTopBar()
    Scaffold(
        modifier = Modifier.collapsingTopBar(topBar),
        containerColor = colors.background,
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
        ) {
            Spacer(modifier = Modifier.height(8.dp))
            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(140.dp).enterUp(0)) {
                Box(
                    modifier = Modifier
                        .size(120.dp)
                        .background(
                            Brush.radialGradient(
                                listOf(colors.primaryGradientEnd.copy(alpha = 0.35f), Color.Transparent),
                            ),
                            CircleShape,
                        ),
                )
                AppIconMark(
                    size = 88.dp,
                    modifier = Modifier
                        .graphicsLayer { translationY = drift.dp.toPx() }
                        .shadow(16.dp, RoundedCornerShape(24.dp), spotColor = colors.primary),
                )
            }
            Text(
                text = stringResource(id = R.string.app_name),
                style = AppTheme.typography.headlineSmall,
                color = colors.onSurface,
                modifier = Modifier.enterUp(1),
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = stringResource(id = R.string.about_version_pill, uiState.versionName),
                style = AppTheme.typography.labelMedium,
                color = colors.primary,
                modifier = Modifier
                    .enterUp(1)
                    .background(colors.primaryContainer, CircleShape)
                    .padding(horizontal = 10.dp, vertical = 4.dp),
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = stringResource(id = R.string.about_summary),
                style = AppTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .padding(horizontal = 24.dp)
                    .enterUp(2),
            )
            Spacer(modifier = Modifier.height(24.dp))
            Row(
                modifier = Modifier.fillMaxWidth().enterUp(3),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                val tile = Modifier.weight(1f)
                PromiseTile(Icons.Outlined.PhoneAndroid, stringResource(R.string.about_promise_device), tile)
                PromiseTile(Icons.Outlined.NoAccounts, stringResource(R.string.about_promise_account), tile)
                PromiseTile(Icons.Outlined.Block, stringResource(R.string.about_promise_ads), tile)
            }
            Spacer(modifier = Modifier.height(16.dp))
            CalmCard(modifier = Modifier.fillMaxWidth().enterUp(4)) {
                CalmListRow(
                    title = stringResource(id = R.string.about_privacy_policy),
                    subtitle = stringResource(id = R.string.about_privacy_desc),
                    icon = Icons.Outlined.Shield,
                    onClick = onPrivacyPolicyClick,
                )
                CalmDivider(inset = 68.dp)
                CalmListRow(
                    title = stringResource(id = R.string.about_source_code),
                    subtitle = stringResource(id = R.string.about_source_code_desc),
                    icon = Icons.Outlined.Code,
                    onClick = { uriHandler.openUri(AppLinks.SOURCE_CODE) },
                )
                CalmDivider(inset = 68.dp)
                CalmListRow(
                    title = stringResource(id = R.string.about_support),
                    subtitle = stringResource(id = R.string.about_support_desc),
                    icon = Icons.Outlined.SupportAgent,
                    onClick = { uriHandler.openUri(AppLinks.SUPPORT) },
                )
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun PromiseTile(icon: ImageVector, label: String, modifier: Modifier = Modifier) {
    CalmCard(modifier = modifier, contentPadding = PaddingValues(vertical = 14.dp, horizontal = 8.dp)) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            IconTile(icon = icon, tone = TileTone.Auto, key = label, size = 36.dp, iconSize = 18.dp)
            Text(
                text = label,
                style = AppTheme.typography.labelMedium,
                color = AppTheme.colors.onSurface,
                textAlign = TextAlign.Center,
            )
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
