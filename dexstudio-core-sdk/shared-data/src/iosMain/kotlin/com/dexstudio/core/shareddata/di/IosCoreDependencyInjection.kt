package com.dexstudio.core.shareddata.di

import androidx.room3.Room
import androidx.room3.RoomDatabase
import com.dexstudio.core.shareddata.db.AppDatabase
import kotlinx.cinterop.ExperimentalForeignApi
import org.koin.dsl.module
import platform.Foundation.NSDocumentDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSUserDomainMask

fun iosCoreModule() = module {
    single<RoomDatabase.Builder<AppDatabase>> {
        val dbFilePath = documentDirectory() + "/app.db"
        Room.databaseBuilder<AppDatabase>(name = dbFilePath)
    }
}

@OptIn(ExperimentalForeignApi::class)
private fun documentDirectory(): String {
    val documentDirectory = NSFileManager.defaultManager.URLForDirectory(
        directory = NSDocumentDirectory,
        inDomain = NSUserDomainMask,
        appropriateForURL = null,
        create = false,
        error = null,
    )
    return requireNotNull(documentDirectory?.path)
}
