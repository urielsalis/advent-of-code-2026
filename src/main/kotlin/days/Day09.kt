package days

import aoc.Puzzle
import aoc.PuzzleInput
import aoc.util.Direction
import aoc.util.Direction.EAST
import aoc.util.Direction.NORTH
import aoc.util.Direction.SOUTH
import aoc.util.Direction.WEST
import aoc.util.Grid
import aoc.util.Point
import aoc.util.parseCharGrid

class Day09 : Puzzle {

    private enum class Trace(val symbol: Char, val printTime: Int, val connections: Set<Direction>) {
        VERTICAL('|', 2, setOf(NORTH, SOUTH)),
        HORIZONTAL('-', 3, setOf(EAST, WEST)),
        SOUTH_EAST('F', 5, setOf(SOUTH, EAST)),
        SOUTH_WEST('7', 7, setOf(SOUTH, WEST)),
        NORTH_EAST('L', 11, setOf(NORTH, EAST)),
        NORTH_WEST('J', 13, setOf(NORTH, WEST)),
    }

    /** The shapes each trace tile could still have. */
    private class Board(private val candidates: MutableMap<Point, Set<Trace>>) {

        val knownTraces: Map<Point, Trace>
            get() = candidates.filterValues { it.size == 1 }.mapValues { it.value.single() }

        val isSolved: Boolean get() = candidates.values.all { it.size == 1 }

        /** Removes shapes that can't connect with their neighbours, until nothing changes. */
        fun prune(changed: Collection<Point> = candidates.keys) {
            val pending = ArrayDeque(changed.flatMap { neighbours(it) + it })
            while (pending.isNotEmpty()) {
                val point = pending.removeFirst()
                val options = candidates[point] ?: continue
                val remaining = options.filterTo(mutableSetOf()) { fits(it, point) }
                check(remaining.isNotEmpty()) { "No trace fits at $point" }
                if (remaining.size < options.size) {
                    candidates[point] = remaining
                    pending += neighbours(point)
                }
            }
        }

        /** Stops the two ends of every unfinished path joining up, as that would close the loop too early. */
        fun forbidEarlyLoops(): List<Point> {
            val changed = mutableListOf<Point>()
            for ((from, to) in openPathEnds()) {
                val towards = Direction.entries.find { from + it.delta == to } ?: continue
                if (forbid(from, towards)) changed += from
                if (forbid(to, towards.opposite())) changed += to
            }
            return changed
        }

        // A shape fits if every neighbour can agree on whether the two tiles are connected.
        private fun fits(trace: Trace, point: Point): Boolean =
            Direction.entries.all { direction ->
                val connects = direction in trace.connections
                val neighbour = candidates[point + direction.delta] ?: return@all !connects
                neighbour.any { (direction.opposite() in it.connections) == connects }
            }

        private fun forbid(point: Point, direction: Direction): Boolean {
            val options = candidates.getValue(point)
            candidates[point] = options.filterTo(mutableSetOf()) { direction !in it.connections }
            return candidates[point] != options
        }

        /** For each path of known shapes, the two undecided tiles it leads into. */
        private fun openPathEnds(): List<Pair<Point, Point>> {
            val visited = mutableSetOf<Point>()
            return knownTraces.mapNotNull { (start, trace) ->
                if (start in visited) return@mapNotNull null
                val (forward, backward) = trace.connections.map { walk(start, it) }
                visited += forward.first + backward.first + start
                forward.second?.let { end -> backward.second?.let { end to it } }
            }
        }

        /** Follows known shapes from [start]; returns the tiles passed and the undecided tile reached, if any. */
        private fun walk(start: Point, direction: Direction): Pair<List<Point>, Point?> {
            val tiles = mutableListOf<Point>()
            var heading = direction
            var current = start + heading.delta
            while (current != start) {
                val trace = candidates.getValue(current).singleOrNull() ?: return tiles to current
                tiles += current
                heading = trace.connections.first { it != heading.opposite() }
                current += heading.delta
            }
            return tiles to null
        }

        private fun neighbours(point: Point) = Direction.entries.map { point + it.delta }

        companion object {
            fun parse(input: PuzzleInput): Board {
                val grid: Grid<Char> = parseCharGrid(input.lines)
                val candidates = grid.positions()
                    .filter { grid[it] != '#' }
                    .associateWith { point ->
                        val known = Trace.entries.find { it.symbol == grid[point] }
                        if (known != null) setOf(known) else Trace.entries.toSet()
                    }
                return Board(candidates.toMutableMap()).apply { prune() }
            }
        }
    }

    private fun printTime(traces: Map<Point, Trace>): Long =
        traces.entries.sumOf { (point, trace) -> trace.printTime * (1L + point.row + 1000L * point.col) }

    override fun part1(input: PuzzleInput): Long = printTime(Board.parse(input).knownTraces)

    override fun part2(input: PuzzleInput): Long {
        val board = Board.parse(input)
        do {
            val changed = board.forbidEarlyLoops()
            board.prune(changed)
        } while (changed.isNotEmpty())
        check(board.isSolved) { "The board can't be repaired by deduction alone" }
        return printTime(board.knownTraces)
    }
}
