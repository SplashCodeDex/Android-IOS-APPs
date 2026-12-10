package com.dexstudio.apphide.presentation.viewmodel

import com.dexstudio.apphide.domain.ValidatePinUseCase

data class VaultLoginState(
    val pin: String = "",
    val maxPinLength: Int = ValidatePinUseCase.MAX_PIN_LENGTH,
    val isUnlocked: Boolean = false,
    val isError: Boolean = false,
    val engineStatus: String = "Loading...",
)
