package aoc.util

/** Sparse system of [LinearEquation]s solved with Gauss-Jordan elimination. */
class LinearSystem<V> {
    private val rows = mutableMapOf<Int, LinearEquation<V>>()
    private val index = mutableMapOf<V, MutableSet<Int>>()

    fun add(equation: LinearEquation<V>) = put(rows.size, equation)

    fun add(terms: Map<V, Int>, constant: Int) =
        add(LinearEquation.of(terms.mapValues { it.value.fraction }, constant.fraction))

    fun equationsContaining(variable: V): List<LinearEquation<V>> =
        index[variable].orEmpty().map { rows.getValue(it) }

    /** @throws IllegalStateException if the equations contradict each other. */
    fun solve(): LinearSolution<V> {
        val pivotRowOf = mutableMapOf<V, Int>()
        val pivotRows = mutableSetOf<Int>()
        while (true) {
            // Fewest terms first limits fill-in, keeping rows sparse.
            val id = rows.keys
                .filter { it !in pivotRows && rows.getValue(it).terms.isNotEmpty() }
                .minByOrNull { rows.getValue(it).terms.size }
                ?: break
            val row = rows.getValue(id)
            val v = row.variables.first()
            val pivot = row.scaledBy(Fraction.ONE / row.coefficientOf(v))
            put(id, pivot)
            // Snapshot: put() removes r from index[v] as v cancels out.
            for (r in index[v].orEmpty().toList()) {
                if (r == id) continue
                val other = rows.getValue(r)
                put(r, other + pivot.scaledBy(-other.coefficientOf(v)))
            }
            pivotRowOf[v] = id
            pivotRows += id
        }
        val values = pivotRowOf
            .mapValues { (_, id) -> rows.getValue(id) }
            .filterValues { it.terms.size == 1 }
            .mapValues { (_, row) -> row.constant }
        return LinearSolution(values)
    }

    /** The only place rows change, so the index always matches them. */
    private fun put(id: Int, equation: LinearEquation<V>) {
        check(!equation.isContradiction) { "Contradictory equations: $equation" }
        rows[id]?.variables?.forEach { index.getValue(it).remove(id) }
        equation.variables.forEach { index.getOrPut(it) { mutableSetOf() }.add(id) }
        rows[id] = equation
    }
}

class LinearSolution<V>(private val values: Map<V, Fraction>) {
    /** The value of [variable], or null if it is free, depends on a free variable, or never appeared. */
    fun valueOf(variable: V): Fraction? = values[variable]
}
