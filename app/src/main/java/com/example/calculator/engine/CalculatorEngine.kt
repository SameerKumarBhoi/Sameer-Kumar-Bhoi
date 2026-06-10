package com.example.calculator.engine

import kotlin.math.*

class CalculatorEngine(private val isDegrees: Boolean = false) {
    private var pos = -1
    private var ch = 0
    private var str = ""

    private fun nextChar() {
        pos++
        ch = if (pos < str.length) str[pos].code else -1
    }

    private fun eat(charToEat: Int): Boolean {
        while (ch == ' '.code) nextChar()
        if (ch == charToEat) {
            nextChar()
            return true
        }
        return false
    }

    fun evaluate(expression: String): Double {
        if (expression.trim().isEmpty()) return 0.0
        str = preprocess(expression)
        pos = -1
        nextChar()
        val x = parseExpression()
        if (pos < str.length) {
            throw IllegalArgumentException("Unexpected: '${str[pos]}' at pos $pos")
        }
        if (x.isNaN() || x.isInfinite()) {
            throw ArithmeticException("Undefined result")
        }
        return x
    }

    private fun preprocess(expr: String): String {
        var clean = expr
            .replace("×", "*")
            .replace("÷", "/")
            .replace("−", "-")
            .replace("π", "PI_CONST")
            .replace("e", "E_CONST")
            .replace("√", "sqrt")

        val sb = StringBuilder()
        for (i in clean.indices) {
            val curr = clean[i]
            sb.append(curr)
            if (i < clean.length - 1) {
                val next = clean[i + 1]
                
                // Determine if a multiplication sign should be inserted implicitly
                val currEndsFactor = curr.isDigit() || curr == ')' || curr == '%' || curr == '!' || curr == '_'
                val nextStartsFactor = next.isDigit() || next == '(' || next == 'P' || next == 'E' || next == 's' || next == 'c' || next == 't' || next == 'l' || next == 'a'

                if (currEndsFactor && nextStartsFactor) {
                    sb.append("*")
                }
            }
        }
        return sb.toString()
    }

    private fun parseExpression(): Double {
        var x = parseTerm()
        while (true) {
            if (eat('+'.code)) x += parseTerm()
            else if (eat('-'.code)) x -= parseTerm()
            else break
        }
        return x
    }

    private fun parseTerm(): Double {
        var x = parseFactor()
        while (true) {
            if (eat('*'.code)) x *= parseFactor()
            else if (eat('/'.code)) {
                val divisor = parseFactor()
                if (divisor == 0.0) throw ArithmeticException("Division by zero")
                x /= divisor
            } else break
        }
        return x
    }

    private fun parseFactor(): Double {
        if (eat('+'.code)) return parseFactor()
        if (eat('-'.code)) return -parseFactor()

        var x: Double
        val startPos = pos
        if (eat('('.code)) {
            x = parseExpression()
            eat(')'.code)
        } else if ((ch >= '0'.code && ch <= '9'.code) || ch == '.'.code) {
            while ((ch >= '0'.code && ch <= '9'.code) || ch == '.'.code) nextChar()
            x = str.substring(startPos, pos).toDouble()
        } else if ((ch >= 'a'.code && ch <= 'z'.code) || ch == '_'.code || (ch >= 'A'.code && ch <= 'Z'.code)) {
            while ((ch >= 'a'.code && ch <= 'z'.code) || ch == '_'.code || (ch >= 'A'.code && ch <= 'Z'.code)) nextChar()
            val name = str.substring(startPos, pos)
            x = if (name == "PI_CONST") {
                Math.PI
            } else if (name == "E_CONST") {
                Math.E
            } else {
                val arg = parseFactor()
                evaluateFunction(name, arg)
            }
        } else {
            throw IllegalArgumentException("Unexpected char: '${ch.toChar()}'")
        }

        // Postfix and power operations
        while (true) {
            if (eat('^'.code)) {
                val exponent = parseFactor()
                x = x.pow(exponent)
            } else if (eat('%'.code)) {
                x /= 100.0
            } else if (eat('!'.code)) {
                x = factorial(x)
            } else {
                break
            }
        }

        return x
    }

    private fun evaluateFunction(name: String, arg: Double): Double {
        return when (name) {
            "sin" -> {
                val angle = if (isDegrees) Math.toRadians(arg) else arg
                sin(angle)
            }
            "cos" -> {
                val angle = if (isDegrees) Math.toRadians(arg) else arg
                cos(angle)
            }
            "tan" -> {
                val angle = if (isDegrees) Math.toRadians(arg) else arg
                if (isDegrees && (abs(arg % 180.0) == 90.0)) {
                    throw ArithmeticException("Tangent undefined")
                }
                tan(angle)
            }
            "sqrt" -> {
                if (arg < 0.0) throw ArithmeticException("Imaginary number error")
                sqrt(arg)
            }
            "log" -> {
                if (arg <= 0.0) throw ArithmeticException("Domain error")
                log10(arg)
            }
            "ln" -> {
                if (arg <= 0.0) throw ArithmeticException("Domain error")
                ln(arg)
            }
            "asin" -> {
                if (arg < -1.0 || arg > 1.0) throw ArithmeticException("Domain error")
                val res = asin(arg)
                if (isDegrees) Math.toDegrees(res) else res
            }
            "acos" -> {
                if (arg < -1.0 || arg > 1.0) throw ArithmeticException("Domain error")
                val res = acos(arg)
                if (isDegrees) Math.toDegrees(res) else res
            }
            "atan" -> {
                val res = atan(arg)
                if (isDegrees) Math.toDegrees(res) else res
            }
            else -> throw IllegalArgumentException("Unknown function: $name")
        }
    }

    private fun factorial(n: Double): Double {
        val intN = n.roundToInt()
        if (abs(n - intN) > 1e-9 || n < 0.0) {
            throw IllegalArgumentException("Must be integer ≥ 0")
        }
        if (intN > 170) throw ArithmeticException("Overflow")
        var result = 1.0
        for (i in 1..intN) {
            result *= i
        }
        return result
    }
}
