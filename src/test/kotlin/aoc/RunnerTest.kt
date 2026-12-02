package aoc

import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class RunnerTest {
    private val puzzle = object : Puzzle {
        override fun part1(input: PuzzleInput): Any = input.ints().sum()
        override fun part2(input: PuzzleInput): Any = input.ints().size
    }

    @Test
    fun `empty year succeeds without reading inputs`() {
        val output = mutableListOf<String>()
        val runner = Runner({ null }, { _, _ -> error("Unexpected input read") }, output::add, output::add)
        assertEquals(0, runner.run(RunOptions.parse(listOf("run", "all"))))
        assertContains(output.single(), "No solutions")
    }

    @Test
    fun `selected part uses sample input`() {
        val output = mutableListOf<String>()
        val runner = Runner({ puzzle }, { day, sample ->
            assertEquals(8, day)
            assertEquals(true, sample)
            PuzzleInput("2 3")
        }, output::add, output::add)
        assertEquals(0, runner.run(RunOptions.parse(listOf("run", "08", "--sample", "--part", "1"))))
        assertContains(output.single(), "Part 1: 5")
    }

    @Test
    fun `missing selected solution fails`() {
        val errors = mutableListOf<String>()
        val runner = Runner({ null }, { _, _ -> PuzzleInput("") }, {}, errors::add)
        assertEquals(1, runner.run(RunOptions.parse(listOf("run", "1"))))
        assertContains(errors.single(), "Day01")
    }

    @Test
    fun `missing input fails with day context`() {
        val errors = mutableListOf<String>()
        val runner = Runner({ puzzle }, { _, _ -> error("Missing data") }, {}, errors::add)
        assertEquals(1, runner.run(RunOptions.parse(listOf("run", "1"))))
        assertContains(errors.single(), "Day01: Missing data")
    }

    @Test
    fun `failing part does not hide successful part or overall failure`() {
        val output = mutableListOf<String>()
        val errors = mutableListOf<String>()
        val broken = object : Puzzle {
            override fun part1(input: PuzzleInput): Any = error("Bad puzzle")
            override fun part2(input: PuzzleInput): Any = 42
        }
        val runner = Runner({ broken }, { _, _ -> PuzzleInput("") }, output::add, errors::add)
        assertEquals(1, runner.run(RunOptions.parse(listOf("run", "1"))))
        assertContains(output.single(), "Part 2: 42")
        assertContains(errors.single(), "Bad puzzle")
    }

    @Test
    fun `unfinished parts fail with useful messages`() {
        val unfinished = object : Puzzle {
            override fun part1(input: PuzzleInput): Any = TODO("Solve part 1")
            override fun part2(input: PuzzleInput): Any = 0
        }
        val errors = mutableListOf<String>()
        val runner = Runner({ unfinished }, { _, _ -> PuzzleInput("") }, {}, errors::add)
        assertEquals(1, runner.run(RunOptions.parse(listOf("run", "1", "--part", "1"))))
        assertContains(errors.single(), "unfinished")
    }

    @Test
    fun `invalid arguments are rejected`() {
        for (args in listOf(
            emptyList(), listOf("run"), listOf("run", "0"), listOf("run", "26"),
            listOf("run", "1", "--part", "3"), listOf("run", "1", "--part"),
            listOf("run", "1", "--unknown"), listOf("run", "1", "--sample", "--sample"),
            listOf("run", "1", "--part", "1", "--part", "2"),
        )) {
            assertFailsWith<IllegalArgumentException>(args.toString()) { RunOptions.parse(args) }
        }
    }
}
