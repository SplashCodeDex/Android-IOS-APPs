package com.dexstudio.core.sharedpreferences.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.FileStorage
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.PreferencesFileSerializer
import com.dexstudio.core.sharedpreferences.DEFAULT_PREFERENCES_FILE_NAME
import com.dexstudio.core.sharedpreferences.createPreferencesDataStore
import org.koin.dsl.module

fun androidPreferencesModule(
    context: Context,
    fileName: String = DEFAULT_PREFERENCES_FILE_NAME,
) = module {
    single<DataStore<Preferences>> {
        val appContext = context.applicationContext
        createPreferencesDataStore(
            storage = FileStorage(
                serializer = PreferencesFileSerializer,
                produceFile = { appContext.filesDir.resolve(fileName) },
            ),
        )
    }
}
