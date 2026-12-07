package days

import aoc.Puzzle
import aoc.PuzzleInput
import aoc.util.LinearEquation
import aoc.util.LinearSystem
import aoc.util.times
import aoc.util.variable

class Day07 : Puzzle {
    private val at = Regex("""(\w+) is at (\S+)""")
    private val relative = Regex("""(\w+) is (\S+) from (\w+)""")
    private val between = Regex("""(\w+) is between (\w+) and (\w+)""")
    private val axes = listOf("row", "col")

    private fun String.on(axis: String) = variable("$this.$axis")

    private fun String.offsets() = axes.zip(split(',').map(String::toInt))

    private fun Regex.parse(fact: String) = matchEntire(fact)!!.destructured

    private fun equationsFor(fact: String): List<LinearEquation<String>> = when {
        at.matches(fact) -> atEquations(fact)
        relative.matches(fact) -> relativeEquations(fact)
        between.matches(fact) -> betweenEquations(fact)
        else -> error("Unrecognised fact: $fact")
    }

    private fun atEquations(fact: String): List<LinearEquation<String>> {
        val (name, position) = at.parse(fact)
        return position.offsets().map { (axis, value) ->
            name.on(axis) eq value
        }
    }

    private fun relativeEquations(fact: String): List<LinearEquation<String>> {
        val (name, delta, other) = relative.parse(fact)
        return delta.offsets().map { (axis, offset) ->
            name.on(axis) - other.on(axis) eq offset
        }
    }

    private fun betweenEquations(fact: String): List<LinearEquation<String>> {
        val (name, first, second) = between.parse(fact)
        return axes.map { axis ->
            2 * name.on(axis) - first.on(axis) - second.on(axis) eq 0
        }
    }

    private fun locate(facts: List<String>, id: String): String {
        val system = LinearSystem<String>()
        facts.flatMap(::equationsFor).forEach(system::add)
        val solution = system.solve()
        return axes.joinToString(",") { axis ->
            solution.valueOf("$id.$axis")?.toString() ?: error("The facts do not determine $id.$axis")
        }
    }

    override fun part1(input: PuzzleInput) = locate(input.lines, "SHOVEL")

    override fun part2(input: PuzzleInput) = locate(input.lines, "X")
}
