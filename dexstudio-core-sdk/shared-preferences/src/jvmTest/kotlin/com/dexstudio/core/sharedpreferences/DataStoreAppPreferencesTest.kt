package com.dexstudio.core.sharedpreferences

import androidx.datastore.core.FileStorage
import androidx.datastore.preferences.core.PreferencesFileSerializer
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import java.io.File
import java.nio.file.Files
import kotlin.test.Test
import kotlin.test.assertEquals

class DataStoreAppPreferencesTest {

    @Test
    fun persistsValuesToDiskUsingDataStore130() = runTest {
        val tempDir = Files.createTempDirectory("dexstudio-prefs-test").toFile()
        try {
            val file = File(tempDir, "test.preferences_pb")
            val dataStore = createPreferencesDataStore(
                storage = FileStorage(
                    serializer = PreferencesFileSerializer,
                    produceFile = { file },
                ),
            )
            val prefs = DataStoreAppPreferences(dataStore)

            prefs.setString("app_mode", "calculator")
            prefs.setBoolean("sound_enabled", true)
            prefs.setInt("decimals", 4)

            assertEquals("calculator", prefs.observeString("app_mode").first())
            assertEquals(true, prefs.observeBoolean("sound_enabled").first())
            assertEquals(4, prefs.observeInt("decimals").first())

            prefs.remove("decimals")
            assertEquals(2, prefs.observeInt("decimals", defaultValue = 2).first())

            prefs.clear()
            assertEquals("", prefs.observeString("app_mode").first())
        } finally {
            tempDir.deleteRecursively()
        }
    }
}
