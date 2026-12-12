// Copyright (c) 2026 shyakdas

package com.moneytrack.applock

import com.moneytrack.common.time.CurrentTimeProvider
import com.moneytrack.security.domain.model.PinSetupStatus
import com.moneytrack.security.domain.repository.SecurityRepository
import com.moneytrack.security.domain.usecase.GetPinSetupStatusUseCase
import com.moneytrack.testutil.MainDispatcherRule
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class AppLockViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private var currentTime = 1_000_000L
    private val clock = mockk<CurrentTimeProvider> { every { now() } answers { currentTime } }

    @Test
    fun backAfterFiveMinutes_withPin_asksForThePinAgain() = runTest {
        val viewModel = createViewModel(PinSetupStatus.PIN_ENABLED)

        viewModel.onAppBackgrounded(isChangingConfigurations = false)
        currentTime += FIVE_MINUTES
        viewModel.onAppForegrounded()
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value.forcePinAuth)
    }

    @Test
    fun backAfterFiveMinutes_withBiometric_locksToo() = runTest {
        val viewModel = createViewModel(PinSetupStatus.BIOMETRIC_ENABLED)

        viewModel.onAppBackgrounded(isChangingConfigurations = false)
        currentTime += FIVE_MINUTES + 1
        viewModel.onAppForegrounded()
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value.forcePinAuth)
    }

    @Test
    fun backWithinFiveMinutes_staysUnlocked() = runTest {
        val viewModel = createViewModel(PinSetupStatus.PIN_ENABLED)

        viewModel.onAppBackgrounded(isChangingConfigurations = false)
        currentTime += FIVE_MINUTES - 1
        viewModel.onAppForegrounded()
        advanceUntilIdle()

        assertFalse(viewModel.uiState.value.forcePinAuth)
    }

    @Test
    fun rotatingTheScreen_neverLocks() = runTest {
        val viewModel = createViewModel(PinSetupStatus.PIN_ENABLED)

        viewModel.onAppBackgrounded(isChangingConfigurations = true)
        currentTime += FIVE_MINUTES * 10
        viewModel.onAppForegrounded()
        advanceUntilIdle()

        assertFalse(viewModel.uiState.value.forcePinAuth)
    }

    @Test
    fun withoutALock_theAppNeverAsks() = runTest {
        listOf(PinSetupStatus.SKIPPED, PinSetupStatus.NOT_STARTED).forEach { status ->
            val viewModel = createViewModel(status)

            viewModel.onAppBackgrounded(isChangingConfigurations = false)
            currentTime += FIVE_MINUTES * 2
            viewModel.onAppForegrounded()
            advanceUntilIdle()

            assertFalse(viewModel.uiState.value.forcePinAuth)
        }
    }

    @Test
    fun unlocking_clearsTheLock_andAForegroundWithoutABackgroundDoesNothing() = runTest {
        val viewModel = createViewModel(PinSetupStatus.PIN_ENABLED)
        viewModel.onAppBackgrounded(isChangingConfigurations = false)
        currentTime += FIVE_MINUTES
        viewModel.onAppForegrounded()
        advanceUntilIdle()

        viewModel.onPinAuthenticated()
        assertFalse(viewModel.uiState.value.forcePinAuth)

        currentTime += FIVE_MINUTES
        viewModel.onAppForegrounded()
        advanceUntilIdle()
        assertFalse(viewModel.uiState.value.forcePinAuth)
    }

    private fun createViewModel(status: PinSetupStatus): AppLockViewModel {
        val statusFlow = MutableStateFlow(status)
        val repository = object : SecurityRepository {
            override fun observePinSetupStatus(): Flow<PinSetupStatus> = statusFlow
            override suspend fun setPinSetupStatus(status: PinSetupStatus) = Unit
            override suspend fun savePinHash(pinHash: String) = Unit
            override suspend fun clearPinHash() = Unit
            override suspend fun getPinHash(): String? = null
        }
        return AppLockViewModel(GetPinSetupStatusUseCase(repository), clock)
    }

    private companion object {
        const val FIVE_MINUTES = 5 * 60 * 1000L
    }
}
