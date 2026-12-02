package aoc.util

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull

class AStarTest {
    @Test
    fun `A star finds exact grid paths with a Manhattan heuristic`() {
        val grid = parseCharGrid(listOf("...", ".#.", "..."))
        val goal = Point(2, 2)
        val result = aStar(Point(0, 0), goal, { it.manhattanDistanceTo(goal) }) { point ->
            grid.neighbors4(point).filter { grid[it] != '#' }.map { it to 1L }
        }
        val path = requireNotNull(result)
        assertEquals(4L, path.distance)
        assertEquals(Point(0, 0), path.nodes.first())
        assertEquals(goal, path.nodes.last())
        assertEquals(5, path.nodes.size)
        for ((from, to) in path.nodes.zipWithNext()) assertEquals(1L, from.manhattanDistanceTo(to))
    }

    @Test
    fun `admissible inconsistent heuristics reopen previously expanded nodes`() {
        val edges = mapOf(
            "s" to listOf("a" to 2L, "b" to 2L),
            "a" to listOf("c" to 2L),
            "b" to listOf("c" to 1L),
            "c" to listOf("g" to 2L)
        )
        val expansions = mutableMapOf<String, Int>()
        val path = aStar("s", "g", { if (it == "b") 3L else 0L }) {
            expansions[it] = expansions.getOrDefault(it, 0) + 1
            edges[it].orEmpty()
        }
        assertEquals(WeightedPath(listOf("s", "b", "c", "g"), 5L), path)
        assertEquals(2, expansions["c"])
    }

    @Test
    fun `zero heuristic handles stale entries cycles missing goals and identical endpoints`() {
        val edges = mapOf(0 to listOf(1 to 10L, 2 to 1L), 2 to listOf(1 to 1L), 1 to listOf(0 to 0L))
        assertEquals(WeightedPath(listOf(0, 2, 1), 2L), aStar(0, 1, { 0L }) { edges[it].orEmpty() })
        assertNull(aStar(0, 9, { 0L }) { edges[it].orEmpty() })
        assertEquals(WeightedPath(listOf(0), 0L), aStar(0, 0, { 0L }) { error("must not expand goal") })
    }

    @Test
    fun `zero weight cycles do not create parent loops`() {
        val edges = mapOf(0 to listOf(0 to 0L, 1 to 0L), 1 to listOf(0 to 0L, 2 to 0L))
        assertEquals(WeightedPath(listOf(0, 1, 2), 0L), aStar(0, 2, { 0L }) { edges[it].orEmpty() })
    }

    @Test
    fun `A star accepts maximum long path costs without sentinel collisions`() {
        assertEquals(WeightedPath(listOf(0, 1), Long.MAX_VALUE),
            aStar(0, 1, { 0L }) { if (it == 0) listOf(1 to Long.MAX_VALUE) else emptyList() })
    }

    @Test
    fun `invalid heuristic values and examined negative weights are rejected`() {
        assertFailsWith<IllegalArgumentException> { aStar(0, 1, { -1L }) { emptyList() } }
        assertFailsWith<IllegalArgumentException> { aStar(0, 1, { 1L }) { emptyList() } }
        assertFailsWith<IllegalArgumentException> {
            aStar(0, 1, { if (it == 0) -1L else 0L }) { emptyList() }
        }
        assertFailsWith<IllegalArgumentException> {
            aStar(0, 1, { if (it == 2) -1L else 0L }) { listOf(2 to 1L) }
        }
        assertFailsWith<IllegalArgumentException> { aStar(0, 1, { 0L }) { listOf(0 to -1L) } }
    }

    @Test
    fun `A star rejects path cost and priority overflow explicitly`() {
        assertFailsWith<ArithmeticException> {
            aStar(0, 2, { 0L }) { if (it == 0) listOf(1 to Long.MAX_VALUE) else listOf(2 to 1L) }
        }
        assertFailsWith<ArithmeticException> {
            aStar(0, 2, { if (it == 1) 1L else 0L }) { listOf(1 to Long.MAX_VALUE) }
        }
    }

    @Test
    fun `A star validates only explored branches unlike full Dijkstra search`() {
        val edges = mapOf(0 to listOf(1 to 1L, 2 to 5L), 2 to listOf(3 to -1L))
        assertEquals(WeightedPath(listOf(0, 1), 1L), aStar(0, 1, { 0L }) { edges[it].orEmpty() })
    }
}
