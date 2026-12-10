package com.dexstudio.core.sharedui.designsystem.component

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class DeXDurationDigitsTest {

    @Test
    fun emptyDigitsStartAtZero() {
        val digits = DeXDurationDigits()
        assertTrue(digits.isEmpty)
        assertEquals(0L, digits.totalSeconds)
        assertEquals("00:00:00", digits.formatPaddedHms())
    }

    @Test
    fun appendsDigitsRightAlignedWithLeadingZeroTrimming() {
        val digits = DeXDurationDigits()
            .append("0")
            .append("2")
            .append("5")
            .append("0")
            .append("0")

        assertFalse(digits.isEmpty)
        assertEquals(0, digits.hours)
        assertEquals(25, digits.minutes)
        assertEquals(0, digits.seconds)
        assertEquals(1_500L, digits.totalSeconds)
        assertEquals("00:25:00", digits.formatPaddedHms())
    }

    @Test
    fun supportsHourMinuteSecondParsingAndCapAtSixDigits() {
        val digits = DeXDurationDigits()
            .append("1")
            .append("3")
            .append("0")
            .append("4")
            .append("5")
            .append("9") // 6 digits: 13h 04m 59s
            .append("7") // ignored past 6 digits

        assertEquals(13, digits.hours)
        assertEquals(4, digits.minutes)
        assertEquals(59, digits.seconds)
        assertEquals(13 * 3_600L + 4 * 60L + 59L, digits.totalSeconds)
    }

    @Test
    fun dropLastAndClearUpdateBufferCleanly() {
        val digits = DeXDurationDigits("125").dropLast()
        assertEquals("12", digits.rawDigits)
        assertEquals(12L, digits.totalSeconds)

        val cleared = digits.clear()
        assertTrue(cleared.isEmpty)
        assertEquals(0L, cleared.totalSeconds)
    }

    @Test
    fun formatSecondsRendersMinuteSecondAndHourMinuteSecond() {
        assertEquals("00:00", DeXDurationDigits.formatSeconds(0L))
        assertEquals("00:00", DeXDurationDigits.formatSeconds(-5L))
        assertEquals("05:09", DeXDurationDigits.formatSeconds(309L))
        assertEquals("25:00", DeXDurationDigits.formatSeconds(1_500L))
        assertEquals("01:05:09", DeXDurationDigits.formatSeconds(3_909L))
    }
}
