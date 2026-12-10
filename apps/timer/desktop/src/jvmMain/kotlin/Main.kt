import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowState
import androidx.compose.ui.window.application
import com.dexstudio.timer.TimerApp
import com.dexstudio.timer.di.initTimerKoin
import com.dexstudio.core.shareddata.di.desktopCoreModule
import com.dexstudio.core.sharedplatform.di.desktopPlatformModule
import com.dexstudio.core.sharedpreferences.di.desktopPreferencesModule
import org.koin.core.context.stopKoin

fun main() {
    initTimerKoin(
        platformModules = listOf(
            desktopCoreModule(),
            desktopPreferencesModule(
                appName = "timer",
                fileName = "timer.preferences_pb",
            ),
            desktopPlatformModule(),
        ),
    )

    application {
        Window(
            onCloseRequest = {
                stopKoin()
                exitApplication()
            },
            title = "Focus Timer",
            state = WindowState(size = DpSize(440.dp, 820.dp)),
        ) {
            TimerApp()
        }
    }
}
