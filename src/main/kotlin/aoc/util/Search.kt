package aoc.util

import java.util.PriorityQueue

/** Distances to reachable nodes, including start at zero. Int overflow throws ArithmeticException. */
fun <N : Any> bfsDistances(start: N, neighbors: (N) -> Iterable<N>): Map<N, Int> {
    val distances = mutableMapOf(start to 0)
    val queue = ArrayDeque<N>()
    queue.addLast(start)
    while (queue.isNotEmpty()) {
        val node = queue.removeFirst()
        for (next in neighbors(node)) {
            if (next !in distances) {
                distances[next] = Math.addExact(distances.getValue(node), 1)
                queue.addLast(next)
            }
        }
    }
    return distances
}

/** A shortest unweighted path including both endpoints, or null when the goal is unreachable. */
fun <N : Any> shortestPath(start: N, goal: N, neighbors: (N) -> Iterable<N>): List<N>? {
    val parents = mutableMapOf<N, N>()
    val visited = mutableSetOf(start)
    val queue = ArrayDeque<N>()
    queue.addLast(start)
    while (queue.isNotEmpty()) {
        val node = queue.removeFirst()
        if (node == goal) return reconstructPath(start, goal, parents)
        for (next in neighbors(node)) {
            if (visited.add(next)) {
                parents[next] = node
                queue.addLast(next)
            }
        }
    }
    return null
}

private fun <N : Any> reconstructPath(start: N, goal: N, parents: Map<N, N>): List<N> {
    val path = mutableListOf(goal)
    var current = goal
    while (current != start) {
        current = parents.getValue(current)
        path.add(current)
    }
    path.reverse()
    return path
}

/** Iterative traversal of all reachable nodes, including start; each is expanded once. */
fun <N : Any> floodFill(start: N, neighbors: (N) -> Iterable<N>): Set<N> {
    val visited = mutableSetOf(start)
    val pending = ArrayDeque<N>()
    pending.addLast(start)
    while (pending.isNotEmpty()) {
        for (next in neighbors(pending.removeLast())) {
            if (visited.add(next)) pending.addLast(next)
        }
    }
    return visited
}

/**
 * Reachable shortest distances for (destination, nonnegative weight) edges.
 * Rejects every reachable negative edge with IllegalArgumentException. Any examined path sum
 * exceeding Long.MAX_VALUE throws ArithmeticException, even if it would not improve a distance.
 */
fun <N : Any> dijkstraDistances(start: N, neighbors: (N) -> Iterable<Pair<N, Long>>): Map<N, Long> =
    dijkstra(start, neighbors).distances

/** A weighted path including both endpoints and its total edge weight. */
data class WeightedPath<N>(val nodes: List<N>, val distance: Long)

/**
 * A minimum-weight path, or null if unreachable; equal-cost alternatives may return any path.
 * Explores the entire reachable graph, with the same negative-edge and overflow checks as [dijkstraDistances].
 */
fun <N : Any> shortestWeightedPath(
    start: N,
    goal: N,
    neighbors: (N) -> Iterable<Pair<N, Long>>
): WeightedPath<N>? {
    val result = dijkstra(start, neighbors)
    val distance = result.distances[goal] ?: return null
    return WeightedPath(reconstructPath(start, goal, result.parents), distance)
}

private fun <N : Any> dijkstra(start: N, neighbors: (N) -> Iterable<Pair<N, Long>>): DijkstraResult<N> {
    val distances = mutableMapOf(start to 0L)
    val parents = mutableMapOf<N, N>()
    val pending = PriorityQueue<DistanceEntry<N>>(compareBy { it.distance })
    pending.add(DistanceEntry(start, 0L))
    while (pending.isNotEmpty()) {
        val (node, distance) = pending.remove()
        if (distance != distances[node]) continue
        for ((next, weight) in neighbors(node)) {
            require(weight >= 0L) { "Dijkstra requires nonnegative edge weights: $node -> $next has $weight" }
            val candidate = Math.addExact(distance, weight)
            val previous = distances[next]
            if (previous == null || candidate < previous) {
                distances[next] = candidate
                parents[next] = node
                pending.add(DistanceEntry(next, candidate))
            }
        }
    }
    return DijkstraResult(distances, parents)
}

/**
 * A minimum-cost path, or null if unreachable, for nonnegative Long edge weights.
 * The deterministic heuristic must be nonnegative, admissible (never overestimate remaining cost),
 * and zero at goal. Inconsistent heuristics are supported by reopening improved nodes.
 * Stops when goal is dequeued; only examined edges/estimates are validated. Invalid values throw
 * IllegalArgumentException; path-cost or priority (cost + heuristic) overflow throws ArithmeticException.
 * Assumes a finite reachable graph and stable node equality/hash codes; ties may return any optimum.
 */
fun <N : Any> aStar(
    start: N,
    goal: N,
    heuristic: (N) -> Long,
    neighbors: (N) -> Iterable<Pair<N, Long>>
): WeightedPath<N>? {
    require(heuristic(goal) == 0L) { "A* heuristic must be zero at the goal" }
    val distances = mutableMapOf(start to 0L)
    val parents = mutableMapOf<N, N>()
    val pending = PriorityQueue<AStarEntry<N>>(compareBy { it.estimatedTotal })
    pending.add(AStarEntry(start, 0L, estimatedTotal(start, 0L, heuristic)))
    while (pending.isNotEmpty()) {
        val (node, distance) = pending.remove()
        if (distance != distances[node]) continue
        if (node == goal) return WeightedPath(reconstructPath(start, goal, parents), distance)
        for ((next, weight) in neighbors(node)) {
            require(weight >= 0L) { "A* requires nonnegative edge weights: $node -> $next has $weight" }
            val candidate = Math.addExact(distance, weight)
            val previous = distances[next]
            if (previous == null || candidate < previous) {
                val priority = estimatedTotal(next, candidate, heuristic)
                distances[next] = candidate
                parents[next] = node
                pending.add(AStarEntry(next, candidate, priority))
            }
        }
    }
    return null
}

private fun <N : Any> estimatedTotal(node: N, distance: Long, heuristic: (N) -> Long): Long {
    val estimate = heuristic(node)
    require(estimate >= 0L) { "A* heuristic must be nonnegative: $node has $estimate" }
    return Math.addExact(distance, estimate)
}

private data class AStarEntry<N>(val node: N, val distance: Long, val estimatedTotal: Long)
private data class DijkstraResult<N>(val distances: Map<N, Long>, val parents: Map<N, N>)
private data class DistanceEntry<N>(val node: N, val distance: Long)
