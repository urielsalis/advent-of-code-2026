package days

import aoc.Puzzle
import aoc.PuzzleInput
import aoc.util.intersection
import aoc.util.subtract

class Day11 : Puzzle {
    override fun part1(input: PuzzleInput): Long =
        input.lines.map(::parseInstruction).fold(2026L) { acc, i -> i.execute(acc) }

    override fun part2(input: PuzzleInput): Long {
        // Wide enough to cover every ID while leaving headroom so shifts never overflow
        val maxBound = 1L shl 60
        val segments = input.lines.map(::parseInstruction)
            .fold(listOf(Segment(-maxBound..maxBound, 1))) { current, i ->
                current.flatMap { s -> i.execute(s.range).map { Segment(it, s.count) } }
                    .flattenOverlaps()
            }
        return segments.filter { 2026L in it.range }.sumOf { it.count }
    }
}

private fun parseInstruction(line: String): Instruction {
    val base = parseOperation(line.removePrefix("acc = ").substringBefore(" if "))
    val condition = line.substringAfter(" if ", missingDelimiterValue = "")
    return if (condition.isEmpty()) base else ConditionalInstruction(
        base, parseCondition(condition)
    )
}

private fun parseOperation(text: String): Instruction = when {
    text.startsWith("acc + ") -> AddToAccInstruction(text.removePrefix("acc + ").toLong())
    text.endsWith(" - acc") -> NegateInstruction(
        AddToAccInstruction(
            text.removeSuffix(" - acc").toLong()
        )
    )

    else -> error("Invalid operation: $text")
}

private fun parseCondition(text: String): LongRange {
    val (_, op, y) = text.split(" ")
    return when (op) {
        "<" -> Long.MIN_VALUE..<y.toLong()
        ">" -> y.toLong() + 1..Long.MAX_VALUE
        else -> error("Invalid condition: $text")
    }
}

private data class Segment(val range: LongRange, val count: Long)

private fun List<Segment>.flattenOverlaps(): List<Segment> {
    val countChanges = sortedMapOf<Long, Long>()
    for ((range, count) in this) {
        countChanges.merge(range.first, count, Long::plus)
        countChanges.merge(range.last + 1, -count, Long::plus)
    }
    val boundaries = countChanges.keys.toList()
    val counts = countChanges.values.runningReduce(Long::plus)
    return boundaries.zipWithNext().zip(counts)
        .filter { (_, count) -> count != 0L }
        .map { (bounds, count) -> Segment(bounds.first..<bounds.second, count) }
}

private sealed interface Instruction {
    fun execute(acc: Long): Long
    fun execute(range: LongRange): List<LongRange>
}

private class AddToAccInstruction(val num: Long) : Instruction {
    override fun execute(acc: Long): Long = acc + num
    override fun execute(range: LongRange) = listOf(range.first + num..range.last + num)
}

private class NegateInstruction(val inner: Instruction) : Instruction {
    override fun execute(acc: Long): Long = inner.execute(-acc)
    override fun execute(range: LongRange) = inner.execute(-range.last..-range.first)
}

private class ConditionalInstruction(val inner: Instruction, val matching: LongRange) :
    Instruction {
    override fun execute(acc: Long): Long = if (acc in matching) inner.execute(acc) else acc
    override fun execute(range: LongRange): List<LongRange> {
        val hit = range.intersection(matching)
        return (if (hit.isEmpty()) emptyList() else inner.execute(hit)) + range.subtract(matching)
    }
}
