package com.varsel.expensetracker.util.numeric

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MathExpressionEvaluatorTest {

    @Test
    fun `empty input returns Empty`() {
        assertEquals(ExpressionEvalResult.Empty, MathExpressionEvaluator.evaluateForPreview(""))
        assertEquals(ExpressionEvalResult.Empty, MathExpressionEvaluator.evaluateForCommit("   "))
    }

    @Test
    fun `plain number returns PlainNumber with trailing zeros stripped`() {
        val result = MathExpressionEvaluator.evaluateForPreview("500.00")
        assertTrue(result is ExpressionEvalResult.PlainNumber)
        assertEquals("500", (result as ExpressionEvalResult.PlainNumber).formatted)
        assertFalse(MathExpressionEvaluator.hasExpressionOperator("500.00"))
    }

    @Test
    fun `basic addition subtraction multiplication division respect precedence`() {
        assertCalculated("500 + 250", "750")
        assertCalculated("500−120.5", "379.5")
        assertCalculated("100+20×3", "160")
        assertCalculated("1000÷4−50", "200")
        assertCalculated("100÷3", "33.33")
    }

    @Test
    fun `finance percent semantics match mobile calculator behavior`() {
        assertCalculated("500 + 18%", "590")
        assertCalculated("500 − 10%", "450")
        assertCalculated("500 × 18%", "90")
        assertCalculated("500 ÷ 50%", "1000")
        assertCalculated("18%", "0.18")
        assertCalculated("100 + 50 + 10%", "165")
        assertCalculated("100 + 10% + 5%", "115.5")
        assertCalculated("500 + 10 × 2%", "500.2")
    }

    @Test
    fun `interest rate precision keeps up to 4 decimals`() {
        val result = MathExpressionEvaluator.evaluateForCommit("6.5 + 2.125", maxDecimals = 4)
        assertTrue(result is ExpressionEvalResult.Calculated)
        assertEquals("8.625", (result as ExpressionEvalResult.Calculated).formatted)
    }

    @Test
    fun `division by zero returns error`() {
        val result = MathExpressionEvaluator.evaluateForPreview("500 ÷ 0")
        assertTrue(result is ExpressionEvalResult.Error)
        assertEquals("Can't divide by 0", (result as ExpressionEvalResult.Error).message)

        val commit = MathExpressionEvaluator.evaluateForCommit("500 / 0%")
        assertTrue(commit is ExpressionEvalResult.Error)
    }

    @Test
    fun `trailing operator is handled gracefully during typing and commit`() {
        val preview = MathExpressionEvaluator.evaluateForPreview("500+")
        assertTrue(preview is ExpressionEvalResult.Calculated)
        assertEquals("500", (preview as ExpressionEvalResult.Calculated).formatted)

        val commit = MathExpressionEvaluator.evaluateForCommit("500−")
        assertTrue(commit is ExpressionEvalResult.PlainNumber)
        assertEquals("500", (commit as ExpressionEvalResult.PlainNumber).formatted)
    }

    @Test
    fun `input editor enforces clean leading zeros decimals operators and percent`() {
        assertEquals("0", NumericInputEditor.appendDigits("", "00", NumericKeypadMode.CALCULATOR))
        assertEquals("5", NumericInputEditor.appendDigits("0", "5", NumericKeypadMode.CALCULATOR))
        assertEquals("500", NumericInputEditor.appendDigits("5", "00", NumericKeypadMode.CALCULATOR))
        assertEquals("0.", NumericInputEditor.appendDecimal(""))
        assertEquals("12.3", NumericInputEditor.appendDecimal("12.3"))
        assertEquals("500−", NumericInputEditor.appendOperator("500+", "-"))
        assertEquals("500+", NumericInputEditor.appendOperator("500.", "+"))
        assertEquals("500+18%", NumericInputEditor.appendPercent("500+18"))
        assertEquals("500+18%", NumericInputEditor.appendDigits("500+18%", "5", NumericKeypadMode.CALCULATOR))
        assertEquals("120", NumericInputEditor.appendDigits("12", "0", NumericKeypadMode.INTEGER))
        assertEquals("24", NumericInputEditor.backspace("240"))
    }

    private fun assertCalculated(expression: String, expected: String, maxDecimals: Int = 2) {
        val result = MathExpressionEvaluator.evaluateForCommit(expression, maxDecimals)
        assertTrue("Expected Calculated for '$expression' but got $result", result is ExpressionEvalResult.Calculated)
        assertEquals(expected, (result as ExpressionEvalResult.Calculated).formatted)
    }
}
