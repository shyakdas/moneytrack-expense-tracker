// Copyright (c) 2026 shyakdas

@file:Suppress("MagicNumber")

package com.moneytrack.voice.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.moneytrack.R
import com.moneytrack.expense.domain.model.PaymentMethod
import com.moneytrack.expense.presentation.AmountInputField
import com.moneytrack.expense.presentation.ExpenseEvent
import com.moneytrack.expense.presentation.ExpenseUiState
import com.moneytrack.expense.presentation.ExpenseViewModel
import com.moneytrack.expense.presentation.PaidWithSection
import com.moneytrack.expense.presentation.SmallInfoChip
import com.moneytrack.expense.presentation.showExpenseDatePicker
import com.moneytrack.transaction.presentation.toTransactionIconRes
import java.text.DateFormat
import kotlinx.coroutines.delay
import ui.components.calm.CalmChip
import ui.components.calm.SectionLabel
import ui.components.navigation.button.ButtonVariant
import ui.components.navigation.button.LargeButton
import ui.components.surface.MoneyTrackBottomSheet
import ui.theme.AppTheme

private const val SAVED_SCREEN_MILLIS = 1_200L

private enum class VoiceCaptureStage { LISTENING, CONFIRM, SAVED }

/** Listen, then confirm, then "Saved". Used by the tile, the widget and the shortcut. */
@Composable
fun VoiceCaptureScreen(onFinish: () -> Unit, allowTileOffer: Boolean = false) {
    val viewModel: ExpenseViewModel = hiltViewModel()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var stage by rememberSaveable { mutableStateOf(VoiceCaptureStage.LISTENING) }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            if (event is ExpenseEvent.Saved) {
                stage = VoiceCaptureStage.SAVED
                delay(SAVED_SCREEN_MILLIS)
                onFinish()
            }
        }
    }

    MoneyTrackBottomSheet(onDismissRequest = onFinish) {
        AnimatedContent(
            targetState = stage,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "VoiceCaptureStage",
        ) { current ->
            when (current) {
                VoiceCaptureStage.LISTENING -> VoiceListeningPanel(
                    onTranscript = { transcript ->
                        viewModel.onVoiceTranscript(transcript)
                        stage = VoiceCaptureStage.CONFIRM
                    },
                    allowTileOffer = allowTileOffer,
                )
                VoiceCaptureStage.CONFIRM -> VoiceConfirmContent(
                    uiState = uiState,
                    onAmountChanged = viewModel::onAmountChanged,
                    onCategorySelected = viewModel::onCategorySelected,
                    onPaymentMethodSelected = viewModel::onPaymentMethodSelected,
                    onShowPaymentMethods = viewModel::onShowPaymentMethods,
                    onOccurredAtChanged = viewModel::onOccurredAtChanged,
                    onSaveClick = viewModel::submitExpense,
                    onSayAgainClick = { stage = VoiceCaptureStage.LISTENING },
                )
                VoiceCaptureStage.SAVED -> VoiceSavedContent()
            }
        }
    }
}

/** The fields voice filled in, each one editable in place, with Save. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
@Suppress("LongParameterList", "LongMethod")
internal fun VoiceConfirmContent(
    uiState: ExpenseUiState,
    onAmountChanged: (String) -> Unit,
    onCategorySelected: (Long) -> Unit,
    onPaymentMethodSelected: (PaymentMethod) -> Unit,
    onShowPaymentMethods: () -> Unit,
    onOccurredAtChanged: (Long) -> Unit,
    onSaveClick: () -> Unit,
    onSayAgainClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val dateText = remember(uiState.occurredAtEpochMillis) {
        DateFormat.getDateInstance(DateFormat.MEDIUM).format(uiState.occurredAtEpochMillis)
    }
    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = stringResource(id = R.string.voice_confirm_title),
            style = AppTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = AppTheme.colors.onSurface,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
        AmountInputField(
            amountInput = uiState.amountInput,
            amountText = uiState.amountText,
            onAmountChanged = onAmountChanged,
        )
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            SmallInfoChip(
                icon = Icons.Outlined.CalendarToday,
                text = dateText,
                onClick = { context.showExpenseDatePicker(uiState.occurredAtEpochMillis, onOccurredAtChanged) },
            )
        }
        if (uiState.categories.isNotEmpty()) {
            SectionLabel(text = stringResource(id = R.string.expense_category_placeholder))
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                uiState.categories.forEach { category ->
                    CalmChip(
                        label = category.name,
                        selected = category.id == uiState.selectedCategoryId,
                        onClick = { onCategorySelected(category.id) },
                        leadingIcon = ImageVector.vectorResource(id = category.name.toTransactionIconRes()),
                    )
                }
            }
        }
        PaidWithSection(
            selected = uiState.paymentMethod,
            isRowVisible = uiState.isPaymentMethodRowVisible,
            onSelected = onPaymentMethodSelected,
            onShowRow = onShowPaymentMethods,
        )
        if (uiState.description.isNotBlank()) {
            Text(
                text = stringResource(id = R.string.voice_you_said, uiState.description),
                style = AppTheme.typography.bodyMedium,
                color = AppTheme.colors.onSurfaceVariant,
            )
        }
        LargeButton(
            text = stringResource(id = R.string.expense_continue),
            onClick = onSaveClick,
            enabled = uiState.isSubmitEnabled,
        )
        LargeButton(
            text = stringResource(id = R.string.voice_say_again),
            onClick = onSayAgainClick,
            variant = ButtonVariant.SECONDARY,
        )
    }
}

@Composable
private fun VoiceSavedContent() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .background(color = AppTheme.colors.primary, shape = CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Outlined.Check,
                contentDescription = null,
                tint = AppTheme.colors.onPrimary,
                modifier = Modifier.size(32.dp),
            )
        }
        Text(
            text = stringResource(id = R.string.voice_saved),
            style = AppTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = AppTheme.colors.onSurface,
        )
    }
}
