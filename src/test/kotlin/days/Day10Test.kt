package days

import aoc.PuzzleInput
import kotlin.test.Test
import kotlin.test.assertEquals

class Day10Test {
    @Test
    fun part1Sample() {
        assertEquals(
            expected = 48384L,
            actual = Day10().part1(PuzzleInput.read(10, sample = true)),
        )
    }

    @Test
    fun part1Real() {
        assertEquals(
            expected = 46953553920L,
            actual = Day10().part1(PuzzleInput.read(10, sample = false)),
        )
    }

    @Test
    fun part2Sample() {
        assertEquals(
            expected = 11424L,
            actual = Day10().part2(PuzzleInput.read(10, sample = true)),
        )
    }

    @Test
    fun part2Real() {
        assertEquals(
            expected = 1083440000L,
            actual = Day10().part2(PuzzleInput.read(10, sample = false)),
        )
    }
}
