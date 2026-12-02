package days

import aoc.PuzzleInput
import kotlin.test.Test
import kotlin.test.assertEquals

class Day02Test {
    @Test
    fun part1Sample() {
        assertEquals(
            expected = 11,
            actual = Day02().part1(PuzzleInput("roygbv"))
        )
        assertEquals(
            expected = 30,
            actual = Day02().part1(PuzzleInput("vbgyor"))
        )
        assertEquals(
            expected = 35,
            actual = Day02().part1(PuzzleInput("vvvvvv"))
        )
        assertEquals(
            expected = 53,
            actual = Day02().part1(PuzzleInput.read(2, sample = true)),
        )
    }

    @Test
    fun part1Real() {
        assertEquals(
            expected = 3681L,
            actual = Day02().part1(PuzzleInput.read(2, sample = false)),
        )
    }

    @Test
    fun part2Sample() {
        assertEquals(
            expected = 32,
            actual = Day02().part2(PuzzleInput("rybryb")),
        )
        assertEquals(
            expected = 33,
            actual = Day02().part2(PuzzleInput("vrvbvg")),
        )
        assertEquals(
            expected = 55,
            actual = Day02().part2(PuzzleInput("groovyyoyo")),
        )
        assertEquals(
            expected = 103,
            actual = Day02().part2(PuzzleInput("roygbvroygbvroygbv")),
        )
        assertEquals(
            expected = 283L,
            actual = Day02().part2(PuzzleInput.read(2, sample = true)),
        )
    }

    @Test
    fun part2Real() {
        assertEquals(
            expected = 5935L,
            actual = Day02().part2(PuzzleInput.read(2, sample = false)),
        )
    }
}
