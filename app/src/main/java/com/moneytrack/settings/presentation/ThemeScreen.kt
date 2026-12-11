// Copyright (c) 2026 shyakdas

@file:Suppress("LongMethod", "MagicNumber")

package com.moneytrack.settings.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.moneytrack.R
import com.moneytrack.settings.domain.model.AppThemeMode
import ui.components.calm.CalmCard
import ui.components.calm.CalmDivider
import ui.components.calm.CalmOptionRow
import ui.components.calm.CalmTopBar
import ui.components.calm.collapsingTopBar
import ui.components.calm.rememberCollapsingTopBar
import ui.components.calm.ScreenPadding
import ui.motion.enterUp
import ui.theme.AppTheme
import ui.theme.MoneyTrackTheme

private data class ThemeOptionUiModel(
    val themeMode: AppThemeMode,
    val title: String,
    val subtitle: String,
)

@Composable
fun ThemeRoute(
    onBackClick: () -> Unit,
) {
    val viewModel: ThemeViewModel = hiltViewModel()
    val uiState = viewModel.uiState.collectAsStateWithLifecycle().value

    ThemeScreen(
        uiState = uiState,
        onBackClick = onBackClick,
        onThemeModeSelected = { appThemeMode ->
            viewModel.onThemeModeSelected(appThemeMode)
            onBackClick()
        },
    )
}

@Composable
fun ThemeScreen(
    uiState: ThemeUiState,
    onBackClick: () -> Unit,
    onThemeModeSelected: (AppThemeMode) -> Unit,
) {
    val themeOptions = listOf(
        ThemeOptionUiModel(
            themeMode = AppThemeMode.SYSTEM,
            title = stringResource(id = R.string.settings_theme_system),
            subtitle = stringResource(id = R.string.theme_system_desc),
        ),
        ThemeOptionUiModel(
            themeMode = AppThemeMode.LIGHT,
            title = stringResource(id = R.string.settings_theme_light),
            subtitle = stringResource(id = R.string.theme_light_desc),
        ),
        ThemeOptionUiModel(
            themeMode = AppThemeMode.DARK,
            title = stringResource(id = R.string.settings_theme_dark),
            subtitle = stringResource(id = R.string.theme_dark_desc),
        ),
    )

    val topBar = rememberCollapsingTopBar()
    Scaffold(
        modifier = Modifier.collapsingTopBar(topBar),
        containerColor = AppTheme.colors.background,
        topBar = {
            CalmTopBar(
                collapsing = topBar,
                title = stringResource(id = R.string.theme_title),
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
            CalmCard(modifier = Modifier.enterUp(0)) {
                themeOptions.forEachIndexed { index, option ->
                    CalmOptionRow(
                        title = option.title,
                        subtitle = option.subtitle,
                        selected = option.themeMode == uiState.selectedThemeMode,
                        onClick = { onThemeModeSelected(option.themeMode) },
                    )
                    if (index != themeOptions.lastIndex) CalmDivider(inset = 16.dp)
                }
            }
            Text(
                text = stringResource(id = R.string.theme_footer),
                style = AppTheme.typography.bodySmall,
                color = AppTheme.colors.onSurfaceVariant,
                modifier = Modifier
                    .padding(horizontal = 4.dp)
                    .enterUp(1),
            )
        }
    }
}

@Suppress("UnusedPrivateMember")
@Preview(showBackground = true, backgroundColor = 0xFFFFFFFF)
@Composable
private fun ThemeScreenLightPreview() {
    MoneyTrackTheme(darkTheme = false) {
        ThemeScreen(
            uiState = ThemeUiState(selectedThemeMode = AppThemeMode.DARK),
            onBackClick = {},
            onThemeModeSelected = {},
        )
    }
}
