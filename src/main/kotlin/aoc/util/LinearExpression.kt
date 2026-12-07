package aoc.util

/**
 * Builder for [LinearEquation]s that reads like the maths:
 * `2 * variable("a") - variable("b") eq 0`.
 */
class LinearExpression<V>(private val terms: Map<V, Fraction>) {
    operator fun plus(other: LinearExpression<V>): LinearExpression<V> =
        LinearExpression((terms.keys + other.terms.keys).associateWith { coefficientOf(it) + other.coefficientOf(it) })

    operator fun minus(other: LinearExpression<V>): LinearExpression<V> = this + -other

    operator fun unaryMinus(): LinearExpression<V> = times(-1)

    operator fun times(factor: Int): LinearExpression<V> =
        LinearExpression(terms.mapValues { it.value * factor.fraction })

    infix fun eq(constant: Int): LinearEquation<V> = LinearEquation.of(terms, constant.fraction)

    private fun coefficientOf(variable: V): Fraction = terms[variable] ?: Fraction.ZERO
}

fun <V> variable(name: V): LinearExpression<V> = LinearExpression(mapOf(name to Fraction.ONE))

operator fun <V> Int.times(expression: LinearExpression<V>): LinearExpression<V> = expression * this
