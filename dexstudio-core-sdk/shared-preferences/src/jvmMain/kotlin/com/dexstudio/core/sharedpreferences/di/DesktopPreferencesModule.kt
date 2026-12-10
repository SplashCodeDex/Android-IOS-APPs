package com.dexstudio.core.sharedpreferences.di

import androidx.datastore.core.DataStore
import androidx.datastore.core.FileStorage
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.PreferencesFileSerializer
import com.dexstudio.core.sharedpreferences.DEFAULT_PREFERENCES_FILE_NAME
import com.dexstudio.core.sharedpreferences.createPreferencesDataStore
import org.koin.dsl.module
import java.io.File

fun desktopPreferencesModule(
    appName: String,
    fileName: String = DEFAULT_PREFERENCES_FILE_NAME,
) = module {
    single<DataStore<Preferences>> {
        val appDir = File(System.getProperty("user.home"), ".dexstudio/$appName")
        appDir.mkdirs()
        createPreferencesDataStore(
            storage = FileStorage(
                serializer = PreferencesFileSerializer,
                produceFile = { File(appDir, fileName) },
            ),
        )
    }
}
