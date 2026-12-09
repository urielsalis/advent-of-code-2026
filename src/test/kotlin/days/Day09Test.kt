package days

import aoc.PuzzleInput
import kotlin.test.Test
import kotlin.test.assertEquals

class Day09Test {
    @Test
    fun part1Sample() {
        assertEquals(
            expected = 1853455L,
            actual = Day09().part1(PuzzleInput.read(9, sample = true)),
        )
    }

    @Test
    fun part1Real() {
        assertEquals(
            expected = 8039704492L,
            actual = Day09().part1(PuzzleInput.read(9, sample = false)),
        )
    }

    @Test
    fun part2Sample() {
        assertEquals(
            expected = 2663193L,
            actual = Day09().part2(PuzzleInput.read(9, sample = true)),
        )
    }

    @Test
    fun part2Real() {
        assertEquals(
            expected = 8713616219L,
            actual = Day09().part2(PuzzleInput.read(9, sample = false)),
        )
    }
}
