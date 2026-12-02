package days

import aoc.Puzzle
import aoc.PuzzleInput
import aoc.util.frequencies

class Day02 : Puzzle {
    private enum class Color(val c: Char) {
        Red('r'), Orange('o'), Yellow('y'), Green('g'), Blue('b'), Violet('v');

        fun stepsTo(other: Color) = (other.ordinal - ordinal - 1).mod(entries.size) + 1

        companion object {
            fun of(c: Char) = entries.first { it.c == c }
        }
    }

    private fun parse(input: PuzzleInput) = input.text.map(Color::of)

    private fun totalSteps(colors: List<Color>): Long =
        (listOf(Color.Red) + colors).zipWithNext { a, b -> a.stepsTo(b).toLong() }.sum()

    override fun part1(input: PuzzleInput): Long = totalSteps(parse(input))

    private fun furthestColor(remaining: Set<Color>, current: Color): Color =
        if (current in remaining) current else remaining.maxBy { current.stepsTo(it) }

    override fun part2(input: PuzzleInput): Long {
        val freqs = parse(input).frequencies().toMutableMap()
        val program = mutableListOf<Color>()
        var last = Color.Red
        while (freqs.isNotEmpty()) {
            val furthest = furthestColor(freqs.keys, last)
            val count = freqs.remove(furthest)!!.toInt()
            repeat(count) { program += furthest }
            last = furthest
        }
        return totalSteps(program)
    }
}
