// Copyright (c) 2026 shyakdas

package com.moneytrack

import android.content.Intent
import android.os.Bundle
import android.graphics.Color
import androidx.activity.SystemBarStyle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.fragment.app.FragmentActivity
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dagger.hilt.android.AndroidEntryPoint
import com.moneytrack.announcement.domain.Announcement
import com.moneytrack.announcement.presentation.AnnouncementBanner
import com.moneytrack.announcement.presentation.AnnouncementViewModel
import com.moneytrack.applock.AppLockViewModel
import com.moneytrack.appupdate.data.PlayInAppUpdateController
import com.moneytrack.appupdate.domain.SoftUpdateState
import com.moneytrack.appupdate.presentation.AppUpdateViewModel
import com.moneytrack.appupdate.presentation.ForceUpdateScreen
import com.moneytrack.appupdate.presentation.SoftUpdateBanner
import com.moneytrack.common.ui.applySystemBarStyle
import com.moneytrack.links.WebLinks
import com.moneytrack.navigation.AppNavHost
import com.moneytrack.settings.domain.model.AppThemeMode
import com.moneytrack.settings.presentation.AppThemeViewModel
import com.moneytrack.startup.AppEntryViewModel
import ui.theme.MoneyTrackTheme
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow

@AndroidEntryPoint
class MainActivity : FragmentActivity() {
    private val appEntryViewModel: AppEntryViewModel by viewModels()
    private val appLockViewModel: AppLockViewModel by viewModels()
    private val appThemeViewModel: AppThemeViewModel by viewModels()
    private val appUpdateViewModel: AppUpdateViewModel by viewModels()
    private val announcementViewModel: AnnouncementViewModel by viewModels()

    @Inject
    lateinit var playInAppUpdates: PlayInAppUpdateController

    // Google Play's own "download the update?" prompt reports back here; the banner follows Play's install state.
    private val updatePrompt = registerForActivityResult(ActivityResultContracts.StartIntentSenderForResult()) { }

    // The screen an App Link asked for (see WebLinks); AppNavHost opens it once the app is unlocked.
    private val pendingLinkRoute = MutableStateFlow<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)
        playInAppUpdates.attach(updatePrompt)
        if (savedInstanceState == null) pendingLinkRoute.value = intent.linkRoute()
        splashScreen.setKeepOnScreenCondition {
            appEntryViewModel.uiState.value.isLoading
        }
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(
                lightScrim = Color.TRANSPARENT,
                darkScrim = Color.TRANSPARENT,
            ),
            navigationBarStyle = SystemBarStyle.auto(
                lightScrim = Color.TRANSPARENT,
                darkScrim = Color.TRANSPARENT,
            ),
        )
        setContent {
            val uiState = appEntryViewModel.uiState.collectAsStateWithLifecycle().value
            val appLockUiState = appLockViewModel.uiState.collectAsStateWithLifecycle().value
            val appThemeMode = appThemeViewModel.appThemeMode.collectAsStateWithLifecycle().value
            val requiredUpdate = appUpdateViewModel.requiredUpdate.collectAsStateWithLifecycle().value
            val softUpdate = appUpdateViewModel.softUpdate.collectAsStateWithLifecycle().value
            val pendingLink = pendingLinkRoute.collectAsStateWithLifecycle().value
            val announcement = announcementViewModel.announcement.collectAsStateWithLifecycle().value
            val isSystemDarkTheme = isSystemInDarkTheme()
            val darkTheme = when (appThemeMode) {
                AppThemeMode.DARK -> true
                AppThemeMode.LIGHT -> false
                AppThemeMode.SYSTEM -> isSystemDarkTheme
            }
            LaunchedEffect(darkTheme) { applySystemBarStyle(darkTheme) }
            MoneyTrackTheme(darkTheme = darkTheme) {
                if (requiredUpdate != null) {
                    ForceUpdateScreen(storeUrl = requiredUpdate.storeUrl)
                } else if (!uiState.isLoading) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        key(uiState.startDestination) {
                            AppNavHost(
                                startDestination = uiState.startDestination,
                                forcePinAuth = appLockUiState.forcePinAuth,
                                onForcePinAuthHandled = appLockViewModel::onForcePinAuthHandled,
                                onPinAuthenticated = appLockViewModel::onPinAuthenticated,
                                linkRoute = pendingLink,
                                onLinkHandled = { pendingLinkRoute.value = null },
                            )
                        }
                        BottomBanners(
                            announcement = announcement,
                            softUpdate = softUpdate,
                            modifier = Modifier.align(Alignment.BottomCenter),
                        )
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        intent.linkRoute()?.let { pendingLinkRoute.value = it }
    }

    /** The announcement card, stacked above the "new version" card when both show. */
    @Composable
    private fun BottomBanners(announcement: Announcement?, softUpdate: SoftUpdateState, modifier: Modifier) {
        Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
            AnnouncementBanner(
                announcement = announcement,
                onDismiss = announcementViewModel::onDismiss,
                aboveTabBar = softUpdate == SoftUpdateState.None,
            )
            SoftUpdateBanner(
                state = softUpdate,
                onUpdate = appUpdateViewModel::onUpdate,
                onRestart = appUpdateViewModel::onRestart,
                onLater = appUpdateViewModel::onLater,
            )
        }
    }

    override fun onStart() {
        super.onStart()
        appLockViewModel.onAppForegrounded()
        appUpdateViewModel.onAppForegrounded()
    }

    override fun onDestroy() {
        playInAppUpdates.detach(updatePrompt)
        super.onDestroy()
    }

    private fun Intent.linkRoute(): String? =
        dataString.takeIf { action == Intent.ACTION_VIEW }?.let(WebLinks::routeFor)

    override fun onStop() {
        appLockViewModel.onAppBackgrounded(isChangingConfigurations = isChangingConfigurations)
        super.onStop()
    }
}
