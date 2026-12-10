package com.dexstudio.core.sharedplatform.notification

import platform.UserNotifications.UNMutableNotificationContent
import platform.UserNotifications.UNNotificationRequest
import platform.UserNotifications.UNNotificationSound
import platform.UserNotifications.UNTimeIntervalNotificationTrigger
import platform.UserNotifications.UNUserNotificationCenter

class IosLocalNotificationScheduler : LocalNotificationScheduler {

    override suspend fun schedule(request: LocalNotificationRequest): Boolean {
        val content = UNMutableNotificationContent().apply {
            setTitle(request.title)
            setBody(request.body)
            setSound(UNNotificationSound.defaultSound())
        }
        val trigger = if (request.delayMillis > 0L) {
            val seconds = (request.delayMillis / 1000.0).coerceAtLeast(1.0)
            UNTimeIntervalNotificationTrigger.triggerWithTimeInterval(
                timeInterval = seconds,
                repeats = false,
            )
        } else {
            null
        }
        val notificationRequest = UNNotificationRequest.requestWithIdentifier(
            identifier = request.id,
            content = content,
            trigger = trigger,
        )
        UNUserNotificationCenter.currentNotificationCenter()
            .addNotificationRequest(notificationRequest, withCompletionHandler = null)
        return true
    }

    override suspend fun cancel(id: String) {
        UNUserNotificationCenter.currentNotificationCenter()
            .removePendingNotificationRequestsWithIdentifiers(listOf(id))
    }

    override suspend fun cancelAll() {
        UNUserNotificationCenter.currentNotificationCenter()
            .removeAllPendingNotificationRequests()
    }
}
