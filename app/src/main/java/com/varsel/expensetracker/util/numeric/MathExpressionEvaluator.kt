package com.varsel.expensetracker.util.numeric

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode

/**
 * Mode of the custom in-app numeric keypad.
 */
enum class NumericKeypadMode {
    /** Full compact calculator pad: digits, 00, decimal, +, −, ×, ÷, %, AC, backspace, = / Enter. */
    CALCULATOR,

    /** Minimal whole-number pad: digits 0–9, backspace, Enter. */
    INTEGER
}

/**
 * Result of evaluating a numeric or arithmetic expression string.
 */
sealed interface ExpressionEvalResult {
    data object Empty : ExpressionEvalResult
    data class PlainNumber(val formatted: String, val value: BigDecimal) : ExpressionEvalResult
    data class Calculated(val formatted: String, val value: BigDecimal) : ExpressionEvalResult
    data class Error(val message: String) : ExpressionEvalResult
}

/**
 * Zero-dependency, BigDecimal-safe arithmetic expression evaluator tailored for
 * personal finance calculations.
 *
 * Percent (`%`) semantics match standard mobile/finance calculators:
 * - `500 + 18%` -> `500 + (500 * 0.18) = 590`
 * - `500 - 10%` -> `500 - (500 * 0.10) = 450`
 * - `500 × 18%` -> `500 * 0.18 = 90`
 * - `500 ÷ 50%` -> `500 / 0.50 = 1000`
 * - `18%`       -> `0.18`
 *
 * Operator precedence follows standard math (`×` and `÷` before `+` and `−`).
 */
object MathExpressionEvaluator {

    private val HUNDRED = BigDecimal(100)
    private val MATH_CONTEXT = MathContext.DECIMAL128

    private val BINARY_OPS = setOf('+', '-', '−', '*', '×', '/', '÷')

    fun isOperator(ch: Char): Boolean = ch in BINARY_OPS

    /**
     * Returns true when [raw] contains an arithmetic operator or `%` that warrants
     * showing a live preview and the `=` key instead of a plain `Enter` key.
     */
    fun hasExpressionOperator(raw: String): Boolean {
        val compact = raw.filterNot { it.isWhitespace() }
        if (compact.isEmpty()) return false
        return compact.withIndex().any { (index, ch) ->
            ch == '%' || (isOperator(ch) && !(index == 0 && (ch == '-' || ch == '−')))
        }
    }

    /**
     * Evaluates [raw] for **live preview** while the user is typing.
     * Trailing binary operators are safely ignored so keystrokes like `500 +`
     * never flash transient syntax errors.
     */
    fun evaluateForPreview(raw: String, maxDecimals: Int = 2): ExpressionEvalResult {
        val trimmed = normalizeForEval(raw, stripTrailingOperator = true)
        if (trimmed.isEmpty()) return ExpressionEvalResult.Empty
        if (!hasExpressionOperator(raw)) {
            return parsePlain(trimmed, maxDecimals)
        }
        return parseAndFormat(trimmed, maxDecimals, forceCalculated = true)
    }

    /**
     * Evaluates [raw] for final **commit** (`=` or Enter/Done).
     * Trailing binary operators are trimmed gracefully (`500+` -> `500`), while
     * division by zero and malformed inputs still return [ExpressionEvalResult.Error].
     */
    fun evaluateForCommit(raw: String, maxDecimals: Int = 2): ExpressionEvalResult {
        val normalized = normalizeForEval(raw, stripTrailingOperator = true)
        if (normalized.isEmpty()) return ExpressionEvalResult.Empty
        if (!hasExpressionOperator(normalized)) {
            return parsePlain(normalized, maxDecimals)
        }
        return parseAndFormat(normalized, maxDecimals, forceCalculated = true)
    }

    /**
     * Formats a [BigDecimal] cleanly with trailing zeros stripped and no scientific notation.
     */
    fun formatValue(value: BigDecimal, maxDecimals: Int = 2): String {
        val safeScale = maxDecimals.coerceAtLeast(0)
        val rounded = value.setScale(safeScale, RoundingMode.HALF_UP)
        val normalized = if (rounded.compareTo(BigDecimal.ZERO) == 0) {
            BigDecimal.ZERO
        } else {
            rounded.stripTrailingZeros()
        }
        return normalized.toPlainString()
    }

