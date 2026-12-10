package com.dexstudio.core.sharedui.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.dexstudio.core.sharedui.designsystem.theme.DeXStudioTheme
import com.dexstudio.core.sharedui.designsystem.token.AppSpacing

/**
 * Reusable empty-state presentation shared across all DeXStudio portfolio apps.
 */
@Composable
fun DeXEmptyState(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    iconGlyph: String = "◎",
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = DeXStudioTheme.appColors.surfaceDefault,
        shape = DeXStudioTheme.appShapes.large,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = AppSpacing.l, vertical = AppSpacing.xl),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(AppSpacing.s),
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .background(
                        color = DeXStudioTheme.appColors.primaryAction.copy(alpha = 0.14f),
                        shape = CircleShape,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = iconGlyph,
                    style = DeXStudioTheme.textStyles.tileHeading,
                    color = DeXStudioTheme.appColors.primaryAction,
                )
            }

            Spacer(modifier = Modifier.height(AppSpacing.xs))

            Text(
                text = title,
                style = DeXStudioTheme.textStyles.cardTitle,
                color = DeXStudioTheme.appColors.textPrimary,
                textAlign = TextAlign.Center,
            )

            Text(
                text = subtitle,
                style = DeXStudioTheme.textStyles.caption,
                color = DeXStudioTheme.appColors.textSecondary,
                textAlign = TextAlign.Center,
            )

            if (actionLabel != null && onActionClick != null) {
                Spacer(modifier = Modifier.height(AppSpacing.s))
                PrimaryCTA(
                    text = actionLabel,
                    onClick = onActionClick,
                )
            }
        }
    }
}
