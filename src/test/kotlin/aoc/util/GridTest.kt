package aoc.util

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class GridTest {
    @Test
    fun `point arithmetic and Manhattan distance`() {
        assertEquals(Point(4, 6), Point(1, 2) + Point(3, 4))
        assertEquals(Point(-2, -2), Point(1, 2) - Point(3, 4))
        assertEquals(7L, Point(-1, 2).manhattanDistanceTo(Point(2, -2)))
        assertEquals(8_589_934_590L, Point(Int.MIN_VALUE, Int.MIN_VALUE)
            .manhattanDistanceTo(Point(Int.MAX_VALUE, Int.MAX_VALUE)))
    }

    @Test
    fun `point arithmetic rejects overflow`() {
        assertFailsWith<ArithmeticException> { Point(Int.MAX_VALUE, 0) + Point(1, 0) }
        assertFailsWith<ArithmeticException> { Point(0, Int.MIN_VALUE) - Point(0, 1) }
    }

    @Test
    fun `directions rotate and move in row column coordinates`() {
        assertEquals(listOf(Point(-1, 0), Point(0, 1), Point(1, 0), Point(0, -1)),
            Direction.entries.map { it.delta })
        assertEquals(Direction.WEST, Direction.NORTH.left())
        assertEquals(Direction.NORTH, Direction.WEST.right())
        for (direction in Direction.entries) {
            assertEquals(direction, direction.left().right())
            assertEquals(direction, direction.opposite().opposite())
            assertEquals(direction.opposite(), direction.right().right())
        }
    }

    @Test
    fun `grid copies both outer and inner input lists`() {
        val row = mutableListOf(1, 2)
        val rows = mutableListOf(row)
        val grid = Grid(rows)
        row[0] = 99
        rows.clear()
        assertEquals(1, grid.height)
        assertEquals(2, grid.width)
        assertEquals(1, grid[Point(0, 0)])
    }

    @Test
    fun `char parsing preserves whitespace and positions are row major`() {
        val grid = parseCharGrid(listOf(" a", "b "))
        assertEquals(' ', grid[Point(0, 0)])
        assertEquals('b', grid[Point(1, 0)])
        assertEquals(listOf(Point(0, 0), Point(0, 1), Point(1, 0), Point(1, 1)),
            grid.positions().toList())
    }

    @Test
    fun `positionOf finds the first match in row-major order`() {
        val grid = parseCharGrid(listOf("ab", "ba"))
        assertEquals(Point(0, 1), grid.positionOf('b'))
        assertFailsWith<NoSuchElementException> { grid.positionOf('z') }
    }

    @Test
    fun `orientations are the 8 distinct rotations and reflections`() {
        val grid = parseCharGrid(listOf("ab", "cd"))
        val rowMajor = grid.orientations().map { g -> g.positions().map { g[it] }.joinToString("") }
        assertEquals(
            listOf("abcd", "badc", "cadb", "acbd", "dcba", "cdab", "bdac", "dbca"),
            rowMajor,
        )
    }

    @Test
    fun `grid bounds and empty shapes are explicit`() {
        val grid = Grid(listOf(listOf(1)))
        assertTrue(Point(0, 0) in grid)
        for (point in listOf(Point(-1, 0), Point(0, -1), Point(1, 0), Point(0, 1))) {
            assertFalse(point in grid)
            assertNull(grid.getOrNull(point))
            assertFailsWith<IndexOutOfBoundsException> { grid[point] }
        }
        val empty = Grid<Int>(emptyList())
        assertEquals(0, empty.width)
        assertEquals(0, empty.height)
        assertTrue(empty.positions().none())
        assertEquals(emptyList(), empty.neighbors8(Point(0, 0)))
        val zeroWidth = parseCharGrid(listOf("", ""))
        assertEquals(2, zeroWidth.height)
        assertTrue(zeroWidth.positions().none())
        assertFailsWith<IllegalArgumentException> { parseCharGrid(listOf("ab", "c")) }
    }

    @Test
    fun `neighbors return in bounds points without wrapping`() {
        val grid = parseCharGrid(listOf("abc", "def", "ghi"))
        assertEquals(listOf(Point(0, 1), Point(1, 2), Point(2, 1), Point(1, 0)),
            grid.neighbors4(Point(1, 1)))
        assertEquals(setOf(Point(0, 1), Point(1, 0), Point(1, 1)),
            grid.neighbors8(Point(0, 0)).toSet())
        assertEquals(8, grid.neighbors8(Point(1, 1)).size)
        assertTrue(grid.neighbors8(Point(Int.MAX_VALUE, Int.MIN_VALUE)).isEmpty())
    }
}
