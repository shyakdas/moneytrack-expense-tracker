// Copyright (c) 2026 shyakdas

@file:Suppress("MagicNumber", "LongMethod")

package com.moneytrack.pinsetup.presentation

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.airbnb.lottie.compose.LottieConstants
import com.moneytrack.R
import com.moneytrack.common.ui.LottieAnimationView
import ui.components.calm.PinDots
import ui.components.calm.PinPad
import ui.components.navigation.button.ButtonVariant
import ui.components.navigation.button.LargeButton
import ui.motion.HapticKind
import ui.motion.enterUp
import ui.motion.rememberHaptics
import ui.theme.AppTheme
import ui.theme.Dimens
import ui.theme.MoneyTrackTheme

private const val MAX_CONFIRM_ATTEMPTS = 3

@Composable
fun PinSetupScreen(
    uiState: PinSetupUiState,
    onAction: (PinSetupAction) -> Unit,
) {
    when (uiState.stage) {
        PinSetupStage.INTRO -> PinSetupIntroScreen(onAction = onAction)
        PinSetupStage.CREATE_PIN,
        PinSetupStage.CONFIRM_PIN,
        -> PinEntryScreen(
            uiState = uiState,
            onAction = onAction,
        )
        PinSetupStage.SUCCESS -> PinSetupSuccessScreen()
    }
}

@Composable
private fun CenteredPage(content: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppTheme.colors.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        content()
    }
}

@Composable
private fun PinSetupSuccessScreen() {
    val haptics = rememberHaptics()
    LaunchedEffect(Unit) { haptics.perform(HapticKind.Confirm) }
    CenteredPage {
        LottieAnimationView(
            rawRes = R.raw.lottie_success_check,
            modifier = Modifier.size(Dimens.lottieHeroSize),
            iterations = 1,
        )
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = stringResource(R.string.pin_setup_success_title),
            style = AppTheme.typography.headlineSmall,
            color = AppTheme.colors.onBackground,
            textAlign = TextAlign.Center,
            modifier = Modifier.enterUp(1),
        )
    }
}

@Composable
private fun PinSetupIntroScreen(
    onAction: (PinSetupAction) -> Unit,
) {
    CenteredPage {
        LottieAnimationView(
            rawRes = R.raw.lottie_secure_shield,
            modifier = Modifier.size(Dimens.lottieHeroSize),
            iterations = LottieConstants.IterateForever,
        )
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = stringResource(R.string.pin_intro_title),
            style = AppTheme.typography.headlineSmall,
            color = AppTheme.colors.onBackground,
            textAlign = TextAlign.Center,
            modifier = Modifier.enterUp(0),
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.pin_intro_subtitle),
            style = AppTheme.typography.bodyMedium,
            color = AppTheme.colors.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.enterUp(1),
        )
        Spacer(modifier = Modifier.height(32.dp))
        LargeButton(
            text = stringResource(R.string.pin_intro_set_pin),
            onClick = { onAction(PinSetupAction.SelectPin) },
            modifier = Modifier.enterUp(2),
        )
        Spacer(modifier = Modifier.height(12.dp))
        LargeButton(
            text = stringResource(R.string.pin_intro_use_biometric),
            onClick = { onAction(PinSetupAction.SelectBiometric) },
            variant = ButtonVariant.SECONDARY,
            modifier = Modifier.enterUp(3),
        )
        Spacer(modifier = Modifier.height(4.dp))
        LargeButton(
            text = stringResource(R.string.pin_intro_skip),
            onClick = { onAction(PinSetupAction.Skip) },
            variant = ButtonVariant.GHOST,
            modifier = Modifier.enterUp(4),
        )
    }
}

