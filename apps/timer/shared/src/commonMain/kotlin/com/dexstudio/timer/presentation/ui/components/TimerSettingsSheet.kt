package com.dexstudio.timer.presentation.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.dexstudio.core.sharedui.designsystem.component.DeXBottomSheet
import com.dexstudio.core.sharedui.designsystem.component.DeXSettingsActionRow
import com.dexstudio.core.sharedui.designsystem.component.DeXSettingsDivider
import com.dexstudio.core.sharedui.designsystem.component.DeXSettingsSection
import com.dexstudio.core.sharedui.designsystem.component.DeXSettingsToggleRow
import com.dexstudio.core.sharedui.designsystem.token.AppSpacing
import com.dexstudio.timer.domain.TimerState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimerSettingsSheet(
    state: TimerState,
    onToggleHaptics: (Boolean) -> Unit,
    onToggleSound: (Boolean) -> Unit,
    onToggleNotifications: (Boolean) -> Unit,
    onShareSummary: () -> Unit,
    onRestorePresets: () -> Unit,
    onDismiss: () -> Unit,
) {
    DeXBottomSheet(
        onDismissRequest = onDismiss,
        title = "Focus Settings",
        subtitle = "Preferences sync via DataStore across restarts.",
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.m),
        ) {
            DeXSettingsSection(title = "Feedback & Alerts") {
                DeXSettingsToggleRow(
                    title = "Haptic Feedback",
                    subtitle = "Tactile taps on controls and completion",
                    checked = state.hapticsEnabled,
                    onCheckedChange = onToggleHaptics,
                )
                DeXSettingsDivider()
                DeXSettingsToggleRow(
                    title = "Sound Effects",
                    subtitle = "Key clicks and completion alert chime",
                    checked = state.soundEnabled,
                    onCheckedChange = onToggleSound,
                )
                DeXSettingsDivider()
                DeXSettingsToggleRow(
                    title = "Completion Notification",
                    subtitle = "Schedule local alert when focus finishes",
                    checked = state.notificationsEnabled,
                    onCheckedChange = onToggleNotifications,
                )
            }

            DeXSettingsSection(title = "Session & Presets") {
                DeXSettingsActionRow(
                    title = "Share Focus Progress",
                    subtitle = "Share your completed sessions count",
                    trailingText = "${state.completedSessions}",
                    onClick = onShareSummary,
                )
                DeXSettingsDivider()
                DeXSettingsActionRow(
                    title = "Restore Default Presets",
                    subtitle = "Reset preset list to 1m, 5m, 15m, 25m, 45m",
                    destructive = true,
                    onClick = onRestorePresets,
                )
            }
        }
    }
}
