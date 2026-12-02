#!/usr/bin/env bash
set -euo pipefail

root=$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")/.." && pwd)
work=$(mktemp -d "${TMPDIR:-/tmp}/aoc-cli.XXXXXX")
work=$(cd -- "$work" && pwd)
trap 'rm -rf -- "$work"' EXIT
case_number=0

fail() {
    printf 'FAIL: %s\n' "$*" >&2
    exit 1
}

fixture() {
    case_number=$((case_number + 1))
    project="$work/project $case_number"
    mkdir -p "$project"
    cp "$root/aoc" "$root/run_all_days.sh" "$project/"
    export STUB_GRADLE_LOG="$project/gradle.log"
    export STUB_GRADLE_EXIT=0
    : > "$STUB_GRADLE_LOG"
    cat > "$project/gradlew" <<'STUB'
#!/usr/bin/env bash
set -euo pipefail
printf '<invocation>\n' >> "$STUB_GRADLE_LOG"
printf '<%s>\n' "$@" >> "$STUB_GRADLE_LOG"
[[ $PWD == "$(dirname -- "$STUB_GRADLE_LOG")" ]] || exit 99
exit "$STUB_GRADLE_EXIT"
STUB
    chmod +x "$project/gradlew"
}

expect_exit() {
    local expected=$1 actual
    shift
    if "$@" > "$work/output" 2>&1; then
        actual=0
    else
        actual=$?
    fi
    if [[ $actual != "$expected" ]]; then
        cat "$work/output" >&2
        fail "Expected exit $expected, got $actual: $*"
    fi
}

expect_gradle() {
    local status=$1
    shift
    printf '<invocation>\n' > "$work/expected"
    printf '<%s>\n' "$@" >> "$work/expected"
    diff -u "$work/expected" "$STUB_GRADLE_LOG" || fail "Incorrect Gradle invocation"
    : > "$STUB_GRADLE_LOG"
    [[ $status == "$STUB_GRADLE_EXIT" ]] || fail "Incorrect test setup"
}

no_gradle() {
    [[ ! -s $STUB_GRADLE_LOG ]] || fail "Unexpected Gradle invocation"
}

# All commands run from outside the fixture, whose path also contains spaces.
cd -- "$work"
fixture
expect_exit 0 "$project/aoc"
expect_exit 0 "$project/aoc" help
expect_exit 0 "$project/aoc" --help
expect_exit 0 "$project/aoc" -h
no_gradle

expect_exit 0 "$project/aoc" run 08 --sample --part 2
expect_gradle 0 run --console=plain '--args=run 08 --sample --part 2'
expect_exit 0 "$project/aoc" run 9 --part 1 --sample
expect_gradle 0 run --console=plain '--args=run 09 --part 1 --sample'
expect_exit 0 "$project/aoc" run 0001
expect_gradle 0 run --console=plain '--args=run 01'
expect_exit 0 "$project/aoc" run all --sample --part 1
expect_gradle 0 run --console=plain '--args=run all --sample --part 1'
expect_exit 0 "$project/run_all_days.sh"
expect_gradle 0 run --console=plain '--args=run all'
expect_exit 0 "$project/run_all_days.sh" --sample --part 2
expect_gradle 0 run --console=plain '--args=run all --sample --part 2'
expect_exit 0 "$project/aoc" test
expect_gradle 0 test
expect_exit 0 "$project/aoc" test 09
expect_gradle 0 test --tests days.Day09Test
expect_exit 0 "$project/aoc" check
expect_gradle 0 check

export STUB_GRADLE_EXIT=37
expect_exit 37 "$project/aoc" run 01
expect_gradle 37 run --console=plain '--args=run 01'
expect_exit 37 "$project/run_all_days.sh"
expect_gradle 37 run --console=plain '--args=run all'
expect_exit 37 "$project/aoc" test
expect_gradle 37 test
expect_exit 37 "$project/aoc" test 08
expect_gradle 37 test --tests days.Day08Test
expect_exit 37 "$project/aoc" check
expect_gradle 37 check
export STUB_GRADLE_EXIT=0

for day in 0 00 26 99 -1 +1 1.0 0x08 '1; echo unsafe' '' 999999999999999999999999; do
    for command in run new test; do
        expect_exit 1 "$project/aoc" "$command" "$day"
    done
