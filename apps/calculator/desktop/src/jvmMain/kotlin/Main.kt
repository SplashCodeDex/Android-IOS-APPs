import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowState
import androidx.compose.ui.window.application
import com.dexstudio.calculator.CalculatorApp
import com.dexstudio.calculator.di.initCalculatorKoin
import com.dexstudio.core.shareddata.di.desktopCoreModule
import org.koin.core.context.stopKoin

fun main() {
    initCalculatorKoin(platformModules = listOf(desktopCoreModule()))

    application {
        Window(
            onCloseRequest = {
                stopKoin()
                exitApplication()
            },
            title = "Calculator Pro",
            state = WindowState(size = DpSize(420.dp, 760.dp)),
        ) {
            CalculatorApp()
        }
    }
}
