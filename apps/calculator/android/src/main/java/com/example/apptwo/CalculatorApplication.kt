package com.example.apptwo

import android.app.Application
import com.dexstudio.calculator.di.initCalculatorKoin
import com.dexstudio.core.shareddata.di.androidCoreModule
import org.koin.android.ext.koin.androidContext

class CalculatorApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        initCalculatorKoin(
            platformModules = listOf(androidCoreModule(this@CalculatorApplication)),
        ) {
            androidContext(this@CalculatorApplication)
        }
    }
}
