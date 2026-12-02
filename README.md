# advent-of-code-2026

Kotlin solutions for [Advent of Code](https://adventofcode.com/), with a Bash CLI and a shared puzzle runner.

## Requirements

- Bash and **JDK 21** installed locally. Gradle can run on a newer supported JDK (including 25), but compilation, tests, and static analysis use the detected JDK 21 toolchain. Check installed JDKs with `./gradlew -q javaToolchains`.
- Network access on the first build to download the Gradle distribution, Kotlin tooling, and dependencies. No system Gradle installation is needed: commands use `./gradlew`.

The first Gradle command can take longer because of these downloads and compilation. Warmed runs reuse local caches and up-to-date build outputs, but still start Gradle and the runner. There are no fixed timing guarantees.

Tooling: Kotlin **2.4.21**, JUnit **6.1.3**, detekt **1.23.8**, and Gradle **9.7.0**. These are stable releases; Gradle is pinned to Kotlin's newest explicitly supported version rather than the newer, not-yet-fully-supported 9.9 release. The wrapper verifies the distribution's SHA-256 checksum. Gradle build and configuration caches are enabled.

## Commands

```sh
./aoc help
./aoc new 01                         # Scaffold a solution, tests, and input files
./aoc run 01                         # Run both parts with your puzzle input
./aoc run 08 --sample                # Run both parts with the sample input
./aoc run 09 --sample --part 1        # Run only part 1
./aoc run all                       # Run all implemented days in one runner invocation
./aoc run all --sample --part 2
./aoc test                           # Run all tests
./aoc test 01                        # Run only days.Day01Test
./aoc check                          # Run Gradle's check task (tests and static analysis)
./run_all_days.sh                    # Compatibility alias for ./aoc run all
./run_all_days.sh --sample --part 1
```

Days are decimal numbers from 1 to 25; `1` and `01` refer to the same day, and `08` and `09` are valid. Options shown for `run` can appear in either order. Commands work from another working directory too: paths are resolved relative to the scripts, not your shell's current directory.

`run` calls `./gradlew run --console=plain --args='run …'` exactly once, including for `all`. The application entry point is `aoc.MainKt`. `test [day]` calls Gradle `test`, adding `--tests days.DayXXTest` for a single day; `check` calls Gradle `check`. Exit failures are propagated. The compatibility script does not run detekt before running puzzles; use `check` for verification.

Help, scaffolding, and invalid CLI arguments do not invoke Gradle.

## Layout and puzzle contract

```text
src/main/kotlin/
  aoc/                         # Puzzle, PuzzleInput, and MainKt runner
  days/Day01.kt                # package days; class Day01 : aoc.Puzzle
src/test/kotlin/
  days/Day01Test.kt            # Sample-answer tests
  aoc/                         # Shared runtime tests
data/
  Day01.txt                   # Your personal puzzle input
  Day01_test.txt              # Sample input
```

Each day implements the shared interface:

```kotlin
package days

import aoc.Puzzle
import aoc.PuzzleInput

class Day01 : Puzzle {
    override fun part1(input: PuzzleInput): Any = TODO("Solve part 1")

    override fun part2(input: PuzzleInput): Any = TODO("Solve part 2")
}
```

`PuzzleInput` exposes `text: String`, `lines: List<String>`, `blocks: List<List<String>>`, `ints(): List<Int>`, and `longs(): List<Long>`. `PuzzleInput.read(day: Int, sample: Boolean = false)` loads `data/DayXX.txt`, or `data/DayXX_test.txt` when `sample` is true. `XX` is the two-digit day number.

## Starting a day

1. Run `./aoc new 01`. It creates exactly four files: the solution, the sample tests, and two empty input files. All four destination paths are checked before anything is created. If **any** already exists (including a directory or dangling symlink), the command fails without overwriting it or creating the other files.
2. Copy the puzzle's sample into `data/Day01_test.txt` and your personal input into `data/Day01.txt`. Inputs are supplied manually, not downloaded. The entire `data/` directory is Git-ignored; input files should remain local.
3. Replace the explicit `TODO` expected answers in `Day01Test.kt` with the sample answers, using the same value types returned by your solution (for example, `Int` versus `Long`). Implement `part1` and `part2` in `Day01.kt`.
4. Run `./aoc test 01`, then `./aoc run 01` and `./aoc check`.

**Scaffold tests are intentionally red.** They are ordinary enabled tests, not skipped or disabled: the expected-answer `TODO`s throw until replaced, and the solution `TODO`s also throw until implemented. A fresh scaffold therefore makes the test suite fail until the sample answers and solution are supplied. Fill in the sample input as well; it starts empty.

## Utility library

Import helpers from `aoc.util`. Start with the cookbooks rather than reimplementing common algorithms:

- [Coordinates, grids, graph algorithms, and pathfinding](docs/UTILITIES.md)
- [Number theory, intervals, combinatorics, memoization, and cycle detection](docs/NUMBERS_AND_ALGORITHMS.md)

The library supports plain character/number grids and generic search states. Contracts document inclusive ranges, coordinate conventions, nonnegative edge weights, overflow checks, and immutable memoization/cycle keys.

## CLI regression tests

```sh
./scripts/test_cli.sh
```

This isolated Bash harness copies the scripts into temporary projects and uses a stub `gradlew`. It checks scaffolding, no-overwrite preflight, decimal day numbering, argument boundaries, working-directory handling, and failure propagation without downloading Gradle or running Kotlin. It also runs as part of `./aoc check`.

For a real Gradle end-to-end test of the scaffold-to-solution workflow:

```sh
./scripts/test_integration.sh
```

This creates a temporary project with a disposable day, compiles and tests it, verifies sample/real input selection and missing-input failures, then removes the project. It needs the same JDK and dependencies as a normal build.
