package com.dexstudio.core.sharedplatform.haptics

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

class AndroidHapticFeedbackController(
    context: Context,
) : HapticFeedbackController {

    private val appContext = context.applicationContext

    @Suppress("DEPRECATION")
    private fun vibrator(): Vibrator? =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            (appContext.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager)
                ?.defaultVibrator
        } else {
            appContext.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }

    @Suppress("DEPRECATION")
    override fun perform(style: HapticStyle) {
        val v = vibrator() ?: return
        if (!v.hasVibrator()) return
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val effectId = when (style) {
                    HapticStyle.Click -> VibrationEffect.EFFECT_CLICK
                    HapticStyle.HeavyTick -> VibrationEffect.EFFECT_HEAVY_CLICK
                    HapticStyle.Success -> VibrationEffect.EFFECT_TICK
                    HapticStyle.Error -> VibrationEffect.EFFECT_DOUBLE_CLICK
                }
                v.vibrate(VibrationEffect.createPredefined(effectId))
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val durationMs = when (style) {
                    HapticStyle.Click -> 12L
                    HapticStyle.HeavyTick -> 25L
                    HapticStyle.Success -> 18L
                    HapticStyle.Error -> 45L
                }
                v.vibrate(VibrationEffect.createOneShot(durationMs, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                v.vibrate(15L)
            }
        } catch (_: SecurityException) {
            // Gracefully ignore when the host app does not declare android.permission.VIBRATE.
        }
    }
}
