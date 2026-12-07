package aoc.util

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class FractionTest {
    @Test
    fun `of reduces to lowest terms`() {
        val half = Fraction.of(2, 4)
        assertEquals(1L, half.numerator)
        assertEquals(2L, half.denominator)
    }

    @Test
    fun `of keeps the sign on the numerator`() {
        val negativeHalf = Fraction.of(1, -2)
        assertEquals(-1L, negativeHalf.numerator)
        assertEquals(2L, negativeHalf.denominator)
    }

    @Test
    fun `two negatives make a positive`() {
        assertEquals(Fraction.of(1, 2), Fraction.of(-1, -2))
    }

    @Test
    fun `zero has a single canonical form`() {
        val zero = Fraction.of(0, -5)
        assertEquals(0L, zero.numerator)
        assertEquals(1L, zero.denominator)
    }

    @Test
    fun `of rejects a zero denominator`() {
        assertFailsWith<ArithmeticException> { Fraction.of(1, 0) }
    }

    @Test
    fun `ZERO and ONE constants`() {
        assertEquals(Fraction.of(0), Fraction.ZERO)
        assertEquals(Fraction.of(1), Fraction.ONE)
    }

    @Test
    fun `isZero is true only for zero`() {
        assertTrue(Fraction.of(0, 7).isZero)
        assertFalse(Fraction.of(1, 7).isZero)
    }

    @Test
    fun `equal values are equal and share a hashCode`() {
        val a = Fraction.of(6, 8)
        val b = Fraction.of(-3, -4)
        assertEquals(a, b)
        assertEquals(a.hashCode(), b.hashCode())
        assertNotEquals(Fraction.of(3, 4), Fraction.of(4, 3))
    }

    @Test
    fun `plus adds across different denominators`() {
        assertEquals(Fraction.of(5, 6), Fraction.of(1, 2) + Fraction.of(1, 3))
    }

    @Test
    fun `plus can cancel to zero`() {
        assertTrue((Fraction.of(1, 3) + Fraction.of(-1, 3)).isZero)
    }

    @Test
    fun `minus subtracts`() {
        assertEquals(Fraction.of(-1, 6), Fraction.of(1, 3) - Fraction.of(1, 2))
    }

    @Test
    fun `times multiplies and reduces`() {
        assertEquals(Fraction.of(1, 2), Fraction.of(2, 3) * Fraction.of(3, 4))
    }

    @Test
    fun `div multiplies by the reciprocal`() {
        assertEquals(Fraction.of(8, 9), Fraction.of(2, 3) / Fraction.of(3, 4))
    }

    @Test
    fun `div by a negative keeps the denominator positive`() {
        val result = Fraction.of(1, 2) / Fraction.of(-3)
        assertEquals(-1L, result.numerator)
        assertEquals(6L, result.denominator)
    }

    @Test
    fun `div by zero fails`() {
        assertFailsWith<ArithmeticException> { Fraction.ONE / Fraction.ZERO }
    }

    @Test
    fun `unaryMinus negates`() {
        assertEquals(Fraction.of(-2, 5), -Fraction.of(2, 5))
    }

    @Test
    fun `compareTo orders by value not by representation`() {
        assertTrue(Fraction.of(1, 3) < Fraction.of(1, 2))
        assertTrue(Fraction.of(-1, 2) < Fraction.of(-1, 3))
        assertEquals(0, Fraction.of(2, 4).compareTo(Fraction.of(1, 2)))
    }

    @Test
    fun `toString shows integers without a denominator`() {
        assertEquals("3", Fraction.of(6, 2).toString())
        assertEquals("-3", Fraction.of(-3).toString())
    }

    @Test
    fun `toString shows proper fractions as n over d`() {
        assertEquals("7/2", Fraction.of(7, 2).toString())
        assertEquals("-7/2", Fraction.of(7, -2).toString())
    }

    @Test
    fun `Int and Long extensions build whole fractions`() {
        assertEquals(Fraction.of(5), 5.fraction)
        assertEquals(Fraction.of(-5), (-5L).fraction)
    }

    @Test
    fun `arithmetic overflow fails instead of wrapping`() {
        val big = Long.MAX_VALUE.fraction
        assertFailsWith<ArithmeticException> { big + big }
        assertFailsWith<ArithmeticException> { big * 2.fraction }
    }
}
