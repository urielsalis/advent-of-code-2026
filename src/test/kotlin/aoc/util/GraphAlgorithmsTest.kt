package aoc.util

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertTrue

class GraphAlgorithmsTest {
    @Test
    fun `topological sort includes isolated seeds and reachable target only nodes`() {
        val edges = mapOf("a" to listOf("b", "b", "c"), "b" to listOf("d"), "c" to listOf("d"))
        val order = topologicalSort(listOf("a", "isolated", "a")) { edges[it].orEmpty() }
        assertEquals(setOf("a", "b", "c", "d", "isolated"), order.toSet())
        assertEquals(5, order.size)
        for ((from, targets) in edges) {
            for (to in targets) assertTrue(order.indexOf(from) < order.indexOf(to))
        }
        assertEquals(emptyList(), topologicalSort(emptyList<Int>()) { emptyList() })
    }

    @Test
    fun `topological sort rejects self cycles and disconnected cycles`() {
        assertFailsWith<IllegalArgumentException> { topologicalSort(listOf(0)) { listOf(0) } }
        assertFailsWith<IllegalArgumentException> {
            topologicalSort(listOf(0, 1)) { if (it == 0) emptyList() else listOf(3 - it) }
        }
    }

    @Test
    fun `topological sort is iterative on deep graphs and expands each node once`() {
        var calls = 0
        val order = topologicalSort(listOf(0)) {
            calls++
            if (it < 20_000) listOf(it + 1) else emptyList()
        }
        assertEquals((0..20_000).toList(), order)
        assertEquals(order.size, calls)
    }

    @Test
    fun `weighted shortest path improves parents and supports zero weight cycles`() {
        val edges = mapOf(
            "a" to listOf("b" to 10L, "c" to 1L),
            "c" to listOf("b" to 2L),
            "b" to listOf("c" to 0L, "d" to 0L),
            "d" to listOf("d" to 0L)
        )
        assertEquals(WeightedPath(listOf("a", "c", "b", "d"), 3L),
            shortestWeightedPath("a", "d") { edges[it].orEmpty() })
        assertEquals(WeightedPath(listOf("a"), 0L), shortestWeightedPath("a", "a") { emptyList() })
        assertNull(shortestWeightedPath("a", "missing") { edges[it].orEmpty() })
    }

    @Test
    fun `weighted shortest path accepts maximum long distance`() {
        assertEquals(WeightedPath(listOf(0, 1), Long.MAX_VALUE),
            shortestWeightedPath(0, 1) { if (it == 0) listOf(1 to Long.MAX_VALUE) else emptyList() })
    }

    @Test
    fun `weighted shortest path validates all reachable edges like distance search`() {
        assertFailsWith<IllegalArgumentException> {
            shortestWeightedPath(0, 0) { listOf(0 to -1L) }
        }
        assertFailsWith<ArithmeticException> {
            shortestWeightedPath(0, 1) { if (it == 0) listOf(1 to Long.MAX_VALUE) else listOf(0 to 1L) }
        }
    }
}
