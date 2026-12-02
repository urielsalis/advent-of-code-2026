package aoc.util

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull

class SearchTest {
    private val graph = mapOf(
        "a" to listOf("b", "c", "b"),
        "b" to listOf("a", "d"),
        "c" to listOf("d"),
        "d" to listOf("d")
    )

    @Test
    fun `BFS returns minimum distances and ignores cycles and duplicates`() {
        assertEquals(mapOf("a" to 0, "b" to 1, "c" to 1, "d" to 2),
            bfsDistances("a") { graph[it].orEmpty() })
        assertEquals(mapOf("isolated" to 0), bfsDistances("isolated") { emptyList() })
    }

    @Test
    fun `shortest path includes endpoints and handles missing and identical goals`() {
        assertEquals(listOf("a", "b", "d"), shortestPath("a", "d") { graph[it].orEmpty() })
        assertEquals(listOf("a"), shortestPath("a", "a") { error("must not expand goal") })
        assertNull(shortestPath("a", "missing") { graph[it].orEmpty() })
    }

    @Test
    fun `shortest path prefers fewer edges over the first branch`() {
        val edges = mapOf(0 to listOf(1, 3), 1 to listOf(2), 2 to listOf(4), 3 to listOf(4))
        assertEquals(listOf(0, 3, 4), shortestPath(0, 4) { edges[it].orEmpty() })
        assertEquals(2, bfsDistances(0) { edges[it].orEmpty() }[4])
    }

    @Test
    fun `flood fill visits each reachable node once without recursion`() {
        assertEquals(setOf("a", "b", "c", "d"), floodFill("a") { graph[it].orEmpty() })
        val calls = mutableMapOf<Int, Int>()
        val visited = floodFill(0) { node ->
            calls[node] = calls.getOrDefault(node, 0) + 1
            if (node < 20_000) listOf(node, node + 1, node + 1) else listOf(0)
        }
        assertEquals((0..20_000).toSet(), visited)
        assertEquals(setOf(1), calls.values.toSet())
    }

    @Test
    fun `Dijkstra handles stale entries zero weights cycles and disconnected nodes`() {
        val edges = mapOf(
            "a" to listOf("b" to 10L, "c" to 1L),
            "c" to listOf("b" to 2L, "c" to 0L),
            "b" to listOf("d" to 0L, "a" to 0L),
            "unreachable" to listOf("a" to -1L)
        )
        assertEquals(mapOf("a" to 0L, "c" to 1L, "b" to 3L, "d" to 3L),
            dijkstraDistances("a") { edges[it].orEmpty() })
        assertEquals(mapOf(0 to 0L), dijkstraDistances(0) { emptyList() })
    }

    @Test
    fun `Dijkstra accepts maximum distance and rejects reachable overflow`() {
        assertEquals(mapOf(0 to 0L, 1 to Long.MAX_VALUE, 2 to Long.MAX_VALUE),
            dijkstraDistances(0) {
                when (it) {
                    0 -> listOf(1 to Long.MAX_VALUE)
                    1 -> listOf(2 to 0L)
                    else -> emptyList()
                }
            })
        assertFailsWith<ArithmeticException> {
            dijkstraDistances(0) { if (it == 0) listOf(1 to Long.MAX_VALUE) else listOf(0 to 1L) }
        }
    }

    @Test
    fun `Dijkstra rejects negative edges even when they cannot improve a distance`() {
        assertFailsWith<IllegalArgumentException> { dijkstraDistances(0) { listOf(0 to -1L) } }
    }
}
