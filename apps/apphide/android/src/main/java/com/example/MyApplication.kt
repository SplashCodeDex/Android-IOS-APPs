package com.example

import android.app.Application
import com.dexstudio.apphide.di.initAppHideKoin
import com.dexstudio.core.shareddata.di.androidCoreModule
import org.koin.android.ext.koin.androidContext

class MyApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        initAppHideKoin(
            platformModules = listOf(androidCoreModule(this@MyApplication)),
        ) {
            androidContext(this@MyApplication)
        }
    }
}
