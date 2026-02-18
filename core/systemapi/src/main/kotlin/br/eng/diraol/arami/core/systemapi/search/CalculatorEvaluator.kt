package br.eng.diraol.arami.core.systemapi.search

import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CalculatorEvaluator @Inject constructor() {

    private val mathPattern = Regex("""^[\d\s+\-*/().,%]+$""")

    fun isExpression(input: String): Boolean =
        input.isNotBlank() && mathPattern.matches(input.trim()) && input.any { it in "+-*/" }

    fun evaluate(expression: String): String? {
        return runCatching {
            val result = evaluateExpression(expression.trim())
            if (result == result.toLong().toDouble()) {
                result.toLong().toString()
            } else {
                "%.6f".format(result).trimEnd('0').trimEnd('.')
            }
        }.getOrNull()
    }

    private fun evaluateExpression(expr: String): Double {
        val tokens = tokenize(expr)
        val pos = intArrayOf(0)
        return parseAddSub(tokens, pos)
    }

    private fun tokenize(expr: String): List<String> {
        val tokens = mutableListOf<String>()
        var i = 0
        val cleaned = expr.replace(" ", "").replace(",", "")
        while (i < cleaned.length) {
            val c = cleaned[i]
            if (c.isDigit() || c == '.') {
                val start = i
                while (i < cleaned.length && (cleaned[i].isDigit() || cleaned[i] == '.')) i++
                tokens.add(cleaned.substring(start, i))
            } else {
                tokens.add(c.toString())
                i++
            }
        }
        return tokens
    }

    private fun parseAddSub(tokens: List<String>, pos: IntArray): Double {
        var result = parseMulDiv(tokens, pos)
        while (pos[0] < tokens.size && tokens[pos[0]] in listOf("+", "-")) {
            val op = tokens[pos[0]++]
            val right = parseMulDiv(tokens, pos)
            result = if (op == "+") result + right else result - right
        }
        return result
    }

    private fun parseMulDiv(tokens: List<String>, pos: IntArray): Double {
        var result = parseUnary(tokens, pos)
        while (pos[0] < tokens.size && tokens[pos[0]] in listOf("*", "/", "%")) {
            val op = tokens[pos[0]++]
            val right = parseUnary(tokens, pos)
            result = when (op) {
                "*" -> result * right
                "/" -> result / right
                "%" -> result % right
                else -> result
            }
        }
        return result
    }

    private fun parseUnary(tokens: List<String>, pos: IntArray): Double {
        if (pos[0] < tokens.size && tokens[pos[0]] == "-") {
            pos[0]++
            return -parsePrimary(tokens, pos)
        }
        if (pos[0] < tokens.size && tokens[pos[0]] == "+") {
            pos[0]++
        }
        return parsePrimary(tokens, pos)
    }

    private fun parsePrimary(tokens: List<String>, pos: IntArray): Double {
        if (pos[0] < tokens.size && tokens[pos[0]] == "(") {
            pos[0]++
            val result = parseAddSub(tokens, pos)
            if (pos[0] < tokens.size && tokens[pos[0]] == ")") pos[0]++
            return result
        }
        return tokens[pos[0]++].toDouble()
    }
}
