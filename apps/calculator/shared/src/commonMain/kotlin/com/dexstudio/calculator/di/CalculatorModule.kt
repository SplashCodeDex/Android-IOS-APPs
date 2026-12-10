package com.dexstudio.calculator.di

import com.dexstudio.calculator.domain.CalculateResultUseCase
import com.dexstudio.calculator.presentation.viewmodel.CalculatorViewModel
import com.dexstudio.core.shareddata.di.coreModule
import com.dexstudio.core.sharedpreferences.di.sharedPreferencesModule
import org.koin.core.context.startKoin
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.KoinAppDeclaration
import org.koin.dsl.module
import org.koin.mp.KoinPlatform

val calculatorModule = module {
    factory { CalculateResultUseCase() }
    viewModel { CalculatorViewModel(get()) }
}

fun initCalculatorKoin(
    platformModules: List<Module> = emptyList(),
    appDeclaration: KoinAppDeclaration = {},
) {
    if (KoinPlatform.getKoinOrNull() != null) return
    startKoin {
        appDeclaration()
        modules(listOf(coreModule, sharedPreferencesModule, calculatorModule) + platformModules)
    }
}
