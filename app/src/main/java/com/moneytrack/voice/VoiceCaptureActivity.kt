// Copyright (c) 2026 shyakdas

package com.moneytrack.voice

import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.moneytrack.settings.domain.model.AppThemeMode
import com.moneytrack.settings.presentation.AppThemeViewModel
import com.moneytrack.voice.ui.VoiceCaptureScreen
import dagger.hilt.android.AndroidEntryPoint
import ui.theme.MoneyTrackTheme

/**
 * A see-through screen that adds one expense by voice, opened from the mic on the app's Home screen, the Quick
 * Settings tile, the home screen widget or the "Voice add" shortcut. It can show over the lock screen and doesn't
 * ask for the app PIN, so it only ever shows what was just said and "Saved", never balances or other expenses.
 */
@AndroidEntryPoint
class VoiceCaptureActivity : ComponentActivity() {

    private val appThemeViewModel: AppThemeViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        showOverLockScreen()
        setContent {
            val appThemeMode = appThemeViewModel.appThemeMode.collectAsStateWithLifecycle().value
            val isSystemDarkTheme = isSystemInDarkTheme()
            MoneyTrackTheme(
                darkTheme = when (appThemeMode) {
                    AppThemeMode.DARK -> true
                    AppThemeMode.LIGHT -> false
                    AppThemeMode.SYSTEM -> isSystemDarkTheme
                },
            ) {
                VoiceCaptureScreen(
                    onFinish = ::finish,
                    allowTileOffer = intent.getBooleanExtra(EXTRA_FROM_APP, false),
                )
            }
        }
    }

    private fun showOverLockScreen() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED)
        }
    }

    companion object {
        private const val EXTRA_FROM_APP = "com.moneytrack.voice.extra.FROM_APP"

        /** [fromApp] is true for the mic inside the app, which may offer to add the Quick Settings tile. */
        fun intent(context: Context, fromApp: Boolean = false): Intent =
            Intent(context, VoiceCaptureActivity::class.java)
                .setAction(Intent.ACTION_VIEW)
                .putExtra(EXTRA_FROM_APP, fromApp)
    }
}
