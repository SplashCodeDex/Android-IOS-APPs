package com.dexstudio.timer

import androidx.compose.ui.window.ComposeUIViewController
import com.dexstudio.timer.di.initTimerKoin
import com.dexstudio.core.shareddata.di.iosCoreModule
import com.dexstudio.core.sharedplatform.di.iosPlatformModule
import com.dexstudio.core.sharedpreferences.di.iosPreferencesModule
import platform.UIKit.UIViewController

fun MainViewController(): UIViewController {
    initTimerKoin(
        platformModules = listOf(
            iosCoreModule(),
            iosPreferencesModule(fileName = "timer.preferences_pb"),
            iosPlatformModule(),
        ),
    )
    return ComposeUIViewController {
        TimerApp()
    }
}
