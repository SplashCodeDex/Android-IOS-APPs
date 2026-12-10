package com.dexstudio.timer.presentation.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.dexstudio.core.sharedui.designsystem.theme.DeXStudioTheme
import com.dexstudio.core.sharedui.designsystem.token.AppSpacing
import com.dexstudio.core.sharedui.util.pressScale
import com.dexstudio.timer.domain.TimerStatus

@Composable
fun TimerControlsBar(
    status: TimerStatus,
    canReset: Boolean,
    onToggleStartPause: () -> Unit,
    onReset: () -> Unit,
    onAddMinute: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val primaryLabel = when (status) {
        TimerStatus.Running -> "Pause"
        TimerStatus.Paused -> "Resume"
        TimerStatus.Completed -> "Restart"
        TimerStatus.Idle -> "Start"
    }

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.sp14),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SecondaryControlPill(
            label = "Reset",
            enabled = canReset,
            onClick = onReset,
            modifier = Modifier.weight(1f),
        )

        Box(
            modifier = Modifier
                .weight(1.6f)
                .height(56.dp)
                .background(
                    color = DeXStudioTheme.appColors.primaryAction,
                    shape = DeXStudioTheme.appShapes.pill,
                )
                .pressScale(onClick = onToggleStartPause),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = primaryLabel,
                style = DeXStudioTheme.textStyles.bodyEmphasis,
                color = DeXStudioTheme.appColors.onPrimaryAction,
            )
        }

        SecondaryControlPill(
            label = "+1m",
            enabled = true,
            onClick = onAddMinute,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun SecondaryControlPill(
    label: String,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bgColor = DeXStudioTheme.appColors.surfaceDefault.copy(
        alpha = if (enabled) 1f else 0.5f,
    )
    val textColor = if (enabled) {
        DeXStudioTheme.appColors.textPrimary
    } else {
        DeXStudioTheme.appColors.textDisabled
    }

    Box(
        modifier = modifier
            .height(56.dp)
            .background(color = bgColor, shape = DeXStudioTheme.appShapes.pill)
            .let { if (enabled) it.pressScale(onClick = onClick) else it }
            .padding(horizontal = AppSpacing.s),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = DeXStudioTheme.textStyles.bodyEmphasis,
            color = textColor,
        )
    }
}
