package com.dexstudio.timer.di

import com.dexstudio.core.shareddata.di.coreModule
import com.dexstudio.core.sharedpreferences.di.sharedPreferencesModule
import com.dexstudio.timer.domain.DataStoreTimerPreferencesRepository
import com.dexstudio.timer.domain.TimerPreferencesRepository
import com.dexstudio.timer.presentation.viewmodel.TimerViewModel
import org.koin.core.context.startKoin
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.KoinAppDeclaration
import org.koin.dsl.module
import org.koin.mp.KoinPlatform

val timerModule = module {
    single<TimerPreferencesRepository> { DataStoreTimerPreferencesRepository(get()) }
    viewModel { TimerViewModel(get(), get(), get(), get(), get()) }
}

fun initTimerKoin(
    platformModules: List<Module> = emptyList(),
    appDeclaration: KoinAppDeclaration = {},
) {
    if (KoinPlatform.getKoinOrNull() != null) return
    startKoin {
        appDeclaration()
        modules(listOf(coreModule, sharedPreferencesModule, timerModule) + platformModules)
    }
}
