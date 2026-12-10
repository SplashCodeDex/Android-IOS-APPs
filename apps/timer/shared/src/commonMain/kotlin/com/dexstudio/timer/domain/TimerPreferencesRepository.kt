package com.dexstudio.timer.domain

import com.dexstudio.core.sharedpreferences.AppPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

interface TimerPreferencesRepository {
    fun observePresets(): Flow<List<TimerPreset>>
    fun observeSettings(): Flow<TimerSettings>
    suspend fun savePresets(presets: List<TimerPreset>)
    suspend fun setHapticsEnabled(enabled: Boolean)
    suspend fun setSoundEnabled(enabled: Boolean)
    suspend fun setNotificationsEnabled(enabled: Boolean)
    suspend fun setCompletedSessions(count: Int)
}

class DataStoreTimerPreferencesRepository(
    private val preferences: AppPreferences,
) : TimerPreferencesRepository {

    override fun observePresets(): Flow<List<TimerPreset>> =
        preferences.observeString(KEY_PRESETS, defaultValue = UNSET_PRESETS_SENTINEL).map { raw ->
            if (raw == UNSET_PRESETS_SENTINEL) {
                DefaultTimerPresets.all
            } else {
                TimerPresetCodec.decode(raw)
            }
        }

    override fun observeSettings(): Flow<TimerSettings> = combine(
        preferences.observeBoolean(KEY_HAPTICS, defaultValue = true),
        preferences.observeBoolean(KEY_SOUND, defaultValue = true),
        preferences.observeBoolean(KEY_NOTIFICATIONS, defaultValue = true),
        preferences.observeInt(KEY_COMPLETED_SESSIONS, defaultValue = 0),
    ) { haptics, sound, notifications, completed ->
        TimerSettings(
            hapticsEnabled = haptics,
            soundEnabled = sound,
            notificationsEnabled = notifications,
            completedSessions = completed,
        )
    }

    override suspend fun savePresets(presets: List<TimerPreset>) {
        preferences.setString(KEY_PRESETS, TimerPresetCodec.encode(presets))
    }

    override suspend fun setHapticsEnabled(enabled: Boolean) {
        preferences.setBoolean(KEY_HAPTICS, enabled)
    }

    override suspend fun setSoundEnabled(enabled: Boolean) {
        preferences.setBoolean(KEY_SOUND, enabled)
    }

    override suspend fun setNotificationsEnabled(enabled: Boolean) {
        preferences.setBoolean(KEY_NOTIFICATIONS, enabled)
    }

    override suspend fun setCompletedSessions(count: Int) {
        preferences.setInt(KEY_COMPLETED_SESSIONS, count.coerceAtLeast(0))
    }

    private companion object {
        const val KEY_PRESETS = "timer_presets_v1"
        const val KEY_HAPTICS = "timer_haptics_enabled"
        const val KEY_SOUND = "timer_sound_enabled"
        const val KEY_NOTIFICATIONS = "timer_notifications_enabled"
        const val KEY_COMPLETED_SESSIONS = "timer_completed_sessions"
        const val UNSET_PRESETS_SENTINEL = "__UNSET__"
    }
}
