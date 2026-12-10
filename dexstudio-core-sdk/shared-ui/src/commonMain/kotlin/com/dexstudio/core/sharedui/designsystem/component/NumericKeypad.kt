package com.dexstudio.core.sharedui.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.dexstudio.core.sharedui.designsystem.theme.DeXStudioTheme
import com.dexstudio.core.sharedui.designsystem.token.AppSpacing
import com.dexstudio.core.sharedui.util.pressScale

/**
 * Theme-aware 3x4 numeric keypad shared by Timer, Clock, Fake Call dialer, and utility apps.
 */
@Composable
fun DeXNumericKeypad(
    onDigitClick: (String) -> Unit,
    onBackspaceClick: () -> Unit,
    modifier: Modifier = Modifier,
    auxiliaryLabel: String? = null,
    onAuxiliaryClick: (() -> Unit)? = null,
    buttonSize: Dp = 68.dp,
    keyContainerColor: Color = DeXStudioTheme.appColors.background,
    keyContentColor: Color = DeXStudioTheme.appColors.textPrimary,
) {
    val rows = listOf(
        listOf("1", "2", "3"),
        listOf("4", "5", "6"),
        listOf("7", "8", "9"),
        listOf(AUX_KEY_TOKEN, "0", BACKSPACE_TOKEN),
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.sp14),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        rows.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.l),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Spacer(modifier = Modifier.weight(1f))
                row.forEach { token ->
                    when (token) {
                        AUX_KEY_TOKEN -> {
                            if (auxiliaryLabel != null && onAuxiliaryClick != null) {
                                KeypadCircleKey(
                                    label = auxiliaryLabel,
                                    size = buttonSize,
                                    containerColor = DeXStudioTheme.appColors.primaryAction.copy(alpha = 0.12f),
                                    contentColor = DeXStudioTheme.appColors.primaryAction,
                                    onClick = onAuxiliaryClick,
                                )
                            } else {
                                Box(modifier = Modifier.size(buttonSize))
                            }
                        }
                        BACKSPACE_TOKEN -> {
                            KeypadCircleKey(
                                label = "⌫",
                                size = buttonSize,
                                containerColor = Color.Transparent,
                                contentColor = DeXStudioTheme.appColors.textSecondary,
                                onClick = onBackspaceClick,
                            )
                        }
                        else -> {
                            KeypadCircleKey(
                                label = token,
                                size = buttonSize,
                                containerColor = keyContainerColor,
                                contentColor = keyContentColor,
                                onClick = { onDigitClick(token) },
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun KeypadCircleKey(
    label: String,
    size: Dp,
    containerColor: Color,
    contentColor: Color,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(size)
            .background(color = containerColor, shape = CircleShape)
            .pressScale(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = DeXStudioTheme.textStyles.tileHeading,
            color = contentColor,
            textAlign = TextAlign.Center,
        )
    }
}

private const val AUX_KEY_TOKEN = "__AUX__"
private const val BACKSPACE_TOKEN = "__BACKSPACE__"
