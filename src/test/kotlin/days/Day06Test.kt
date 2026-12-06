package days

import aoc.PuzzleInput
import kotlin.test.Test
import kotlin.test.assertEquals

class Day06Test {
    @Test
    fun part1Sample() {
        assertEquals(
            expected = 6,
            actual = Day06().part1(PuzzleInput.read(6, sample = true)),
        )
    }

    @Test
    fun part1Real() {
        assertEquals(
            expected = 1538,
            actual = Day06().part1(PuzzleInput.read(6, sample = false)),
        )
    }

    @Test
    fun part2Real() {
        assertEquals(
            expected = "43,38",
            actual = Day06().part2(PuzzleInput.read(6, sample = false)),
        )
    }
}
