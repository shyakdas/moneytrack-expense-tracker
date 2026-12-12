// Copyright (c) 2026 shyakdas

package com.moneytrack.pinauth.presentation

data class PinAuthUiState(
    val isLoading: Boolean = true,
    val mode: PinAuthMode = PinAuthMode.PIN,
    val enteredPin: String = "",
    val showPinError: Boolean = false,
    val showBiometricError: Boolean = false,
    /** True while the system fingerprint or face prompt is open, so the screen behind it stays empty. */
    val isBiometricPromptShowing: Boolean = false,
)
