package days

import aoc.Puzzle
import aoc.PuzzleInput
import aoc.util.floodFill

class Day05 : Puzzle {
    private fun parseButton(label: String): (Int) -> Int = when {
        label == "bksp" -> { value -> value / 10 }
        label == "oct" -> { value -> value.toString(8).toInt() }
        label.startsWith("*") -> { value -> value * label.drop(1).toInt() }
        label.startsWith("/") -> { value -> value / label.drop(1).toInt() }
        "->" in label -> { value -> value.toString().replace(label.first(), label.last()).toInt() }
        else -> { value -> "$value$label".toInt() }
    }

    private fun parseButtons(input: String): List<(Int) -> Int> =
        Regex("""\[([^]]+)]""").findAll(input).map { parseButton(it.groupValues[1]) }.toList()

    private fun List<(Int) -> Int>.pressAll(value: Int) = map { press -> press(value) }

    override fun part1(input: PuzzleInput): Int {
        val buttons = parseButtons(input.text)
        var values = setOf(0)
        repeat(3) { values = values.flatMap { buttons.pressAll(it) }.toSet() }
        return values.sum()
    }

    override fun part2(input: PuzzleInput): Int {
        val buttons = parseButtons(input.text)
        return floodFill(0) { value -> buttons.pressAll(value).filter { it <= 9999 } }.sum()
    }
}
