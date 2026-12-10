package com.dexstudio.core.sharedplatform.notification

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class AndroidLocalNotificationScheduler(
    context: Context,
    private val channelId: String = DEFAULT_CHANNEL_ID,
    private val channelName: String = DEFAULT_CHANNEL_NAME,
) : LocalNotificationScheduler {

    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val pendingJobs = mutableMapOf<String, Job>()

    override suspend fun schedule(request: LocalNotificationRequest): Boolean {
        val manager = appContext.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            ?: return false
        ensureChannel(manager)
        pendingJobs.remove(request.id)?.cancel()

        if (request.delayMillis <= 0L) {
            return postNow(manager, request)
        }

        val job = scope.launch {
            delay(request.delayMillis)
            postNow(manager, request)
            pendingJobs.remove(request.id)
        }
        pendingJobs[request.id] = job
        return true
    }

    override suspend fun cancel(id: String) {
        pendingJobs.remove(id)?.cancel()
        val manager = appContext.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
        manager?.cancel(id.hashCode())
    }

    override suspend fun cancelAll() {
        pendingJobs.values.forEach { it.cancel() }
        pendingJobs.clear()
        val manager = appContext.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
        manager?.cancelAll()
    }

    private fun ensureChannel(manager: NotificationManager) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
            manager.getNotificationChannel(channelId) == null
        ) {
            val channel = NotificationChannel(
                channelId,
                channelName,
                NotificationManager.IMPORTANCE_DEFAULT,
            )
            manager.createNotificationChannel(channel)
        }
    }

    @Suppress("DEPRECATION")
    private fun postNow(manager: NotificationManager, request: LocalNotificationRequest): Boolean {
        if (!manager.areNotificationsEnabled()) return false
        return try {
            val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                Notification.Builder(appContext, channelId)
            } else {
                Notification.Builder(appContext)
            }
            val notification = builder
                .setContentTitle(request.title)
                .setContentText(request.body)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setAutoCancel(true)
                .build()
            manager.notify(request.id.hashCode(), notification)
            true
        } catch (_: SecurityException) {
            false
        }
    }

    private companion object {
        const val DEFAULT_CHANNEL_ID = "dexstudio_alerts"
        const val DEFAULT_CHANNEL_NAME = "App Alerts"
    }
}
