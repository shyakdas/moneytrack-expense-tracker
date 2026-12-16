// Copyright (c) 2026 shyakdas

package com.moneytrack.announcement.presentation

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.moneytrack.R
import com.moneytrack.analytics.Events
import com.moneytrack.analytics.rememberAnalyticsTracker
import com.moneytrack.announcement.domain.Announcement
import com.moneytrack.announcement.domain.AnnouncementLevel
import com.moneytrack.announcement.domain.AnnouncementLink
import ui.components.navigation.button.ButtonVariant
import ui.components.navigation.button.SmallButton
import ui.theme.AppTheme
import ui.theme.MoneyTrackTheme

private val BannerShape = RoundedCornerShape(20.dp)

/**
 * A card that floats above the tab bar with a message from the team (outages, news), set in Remote Config. A
 * warning uses the error colors. The close button hides that announcement for good.
 *
 * @param aboveTabBar false when the update banner sits below it and already keeps clear of the tab bar.
 */
@Composable
fun AnnouncementBanner(
    announcement: Announcement?,
    onDismiss: (Announcement) -> Unit,
    modifier: Modifier = Modifier,
    aboveTabBar: Boolean = true
) {
    // Keeps the last announcement on screen while the banner slides away.
    var shown by remember { mutableStateOf(announcement) }
    if (announcement != null) shown = announcement
    AnimatedVisibility(
        visible = announcement != null,
        modifier = modifier,
        enter = slideInVertically { it },
        exit = slideOutVertically { it }
    ) {
        shown?.let { current ->
            AnnouncementCard(
                announcement = current,
                onDismiss = onDismiss,
                modifier = if (aboveTabBar) {
                    Modifier.navigationBarsPadding().padding(bottom = 96.dp)
                } else {
                    Modifier.padding(bottom = 8.dp)
                }
            )
        }
    }
}

@Composable
private fun AnnouncementCard(
    announcement: Announcement,
    onDismiss: (Announcement) -> Unit,
    modifier: Modifier = Modifier
) {
    val uriHandler = LocalUriHandler.current
    val analytics = rememberAnalyticsTracker()
    val warning = announcement.level == AnnouncementLevel.WARNING
    val container = if (warning) AppTheme.colors.errorContainer else AppTheme.colors.surface
    val content = if (warning) AppTheme.colors.error else AppTheme.colors.onSurface
    Column(
        modifier = modifier
            .padding(horizontal = 16.dp)
            .widthIn(max = 520.dp)
            .fillMaxWidth()
            .shadow(elevation = 8.dp, shape = BannerShape)
            .clip(BannerShape)
            .background(AppTheme.colors.surface)
            .background(container)
            .padding(start = 20.dp, end = 4.dp, top = 8.dp, bottom = 8.dp)
            .semantics { liveRegion = LiveRegionMode.Polite }
    ) {
        Row(verticalAlignment = Alignment.Top) {
            Text(
                text = announcement.message,
                style = AppTheme.typography.bodyLarge,
                color = content,
                modifier = Modifier
                    .weight(1f)
                    .padding(vertical = 8.dp)
            )
            IconButton(onClick = { onDismiss(announcement) }) {
                Icon(
                    imageVector = Icons.Outlined.Close,
                    contentDescription = stringResource(R.string.announcement_close),
                    tint = content
                )
            }
        }
        announcement.link?.let { link ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = 8.dp, bottom = 4.dp),
                horizontalArrangement = Arrangement.End
            ) {
                SmallButton(
                    text = link.label ?: stringResource(R.string.announcement_learn_more),
                    // No browser to open it is not worth a crash; the message itself still shows.
                    onClick = {
                        analytics.logEvent(Events.announcementLinkOpened(announcement.id))
                        runCatching { uriHandler.openUri(link.url) }
                    },
                    variant = ButtonVariant.GHOST
                )
            }
        }
    }
}

@Suppress("UnusedPrivateMember")
@Preview(name = "Announcement banner")
@Composable
private fun AnnouncementBannerPreview() {
    MoneyTrackTheme(darkTheme = false) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            AnnouncementBanner(
                announcement = Announcement(
                    id = "statements",
                    message = "Monthly PDF statements are here. Find them in Profile.",
                    link = AnnouncementLink(url = "https://shyakdas.github.io/moneytrack/", label = null)
                ),
                onDismiss = {},
                aboveTabBar = false
            )
            AnnouncementBanner(
                announcement = Announcement(
                    id = "outage",
                    message = "Voice entry is slow right now. We're fixing it.",
                    level = AnnouncementLevel.WARNING
                ),
                onDismiss = {},
                aboveTabBar = false
            )
        }
    }
}
