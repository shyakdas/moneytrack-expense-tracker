// Copyright (c) 2026 shyakdas

package com.moneytrack.security.domain.usecase

import com.moneytrack.security.domain.model.PinSetupStatus
import com.moneytrack.security.domain.repository.SecurityRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SecurityUseCasesTest {

    private val repository = FakeSecurityRepository()

    @Test
    fun settingAPin_storesItsHashNotThePin_andTurnsTheLockOn() = runTest {
        CompletePinSetupWithPinUseCase(repository)("1234")

        assertEquals(PinSetupStatus.PIN_ENABLED, GetPinSetupStatusUseCase(repository)().first())
        assertNotEquals("1234", repository.pinHash)
        assertEquals(64, repository.pinHash?.length)
    }

    @Test
    fun verifyPin_acceptsOnlyTheSavedPin() = runTest {
        CompletePinSetupWithPinUseCase(repository)("0420")
        val verify = VerifyPinUseCase(repository)

        assertTrue(verify("0420"))
        assertFalse(verify("0421"))
        assertFalse(verify("420"))
        assertFalse(verify(""))
    }

    @Test
    fun verifyPin_withoutASavedPin_neverUnlocks() = runTest {
        assertFalse(VerifyPinUseCase(repository)("0000"))
    }

    @Test
    fun changingThePin_replacesTheOldOne() = runTest {
        CompletePinSetupWithPinUseCase(repository)("1111")
        CompletePinSetupWithPinUseCase(repository)("2222")

        assertFalse(VerifyPinUseCase(repository)("1111"))
        assertTrue(VerifyPinUseCase(repository)("2222"))
    }

    @Test
    fun biometric_skip_andClear_eachRemoveTheSavedPin() = runTest {
        CompletePinSetupWithPinUseCase(repository)("1234")
        CompletePinSetupWithBiometricUseCase(repository)()
        assertEquals(PinSetupStatus.BIOMETRIC_ENABLED, repository.status.value)
        assertNull(repository.pinHash)

        CompletePinSetupWithPinUseCase(repository)("1234")
        SkipPinSetupUseCase(repository)()
        assertEquals(PinSetupStatus.SKIPPED, repository.status.value)
        assertNull(repository.pinHash)

        CompletePinSetupWithPinUseCase(repository)("1234")
        ClearAppLockUseCase(repository)()
        assertEquals(PinSetupStatus.SKIPPED, repository.status.value)
        assertFalse(VerifyPinUseCase(repository)("1234"))
    }

    private class FakeSecurityRepository : SecurityRepository {
        val status = MutableStateFlow(PinSetupStatus.NOT_STARTED)
        var pinHash: String? = null

        override fun observePinSetupStatus(): Flow<PinSetupStatus> = status

        override suspend fun setPinSetupStatus(status: PinSetupStatus) {
            this.status.value = status
        }

        override suspend fun savePinHash(pinHash: String) {
            this.pinHash = pinHash
        }

        override suspend fun clearPinHash() {
            pinHash = null
        }

        override suspend fun getPinHash(): String? = pinHash
    }
}
