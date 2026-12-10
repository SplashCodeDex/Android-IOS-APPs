package com.example.apptwo

import android.app.Application
import com.dexstudio.calculator.di.initCalculatorKoin
import com.dexstudio.core.shareddata.di.androidCoreModule
import com.dexstudio.core.sharedplatform.di.androidPlatformModule
import com.dexstudio.core.sharedpreferences.di.androidPreferencesModule
import org.koin.android.ext.koin.androidContext

class CalculatorApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        initCalculatorKoin(
            platformModules = listOf(
                androidCoreModule(this@CalculatorApplication),
                androidPreferencesModule(
                    context = this@CalculatorApplication,
                    fileName = "calculator.preferences_pb",
                ),
                androidPlatformModule(this@CalculatorApplication),
            ),
        ) {
            androidContext(this@CalculatorApplication)
        }
    }
}
