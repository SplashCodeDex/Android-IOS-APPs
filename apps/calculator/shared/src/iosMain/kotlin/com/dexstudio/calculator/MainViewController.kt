package com.dexstudio.calculator

import androidx.compose.ui.window.ComposeUIViewController
import com.dexstudio.calculator.di.initCalculatorKoin
import com.dexstudio.core.shareddata.di.iosCoreModule
import com.dexstudio.core.sharedplatform.di.iosPlatformModule
import com.dexstudio.core.sharedpreferences.di.iosPreferencesModule
import platform.UIKit.UIViewController

fun MainViewController(): UIViewController {
    initCalculatorKoin(
        platformModules = listOf(
            iosCoreModule(),
            iosPreferencesModule(fileName = "calculator.preferences_pb"),
            iosPlatformModule(),
        ),
    )
    return ComposeUIViewController {
        CalculatorApp()
    }
}
