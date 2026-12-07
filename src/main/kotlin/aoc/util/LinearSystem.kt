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
        val solvedRowOf = mutableMapOf<V, Int>()
        val solvedRows = mutableSetOf<Int>()
        while (true) {
            val id = shortestUnsolvedRow(solvedRows) ?: break
            val variable = rows.getValue(id).variables.first()
            put(id, rows.getValue(id).solvedFor(variable))
            substituteEverywhereElse(variable, id)
            solvedRowOf[variable] = id
            solvedRows += id
        }
        return solutionFrom(solvedRowOf)
    }

    // Fewest terms first limits fill-in, keeping rows sparse.
    private fun shortestUnsolvedRow(solvedRows: Set<Int>): Int? =
        rows.filter { (id, row) -> id !in solvedRows && row.terms.isNotEmpty() }
            .minByOrNull { (_, row) -> row.terms.size }
            ?.key

    private fun substituteEverywhereElse(variable: V, solvedId: Int) {
        val solution = rows.getValue(solvedId)
        // Snapshot: put() removes ids from index[variable] as the variable cancels out.
        for (id in index[variable].orEmpty().toList()) {
            if (id != solvedId) put(id, rows.getValue(id).substituting(variable, solution))
        }
    }

    // A solved row holds its variable plus any free variables it still depends on.
    private fun solutionFrom(solvedRowOf: Map<V, Int>): LinearSolution<V> = LinearSolution(
        solvedRowOf
            .mapValues { (_, id) -> rows.getValue(id) }
            .filterValues { it.terms.size == 1 }
            .mapValues { (_, row) -> row.constant },
    )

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
