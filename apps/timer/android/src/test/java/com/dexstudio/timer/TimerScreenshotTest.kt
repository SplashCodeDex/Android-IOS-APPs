package com.dexstudio.timer

import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onRoot
import com.dexstudio.core.sharedui.designsystem.theme.DeXStudioTheme
import com.dexstudio.timer.domain.TimerState
import com.dexstudio.timer.domain.TimerStatus
import com.dexstudio.timer.presentation.ui.screen.TimerScreen
import com.dexstudio.timer.theme.TimerBrandTheme
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel8, sdk = [34])
class TimerScreenshotTest {

    @get:Rule val composeTestRule = createComposeRule()

    @Test
    fun main_screen_screenshot() {
        composeTestRule.setContent {
            DeXStudioTheme(
                useDarkTheme = false,
                brandConfig = TimerBrandTheme,
            ) {
                TimerScreen(
                    state = TimerState(completedSessions = 3),
                    onAction = {},
                )
            }
        }

        composeTestRule.onRoot().captureRoboImage(filePath = "src/test/screenshots/timer_main.png")
    }

    @Test
    fun running_dark_screen_screenshot() {
        composeTestRule.setContent {
            DeXStudioTheme(
                useDarkTheme = true,
                brandConfig = TimerBrandTheme,
            ) {
                TimerScreen(
                    state = TimerState(
                        remainingSeconds = 1_125L,
                        totalSeconds = 1_500L,
                        status = TimerStatus.Running,
                        completedSessions = 3,
                    ),
                    onAction = {},
                )
            }
        }

        composeTestRule.onRoot().captureRoboImage(filePath = "src/test/screenshots/timer_running_dark.png")
    }
}
