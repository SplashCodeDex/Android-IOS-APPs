package com.dexstudio.core.sharedplatform.notification

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class DesktopLocalNotificationScheduler(
    private val onDeliver: (LocalNotificationRequest) -> Unit = { request ->
        println("[DeXStudio Notification] ${request.title}: ${request.body}")
    },
) : LocalNotificationScheduler {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val pendingJobs = mutableMapOf<String, Job>()

    override suspend fun schedule(request: LocalNotificationRequest): Boolean {
        pendingJobs.remove(request.id)?.cancel()
        if (request.delayMillis <= 0L) {
            onDeliver(request)
            return true
        }
        val job = scope.launch {
            delay(request.delayMillis)
            onDeliver(request)
            pendingJobs.remove(request.id)
        }
        pendingJobs[request.id] = job
        return true
    }

    override suspend fun cancel(id: String) {
        pendingJobs.remove(id)?.cancel()
    }

    override suspend fun cancelAll() {
        pendingJobs.values.forEach { it.cancel() }
        pendingJobs.clear()
    }
}
