package com.dexstudio.core.sharedplatform.sound

import java.awt.HeadlessException
import java.awt.Toolkit

class DesktopSoundFeedbackPlayer : SoundFeedbackPlayer {

    override fun play(effect: SoundEffect) {
        try {
            Toolkit.getDefaultToolkit().beep()
        } catch (_: HeadlessException) {
            // Safe no-op in headless CI environments.
        }
    }
}
