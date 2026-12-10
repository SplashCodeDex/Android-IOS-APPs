package com.dexstudio.core.sharedplatform.di

import com.dexstudio.core.sharedplatform.haptics.DesktopHapticFeedbackController
import com.dexstudio.core.sharedplatform.haptics.HapticFeedbackController
import com.dexstudio.core.sharedplatform.notification.DesktopLocalNotificationScheduler
import com.dexstudio.core.sharedplatform.notification.LocalNotificationScheduler
import com.dexstudio.core.sharedplatform.share.DesktopShareController
import com.dexstudio.core.sharedplatform.share.ShareController
import com.dexstudio.core.sharedplatform.sound.DesktopSoundFeedbackPlayer
import com.dexstudio.core.sharedplatform.sound.SoundFeedbackPlayer
import org.koin.dsl.module

fun desktopPlatformModule() = module {
    single<HapticFeedbackController> { DesktopHapticFeedbackController() }
    single<SoundFeedbackPlayer> { DesktopSoundFeedbackPlayer() }
    single<ShareController> { DesktopShareController() }
    single<LocalNotificationScheduler> { DesktopLocalNotificationScheduler() }
}
