package com.dexstudio.apphide.presentation.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import com.dexstudio.core.sharedui.designsystem.component.GlassNavigation
import com.dexstudio.core.sharedui.designsystem.component.PrimaryCTA
import com.dexstudio.core.sharedui.designsystem.theme.DeXStudioTheme
import com.dexstudio.core.sharedui.designsystem.token.AppSpacing

@Composable
fun VaultHomeScreen(
    engineStatus: String,
    onLockVault: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(DeXStudioTheme.appColors.background),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        GlassNavigation(title = "AppHide Vault")

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(AppSpacing.l),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = "Vault Unlocked",
                style = DeXStudioTheme.textStyles.sectionHeading,
                color = DeXStudioTheme.appColors.textPrimary,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(AppSpacing.m))

            Text(
                text = engineStatus,
                style = DeXStudioTheme.textStyles.body,
                color = DeXStudioTheme.appColors.textSecondary,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(AppSpacing.xl))

            PrimaryCTA(
                text = "Lock Vault",
                onClick = onLockVault,
            )
        }
    }
}
