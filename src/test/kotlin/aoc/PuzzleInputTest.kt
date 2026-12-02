package aoc

import java.nio.file.Path
import kotlin.io.path.writeText
import org.junit.jupiter.api.io.TempDir
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class PuzzleInputTest {
    @TempDir
    lateinit var directory: Path

    @Test
    fun `sample and real inputs use separate zero padded paths`() {
        directory.resolve("Day08.txt").writeText("real")
        directory.resolve("Day08_test.txt").writeText("sample")
        assertEquals("real", PuzzleInput.read(8, directory = directory).text)
        assertEquals("sample", PuzzleInput.read(8, sample = true, directory = directory).text)
    }

    @Test
    fun `input rejects days outside the event`() {
        assertFailsWith<IllegalArgumentException> { PuzzleInput.read(0, directory = directory) }
    }

    @Test
    fun `lines preserve whitespace and ignore a single final line ending`() {
        assertEquals(listOf("  # ", " x  "), PuzzleInput("  # \r\n x  \r\n").lines)
    }

    @Test
    fun `empty input has no lines`() {
        assertEquals(emptyList(), PuzzleInput("").lines)
    }

    @Test
    fun `blank lines inside and at the end are preserved`() {
        assertEquals(listOf("a", "", ""), PuzzleInput("a\n\n\n").lines)
    }

    @Test
    fun `blocks split on blank lines without trimming content`() {
        assertEquals(listOf(listOf(" a "), listOf("b", "c")), PuzzleInput("\n a \n\n \nb\nc\n").blocks)
    }

    @Test
    fun `numbers include negative values`() {
        assertEquals(listOf(-12, 3, 0), PuzzleInput("x=-12, y=3; 0").ints())
    }

    @Test
    fun `long parsing does not narrow to int`() {
        assertEquals(listOf(3000000000L), PuzzleInput("3000000000").longs())
    }

    @Test
    fun `cached lines cannot be mutated through Java interop`() {
        val input = PuzzleInput("a\nb\nc\n")
        assertFailsWith<UnsupportedOperationException> { java.util.Collections.reverse(input.lines) }
        assertEquals(listOf("a", "b", "c"), input.lines)
    }

    @Test
    fun `cached block contents cannot be mutated through Java interop`() {
        val input = PuzzleInput("a\nb\n\nc\nd\n")
        assertFailsWith<UnsupportedOperationException> { java.util.Collections.reverse(input.blocks[0]) }
        assertEquals(listOf("a", "b"), input.blocks[0])
    }

    @Test
    fun `cached block order cannot be mutated through Java interop`() {
        val input = PuzzleInput("a\nb\n\nc\nd\n")
        assertFailsWith<UnsupportedOperationException> { java.util.Collections.reverse(input.blocks) }
    }

    @Test
    fun `integer overflow is rejected`() {
        assertFailsWith<NumberFormatException> { PuzzleInput("3000000000").ints() }
    }
}
