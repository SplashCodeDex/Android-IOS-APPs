package com.dexstudio.calculator.presentation.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.dexstudio.calculator.domain.CalculatorAction
import com.dexstudio.calculator.domain.CalculatorOperation
import com.dexstudio.calculator.domain.CalculatorState
import com.dexstudio.calculator.presentation.ui.components.CalculatorButton
import com.dexstudio.calculator.presentation.ui.components.CalculatorButtonType
import com.dexstudio.calculator.presentation.ui.components.CalculatorDisplay
import com.dexstudio.calculator.presentation.viewmodel.CalculatorViewModel
import com.dexstudio.core.sharedui.designsystem.theme.DeXStudioTheme
import com.dexstudio.core.sharedui.designsystem.token.AppSpacing
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun CalculatorScreen(
    modifier: Modifier = Modifier,
    viewModel: CalculatorViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsState()
    CalculatorScreenContent(
        state = state,
        onAction = viewModel::onAction,
        modifier = modifier,
    )
}

@Composable
fun CalculatorScreenContent(
    state: CalculatorState,
    onAction: (CalculatorAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val expression = buildString {
        append(state.number1)
        if (state.operation != null) {
            append(" ${state.operation.symbol} ")
            append(state.number2)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(DeXStudioTheme.appColors.background)
            .imePadding()
            .padding(AppSpacing.m),
        verticalArrangement = Arrangement.Bottom,
    ) {
        CalculatorDisplay(
            expression = expression,
            result = if (state.operation == null) state.number1 else state.number2,
            modifier = Modifier.weight(1f),
        )

        Spacer(modifier = Modifier.height(AppSpacing.sp20))

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                CalculatorButton(text = "AC", type = CalculatorButtonType.Action, modifier = Modifier.weight(1f), onClick = { onAction(CalculatorAction.Clear) })
                CalculatorButton(text = "DEL", type = CalculatorButtonType.Action, modifier = Modifier.weight(1f), onClick = { onAction(CalculatorAction.Delete) })
                CalculatorButton(text = "÷", type = CalculatorButtonType.Primary, modifier = Modifier.weight(1f), onClick = { onAction(CalculatorAction.Operation(CalculatorOperation.Divide)) })
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                CalculatorButton(text = "7", type = CalculatorButtonType.Normal, modifier = Modifier.weight(1f), onClick = { onAction(CalculatorAction.Number(7)) })
                CalculatorButton(text = "8", type = CalculatorButtonType.Normal, modifier = Modifier.weight(1f), onClick = { onAction(CalculatorAction.Number(8)) })
                CalculatorButton(text = "9", type = CalculatorButtonType.Normal, modifier = Modifier.weight(1f), onClick = { onAction(CalculatorAction.Number(9)) })
                CalculatorButton(text = "×", type = CalculatorButtonType.Primary, modifier = Modifier.weight(1f), onClick = { onAction(CalculatorAction.Operation(CalculatorOperation.Multiply)) })
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                CalculatorButton(text = "4", type = CalculatorButtonType.Normal, modifier = Modifier.weight(1f), onClick = { onAction(CalculatorAction.Number(4)) })
                CalculatorButton(text = "5", type = CalculatorButtonType.Normal, modifier = Modifier.weight(1f), onClick = { onAction(CalculatorAction.Number(5)) })
                CalculatorButton(text = "6", type = CalculatorButtonType.Normal, modifier = Modifier.weight(1f), onClick = { onAction(CalculatorAction.Number(6)) })
                CalculatorButton(text = "−", type = CalculatorButtonType.Primary, modifier = Modifier.weight(1f), onClick = { onAction(CalculatorAction.Operation(CalculatorOperation.Subtract)) })
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                CalculatorButton(text = "1", type = CalculatorButtonType.Normal, modifier = Modifier.weight(1f), onClick = { onAction(CalculatorAction.Number(1)) })
                CalculatorButton(text = "2", type = CalculatorButtonType.Normal, modifier = Modifier.weight(1f), onClick = { onAction(CalculatorAction.Number(2)) })
                CalculatorButton(text = "3", type = CalculatorButtonType.Normal, modifier = Modifier.weight(1f), onClick = { onAction(CalculatorAction.Number(3)) })
                CalculatorButton(text = "+", type = CalculatorButtonType.Primary, modifier = Modifier.weight(1f), onClick = { onAction(CalculatorAction.Operation(CalculatorOperation.Add)) })
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                CalculatorButton(text = "0", type = CalculatorButtonType.Normal, modifier = Modifier.weight(2f), isWide = true, onClick = { onAction(CalculatorAction.Number(0)) })
                CalculatorButton(text = ".", type = CalculatorButtonType.Normal, modifier = Modifier.weight(1f), onClick = { onAction(CalculatorAction.Decimal) })
                CalculatorButton(text = "=", type = CalculatorButtonType.Primary, modifier = Modifier.weight(1f), onClick = { onAction(CalculatorAction.Calculate) })
            }
        }
    }
}
