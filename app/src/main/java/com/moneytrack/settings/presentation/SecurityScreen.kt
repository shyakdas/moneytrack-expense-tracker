// Copyright (c) 2026 shyakdas

@file:Suppress("LongMethod", "MagicNumber")

package com.moneytrack.settings.presentation

import android.content.Context
import android.content.ContextWrapper
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Fingerprint
import androidx.compose.material.icons.outlined.LockOpen
import androidx.compose.material.icons.outlined.Pin
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.moneytrack.R
import com.moneytrack.pinsetup.presentation.SecureIllustration
import kotlin.coroutines.resume
import kotlinx.coroutines.suspendCancellableCoroutine
import ui.components.calm.CalmTopBar
import ui.components.calm.OptionCard
import ui.components.calm.ScreenPadding
import ui.components.calm.TileTone
import ui.components.calm.collapsingTopBar
import ui.components.calm.rememberCollapsingTopBar
import ui.motion.enterUp
import ui.theme.AppTheme
import ui.theme.MoneyTrackTheme

private data class SecurityOptionUiModel(
    val option: SecurityOption,
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val tone: TileTone,
)

@Composable
fun SecurityRoute(
    onBackClick: () -> Unit,
    onPinOptionClick: () -> Unit,
) {
    val viewModel: SecurityViewModel = hiltViewModel()
    val context = LocalContext.current
    val uiState = viewModel.uiState.collectAsStateWithLifecycle().value

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                SecurityEvent.RequestBiometricPrompt -> {
                    val success = enableBiometricLock(context)
                    viewModel.onBiometricSelectionResult(success)
                }
                SecurityEvent.OpenPinSetup -> onPinOptionClick()
                SecurityEvent.Completed -> onBackClick()
            }
        }
    }

    SecurityScreen(
        uiState = uiState,
        onBackClick = onBackClick,
        onOptionSelected = viewModel::onOptionSelected,
    )
}

@Composable
fun SecurityScreen(
    uiState: SecurityUiState,
    onBackClick: () -> Unit,
    onOptionSelected: (SecurityOption) -> Unit,
) {
    val options = listOf(
        SecurityOptionUiModel(
            option = SecurityOption.PIN,
            title = stringResource(id = R.string.settings_security_pin),
            subtitle = stringResource(id = R.string.security_pin_desc),
            icon = Icons.Outlined.Pin,
            tone = TileTone.Auto,
        ),
        SecurityOptionUiModel(
            option = SecurityOption.BIOMETRIC,
            title = stringResource(id = R.string.settings_security_biometric),
            subtitle = stringResource(id = R.string.security_biometric_desc),
            icon = Icons.Outlined.Fingerprint,
            tone = TileTone.Auto,
        ),
        SecurityOptionUiModel(
            option = SecurityOption.NONE,
            title = stringResource(id = R.string.settings_security_none),
            subtitle = stringResource(id = R.string.security_none_desc),
            icon = Icons.Outlined.LockOpen,
            tone = TileTone.Neutral,
        ),
    )

    val topBar = rememberCollapsingTopBar()
    Scaffold(
        modifier = Modifier.collapsingTopBar(topBar),
        containerColor = AppTheme.colors.background,
        topBar = {
            CalmTopBar(
                collapsing = topBar,
                title = stringResource(id = R.string.security_title),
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
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Spacer(modifier = Modifier.height(8.dp))
            SecureIllustration(modifier = Modifier.enterUp(0))
            Text(
                text = stringResource(id = R.string.security_intro),
                style = AppTheme.typography.bodyMedium,
                color = AppTheme.colors.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .padding(horizontal = 24.dp)
                    .enterUp(1),
            )
            Spacer(modifier = Modifier.height(4.dp))
            options.forEachIndexed { index, item ->
                OptionCard(
                    title = item.title,
                    subtitle = item.subtitle,
                    icon = item.icon,
                    tone = item.tone,
                    selected = item.option == uiState.selectedOption,
                    onClick = { onOptionSelected(item.option) },
                    modifier = Modifier.enterUp(index + 2),
                )
            }
        }
    }
}

private suspend fun enableBiometricLock(context: Context): Boolean {
    val activity = context.findFragmentActivity()
    val authenticators =
        BiometricManager.Authenticators.BIOMETRIC_STRONG or
            BiometricManager.Authenticators.DEVICE_CREDENTIAL
    return if (activity != null && canAuthenticate(activity, authenticators)) {
        val promptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle(activity.getString(R.string.settings_security_biometric))
            .setSubtitle(activity.getString(R.string.pin_auth_prompt_subtitle))
            .setAllowedAuthenticators(authenticators)
            .build()
        suspendCancellableCoroutine { continuation ->
            val biometricPrompt = BiometricPrompt(
                activity,
                ContextCompat.getMainExecutor(activity),
                object : BiometricPrompt.AuthenticationCallback() {
                    override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                        if (continuation.isActive) continuation.resume(true)
                    }

                    override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                        if (continuation.isActive) continuation.resume(false)
                    }

                    override fun onAuthenticationFailed() {
                        // Keep prompt open until success/error.
                    }
                },
            )
            biometricPrompt.authenticate(promptInfo)
        }
    } else {
        false
    }
}

private tailrec fun Context.findFragmentActivity(): FragmentActivity? =
    when (this) {
        is FragmentActivity -> this
        is ContextWrapper -> baseContext.findFragmentActivity()
        else -> null
    }

private fun canAuthenticate(
    activity: FragmentActivity,
    authenticators: Int,
): Boolean = BiometricManager.from(activity).canAuthenticate(authenticators) == BiometricManager.BIOMETRIC_SUCCESS

@Suppress("UnusedPrivateMember")
@Preview(showBackground = true, backgroundColor = 0xFFFFFFFF)
@Composable
private fun SecurityScreenLightPreview() {
    MoneyTrackTheme(darkTheme = false) {
        SecurityScreen(
            uiState = SecurityUiState(selectedOption = SecurityOption.BIOMETRIC),
            onBackClick = {},
            onOptionSelected = {},
        )
    }
}

@Suppress("UnusedPrivateMember")
@Preview(showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun SecurityScreenDarkPreview() {
    MoneyTrackTheme(darkTheme = true) {
        SecurityScreen(
            uiState = SecurityUiState(selectedOption = SecurityOption.NONE),
            onBackClick = {},
            onOptionSelected = {},
        )
    }
}
