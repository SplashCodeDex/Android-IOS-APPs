package com.dexstudio.core.sharedplatform.notification

data class LocalNotificationRequest(
    val id: String,
    val title: String,
    val body: String,
    val delayMillis: Long = 0L,
)

interface LocalNotificationScheduler {
    suspend fun schedule(request: LocalNotificationRequest): Boolean
    suspend fun cancel(id: String)
    suspend fun cancelAll()
}
