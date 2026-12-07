package days

import aoc.Puzzle
import aoc.PuzzleInput
import aoc.util.LinearSystem

class Day07 : Puzzle {
    private val at = Regex("""(\w+) is at (\S+)""")
    private val relative = Regex("""(\w+) is (\S+) from (\w+)""")
    private val between = Regex("""(\w+) is between (\w+) and (\w+)""")
    private val axes = listOf("row", "col")

    private fun LinearSystem<String>.addFact(line: String) {
        val atMatch = at.matchEntire(line)
        val relativeMatch = relative.matchEntire(line)
        val betweenMatch = between.matchEntire(line)
        when {
            atMatch != null -> {
                val (name, position) = atMatch.destructured
                // name = value
                axes.zip(position.split(',')) { axis, value ->
                    add(mapOf("$name.$axis" to 1), value.toInt())
                }
            }

            relativeMatch != null -> {
                val (name, delta, other) = relativeMatch.destructured
                // name - other = delta
                axes.zip(delta.split(',')) { axis, offset ->
                    add(mapOf("$name.$axis" to 1, "$other.$axis" to -1), offset.toInt())
                }
            }

            betweenMatch != null -> {
                val (name, first, second) = betweenMatch.destructured
                // 2 * name - first - second = 0
                axes.forEach { axis ->
                    add(mapOf("$name.$axis" to 2, "$first.$axis" to -1, "$second.$axis" to -1), 0)
                }
            }

            else -> error("Unrecognised fact: $line")
        }
    }

    private fun locate(input: List<String>, id: String): String {
        val solution = LinearSystem<String>().apply { input.forEach { addFact(it) } }.solve()
        return axes.joinToString(",") { axis ->
            solution.valueOf("$id.$axis")?.toString() ?: error("The facts do not determine $id.$axis")
        }
    }

    override fun part1(input: PuzzleInput) = locate(input.lines, "SHOVEL")

    override fun part2(input: PuzzleInput) = locate(input.lines, "X")
}
