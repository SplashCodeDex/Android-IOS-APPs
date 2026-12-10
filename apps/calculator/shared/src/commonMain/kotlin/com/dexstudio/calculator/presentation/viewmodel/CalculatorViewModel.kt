package com.dexstudio.calculator.presentation.viewmodel

import androidx.lifecycle.ViewModel
import com.dexstudio.calculator.domain.CalculateResultUseCase
import com.dexstudio.calculator.domain.CalculatorAction
import com.dexstudio.calculator.domain.CalculatorOperation
import com.dexstudio.calculator.domain.CalculatorState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class CalculatorViewModel(
    private val calculateResultUseCase: CalculateResultUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(CalculatorState())
    val state: StateFlow<CalculatorState> = _state.asStateFlow()

    fun onAction(action: CalculatorAction) {
        when (action) {
            is CalculatorAction.Number -> enterNumber(action.number)
            is CalculatorAction.Decimal -> enterDecimal()
            is CalculatorAction.Clear -> _state.update { CalculatorState() }
            is CalculatorAction.Operation -> enterOperation(action.operation)
            is CalculatorAction.Calculate -> performCalculation()
            is CalculatorAction.Delete -> performDeletion()
        }
    }

    private fun performDeletion() {
        _state.update { currentState ->
            when {
                currentState.number1 == "Error" -> CalculatorState()
                currentState.number2.isNotBlank() -> currentState.copy(
                    number2 = currentState.number2.dropLast(1),
                )
                currentState.operation != null -> currentState.copy(
                    operation = null,
                )
                currentState.number1.isNotBlank() -> currentState.copy(
                    number1 = currentState.number1.dropLast(1),
                )
                else -> currentState
            }
        }
    }

    private fun performCalculation() {
        _state.update { currentState ->
            calculateResultUseCase(currentState)
        }
    }

    private fun enterOperation(operation: CalculatorOperation) {
        _state.update { currentState ->
            if (currentState.number1.isNotBlank() && currentState.number1 != "Error") {
                currentState.copy(operation = operation)
            } else {
                currentState
            }
        }
    }

    private fun enterDecimal() {
        _state.update { currentState ->
            if (currentState.operation == null &&
                !currentState.number1.contains(".") &&
                currentState.number1.isNotBlank() &&
                currentState.number1 != "Error"
            ) {
                currentState.copy(number1 = currentState.number1 + ".")
            } else if (currentState.operation != null &&
                !currentState.number2.contains(".") &&
                currentState.number2.isNotBlank()
            ) {
                currentState.copy(number2 = currentState.number2 + ".")
            } else {
                currentState
            }
        }
    }

    private fun enterNumber(number: Int) {
        _state.update { currentState ->
            if (currentState.number1 == "Error") {
                return@update CalculatorState(number1 = number.toString())
            }
            if (currentState.operation == null) {
                if (currentState.number1.length >= 15) return@update currentState
                currentState.copy(number1 = currentState.number1 + number)
            } else {
                if (currentState.number2.length >= 15) return@update currentState
                currentState.copy(number2 = currentState.number2 + number)
            }
        }
    }
}
