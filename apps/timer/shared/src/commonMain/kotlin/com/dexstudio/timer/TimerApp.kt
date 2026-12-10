package com.dexstudio.timer

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.dexstudio.timer.presentation.ui.screen.TimerScreen
import com.dexstudio.timer.presentation.viewmodel.TimerViewModel
import com.dexstudio.timer.theme.TimerBrandTheme
import com.dexstudio.core.sharedui.designsystem.theme.DeXStudioTheme
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun TimerApp() {
    DeXStudioTheme(brandConfig = TimerBrandTheme) {
        val viewModel = koinViewModel<TimerViewModel>()
        val state by viewModel.state.collectAsState()
        TimerScreen(
            state = state,
            onAction = viewModel::onAction,
        )
    }
}
