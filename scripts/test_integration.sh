#!/usr/bin/env bash
set -euo pipefail

root=$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")/.." && pwd)
fixture=$(mktemp -d)
trap 'rm -rf -- "$fixture"' EXIT

fail() {
    printf 'FAIL: %s\n' "$*" >&2
    exit 1
}

# Exercise real scaffolding and class discovery without adding a fake day to the repository.
cp "$root"/{aoc,run_all_days.sh,gradlew,build.gradle.kts,settings.gradle.kts,gradle.properties,detekt-config.yml} "$fixture/"
cp -R "$root/gradle" "$root/scripts" "$fixture/"
mkdir -p "$fixture/src/main/kotlin" "$fixture/src/test/kotlin"
cp -R "$root/src/main/kotlin/aoc" "$fixture/src/main/kotlin/"
cp -R "$root/src/test/kotlin/aoc" "$fixture/src/test/kotlin/"
cd -- "$fixture"
./aoc new 01
cat > src/main/kotlin/days/Day01.kt <<'KOTLIN'
package days

import aoc.Puzzle
import aoc.PuzzleInput

class Day01 : Puzzle {
    override fun part1(input: PuzzleInput): Any = input.ints().sum()
    override fun part2(input: PuzzleInput): Any = input.ints().size
}
KOTLIN
cat > src/test/kotlin/days/Day01Test.kt <<'KOTLIN'
package days

import aoc.PuzzleInput
import kotlin.test.Test
import kotlin.test.assertEquals

class Day01Test {
    @Test
    fun sample() {
        val input = PuzzleInput.read(1, sample = true)
        assertEquals(3, Day01().part1(input))
        assertEquals(2, Day01().part2(input))
    }
}
KOTLIN
printf '1\n2\n' > data/Day01_test.txt
printf '10\n20\n30\n' > data/Day01.txt

./aoc test 01
printf '9\n' > data/Day01_test.txt
if ./aoc test 01 > changed-sample.log 2>&1; then
    printf 'FAIL: Tests ignored a sample-only edit\n' >&2
    exit 1
fi
[[ $(< changed-sample.log) == *'AssertionFailedError'* ]] || fail "Sample edit did not fail its assertion"
printf '1\n2\n' > data/Day01_test.txt
./aoc test 01
rm data/Day01_test.txt
if ./aoc test 01 > deleted-sample.log 2>&1; then
    printf 'FAIL: Tests ignored a deleted sample\n' >&2
    exit 1
fi
[[ $(< deleted-sample.log) == *'NoSuchFileException'* ]] || fail "Sample deletion did not fail its read"
printf '1\n2\n' > data/Day01_test.txt
sample=$(./aoc run all --sample)
printf '%s\n' "$sample"
[[ $sample == *'Day01 Part 1: 3 ('* && $sample == *'Day01 Part 2: 2 ('* ]] || fail "Wrong sample answers"
real=$(./aoc run 01 --part 1)
printf '%s\n' "$real"
[[ $real == *'Day01 Part 1: 60 ('* && $real != *'Day01 Part 2:'* ]] || fail "Wrong real answer or part selection"
cat > src/main/kotlin/days/Day02.kt <<'KOTLIN'
package days

import aoc.Puzzle
import aoc.PuzzleInput

class Day02 : Puzzle {
    init { error("constructor-context-marker") }
    override fun part1(input: PuzzleInput): Any = 0
    override fun part2(input: PuzzleInput): Any = 0
}
KOTLIN
if ./aoc run 02 > constructor-error.log 2>&1; then
    printf 'FAIL: Constructor failure unexpectedly succeeded\n' >&2
    exit 1
fi
[[ $(< constructor-error.log) == *'Day02: constructor-context-marker'* ]] || fail "Constructor cause was hidden"

cat > src/main/kotlin/days/Day02.kt <<'KOTLIN'
package days

import aoc.Puzzle
import aoc.PuzzleInput

class Day02 : Puzzle {
    init { throw InternalError("constructor-fatal-marker") }
    override fun part1(input: PuzzleInput): Any = 0
    override fun part2(input: PuzzleInput): Any = 0
}
KOTLIN
cat > src/main/kotlin/days/Day03.kt <<'KOTLIN'
package days

import aoc.Puzzle
import aoc.PuzzleInput

class Day03 : Puzzle {
    override fun part1(input: PuzzleInput): Any = "SHOULD_NOT_RUN"
    override fun part2(input: PuzzleInput): Any = "SHOULD_NOT_RUN"
}
KOTLIN
: > data/Day03.txt
if ./aoc run all > constructor-fatal.log 2>&1; then
    printf 'FAIL: Fatal constructor error unexpectedly succeeded\n' >&2
    exit 1
fi
fatal=$(< constructor-fatal.log)
[[ $fatal == *'InternalError: constructor-fatal-marker'* && $fatal != *'SHOULD_NOT_RUN'* ]] || fail "Fatal cause was swallowed"

rm data/Day01.txt
if ./aoc run 01 > missing-input.log 2>&1; then
    printf 'FAIL: Missing input unexpectedly succeeded\n' >&2
    exit 1
fi
[[ $(< missing-input.log) == *'Day01:'* ]] || fail "Missing input error omitted the day"
printf 'PASS: Real Gradle scaffold, sample tests/cache invalidation, discovery, constructor failures, inputs, parts, and failure exit\n'
