// Copyright (c) 2026 shyakdas

@file:Suppress("LongMethod", "MagicNumber")

package com.moneytrack.settings.presentation

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.moneytrack.R
import com.moneytrack.settings.domain.model.AppThemeMode
import ui.components.calm.CalmTopBar
import ui.components.calm.RadioCheck
import ui.components.calm.ScreenPadding
import ui.components.calm.collapsingTopBar
import ui.components.calm.rememberCollapsingTopBar
import ui.motion.HapticKind
import ui.motion.enterUp
import ui.motion.tactileClickable
import ui.theme.AppTheme
import ui.theme.MoneyTrackTheme
import ui.theme.MotionTokens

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
            Row(
                modifier = Modifier.fillMaxWidth().enterUp(0),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                themeOptions.forEach { option ->
                    ThemePreviewCard(
                        option = option,
                        selected = option.themeMode == uiState.selectedThemeMode,
                        onClick = { onThemeModeSelected(option.themeMode) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
            val selected = themeOptions.firstOrNull { it.themeMode == uiState.selectedThemeMode }
            if (selected != null) {
                Text(
                    text = selected.subtitle,
                    style = AppTheme.typography.bodyLarge,
                    color = AppTheme.colors.onSurface,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp).enterUp(1),
                )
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

/**
 * A tiny phone drawn in the real light or dark palette, so people see the theme before
 * they pick it. "System" shows both halves split diagonally. The selected card lifts
 * and gets a blue-violet frame.
 */
@Composable
private fun ThemePreviewCard(
    option: ThemeOptionUiModel,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = AppTheme.colors
    val lift by animateFloatAsState(if (selected) 1f else 0f, MotionTokens.pressSpring(), label = "themeLift")
    val shape = RoundedCornerShape(20.dp)
    // The whole card, preview and label together, is one radio button, so TalkBack reads
    // "Dark, selected, radio button" and a tap on the label works too.
    Column(
        modifier = modifier
            .tactileClickable(haptic = HapticKind.Select, role = Role.RadioButton, onClick = onClick)
            .semantics { this.selected = selected },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(0.56f)
                .graphicsLayer {
                    translationY = -6.dp.toPx() * lift
                    scaleX = 1f + 0.03f * lift
                    scaleY = 1f + 0.03f * lift
                }
                .shadow((10 * lift).dp, shape, clip = false, spotColor = colors.primary)
                .border(
                    width = if (selected) 2.5.dp else 1.dp,
                    brush = if (selected) colors.primaryGradient else SolidColor(colors.outline),
                    shape = shape,
                )
                .padding(4.dp)
                .clip(RoundedCornerShape(16.dp)),
        ) {
            when (option.themeMode) {
                AppThemeMode.LIGHT -> MiniPhone(dark = false)
                AppThemeMode.DARK -> MiniPhone(dark = true)
                else -> {
                    MiniPhone(dark = false)
                    Box(modifier = Modifier.fillMaxSize().clip(DiagonalHalf)) { MiniPhone(dark = true) }
                }
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            RadioCheck(selected = selected)
            Text(text = option.title, style = AppTheme.typography.labelLarge, color = colors.onSurface)
        }
    }
}

private val DiagonalHalf = GenericShape { size, _ ->
    moveTo(size.width, 0f)
    lineTo(size.width, size.height)
    lineTo(0f, size.height)
    close()
}

@Composable
private fun MiniPhone(dark: Boolean) {
    MoneyTrackTheme(darkTheme = dark) {
        val c = AppTheme.colors
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(c.background)
                .padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Box(Modifier.fillMaxWidth(0.5f).height(6.dp).background(c.onSurface.copy(alpha = 0.8f), CircleShape))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(c.surface, RoundedCornerShape(8.dp))
                    .padding(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Box(Modifier.fillMaxWidth(0.4f).height(4.dp).background(c.onSurfaceVariant, CircleShape))
                Box(Modifier.fillMaxWidth(0.7f).height(8.dp).background(c.primaryGradient, CircleShape))
                Box(Modifier.fillMaxWidth().height(3.dp).background(c.surfaceVariant, CircleShape))
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(36.dp)
                    .background(c.surface, RoundedCornerShape(8.dp))
                    .padding(6.dp),
                horizontalArrangement = Arrangement.spacedBy(3.dp),
                verticalAlignment = Alignment.Bottom,
            ) {
                listOf(0.4f, 0.7f, 0.5f, 0.9f, 0.6f).forEach { h ->
                    Box(Modifier.weight(1f).fillMaxHeight(h).background(c.primary.copy(alpha = 0.7f), CircleShape))
                }
            }
            repeat(2) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(c.surface, RoundedCornerShape(8.dp))
                        .padding(5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Box(Modifier.size(10.dp).background(c.primaryContainer, RoundedCornerShape(3.dp)))
                    Box(Modifier.weight(1f).height(4.dp).background(c.onSurfaceVariant.copy(alpha = 0.6f), CircleShape))
                }
            }
            Spacer(Modifier.weight(1f))
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(14.dp)
                    .background(c.surface, CircleShape),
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
