package days

import aoc.PuzzleInput
import kotlin.test.Test
import kotlin.test.assertEquals

class Day05Test {
    @Test
    fun part1Sample() {
        assertEquals(
            expected = 4268,
            actual = Day05().part1(PuzzleInput.read(5, sample = true)),
        )
    }

    @Test
    fun part1Real() {
        assertEquals(
            expected = 19096,
            actual = Day05().part1(PuzzleInput.read(5, sample = false)),
        )
    }

    @Test
    fun part2Sample() {
        assertEquals(
            expected = 35332647,
            actual = Day05().part2(PuzzleInput.read(5, sample = true)),
        )
    }

    @Test
    fun part2Real() {
        assertEquals(
            expected = 40829482,
            actual = Day05().part2(PuzzleInput.read(5, sample = false)),
        )
    }
}
