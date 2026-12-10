package com.dexstudio.core.sharedplatform.sound

enum class SoundEffect {
    KeyClick,
    Alert,
    RingtoneTick,
}

interface SoundFeedbackPlayer {
    fun play(effect: SoundEffect)
}
