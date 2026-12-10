package com.dexstudio.apphide.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dexstudio.apphide.domain.ValidatePinUseCase
import com.dexstudio.core.shareddata.CoreRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class VaultLoginViewModel(
    private val validatePinUseCase: ValidatePinUseCase,
    private val coreRepository: CoreRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(VaultLoginState())
    val state: StateFlow<VaultLoginState> = _state.asStateFlow()

    init {
        loadEngineStatus()
    }

    fun onAction(action: VaultLoginAction) {
        when (action) {
            is VaultLoginAction.EnterDigit -> enterDigit(action.digit)
            is VaultLoginAction.Backspace -> removeLastDigit()
            is VaultLoginAction.LockVault -> _state.update {
                it.copy(pin = "", isUnlocked = false, isError = false)
            }
        }
    }

    private fun enterDigit(digit: String) {
        val current = _state.value
        if (current.pin.length >= current.maxPinLength || current.isUnlocked) return

        val updatedPin = current.pin + digit
        _state.update { it.copy(pin = updatedPin, isError = false) }

        if (updatedPin.length == current.maxPinLength) {
            if (validatePinUseCase(updatedPin)) {
                _state.update { it.copy(isUnlocked = true, isError = false) }
            } else {
                _state.update { it.copy(isError = true) }
                viewModelScope.launch {
                    delay(300)
                    _state.update { it.copy(pin = "", isError = false) }
                }
            }
        }
    }

    private fun removeLastDigit() {
        _state.update { current ->
            if (current.pin.isNotEmpty()) {
                current.copy(pin = current.pin.dropLast(1), isError = false)
            } else {
                current
            }
        }
    }

    private fun loadEngineStatus() {
        viewModelScope.launch {
            val config = coreRepository.getAppConfig()
            _state.update { it.copy(engineStatus = config) }
        }
    }
}
