package aoc.util

/**
 * Sparse linear equation: sum of coefficient * variable over [terms] equals [constant].
 * Never stores zero coefficients.
 */
class LinearEquation<V> private constructor(val terms: Map<V, Fraction>, val constant: Fraction) {
    companion object {
        fun <V> of(terms: Map<V, Fraction>, constant: Fraction): LinearEquation<V> =
            LinearEquation(terms.filterValues { !it.isZero }, constant)
    }

    val variables: Set<V> get() = terms.keys

    /** True for 0 = c with c != 0. */
    val isContradiction: Boolean get() = terms.isEmpty() && !constant.isZero

    fun coefficientOf(variable: V): Fraction = terms[variable] ?: Fraction.ZERO

    fun scaledBy(factor: Fraction): LinearEquation<V> =
        of(terms.mapValues { (_, coefficient) -> coefficient * factor }, constant * factor)

    operator fun plus(other: LinearEquation<V>): LinearEquation<V> = of(
        (variables + other.variables).associateWith { coefficientOf(it) + other.coefficientOf(it) },
        constant + other.constant,
    )

    /** Rescales so [variable] has coefficient 1. */
    fun solvedFor(variable: V): LinearEquation<V> = scaledBy(Fraction.ONE / coefficientOf(variable))

    /** Removes [variable] using [solution], an equation already [solvedFor] it. */
    fun substituting(variable: V, solution: LinearEquation<V>): LinearEquation<V> =
        this + solution.scaledBy(-coefficientOf(variable))

    /** Readable form for debugging, e.g. "x - 2*y = 1/2". */
    override fun toString(): String {
        if (terms.isEmpty()) return "0 = $constant"
        val left = terms.entries.withIndex().joinToString("") { (position, term) ->
            val (variable, coefficient) = term
            val negative = coefficient < Fraction.ZERO
            val magnitude = if (negative) -coefficient else coefficient
            val sign = when {
                position == 0 -> if (negative) "-" else ""
                negative -> " - "
                else -> " + "
            }
            sign + (if (magnitude == Fraction.ONE) "" else "$magnitude*") + variable
        }
        return "$left = $constant"
    }
}
