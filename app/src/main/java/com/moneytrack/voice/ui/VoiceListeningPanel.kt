// Copyright (c) 2026 shyakdas

package com.moneytrack.voice.ui

import android.Manifest
import android.app.Activity
import android.app.KeyguardManager
import android.app.StatusBarManager
import android.content.ComponentName
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.drawable.Icon
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.moneytrack.R
import com.moneytrack.voice.VoiceExpenseTileService
import com.moneytrack.voice.parser.VoiceLanguage
import com.moneytrack.voice.speech.VoiceFailure
import com.moneytrack.voice.speech.VoiceListenState
import com.moneytrack.voice.speech.VoiceRecognizer
import com.moneytrack.voice.speech.VoiceSettings

/**
 * Listens for one spoken expense and hands back the text. It asks for the microphone the first time, lets the user
 * switch language, and stops the recognizer when it leaves the screen. Audio is never stored.
 */
@Composable
fun VoiceListeningPanel(
    onTranscript: (String) -> Unit,
    modifier: Modifier = Modifier,
    allowTileOffer: Boolean = false,
) {
    val context = LocalContext.current
    val recognizer = remember { VoiceRecognizer(context) }
    val settings = remember { VoiceSettings(context) }
    var language by remember { mutableStateOf(settings.language) }
    var permissionFailure by remember { mutableStateOf<VoiceFailure?>(null) }
    var showTileOffer by remember {
        val canAddTile = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
        mutableStateOf(allowTileOffer && canAddTile && !settings.hasSeenTileOffer)
    }
    val recognizerState by recognizer.state.collectAsStateWithLifecycle()
    val state = permissionFailure?.let { VoiceListenState.Failed(it) } ?: recognizerState

    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) {
            permissionFailure = null
            recognizer.start(language)
        } else {
            permissionFailure = VoiceFailure.NO_PERMISSION
        }
    }

    fun startListening() {
        if (context.hasMicPermission()) {
            permissionFailure = null
            recognizer.start(language)
            return
        }
        val activity = context.findActivity()
        if (activity != null && activity.isLocked() && Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            // The permission dialog can't show over the lock screen, so ask the user to unlock first.
            permissionFailure = VoiceFailure.NEEDS_UNLOCK
            activity.requestUnlock { permissionLauncher.launch(Manifest.permission.RECORD_AUDIO) }
        } else {
            permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    LaunchedEffect(Unit) { startListening() }
    DisposableEffect(recognizer) { onDispose { recognizer.destroy() } }
    LaunchedEffect(recognizerState) {
        val heard = recognizerState as? VoiceListenState.Heard ?: return@LaunchedEffect
        onTranscript(heard.text)
    }

    VoiceListeningContent(
        state = state,
        language = language,
        canDetectLanguage = settings.canDetectLanguage,
        showTileOffer = showTileOffer,
        onLanguageSelected = { selected ->
            settings.language = selected
            language = selected
            recognizer.cancel()
            startListening()
        },
        onDoneClick = recognizer::stop,
        onRetryClick = ::startListening,
        onOpenSettingsClick = { context.openAppSettings() },
        onAddTileClick = {
            settings.hasSeenTileOffer = true
            showTileOffer = false
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) context.requestAddVoiceTile()
        },
        modifier = modifier,
    )
}

private fun Context.hasMicPermission(): Boolean =
    ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

private fun Activity.isLocked(): Boolean =
    getSystemService(KeyguardManager::class.java)?.isKeyguardLocked == true

@RequiresApi(Build.VERSION_CODES.O)
private fun Activity.requestUnlock(onUnlocked: () -> Unit) {
    val keyguard = getSystemService(KeyguardManager::class.java) ?: return
    keyguard.requestDismissKeyguard(
        this,
        object : KeyguardManager.KeyguardDismissCallback() {
            override fun onDismissSucceeded() = onUnlocked()
        },
    )
}

private fun Context.openAppSettings() {
    val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", packageName, null))
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    runCatching { startActivity(intent) }
}

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
private fun Context.requestAddVoiceTile() {
    val statusBar = getSystemService(StatusBarManager::class.java) ?: return
    statusBar.requestAddTileService(
        ComponentName(this, VoiceExpenseTileService::class.java),
        getString(R.string.voice_tile_label),
        Icon.createWithResource(this, R.drawable.ic_voice_mic),
        ContextCompat.getMainExecutor(this),
    ) { }
}
