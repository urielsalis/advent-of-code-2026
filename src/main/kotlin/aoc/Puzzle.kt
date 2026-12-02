package aoc

/** Each part receives the same immutable input; keep mutable puzzle state local to the part. */
interface Puzzle {
    fun part1(input: PuzzleInput): Any
    fun part2(input: PuzzleInput): Any
}
