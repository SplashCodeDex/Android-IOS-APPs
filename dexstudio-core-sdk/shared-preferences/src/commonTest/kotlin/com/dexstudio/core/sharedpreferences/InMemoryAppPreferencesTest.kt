package com.dexstudio.core.sharedpreferences

import com.dexstudio.core.sharedpreferences.testing.InMemoryAppPreferences
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class InMemoryAppPreferencesTest {

    @Test
    fun storesReadsRemovesAndClearsTypedValues() = runTest {
        val prefs = InMemoryAppPreferences()

        assertEquals(false, prefs.observeBoolean("haptics").first())
        assertEquals(42, prefs.observeInt("count", defaultValue = 42).first())

        prefs.setBoolean("haptics", true)
        prefs.setInt("count", 7)
        prefs.setLong("last_run", 1_700_000_000L)
        prefs.setFloat("volume", 0.75f)
        prefs.setString("theme", "dark")

        assertEquals(true, prefs.observeBoolean("haptics").first())
        assertEquals(7, prefs.observeInt("count").first())
        assertEquals(1_700_000_000L, prefs.observeLong("last_run").first())
        assertEquals(0.75f, prefs.observeFloat("volume").first())
        assertEquals("dark", prefs.observeString("theme").first())

        prefs.remove("theme")
        assertEquals("default", prefs.observeString("theme", defaultValue = "default").first())

        prefs.clear()
        assertEquals(false, prefs.observeBoolean("haptics").first())
        assertEquals(0, prefs.observeInt("count").first())
    }
}
