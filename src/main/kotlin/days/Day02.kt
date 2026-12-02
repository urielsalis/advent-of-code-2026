package days

import aoc.Puzzle
import aoc.PuzzleInput

class Day02 : Puzzle {
    private enum class Color(val c: Char) {
        Red('r'), Orange('o'), Yellow('y'), Green('g'), Blue('b'), Violet('v');

        fun stepsTo(other: Color) = (other.ordinal - ordinal - 1).mod(entries.size) + 1

        companion object {
            // Going backwards around the cycle makes every step as long as possible.
            const val DESCENDING = "rvbgyo"

            fun of(c: Char) = entries.first { it.c == c }
        }
    }

    private fun parse(input: PuzzleInput) = input.text.map(Color::of)

    private fun totalSteps(colors: List<Color>): Int =
        (listOf(Color.Red) + colors).zipWithNext { a, b -> a.stepsTo(b) }.sum()

    override fun part1(input: PuzzleInput): Int = totalSteps(parse(input))

    override fun part2(input: PuzzleInput): Int =
        totalSteps(parse(input).sortedBy { Color.DESCENDING.indexOf(it.c) })
}
