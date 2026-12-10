package com.dexstudio.core.sharedpreferences.testing

import com.dexstudio.core.sharedpreferences.AppPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

/**
 * In-memory fake implementation of [AppPreferences] for fast KMP unit tests and Koin overrides.
 */
class InMemoryAppPreferences(
    initialValues: Map<String, Any> = emptyMap(),
) : AppPreferences {

    private val store = MutableStateFlow(initialValues)

    override fun observeBoolean(key: String, defaultValue: Boolean): Flow<Boolean> =
        store.map { it[key] as? Boolean ?: defaultValue }

    override suspend fun setBoolean(key: String, value: Boolean) {
        store.update { it + (key to value) }
    }

    override fun observeInt(key: String, defaultValue: Int): Flow<Int> =
        store.map { it[key] as? Int ?: defaultValue }

    override suspend fun setInt(key: String, value: Int) {
        store.update { it + (key to value) }
    }

    override fun observeLong(key: String, defaultValue: Long): Flow<Long> =
        store.map { it[key] as? Long ?: defaultValue }

    override suspend fun setLong(key: String, value: Long) {
        store.update { it + (key to value) }
    }

    override fun observeFloat(key: String, defaultValue: Float): Flow<Float> =
        store.map { it[key] as? Float ?: defaultValue }

    override suspend fun setFloat(key: String, value: Float) {
        store.update { it + (key to value) }
    }

    override fun observeString(key: String, defaultValue: String): Flow<String> =
        store.map { it[key] as? String ?: defaultValue }

    override suspend fun setString(key: String, value: String) {
        store.update { it + (key to value) }
    }

    override suspend fun remove(key: String) {
        store.update { it - key }
    }

    override suspend fun clear() {
        store.value = emptyMap()
    }
}
