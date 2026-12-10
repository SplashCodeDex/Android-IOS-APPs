package com.dexstudio.core.sharedpreferences

import androidx.datastore.core.DataStore
import androidx.datastore.core.DataStoreFactory
import androidx.datastore.core.Storage
import androidx.datastore.preferences.core.Preferences

const val DEFAULT_PREFERENCES_FILE_NAME = "dexstudio_app.preferences_pb"

fun createPreferencesDataStore(storage: Storage<Preferences>): DataStore<Preferences> =
    DataStoreFactory.create(storage = storage)
