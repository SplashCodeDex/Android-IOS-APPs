package com.dexstudio.apphide.domain

class ValidatePinUseCase(
    private val expectedPin: String = DEFAULT_VAULT_PIN,
) {
    operator fun invoke(pin: String): Boolean = pin == expectedPin

    companion object {
        const val DEFAULT_VAULT_PIN = "123456"
        const val MAX_PIN_LENGTH = 6
    }
}
