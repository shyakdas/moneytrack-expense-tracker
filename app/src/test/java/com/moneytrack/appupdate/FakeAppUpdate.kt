// Copyright (c) 2026 shyakdas

package com.moneytrack.appupdate

import com.moneytrack.appupdate.domain.AppUpdateConfig
import com.moneytrack.appupdate.domain.SoftUpdateController
import com.moneytrack.appupdate.domain.SoftUpdateState
import kotlinx.coroutines.flow.MutableStateFlow

class FakeAppUpdateConfig(
    var minVersionCode: Long = 0,
    var storeUrl: String = "",
    private val afterRefresh: (FakeAppUpdateConfig) -> Unit = {}
) : AppUpdateConfig {
    var refreshCount = 0
        private set

    override suspend fun refresh() {
        refreshCount++
        afterRefresh(this)
    }

    override fun minSupportedVersionCode(): Long = minVersionCode

    override fun storeUrl(): String = storeUrl
}

class FakeSoftUpdateController : SoftUpdateController {
    override val state = MutableStateFlow<SoftUpdateState>(SoftUpdateState.None)
    var checks = 0
    var started = 0
    var completed = 0

    override fun check() {
        checks++
    }

    override fun startUpdate() {
        started++
        state.value = SoftUpdateState.None
    }

    override fun completeUpdate() {
        completed++
    }

    override fun dismiss() {
        state.value = SoftUpdateState.None
    }
}
