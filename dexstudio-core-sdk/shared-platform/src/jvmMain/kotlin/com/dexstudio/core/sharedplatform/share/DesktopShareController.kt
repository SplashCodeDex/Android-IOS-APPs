package com.dexstudio.core.sharedplatform.share

import java.awt.HeadlessException
import java.awt.Toolkit
import java.awt.datatransfer.StringSelection

class DesktopShareController : ShareController {

    override fun shareText(title: String, text: String) {
        try {
            val clipboard = Toolkit.getDefaultToolkit().systemClipboard
            clipboard.setContents(StringSelection(text), null)
        } catch (_: HeadlessException) {
            // Safe no-op in headless CI environments.
        }
    }
}
