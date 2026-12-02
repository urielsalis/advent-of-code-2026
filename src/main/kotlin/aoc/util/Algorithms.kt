package aoc.util

import java.security.MessageDigest

/**
 * Memoizes a pure function, including null results. Keys must be immutable with stable equals/hashCode.
 * The cache is unbounded and not thread-safe. Exceptions are not cached; returned values are shared.
 */
fun <K, V> memoize(function: (K) -> V): (K) -> V {
    val cache = mutableMapOf<K, V>()
    return { key ->
        if (cache.containsKey(key)) {
            cache.getValue(key)
        } else {
            function(key).also { cache[key] = it }
        }
    }
}

/**
 * Memoizes a pure recursive function; invoke the receiver to recurse through the same cache.
 * Keys must be immutable with stable equals/hashCode. Dependencies must be acyclic.
 * The cache is unbounded and not thread-safe. Exceptions are not cached; returned values are shared.
 */
fun <K, V> memoizeRecursive(function: ((K) -> V).(K) -> V): (K) -> V {
    lateinit var recursive: (K) -> V
    recursive = memoize { key -> function(recursive, key) }
    return recursive
}

/**
 * Applies deterministic [next] exactly [steps] times, skipping repeated-state cycles.
 * States must be immutable, with stable equals/hashCode; next must not mutate past states.
 * Stores each distinct visited state (unbounded memory if no cycle is found).
 */
fun <S> stateAfter(initial: S, steps: Long, next: (S) -> S): S {
    require(steps >= 0) { "Step count must be nonnegative: $steps" }
    val seen = mutableMapOf<S, Long>()
    var state = initial
    var step = 0L
    while (step < steps) {
        val previous = seen.putIfAbsent(state, step)
        if (previous != null) {
            val period = step - previous
            var remaining = (steps - step) % period
            while (remaining > 0) {
                state = next(state)
                remaining--
            }
            return state
        }
        state = next(state)
        step++
    }
    return state
}

/**
 * Finds the first true value in an inclusive bounded range, or null if none exists.
 * [predicate] must be monotone (false then true). Empty ranges never evaluate it.
 */
fun firstTrue(range: LongRange, predicate: (Long) -> Boolean): Long? {
    if (range.isEmpty()) return null
    var low = range.first
    var high = range.last
    while (low < high) {
        // Signed floor average without overflowing either the sum or the difference.
        val middle = (low and high) + ((low xor high) shr 1)
        if (predicate(middle)) {
            high = middle
        } else {
            low = middle + 1
        }
    }
    return if (predicate(low)) low else null
}

/** Alias for [firstTrue], for lower-bound searches over a monotone predicate. */
fun lowerBound(range: LongRange, predicate: (Long) -> Boolean): Long? = firstTrue(range, predicate)

/** Lowercase, zero-padded 32-digit MD5 of UTF-8 text. For puzzle use, not security. */
fun String.md5(): String = MessageDigest.getInstance("MD5")
    .digest(toByteArray(Charsets.UTF_8))
    .joinToString("") { byte -> (byte.toInt() and 0xff).toString(16).padStart(2, '0') }
