package com.dexstudio.apphide.presentation.viewmodel

sealed interface VaultLoginAction {
    data class EnterDigit(val digit: String) : VaultLoginAction
    data object Backspace : VaultLoginAction
    data object LockVault : VaultLoginAction
}
