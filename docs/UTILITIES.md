# AoC utilities

All helpers live in `aoc.util` and use Kotlin/JDK APIs. Examples assume:

```kotlin
import aoc.util.*
```

Use the library for the standard algorithm; keep puzzle-specific state, movement
rules, and scoring in the day's solution. The helpers do not read input files.

## Coordinates and directions

```kotlin
val point = Point(row = 2, col = 3)
point + Direction.NORTH.delta            // Point(1, 3)
point - Point(1, 1)                       // Point(1, 2)
point.manhattanDistanceTo(Point(0, 0))     // 5L
Direction.NORTH.left()                   // WEST
Direction.WEST.right()                   // NORTH
Direction.EAST.opposite()                // WEST

val cube = Point3D(x = 1, y = -2, z = 3)
cube + Point3D(0, 1, -1)                 // Point3D(1, -1, 2)
cube.manhattanDistanceTo(Point3D(0, 0, 0)) // 6L
```

`Point(row: Int, col: Int)` uses rows increasing southward and columns increasing
eastward. `Point3D(x: Int, y: Int, z: Int)` uses Cartesian component names; no
orientation is imposed. Both support componentwise `+`/`-` with checked `Int`
arithmetic and `manhattanDistanceTo(other): Long`. Arithmetic overflow throws
`ArithmeticException`; Manhattan distance handles the full `Int` coordinate range.

`Direction` has `NORTH`, `EAST`, `SOUTH`, `WEST`, each with a `delta: Point`.
`left()`, `right()`, and `opposite()` rotate without changing coordinates.

## Rectangular grids

```kotlin
val grid = parseCharGrid(listOf("...", ".#.", "..."))
grid.height                              // 3
grid.width                               // 3
grid[Point(1, 1)]                         // '#'
grid.getOrNull(Point(-1, 0))              // null
Point(2, 2) in grid                       // true
val walls = grid.positions().filter { grid[it] == '#' }.toList()
// [Point(1, 1)]
val digits = Grid(listOf(listOf(1, 2), listOf(3, 4)))
digits[Point(1, 0)]                       // 3
```

| API | Contract |
| --- | --- |
| `Grid<T>(rows: List<List<T>>)` | Copies the outer structure and each row; rejects ragged rows with `IllegalArgumentException`. Cell objects are not deep-copied. |
| `height`, `width` | Row and column counts. Empty input is 0 × 0; multiple empty rows are allowed. |
| `grid[point]` | Returns the cell; out-of-bounds access throws `IndexOutOfBoundsException`. |
| `getOrNull(point)` | Returns null outside the grid. Nullable cells also return null. |
| `point in grid` | Tests both coordinates. |
| `positions()` | Lazy `Sequence<Point>` in row-major order. |
| `positionOf(value)` | First position holding `value` in row-major order; throws `NoSuchElementException` if absent. |
| `neighbors4(point)` | In-bounds points in north/east/south/west order. |
| `neighbors8(point)` | In-bounds points including diagonals, in row-major order; excludes the point itself. |
| `parseCharGrid(lines)` | `Grid<Char>` preserving whitespace and empty rows, without trimming. |

Neighbor functions return **positions, not values**. They clip adjacent positions
to bounds even if their supplied center is outside the grid; they do not apply
puzzle-specific passability rules.

### Transformations

Each operation returns a new grid and leaves the source unchanged. These work
for any cell type, rectangular shapes, and zero-sized dimensions.

```kotlin
val letters = parseCharGrid(listOf("abc", "def"))
letters.transpose()              // rows: ad, be, cf
letters.rotateClockwise()        // rows: da, eb, fc
letters.rotateCounterClockwise() // rows: cf, be, ad
letters.flipHorizontal()         // rows: cba, fed (mirror left/right)
letters.flipVertical()           // rows: def, abc (mirror top/bottom)
letters.orientations()           // all 8 rotations/reflections, starting with the original
```

Transpose and quarter turns swap `height`/`width`. A 2 × 0 grid becomes a 0 × 2
grid, not 0 × 0; inverse transformations preserve its dimensions.

## Reachability and unweighted paths

Graph algorithms accept a neighbor callback rather than requiring a graph class.
Use immutable nodes with stable equality/hash codes and finite reachable graphs.
Edges may be directed. Duplicate edges and cycles are safe.

```kotlin
val start = Point(0, 0)
val goal = Point(2, 2)
val walkable: (Point) -> List<Point> = { point ->
    grid.neighbors4(point).filter { grid[it] != '#' }
}
val reachable: Set<Point> = floodFill(start, walkable)
val distances: Map<Point, Int> = bfsDistances(start, walkable)
val path: List<Point>? = shortestPath(start, goal, walkable)
distances[goal] // 4
path?.size      // 5 (includes start and goal)
```

