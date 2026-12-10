package com.example

import android.app.Application
import com.dexstudio.apphide.di.initAppHideKoin
import com.dexstudio.core.shareddata.di.androidCoreModule
import com.dexstudio.core.sharedplatform.di.androidPlatformModule
import com.dexstudio.core.sharedpreferences.di.androidPreferencesModule
import org.koin.android.ext.koin.androidContext

class MyApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        initAppHideKoin(
            platformModules = listOf(
                androidCoreModule(this@MyApplication),
                androidPreferencesModule(
                    context = this@MyApplication,
                    fileName = "apphide.preferences_pb",
                ),
                androidPlatformModule(this@MyApplication),
            ),
        ) {
            androidContext(this@MyApplication)
        }
    }
}
