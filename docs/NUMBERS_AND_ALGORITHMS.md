# Numbers, collections, and algorithms cookbook

All helpers are in `aoc.util`; examples below assume `import aoc.util.*`.
They use only Kotlin/JDK APIs. Combinatorial results are `Sequence`s, not eagerly
materialized lists.

## Exact arithmetic

```kotlin
gcd(-54L, 24L)             // 6L
lcm(-21L, 6L)              // 42L
positiveMod(-1L, 3L)       // 2L
2L.pow(10)                 // 1024L
(-2L).pow(63)              // Long.MIN_VALUE
```

- `gcd(a: Long, b: Long): Long` is nonnegative; `gcd(0, 0)` is zero.
- `lcm(a: Long, b: Long): Long` is nonnegative and zero if either argument is zero,
  including `lcm(Long.MIN_VALUE, 0)`.
- GCD/LCM throw `ArithmeticException` when the mathematical result cannot fit in a
  nonnegative `Long`. In particular, `gcd(Long.MIN_VALUE, 0)` throws.
- `positiveMod(value: Long, modulus: Long): Long` returns a value in
  `0 until modulus`. Zero/negative moduli throw `IllegalArgumentException`.
- `Long.pow(exponent: Int): Long` uses exact integer arithmetic, not floating point.
  Negative exponents throw `IllegalArgumentException`; overflow throws
  `ArithmeticException`. Every base to exponent zero, including `0^0`, yields one.

## Inclusive range operations

```kotlin
(1L..5L).intersection(5L..9L) // 5L..5L
(1L..8L).subtract(3L..5L)     // listOf(1L..2L, 6L..8L)
mergeRanges(listOf(5L..8L, 1L..4L, 20L..19L)) // listOf(1L..8L)
```

- `LongRange.intersection(other: LongRange): LongRange` returns `LongRange.EMPTY`
  for disjoint ranges or an empty input.
- `LongRange.subtract(other: LongRange): List<LongRange>` returns zero, one, or two
  nonempty ranges, sorted ascending. Removing an empty range changes nothing;
  subtracting from an empty range returns an empty list.
- `mergeRanges(ranges: Iterable<LongRange>): List<LongRange>` ignores empty ranges,
  sorts, and merges overlap **and adjacency**. Empty input returns an empty list.
- All operations handle `Long.MIN_VALUE` and `Long.MAX_VALUE` without wrapping.
  They never enumerate the values inside a range.

## Generalized Chinese remainder theorem

```kotlin
import java.math.BigInteger

val result = chineseRemainder(listOf(
    Congruence(2.toBigInteger(), 6.toBigInteger()),
    Congruence(8.toBigInteger(), 9.toBigInteger()),
))
// Congruence(remainder=8, modulus=18): x = 8 + 18k

val inconsistent = chineseRemainder(listOf(
    Congruence(BigInteger.ONE, 2.toBigInteger()),
    Congruence(BigInteger.ZERO, 4.toBigInteger()),
)) // null
```

`Congruence(remainder: BigInteger, modulus: BigInteger)` requires a positive
modulus; its input remainder may be negative or outside the modulus.
`chineseRemainder(congruences: Iterable<Congruence>): Congruence?` handles shared
factors, returns `null` for inconsistent constraints, and otherwise returns the
least nonnegative solution and its positive period. The empty system is zero
modulo one. All intermediate and final calculations remain `BigInteger`.

## Lazy combinatorics and counts

```kotlin
listOf("a", "b", "c").permutations().take(2).toList()
// [[a, b, c], [a, c, b]]
listOf(1, 2, 3).combinations(2).toList()
// [[1, 2], [1, 3], [2, 3]]
listOf(1, 2, 3).unorderedPairs().toList()
// [(1, 2), (1, 3), (2, 3)]
listOf(1, 2).cartesianProduct(listOf("a", "b")).toList()
// [(1, a), (1, b), (2, a), (2, b)]
listOf("a", "b", "a").frequencies()
// {a=2L, b=1L}
```

| API | Result and boundaries |
| --- | --- |
| `List<T>.permutations()` | `Sequence<List<T>>`, in index order; empty source yields one empty list. |
| `List<T>.combinations(k: Int)` | `Sequence<List<T>>`, selecting increasing indices; zero yields one empty list, k greater than size yields none, negative k throws immediately. |
| `List<T>.unorderedPairs()` | `Sequence<Pair<T, T>>` for indices i < j; fewer than two elements yields none. |
| `List<T>.cartesianProduct(other: List<U>)` | `Sequence<Pair<T, U>>`, with the receiver as outer loop; either empty list yields none. |
| `Iterable<T>.frequencies()` | `Map<T, Long>` in first-appearance order, supports null keys; checked counts throw on overflow. |

