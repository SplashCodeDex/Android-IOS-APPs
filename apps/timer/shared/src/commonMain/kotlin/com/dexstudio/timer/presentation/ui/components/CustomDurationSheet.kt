package com.dexstudio.timer.presentation.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.dexstudio.core.sharedui.designsystem.component.DeXBottomSheet
import com.dexstudio.core.sharedui.designsystem.component.DeXDurationDigits
import com.dexstudio.core.sharedui.designsystem.component.DeXTimePickerDialer
import com.dexstudio.core.sharedui.designsystem.component.PrimaryCTA
import com.dexstudio.core.sharedui.designsystem.theme.DeXStudioTheme
import com.dexstudio.core.sharedui.designsystem.token.AppSpacing

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomDurationSheet(
    digits: DeXDurationDigits,
    label: String,
    onLabelChange: (String) -> Unit,
    onDigitClick: (String) -> Unit,
    onBackspaceClick: () -> Unit,
    onClearClick: () -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    DeXBottomSheet(
        onDismissRequest = onDismiss,
        title = "Custom Duration",
        subtitle = "Dial hours, minutes, and seconds to save a new focus preset.",
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.m),
        ) {
            OutlinedTextField(
                value = label,
                onValueChange = onLabelChange,
                singleLine = true,
                label = { Text("Preset Label (optional)") },
                placeholder = { Text("e.g., Reading, Workout") },
                shape = DeXStudioTheme.appShapes.standard,
                modifier = Modifier.fillMaxWidth(),
            )

            DeXTimePickerDialer(
                digits = digits,
                onDigitClick = onDigitClick,
                onBackspaceClick = onBackspaceClick,
                onClearClick = onClearClick,
            )

            PrimaryCTA(
                text = if (digits.totalSeconds > 0L) {
                    "Save ${DeXDurationDigits.formatSeconds(digits.totalSeconds)} Preset"
                } else {
                    "Enter a Duration"
                },
                onClick = {
                    if (digits.totalSeconds > 0L) onConfirm()
                },
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}
