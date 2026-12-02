package aoc.util

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class MathTest {
    @Test
    fun `gcd is nonnegative with zero and negative inputs`() {
        assertEquals(6L, gcd(-54, 24))
        assertEquals(6L, gcd(54, -24))
        assertEquals(6L, gcd(-54, -24))
        assertEquals(0L, gcd(0, 0))
        assertEquals(7L, gcd(0, -7))
        assertEquals(7L, gcd(-7, 0))
        assertEquals(2L, gcd(Long.MIN_VALUE, 2))
        assertFailsWith<ArithmeticException> { gcd(Long.MIN_VALUE, 0) }
        assertFailsWith<ArithmeticException> { gcd(Long.MIN_VALUE, Long.MIN_VALUE) }
    }

    @Test
    fun `lcm normalizes signs handles zero and checks final overflow`() {
        assertEquals(42L, lcm(-21, 6))
        assertEquals(42L, lcm(21, -6))
        assertEquals(42L, lcm(-21, -6))
        assertEquals(0L, lcm(0, 0))
        assertEquals(0L, lcm(Long.MIN_VALUE, 0))
        assertEquals(0L, lcm(0, Long.MIN_VALUE))
        assertEquals(Long.MAX_VALUE, lcm(Long.MAX_VALUE, Long.MAX_VALUE))
        assertFailsWith<ArithmeticException> { lcm(Long.MAX_VALUE, 2) }
        assertFailsWith<ArithmeticException> { lcm(Long.MIN_VALUE, 1) }
    }

    @Test
    fun `positive mod requires a positive modulus and handles long extremes`() {
        assertEquals(2L, positiveMod(-1, 3))
        assertEquals(0L, positiveMod(-6, 3))
        assertEquals(1L, positiveMod(7, 3))
        assertEquals(0L, positiveMod(Long.MIN_VALUE, 1))
        assertEquals(Long.MAX_VALUE - 1, positiveMod(Long.MIN_VALUE, Long.MAX_VALUE))
        assertFailsWith<IllegalArgumentException> { positiveMod(1, 0) }
        assertFailsWith<IllegalArgumentException> { positiveMod(1, -3) }
    }

    @Test
    fun `merge ranges handles empty input and ignores empty ranges`() {
        assertEquals(emptyList(), mergeRanges(emptyList()))
        assertEquals(emptyList(), mergeRanges(listOf(5L..4L)))
        assertEquals(listOf(1L..2L), mergeRanges(listOf(1L..2L, 9L..8L)))
    }

    @Test
    fun `merge ranges sorts and merges overlap containment duplicates and adjacency`() {
        val ranges = listOf(10L..12L, 3L..4L, 1L..3L, 2L..2L, 4L..4L, 5L..6L)
        assertEquals(listOf(1L..6L, 10L..12L), mergeRanges(ranges))
        assertEquals(listOf(1L..2L, 4L..5L), mergeRanges(listOf(4L..5L, 1L..2L)))
    }

    @Test
    fun `merge ranges never wraps around long bounds`() {
        assertEquals(listOf(Long.MIN_VALUE..Long.MIN_VALUE, Long.MAX_VALUE..Long.MAX_VALUE),
            mergeRanges(listOf(Long.MAX_VALUE..Long.MAX_VALUE, Long.MIN_VALUE..Long.MIN_VALUE)))
        assertEquals(listOf((Long.MAX_VALUE - 1)..Long.MAX_VALUE),
            mergeRanges(listOf(Long.MAX_VALUE..Long.MAX_VALUE, (Long.MAX_VALUE - 1)..Long.MAX_VALUE)))
        assertEquals(listOf(Long.MIN_VALUE..Long.MAX_VALUE),
            mergeRanges(listOf(Long.MIN_VALUE..0L, 1L..Long.MAX_VALUE)))
    }
}
