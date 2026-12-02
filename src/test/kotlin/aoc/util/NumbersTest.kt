package aoc.util

import java.math.BigInteger
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertTrue

class NumbersTest {
    @Test
    fun `powers are exact including zero and negative bases`() {
        assertEquals(1L, 0L.pow(0))
        assertEquals(1L, 7L.pow(0))
        assertEquals(-8L, (-2L).pow(3))
        assertEquals(16L, (-2L).pow(4))
        assertEquals(Long.MIN_VALUE, (-2L).pow(63))
        assertEquals(Long.MAX_VALUE, Long.MAX_VALUE.pow(1))
        assertEquals(Long.MIN_VALUE, Long.MIN_VALUE.pow(1))
        assertEquals(1L, 1L.pow(Int.MAX_VALUE))
        assertFailsWith<IllegalArgumentException> { 2L.pow(-1) }
        assertFailsWith<ArithmeticException> { 2L.pow(63) }
        assertFailsWith<ArithmeticException> { Long.MAX_VALUE.pow(2) }
    }

    @Test
    fun `intersection respects inclusive endpoints and empty ranges`() {
        assertEquals(3L..5L, (1L..5L).intersection(3L..8L))
        assertEquals(5L..5L, (1L..5L).intersection(5L..8L))
        assertTrue((1L..4L).intersection(5L..8L).isEmpty())
        assertTrue(LongRange.EMPTY.intersection(Long.MIN_VALUE..Long.MAX_VALUE).isEmpty())
        assertEquals(Long.MIN_VALUE..Long.MAX_VALUE,
            (Long.MIN_VALUE..Long.MAX_VALUE).intersection(Long.MIN_VALUE..Long.MAX_VALUE))
    }

    @Test
    fun `subtraction handles splits coverage empties and extreme endpoints`() {
        val all = Long.MIN_VALUE..Long.MAX_VALUE
        assertEquals(listOf(1L..2L, 6L..8L), (1L..8L).subtract(3L..5L))
        assertEquals(listOf(1L..8L), (1L..8L).subtract(9L..12L))
        assertEquals(listOf(1L..8L), (1L..8L).subtract(LongRange.EMPTY))
        assertEquals(emptyList(), LongRange.EMPTY.subtract(all))
        assertEquals(emptyList(), all.subtract(all))
        assertEquals(listOf((Long.MIN_VALUE + 1)..Long.MAX_VALUE), all.subtract(Long.MIN_VALUE..Long.MIN_VALUE))
        assertEquals(listOf(Long.MIN_VALUE..(Long.MAX_VALUE - 1)), all.subtract(Long.MAX_VALUE..Long.MAX_VALUE))
        assertEquals(listOf(Long.MIN_VALUE..-1L, 1L..Long.MAX_VALUE), all.subtract(0L..0L))
        assertEquals(listOf(1L..4L), (1L..5L).subtract(5L..9L))
        assertEquals(listOf(3L..5L), (1L..5L).subtract(-1L..2L))
    }

    @Test
    fun `subtraction agrees with set difference on small inclusive ranges`() {
        val ranges = (-3L..3L).flatMap { start -> (-3L..3L).map { end -> start..end } }
        for (source in ranges) {
            for (removed in ranges) {
                val result = source.subtract(removed)
                assertEquals(source.filterNot { it in removed }, result.flatMap { it.toList() })
                assertTrue(result.size <= 2 && result.none { it.isEmpty() })
            }
        }
    }

    @Test
    fun `chinese remainder supports shared factors normalized residues and empty systems`() {
        assertEquals(Congruence(23.toBigInteger(), 105.toBigInteger()),
            chineseRemainder(listOf(congruence(2, 3), congruence(3, 5), congruence(2, 7))))
        assertEquals(Congruence(8.toBigInteger(), 18.toBigInteger()),
            chineseRemainder(listOf(congruence(2, 6), congruence(8, 9))))
        assertNull(chineseRemainder(listOf(congruence(1, 2), congruence(0, 4))))
        assertEquals(congruence(0, 1), chineseRemainder(emptyList()))
        assertEquals(congruence(4, 5), chineseRemainder(listOf(congruence(-1, 5), congruence(9, 5))))
        assertEquals(congruence(0, 1), chineseRemainder(listOf(congruence(-7, 1))))
        assertFailsWith<IllegalArgumentException> { congruence(0, 0) }
        assertFailsWith<IllegalArgumentException> { congruence(0, -1) }
    }

    @Test
    fun `chinese remainder does not narrow large values to long`() {
        val a = BigInteger.ONE.shiftLeft(80)
        val b = a + BigInteger.ONE
        val result = chineseRemainder(listOf(Congruence(BigInteger.ONE, a), Congruence(BigInteger.TWO, b)))!!
        assertEquals(a * b, result.modulus)
        assertEquals(BigInteger.ONE, result.remainder.mod(a))
        assertEquals(BigInteger.TWO, result.remainder.mod(b))
        assertTrue(result.remainder.signum() >= 0 && result.remainder < result.modulus)
    }

    private fun congruence(remainder: Long, modulus: Long) =
        Congruence(remainder.toBigInteger(), modulus.toBigInteger())
}