- `floodFill(start, neighbors): Set<N>` iteratively visits all reachable nodes,
  including start, expanding each once. Filter neighbors to enforce fill rules;
  start is always included, so validate it before calling if needed.
- `bfsDistances(start, neighbors): Map<N, Int>` returns shortest edge counts,
  including start at zero. Unreachable nodes are absent; distance overflow throws
  `ArithmeticException`.
- `shortestPath(start, goal, neighbors): List<N>?` returns an endpoint-inclusive
  shortest path, or null if unreachable. Identical endpoints produce `[start]`.
  On ties it uses neighbor iteration order.

These traversals do not recurse; deep graphs do not consume the call stack.

## Weighted paths and Dijkstra

Edges are `(destination, weight)` pairs with **nonnegative `Long` weights**.
Zero-weight edges and cycles are supported. Distances use checked exact integer
arithmetic, never floating point. `Long.MAX_VALUE` is a valid distance, not a
sentinel for unreachable nodes.

```kotlin
val weighted: (Point) -> List<Pair<Point, Long>> = { point ->
    walkable(point).map { it to 1L }
}
val costs: Map<Point, Long> = dijkstraDistances(start, weighted)
val route: WeightedPath<Point>? = shortestWeightedPath(start, goal, weighted)
costs[goal]     // 4L
route?.distance // 4L
route?.nodes    // includes both endpoints
```

- `dijkstraDistances(start, neighbors): Map<N, Long>` returns distances for all
  reachable nodes, including start at zero.
- `shortestWeightedPath(start, goal, neighbors): WeightedPath<N>?` returns a
  minimum-cost path or null. `WeightedPath` exposes `nodes: List<N>` and
  `distance: Long`. Equal-cost alternatives may return any optimum.
- Both explore the **entire reachable graph**, even when the goal equals start.
  Every reachable negative edge throws `IllegalArgumentException`. Every examined
  path sum exceeding `Long.MAX_VALUE` throws `ArithmeticException`, even if that
  path would not improve the recorded distance.

### A*

```kotlin
val informed: WeightedPath<Point>? = aStar(
    start = start,
    goal = goal,
    heuristic = { it.manhattanDistanceTo(goal) },
    neighbors = weighted,
)
informed?.distance // 4L
```

`aStar(start, goal, heuristic, neighbors): WeightedPath<N>?` returns a minimum-cost
path, or null if unreachable. The heuristic returns `Long` and must be:

- **Admissible:** never overestimate the true remaining cost to the goal.
- Nonnegative, deterministic, and zero at the goal.

Manhattan distance is admissible for orthogonal grid movement when every step
costs at least one. It is not generally admissible with diagonal moves, teleports,
or zero-cost steps. Use `{ 0L }` when no valid lower bound is available.

A* reopens nodes on improvements, so an admissible heuristic need not be
consistent. The function validates zero at the goal up front, rejects encountered
negative estimates/weights with `IllegalArgumentException`, and checks both path
cost and priority (`cost + heuristic`) for overflow with `ArithmeticException`.
Admissibility itself cannot be checked by the helper; overestimates can produce
nonoptimal paths.

Unlike `shortestWeightedPath`, A* stops when the goal is dequeued and does not
validate unexplored branches. Equal-cost alternatives may return any optimum.
It still requires a finite reachable graph and stable node identities.

## Topological ordering

```kotlin
val edges = mapOf("parse" to listOf("solve"), "solve" to listOf("print"))
val order = topologicalSort(listOf("parse", "isolated")) { edges[it].orEmpty() }
// Includes parse, solve, print, isolated; parse precedes solve, solve precedes print.
```

`topologicalSort(nodes: Iterable<N>, neighbors: (N) -> Iterable<N>): List<N>`
includes supplied seeds and every node reachable through outgoing edges, even
when a target was not listed as a seed. Each source precedes its targets.
Duplicate seeds/edges are ignored; isolated seeds remain in the result. Empty
input returns an empty list. Any directed cycle, including a self-loop, throws
`IllegalArgumentException`. Independent nodes have no promised relative order.
Traversal and ordering are iterative.

## Disjoint sets / union-find

```kotlin
val groups = UnionFind(listOf("a", "b", "c"))
groups.union("a", "b")       // true: joined separate components
groups.union("b", "a")       // false: already connected
groups.connected("a", "b")   // true
groups.componentSize("a")    // 2
groups.componentCount        // 2
groups.size                  // 3
groups.add("d")              // true: inserted a new singleton
groups.find("a") == groups.find("b") // true
```

`UnionFind<T : Any>(elements: Iterable<T> = emptyList())` supports explicit
`add(element)`, returning false for duplicates. `find`, `union`, `connected`, and
`componentSize` reject unknown elements with `IllegalArgumentException`; they do
not insert implicitly. Representatives can change after unions. Iterative path
compression and union by size keep operations near constant amortized time.
This is mutable state, not a persistent or thread-safe structure.

