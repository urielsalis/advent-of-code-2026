package days

import aoc.PuzzleInput
import kotlin.test.Test
import kotlin.test.assertEquals
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource

class Day02Test {
    @ParameterizedTest
    @CsvSource(
        "roygbv, 11",
        "vbgyor, 30",
        "vvvvvv, 35",
    )
    fun part1Example(input: String, expected: Int) {
        assertEquals(expected, Day02().part1(PuzzleInput(input)))
    }

    @Test
    fun part1Sample() {
        assertEquals(
            expected = 53,
            actual = Day02().part1(PuzzleInput.read(2, sample = true)),
        )
    }

    @Test
    fun part1Real() {
        assertEquals(
            expected = 3681,
            actual = Day02().part1(PuzzleInput.read(2, sample = false)),
        )
    }

    @ParameterizedTest
    @CsvSource(
        "rybryb, 32",
        "vrvbvg, 33",
        "groovyyoyo, 55",
        "roygbvroygbvroygbv, 103",
    )
    fun part2Example(input: String, expected: Int) {
        assertEquals(expected, Day02().part2(PuzzleInput(input)))
    }

    @Test
    fun part2Sample() {
        assertEquals(
            expected = 283,
            actual = Day02().part2(PuzzleInput.read(2, sample = true)),
        )
    }

    @Test
    fun part2Real() {
        assertEquals(
            expected = 5935,
            actual = Day02().part2(PuzzleInput.read(2, sample = false)),
        )
    }
}
