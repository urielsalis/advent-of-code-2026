package aoc

import java.nio.file.Path
import java.util.Collections
import kotlin.io.path.readText

/** Raw input is retained; derived views normalize CRLF without stripping grid whitespace. */
data class PuzzleInput(val text: String) {
    val lines: List<String> by lazy {
        val normalized = text.replace("\r\n", "\n").removeSuffix("\n")
        Collections.unmodifiableList(if (text.isEmpty()) emptyList() else normalized.split('\n'))
    }

    val blocks: List<List<String>> by lazy {
        buildList {
            var block = mutableListOf<String>()
            for (line in lines) {
                if (line.isBlank()) {
                    if (block.isNotEmpty()) add(Collections.unmodifiableList(block.toList()))
                    block = mutableListOf()
                } else {
                    block.add(line)
                }
            }
            if (block.isNotEmpty()) add(Collections.unmodifiableList(block.toList()))
        }
    }

    fun ints(): List<Int> = NUMBER.findAll(text).map { it.value.toInt() }.toList()

    fun longs(): List<Long> = NUMBER.findAll(text).map { it.value.toLong() }.toList()

    companion object {
        private val NUMBER = Regex("[+-]?\\d+")

        fun read(day: Int, sample: Boolean = false, directory: Path = Path.of("data")): PuzzleInput {
            require(day in 1..25) { "Day must be between 1 and 25" }
            val suffix = if (sample) "_test" else ""
            val filename = "Day${day.toString().padStart(2, '0')}$suffix.txt"
            return PuzzleInput(directory.resolve(filename).readText())
        }
    }
}
