package com.dexstudio.apphide

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.dexstudio.apphide.presentation.ui.screen.VaultHomeScreen
import com.dexstudio.apphide.presentation.ui.screen.VaultLoginScreen
import com.dexstudio.apphide.presentation.viewmodel.VaultLoginAction
import com.dexstudio.apphide.presentation.viewmodel.VaultLoginViewModel
import com.dexstudio.core.sharedui.designsystem.theme.DeXStudioTheme
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun AppHideApp(
    viewModel: VaultLoginViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsState()

    DeXStudioTheme {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize(),
            ) {
                if (state.isUnlocked) {
                    VaultHomeScreen(
                        engineStatus = state.engineStatus,
                        onLockVault = { viewModel.onAction(VaultLoginAction.LockVault) },
                    )
                } else {
                    VaultLoginScreen(
                        state = state,
                        onAction = viewModel::onAction,
                    )
                }
            }
        }
    }
}
