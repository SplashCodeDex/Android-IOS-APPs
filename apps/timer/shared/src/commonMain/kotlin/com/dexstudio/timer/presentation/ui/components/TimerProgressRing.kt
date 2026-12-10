package com.dexstudio.timer.presentation.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.dexstudio.core.sharedui.designsystem.theme.DeXStudioTheme
import com.dexstudio.core.sharedui.designsystem.token.AppSpacing
import com.dexstudio.timer.domain.TimerStatus

@Composable
fun TimerProgressRing(
    formattedRemaining: String,
    activeLabel: String,
    progress: Float,
    status: TimerStatus,
    modifier: Modifier = Modifier,
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 350),
        label = "TimerProgress",
    )

    val trackColor = DeXStudioTheme.appColors.textTertiary.copy(alpha = 0.16f)
    val arcColor = when (status) {
        TimerStatus.Completed -> DeXStudioTheme.appColors.link
        TimerStatus.Paused -> DeXStudioTheme.appColors.primaryAction.copy(alpha = 0.55f)
        else -> DeXStudioTheme.appColors.primaryAction
    }

    val statusText = when (status) {
        TimerStatus.Idle -> "READY"
        TimerStatus.Running -> "FOCUSING"
        TimerStatus.Paused -> "PAUSED"
        TimerStatus.Completed -> "COMPLETE"
    }

    Box(
        modifier = modifier.size(264.dp),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size(264.dp)) {
            val strokeWidth = 14.dp.toPx()
            val diameter = size.minDimension - strokeWidth
            val topLeft = Offset(
                x = (size.width - diameter) / 2f,
                y = (size.height - diameter) / 2f,
            )
            val arcSize = Size(diameter, diameter)

            drawArc(
                color = trackColor,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
            )

            if (animatedProgress > 0f) {
                drawArc(
                    color = arcColor,
                    startAngle = -90f,
                    sweepAngle = 360f * animatedProgress,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                )
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
        ) {
            Box(
                modifier = Modifier
                    .background(
                        color = arcColor.copy(alpha = 0.14f),
                        shape = DeXStudioTheme.appShapes.pill,
                    )
                    .padding(horizontal = AppSpacing.sp10, vertical = AppSpacing.xs),
            ) {
                Text(
                    text = statusText,
                    style = DeXStudioTheme.textStyles.microBold,
                    color = arcColor,
                )
            }

            Text(
                text = formattedRemaining,
                style = DeXStudioTheme.textStyles.displayHero,
                color = DeXStudioTheme.appColors.textPrimary,
            )

            Text(
                text = activeLabel,
                style = DeXStudioTheme.textStyles.captionBold,
                color = DeXStudioTheme.appColors.textSecondary,
            )
        }
    }
}
