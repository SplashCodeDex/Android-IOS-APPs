package com.dexstudio.calculator

import androidx.compose.ui.window.ComposeUIViewController
import com.dexstudio.calculator.di.initCalculatorKoin
import com.dexstudio.core.shareddata.di.iosCoreModule
import platform.UIKit.UIViewController

fun MainViewController(): UIViewController {
    initCalculatorKoin(platformModules = listOf(iosCoreModule()))
    return ComposeUIViewController {
        CalculatorApp()
    }
}
