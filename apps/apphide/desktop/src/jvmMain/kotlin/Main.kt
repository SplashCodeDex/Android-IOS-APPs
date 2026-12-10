import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowState
import androidx.compose.ui.window.application
import com.dexstudio.apphide.AppHideApp
import com.dexstudio.apphide.di.initAppHideKoin
import com.dexstudio.core.shareddata.di.desktopCoreModule
import com.dexstudio.core.sharedplatform.di.desktopPlatformModule
import com.dexstudio.core.sharedpreferences.di.desktopPreferencesModule
import org.koin.core.context.stopKoin

fun main() {
    initAppHideKoin(
        platformModules = listOf(
            desktopCoreModule(),
            desktopPreferencesModule(
                appName = "apphide",
                fileName = "apphide.preferences_pb",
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
            title = "AppHide",
            state = WindowState(size = DpSize(440.dp, 820.dp)),
        ) {
            AppHideApp()
        }
    }
}
