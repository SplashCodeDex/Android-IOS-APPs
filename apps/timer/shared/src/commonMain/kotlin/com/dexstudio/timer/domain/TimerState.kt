package com.dexstudio.timer.domain

import com.dexstudio.core.sharedui.designsystem.component.DeXDurationDigits

data class TimerState(
    val title: String = "Focus Timer",
    val presets: List<TimerPreset> = DefaultTimerPresets.all,
    val selectedPresetId: String? = DefaultTimerPresets.DEFAULT_SELECTED_ID,
    val activeLabel: String = "Focus",
    val totalSeconds: Long = 25 * 60L,
    val remainingSeconds: Long = 25 * 60L,
    val status: TimerStatus = TimerStatus.Idle,
    val completedSessions: Int = 0,
    val hapticsEnabled: Boolean = true,
    val soundEnabled: Boolean = true,
    val notificationsEnabled: Boolean = true,
    val showCustomDurationSheet: Boolean = false,
    val showSettingsSheet: Boolean = false,
    val customDigits: DeXDurationDigits = DeXDurationDigits(),
    val customLabel: String = "",
) {
    val progress: Float
        get() = if (totalSeconds <= 0L) {
            0f
        } else {
            (remainingSeconds.toFloat() / totalSeconds.toFloat()).coerceIn(0f, 1f)
        }

    val formattedRemaining: String
        get() = DeXDurationDigits.formatSeconds(remainingSeconds)

    val canReset: Boolean
        get() = status != TimerStatus.Idle || remainingSeconds != totalSeconds
}
