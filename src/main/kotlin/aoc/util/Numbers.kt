package aoc.util

import java.math.BigInteger

/** Exact integer power. Requires a nonnegative exponent; 0^0 is 1. Throws on Long overflow. */
fun Long.pow(exponent: Int): Long {
    require(exponent >= 0) { "Exponent must be nonnegative: $exponent" }
    var remaining = exponent
    var base = this
    var result = 1L
    while (remaining > 0) {
        if (remaining and 1 != 0) result = Math.multiplyExact(result, base)
        remaining = remaining ushr 1
        if (remaining > 0) base = Math.multiplyExact(base, base)
    }
    return result
}

/** Inclusive intersection; disjoint or empty inputs produce [LongRange.EMPTY]. */
fun LongRange.intersection(other: LongRange): LongRange {
    if (isEmpty() || other.isEmpty()) return LongRange.EMPTY
    val start = maxOf(first, other.first)
    val end = minOf(last, other.last)
    return if (start <= end) start..end else LongRange.EMPTY
}

/** The zero, one or two inclusive ranges left after removing [other], in ascending order. */
fun LongRange.subtract(other: LongRange): List<LongRange> {
    if (isEmpty()) return emptyList()
    val overlap = intersection(other)
    return if (overlap.isEmpty()) {
        listOf(this)
    } else {
        buildList {
            if (first < overlap.first) add(first..(overlap.first - 1))
            if (overlap.last < last) add((overlap.last + 1)..last)
        }
    }
}

/** A residue class. Modulus must be positive; CRT normalizes the remainder. */
data class Congruence(val remainder: BigInteger, val modulus: BigInteger) {
    init {
        require(modulus.signum() > 0) { "Modulus must be positive: $modulus" }
    }
}

/**
 * Generalized Chinese remainder theorem, including noncoprime moduli.
 * Returns the least nonnegative solution and its period, or null for inconsistent constraints.
 * An empty system yields 0 modulo 1. All arithmetic is arbitrary precision.
 */
fun chineseRemainder(congruences: Iterable<Congruence>): Congruence? {
    var remainder = BigInteger.ZERO
    var modulus = BigInteger.ONE
    for (congruence in congruences) {
        val divisor = modulus.gcd(congruence.modulus)
        val difference = congruence.remainder - remainder
        if (difference.mod(divisor) != BigInteger.ZERO) return null
        val reducedModulus = congruence.modulus / divisor
        val multiplier = if (reducedModulus == BigInteger.ONE) {
            BigInteger.ZERO
        } else {
            (difference / divisor * (modulus / divisor).modInverse(reducedModulus)).mod(reducedModulus)
        }
        val period = modulus * reducedModulus
        remainder = (remainder + modulus * multiplier).mod(period)
        modulus = period
    }
    return Congruence(remainder, modulus)
}
