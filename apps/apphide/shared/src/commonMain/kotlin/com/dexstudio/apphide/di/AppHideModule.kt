package com.dexstudio.apphide.di

import com.dexstudio.apphide.domain.ValidatePinUseCase
import com.dexstudio.apphide.presentation.viewmodel.VaultLoginViewModel
import com.dexstudio.core.shareddata.di.coreModule
import org.koin.core.context.startKoin
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.KoinAppDeclaration
import org.koin.dsl.module
import org.koin.mp.KoinPlatform

val appHideModule = module {
    factory { ValidatePinUseCase() }
    viewModel { VaultLoginViewModel(get(), get()) }
}

fun initAppHideKoin(
    platformModules: List<Module> = emptyList(),
    appDeclaration: KoinAppDeclaration = {},
) {
    if (KoinPlatform.getKoinOrNull() != null) return
    startKoin {
        appDeclaration()
        modules(listOf(coreModule, appHideModule) + platformModules)
    }
}
