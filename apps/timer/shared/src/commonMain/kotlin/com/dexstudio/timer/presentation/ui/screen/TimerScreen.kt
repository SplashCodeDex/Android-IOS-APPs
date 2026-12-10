package com.dexstudio.timer.presentation.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.dexstudio.core.sharedui.designsystem.theme.DeXStudioTheme
import com.dexstudio.core.sharedui.designsystem.token.AppSpacing
import com.dexstudio.core.sharedui.util.pressScale
import com.dexstudio.timer.domain.TimerAction
import com.dexstudio.timer.domain.TimerState
import com.dexstudio.timer.presentation.ui.components.CustomDurationSheet
import com.dexstudio.timer.presentation.ui.components.PresetChipGrid
import com.dexstudio.timer.presentation.ui.components.TimerControlsBar
import com.dexstudio.timer.presentation.ui.components.TimerProgressRing
import com.dexstudio.timer.presentation.ui.components.TimerSettingsSheet

@Composable
fun TimerScreen(
    state: TimerState,
    onAction: (TimerAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = DeXStudioTheme.appColors.background,
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
                .padding(horizontal = AppSpacing.l, vertical = AppSpacing.m),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            TimerTopHeader(
                title = state.title,
                completedSessions = state.completedSessions,
                onOpenSettings = { onAction(TimerAction.OpenSettings) },
            )

            Spacer(modifier = Modifier.weight(0.5f))

            TimerProgressRing(
                formattedRemaining = state.formattedRemaining,
                activeLabel = state.activeLabel,
                progress = state.progress,
                status = state.status,
            )

            Spacer(modifier = Modifier.weight(0.6f))

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.l),
            ) {
                PresetChipGrid(
                    presets = state.presets,
                    selectedPresetId = state.selectedPresetId,
                    onSelectPreset = { onAction(TimerAction.SelectPreset(it)) },
                    onDeletePreset = { onAction(TimerAction.DeletePreset(it)) },
                    onOpenCustomSheet = { onAction(TimerAction.OpenCustomDurationSheet) },
                    onRestoreDefaults = { onAction(TimerAction.RestoreDefaultPresets) },
                )

                TimerControlsBar(
                    status = state.status,
                    canReset = state.canReset,
                    onToggleStartPause = { onAction(TimerAction.ToggleStartPause) },
                    onReset = { onAction(TimerAction.Reset) },
                    onAddMinute = { onAction(TimerAction.AddMinute) },
                )
            }
        }
    }

    if (state.showCustomDurationSheet) {
        CustomDurationSheet(
            digits = state.customDigits,
            label = state.customLabel,
            onLabelChange = { onAction(TimerAction.CustomLabelChanged(it)) },
            onDigitClick = { onAction(TimerAction.CustomDigitPressed(it)) },
            onBackspaceClick = { onAction(TimerAction.CustomBackspacePressed) },
            onClearClick = { onAction(TimerAction.CustomClearPressed) },
            onConfirm = { onAction(TimerAction.ConfirmCustomDuration) },
            onDismiss = { onAction(TimerAction.DismissCustomDurationSheet) },
        )
    }

    if (state.showSettingsSheet) {
        TimerSettingsSheet(
            state = state,
            onToggleHaptics = { onAction(TimerAction.ToggleHaptics(it)) },
            onToggleSound = { onAction(TimerAction.ToggleSound(it)) },
            onToggleNotifications = { onAction(TimerAction.ToggleNotifications(it)) },
            onShareSummary = { onAction(TimerAction.ShareSummary) },
            onRestorePresets = { onAction(TimerAction.RestoreDefaultPresets) },
            onDismiss = { onAction(TimerAction.DismissSettings) },
        )
    }
}

@Composable
private fun TimerTopHeader(
    title: String,
    completedSessions: Int,
    onOpenSettings: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column {
            Text(
                text = title,
                style = DeXStudioTheme.textStyles.cardTitle,
                color = DeXStudioTheme.appColors.textPrimary,
            )
            Text(
                text = "$completedSessions completed today",
                style = DeXStudioTheme.textStyles.micro,
                color = DeXStudioTheme.appColors.textSecondary,
            )
        }

        Box(
            modifier = Modifier
                .size(44.dp)
                .background(
                    color = DeXStudioTheme.appColors.surfaceDefault,
                    shape = CircleShape,
                )
                .pressScale(onClick = onOpenSettings),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "⚙",
                style = DeXStudioTheme.textStyles.subHeading,
                color = DeXStudioTheme.appColors.textPrimary,
            )
        }
    }
}
