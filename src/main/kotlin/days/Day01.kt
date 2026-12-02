package days

import aoc.Puzzle
import aoc.PuzzleInput
import aoc.util.frequencies
import aoc.util.product

class Day01 : Puzzle {
    private fun getOrderedList(input: List<Long>): List<Long> = input.frequencies()
        .entries
        .sortedByDescending { it.value }
        .map { it.key }

    override fun part1(input: PuzzleInput): Long =
        getOrderedList(input.longs()).take(3).product()

    override fun part2(input: PuzzleInput): Long =
        getOrderedList(input.longs()).takeLast(3).product()
}
