package com.dexstudio.apphide.presentation.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.dexstudio.apphide.presentation.ui.components.CustomNumpad
import com.dexstudio.apphide.presentation.ui.components.PinDotsIndicator
import com.dexstudio.apphide.presentation.viewmodel.VaultLoginAction
import com.dexstudio.apphide.presentation.viewmodel.VaultLoginState
import com.dexstudio.core.sharedui.designsystem.theme.DeXStudioTheme
import com.dexstudio.core.sharedui.designsystem.token.AppSpacing

@Composable
fun VaultLoginScreen(
    state: VaultLoginState,
    onAction: (VaultLoginAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
            .imePadding()
            .padding(vertical = 48.dp, horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(top = 64.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .background(Color(0xFF1C1C1E), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Text(text = "🔒", style = DeXStudioTheme.textStyles.tileHeading)
            }

            Spacer(modifier = Modifier.height(AppSpacing.l))

            Text(
                text = if (state.isError) "Incorrect PIN" else "Enter PIN",
                style = DeXStudioTheme.textStyles.sectionHeading,
                color = if (state.isError) DeXStudioTheme.appColors.error else Color.White,
            )

            Spacer(modifier = Modifier.height(AppSpacing.xl))

            PinDotsIndicator(
                pinLength = state.pin.length,
                maxLength = state.maxPinLength,
                isError = state.isError,
            )
        }

        CustomNumpad(
            onDigitClick = { digit -> onAction(VaultLoginAction.EnterDigit(digit)) },
            onBackspaceClick = { onAction(VaultLoginAction.Backspace) },
            modifier = Modifier.padding(bottom = 32.dp),
        )
    }
}
