package com.SysArchX.calculadora.engine

import java.math.BigDecimal
import java.math.MathContext

/**
 * Motor de cálculo preciso (BigDecimal).
 *
 * Suporta: + - * / ^ (potência, associativa à direita), parênteses,
 * constantes e (com parênteses) as funções sin, cos, tan, log, sqrt,
 * e o operador '%' como "dividir o literal imediatamente anterior por 100".
 *
 * Exemplos: "2 + 3 * 4", "(1 + 2) * 3", "2 ^ 10", "50%", "e", "pi".
 */
object CalculatorEngine {

    private val HUNDRED = BigDecimal("100")
    private val E_CONST = BigDecimal("2.718281828459045235360287471352662497757")
    private val PI_CONST = BigDecimal("3.141592653589793238462643383279502884197")
    private val ZERO_EPSILON = BigDecimal("1e-40")
    private val MC = MathContext(50)

    class SyntaxException(message: String) : RuntimeException(message)

    // ---------- Tokenização ----------

    private fun tokenize(input: String): List<String> {
        val tokens = mutableListOf<String>()
        var i = 0
        val n = input.length
        while (i < n) {
            val c = input[i]
            when {
                c.isWhitespace() -> i++
                c.isDigit() || c == '.' -> {
                    val start = i
                    var dots = 0
                    while (i < n && (input[i].isDigit() || input[i] == '.')) {
                        if (input[i] == '.') dots++
                        i++
                    }
                    val text = input.substring(start, i)
                    if (dots > 1 || text == "." || text.startsWith(".") || text.endsWith(".")) {
                        throw SyntaxException("número inválido: $text")
                    }
                    tokens.add(text)
                }
                c in "+-*/%^()" -> {
                    tokens.add(c.toString())
                    i++
                }
                else -> {
                    val start = i
                    while (i < n && (input[i].isLetter() || input[i] == '_')) i++
                    if (start == i) throw SyntaxException("caractere inesperado: $c")
                    tokens.add(input.substring(start, i).lowercase())
                }
            }
        }
        return tokens
    }

    // ---------- Parser (recursivo-descente) ----------

    private class Parser(private val tokens: List<String>) {
        private var pos = 0

        fun parse(): BigDecimal {
            if (tokens.isEmpty()) throw SyntaxException("expressão vazia")
            val value = parseExpr()
            if (pos != tokens.size) throw SyntaxException("tokens não consumidos: ${tokens.drop(pos)}")
            return value
        }

        private fun peek(): String? = tokens.getOrNull(pos)

        private fun next(): String {
            val t = peek() ?: throw SyntaxException("fim da expressão")
            pos++
            return t
        }

        private fun expect(token: String) {
            val t = next()
            if (t != token) throw SyntaxException("esperado '$token', encontrado '$t'")
        }

        // expr := term (('+'|'-') term)*
        private fun parseExpr(): BigDecimal {
            var left = parseTerm()
            while (true) {
                val t = peek()
                if (t == "+" || t == "-") {
                    next()
                    val right = parseTerm()
                    left = if (t == "+") left.add(right) else left.subtract(right)
                } else break
            }
            return left
        }

        // term := unary (('*'|'/') unary)*
        private fun parseTerm(): BigDecimal {
            var left = parseUnary()
            while (true) {
                val t = peek()
                if (t == "*" || t == "/") {
                    next()
                    val right = parseUnary()
                    left = if (t == "*") left.multiply(right) else divide(left, right)
                } else break
            }
            return left
        }

        // unary := ('-'|'+') unary | power
        private fun parseUnary(): BigDecimal {
            val t = peek()
            if (t == "-" || t == "+") {
                next()
                val v = parseUnary()
                return if (t == "-") v.negate() else v
            }
            return parsePower()
        }

        // power := primary ('^' unary)?   (associativa à direita)
        private fun parsePower(): BigDecimal {
            val base = parsePrimary()
            if (peek() == "^") {
                next()
                val exponent = parseUnary()
                return power(base, exponent)
            }
            return base
        }

        private fun parsePrimary(): BigDecimal {
            val t = next()
            if (isNumberToken(t)) {
                var value = parseNumberToken(t)
                if (peek() == "%") {
                    next()
                    value = value.divide(HUNDRED, MathContext(50))
                }
                return value
            }
            return when {
                t == "(" -> {
                    val v = parseExpr()
                    expect(")")
                    v
                }
                t == "e" -> E_CONST
                t == "pi" -> PI_CONST
                t in listOf("sin", "cos", "tan", "log", "sqrt") -> {
                    expect("(")
                    val arg = parseExpr()
                    expect(")")
                    when (t) {
                        "sin" -> sin(arg)
                        "cos" -> cos(arg)
                        "tan" -> tan(arg)
                        "log" -> log(arg)
                        else -> sqrt(arg)
                    }
                }
                else -> throw SyntaxException("token inesperado: $t")
            }
        }

        private fun isNumberToken(t: String): Boolean {
            if (t.isEmpty()) return false
            if (!t[0].isDigit() && t[0] != '.') return false
            return t.all { it.isDigit() || it == '.' }
        }

        private fun parseNumberToken(text: String): BigDecimal {
            return try {
                BigDecimal(text)
            } catch (e: NumberFormatException) {
                throw SyntaxException("número inválido: $text")
            }
        }
    }

    // ---------- Operações numéricas ----------

