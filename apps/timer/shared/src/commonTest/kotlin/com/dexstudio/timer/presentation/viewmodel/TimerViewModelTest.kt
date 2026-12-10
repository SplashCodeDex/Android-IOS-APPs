package com.dexstudio.timer.presentation.viewmodel

import com.dexstudio.core.sharedplatform.haptics.HapticStyle
import com.dexstudio.core.sharedplatform.sound.SoundEffect
import com.dexstudio.core.sharedplatform.testing.FakeHapticFeedbackController
import com.dexstudio.core.sharedplatform.testing.FakeLocalNotificationScheduler
import com.dexstudio.core.sharedplatform.testing.FakeShareController
import com.dexstudio.core.sharedplatform.testing.FakeSoundFeedbackPlayer
import com.dexstudio.core.sharedpreferences.testing.InMemoryAppPreferences
import com.dexstudio.timer.domain.DataStoreTimerPreferencesRepository
import com.dexstudio.timer.domain.TimerAction
import com.dexstudio.timer.domain.TimerStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class TimerViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @BeforeTest
    fun setup() {
        Dispatchers.setMain(testDispatcher)
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createHarness(): TestHarness {
        val prefs = InMemoryAppPreferences()
        val repository = DataStoreTimerPreferencesRepository(prefs)
        val haptics = FakeHapticFeedbackController()
        val sound = FakeSoundFeedbackPlayer()
        val notifications = FakeLocalNotificationScheduler()
        val share = FakeShareController()
        val viewModel = TimerViewModel(
            repository = repository,
            haptics = haptics,
            soundPlayer = sound,
            notificationScheduler = notifications,
            shareController = share,
        )
        return TestHarness(viewModel, haptics, sound, notifications, share)
    }

    @Test
    fun customDurationStartsTicksAndCompletesWithFeedback() = runTest(testDispatcher) {
        val h = createHarness()
        runCurrent()

        // Create a 3-second custom preset via keypad digits
        h.viewModel.onAction(TimerAction.OpenCustomDurationSheet)
        h.viewModel.onAction(TimerAction.CustomLabelChanged("Breath"))
        h.viewModel.onAction(TimerAction.CustomDigitPressed("3"))
        h.viewModel.onAction(TimerAction.ConfirmCustomDuration)
        runCurrent()

        assertEquals(3L, h.viewModel.state.value.remainingSeconds)
        assertEquals("Breath", h.viewModel.state.value.activeLabel)
        assertFalse(h.viewModel.state.value.showCustomDurationSheet)

        // Start timer -> schedules local notification
        h.viewModel.onAction(TimerAction.ToggleStartPause)
        runCurrent()
        assertEquals(TimerStatus.Running, h.viewModel.state.value.status)
        assertNotNull(h.notifications.scheduled[TimerViewModel.COMPLETION_NOTIFICATION_ID])

        // Advance 2 seconds -> 1 second remaining
        advanceTimeBy(2_000L)
        runCurrent()
        assertEquals(1L, h.viewModel.state.value.remainingSeconds)
        assertEquals(TimerStatus.Running, h.viewModel.state.value.status)

        // Advance final second -> Completed, alert sound + success haptic + incremented sessions
        advanceTimeBy(1_000L)
        advanceUntilIdle()
        assertEquals(0L, h.viewModel.state.value.remainingSeconds)
        assertEquals(TimerStatus.Completed, h.viewModel.state.value.status)
        assertEquals(1, h.viewModel.state.value.completedSessions)
        assertTrue(h.haptics.performed.contains(HapticStyle.Success))
        assertTrue(h.sound.played.contains(SoundEffect.Alert))
    }

    @Test
    fun pauseCancelsScheduledNotificationAndAddMinuteExtendsCountdown() = runTest(testDispatcher) {
        val h = createHarness()
        runCurrent()

        h.viewModel.onAction(TimerAction.SelectPreset("quick_1m"))
        h.viewModel.onAction(TimerAction.ToggleStartPause)
        runCurrent()
        assertNotNull(h.notifications.scheduled[TimerViewModel.COMPLETION_NOTIFICATION_ID])

        h.viewModel.onAction(TimerAction.ToggleStartPause)
        runCurrent()
        assertEquals(TimerStatus.Paused, h.viewModel.state.value.status)
        assertNull(h.notifications.scheduled[TimerViewModel.COMPLETION_NOTIFICATION_ID])

        h.viewModel.onAction(TimerAction.AddMinute)
        assertEquals(120L, h.viewModel.state.value.remainingSeconds)
        assertEquals(120L, h.viewModel.state.value.totalSeconds)
    }

    @Test
    fun shareSummaryUsesShareController() = runTest(testDispatcher) {
        val h = createHarness()
        runCurrent()

        h.viewModel.onAction(TimerAction.ShareSummary)
        assertEquals(1, h.share.shared.size)
        assertEquals("Focus Timer Progress", h.share.shared.first().first)
    }

    private data class TestHarness(
        val viewModel: TimerViewModel,
        val haptics: FakeHapticFeedbackController,
        val sound: FakeSoundFeedbackPlayer,
        val notifications: FakeLocalNotificationScheduler,
        val share: FakeShareController,
    )
}
