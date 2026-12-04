package days

import aoc.Puzzle
import aoc.PuzzleInput

class Day04 : Puzzle {
    private fun doesItFit(barcode: String, k: Int): Boolean {
        for (group in 0 until k) {
            var expectedColor = '?'
            for (i in group until barcode.length step k) {
                val color = barcode[i]
                if (color == '?') continue
                if (expectedColor == '?') expectedColor = color
                if (expectedColor != color) return false
            }
        }
        return true
    }

    private fun minInstructions(barcode: String): Int =
        (1..barcode.length).first { doesItFit(barcode, it) }

    override fun part1(input: PuzzleInput): Int = input.lines.sumOf(::minInstructions)

    override fun part2(input: PuzzleInput): Int = minInstructions(input.lines.joinToString(""))
}
