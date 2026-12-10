package days

import aoc.Puzzle
import aoc.PuzzleInput
import aoc.util.Direction
import aoc.util.Grid
import aoc.util.Point
import aoc.util.aStar
import aoc.util.bfsDistances
import aoc.util.parseCharGrid

class Day10 : Puzzle {

    override fun part1(input: PuzzleInput): Any = input.regions().productOf { it.fewestSingleRobotInstructions() }

    override fun part2(input: PuzzleInput): Any = input.regions().productOf { it.fewestBroadcastInstructions() }

    private fun PuzzleInput.regions(): List<Region> = blocks.map { Region(parseCharGrid(it)) }

    private fun List<Region>.productOf(instructions: (Region) -> Int): Long =
        fold(1L) { product, region -> product * instructions(region) }
}

private class Region(private val map: Grid<Char>) {
    val robots: Set<Point> = positionsOf('@')
    val shelters: Set<Point> = positionsOf('S')

    // Robots are interchangeable: when one blocks another, they can swap destinations at no extra cost.
    // So the answer is the cheapest way to give each robot its own shelter.
    fun fewestSingleRobotInstructions(): Int {
        val shelterList = shelters.toList()
        val steps = robots.map { robot ->
            val distances = distancesFrom(robot)
            shelterList.map { distances[it] ?: UNREACHABLE }
        }
        return cheapestAssignment(steps)
    }

    // A state is the set of robot positions. One broadcast moves each robot at most one step,
    // so the robot furthest from any shelter gives a lower bound on the instructions still needed.
    fun fewestBroadcastInstructions(): Int {
        val stepsToShelter = stepsToNearestShelter()
        val route = aStar(
            start = robots,
            goal = shelters,
            heuristic = { robots -> robots.maxOf { stepsToShelter.getValue(it) }.toLong() },
            neighbors = { robots -> Direction.entries.map { broadcast(robots, it) to 1L } },
        )
        return checkNotNull(route) { "The robots can never all reach shelters" }.distance.toInt()
    }

    // Robots furthest along the direction move first, so a robot can follow the one directly ahead of it.
    private fun broadcast(robots: Set<Point>, direction: Direction): Set<Point> {
        val moved = mutableSetOf<Point>()
        for (robot in robots.sortedByDescending { it.distanceAlong(direction) }) {
            val target = robot + direction.delta
            moved += if (isOpen(target) && target !in moved) target else robot
        }
        return moved
    }

    private fun stepsToNearestShelter(): Map<Point, Int> {
        val fromEachShelter = shelters.map { distancesFrom(it) }
        return positionsOf('.', '@', 'S').associateWith { point ->
            fromEachShelter.minOf { it[point] ?: UNREACHABLE }
        }
    }

    private fun distancesFrom(start: Point): Map<Point, Int> =
        bfsDistances(start) { point -> map.neighbors4(point).filter(::isOpen) }

    private fun isOpen(point: Point): Boolean = map.getOrNull(point).let { it != null && it != '#' }

    private fun positionsOf(vararg tiles: Char): Set<Point> = map.positions().filter { map[it] in tiles }.toSet()

    private fun Point.distanceAlong(direction: Direction): Int =
        row * direction.delta.row + col * direction.delta.col

    private companion object {
        const val UNREACHABLE = 1_000_000
    }
}

// steps[robot][shelter]; gives each robot a different shelter, remembering results by the shelters already taken.
private fun cheapestAssignment(steps: List<List<Int>>): Int {
    val shelterCount = steps.first().size
    val cache = mutableMapOf<Set<Int>, Int>()

    fun cost(robot: Int, takenShelters: Set<Int>): Int {
        if (robot == steps.size) return 0
        return cache.getOrPut(takenShelters) {
            (0 until shelterCount)
                .filter { it !in takenShelters }
                .minOf { shelter -> steps[robot][shelter] + cost(robot + 1, takenShelters + shelter) }
        }
    }

    return cost(robot = 0, takenShelters = emptySet())
}
