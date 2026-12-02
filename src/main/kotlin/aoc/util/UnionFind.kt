package aoc.util

/**
 * Mutable disjoint sets with union by size and iterative path compression.
 * Insert elements explicitly; find/union/connected/componentSize reject unknown elements.
 * Elements must have stable equality and hash codes. Representatives are not stable across unions.
 */
class UnionFind<T : Any>(elements: Iterable<T> = emptyList()) {
    private val parents = mutableMapOf<T, T>()
    private val sizes = mutableMapOf<T, Int>()

    val size: Int get() = parents.size
    var componentCount: Int = 0
        private set

    init {
        elements.forEach { add(it) }
    }

    /** Adds a singleton set; returns false if the element was already present. */
    fun add(element: T): Boolean {
        if (element in parents) return false
        parents[element] = element
        sizes[element] = 1
        componentCount++
        return true
    }

    /** Returns a representative, compressing the traversed parent chain. */
    fun find(element: T): T {
        require(element in parents) { "Unknown union-find element: $element" }
        var root = element
        while (parents.getValue(root) != root) root = parents.getValue(root)
        var current = element
        while (current != root) {
            val next = parents.getValue(current)
            parents[current] = root
            current = next
        }
        return root
    }

    /** Joins two components; returns true only if they were previously separate. */
    fun union(first: T, second: T): Boolean {
        var firstRoot = find(first)
        var secondRoot = find(second)
        if (firstRoot == secondRoot) return false
        if (sizes.getValue(firstRoot) < sizes.getValue(secondRoot)) {
            val temporary = firstRoot
            firstRoot = secondRoot
            secondRoot = temporary
        }
        parents[secondRoot] = firstRoot
        sizes[firstRoot] = sizes.getValue(firstRoot) + sizes.getValue(secondRoot)
        sizes.remove(secondRoot)
        componentCount--
        return true
    }

    fun connected(first: T, second: T): Boolean = find(first) == find(second)

    fun componentSize(element: T): Int = sizes.getValue(find(element))
}
