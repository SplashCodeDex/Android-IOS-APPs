package com.dexstudio.timer.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dexstudio.core.sharedplatform.haptics.HapticFeedbackController
import com.dexstudio.core.sharedplatform.notification.LocalNotificationRequest
import com.dexstudio.core.sharedplatform.notification.LocalNotificationScheduler
import com.dexstudio.core.sharedplatform.share.ShareController
import com.dexstudio.core.sharedplatform.sound.SoundEffect
import com.dexstudio.core.sharedplatform.sound.SoundFeedbackPlayer
import com.dexstudio.core.sharedui.designsystem.component.DeXDurationDigits
import com.dexstudio.timer.domain.DefaultTimerPresets
import com.dexstudio.timer.domain.TimerAction
import com.dexstudio.timer.domain.TimerPreferencesRepository
import com.dexstudio.timer.domain.TimerPreset
import com.dexstudio.timer.domain.TimerState
import com.dexstudio.timer.domain.TimerStatus
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class TimerViewModel(
    private val repository: TimerPreferencesRepository,
    private val haptics: HapticFeedbackController,
    private val soundPlayer: SoundFeedbackPlayer,
    private val notificationScheduler: LocalNotificationScheduler,
    private val shareController: ShareController,
) : ViewModel() {

    private val _state = MutableStateFlow(TimerState())
    val state: StateFlow<TimerState> = _state.asStateFlow()

    private var tickerJob: Job? = null

    init {
        combine(
            repository.observePresets(),
            repository.observeSettings(),
        ) { presets, settings ->
            presets to settings
        }.onEach { (presets, settings) ->
            _state.update { current ->
                current.copy(
                    presets = presets,
                    hapticsEnabled = settings.hapticsEnabled,
                    soundEnabled = settings.soundEnabled,
                    notificationsEnabled = settings.notificationsEnabled,
                    completedSessions = settings.completedSessions,
                )
            }
        }.launchIn(viewModelScope)
    }

    fun onAction(action: TimerAction) {
        when (action) {
            is TimerAction.SelectPreset -> selectPreset(action.presetId)
            is TimerAction.DeletePreset -> deletePreset(action.presetId)
            TimerAction.RestoreDefaultPresets -> restoreDefaultPresets()
            TimerAction.ToggleStartPause -> toggleStartPause()
            TimerAction.Reset -> resetTimer()
            TimerAction.AddMinute -> addMinute()
            TimerAction.OpenCustomDurationSheet -> _state.update {
                it.copy(
                    showCustomDurationSheet = true,
                    customDigits = DeXDurationDigits(),
                    customLabel = "",
                )
            }
            TimerAction.DismissCustomDurationSheet -> _state.update {
                it.copy(showCustomDurationSheet = false)
            }
            is TimerAction.CustomDigitPressed -> {
                triggerClickFeedback()
                _state.update { it.copy(customDigits = it.customDigits.append(action.digit)) }
            }
            TimerAction.CustomBackspacePressed -> {
                triggerClickFeedback()
                _state.update { it.copy(customDigits = it.customDigits.dropLast()) }
            }
            TimerAction.CustomClearPressed -> {
                triggerHeavyFeedback()
                _state.update { it.copy(customDigits = it.customDigits.clear()) }
            }
            is TimerAction.CustomLabelChanged -> _state.update {
                it.copy(customLabel = action.label.take(MAX_LABEL_LENGTH))
            }
            TimerAction.ConfirmCustomDuration -> confirmCustomDuration()
            TimerAction.OpenSettings -> _state.update { it.copy(showSettingsSheet = true) }
            TimerAction.DismissSettings -> _state.update { it.copy(showSettingsSheet = false) }
            is TimerAction.ToggleHaptics -> {
                _state.update { it.copy(hapticsEnabled = action.enabled) }
                viewModelScope.launch { repository.setHapticsEnabled(action.enabled) }
            }
            is TimerAction.ToggleSound -> {
                _state.update { it.copy(soundEnabled = action.enabled) }
                viewModelScope.launch { repository.setSoundEnabled(action.enabled) }
            }
            is TimerAction.ToggleNotifications -> {
                _state.update { it.copy(notificationsEnabled = action.enabled) }
                viewModelScope.launch {
                    repository.setNotificationsEnabled(action.enabled)
                    if (!action.enabled) {
                        notificationScheduler.cancel(COMPLETION_NOTIFICATION_ID)
                    } else if (_state.value.status == TimerStatus.Running) {
                        scheduleCompletionNotification(_state.value)
                    }
                }
            }
            TimerAction.ShareSummary -> shareSummary()
        }
    }

    private fun selectPreset(presetId: String) {
        val preset = _state.value.presets.firstOrNull { it.id == presetId } ?: return
        stopTickerAndCancelNotification()
        triggerHeavyFeedback()
        _state.update {
            it.copy(
                selectedPresetId = preset.id,
                activeLabel = preset.label,
                totalSeconds = preset.durationSeconds,
                remainingSeconds = preset.durationSeconds,
                status = TimerStatus.Idle,
            )
        }
    }

    private fun deletePreset(presetId: String) {
        val current = _state.value
        val updated = current.presets.filterNot { it.id == presetId }
        val nextSelected = if (current.selectedPresetId == presetId) null else current.selectedPresetId
        _state.update { it.copy(presets = updated, selectedPresetId = nextSelected) }
        viewModelScope.launch { repository.savePresets(updated) }
    }

    private fun restoreDefaultPresets() {
        val defaults = DefaultTimerPresets.all
        val focusDefault = defaults.firstOrNull { it.id == DefaultTimerPresets.DEFAULT_SELECTED_ID }
            ?: defaults.first()
        stopTickerAndCancelNotification()
        triggerHeavyFeedback()
        _state.update {
            it.copy(
                presets = defaults,
                selectedPresetId = focusDefault.id,
                activeLabel = focusDefault.label,
                totalSeconds = focusDefault.durationSeconds,
                remainingSeconds = focusDefault.durationSeconds,
                status = TimerStatus.Idle,
                showSettingsSheet = false,
            )
        }
        viewModelScope.launch { repository.savePresets(defaults) }
    }

    private fun toggleStartPause() {
        val current = _state.value
        when (current.status) {
            TimerStatus.Running -> {
                stopTickerAndCancelNotification()
                triggerClickFeedback()
                _state.update { it.copy(status = TimerStatus.Paused) }
            }
            TimerStatus.Idle, TimerStatus.Paused, TimerStatus.Completed -> {
                val startingSeconds = if (current.status == TimerStatus.Completed || current.remainingSeconds <= 0L) {
                    current.totalSeconds
                } else {
                    current.remainingSeconds
                }
                if (startingSeconds <= 0L) return
                triggerClickFeedback()
                val runningState = current.copy(
                    remainingSeconds = startingSeconds,
                    status = TimerStatus.Running,
                )
                _state.value = runningState
                startTicker(runningState)
            }
        }
    }

    private fun resetTimer() {
        stopTickerAndCancelNotification()
        triggerHeavyFeedback()
        _state.update {
            it.copy(
                remainingSeconds = it.totalSeconds,
                status = TimerStatus.Idle,
            )
        }
    }

    private fun addMinute() {
        triggerClickFeedback()
        val updated = _state.updateAndGet { current ->
            val nextRemaining = current.remainingSeconds + EXTRA_MINUTE_SECONDS
            val nextTotal = maxOf(current.totalSeconds, nextRemaining)
            val nextStatus = if (current.status == TimerStatus.Completed) TimerStatus.Paused else current.status
            current.copy(
                remainingSeconds = nextRemaining,
                totalSeconds = nextTotal,
                status = nextStatus,
            )
        }
        if (updated.status == TimerStatus.Running && updated.notificationsEnabled) {
            viewModelScope.launch { scheduleCompletionNotification(updated) }
        }
    }

    private fun confirmCustomDuration() {
        val current = _state.value
        val seconds = current.customDigits.totalSeconds
        if (seconds <= 0L) return

        val label = current.customLabel.trim()
            .ifEmpty { DeXDurationDigits.formatSeconds(seconds) }
        val newPreset = TimerPreset(
            id = "custom_${seconds}_${current.presets.size + 1}",
            label = label,
            durationSeconds = seconds,
            isCustom = true,
        )
        val updatedPresets = current.presets + newPreset

        stopTickerAndCancelNotification()
        triggerHeavyFeedback()

        _state.update {
            it.copy(
                presets = updatedPresets,
                selectedPresetId = newPreset.id,
                activeLabel = newPreset.label,
                totalSeconds = seconds,
                remainingSeconds = seconds,
                status = TimerStatus.Idle,
                showCustomDurationSheet = false,
                customDigits = DeXDurationDigits(),
                customLabel = "",
            )
        }
        viewModelScope.launch { repository.savePresets(updatedPresets) }
    }

    private fun startTicker(runningState: TimerState) {
        tickerJob?.cancel()
        if (runningState.notificationsEnabled) {
            viewModelScope.launch { scheduleCompletionNotification(runningState) }
        }
        tickerJob = viewModelScope.launch {
            while (_state.value.status == TimerStatus.Running && _state.value.remainingSeconds > 0L) {
                delay(TICK_INTERVAL_MS)
                val nextRemaining = (_state.value.remainingSeconds - 1L).coerceAtLeast(0L)
                if (nextRemaining == 0L) {
                    handleTimerCompleted()
                } else {
                    _state.update { it.copy(remainingSeconds = nextRemaining) }
                }
            }
        }
    }

    private fun handleTimerCompleted() {
        val nextCompletedCount = _state.value.completedSessions + 1
        _state.update {
            it.copy(
                remainingSeconds = 0L,
                status = TimerStatus.Completed,
                completedSessions = nextCompletedCount,
            )
        }
        if (_state.value.hapticsEnabled) {
            haptics.performSuccess()
        }
        if (_state.value.soundEnabled) {
            soundPlayer.play(SoundEffect.Alert)
        }
        viewModelScope.launch {
            repository.setCompletedSessions(nextCompletedCount)
        }
    }

    private fun stopTickerAndCancelNotification() {
        tickerJob?.cancel()
        tickerJob = null
        viewModelScope.launch {
            notificationScheduler.cancel(COMPLETION_NOTIFICATION_ID)
        }
    }

    private suspend fun scheduleCompletionNotification(current: TimerState) {
        notificationScheduler.schedule(
            LocalNotificationRequest(
                id = COMPLETION_NOTIFICATION_ID,
                title = "Focus Timer Complete",
                body = "${current.activeLabel} (${DeXDurationDigits.formatSeconds(current.totalSeconds)}) finished.",
                delayMillis = current.remainingSeconds * TICK_INTERVAL_MS,
            ),
        )
    }

    private fun shareSummary() {
        val current = _state.value
        val sessionWord = if (current.completedSessions == 1) "session" else "sessions"
        shareController.shareText(
            title = "Focus Timer Progress",
            text = "Completed ${current.completedSessions} focus $sessionWord with DeXStudio Focus Timer!",
        )
    }

    private fun triggerClickFeedback() {
        if (_state.value.hapticsEnabled) haptics.performClick()
        if (_state.value.soundEnabled) soundPlayer.play(SoundEffect.KeyClick)
    }

    private fun triggerHeavyFeedback() {
        if (_state.value.hapticsEnabled) haptics.performHeavyTick()
        if (_state.value.soundEnabled) soundPlayer.play(SoundEffect.KeyClick)
    }

    override fun onCleared() {
        tickerJob?.cancel()
        super.onCleared()
    }

    private inline fun <T> MutableStateFlow<T>.updateAndGet(transform: (T) -> T): T {
        while (true) {
            val prev = value
            val next = transform(prev)
            if (compareAndSet(prev, next)) return next
        }
    }

    companion object {
        const val COMPLETION_NOTIFICATION_ID = "dexstudio_focus_timer_complete"
        private const val TICK_INTERVAL_MS = 1_000L
        private const val EXTRA_MINUTE_SECONDS = 60L
        private const val MAX_LABEL_LENGTH = 24
    }
}
