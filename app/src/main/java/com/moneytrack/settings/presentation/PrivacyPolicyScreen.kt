// Copyright (c) 2026 shyakdas

@file:Suppress("LongMethod", "MagicNumber")

package com.moneytrack.settings.presentation

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Block
import androidx.compose.material.icons.outlined.BugReport
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.FileUpload
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.PhoneAndroid
import androidx.compose.material.icons.outlined.SupportAgent
import androidx.compose.material.icons.outlined.Update
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.moneytrack.R
import com.moneytrack.common.AppLinks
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

private data class PolicySection(@StringRes val title: Int, @StringRes val body: Int, val icon: ImageVector)

private val sections = listOf(
    PolicySection(R.string.privacy_local_title, R.string.privacy_local_body, Icons.Outlined.PhoneAndroid),
    PolicySection(R.string.privacy_permissions_title, R.string.privacy_permissions_body, Icons.Outlined.VerifiedUser),
    PolicySection(R.string.privacy_collection_title, R.string.privacy_collection_body, Icons.Outlined.Insights),
    PolicySection(R.string.privacy_crash_title, R.string.privacy_crash_body, Icons.Outlined.BugReport),
    PolicySection(R.string.privacy_smart_title, R.string.privacy_smart_body, Icons.Outlined.AutoAwesome),
    PolicySection(R.string.privacy_export_title, R.string.privacy_export_body, Icons.Outlined.FileUpload),
    PolicySection(R.string.privacy_retention_title, R.string.privacy_retention_body, Icons.Outlined.Delete),
    PolicySection(R.string.privacy_security_title, R.string.privacy_security_body, Icons.Outlined.Lock),
    PolicySection(R.string.privacy_children_title, R.string.privacy_children_body, Icons.Outlined.Block),
    PolicySection(R.string.privacy_changes_title, R.string.privacy_changes_body, Icons.Outlined.Update),
)

/**
 * In-app privacy policy (same approach as Picmorrow): readable offline, one card per
 * topic with a coloured icon, plus links to the online copy and to support.
 */
@Composable
fun PrivacyPolicyScreen(onBackClick: () -> Unit) {
    val uriHandler = LocalUriHandler.current
    val colors = AppTheme.colors
    val topBar = rememberCollapsingTopBar()
    Scaffold(
        modifier = Modifier.collapsingTopBar(topBar),
        containerColor = colors.background,
        topBar = {
            CalmTopBar(
                collapsing = topBar,
                title = stringResource(id = R.string.privacy_title),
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
            Text(
                text = stringResource(id = R.string.privacy_effective_date),
                style = AppTheme.typography.labelLarge,
                color = colors.primary,
                modifier = Modifier.padding(horizontal = 4.dp),
            )
            Text(
                text = stringResource(id = R.string.privacy_intro),
                style = AppTheme.typography.bodyLarge,
                color = colors.onSurface,
                modifier = Modifier.padding(horizontal = 4.dp).enterUp(0),
            )
            sections.forEachIndexed { index, section ->
                CalmCard(
                    modifier = Modifier.fillMaxWidth().enterUp(index + 1),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        val title = stringResource(section.title)
                        IconTile(
                            icon = section.icon,
                            tone = TileTone.Auto,
                            key = title,
                            size = 36.dp,
                            iconSize = 18.dp,
                        )
                        Text(text = title, style = AppTheme.typography.titleMedium, color = colors.onSurface)
                    }
                    Text(
                        text = stringResource(section.body),
                        style = AppTheme.typography.bodyMedium,
                        color = colors.onSurfaceVariant,
                    )
                }
            }
            CalmCard(modifier = Modifier.fillMaxWidth()) {
                CalmListRow(
                    title = stringResource(id = R.string.privacy_view_online),
                    icon = Icons.AutoMirrored.Outlined.OpenInNew,
                    tone = TileTone.Primary,
                    onClick = { uriHandler.openUri(AppLinks.PRIVACY_POLICY) },
                )
                CalmDivider(inset = 68.dp)
                CalmListRow(
                    title = stringResource(id = R.string.privacy_contact),
                    icon = Icons.Outlined.SupportAgent,
                    onClick = { uriHandler.openUri(AppLinks.SUPPORT) },
                )
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
