package com.dexstudio.timer.domain

data class TimerSettings(
    val hapticsEnabled: Boolean = true,
    val soundEnabled: Boolean = true,
    val notificationsEnabled: Boolean = true,
    val completedSessions: Int = 0,
)
