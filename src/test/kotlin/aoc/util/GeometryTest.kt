package aoc.util

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class GeometryTest {
    @Test
    fun `3D points support checked arithmetic and long Manhattan distances`() {
        assertEquals(Point3D(4, 6, 8), Point3D(1, 2, 3) + Point3D(3, 4, 5))
        assertEquals(Point3D(-2, -2, -2), Point3D(1, 2, 3) - Point3D(3, 4, 5))
        assertEquals(9L, Point3D(-1, 2, -3).manhattanDistanceTo(Point3D(2, -2, -1)))
        assertEquals(12_884_901_885L, Point3D(Int.MIN_VALUE, Int.MIN_VALUE, Int.MIN_VALUE)
            .manhattanDistanceTo(Point3D(Int.MAX_VALUE, Int.MAX_VALUE, Int.MAX_VALUE)))
        assertFailsWith<ArithmeticException> { Point3D(0, 0, Int.MAX_VALUE) + Point3D(0, 0, 1) }
        assertFailsWith<ArithmeticException> { Point3D(Int.MIN_VALUE, 0, 0) - Point3D(1, 0, 0) }
    }

    @Test
    fun `rectangular grid transformations return expected coordinates`() {
        val grid = parseCharGrid(listOf("abc", "def"))
        assertRows(listOf("ad", "be", "cf"), grid.transpose())
        assertRows(listOf("da", "eb", "fc"), grid.rotateClockwise())
        assertRows(listOf("cf", "be", "ad"), grid.rotateCounterClockwise())
        assertRows(listOf("cba", "fed"), grid.flipHorizontal())
        assertRows(listOf("def", "abc"), grid.flipVertical())
        assertRows(listOf("abc", "def"), grid)
    }

    @Test
    fun `grid transformations are reversible and generic`() {
        val grid = Grid(listOf(listOf(1, 2, 3), listOf(4, 5, 6)))
        val transforms = listOf(
            grid.transpose().transpose(),
            grid.rotateClockwise().rotateClockwise().rotateClockwise().rotateClockwise(),
            grid.rotateClockwise().rotateCounterClockwise(),
            grid.flipHorizontal().flipHorizontal(),
            grid.flipVertical().flipVertical()
        )
        for (result in transforms) {
            assertEquals(grid.height, result.height)
            assertEquals(grid.width, result.width)
            assertEquals(grid.positions().map { grid[it] }.toList(), result.positions().map { result[it] }.toList())
        }
    }

    @Test
    fun `empty grid transformations preserve degenerate dimensions`() {
        val empty = Grid<Int>(emptyList())
        assertEquals(0, empty.transpose().width)
        assertEquals(0, empty.rotateClockwise().height)
        val zeroWidth = parseCharGrid(listOf("", ""))
        val transposed = zeroWidth.transpose()
        assertEquals(0, transposed.height)
        assertEquals(2, transposed.width)
        assertTrue(transposed.positions().none())
        assertEquals(2, transposed.transpose().height)
        assertEquals(0, transposed.transpose().width)
        assertEquals(2, zeroWidth.rotateClockwise().rotateCounterClockwise().height)
        assertEquals(2, transposed.flipHorizontal().width)
        assertEquals(2, transposed.flipVertical().width)
        assertRows(listOf("x"), parseCharGrid(listOf("x")).rotateClockwise())
    }

    private fun assertRows(expected: List<String>, grid: Grid<Char>) {
        assertEquals(expected, (0 until grid.height).map { row ->
            (0 until grid.width).map { col -> grid[Point(row, col)] }.joinToString("")
        })
    }
}
