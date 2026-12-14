// Copyright (c) 2026 shyakdas

package com.moneytrack.appupdate.presentation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.moneytrack.R
import com.moneytrack.appupdate.domain.SoftUpdateState
import ui.components.navigation.button.ButtonVariant
import ui.components.navigation.button.SmallButton
import ui.theme.AppTheme
import ui.theme.MoneyTrackTheme

private val BannerShape = RoundedCornerShape(20.dp)

/**
 * A small card that floats above the tab bar and offers a newer version ([SoftUpdateState.Available]) or, once Google
 * Play has downloaded it, a restart to install it ([SoftUpdateState.ReadyToInstall]). It never blocks the app:
 * "Later" hides it until the next launch.
 */
@Composable
fun SoftUpdateBanner(
    state: SoftUpdateState,
    onUpdate: () -> Unit,
    onRestart: () -> Unit,
    onLater: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = state != SoftUpdateState.None,
        modifier = modifier,
        enter = slideInVertically { it },
        exit = slideOutVertically { it }
    ) {
        val readyToInstall = state == SoftUpdateState.ReadyToInstall
        Column(
            modifier = Modifier
                .navigationBarsPadding()
                .padding(start = 16.dp, end = 16.dp, bottom = 96.dp)
                .widthIn(max = 520.dp)
                .fillMaxWidth()
                .shadow(elevation = 8.dp, shape = BannerShape)
                .clip(BannerShape)
                .background(AppTheme.colors.surface)
                .padding(start = 20.dp, end = 12.dp, top = 16.dp, bottom = 12.dp)
                .semantics { liveRegion = LiveRegionMode.Polite }
        ) {
            Text(
                text = stringResource(
                    if (readyToInstall) R.string.app_update_downloaded else R.string.app_update_available
                ),
                style = AppTheme.typography.bodyLarge,
                color = AppTheme.colors.onSurface
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp, alignment = Alignment.End)
            ) {
                SmallButton(
                    text = stringResource(R.string.app_update_later),
                    onClick = onLater,
                    variant = ButtonVariant.GHOST
                )
                SmallButton(
                    text = stringResource(
                        if (readyToInstall) R.string.app_update_restart else R.string.app_update_update
                    ),
                    onClick = if (readyToInstall) onRestart else onUpdate
                )
            }
        }
    }
}

@Suppress("UnusedPrivateMember")
@Preview(name = "Soft update banner")
@Composable
private fun SoftUpdateBannerPreview() {
    MoneyTrackTheme(darkTheme = false) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            SoftUpdateBanner(state = SoftUpdateState.Available, onUpdate = {}, onRestart = {}, onLater = {})
            SoftUpdateBanner(state = SoftUpdateState.ReadyToInstall, onUpdate = {}, onRestart = {}, onLater = {})
        }
    }
}
