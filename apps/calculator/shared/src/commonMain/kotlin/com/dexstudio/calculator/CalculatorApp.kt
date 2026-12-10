package com.dexstudio.calculator

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.dexstudio.calculator.presentation.ui.screen.CalculatorScreen
import com.dexstudio.core.sharedui.designsystem.component.GlassNavigation
import com.dexstudio.core.sharedui.designsystem.theme.DeXStudioTheme

@Composable
fun CalculatorApp() {
    DeXStudioTheme {
        Scaffold(
            topBar = { GlassNavigation(title = "Calculator Pro") },
            modifier = Modifier.fillMaxSize(),
        ) { innerPadding ->
            CalculatorScreen(
                modifier = Modifier.padding(innerPadding),
            )
        }
    }
}