done
expect_exit 1 "$project/aoc" unknown
expect_exit 1 "$project/aoc" ''
expect_exit 1 "$project/aoc" run
expect_exit 1 "$project/aoc" new
expect_exit 1 "$project/aoc" new 01 extra
expect_exit 1 "$project/aoc" test 01 extra
expect_exit 1 "$project/aoc" check extra
expect_exit 1 "$project/aoc" help extra
expect_exit 1 "$project/aoc" run all extra
expect_exit 1 "$project/aoc" run 01 --part
expect_exit 1 "$project/aoc" run 01 --part 0
expect_exit 1 "$project/aoc" run 01 --part 3
expect_exit 1 "$project/aoc" run 01 --sample --sample
expect_exit 1 "$project/aoc" run 01 --part 1 --part 2
expect_exit 1 "$project/aoc" run 01 --unknown
no_gradle

# Exercise every valid day, including the decimal/octal boundary at 08 and 09.
fixture
for ((number = 1; number <= 25; number++)); do
    printf -v day '%02d' "$number"
    expect_exit 0 "$project/aoc" new "$day"
    solution="$project/src/main/kotlin/days/Day${day}.kt"
    test="$project/src/test/kotlin/days/Day${day}Test.kt"
    [[ -f $solution && -f $test ]] || fail "Missing Kotlin files for $day"
    [[ -f $project/data/Day${day}.txt && ! -s $project/data/Day${day}.txt ]] || fail "Missing empty input"
    [[ -f $project/data/Day${day}_test.txt && ! -s $project/data/Day${day}_test.txt ]] || fail "Missing empty sample"
    grep -Fq "class Day${day} : Puzzle" "$solution" || fail "Wrong solution class"
    grep -Fq 'override fun part1(input: PuzzleInput): Any = TODO(' "$solution" || fail "Missing part 1"
    grep -Fq 'override fun part2(input: PuzzleInput): Any = TODO(' "$solution" || fail "Missing part 2"
    grep -Fq "class Day${day}Test" "$test" || fail "Wrong test class"
    grep -Fq "PuzzleInput.read($number, sample = true)" "$test" || fail "Wrong sample day"
    grep -Fq 'expected = TODO("Fill in the expected part 1 sample answer")' "$test" || fail "Missing part 1 expected TODO"
    grep -Fq 'expected = TODO("Fill in the expected part 2 sample answer")' "$test" || fail "Missing part 2 expected TODO"
    grep -Fq 'expected = TODO("Fill in the expected part 1 real answer")' "$test" || fail "Missing part 1 real expected TODO"
    grep -Fq 'expected = TODO("Fill in the expected part 2 real answer")' "$test" || fail "Missing part 2 real expected TODO"
    expect_exit 1 "$project/aoc" new "$number"
done
no_gradle
fixture
expect_exit 0 "$project/aoc" new 8
[[ -f $project/src/main/kotlin/days/Day08.kt ]] || fail "Unpadded day not normalized"
no_gradle

# A collision at ANY of the four paths must leave the entire tree unchanged,
# even when earlier paths do not yet exist. Include directories and dangling links.
for path in src/main/kotlin/days/Day01.kt src/test/kotlin/days/Day01Test.kt data/Day01_test.txt data/Day01.txt; do
    for kind in file directory symlink; do
        fixture
        mkdir -p "$(dirname -- "$project/$path")"
        case "$kind" in
            file) printf 'keep me\n' > "$project/$path" ;;
            directory) mkdir "$project/$path" ;;
            symlink) ln -s missing-target "$project/$path" ;;
        esac
        mkdir "$work/before $case_number"
        cp -RP "$project/." "$work/before $case_number/"
        expect_exit 1 "$project/aoc" new 01
        if [[ $kind == symlink ]]; then
            # Compare links explicitly: diff may follow dangling links.
            [[ -L $project/$path && $(readlink "$project/$path") == missing-target ]] || fail "Symlink overwritten"
            rm -- "$project/$path" "$work/before $case_number/$path"
        fi
        diff -r "$work/before $case_number" "$project" || fail "Partial scaffold created after a $path collision"
        no_gradle
    done
done

fixture
printf 'blocked\n' > "$project/src"
expect_exit 1 "$project/aoc" new 01
[[ $(< "$project/src") == blocked && ! -e $project/data/Day01.txt ]] || fail "Ignored mkdir failure"
no_gradle

printf 'PASS: CLI scaffold, validation, argument boundaries, cwd, and failure propagation\n'
