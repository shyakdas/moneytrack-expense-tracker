// Copyright (c) 2026 shyakdas

@file:Suppress("MagicNumber", "LongMethod")

package com.moneytrack.pinauth.presentation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Fingerprint
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.moneytrack.R
import ui.components.calm.HeroIcon
import ui.components.calm.PinDots
import ui.components.calm.PinPad
import ui.components.navigation.button.LargeButton
import ui.motion.enterUp
import ui.theme.AppTheme
import ui.theme.MoneyTrackTheme

@Composable
fun PinAuthScreen(
    uiState: PinAuthUiState,
    onAction: (PinAuthAction) -> Unit,
) {
    // While the system prompt is open, it sits over this screen, so the "Unlock with biometrics" and
    // "Try again" fallback stays hidden until the prompt is cancelled or fails.
    val isBehindBiometricPrompt = uiState.mode == PinAuthMode.BIOMETRIC && uiState.isBiometricPromptShowing
    if (uiState.isLoading || isBehindBiometricPrompt) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(AppTheme.colors.background),
        )
        return
    }

    when (uiState.mode) {
        PinAuthMode.PIN -> PinAuthPinScreen(uiState = uiState, onAction = onAction)
        PinAuthMode.BIOMETRIC -> PinAuthBiometricScreen(uiState = uiState, onAction = onAction)
    }
}

@Composable
private fun PinAuthPinScreen(
    uiState: PinAuthUiState,
    onAction: (PinAuthAction) -> Unit,
) {
    var errorKey by remember { mutableIntStateOf(0) }
    LaunchedEffect(uiState.showPinError) {
        if (uiState.showPinError) errorKey++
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
        Spacer(modifier = Modifier.height(56.dp))
        HeroIcon(icon = Icons.Outlined.Lock, size = 64.dp, modifier = Modifier.enterUp(0))
        Spacer(modifier = Modifier.height(20.dp))
        Text(
            text = stringResource(R.string.pin_auth_title),
            style = AppTheme.typography.titleLarge,
            color = AppTheme.colors.onBackground,
            textAlign = TextAlign.Center,
            modifier = Modifier.enterUp(1),
        )
        Spacer(modifier = Modifier.height(24.dp))
        PinDots(
            filledCount = uiState.enteredPin.length,
            isError = uiState.showPinError,
            errorKey = errorKey,
        )
        val errorAlpha by animateFloatAsState(
            targetValue = if (uiState.showPinError) 1f else 0f,
            label = "pinErrorAlpha",
        )
        Text(
            text = stringResource(R.string.pin_auth_error),
            style = AppTheme.typography.bodySmall,
            color = AppTheme.colors.error,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .padding(top = 16.dp)
                .graphicsLayer { alpha = errorAlpha },
        )
        Spacer(modifier = Modifier.weight(1f))
        PinPad(
            onDigit = { onAction(PinAuthAction.EnterDigit(it)) },
            onDelete = { onAction(PinAuthAction.DeleteDigit) },
            onSubmit = { onAction(PinAuthAction.SubmitPin) },
            deleteDescription = stringResource(R.string.pin_delete),
            submitDescription = stringResource(R.string.pin_submit),
        )
        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
private fun PinAuthBiometricScreen(
    uiState: PinAuthUiState,
    onAction: (PinAuthAction) -> Unit,
) {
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
        HeroIcon(icon = Icons.Outlined.Fingerprint, size = 96.dp, modifier = Modifier.enterUp(0))
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = stringResource(R.string.pin_auth_biometric_title),
            style = AppTheme.typography.titleLarge,
            color = AppTheme.colors.onBackground,
            textAlign = TextAlign.Center,
            modifier = Modifier.enterUp(1),
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.pin_auth_biometric_subtitle),
            style = AppTheme.typography.bodyMedium,
            color = AppTheme.colors.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.enterUp(2),
        )
        AnimatedVisibility(visible = uiState.showBiometricError, enter = fadeIn(), exit = fadeOut()) {
            Text(
                text = stringResource(R.string.pin_auth_biometric_error),
                style = AppTheme.typography.bodySmall,
                color = AppTheme.colors.error,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 16.dp),
            )
        }
        Spacer(modifier = Modifier.height(32.dp))
        LargeButton(
            text = stringResource(R.string.pin_auth_biometric_retry),
            onClick = { onAction(PinAuthAction.RequestBiometricAuth) },
            modifier = Modifier.enterUp(3),
        )
    }
}

@Suppress("UnusedPrivateMember")
@Preview(showBackground = true, backgroundColor = 0xFFFFFFFF)
@Composable
private fun PinAuthPinPreview() {
    MoneyTrackTheme(darkTheme = false) {
        PinAuthScreen(
            uiState = PinAuthUiState(
                isLoading = false,
                mode = PinAuthMode.PIN,
                enteredPin = "12",
            ),
            onAction = {},
        )
    }
}

@Suppress("UnusedPrivateMember")
@Preview(showBackground = true, backgroundColor = 0xFFFFFFFF)
@Composable
private fun PinAuthBiometricPreview() {
    MoneyTrackTheme(darkTheme = false) {
        PinAuthScreen(
            uiState = PinAuthUiState(
                isLoading = false,
                mode = PinAuthMode.BIOMETRIC,
            ),
            onAction = {},
        )
    }
}
