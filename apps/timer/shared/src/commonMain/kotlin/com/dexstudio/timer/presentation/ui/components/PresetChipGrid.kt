package com.dexstudio.timer.presentation.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.dexstudio.core.sharedui.designsystem.component.DeXDurationDigits
import com.dexstudio.core.sharedui.designsystem.component.DeXEmptyState
import com.dexstudio.core.sharedui.designsystem.theme.DeXStudioTheme
import com.dexstudio.core.sharedui.designsystem.token.AppSpacing
import com.dexstudio.core.sharedui.util.pressScale
import com.dexstudio.timer.domain.TimerPreset

@Composable
fun PresetChipGrid(
    presets: List<TimerPreset>,
    selectedPresetId: String?,
    onSelectPreset: (String) -> Unit,
    onDeletePreset: (String) -> Unit,
    onOpenCustomSheet: () -> Unit,
    onRestoreDefaults: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.s),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "PRESETS",
                style = DeXStudioTheme.textStyles.microBold,
                color = DeXStudioTheme.appColors.textTertiary,
            )

            Text(
                text = "+ Custom",
                style = DeXStudioTheme.textStyles.captionBold,
                color = DeXStudioTheme.appColors.primaryAction,
                modifier = Modifier
                    .pressScale(onClick = onOpenCustomSheet)
                    .padding(horizontal = AppSpacing.xs, vertical = AppSpacing.xxs),
            )
        }

        if (presets.isEmpty()) {
            DeXEmptyState(
                title = "No Saved Presets",
                subtitle = "Create a custom duration or restore default focus sessions.",
                iconGlyph = "⏱",
                actionLabel = "Restore Presets",
                onActionClick = onRestoreDefaults,
            )
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.s),
            ) {
                presets.forEach { preset ->
                    val isSelected = preset.id == selectedPresetId
                    PresetChip(
                        preset = preset,
                        isSelected = isSelected,
                        onSelect = { onSelectPreset(preset.id) },
                        onDelete = if (preset.isCustom) {
                            { onDeletePreset(preset.id) }
                        } else {
                            null
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun PresetChip(
    preset: TimerPreset,
    isSelected: Boolean,
    onSelect: () -> Unit,
    onDelete: (() -> Unit)?,
) {
    val containerColor = if (isSelected) {
        DeXStudioTheme.appColors.primaryAction
    } else {
        DeXStudioTheme.appColors.surfaceDefault
    }
    val primaryTextColor = if (isSelected) {
        DeXStudioTheme.appColors.onPrimaryAction
    } else {
        DeXStudioTheme.appColors.textPrimary
    }
    val secondaryTextColor = if (isSelected) {
        DeXStudioTheme.appColors.onPrimaryAction.copy(alpha = 0.85f)
    } else {
        DeXStudioTheme.appColors.textSecondary
    }
    val borderColor = if (isSelected) {
        DeXStudioTheme.appColors.primaryAction
    } else {
        DeXStudioTheme.appColors.textTertiary.copy(alpha = 0.18f)
    }

    Row(
        modifier = Modifier
            .background(color = containerColor, shape = DeXStudioTheme.appShapes.large)
            .border(width = 1.dp, color = borderColor, shape = DeXStudioTheme.appShapes.large)
            .pressScale(onClick = onSelect)
            .padding(horizontal = AppSpacing.m, vertical = AppSpacing.sp10),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.s),
    ) {
        Column {
            Text(
                text = DeXDurationDigits.formatSeconds(preset.durationSeconds),
                style = DeXStudioTheme.textStyles.bodyEmphasis,
                color = primaryTextColor,
            )
            Text(
                text = preset.label,
                style = DeXStudioTheme.textStyles.micro,
                color = secondaryTextColor,
            )
        }

        if (onDelete != null) {
            Text(
                text = "×",
                style = DeXStudioTheme.textStyles.bodyEmphasis,
                color = secondaryTextColor,
                modifier = Modifier
                    .pressScale(onClick = onDelete)
                    .padding(start = AppSpacing.xs),
            )
        }
    }
}
