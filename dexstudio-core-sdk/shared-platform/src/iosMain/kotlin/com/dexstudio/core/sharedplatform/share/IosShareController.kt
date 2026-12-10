package com.dexstudio.core.sharedplatform.share

import platform.UIKit.UIActivityViewController
import platform.UIKit.UIApplication
import platform.UIKit.UIWindow
import platform.UIKit.UIWindowScene
import platform.darwin.dispatch_async
import platform.darwin.dispatch_get_main_queue

class IosShareController : ShareController {

    override fun shareText(title: String, text: String) {
        val sharePayload = if (title.isBlank()) text else "$title\n$text"
        dispatch_async(dispatch_get_main_queue()) {
            val rootController = UIApplication.sharedApplication.connectedScenes
                .filterIsInstance<UIWindowScene>()
                .flatMap { scene -> scene.windows.filterIsInstance<UIWindow>() }
                .firstOrNull { window -> window.isKeyWindow() }
                ?.rootViewController
                ?: return@dispatch_async

            val activityController = UIActivityViewController(
                activityItems = listOf(sharePayload),
                applicationActivities = null,
            )
            rootController.presentViewController(
                viewControllerToPresent = activityController,
                animated = true,
                completion = null,
            )
        }
    }
}
