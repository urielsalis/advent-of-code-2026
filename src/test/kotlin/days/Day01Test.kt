package days

import aoc.PuzzleInput
import kotlin.test.Test
import kotlin.test.assertEquals

class Day01Test {
    @Test
    fun part1Sample() {
        assertEquals(
            expected = 186276,
            actual = Day01().part1(PuzzleInput.read(1, sample = true)),
        )
    }

    @Test
    fun part1Real() {
        assertEquals(
            expected = 50516100,
            actual = Day01().part1(PuzzleInput.read(1, sample = false)),
        )
    }

    @Test
    fun part2Sample() {
        assertEquals(
            expected = 193050,
            actual = Day01().part2(PuzzleInput.read(1, sample = true)),
        )
    }

    @Test
    fun part2Real() {
        assertEquals(
            expected = 65444400,
            actual = Day01().part2(PuzzleInput.read(1, sample = false)),
        )
    }
}
