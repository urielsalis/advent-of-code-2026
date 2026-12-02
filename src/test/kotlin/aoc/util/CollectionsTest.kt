package aoc.util

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class CollectionsTest {
    @Test
    fun `permutations preserve position multiplicity and deterministic order`() {
        assertEquals(listOf(emptyList()), emptyList<Int>().permutations().toList())
        assertEquals(listOf(listOf(1)), listOf(1).permutations().toList())
        assertEquals(listOf(listOf(1, 2, 3), listOf(1, 3, 2), listOf(2, 1, 3),
            listOf(2, 3, 1), listOf(3, 1, 2), listOf(3, 2, 1)), listOf(1, 2, 3).permutations().toList())
        assertEquals(listOf(listOf(1, 1), listOf(1, 1)), listOf(1, 1).permutations().toList())
    }

    @Test
    fun `combinations select increasing indices with well defined sizes`() {
        assertEquals(listOf(listOf(1, 2), listOf(1, 3), listOf(2, 3)), listOf(1, 2, 3).combinations(2).toList())
        assertEquals(listOf(emptyList()), listOf(1, 2).combinations(0).toList())
        assertEquals(listOf(emptyList()), emptyList<Int>().combinations(0).toList())
        assertEquals(emptyList(), listOf(1).combinations(2).toList())
        assertEquals(listOf(listOf(1, 1)), listOf(1, 1).combinations(2).toList())
        assertFailsWith<IllegalArgumentException> { listOf(1).combinations(-1) }
    }

    @Test
    fun `pairs and products preserve order and duplicates`() {
        assertEquals(listOf(1 to 2, 1 to 3, 2 to 3), listOf(1, 2, 3).unorderedPairs().toList())
        assertEquals(listOf(1 to 1), listOf(1, 1).unorderedPairs().toList())
        assertEquals(emptyList(), listOf(1).unorderedPairs().toList())
        assertEquals(listOf(1 to "a", 1 to "b", 2 to "a", 2 to "b"),
            listOf(1, 2).cartesianProduct(listOf("a", "b")).toList())
        assertEquals(emptyList(), emptyList<Int>().cartesianProduct(listOf(1)).toList())
        assertEquals(emptyList(), listOf(1).cartesianProduct(emptyList<Int>()).toList())
    }

    @Test
    fun `combinatorial generators are lazy repeatable and return independent lists`() {
        val permutations = (1..30).toList().permutations()
        val first = permutations.take(2).toList()
        assertEquals((1..30).toList(), first.first())
        assertEquals(first, permutations.take(2).toList())
        assertEquals(listOf((1..15).toList()), (1..100).toList().combinations(15).take(1).toList())
        val huge = object : AbstractList<Int>() {
            override val size: Int = Int.MAX_VALUE
            override fun get(index: Int): Int = index
        }
        assertEquals(listOf(0 to 1), huge.unorderedPairs().take(1).toList())
        assertEquals(listOf(0 to 0), huge.cartesianProduct(huge).take(1).toList())
    }

    @Test
    fun `frequencies count nulls and duplicates as longs`() {
        assertEquals(mapOf("a" to 2L, null to 2L, "b" to 1L), listOf("a", null, "b", "a", null).frequencies())
        assertEquals(emptyMap(), emptyList<Int>().frequencies())
    }

    @Test
    fun `product multiplies as long and rejects overflow`() {
        assertEquals(24L, listOf(2, 3, 4).product())
        assertEquals(1L, emptyList<Long>().product())
        assertFailsWith<ArithmeticException> { listOf(Long.MAX_VALUE, 2L).product() }
    }
}
