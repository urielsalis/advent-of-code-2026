package days

import aoc.Puzzle
import aoc.PuzzleInput

class Day08 : Puzzle {

    private fun parseInput(input: PuzzleInput): Triple<String, Int, Int> {
        val (seed, start, length) = input.lines.map { it.substringAfter(": ").trim() }
        return Triple(seed, start.toInt(), length.toInt())
    }

    private fun letterAt(seed: String, position: Long): Char {
        var current = position
        while (current > seed.length) {
            var offset = current - seed.length
            var step = 1L
            while (offset > step) {
                offset -= step
                step++
            }
            current = 2 * step - offset
        }
        return seed[(current - 1).toInt()]
    }

    private fun findPassword(seed: String, start: Int, finalLength: Int, shift: Long = 0): String = buildString {
        for (i in 0 until finalLength) {
            append(letterAt(seed, start + shift + i))
        }
    }

    override fun part1(input: PuzzleInput): String {
        val (seed, start, length) = parseInput(input)
        return findPassword(seed, start, length)
    }

    override fun part2(input: PuzzleInput): String {
        val (seed, start, length) = parseInput(input)
        return findPassword(seed, start, length, shift = 100_000_000_000_000)
    }
}
