package days

import aoc.PuzzleInput
import kotlin.test.Test
import kotlin.test.assertEquals

class Day07Test {
    @Test
    fun part1Sample() {
        assertEquals(
            expected = "10185,13797",
            actual = Day07().part1(PuzzleInput.read(7, sample = true)),
        )
    }

    @Test
    fun part1Real() {
        assertEquals(
            expected = "15794,14080",
            actual = Day07().part1(PuzzleInput.read(7, sample = false)),
        )
    }

    @Test
    fun part2Sample() {
        assertEquals(
            expected = "1,1",
            actual = Day07().part2(PuzzleInput.read(7, sample = true)),
        )
    }

    @Test
    fun part2Real() {
        assertEquals(
            expected = "11968,14206",
            actual = Day07().part2(PuzzleInput.read(7, sample = false)),
        )
    }
}
