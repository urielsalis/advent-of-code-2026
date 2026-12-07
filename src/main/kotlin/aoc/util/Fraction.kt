package aoc.util

import java.lang.Math.addExact
import java.lang.Math.multiplyExact
import java.lang.Math.negateExact

/** Exact rational number in lowest terms with a positive denominator. Overflow throws ArithmeticException. */
class Fraction private constructor(val numerator: Long, val denominator: Long) : Comparable<Fraction> {
    companion object {
        val ZERO = Fraction(0, 1)
        val ONE = Fraction(1, 1)

        /** @throws ArithmeticException if [denominator] is zero. */
        fun of(numerator: Long, denominator: Long = 1): Fraction {
            if (denominator == 0L) throw ArithmeticException("Denominator must not be zero")
            val gcd = gcd(numerator, denominator)
            val reducedNumerator = numerator / gcd
            val reducedDenominator = denominator / gcd
            return if (reducedDenominator < 0) {
                Fraction(negateExact(reducedNumerator), negateExact(reducedDenominator))
            } else {
                Fraction(reducedNumerator, reducedDenominator)
            }
        }
    }

    val isZero: Boolean get() = numerator == 0L

    operator fun plus(other: Fraction): Fraction {
        val common = lcm(denominator, other.denominator)
        return of(
            addExact(
                multiplyExact(numerator, common / denominator),
                multiplyExact(other.numerator, common / other.denominator),
            ),
            common,
        )
    }

    operator fun minus(other: Fraction): Fraction = this + -other

    operator fun times(other: Fraction): Fraction =
        of(multiplyExact(numerator, other.numerator), multiplyExact(denominator, other.denominator))

    // Multiplying by the reciprocal sends a zero divisor to of(), which rejects it.
    operator fun div(other: Fraction): Fraction =
        of(multiplyExact(numerator, other.denominator), multiplyExact(denominator, other.numerator))

    operator fun unaryMinus(): Fraction = Fraction(negateExact(numerator), denominator)

    // Denominators are always positive, so cross-multiplying preserves the order.
    override fun compareTo(other: Fraction): Int =
        multiplyExact(numerator, other.denominator).compareTo(multiplyExact(other.numerator, denominator))

    override fun equals(other: Any?): Boolean =
        other is Fraction && numerator == other.numerator && denominator == other.denominator

    override fun hashCode(): Int = 31 * numerator.hashCode() + denominator.hashCode()

    override fun toString(): String = if (denominator == 1L) "$numerator" else "$numerator/$denominator"
}

val Int.fraction: Fraction get() = Fraction.of(toLong())

val Long.fraction: Fraction get() = Fraction.of(this)
