package aoc.util

/**
 * Orders seeds and all nodes reachable through outgoing edges, placing each source before its targets.
 * Includes isolated seeds, ignores duplicate edges, and throws IllegalArgumentException on cycles.
 * Traversal is iterative; the finite graph's nodes must have stable equality and hash codes.
 */
fun <N : Any> topologicalSort(nodes: Iterable<N>, neighbors: (N) -> Iterable<N>): List<N> {
    val graph = reachableGraph(nodes, neighbors)
    val indegrees = graph.keys.associateWith { 0 }.toMutableMap()
    for (targets in graph.values) {
        for (target in targets) indegrees[target] = Math.addExact(indegrees.getValue(target), 1)
    }
    val ready = ArrayDeque(indegrees.filterValues { it == 0 }.keys)
    val order = mutableListOf<N>()
    while (ready.isNotEmpty()) {
        val node = ready.removeFirst()
        order.add(node)
        for (target in graph.getValue(node)) {
            val remaining = indegrees.getValue(target) - 1
            indegrees[target] = remaining
            if (remaining == 0) ready.addLast(target)
        }
    }
    require(order.size == graph.size) { "Graph contains a directed cycle" }
    return order
}

private fun <N : Any> reachableGraph(nodes: Iterable<N>, neighbors: (N) -> Iterable<N>): Map<N, List<N>> {
    val discovered = nodes.toMutableSet()
    val pending = ArrayDeque(discovered)
    val graph = mutableMapOf<N, List<N>>()
    while (pending.isNotEmpty()) {
        val node = pending.removeFirst()
        val targets = neighbors(node).distinct()
        graph[node] = targets
        for (target in targets) {
            if (discovered.add(target)) pending.addLast(target)
        }
    }
    return graph
}
