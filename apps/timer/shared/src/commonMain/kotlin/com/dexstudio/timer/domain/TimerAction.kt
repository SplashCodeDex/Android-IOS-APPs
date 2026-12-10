package com.dexstudio.timer.domain

sealed interface TimerAction {
    data class SelectPreset(val presetId: String) : TimerAction
    data class DeletePreset(val presetId: String) : TimerAction
    data object RestoreDefaultPresets : TimerAction

    data object ToggleStartPause : TimerAction
    data object Reset : TimerAction
    data object AddMinute : TimerAction

    data object OpenCustomDurationSheet : TimerAction
    data object DismissCustomDurationSheet : TimerAction
    data class CustomDigitPressed(val digit: String) : TimerAction
    data object CustomBackspacePressed : TimerAction
    data object CustomClearPressed : TimerAction
    data class CustomLabelChanged(val label: String) : TimerAction
    data object ConfirmCustomDuration : TimerAction

    data object OpenSettings : TimerAction
    data object DismissSettings : TimerAction
    data class ToggleHaptics(val enabled: Boolean) : TimerAction
    data class ToggleSound(val enabled: Boolean) : TimerAction
    data class ToggleNotifications(val enabled: Boolean) : TimerAction
    data object ShareSummary : TimerAction
}
