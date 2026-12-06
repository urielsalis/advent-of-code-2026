package days

import aoc.Puzzle
import aoc.PuzzleInput
import aoc.util.Grid
import aoc.util.Point
import aoc.util.bfsDistances

class Day06 : Puzzle {
    private fun parseGraph(lines: List<String>): Map<Int, Set<Int>> {
        val graph = mutableMapOf<Int, MutableSet<Int>>()
        for (line in lines) {
            val (lightStr, links) = line.split("-")
            val light = lightStr.toInt()
            for (other in links.split(",").map { it.toInt() }) {
                graph.getOrPut(light) { mutableSetOf() } += other
                graph.getOrPut(other) { mutableSetOf() } += light
            }
        }
        return graph
    }

    private fun Map<Int, Set<Int>>.isCorner(light: Int) = getValue(light).size == 2

    private fun Map<Int, Set<Int>>.isEdge(light: Int) = getValue(light).size < 4

    private fun buildGrid(graph: Map<Int, Set<Int>>): Grid<Int> {
        val firstRow = mutableListOf(graph.keys.first { graph.isCorner(it) })
        do {
            firstRow += graph.getValue(firstRow.last()).first { graph.isEdge(it) && it !in firstRow }
        } while (!graph.isCorner(firstRow.last()))

        val rows = mutableListOf<List<Int>>(firstRow)
        val placed = firstRow.toMutableSet()
        while (placed.size < graph.size) {
            val nextRow = rows.last().map { above -> graph.getValue(above).single { it !in placed } }
            rows += nextRow
            placed += nextRow
        }
        return Grid(rows)
    }

    private fun placeLights(grid: Grid<Int>, light1Target: Point): Map<Int, Point> {
        val offset = light1Target - grid.positionOf(1)
        return grid.positions().associate { grid[it] to it + offset }
    }

    override fun part1(input: PuzzleInput): Int {
        val graph = parseGraph(input.lines)
        val corners = graph.keys.filter { graph.isCorner(it) }
        val distanceFromCorners = corners.map { corner -> bfsDistances(corner) { graph.getValue(it) } }
        return graph.keys.single { id -> distanceFromCorners.map { it.getValue(id) }.toSet().size == 1 }
    }

    override fun part2(input: PuzzleInput): String {
        val grid = buildGrid(parseGraph(input.lines))

        val placement = grid.orientations()
            .map { placeLights(it, light1Target = Point(47, 30)) }
            .first { it[2] == Point(29, 59) && it[3] == Point(56, 35) }

        val answer = placement.getValue(2026)
        return "${answer.row},${answer.col}"
    }
}
