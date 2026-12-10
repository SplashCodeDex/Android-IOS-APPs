package com.dexstudio.core.sharedui.designsystem.theme

import androidx.compose.ui.graphics.Color
import com.dexstudio.core.sharedui.designsystem.token.DarkAppColorScheme
import com.dexstudio.core.sharedui.designsystem.token.LightAppColorScheme
import kotlin.test.Test
import kotlin.test.assertEquals

class BrandThemeConfigTest {

    @Test
    fun defaultConfigPreservesBasePalettes() {
        val light = BrandThemeConfig.Default.lightColors.applyTo(LightAppColorScheme)
        val dark = BrandThemeConfig.Default.darkColors.applyTo(DarkAppColorScheme)

        assertEquals(LightAppColorScheme, light)
        assertEquals(DarkAppColorScheme, dark)
    }

    @Test
    fun customAccentOverridesPrimaryAndFocusRingOnly() {
        val emerald = Color(0xFF10B981)
        val config = BrandThemeConfig(
            lightColors = BrandColorOverrides(primaryAction = emerald),
        )
        val themed = config.lightColors.applyTo(LightAppColorScheme)

        assertEquals(emerald, themed.primaryAction)
        assertEquals(emerald, themed.focusRing)
        assertEquals(LightAppColorScheme.background, themed.background)
        assertEquals(LightAppColorScheme.surfaceDefault, themed.surfaceDefault)
    }
}
