package com.dexstudio.core.sharedui.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.dexstudio.core.sharedui.designsystem.theme.DeXStudioTheme
import com.dexstudio.core.sharedui.designsystem.token.AppSpacing

/**
 * Immutable 6-digit (HHMMSS) right-aligned duration input buffer for keypad-driven time pickers.
 *
 * Examples:
 * - "500" -> 00h 05m 00s (300s)
 * - "2500" -> 00h 25m 00s (1500s)
 * - "13000" -> 01h 30m 00s (5400s)
 */
data class DeXDurationDigits(
    val rawDigits: String = "",
) {
    private val padded: String = rawDigits.padStart(MAX_DIGITS, '0')

    val hours: Int = padded.substring(0, 2).toInt()
    val minutes: Int = padded.substring(2, 4).toInt()
    val seconds: Int = padded.substring(4, 6).toInt()

    val totalSeconds: Long = hours * 3_600L + minutes * 60L + seconds
    val isEmpty: Boolean = rawDigits.isEmpty()

    fun append(input: String): DeXDurationDigits {
        val numericOnly = input.filter { it in '0'..'9' }
        if (numericOnly.isEmpty()) return this
        val combined = (rawDigits + numericOnly).trimStart('0')
        if (combined.length > MAX_DIGITS) return this
        return copy(rawDigits = combined)
    }

    fun dropLast(): DeXDurationDigits =
        if (rawDigits.isEmpty()) this else copy(rawDigits = rawDigits.dropLast(1))

    fun clear(): DeXDurationDigits = DeXDurationDigits()

    fun formatPaddedHms(): String =
        "${padded.substring(0, 2)}:${padded.substring(2, 4)}:${padded.substring(4, 6)}"

    companion object {
        const val MAX_DIGITS = 6

        fun formatSeconds(totalSeconds: Long): String {
            val clamped = totalSeconds.coerceAtLeast(0L)
            val h = clamped / 3_600L
            val m = (clamped % 3_600L) / 60L
            val s = clamped % 60L
            return if (h > 0L) {
                "${pad2(h)}:${pad2(m)}:${pad2(s)}"
            } else {
                "${pad2(m)}:${pad2(s)}"
            }
        }

        private fun pad2(value: Long): String = value.toString().padStart(2, '0')
    }
}

/**
 * Reusable keypad-driven HH:MM:SS duration picker shared across Timer, Clock, and Fake Call apps.
 */
@Composable
fun DeXTimePickerDialer(
    digits: DeXDurationDigits,
    onDigitClick: (String) -> Unit,
    onBackspaceClick: () -> Unit,
    onClearClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(AppSpacing.l),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = AppSpacing.s),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.Bottom,
        ) {
            TimeUnitSlot(
                value = digits.hours.toString().padStart(2, '0'),
                unit = "h",
                isActive = digits.rawDigits.length > 4,
            )
            TimeUnitSeparator()
            TimeUnitSlot(
                value = digits.minutes.toString().padStart(2, '0'),
                unit = "m",
                isActive = digits.rawDigits.length > 2,
            )
            TimeUnitSeparator()
            TimeUnitSlot(
                value = digits.seconds.toString().padStart(2, '0'),
                unit = "s",
                isActive = digits.rawDigits.isNotEmpty(),
            )
        }

        DeXNumericKeypad(
            onDigitClick = onDigitClick,
            onBackspaceClick = onBackspaceClick,
            auxiliaryLabel = "C",
            onAuxiliaryClick = onClearClick,
        )
    }
}

@Composable
private fun TimeUnitSlot(
    value: String,
    unit: String,
    isActive: Boolean,
) {
    val digitColor = if (isActive) {
        DeXStudioTheme.appColors.textPrimary
    } else {
        DeXStudioTheme.appColors.textTertiary
    }
    val unitColor = if (isActive) {
        DeXStudioTheme.appColors.primaryAction
    } else {
        DeXStudioTheme.appColors.textTertiary
    }

    Row(
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.xxs),
    ) {
        Text(
            text = value,
            style = DeXStudioTheme.textStyles.sectionHeading,
            color = digitColor,
        )
        Text(
            text = unit,
            style = DeXStudioTheme.textStyles.captionBold,
            color = unitColor,
            modifier = Modifier.padding(bottom = AppSpacing.sp6),
        )
    }
}

@Composable
private fun TimeUnitSeparator() {
    Text(
        text = ":",
        style = DeXStudioTheme.textStyles.sectionHeading,
        color = DeXStudioTheme.appColors.textTertiary,
        modifier = Modifier.padding(horizontal = AppSpacing.s),
    )
}
