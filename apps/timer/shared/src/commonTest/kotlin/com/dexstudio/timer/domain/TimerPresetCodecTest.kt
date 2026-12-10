package com.dexstudio.timer.domain

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class TimerPresetCodecTest {

    @Test
    fun roundTripsDefaultAndCustomPresets() {
        val original = DefaultTimerPresets.all + TimerPreset(
            id = "custom_90_6",
            label = "Stretching",
            durationSeconds = 90L,
            isCustom = true,
        )

        val encoded = TimerPresetCodec.encode(original)
        val decoded = TimerPresetCodec.decode(encoded)

        assertEquals(original, decoded)
    }

    @Test
    fun sanitizesDelimitersAndSkipsInvalidRows() {
        val messy = listOf(
            TimerPreset(id = "c1", label = "Read|Book\nNow", durationSeconds = 600L, isCustom = true),
        )
        val decoded = TimerPresetCodec.decode(TimerPresetCodec.encode(messy))
        assertEquals(1, decoded.size)
        assertEquals("Read Book Now", decoded.first().label)

        assertTrue(TimerPresetCodec.decode("").isEmpty())
        assertTrue(TimerPresetCodec.decode("bad_row\nmissing|notanumber").isEmpty())
    }
}
