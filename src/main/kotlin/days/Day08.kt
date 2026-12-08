package days

import aoc.Puzzle
import aoc.PuzzleInput

class Day08 : Puzzle {

    private fun parseInput(input: PuzzleInput): Triple<String, Int, Int> {
        val (seed, startStr, lengthStr) = input.lines.map { it.substringAfter(": ").trim() }
        return Triple(seed, startStr.toInt(), lengthStr.toInt())
    }

    private fun extendStr(currentStr: String, currentN: Int): String =
        currentStr + currentStr.substring(currentN - 1, 2 * currentN - 1).reversed()

    private fun findPassword(seed: String, start: Int, length: Int): String {
        var currentStr = seed
        var currentN = 1
        while (currentStr.length < start + length) {
            currentStr = extendStr(currentStr, currentN)
            currentN++
        }
        return currentStr.drop(start - 1).take(length)
    }

    override fun part1(input: PuzzleInput): String {
        val (seed, start, length) = parseInput(input)
        return findPassword(seed, start, length)
    }

    override fun part2(input: PuzzleInput): String = TODO()
}