## Fractions and linear systems

```kotlin
Fraction.of(2, -4)                   // -1/2
1.fraction / 3.fraction + Fraction.ONE // 4/3

val system = LinearSystem<String>()
system.add(mapOf("x" to 1, "y" to 1), 10)   // x + y = 10
system.add(mapOf("x" to 1, "y" to -1), 2)   // x - y = 2
system.add(mapOf("g" to 1, "h" to -1), 0)   // g = h, nothing pins them down
val solution = system.solve()
solution.valueOf("x")   // 6
solution.valueOf("g")   // null: depends on a free variable
solution.valueOf("q")   // null: never appeared
```

`Fraction` is an exact rational over `Long`, always in lowest terms with a positive
denominator, so `equals`/`hashCode` compare values. `+ - * /`, unary minus, and
`compareTo` throw `ArithmeticException` on overflow instead of wrapping, and on a
zero denominator or division by zero. `Int.fraction` and `Long.fraction` build
whole numbers.

`LinearEquation<V>` is a sparse row: `terms: Map<V, Fraction>` summing to
`constant`. `of` drops zero coefficients; `coefficientOf` returns zero for absent
variables; `scaledBy`, `plus`, `solvedFor(v)` (rescale so v has coefficient 1), and
`substituting(v, solution)` (remove v using an equation solved for it) return new
equations. `isContradiction` is true
for `0 = c` with `c != 0`.

`LinearExpression<V>` builds equations that read like the maths:
`2 * variable("a") - variable("b") eq 0`. `eq` binds looser than `+ - *`.

`LinearSystem<V>` collects equations with `add(equation)` or
`add(Map<V, Int>, Int)` and solves them with sparse Gauss-Jordan elimination: a
variable-to-rows index keeps each elimination to the rows that mention the pivot,
and the shortest row is pivoted first to limit fill-in. `solve()` throws
`IllegalStateException` for contradictory equations; redundant ones are accepted.
`LinearSolution.valueOf` returns a value only for variables the equations fully
determine. `solve()` mutates the system into reduced form, so solve each system
once. Thousands of sparse equations solve in well under a second; dense systems
with large coefficients can overflow `Long`.

## Math, intervals, combinatorics, and other algorithms

See the [numbers and algorithms cookbook](NUMBERS_AND_ALGORITHMS.md) for detailed
contracts and examples. These APIs share the same `aoc.util` package:

| Area | APIs |
| --- | --- |
| Exact arithmetic | `gcd`, `lcm`, `positiveMod`, `Long.pow` |
| Inclusive intervals | `mergeRanges`, `LongRange.intersection`, `LongRange.subtract` |
| Generalized CRT | `Congruence`, `chineseRemainder` using `BigInteger` |
| Lazy combinatorics | `List.permutations`, `List.combinations`, `List.unorderedPairs`, `List.cartesianProduct` |
| Counting | `Iterable.frequencies(): Map<T, Long>` |
| Memoization | `memoize`, `memoizeRecursive` |
| Cycle skipping | `stateAfter` |
| Monotone bounded search | `firstTrue`, `lowerBound` |
| Puzzle hashing | `String.md5` (not for security) |

```kotlin
gcd(-54L, 24L)                       // 6L
positiveMod(-1L, 3L)                 // 2L
mergeRanges(listOf(3L..5L, 1L..2L))  // [1L..5L]
listOf(1, 2, 3).combinations(2).toList() // [[1, 2], [1, 3], [2, 3]]
listOf("a", "b", "a").frequencies() // {a=2L, b=1L}
stateAfter(0, 1_000_000_000_000L) { (it + 1) % 3 } // 1
firstTrue(0L..100L) { it * it >= 200L } // 15L
```

GCD/LCM normalize signs, handle zero explicitly, and throw on unrepresentable
nonnegative results. Range merging ignores empty ranges and handles both `Long`
endpoints safely. Combinatorial sequences retain duplicate-position choices;
permutations still have factorial output size. Memoization and cycle skipping
keep unbounded caches: immutable keys/states and pure callbacks are essential.

## Tests

Tests are under `src/test/kotlin/aoc/util`, using `kotlin.test` with the project's
JUnit integration. `GridTest`, `GeometryTest`, `SearchTest`, `GraphAlgorithmsTest`,
`UnionFindTest`, and `AStarTest` cover geometry/search, including numeric limits,
empty dimensions, deep graphs, disconnected nodes, cycles, and reopening with
inconsistent admissible heuristics. `FractionTest`, `LinearEquationTest`, and
`LinearSystemTest` cover exact arithmetic, overflow, free variables,
contradictions, and a 2000-equation sparsity check. The cookbook lists the
math/collection tests.

Run the utility suite after any in-progress Gradle setup finishes:

```sh
./gradlew test --tests 'aoc.util.*' --console=plain
```