    private fun parsePlain(normalized: String, maxDecimals: Int): ExpressionEvalResult {
        val parsed = normalized.toBigDecimalOrNull()
            ?: return ExpressionEvalResult.Error("Invalid number")
        return ExpressionEvalResult.PlainNumber(
            formatted = formatValue(parsed, maxDecimals),
            value = parsed
        )
    }

    private fun parseAndFormat(
        normalized: String,
        maxDecimals: Int,
        forceCalculated: Boolean
    ): ExpressionEvalResult {
        return try {
            val parser = Parser(normalized)
            val result = parser.parseExpression()
            if (!parser.isAtEnd()) {
                return ExpressionEvalResult.Error("Invalid expression")
            }
            val formatted = formatValue(result, maxDecimals)
            if (forceCalculated) {
                ExpressionEvalResult.Calculated(formatted = formatted, value = result)
            } else {
                ExpressionEvalResult.PlainNumber(formatted = formatted, value = result)
            }
        } catch (_: DivisionByZeroException) {
            ExpressionEvalResult.Error("Can't divide by 0")
        } catch (_: ExpressionSyntaxException) {
            ExpressionEvalResult.Error("Invalid expression")
        } catch (_: ArithmeticException) {
            ExpressionEvalResult.Error("Number too large")
        }
    }

    private fun normalizeForEval(raw: String, stripTrailingOperator: Boolean): String {
        val sb = StringBuilder(raw.length)
        for (ch in raw) {
            when (ch) {
                '−' -> sb.append('-')
                '×' -> sb.append('*')
                '÷' -> sb.append('/')
                ',' -> Unit // ignore grouping commas if present from pre-filled values
                else -> if (!ch.isWhitespace()) sb.append(ch)
            }
        }
        if (stripTrailingOperator) {
            while (sb.isNotEmpty() && isNormalizedOp(sb.last())) {
                sb.deleteCharAt(sb.length - 1)
            }
        }
        // Handle trailing decimal point like "12." -> "12"
        if (sb.isNotEmpty() && sb.last() == '.') {
            sb.deleteCharAt(sb.length - 1)
        }
        return sb.toString()
    }

    private fun isNormalizedOp(ch: Char): Boolean = ch == '+' || ch == '-' || ch == '*' || ch == '/'

    private class DivisionByZeroException : RuntimeException()
    private class ExpressionSyntaxException : RuntimeException()

    private class Parser(private val input: String) {
        private var pos = 0

        fun isAtEnd(): Boolean = pos >= input.length

        private fun peek(): Char? = if (pos < input.length) input[pos] else null

        private fun consume(): Char = input[pos++]

        fun parseExpression(): BigDecimal {
            var left = parseTerm()
            while (pos < input.length) {
                val op = peek()
                if (op != '+' && op != '-') break
                consume()
                val right = parseRelativePercentTerm(left) ?: parseTerm()
                left = if (op == '+') {
                    left.add(right, MATH_CONTEXT)
                } else {
                    left.subtract(right, MATH_CONTEXT)
                }
            }
            return left
        }

        /**
         * When `+` or `-` is followed by a standalone percent literal (e.g., `18%` with no
         * following `*` or `/`), resolves it relative to [base] so `500 + 18%` yields
         * `500 + (500 * 0.18)`.
         */
        private fun parseRelativePercentTerm(base: BigDecimal): BigDecimal? {
            val savedPos = pos
            val number = tryReadUnsignedNumber() ?: run {
                pos = savedPos
                return null
            }
            if (peek() != '%') {
                pos = savedPos
                return null
            }
            consume() // consume '%'
            val next = peek()
            // If multiplied or divided further (e.g. `500 + 10% * 2`), let standard precedence handle it
            if (next == '*' || next == '/') {
                pos = savedPos
                return null
            }
            return base.multiply(number.divide(HUNDRED, MATH_CONTEXT), MATH_CONTEXT)
        }

        private fun parseTerm(): BigDecimal {
            var left = parseFactor()
            while (pos < input.length) {
                val op = peek()
                if (op != '*' && op != '/') break
                consume()
                val right = parseFactor()
                left = if (op == '*') {
                    left.multiply(right, MATH_CONTEXT)
                } else {
                    if (right.compareTo(BigDecimal.ZERO) == 0) {
                        throw DivisionByZeroException()
                    }
                    left.divide(right, MATH_CONTEXT)
                }
            }
            return left
        }

        private fun parseFactor(): BigDecimal {
            var negative = false
            while (pos < input.length && (peek() == '+' || peek() == '-')) {
                if (consume() == '-') negative = !negative
            }
            var value = tryReadUnsignedNumber() ?: throw ExpressionSyntaxException()
            if (peek() == '%') {
                consume()
                value = value.divide(HUNDRED, MATH_CONTEXT)
            }
            return if (negative) value.negate() else value
        }

