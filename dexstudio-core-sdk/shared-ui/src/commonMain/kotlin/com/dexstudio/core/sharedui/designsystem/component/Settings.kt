package com.dexstudio.core.sharedui.designsystem.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.dexstudio.core.sharedui.designsystem.theme.DeXStudioTheme
import com.dexstudio.core.sharedui.designsystem.token.AppSpacing
import com.dexstudio.core.sharedui.util.pressScale

/**
 * Reusable full-screen edge-to-edge Settings layout for DeXStudio apps.
 */
@Composable
fun DeXSettingsScreen(
    title: String,
    modifier: Modifier = Modifier,
    onBackClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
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
                .verticalScroll(rememberScrollState())
                .padding(horizontal = AppSpacing.m, vertical = AppSpacing.l),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.l),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.s),
            ) {
                if (onBackClick != null) {
                    Text(
                        text = "←",
                        style = DeXStudioTheme.textStyles.tileHeading,
                        color = DeXStudioTheme.appColors.primaryAction,
                        modifier = Modifier
                            .pressScale(onClick = onBackClick)
                            .padding(end = AppSpacing.xs),
                    )
                }
                Text(
                    text = title,
                    style = DeXStudioTheme.textStyles.navHeading,
                    color = DeXStudioTheme.appColors.textPrimary,
                )
            }
            content()
        }
    }
}

/**
 * Grouped settings section card with uppercase label and rounded surface container.
 */
@Composable
fun DeXSettingsSection(
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.s),
    ) {
        Text(
            text = title.uppercase(),
            style = DeXStudioTheme.textStyles.microBold,
            color = DeXStudioTheme.appColors.textTertiary,
            modifier = Modifier.padding(horizontal = AppSpacing.xs),
        )
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = DeXStudioTheme.appColors.surfaceDefault,
            shape = DeXStudioTheme.appShapes.large,
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                content = content,
            )
        }
    }
}

@Composable
fun DeXSettingsToggleRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    enabled: Boolean = true,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(enabled = enabled) { onCheckedChange(!checked) }
            .padding(horizontal = AppSpacing.m, vertical = AppSpacing.sp14),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.m),
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = DeXStudioTheme.textStyles.bodyEmphasis,
                color = DeXStudioTheme.appColors.textPrimary,
            )
            if (subtitle != null) {
                Spacer(modifier = Modifier.height(AppSpacing.xxs))
                Text(
                    text = subtitle,
                    style = DeXStudioTheme.textStyles.caption,
                    color = DeXStudioTheme.appColors.textSecondary,
                )
            }
        }

        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            enabled = enabled,
            colors = SwitchDefaults.colors(
                checkedThumbColor = DeXStudioTheme.appColors.onPrimaryAction,
                checkedTrackColor = DeXStudioTheme.appColors.primaryAction,
            ),
        )
    }
}

@Composable
fun DeXSettingsActionRow(
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    trailingText: String? = null,
    destructive: Boolean = false,
) {
    val titleColor = if (destructive) {
        DeXStudioTheme.appColors.error
    } else {
        DeXStudioTheme.appColors.textPrimary
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = AppSpacing.m, vertical = AppSpacing.sp14),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.m),
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = DeXStudioTheme.textStyles.bodyEmphasis,
                color = titleColor,
            )
            if (subtitle != null) {
                Spacer(modifier = Modifier.height(AppSpacing.xxs))
                Text(
                    text = subtitle,
                    style = DeXStudioTheme.textStyles.caption,
                    color = DeXStudioTheme.appColors.textSecondary,
                )
            }
        }

        if (trailingText != null) {
            Text(
                text = trailingText,
                style = DeXStudioTheme.textStyles.captionBold,
                color = DeXStudioTheme.appColors.textSecondary,
            )
        }

        Text(
            text = "›",
            style = DeXStudioTheme.textStyles.subHeading,
            color = DeXStudioTheme.appColors.textTertiary,
        )
    }
}

@Composable
fun DeXSettingsDivider(modifier: Modifier = Modifier) {
    HorizontalDivider(
        modifier = modifier.padding(horizontal = AppSpacing.m),
        thickness = 1.dp,
        color = DeXStudioTheme.appColors.textTertiary.copy(alpha = 0.14f),
    )
}
