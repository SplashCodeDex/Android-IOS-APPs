package com.dexstudio.core.sharedplatform.sound

import platform.AudioToolbox.AudioServicesPlaySystemSound

class IosSoundFeedbackPlayer : SoundFeedbackPlayer {

    override fun play(effect: SoundEffect) {
        val soundId: UInt = when (effect) {
            SoundEffect.KeyClick -> 1104u
            SoundEffect.Alert -> 1005u
            SoundEffect.RingtoneTick -> 1007u
        }
        AudioServicesPlaySystemSound(soundId)
    }
}
