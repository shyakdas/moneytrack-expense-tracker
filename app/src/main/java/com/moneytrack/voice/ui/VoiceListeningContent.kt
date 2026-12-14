// Copyright (c) 2026 shyakdas

@file:Suppress("MagicNumber")

package com.moneytrack.voice.ui

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.moneytrack.R
import com.moneytrack.voice.parser.VoiceLanguage
import com.moneytrack.voice.speech.VoiceFailure
import com.moneytrack.voice.speech.VoiceListenState
import ui.components.calm.AiBadge
import ui.components.calm.CalmChip
import ui.components.navigation.button.ButtonVariant
import ui.components.navigation.button.LargeButton
import ui.motion.tactileClickable
import ui.theme.AppTheme

private const val PULSE_MIN_SCALE = 0.92f
private const val PULSE_MAX_SCALE = 1.08f
private const val PULSE_MILLIS = 700

/** What the listening sheet shows: the mic, what has been heard so far, the language and the next action. */
@Composable
@Suppress("LongParameterList", "LongMethod")
fun VoiceListeningContent(
    state: VoiceListenState,
    language: VoiceLanguage?,
    canDetectLanguage: Boolean,
    showTileOffer: Boolean,
    onLanguageSelected: (VoiceLanguage?) -> Unit,
    onDoneClick: () -> Unit,
    onRetryClick: () -> Unit,
    onOpenSettingsClick: () -> Unit,
    onAddTileClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(bottom = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        MicBadge(isListening = state is VoiceListenState.Listening)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = titleFor(state),
                style = AppTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = AppTheme.colors.onSurface,
                textAlign = TextAlign.Center,
                modifier = Modifier.semantics { heading() },
            )
            AiBadge(
                label = stringResource(id = R.string.ai_badge),
                contentDescription = stringResource(id = R.string.ai_badge_desc),
            )
        }
        val heardText = when (state) {
            is VoiceListenState.Listening -> state.partialText
            is VoiceListenState.Processing -> state.partialText
            else -> ""
        }
        Text(
            text = heardText.ifBlank { stringResource(id = R.string.voice_hint) },
            style = AppTheme.typography.bodyLarge,
            color = if (heardText.isBlank()) AppTheme.colors.onSurfaceVariant else AppTheme.colors.onSurface,
            textAlign = TextAlign.Center,
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
        )
        if (state is VoiceListenState.Listening) {
            val source = stringResource(id = if (state.isOnDevice) R.string.voice_on_device else R.string.voice_online)
            Text(
                text = state.detectedLanguage?.let { "$source · ${it.nativeName}" } ?: source,
                style = AppTheme.typography.labelMedium,
                color = AppTheme.colors.onSurfaceVariant,
            )
        }
        LanguageChips(
            language = language,
            canDetectLanguage = canDetectLanguage,
            onLanguageSelected = onLanguageSelected,
        )
        ListeningAction(
            state = state,
            onDoneClick = onDoneClick,
            onRetryClick = onRetryClick,
            onOpenSettingsClick = onOpenSettingsClick,
        )
        if (showTileOffer) {
            Text(
                text = stringResource(id = R.string.voice_add_tile),
                style = AppTheme.typography.labelLarge,
                color = AppTheme.colors.primary,
                modifier = Modifier
                    .tactileClickable(onClick = onAddTileClick)
                    .padding(vertical = 4.dp),
            )
        }
    }
}

@Composable
private fun ListeningAction(
    state: VoiceListenState,
    onDoneClick: () -> Unit,
    onRetryClick: () -> Unit,
    onOpenSettingsClick: () -> Unit,
) {
    when {
        state is VoiceListenState.Failed && state.reason == VoiceFailure.NO_PERMISSION -> LargeButton(
            text = stringResource(id = R.string.voice_open_settings),
            onClick = onOpenSettingsClick,
        )
        state is VoiceListenState.Failed && state.reason != VoiceFailure.NEEDS_UNLOCK -> LargeButton(
            text = stringResource(id = R.string.voice_try_again),
            onClick = onRetryClick,
        )
        else -> LargeButton(
            text = stringResource(id = R.string.voice_done),
            onClick = onDoneClick,
            variant = ButtonVariant.SECONDARY,
            enabled = state is VoiceListenState.Listening,
        )
    }
}

@Composable
private fun titleFor(state: VoiceListenState): String = stringResource(
    id = when (state) {
        VoiceListenState.Idle -> R.string.voice_getting_ready_title
        is VoiceListenState.Listening -> R.string.voice_listening_title
        is VoiceListenState.Processing, is VoiceListenState.Heard -> R.string.voice_processing_title
        is VoiceListenState.Failed -> when (state.reason) {
            VoiceFailure.NOT_CAUGHT -> R.string.voice_error_not_caught
            VoiceFailure.NO_PERMISSION -> R.string.voice_error_no_permission
            VoiceFailure.UNAVAILABLE -> R.string.voice_error_unavailable
            VoiceFailure.NEEDS_LANGUAGE_PACK -> R.string.voice_error_language_pack
            VoiceFailure.NEEDS_UNLOCK -> R.string.voice_unlock_for_mic
            VoiceFailure.OTHER -> R.string.voice_error_other
        }
    },
)

@Composable
private fun MicBadge(isListening: Boolean) {
    val transition = rememberInfiniteTransition(label = "MicPulse")
    val pulse by transition.animateFloat(
        initialValue = PULSE_MIN_SCALE,
        targetValue = PULSE_MAX_SCALE,
        animationSpec = infiniteRepeatable(animation = tween(PULSE_MILLIS), repeatMode = RepeatMode.Reverse),
        label = "MicPulseScale",
    )
    Box(
        modifier = Modifier
            .padding(top = 4.dp)
            .size(72.dp)
            .scale(if (isListening) pulse else 1f)
            .background(color = AppTheme.colors.primary, shape = CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.Outlined.Mic,
            contentDescription = null,
            tint = AppTheme.colors.onPrimary,
            modifier = Modifier.size(32.dp),
        )
    }
}

/**
 * One scrolling row of language chips, since 23 languages would fill the sheet as a grid. The chosen language is
 * scrolled into view when the sheet opens.
 */
@Composable
private fun LanguageChips(
    language: VoiceLanguage?,
    canDetectLanguage: Boolean,
    onLanguageSelected: (VoiceLanguage?) -> Unit,
) {
    val listState = rememberLazyListState()
    val autoOffset = if (canDetectLanguage) 1 else 0
    val selectedIndex = language?.let { it.ordinal + autoOffset } ?: 0
    LaunchedEffect(selectedIndex) { listState.scrollToItem(selectedIndex) }
    LazyRow(
        state = listState,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        if (canDetectLanguage) {
            item(key = "auto") {
                CalmChip(
                    label = stringResource(id = R.string.voice_language_auto),
                    selected = language == null,
                    onClick = { onLanguageSelected(null) },
                )
            }
        }
        items(items = VoiceLanguage.entries, key = { it.tag }) { option ->
            CalmChip(
                label = option.nativeName,
                selected = option == language,
                onClick = { onLanguageSelected(option) },
            )
        }
    }
}