    private fun divide(a: BigDecimal, b: BigDecimal): BigDecimal {
        if (b.signum() == 0) throw ArithmeticException("divisão por zero")
        return a.divide(b, MathContext(50))
    }

    private fun power(base: BigDecimal, exponent: BigDecimal): BigDecimal {
        if (exponent.stripTrailingZeros().scale() <= 0) {
            val exp = exponent.intValueExact()
            if (exp in -1000..1000) return base.pow(exp)
        }
        if (base.signum() == 0) throw ArithmeticException("0 elevado a expoente não inteiro")
        if (base.signum() < 0) throw ArithmeticException("base negativa com expoente não inteiro")
        return exp(exponent.multiply(ln(base)))
    }

    /** Logaritmo natural com precisão BigDecimal (redução por raízes + série de atanh). */
    private fun ln(x: BigDecimal): BigDecimal {
        if (x.signum() <= 0) throw ArithmeticException("ln: argumento <= 0")
        if (x.compareTo(BigDecimal.ONE) == 0) return BigDecimal.ZERO
        if (x < BigDecimal.ONE) return ln(BigDecimal.ONE.divide(x, MC)).negate()
        var k = 0
        var y = x
        val two = BigDecimal.valueOf(2)
        while (y > two) {
            y = y.sqrt(MC)
            k++
        }
        val t = y.subtract(BigDecimal.ONE).divide(y.add(BigDecimal.ONE), MC)
        val t2 = t.multiply(t)
        var term = t
        var sum = BigDecimal.ZERO
        var n = 1
        while (true) {
            val add = term.divide(BigDecimal(n), MC)
            if (add.abs() < ZERO_EPSILON) break
            sum = sum.add(add)
            term = term.multiply(t2)
            n += 2
        }
        return sum.multiply(two).multiply(two.pow(k))
    }

    /** Exponencial com precisão BigDecimal (redução de intervalo + série de Taylor). */
    private fun exp(x: BigDecimal): BigDecimal {
        if (x.signum() == 0) return BigDecimal.ONE
        val two = BigDecimal.valueOf(2)
        var k = 0
        var y = x
        while (y.abs() > BigDecimal("0.5")) {
            y = y.divide(two, MC)
            k++
        }
        var sum = BigDecimal.ONE
        var term = BigDecimal.ONE
        var n = 1
        while (true) {
            term = term.multiply(y).divide(BigDecimal(n), MC)
            if (term.abs() < ZERO_EPSILON) break
            sum = sum.add(term)
            n++
        }
        repeat(k) { sum = sum.multiply(sum) }
        return sum
    }

    // Funções (séries de Taylor)
    private fun sin(x: BigDecimal): BigDecimal {
        var sum = BigDecimal.ZERO
        var term = x // x^1 / 1!
        var sign = 1
        var n = 1
        while (true) {
            sum = sum.add(term.multiply(BigDecimal.valueOf(sign.toLong())))
            term = term.multiply(x).multiply(x).divide(BigDecimal(n + 1).multiply(BigDecimal(n + 2)), MathContext(50))
            sign = -sign
            n += 2
            if (term.abs() < ZERO_EPSILON) break
        }
        return sum
    }

    private fun cos(x: BigDecimal): BigDecimal {
        var sum = BigDecimal.ONE // n = 0: +1
        var term = BigDecimal.ONE
        var sign = -1
        var n = 0
        while (true) {
            term = term.divide(BigDecimal(n + 1).multiply(BigDecimal(n + 2)), MathContext(50)).multiply(x).multiply(x)
            n += 2
            if (term.abs() < ZERO_EPSILON) break
            sum = sum.add(term.multiply(BigDecimal.valueOf(sign.toLong())))
            sign = -sign
        }
        return sum
    }

    private fun tan(x: BigDecimal): BigDecimal {
        val s = sin(x)
        val c = cos(x)
        if (c.signum() == 0) throw ArithmeticException("tan: base nula")
        return s.divide(c, MathContext(50))
    }

    private fun log(x: BigDecimal): BigDecimal {
        if (x.signum() <= 0) throw ArithmeticException("log: argumento <= 0")
        return ln(x)
    }

    private fun sqrt(x: BigDecimal): BigDecimal {
        if (x.signum() < 0) throw ArithmeticException("sqrt: argumento negativo")
        if (x.signum() == 0) return BigDecimal.ZERO
        return x.sqrt(MathContext(50))
    }

    // ---------- API pública ----------

    /** Aceita símbolos da interface (÷ × −) e números formatados em pt-BR. */
    private fun normalize(input: String): String {
        var s = input
            .replace('÷', '/')
            .replace('×', '*')
            .replace('−', '-')
            .replace('–', '-')
            .replace('—', '-')
        if (',' in s) {
            s = Regex("""-?\d{1,3}(\.\d{3})+(,\d+)?""").replace(s) { m ->
                m.value.replace(".", "").replace(',', '.')
            }
            s = s.replace(',', '.')
        }
        return s
    }

    fun evaluate(expression: String): BigDecimal {
        val tokens = tokenize(normalize(expression))
        val parser = Parser(tokens)
        return parser.parse()
    }

    fun evaluateOrNull(expression: String): BigDecimal? = try {
        evaluate(expression)
    } catch (e: Exception) {
        null
    }

    fun parseNumber(text: String): BigDecimal? = try {
        BigDecimal(normalize(text))
    } catch (e: NumberFormatException) {
        null
    }
}
