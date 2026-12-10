package com.dexstudio.core.sharedui.designsystem.theme

import androidx.compose.ui.graphics.Color
import com.dexstudio.core.sharedui.designsystem.token.AppColorScheme
import com.dexstudio.core.sharedui.designsystem.token.AppShapes

/**
 * Per-app color overrides applied selectively on top of DeXStudio's default palette.
 *
 * Any property left null inherits the corresponding token from [AppColorScheme].
 */
data class BrandColorOverrides(
    val primaryAction: Color? = null,
    val onPrimaryAction: Color? = null,
    val secondaryAction: Color? = null,
    val background: Color? = null,
    val onBackground: Color? = null,
    val surfaceDefault: Color? = null,
    val onSurface: Color? = null,
    val link: Color? = null,
    val focusRing: Color? = null,
    val error: Color? = null,
    val onError: Color? = null,
) {
    fun applyTo(base: AppColorScheme): AppColorScheme = base.copy(
        primaryAction = primaryAction ?: base.primaryAction,
        onPrimaryAction = onPrimaryAction ?: base.onPrimaryAction,
        secondaryAction = secondaryAction ?: base.secondaryAction,
        background = background ?: base.background,
        onBackground = onBackground ?: base.onBackground,
        surfaceDefault = surfaceDefault ?: base.surfaceDefault,
        onSurface = onSurface ?: base.onSurface,
        link = link ?: base.link,
        focusRing = focusRing ?: primaryAction ?: base.focusRing,
        error = error ?: base.error,
        onError = onError ?: base.onError,
    )
}

/**
 * Brand configuration passed into [DeXStudioTheme] so each app in the portfolio
 * can customize its identity while reusing 100% of shared design tokens and components.
 */
data class BrandThemeConfig(
    val lightColors: BrandColorOverrides = BrandColorOverrides(),
    val darkColors: BrandColorOverrides = BrandColorOverrides(),
    val shapes: AppShapes = AppShapes(),
) {
    companion object {
        val Default = BrandThemeConfig()
    }
}
