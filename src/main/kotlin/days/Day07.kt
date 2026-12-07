package days

import aoc.Puzzle
import aoc.PuzzleInput
import aoc.util.Point

class Day07 : Puzzle {
    private sealed class Location
    private data class ExactLocation(val point: Point) : Location()
    private data class BetweenLocation(val id1: String, val id2: String) : Location()
    private data class RelativeLocation(
        val otherId: String, val delta: Point
    ) : Location()

    private fun parseFacts(lines: List<String>): Map<String, Location> {
        return lines.associate {
            val parts = it.split(' ')
            val id = parts.first()
            id to if (parts[2] == "at") {
                val (x, y) = parts[3].split(',')
                ExactLocation(Point(x.toInt(), y.toInt()))
            } else if (parts[2] == "between") {
                BetweenLocation(parts[3], parts[5])
            } else {
                val (x, y) = parts[2].split(',')
                RelativeLocation(parts[4], Point(x.toInt(), y.toInt()))
            }
        }
    }

    private fun searchFor(id: String, facts: MutableMap<String, Location>): ExactLocation {
        val queue = ArrayDeque<String>()
        queue.add(id)
        while (queue.isNotEmpty()) {
            val id = queue.removeFirst()
            val toResolve = facts[id]!!
            when (toResolve) {
                is ExactLocation -> continue
                is RelativeLocation -> {
                    val relativeFact = facts[toResolve.otherId]!!
                    if (relativeFact is ExactLocation) {
                        facts[id] = ExactLocation(relativeFact.point.plus(toResolve.delta))
                    } else {
                        queue.addFirst(toResolve.otherId)
                        queue.addLast(id)
                    }
                }

                is BetweenLocation -> {
                    val fact1 = facts[toResolve.id1]!!
                    val fact2 = facts[toResolve.id2]!!
                    if (fact1 is ExactLocation && fact2 is ExactLocation) {
                        val (a, b) = fact1.point to fact2.point
                        facts[id] = ExactLocation(Point((a.row + b.row) / 2, (a.col + b.col) / 2))
                        continue
                    }
                    if (fact1 !is ExactLocation) {
                        queue.addFirst(toResolve.id1)
                        queue.addLast(id)
                    }
                    if (fact2 !is ExactLocation) {
                        queue.addFirst(toResolve.id2)
                        queue.addLast(id)
                    }
                }
            }
        }
        return facts[id] as ExactLocation
    }

    override fun part1(input: PuzzleInput): String {
        val facts = parseFacts(input.lines).toMutableMap()
        val shovel = searchFor("SHOVEL", facts).point
        return "${shovel.row},${shovel.col}"
    }

    override fun part2(input: PuzzleInput): Any = TODO("Solve part 2")
}
