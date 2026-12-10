package com.dexstudio.core.sharedui.designsystem.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.dexstudio.core.sharedui.designsystem.theme.DeXStudioTheme
import com.dexstudio.core.sharedui.designsystem.token.AppSpacing

/**
 * Edge-to-edge themed modal bottom sheet shared across all DeXStudio apps.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeXBottomSheet(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    subtitle: String? = null,
    sheetState: SheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    content: @Composable ColumnScope.() -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState,
        modifier = modifier,
        containerColor = DeXStudioTheme.appColors.surfaceDefault,
        contentColor = DeXStudioTheme.appColors.textPrimary,
        dragHandle = {
            BottomSheetDefaults.DragHandle(
                color = DeXStudioTheme.appColors.textTertiary.copy(alpha = 0.4f),
            )
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = AppSpacing.l)
                .padding(bottom = AppSpacing.l),
        ) {
            if (title != null) {
                Text(
                    text = title,
                    style = DeXStudioTheme.textStyles.cardTitle,
                    color = DeXStudioTheme.appColors.textPrimary,
                )
            }
            if (subtitle != null) {
                Spacer(modifier = Modifier.height(AppSpacing.xs))
                Text(
                    text = subtitle,
                    style = DeXStudioTheme.textStyles.caption,
                    color = DeXStudioTheme.appColors.textSecondary,
                )
            }
            if (title != null || subtitle != null) {
                Spacer(modifier = Modifier.height(AppSpacing.m))
            }
            content()
        }
    }
}
