package com.dexstudio.core.sharedpreferences.di

import com.dexstudio.core.sharedpreferences.AppPreferences
import com.dexstudio.core.sharedpreferences.DataStoreAppPreferences
import org.koin.dsl.module

val sharedPreferencesModule = module {
    single<AppPreferences> { DataStoreAppPreferences(get()) }
}
