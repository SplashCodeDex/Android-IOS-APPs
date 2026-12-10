package com.dexstudio.core.sharedplatform.di

import android.content.Context
import com.dexstudio.core.sharedplatform.haptics.AndroidHapticFeedbackController
import com.dexstudio.core.sharedplatform.haptics.HapticFeedbackController
import com.dexstudio.core.sharedplatform.notification.AndroidLocalNotificationScheduler
import com.dexstudio.core.sharedplatform.notification.LocalNotificationScheduler
import com.dexstudio.core.sharedplatform.share.AndroidShareController
import com.dexstudio.core.sharedplatform.share.ShareController
import com.dexstudio.core.sharedplatform.sound.AndroidSoundFeedbackPlayer
import com.dexstudio.core.sharedplatform.sound.SoundFeedbackPlayer
import org.koin.dsl.module

fun androidPlatformModule(context: Context) = module {
    val appContext = context.applicationContext
    single<HapticFeedbackController> { AndroidHapticFeedbackController(appContext) }
    single<SoundFeedbackPlayer> { AndroidSoundFeedbackPlayer(appContext) }
    single<ShareController> { AndroidShareController(appContext) }
    single<LocalNotificationScheduler> { AndroidLocalNotificationScheduler(appContext) }
}