Duplicate values at different indices remain distinct choices: `[1, 1]` has two
permutations, not one. Sequences can be iterated again and emitted lists are
independent snapshots. Do not mutate source lists while iterating. Generating
only a prefix with `take` avoids materializing the full result, but enumerating
all permutations still takes factorial time. Permutations use recursion with
depth equal to the source size.

## Memoization

```kotlin
val square = memoize<Long, Long> { Math.multiplyExact(it, it) }
square(12L) // 144L; later calls with the same key reuse this result

val fib = memoizeRecursive<Int, Long> { n ->
    if (n < 2) n.toLong() else this(n - 1) + this(n - 2)
}
fib(50) // 12586269025L
```

- `memoize(function: (K) -> V): (K) -> V` caches successful results, including null.
- `memoizeRecursive(function: ((K) -> V).(K) -> V): (K) -> V` gives the function
  a receiver that routes recursive calls through the same cache. Recursive
  dependencies must be acyclic; this is not a fixed-point solver.
- Use pure functions and **immutable keys with stable `equals`/`hashCode`**.
  Use a data class or `Pair` for multiple arguments. Mutable lists/maps are not
  safe keys if their contents change after insertion.
- Each wrapper owns its cache. Caches are unbounded and not thread-safe;
  exceptions are not cached, and cached result objects are shared, not copied.
  Memoization does not eliminate recursive call-stack depth.

## Fast-forward deterministic states

```kotlin
val next: (Int) -> Int = { if (it < 4) it + 1 else 2 }
// 0 -> 1 -> 2 -> 3 -> 4 -> 2 -> 3 -> 4 ...
stateAfter(initial = 0, steps = 1_000_000_000_000L, next = next) // 4
stateAfter(initial = 7, steps = Long.MAX_VALUE) { it }        // 7
```

`stateAfter(initial: S, steps: Long, next: (S) -> S): S` applies `next` exactly
`steps` times, using repeated-state detection to skip whole cycles. It handles
noncyclic prefixes, fixed points, nullable states, and `Long.MAX_VALUE` steps.
Zero steps returns the initial state without invoking `next`; negative steps
throw `IllegalArgumentException`.

States must be **immutable with stable equality/hash codes**, and `next` must be
deterministic and must not mutate previous states. The helper stores every
distinct visited state until it reaches the target or finds a cycle. This is
not a constant-memory cycle detector and cannot speed up a nonrepeating run.

## Bounded binary search

```kotlin
firstTrue(0L..1_000_000L) { it * it >= 200L } // 15L
lowerBound(0L..10L) { it >= 7L }             // 7L
firstTrue(0L..10L) { false }                 // null
firstTrue(Long.MIN_VALUE..Long.MAX_VALUE) { it >= 0L } // 0L
```

`firstTrue(range: LongRange, predicate: (Long) -> Boolean): Long?` searches an
**inclusive, bounded** range. `lowerBound` has the same signature and is an
alias. The predicate must be monotone: false values followed by true values.
No match returns null, including empty ranges (which never call the predicate).
The midpoint and endpoint updates do not overflow, even over the full signed
`Long` domain. Arithmetic inside the predicate remains the caller's
responsibility.

## MD5 for puzzles

```kotlin
"abc".md5() // "900150983cd24fb0d6963f7d28e17f72"
"a".md5()   // "0cc175b9c0f1b6a831c399e269772661"
```

`String.md5(): String` hashes UTF-8 bytes and returns lowercase, zero-padded
32-digit hexadecimal. MD5 is useful for AoC puzzles, **not for security**.

## Tests

The matching `NumbersTest`, `CollectionsTest`, and `AlgorithmsTest` use
`kotlin.test` with JUnit Jupiter 6. They cover exact-power overflow, both Long endpoints
in range operations, inconsistent/noncoprime/large CRT systems, lazy generation,
duplicate-position semantics, nullable counts/caches/states, recursive cache
reuse, cycle prefixes and huge steps, full-domain binary search, and UTF-8 MD5.
The separately owned `MathTest` covers gcd/lcm/modulo/merge edge cases.
