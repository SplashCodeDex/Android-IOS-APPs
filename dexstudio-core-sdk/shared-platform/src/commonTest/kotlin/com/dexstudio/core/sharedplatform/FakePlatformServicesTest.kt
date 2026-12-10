package com.dexstudio.core.sharedplatform

import com.dexstudio.core.sharedplatform.haptics.HapticStyle
import com.dexstudio.core.sharedplatform.notification.LocalNotificationRequest
import com.dexstudio.core.sharedplatform.sound.SoundEffect
import com.dexstudio.core.sharedplatform.testing.FakeHapticFeedbackController
import com.dexstudio.core.sharedplatform.testing.FakeLocalNotificationScheduler
import com.dexstudio.core.sharedplatform.testing.FakeShareController
import com.dexstudio.core.sharedplatform.testing.FakeSoundFeedbackPlayer
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class FakePlatformServicesTest {

    @Test
    fun recordsHapticsSoundsShareAndNotifications() = runTest {
        val haptics = FakeHapticFeedbackController()
        val sound = FakeSoundFeedbackPlayer()
        val share = FakeShareController()
        val notifications = FakeLocalNotificationScheduler()

        haptics.performClick()
        haptics.performSuccess()
        sound.play(SoundEffect.KeyClick)
        share.shareText("Result", "42")

        val request = LocalNotificationRequest(
            id = "timer-1",
            title = "Timer Done",
            body = "Your countdown finished",
            delayMillis = 5_000L,
        )
        assertTrue(notifications.schedule(request))
        assertEquals(listOf(HapticStyle.Click, HapticStyle.Success), haptics.performed)
        assertEquals(listOf(SoundEffect.KeyClick), sound.played)
        assertEquals(listOf("Result" to "42"), share.shared)
        assertEquals(request, notifications.scheduled["timer-1"])

        notifications.cancel("timer-1")
        assertTrue(notifications.scheduled.isEmpty())
    }
}
