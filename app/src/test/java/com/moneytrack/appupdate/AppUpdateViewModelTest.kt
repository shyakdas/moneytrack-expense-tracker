// Copyright (c) 2026 shyakdas

package com.moneytrack.appupdate

import com.moneytrack.analytics.FakeAnalyticsTracker
import com.moneytrack.appupdate.domain.CheckForceUpdateUseCase
import com.moneytrack.appupdate.domain.InstalledApp
import com.moneytrack.appupdate.domain.SoftUpdateState
import com.moneytrack.appupdate.presentation.AppUpdateViewModel
import com.moneytrack.testutil.MainDispatcherRule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

class AppUpdateViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val installedApp = InstalledApp(versionCode = 10, packageName = "io.github.shyakdas.moneytrack")
    private val softUpdates = FakeSoftUpdateController()

    private val analytics = FakeAnalyticsTracker()

    private fun viewModel(config: FakeAppUpdateConfig) = AppUpdateViewModel(
        checkForceUpdate = CheckForceUpdateUseCase(config, installedApp),
        config = config,
        softUpdates = softUpdates,
        analytics = analytics
    )

    @Test
    fun supportedBuild_refreshesThenLooksForASoftUpdate() {
        val config = FakeAppUpdateConfig()

        val viewModel = viewModel(config)

        assertNull(viewModel.requiredUpdate.value)
        assertEquals(1, config.refreshCount)
        assertEquals(1, softUpdates.checks)
    }

    @Test
    fun lastFetchedMinimum_blocksStraightAway() {
        val viewModel = viewModel(FakeAppUpdateConfig(minVersionCode = 11))

        assertNotNull(viewModel.requiredUpdate.value)
        assertEquals(0, softUpdates.checks)
    }

    @Test
    fun freshMinimum_blocksAfterTheRefresh() {
        val config = FakeAppUpdateConfig(afterRefresh = { it.minVersionCode = 20 })

        val viewModel = viewModel(config)

        assertEquals(installedApp.playStoreUrl, viewModel.requiredUpdate.value?.storeUrl)
    }

    @Test
    fun raisedMinimum_isPickedUpWhenTheAppComesBack() {
        val config = FakeAppUpdateConfig()
        val viewModel = viewModel(config)

        config.minVersionCode = 11
        viewModel.onAppForegrounded()

        assertNotNull(viewModel.requiredUpdate.value)
    }

    @Test
    fun bannerActions_reachThePlayController() {
        val viewModel = viewModel(FakeAppUpdateConfig())
        softUpdates.state.value = SoftUpdateState.Available

        viewModel.onUpdate()
        assertEquals(1, softUpdates.started)

        softUpdates.state.value = SoftUpdateState.ReadyToInstall
        viewModel.onRestart()
        assertEquals(1, softUpdates.completed)

        softUpdates.state.value = SoftUpdateState.Available
        viewModel.onLater()
        assertEquals(SoftUpdateState.None, viewModel.softUpdate.value)
    }

    @Test
    fun blockedBuild_logsForceUpdateShownOnce() {
        val viewModel = viewModel(FakeAppUpdateConfig(minVersionCode = 11))

        viewModel.onAppForegrounded()

        assertEquals(listOf("force_update_shown"), analytics.names())
    }

    @Test
    fun softUpdateBanner_logsShownAndEachChoice() {
        val viewModel = viewModel(FakeAppUpdateConfig())

        softUpdates.state.value = SoftUpdateState.Available
        viewModel.onLater()
        softUpdates.state.value = SoftUpdateState.Available
        viewModel.onUpdate()
        softUpdates.state.value = SoftUpdateState.ReadyToInstall
        viewModel.onRestart()

        assertEquals(
            listOf(
                "soft_update_shown",
                "soft_update_later",
                "soft_update_shown",
                "soft_update_accepted",
                "soft_update_restarted"
            ),
            analytics.names()
        )
    }
}
