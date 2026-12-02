package aoc.util

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull

class AlgorithmsTest {
    @Test
    fun `memoize caches each key including null values`() {
        var calls = 0
        val cached = memoize<Int?, String?> { key -> calls++; key?.toString() }
        assertNull(cached(null))
        assertNull(cached(null))
        assertEquals("1", cached(1))
        assertEquals("1", cached(1))
        assertEquals(2, calls)
    }

    @Test
    fun `recursive memoization shares cache with recursive calls`() {
        var calls = 0
        val fib = memoizeRecursive<Int, Long> { n ->
            calls++
            if (n < 2) n.toLong() else this(n - 1) + this(n - 2)
        }
        assertEquals(55L, fib(10))
        assertEquals(11, calls)
        assertEquals(34L, fib(9))
        assertEquals(11, calls)
    }

    @Test
    fun `recursive memoization caches null results`() {
        var calls = 0
        val cached = memoizeRecursive<Int, String?> { n ->
            calls++
            if (n == 0) null else this(n - 1)
        }
        assertNull(cached(3))
        assertNull(cached(2))
        assertEquals(4, calls)
    }

    @Test
    fun `memoize does not cache failed computations`() {
        var calls = 0
        val cached = memoize<Int, Int> { if (++calls == 1) error("retry") else it }
        assertFailsWith<IllegalStateException> { cached(1) }
        assertEquals(1, cached(1))
        assertEquals(2, calls)
    }

    @Test
    fun `state after handles zero no cycle and fixed points`() {
        assertEquals(7, stateAfter(7, 0) { error("must not run") })
        assertEquals(10, stateAfter(0, 10) { it + 1 })
        var calls = 0
        assertEquals(7, stateAfter(7, Long.MAX_VALUE) { calls++; it })
        assertEquals(1, calls)
        assertFailsWith<IllegalArgumentException> { stateAfter(0, -1) { it } }
    }

    @Test
    fun `state after correctly skips cycles following a noncyclic prefix`() {
        val next: (Int) -> Int = { if (it < 4) it + 1 else 2 }
        val expected = listOf(0, 1, 2, 3, 4, 2, 3, 4, 2)
        expected.forEachIndexed { step, value -> assertEquals(value, stateAfter(0, step.toLong(), next)) }
        assertEquals(4, stateAfter(0, Long.MAX_VALUE, next))
        assertEquals(0L, stateAfter(0L, Long.MAX_VALUE) { (it + 1) % 7 })
    }

    @Test
    fun `nullable states can participate in a cycle`() {
        assertNull(stateAfter<Int?>(null, 100) { if (it == null) 1 else null })
        assertEquals(1, stateAfter<Int?>(null, 101) { if (it == null) 1 else null })
    }

    @Test
    fun `bounded first true handles empty absent singleton and endpoints`() {
        assertNull(firstTrue(1L..0L) { error("empty") })
        assertNull(firstTrue(1L..10L) { false })
        assertEquals(1L, firstTrue(1L..10L) { true })
        assertEquals(10L, firstTrue(1L..10L) { it >= 10 })
        assertEquals(5L, firstTrue(5L..5L) { true })
        assertNull(firstTrue(5L..5L) { false })
        assertEquals(6L, lowerBound(1L..10L) { it >= 6 })
    }

    @Test
    fun `binary search never overflows over full long range`() {
        val all = Long.MIN_VALUE..Long.MAX_VALUE
        for (target in listOf(Long.MIN_VALUE, -1L, 0L, 1L, Long.MAX_VALUE)) {
            var calls = 0
            assertEquals(target, firstTrue(all) { calls++; it >= target })
            kotlin.test.assertTrue(calls <= 65)
        }
        assertNull(firstTrue(all) { false })
    }

    @Test
    fun `binary search agrees with linear search on small inclusive ranges`() {
        for (start in -3L..3L) {
            for (end in -3L..3L) {
                val range = start..end
                for (target in -4L..4L) {
                    assertEquals(range.firstOrNull { it >= target }, firstTrue(range) { it >= target })
                }
            }
        }
    }

    @Test
    fun `binary search handles singletons and adjacent values at long extremes`() {
        for (endpoint in listOf(Long.MIN_VALUE, Long.MAX_VALUE)) {
            assertEquals(endpoint, firstTrue(endpoint..endpoint) { true })
            assertNull(firstTrue(endpoint..endpoint) { false })
        }
        assertEquals(Long.MIN_VALUE, firstTrue(Long.MIN_VALUE..(Long.MIN_VALUE + 1)) { true })
        assertEquals(Long.MIN_VALUE + 1, firstTrue(Long.MIN_VALUE..(Long.MIN_VALUE + 1)) { it > Long.MIN_VALUE })
        assertEquals(Long.MAX_VALUE, firstTrue((Long.MAX_VALUE - 1)..Long.MAX_VALUE) { it == Long.MAX_VALUE })
    }

    @Test
    fun `md5 uses utf8 lowercase hex and keeps leading zeros`() {
        assertEquals("d41d8cd98f00b204e9800998ecf8427e", "".md5())
        assertEquals("900150983cd24fb0d6963f7d28e17f72", "abc".md5())
        assertEquals("0cc175b9c0f1b6a831c399e269772661", "a".md5())
        assertEquals("66ddcd97cfdeabb2f6fb8a999b4bc76f", "é".md5())
    }
}
