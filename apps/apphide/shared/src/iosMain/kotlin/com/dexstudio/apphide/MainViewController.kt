package com.dexstudio.apphide

import androidx.compose.ui.window.ComposeUIViewController
import com.dexstudio.apphide.di.initAppHideKoin
import com.dexstudio.core.shareddata.di.iosCoreModule
import platform.UIKit.UIViewController

fun MainViewController(): UIViewController {
    initAppHideKoin(platformModules = listOf(iosCoreModule()))
    return ComposeUIViewController {
        AppHideApp()
    }
}
