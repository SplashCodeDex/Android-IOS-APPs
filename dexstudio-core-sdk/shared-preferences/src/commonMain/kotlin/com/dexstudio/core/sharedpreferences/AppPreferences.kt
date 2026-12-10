package com.dexstudio.core.sharedpreferences

import kotlinx.coroutines.flow.Flow

/**
 * Platform-agnostic key-value preferences contract shared by all DeXStudio apps.
 *
 * Implementations back this with Jetpack DataStore Preferences on Android, iOS, and Desktop,
 * while tests can swap in [com.dexstudio.core.sharedpreferences.testing.InMemoryAppPreferences].
 */
interface AppPreferences {
    fun observeBoolean(key: String, defaultValue: Boolean = false): Flow<Boolean>
    suspend fun setBoolean(key: String, value: Boolean)

    fun observeInt(key: String, defaultValue: Int = 0): Flow<Int>
    suspend fun setInt(key: String, value: Int)

    fun observeLong(key: String, defaultValue: Long = 0L): Flow<Long>
    suspend fun setLong(key: String, value: Long)

    fun observeFloat(key: String, defaultValue: Float = 0f): Flow<Float>
    suspend fun setFloat(key: String, value: Float)

    fun observeString(key: String, defaultValue: String = ""): Flow<String>
    suspend fun setString(key: String, value: String)

    suspend fun remove(key: String)
    suspend fun clear()
}
