package days

import aoc.Puzzle
import aoc.PuzzleInput
import aoc.util.Grid
import aoc.util.Point
import aoc.util.parseCharGrid

class Day03 : Puzzle {
    private fun isTree(grid: Grid<Char>, point: Point): Boolean = grid.getOrNull(point) == '#'

    private fun trees(grid: Grid<Char>): Sequence<Point> =
        grid.positions().filter { isTree(grid, it) }

    // The top edge goes `right` columns across and `down` rows down; down = 0 is a square that isn't rotated.
    private fun isSquare(grid: Grid<Char>, top: Point, right: Int, down: Int): Boolean {
        val topRight = top + Point(down, right)
        val bottomRight = top + Point(down + right, right - down)
        val bottomLeft = top + Point(right, -down)

        val corners = listOf(topRight, bottomRight, bottomLeft)
        return corners.all { isTree(grid, it) }
    }

    private fun countSquaresFrom(grid: Grid<Char>, topLeft: Point): Int {
        val spaceRight = grid.width - 1 - topLeft.col
        val spaceBelow = grid.height - 1 - topLeft.row

        var squares = 0
        for (size in 1..minOf(spaceRight, spaceBelow)) {
            if (isSquare(grid, topLeft, size, 0)) {
                squares++
            }
        }
        return squares
    }

    private fun countRotatedSquaresFrom(grid: Grid<Char>, top: Point): Int {
        val spaceLeft = top.col
        val spaceRight = grid.width - 1 - top.col
        val spaceBelow = grid.height - 1 - top.row

        var squares = 0
        for (right in 1..spaceRight) {
            for (down in 0..minOf(spaceLeft, spaceBelow - right)) {
                if (isSquare(grid, top, right, down)) {
                    squares++
                }
            }
        }
        return squares
    }

    override fun part1(input: PuzzleInput): Int {
        val grid = parseCharGrid(input.lines)
        return trees(grid).sumOf { countSquaresFrom(grid, it) }
    }

    override fun part2(input: PuzzleInput): Int {
        val grid = parseCharGrid(input.lines)
        return trees(grid).sumOf { countRotatedSquaresFrom(grid, it) }
    }
}
