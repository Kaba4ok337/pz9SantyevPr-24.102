package ru.practice.pz9

import java.math.BigDecimal
import java.math.MathContext

internal data class Calculator(
    val display: String = "0",
    val left: String = "",
    val operation: String = "",
    val replaceInput: Boolean = true,
    val divisionByZero: Boolean = false,
) {
    fun press(key: String): Calculator {
        if (key == "AC") return Calculator()

        val isInput = key == "." || (key.length == 1 && key[0] in '0'..'9')
        if (divisionByZero) return if (isInput) Calculator().press(key) else this

        return when {
            isInput -> input(key)
            key == "=" -> when {
                operation.isEmpty() -> copy(replaceInput = true)
                replaceInput -> this
                else -> calculate()
            }
            key == "%" -> percent()
            key == "±" -> changeSign()
            key == "⌫" -> backspace()
            key in operations -> selectOperation(key)
            else -> this
        }
    }

    private fun input(key: String): Calculator {
        val current = if (replaceInput) "0" else display
        if (key == "." && current.contains('.')) return this
        if ('E' !in current && current.count { it in '0'..'9' } >= 16) return this
        val next = when {
            current == "0" && key != "." -> key
            current == "-0" && key != "." -> "-$key"
            'E' in current -> if (key == ".") "0." else key
            else -> current + key
        }
        return copy(display = next, replaceInput = false)
    }

    private fun selectOperation(key: String): Calculator {
        val result = if (operation.isNotEmpty() && !replaceInput) calculate() else this
        if (result.divisionByZero) return result
        return result.copy(left = result.display, operation = key, replaceInput = true)
    }

    private fun calculate(): Calculator {
        val first = left.toBigDecimal()
        val second = display.toBigDecimal()
        if (operation == "÷" && second.signum() == 0) return Calculator(divisionByZero = true)
        val result = when (operation) {
            "+" -> first.add(second, precision)
            "−" -> first.subtract(second, precision)
            "×" -> first.multiply(second, precision)
            "÷" -> first.divide(second, precision)
            else -> second
        }
        return Calculator(display = format(result))
    }

    private fun percent(): Calculator {
        if (operation.isNotEmpty() && replaceInput) return this
        val fraction = display.toBigDecimal().movePointLeft(2)
        val result = if (operation == "+" || operation == "−") {
            left.toBigDecimal().multiply(fraction, precision)
        } else {
            fraction
        }
        return copy(display = format(result))
    }

    private fun changeSign(): Calculator {
        if (operation.isNotEmpty() && replaceInput) {
            return copy(display = "-0", replaceInput = false)
        }
        val next = if (display.startsWith('-')) display.drop(1) else "-$display"
        return copy(display = next, replaceInput = false)
    }

    private fun backspace(): Calculator {
        if (replaceInput) return this
        if ('E' in display) return copy(display = "0")
        val next = display.dropLast(1)
        return copy(display = if (next.isEmpty() || next == "-") "0" else next)
    }

    private companion object {
        val operations = setOf("+", "−", "×", "÷")
        val precision = MathContext.DECIMAL64

        fun format(value: BigDecimal): String {
            val normalized = value.stripTrailingZeros()
            val magnitude = normalized.precision() - normalized.scale() - 1
            return if (magnitude in -9..15) normalized.toPlainString() else normalized.toString()
        }
    }
}
