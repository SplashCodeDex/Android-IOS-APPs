package com.dexstudio.apphide.domain

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ValidatePinUseCaseTest {

    private val useCase = ValidatePinUseCase()

    @Test
    fun validPinReturnsTrue() {
        assertTrue(useCase(ValidatePinUseCase.DEFAULT_VAULT_PIN))
    }

    @Test
    fun invalidPinReturnsFalse() {
        assertFalse(useCase("000000"))
        assertFalse(useCase(""))
    }
}
