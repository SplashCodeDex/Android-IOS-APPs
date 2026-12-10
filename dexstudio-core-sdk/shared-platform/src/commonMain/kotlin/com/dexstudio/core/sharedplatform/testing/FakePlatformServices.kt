package com.dexstudio.core.sharedplatform.testing

import com.dexstudio.core.sharedplatform.haptics.HapticFeedbackController
import com.dexstudio.core.sharedplatform.haptics.HapticStyle
import com.dexstudio.core.sharedplatform.notification.LocalNotificationRequest
import com.dexstudio.core.sharedplatform.notification.LocalNotificationScheduler
import com.dexstudio.core.sharedplatform.share.ShareController
import com.dexstudio.core.sharedplatform.sound.SoundEffect
import com.dexstudio.core.sharedplatform.sound.SoundFeedbackPlayer

class FakeHapticFeedbackController : HapticFeedbackController {
    private val _performed = mutableListOf<HapticStyle>()
    val performed: List<HapticStyle> get() = _performed

    override fun perform(style: HapticStyle) {
        _performed += style
    }
}

class FakeSoundFeedbackPlayer : SoundFeedbackPlayer {
    private val _played = mutableListOf<SoundEffect>()
    val played: List<SoundEffect> get() = _played

    override fun play(effect: SoundEffect) {
        _played += effect
    }
}

class FakeShareController : ShareController {
    private val _shared = mutableListOf<Pair<String, String>>()
    val shared: List<Pair<String, String>> get() = _shared

    override fun shareText(title: String, text: String) {
        _shared += title to text
    }
}

class FakeLocalNotificationScheduler : LocalNotificationScheduler {
    private val _scheduled = mutableMapOf<String, LocalNotificationRequest>()
    val scheduled: Map<String, LocalNotificationRequest> get() = _scheduled

    override suspend fun schedule(request: LocalNotificationRequest): Boolean {
        _scheduled[request.id] = request
        return true
    }

    override suspend fun cancel(id: String) {
        _scheduled.remove(id)
    }

    override suspend fun cancelAll() {
        _scheduled.clear()
    }
}
