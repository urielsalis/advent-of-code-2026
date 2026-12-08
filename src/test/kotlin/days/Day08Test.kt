package days

import aoc.PuzzleInput
import kotlin.test.Test
import kotlin.test.assertEquals

class Day08Test {
    @Test
    fun part1Sample() {
        assertEquals(
            expected = "dceacbed",
            actual = Day08().part1(PuzzleInput.read(8, sample = true)),
        )
    }

    @Test
    fun part1Real() {
        assertEquals(
            expected = "mdjtkvmdqwdjwvmd",
            actual = Day08().part1(PuzzleInput.read(8, sample = false)),
        )
    }

    @Test
    fun part2Sample() {
        assertEquals(
            expected = "edebcaac",
            actual = Day08().part2(PuzzleInput.read(8, sample = true)),
        )
    }

    @Test
    fun part2Real() {
        assertEquals(
            expected = "wtkvvwjdqwtkdmvw",
            actual = Day08().part2(PuzzleInput.read(8, sample = false)),
        )
    }
}
