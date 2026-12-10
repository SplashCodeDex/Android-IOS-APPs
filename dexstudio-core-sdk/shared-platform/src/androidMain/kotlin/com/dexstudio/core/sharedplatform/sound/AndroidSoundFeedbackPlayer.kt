package com.dexstudio.core.sharedplatform.sound

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.view.SoundEffectConstants

class AndroidSoundFeedbackPlayer(
    context: Context,
) : SoundFeedbackPlayer {

    private val appContext = context.applicationContext

    override fun play(effect: SoundEffect) {
        when (effect) {
            SoundEffect.KeyClick -> {
                val audioManager = appContext.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
                audioManager?.playSoundEffect(SoundEffectConstants.CLICK)
            }
            SoundEffect.Alert -> playTone(ToneGenerator.TONE_PROP_BEEP2, durationMs = 200)
            SoundEffect.RingtoneTick -> playTone(ToneGenerator.TONE_SUP_RINGTONE, durationMs = 250)
        }
    }

    private fun playTone(toneType: Int, durationMs: Int) {
        try {
            val generator = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 80)
            generator.startTone(toneType, durationMs)
            generator.release()
        } catch (_: RuntimeException) {
            // Ignore in headless/Robolectric environments without native audio hardware.
        }
    }
}
