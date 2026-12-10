package com.dexstudio.core.sharedplatform.haptics

class DesktopHapticFeedbackController : HapticFeedbackController {
    override fun perform(style: HapticStyle) {
        // Desktop targets do not expose tactile haptic motors.
    }
}
