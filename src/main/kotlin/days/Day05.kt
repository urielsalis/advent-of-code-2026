package days

import aoc.Puzzle
import aoc.PuzzleInput
import aoc.util.floodFill

class Day05 : Puzzle {
    private sealed interface Button {
        fun press(value: Int): Int
    }

    private class Append(val digit: Int) : Button {
        override fun press(value: Int) = if (value == 0) digit else "$value$digit".toInt()
    }

    private class Multiply(val factor: Int) : Button {
        override fun press(value: Int) = value * factor
    }

    private class Divide(val divisor: Int) : Button {
        override fun press(value: Int) = value / divisor
    }

    private class Replace(val from: Char, val to: Char) : Button {
        override fun press(value: Int) = value.toString().replace(from, to).toInt()
    }

    private data object Octal : Button {
        override fun press(value: Int) = value.toString(8).toInt()
    }

    private data object Backspace : Button {
        override fun press(value: Int) = value / 10
    }

    private fun parseButtons(input: String): List<Button> =
        Regex("""\[([^]]+)]""").findAll(input).map { match ->
            val label = match.groupValues[1]
            when {
                label == "bksp" -> Backspace
                label == "oct" -> Octal
                label.startsWith("*") -> Multiply(label.drop(1).toInt())
                label.startsWith("/") -> Divide(label.drop(1).toInt())
                "->" in label -> Replace(label.first(), label.last())
                else -> Append(label.toInt())
            }
        }.toList()

    private fun List<Button>.pressAll(value: Int) = map { it.press(value) }

    override fun part1(input: PuzzleInput): Int {
        val buttons = parseButtons(input.text)
        val afterThreePresses = (1..3).fold(setOf(0)) { values, _ ->
            values.flatMapTo(mutableSetOf()) { buttons.pressAll(it) }
        }
        return (afterThreePresses + 0).sum()
    }

    override fun part2(input: PuzzleInput): Int {
        val buttons = parseButtons(input.text)
        return floodFill(0) { value -> buttons.pressAll(value).filter { it <= 9999 } }.sum()
    }
}
