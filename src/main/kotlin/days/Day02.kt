package days

import aoc.Puzzle
import aoc.PuzzleInput
import aoc.util.frequencies

class Day02 : Puzzle {
    private enum class Color(val num: Int, val c: Char) {
        Red(1, 'r'),
        Orange(2, 'o'),
        Yellow(3, 'y'),
        Green(4, 'g'),
        Blue(5, 'b'),
        Violet(6, 'v');

        companion object {
            fun resolveColor(c: Char) = entries.first { it.c == c }
        }
    }

    private fun calculateDifference(current: Color, new: Color): Int {
        if (current.num < new.num) {
            return new.num - current.num
        }
        return 6 - current.num + new.num
    }

    private fun runProgram(colors: List<Color>): Long {
        var totalDistance = 0L
        var currentColor = Color.Red
        colors.forEach { new ->
            totalDistance += calculateDifference(currentColor, new)
            currentColor = new
        }
        return totalDistance
    }

    override fun part1(input: PuzzleInput): Long {
        return runProgram(input.text.toCharArray().map { Color.resolveColor(it) })
    }

    private fun calculateFurthestColor(remaining: Set<Color>, current: Color): Color {
        if(remaining.contains(current)) {
            return current
        }
        return remaining.maxBy { calculateDifference(current, it) }
    }

    override fun part2(input: PuzzleInput): Long {
        val freqs =
            input.text.toCharArray().map { Color.resolveColor(it) }.frequencies().toMutableMap()
        var finalProgram = mutableListOf<Color>()
        var lastColor = Color.Red
        while(freqs.isNotEmpty()) {
            val furthestColor = calculateFurthestColor(freqs.keys, lastColor)
            finalProgram.addAll(List(freqs[furthestColor]!!.toInt()) { furthestColor })
            freqs.remove(furthestColor)
            lastColor = furthestColor
        }

        return runProgram(finalProgram)
    }
}
