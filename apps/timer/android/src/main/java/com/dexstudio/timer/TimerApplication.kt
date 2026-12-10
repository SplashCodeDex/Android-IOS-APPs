package com.dexstudio.timer

import android.app.Application
import com.dexstudio.timer.di.initTimerKoin
import com.dexstudio.core.shareddata.di.androidCoreModule
import com.dexstudio.core.sharedplatform.di.androidPlatformModule
import com.dexstudio.core.sharedpreferences.di.androidPreferencesModule
import org.koin.android.ext.koin.androidContext

class TimerApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        initTimerKoin(
            platformModules = listOf(
                androidCoreModule(this@TimerApplication),
                androidPreferencesModule(
                    context = this@TimerApplication,
                    fileName = "timer.preferences_pb",
                ),
                androidPlatformModule(this@TimerApplication),
            ),
        ) {
            androidContext(this@TimerApplication)
        }
    }
}
