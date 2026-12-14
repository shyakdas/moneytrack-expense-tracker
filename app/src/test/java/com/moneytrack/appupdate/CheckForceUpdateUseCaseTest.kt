// Copyright (c) 2026 shyakdas

package com.moneytrack.appupdate

import com.moneytrack.appupdate.domain.CheckForceUpdateUseCase
import com.moneytrack.appupdate.domain.InstalledApp
import com.moneytrack.appupdate.domain.RequiredUpdate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CheckForceUpdateUseCaseTest {

    private val installedApp = InstalledApp(versionCode = 5, packageName = "io.github.shyakdas.moneytrack")

    @Test
    fun defaultSettings_neverBlock() {
        val check = CheckForceUpdateUseCase(FakeAppUpdateConfig(), installedApp)

        assertNull(check())
    }

    @Test
    fun buildAtTheMinimum_isStillSupported() {
        val check = CheckForceUpdateUseCase(FakeAppUpdateConfig(minVersionCode = 5), installedApp)

        assertNull(check())
    }

    @Test
    fun olderBuild_mustUpdateFromItsPlayPage() {
        val check = CheckForceUpdateUseCase(FakeAppUpdateConfig(minVersionCode = 6), installedApp)

        assertEquals(
            RequiredUpdate("https://play.google.com/store/apps/details?id=io.github.shyakdas.moneytrack"),
            check()
        )
    }

    @Test
    fun remoteStoreLink_isTrimmedAndUsed() {
        val config = FakeAppUpdateConfig(minVersionCode = 9, storeUrl = "  https://example.com/moneytrack  ")

        assertEquals(RequiredUpdate("https://example.com/moneytrack"), CheckForceUpdateUseCase(config, installedApp)())
    }

    @Test
    fun blankRemoteStoreLink_fallsBackToPlay() {
        val config = FakeAppUpdateConfig(minVersionCode = 9, storeUrl = "   ")

        assertEquals(installedApp.playStoreUrl, CheckForceUpdateUseCase(config, installedApp)()?.storeUrl)
    }
}
