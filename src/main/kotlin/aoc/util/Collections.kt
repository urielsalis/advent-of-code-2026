package aoc.util

/**
 * Lazy permutations in index order. Equal elements at different indices remain distinct choices.
 * The empty list has one permutation. Do not mutate the source during iteration.
 */
fun <T> List<T>.permutations(): Sequence<List<T>> = sequence {
    val used = BooleanArray(size)
    val chosen = ArrayList<T>(size)
    suspend fun SequenceScope<List<T>>.visit() {
        if (chosen.size == size) {
            yield(chosen.toList())
        } else {
            for (index in indices) {
                if (!used[index]) {
                    used[index] = true
                    chosen.add(this@permutations[index])
                    visit()
                    chosen.removeAt(chosen.lastIndex)
                    used[index] = false
                }
            }
        }
    }
    visit()
}

/**
 * Lazy selections of [k] elements in increasing index order, preserving duplicate values.
 * k=0 yields one empty list; k>size yields nothing; negative k is invalid.
 * Do not mutate the source during iteration.
 */
fun <T> List<T>.combinations(k: Int): Sequence<List<T>> {
    require(k >= 0) { "Combination size must be nonnegative: $k" }
    return sequence {
        if (k <= size) {
            val selected = IntArray(k) { it }
            while (true) {
                yield(selected.map { this@combinations[it] })
                var index = k - 1
                while (index >= 0 && selected[index] == size - k + index) index--
                if (index < 0) break
                selected[index]++
                for (next in index + 1 until k) selected[next] = selected[next - 1] + 1
            }
        }
    }
}

/** Lazy pairs of distinct positions (i<j), in index order. Do not mutate the source while iterating. */
fun <T> List<T>.unorderedPairs(): Sequence<Pair<T, T>> = sequence {
    for (i in indices) {
        for (j in i + 1 until size) yield(this@unorderedPairs[i] to this@unorderedPairs[j])
    }
}

/** Lazy product, with this list as the outer loop. Do not mutate either source during iteration. */
fun <T, U> List<T>.cartesianProduct(other: List<U>): Sequence<Pair<T, U>> = sequence {
    for (left in this@cartesianProduct) {
        for (right in other) yield(left to right)
    }
}

/** Counts occurrences (including null), preserving first-appearance order, with checked Long counts. */
fun <T> Iterable<T>.frequencies(): Map<T, Long> {
    val counts = linkedMapOf<T, Long>()
    for (element in this) counts[element] = Math.addExact(counts[element] ?: 0L, 1L)
    return counts
}

/** Product of whole numbers as a Long; the empty product is 1. Throws on overflow. */
fun <T : Number> Iterable<T>.product(): Long = fold(1L) { acc, n -> Math.multiplyExact(acc, n.toLong()) }
