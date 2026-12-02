package aoc.util

import java.math.BigInteger

/** Nonnegative GCD; gcd(0, 0) = 0. Throws ArithmeticException if the result cannot fit in Long. */
fun gcd(a: Long, b: Long): Long = BigInteger.valueOf(a).gcd(BigInteger.valueOf(b)).longValueExact()

/** Nonnegative LCM; zero if either input is zero. Throws ArithmeticException on result overflow. */
fun lcm(a: Long, b: Long): Long {
    if (a == 0L || b == 0L) return 0L
    val first = BigInteger.valueOf(a).abs()
    val second = BigInteger.valueOf(b).abs()
    return first.divide(first.gcd(second)).multiply(second).longValueExact()
}

/** Returns a value in 0 until modulus. The modulus must be strictly positive. */
fun positiveMod(value: Long, modulus: Long): Long {
    require(modulus > 0L) { "Modulus must be positive: $modulus" }
    return Math.floorMod(value, modulus)
}

/** Sorted union of inclusive ranges, merging overlap and adjacency and ignoring empty ranges. */
fun mergeRanges(ranges: Iterable<LongRange>): List<LongRange> {
    val sorted = ranges.filterNot { it.isEmpty() }.sortedBy { it.first }
    val merged = mutableListOf<LongRange>()
    for (range in sorted) {
        val last = merged.lastOrNull()
        if (last == null) {
            merged.add(range)
        } else if (range.first <= last.last || (last.last != Long.MAX_VALUE && range.first == last.last + 1)) {
            merged[merged.lastIndex] = last.first..maxOf(last.last, range.last)
        } else {
            merged.add(range)
        }
    }
    return merged
}
