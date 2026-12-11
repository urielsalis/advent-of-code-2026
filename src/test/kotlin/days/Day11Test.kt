package days

import aoc.PuzzleInput
import kotlin.test.Test
import kotlin.test.assertEquals

class Day11Test {
    @Test
    fun part1Sample() {
        assertEquals(
            expected = 3545L,
            actual = Day11().part1(PuzzleInput.read(11, sample = true)),
        )
    }

    @Test
    fun part1Real() {
        assertEquals(
            expected = 27248337L,
            actual = Day11().part1(PuzzleInput.read(11, sample = false)),
        )
    }

    @Test
    fun part2Sample() {
        assertEquals(
            expected = 40L,
            actual = Day11().part2(PuzzleInput.read(11, sample = true)),
        )
    }

    @Test
    fun part2Real() {
        assertEquals(
            expected = 207873533846238L,
            actual = Day11().part2(PuzzleInput.read(11, sample = false)),
        )
    }
}
