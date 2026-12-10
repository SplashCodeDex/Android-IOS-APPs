package com.dexstudio.timer.theme

import androidx.compose.ui.graphics.Color
import com.dexstudio.core.sharedui.designsystem.theme.BrandColorOverrides
import com.dexstudio.core.sharedui.designsystem.theme.BrandThemeConfig

val TimerAccent = Color(0xFFFF6B00)

val TimerBrandTheme = BrandThemeConfig(
    lightColors = BrandColorOverrides(
        primaryAction = TimerAccent,
        link = TimerAccent,
        focusRing = TimerAccent,
    ),
    darkColors = BrandColorOverrides(
        primaryAction = TimerAccent,
        link = TimerAccent,
        focusRing = TimerAccent,
    ),
)
