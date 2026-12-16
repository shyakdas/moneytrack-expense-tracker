// Copyright (c) 2026 shyakdas

package com.moneytrack.appupdate.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.SystemUpdate
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.moneytrack.R
import com.moneytrack.analytics.Events
import com.moneytrack.analytics.rememberAnalyticsTracker
import ui.components.calm.HeroIcon
import ui.components.navigation.button.LargeButton
import ui.theme.AppTheme
import ui.theme.MoneyTrackTheme

/**
 * Blocks the app while this build is no longer supported (see CheckForceUpdateUseCase). The only way past it is
 * updating; back leaves the app.
 */
@Composable
fun ForceUpdateScreen(storeUrl: String, modifier: Modifier = Modifier) {
    val uriHandler = LocalUriHandler.current
    val analytics = rememberAnalyticsTracker()
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(AppTheme.colors.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Column(
            modifier = Modifier.widthIn(max = 420.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            HeroIcon(icon = Icons.Outlined.SystemUpdate, size = 88.dp)
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = stringResource(R.string.app_update_required_title),
                style = AppTheme.typography.titleLarge,
                color = AppTheme.colors.onBackground,
                textAlign = TextAlign.Center,
                modifier = Modifier.semantics { heading() }
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = stringResource(R.string.app_update_required_body),
                style = AppTheme.typography.bodyLarge,
                color = AppTheme.colors.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(32.dp))
            LargeButton(
                text = stringResource(R.string.app_update_required_button),
                onClick = {
                    analytics.logEvent(Events.forceUpdateTapped)
                    runCatching { uriHandler.openUri(storeUrl) }
                },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Suppress("UnusedPrivateMember")
@Preview(name = "Force update")
@Composable
private fun ForceUpdateScreenPreview() {
    MoneyTrackTheme(darkTheme = false) {
        ForceUpdateScreen(storeUrl = "https://play.google.com/store/apps/details?id=io.github.shyakdas.moneytrack")
    }
}
