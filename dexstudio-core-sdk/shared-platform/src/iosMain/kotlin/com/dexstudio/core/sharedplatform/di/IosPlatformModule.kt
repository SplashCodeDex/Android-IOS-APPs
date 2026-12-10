package com.dexstudio.core.sharedplatform.di

import com.dexstudio.core.sharedplatform.haptics.HapticFeedbackController
import com.dexstudio.core.sharedplatform.haptics.IosHapticFeedbackController
import com.dexstudio.core.sharedplatform.notification.IosLocalNotificationScheduler
import com.dexstudio.core.sharedplatform.notification.LocalNotificationScheduler
import com.dexstudio.core.sharedplatform.share.IosShareController
import com.dexstudio.core.sharedplatform.share.ShareController
import com.dexstudio.core.sharedplatform.sound.IosSoundFeedbackPlayer
import com.dexstudio.core.sharedplatform.sound.SoundFeedbackPlayer
import org.koin.dsl.module

fun iosPlatformModule() = module {
    single<HapticFeedbackController> { IosHapticFeedbackController() }
    single<SoundFeedbackPlayer> { IosSoundFeedbackPlayer() }
    single<ShareController> { IosShareController() }
    single<LocalNotificationScheduler> { IosLocalNotificationScheduler() }
}
