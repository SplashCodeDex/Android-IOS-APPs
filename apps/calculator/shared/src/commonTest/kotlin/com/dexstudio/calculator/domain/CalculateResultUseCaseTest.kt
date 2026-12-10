package com.dexstudio.calculator.domain

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class CalculateResultUseCaseTest {

    private val useCase = CalculateResultUseCase()

    @Test
    fun additionFormatsWholeNumbersWithoutDecimal() {
        val result = useCase(CalculatorState(number1 = "12", number2 = "8", operation = CalculatorOperation.Add))
        assertEquals("20", result.number1)
        assertEquals("", result.number2)
        assertNull(result.operation)
    }

    @Test
    fun divisionByZeroReturnsError() {
        val result = useCase(CalculatorState(number1 = "9", number2 = "0", operation = CalculatorOperation.Divide))
        assertEquals("Error", result.number1)
        assertEquals("", result.number2)
        assertNull(result.operation)
    }

    @Test
    fun multiplicationComputesDecimalResult() {
        val result = useCase(CalculatorState(number1 = "2.5", number2 = "4", operation = CalculatorOperation.Multiply))
        assertEquals("10", result.number1)
    }
}