@Composable
private fun PinEntryScreen(
    uiState: PinSetupUiState,
    onAction: (PinSetupAction) -> Unit,
) {
    var errorKey by remember { mutableIntStateOf(0) }
    LaunchedEffect(uiState.failedAttempts, uiState.showPinMismatch) {
        if (uiState.showPinMismatch) errorKey++
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppTheme.colors.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(modifier = Modifier.height(72.dp))
        AnimatedContent(
            targetState = uiState.stage,
            transitionSpec = {
                (slideInHorizontally { it / 3 } + fadeIn()) togetherWith
                    (slideOutHorizontally { -it / 3 } + fadeOut())
            },
            label = "pinStageTitle",
        ) { stage ->
            Text(
                text = if (stage == PinSetupStage.CREATE_PIN) {
                    stringResource(R.string.pin_create_title)
                } else {
                    stringResource(R.string.pin_confirm_title)
                },
                style = AppTheme.typography.titleLarge,
                color = AppTheme.colors.onBackground,
                textAlign = TextAlign.Center,
            )
        }
        Spacer(modifier = Modifier.height(24.dp))
        PinDots(
            filledCount = uiState.enteredPin.length,
            isError = uiState.showPinMismatch,
            errorKey = errorKey,
        )
        Box(
            modifier = Modifier
                .heightIn(min = 40.dp)
                .padding(top = 12.dp),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                AnimatedVisibility(visible = uiState.showPinMismatch, enter = fadeIn(), exit = fadeOut()) {
                    Text(
                        text = if (uiState.isLockedOut) {
                            stringResource(R.string.pin_locked_out_error)
                        } else {
                            pluralStringResource(
                                id = R.plurals.pin_mismatch_error_with_attempts,
                                count = MAX_CONFIRM_ATTEMPTS - uiState.failedAttempts,
                                MAX_CONFIRM_ATTEMPTS - uiState.failedAttempts,
                            )
                        },
                        style = AppTheme.typography.bodySmall,
                        color = AppTheme.colors.error,
                        textAlign = TextAlign.Center,
                    )
                }
                if (uiState.isLockedOut) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = stringResource(R.string.pin_recovery_helper),
                        style = AppTheme.typography.bodySmall,
                        color = AppTheme.colors.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    LargeButton(
                        text = stringResource(R.string.pin_forgot_pin),
                        onClick = { onAction(PinSetupAction.ForgotPin) },
                        variant = ButtonVariant.SECONDARY,
                    )
                }
                if (uiState.showRecoveryError) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = stringResource(R.string.pin_recovery_error),
                        style = AppTheme.typography.bodySmall,
                        color = AppTheme.colors.error,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
        Spacer(modifier = Modifier.weight(1f))
        PinPad(
            onDigit = { onAction(PinSetupAction.EnterDigit(it)) },
            onDelete = { onAction(PinSetupAction.DeleteDigit) },
            onSubmit = { onAction(PinSetupAction.SubmitPin) },
            deleteDescription = stringResource(R.string.pin_delete),
            submitDescription = stringResource(R.string.pin_submit),
            enabled = !uiState.isLockedOut,
        )
        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Suppress("UnusedPrivateMember")
@Preview(showBackground = true, backgroundColor = 0xFFFFFFFF)
@Composable
private fun PinSetupIntroPreview() {
    MoneyTrackTheme(darkTheme = false) {
        PinSetupScreen(
            uiState = PinSetupUiState(
                stage = PinSetupStage.INTRO,
                enteredPin = "",
                firstPin = "",
                showPinMismatch = false,
            ),
            onAction = {},
        )
    }
}

@Suppress("UnusedPrivateMember")
@Preview(showBackground = true, backgroundColor = 0xFFFFFFFF)
@Composable
private fun PinSetupCreatePinPreview() {
    MoneyTrackTheme(darkTheme = false) {
        PinSetupScreen(
            uiState = PinSetupUiState(
                stage = PinSetupStage.CREATE_PIN,
                enteredPin = "12",
                firstPin = "",
                showPinMismatch = false,
            ),
            onAction = {},
        )
    }
}

@Suppress("UnusedPrivateMember")
@Preview(showBackground = true, backgroundColor = 0xFFFFFFFF)
@Composable
private fun PinSetupConfirmPinPreview() {
    MoneyTrackTheme(darkTheme = false) {
        PinSetupScreen(
            uiState = PinSetupUiState(
                stage = PinSetupStage.CONFIRM_PIN,
                enteredPin = "123",
                firstPin = "1234",
                showPinMismatch = false,
            ),
            onAction = {},
        )
    }
}

@Suppress("UnusedPrivateMember")
@Preview(showBackground = true, backgroundColor = 0xFFFFFFFF)
@Composable
private fun PinSetupSuccessPreview() {
    MoneyTrackTheme(darkTheme = false) {
        PinSetupScreen(
            uiState = PinSetupUiState(
                stage = PinSetupStage.SUCCESS,
                enteredPin = "",
                firstPin = "",
                showPinMismatch = false,
            ),
            onAction = {},
        )
    }
}
