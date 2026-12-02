package aoc

import java.lang.reflect.InvocationTargetException
import kotlin.system.exitProcess
import kotlin.time.Duration.Companion.nanoseconds

internal data class RunOptions(val day: Int?, val sample: Boolean, val parts: List<Int>) {
    companion object {
        fun parse(args: List<String>): RunOptions {
            require(args.size >= 2 && args[0] == "run") {
                "Usage: ./aoc run <day|all> [--sample] [--part 1|2]"
            }
            val day = if (args[1] == "all") null else {
                require(args[1].matches(Regex("[0-9]{1,2}"))) { "Expected a day (1..25) or all" }
                args[1].toInt().also { require(it in 1..25) { "Day must be between 1 and 25" } }
            }
            var sample = false
            var part: Int? = null
            var index = 2
            while (index < args.size) {
                when (args[index]) {
                    "--sample" -> {
                        require(!sample) { "Duplicate --sample" }
                        sample = true
                    }
                    "--part" -> {
                        require(part == null) { "Duplicate --part" }
                        index++
                        part = args.getOrNull(index)?.toIntOrNull()
                        require(part == 1 || part == 2) { "--part must be 1 or 2" }
                    }
                    else -> throw IllegalArgumentException("Unknown option: ${args[index]}")
                }
                index++
            }
            return RunOptions(day, sample, part?.let { listOf(it) } ?: listOf(1, 2))
        }
    }
}

internal class Runner(
    private val loadPuzzle: (Int) -> Puzzle? = ::discoverPuzzle,
    private val loadInput: (Int, Boolean) -> PuzzleInput = { day, sample -> PuzzleInput.read(day, sample) },
    private val output: (String) -> Unit = ::println,
    private val error: (String) -> Unit = System.err::println,
) {
    private enum class Outcome { MISSING, SUCCESS, FAILURE }

    fun run(options: RunOptions): Int {
        val days = options.day?.let { listOf(it) } ?: (1..25).toList()
        val outcomes = days.map { day ->
            val label = "Day${day.toString().padStart(2, '0')}"
            runCatching { runDay(day, label, options) }.getOrElse { failure ->
                if (failure !is Exception) throw failure
                error("$label: ${failure.message ?: failure.javaClass.simpleName}")
                Outcome.FAILURE
            }
        }
        if (outcomes.all { it == Outcome.MISSING }) {
            output("No solutions found. Create one with ./aoc new 01")
        }
        return if (Outcome.FAILURE in outcomes) 1 else 0
    }

    private fun runDay(day: Int, label: String, options: RunOptions): Outcome {
        val puzzle = loadPuzzle(day)
        return if (puzzle == null) {
            if (options.day == null) {
                Outcome.MISSING
            } else {
                error("$label: No solution found; create it with ./aoc new $day")
                Outcome.FAILURE
            }
        } else {
            val input = loadInput(day, options.sample)
            val results = options.parts.map { runPart(label, it, puzzle, input) }
            if (results.all { it }) Outcome.SUCCESS else Outcome.FAILURE
        }
    }

    private fun runPart(label: String, part: Int, puzzle: Puzzle, input: PuzzleInput): Boolean {
        return runCatching {
            val start = System.nanoTime()
            val answer = if (part == 1) puzzle.part1(input) else puzzle.part2(input)
            val elapsed = (System.nanoTime() - start).nanoseconds
            output("$label Part $part: $answer ($elapsed)")
            true
        }.getOrElse { failure ->
            when (failure) {
                is NotImplementedError -> error("$label Part $part: unfinished (${failure.message})")
                is Exception -> error("$label Part $part: ${failure.javaClass.simpleName}: ${failure.message}")
                else -> throw failure
            }
            false
        }
    }
}

/** The fixed AoC day range avoids classpath scanning or a registry that needs manual updates. */
private fun discoverPuzzle(day: Int): Puzzle? {
    val name = "days.Day${day.toString().padStart(2, '0')}"
    val type = try {
        Class.forName(name)
    } catch (_: ClassNotFoundException) {
        return null
    }
    return try {
        type.asSubclass(Puzzle::class.java).getDeclaredConstructor().newInstance()
    } catch (exception: InvocationTargetException) {
        throw exception.targetException
    }
}

fun main(args: Array<String>) {
    val options = try {
        RunOptions.parse(args.toList())
    } catch (exception: IllegalArgumentException) {
        System.err.println(exception.message)
        exitProcess(2)
    }
    exitProcess(Runner().run(options))
}
