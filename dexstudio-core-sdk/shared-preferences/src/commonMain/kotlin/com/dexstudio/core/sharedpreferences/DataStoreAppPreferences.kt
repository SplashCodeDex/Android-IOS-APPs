package com.dexstudio.core.sharedpreferences

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class DataStoreAppPreferences(
    private val dataStore: DataStore<Preferences>,
) : AppPreferences {

    override fun observeBoolean(key: String, defaultValue: Boolean): Flow<Boolean> {
        val prefKey = booleanPreferencesKey(key)
        return dataStore.data.map { prefs -> prefs[prefKey] ?: defaultValue }
    }

    override suspend fun setBoolean(key: String, value: Boolean) {
        dataStore.edit { prefs -> prefs[booleanPreferencesKey(key)] = value }
    }

    override fun observeInt(key: String, defaultValue: Int): Flow<Int> {
        val prefKey = intPreferencesKey(key)
        return dataStore.data.map { prefs -> prefs[prefKey] ?: defaultValue }
    }

    override suspend fun setInt(key: String, value: Int) {
        dataStore.edit { prefs -> prefs[intPreferencesKey(key)] = value }
    }

    override fun observeLong(key: String, defaultValue: Long): Flow<Long> {
        val prefKey = longPreferencesKey(key)
        return dataStore.data.map { prefs -> prefs[prefKey] ?: defaultValue }
    }

    override suspend fun setLong(key: String, value: Long) {
        dataStore.edit { prefs -> prefs[longPreferencesKey(key)] = value }
    }

    override fun observeFloat(key: String, defaultValue: Float): Flow<Float> {
        val prefKey = floatPreferencesKey(key)
        return dataStore.data.map { prefs -> prefs[prefKey] ?: defaultValue }
    }

    override suspend fun setFloat(key: String, value: Float) {
        dataStore.edit { prefs -> prefs[floatPreferencesKey(key)] = value }
    }

    override fun observeString(key: String, defaultValue: String): Flow<String> {
        val prefKey = stringPreferencesKey(key)
        return dataStore.data.map { prefs -> prefs[prefKey] ?: defaultValue }
    }

    override suspend fun setString(key: String, value: String) {
        dataStore.edit { prefs -> prefs[stringPreferencesKey(key)] = value }
    }

    override suspend fun remove(key: String) {
        dataStore.edit { prefs ->
            prefs.remove(booleanPreferencesKey(key))
            prefs.remove(intPreferencesKey(key))
            prefs.remove(longPreferencesKey(key))
            prefs.remove(floatPreferencesKey(key))
            prefs.remove(stringPreferencesKey(key))
        }
    }

    override suspend fun clear() {
        dataStore.edit { prefs -> prefs.clear() }
    }
}
