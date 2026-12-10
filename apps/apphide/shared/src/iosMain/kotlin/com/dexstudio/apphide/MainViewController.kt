package com.dexstudio.apphide

import androidx.compose.ui.window.ComposeUIViewController
import com.dexstudio.apphide.di.initAppHideKoin
import com.dexstudio.core.shareddata.di.iosCoreModule
import com.dexstudio.core.sharedplatform.di.iosPlatformModule
import com.dexstudio.core.sharedpreferences.di.iosPreferencesModule
import platform.UIKit.UIViewController

fun MainViewController(): UIViewController {
    initAppHideKoin(
        platformModules = listOf(
            iosCoreModule(),
            iosPreferencesModule(fileName = "apphide.preferences_pb"),
            iosPlatformModule(),
        ),
    )
    return ComposeUIViewController {
        AppHideApp()
    }
}
