package days

import aoc.PuzzleInput
import kotlin.test.Test
import kotlin.test.assertEquals

class Day04Test {
    @Test
    fun part1Sample() {
        assertEquals(
            expected = 31,
            actual = Day04().part1(PuzzleInput.read(4, sample = true)),
        )
    }

    @Test
    fun part1Real() {
        assertEquals(
            expected = 7920,
            actual = Day04().part1(PuzzleInput.read(4, sample = false)),
        )
    }

    @Test
    fun part2Sample() {
        assertEquals(
            expected = 16,
            actual = Day04().part2(PuzzleInput.read(4, sample = true)),
        )
    }

    @Test
    fun part2Real() {
        assertEquals(
            expected = 1912,
            actual = Day04().part2(PuzzleInput.read(4, sample = false)),
        )
    }
}
