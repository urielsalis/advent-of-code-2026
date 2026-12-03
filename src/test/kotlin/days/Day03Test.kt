package days

import aoc.PuzzleInput
import kotlin.test.Test
import kotlin.test.assertEquals

class Day03Test {
    @Test
    fun part1Sample() {
        assertEquals(
            expected = 30,
            actual = Day03().part1(PuzzleInput.read(3, sample = true)),
        )
    }

    @Test
    fun part1Real() {
        assertEquals(
            expected = 411,
            actual = Day03().part1(PuzzleInput.read(3, sample = false)),
        )
    }

    @Test
    fun part2Sample() {
        assertEquals(
            expected = 50,
            actual = Day03().part2(PuzzleInput.read(3, sample = true)),
        )
    }

    @Test
    fun part2Real() {
        assertEquals(
            expected = 2730,
            actual = Day03().part2(PuzzleInput.read(3, sample = false)),
        )
    }
}
