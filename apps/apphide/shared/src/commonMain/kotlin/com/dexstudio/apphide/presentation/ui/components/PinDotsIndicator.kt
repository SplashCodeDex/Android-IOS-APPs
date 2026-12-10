package com.dexstudio.apphide.presentation.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.dexstudio.core.sharedui.designsystem.theme.DeXStudioTheme

@Composable
fun PinDotsIndicator(
    pinLength: Int,
    maxLength: Int,
    isError: Boolean = false,
    modifier: Modifier = Modifier,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        modifier = modifier,
    ) {
        for (i in 0 until maxLength) {
            val isFilled = i < pinLength
            val scale by animateFloatAsState(
                targetValue = if (isFilled) 1.2f else 1.0f,
                animationSpec = tween(150),
                label = "dotScale",
            )
            val dotColor = when {
                isError -> DeXStudioTheme.appColors.error
                isFilled -> Color.White
                else -> Color(0xFF333333)
            }

            Box(
                modifier = Modifier
                    .size(12.dp)
                    .scale(scale)
                    .background(color = dotColor, shape = CircleShape),
            )
        }
    }
}
