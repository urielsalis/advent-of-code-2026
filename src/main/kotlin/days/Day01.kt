package days

import aoc.Puzzle
import aoc.PuzzleInput
import aoc.util.multiply

class Day01 : Puzzle {
    private fun getOrderedList(input: List<Long>): List<Long> = input
        .groupBy { it } // Group the numbers
        .mapValues { it.value.count() } // Get the count
        .entries
        .sortedByDescending { it.value } // Sort them by the count descending
        .map { it.key } // Map it back to keys

    override fun part1(input: PuzzleInput): Long =
        getOrderedList(input.longs()).take(3).multiply()

    override fun part2(input: PuzzleInput): Long =
        getOrderedList(input.longs()).takeLast(3).multiply()
}
