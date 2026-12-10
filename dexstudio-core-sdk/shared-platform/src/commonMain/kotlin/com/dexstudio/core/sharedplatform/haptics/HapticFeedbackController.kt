package com.dexstudio.core.sharedplatform.haptics

enum class HapticStyle {
    Click,
    HeavyTick,
    Success,
    Error,
}

interface HapticFeedbackController {
    fun perform(style: HapticStyle)

    fun performClick() = perform(HapticStyle.Click)
    fun performHeavyTick() = perform(HapticStyle.HeavyTick)
    fun performSuccess() = perform(HapticStyle.Success)
    fun performError() = perform(HapticStyle.Error)
}
