package com.dexstudio.timer.domain

data class TimerPreset(
    val id: String,
    val label: String,
    val durationSeconds: Long,
    val isCustom: Boolean = false,
)

object DefaultTimerPresets {
    val all: List<TimerPreset> = listOf(
        TimerPreset(id = "quick_1m", label = "Quick", durationSeconds = 60L),
        TimerPreset(id = "break_5m", label = "Break", durationSeconds = 5 * 60L),
        TimerPreset(id = "sprint_15m", label = "Sprint", durationSeconds = 15 * 60L),
        TimerPreset(id = "focus_25m", label = "Focus", durationSeconds = 25 * 60L),
        TimerPreset(id = "deep_45m", label = "Deep Work", durationSeconds = 45 * 60L),
    )

    const val DEFAULT_SELECTED_ID = "focus_25m"
}

/**
 * Lightweight, reflection-free codec for storing custom & default presets inside AppPreferences.
 */
object TimerPresetCodec {
    private const val RECORD_SEPARATOR = "\n"
    private const val FIELD_SEPARATOR = "|"

    fun encode(presets: List<TimerPreset>): String =
        presets.joinToString(RECORD_SEPARATOR) { preset ->
            val safeId = sanitize(preset.id)
            val safeLabel = sanitize(preset.label)
            val customFlag = if (preset.isCustom) "1" else "0"
            listOf(safeId, safeLabel, preset.durationSeconds.toString(), customFlag)
                .joinToString(FIELD_SEPARATOR)
        }

    fun decode(raw: String): List<TimerPreset> {
        if (raw.isBlank()) return emptyList()
        return raw.split(RECORD_SEPARATOR).mapNotNull { line ->
            val parts = line.split(FIELD_SEPARATOR)
            if (parts.size < 3) return@mapNotNull null
            val duration = parts[2].toLongOrNull() ?: return@mapNotNull null
            if (duration <= 0L) return@mapNotNull null
            TimerPreset(
                id = parts[0],
                label = parts[1],
                durationSeconds = duration,
                isCustom = parts.getOrNull(3) == "1",
            )
        }
    }

    private fun sanitize(input: String): String =
        input.replace(FIELD_SEPARATOR, " ").replace(RECORD_SEPARATOR, " ").trim()
}