        private fun tryReadUnsignedNumber(): BigDecimal? {
            val start = pos
            var hasDigit = false
            var hasDot = false
            while (pos < input.length) {
                val ch = input[pos]
                when {
                    ch in '0'..'9' -> {
                        hasDigit = true
                        pos++
                    }
                    ch == '.' && !hasDot -> {
                        hasDot = true
                        pos++
                    }
                    else -> break
                }
            }
            if (!hasDigit) {
                pos = start
                return null
            }
            return input.substring(start, pos).toBigDecimalOrNull()
                ?: throw ExpressionSyntaxException()
        }
    }
}

/**
 * Pure input-editing helpers that mutate the inline numeric field expression string
 * while enforcing clean syntax rules.
 */
object NumericInputEditor {

    private const val DISPLAY_PLUS = "+"
    private const val DISPLAY_MINUS = "−"
    private const val DISPLAY_MULTIPLY = "×"
    private const val DISPLAY_DIVIDE = "÷"

    fun appendDigits(
        current: String,
        digits: String,
        mode: NumericKeypadMode,
        maxLength: Int = 32
    ): String {
        if (current.length >= maxLength) return current
        val sanitized = current.replace(",", "")
        // Prevent digits directly after '%' without an operator in between
        if (sanitized.endsWith("%")) return current

        val segment = currentNumberSegment(sanitized)
        if (mode == NumericKeypadMode.INTEGER) {
            val clean = sanitized.filter { it.isDigit() }
            if (clean == "0" && (digits == "0" || digits == "00")) return "0"
            if (clean == "0") return digits.trimStart('0').ifEmpty { "0" }
            if (clean.isEmpty() && digits == "00") return "0"
            val next = clean + digits
            return if (next.length > maxLength) clean else next
        }

        // Prevent messy leading zeros inside a number segment like "0005"
        if (segment == "0") {
            return if (digits == "0" || digits == "00") {
                sanitized
            } else {
                sanitized.dropLast(1) + digits
            }
        }
        if (segment.isEmpty() && digits == "00") {
            return sanitized + "0"
        }

        val allowed = (maxLength - sanitized.length).coerceAtLeast(0)
        return sanitized + digits.take(allowed)
    }

    fun appendDecimal(current: String, maxLength: Int = 32): String {
        if (current.length >= maxLength) return current
        val sanitized = current.replace(",", "")
        if (sanitized.endsWith("%")) return current

        val segment = currentNumberSegment(sanitized)
        if (segment.contains('.')) return current
        return if (segment.isEmpty()) {
            sanitized + "0."
        } else {
            sanitized + "."
        }
    }

    fun appendOperator(current: String, operator: String, maxLength: Int = 32): String {
        val displayOp = when (operator) {
            "+" -> DISPLAY_PLUS
            "-", "−" -> DISPLAY_MINUS
            "*", "×" -> DISPLAY_MULTIPLY
            "/", "÷" -> DISPLAY_DIVIDE
            else -> return current
        }
        val sanitized = current.replace(",", "").trimEnd()
        if (sanitized.isEmpty()) return current

        // Replace trailing operator if present
        val last = sanitized.last()
        if (MathExpressionEvaluator.isOperator(last)) {
            return sanitized.dropLast(1) + displayOp
        }
        // Clean dangling decimal point before operator (e.g., "12." + "+" -> "12+")
        val cleaned = if (last == '.') sanitized.dropLast(1) else sanitized
        if (cleaned.isEmpty() || cleaned.length >= maxLength) return cleaned
        return cleaned + displayOp
    }

    fun appendPercent(current: String, maxLength: Int = 32): String {
        val sanitized = current.replace(",", "").trimEnd()
        if (sanitized.isEmpty() || sanitized.length >= maxLength) return current
        val last = sanitized.last()
        if (last.isDigit()) {
            return "$sanitized%"
        }
        return current
    }

    fun backspace(current: String): String {
        if (current.isEmpty()) return ""
        return current.dropLast(1)
    }

    fun clear(): String = ""

    private fun currentNumberSegment(expr: String): String {
        val lastOpIndex = expr.indexOfLast { MathExpressionEvaluator.isOperator(it) || it == '%' }
        return if (lastOpIndex == -1) expr else expr.substring(lastOpIndex + 1)
    }
}
