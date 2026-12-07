package aoc.util

import org.junit.jupiter.api.Timeout
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertTrue

class LinearSystemTest {
    private fun system(vararg equations: Pair<Map<String, Int>, Int>) =
        LinearSystem<String>().apply { equations.forEach { (terms, constant) -> add(terms, constant) } }

    @Test
    fun `the index finds every equation mentioning a variable`() {
        val system = system(
            mapOf("x" to 1, "y" to 1) to 3,
            mapOf("y" to 1, "z" to 1) to 5,
            mapOf("z" to 1) to 2,
        )
        assertEquals(2, system.equationsContaining("y").size)
        assertEquals(1, system.equationsContaining("x").size)
    }

    @Test
    fun `the index is empty for an unknown variable`() {
        assertTrue(system(mapOf("x" to 1) to 3).equationsContaining("q").isEmpty())
    }

    @Test
    fun `the Int builder ignores zero coefficients`() {
        val system = system(mapOf("x" to 1, "y" to 0) to 3)
        assertTrue(system.equationsContaining("y").isEmpty())
    }

    @Test
    fun `solves a single equation`() {
        assertEquals(3.fraction, system(mapOf("x" to 2) to 6).solve().valueOf("x"))
    }

    @Test
    fun `solves a system with a unique solution`() {
        // x + y = 10, x - y = 2
        val solution = system(mapOf("x" to 1, "y" to 1) to 10, mapOf("x" to 1, "y" to -1) to 2).solve()
        assertEquals(6.fraction, solution.valueOf("x"))
        assertEquals(4.fraction, solution.valueOf("y"))
    }

    @Test
    fun `solves to a non-integer value exactly`() {
        // 2m = a + b, a = 1, b = 2
        val solution = system(
            mapOf("m" to 2, "a" to -1, "b" to -1) to 0,
            mapOf("a" to 1) to 1,
            mapOf("b" to 1) to 2,
        ).solve()
        assertEquals(Fraction.of(3, 2), solution.valueOf("m"))
    }

    @Test
    fun `solves regardless of equation order`() {
        // c = b + 1 and b = a + 1 given before a = 0
        val solution = system(
            mapOf("c" to 1, "b" to -1) to 1,
            mapOf("b" to 1, "a" to -1) to 1,
            mapOf("a" to 1) to 0,
        ).solve()
        assertEquals(2.fraction, solution.valueOf("c"))
    }

    @Test
    fun `variables tied only to each other are undetermined`() {
        val solution = system(mapOf("g" to 1, "h" to -1) to 0).solve()
        assertNull(solution.valueOf("g"))
        assertNull(solution.valueOf("h"))
    }

    @Test
    fun `free variables do not block determined ones`() {
        val solution = system(mapOf("x" to 1) to 1, mapOf("g" to 1, "h" to -1) to 0).solve()
        assertEquals(1.fraction, solution.valueOf("x"))
        assertNull(solution.valueOf("g"))
    }

    @Test
    fun `a variable that never appeared has no value`() {
        assertNull(system(mapOf("x" to 1) to 1).solve().valueOf("q"))
    }

    @Test
    fun `redundant equations are accepted`() {
        // x + y = 3 stated twice (once doubled), then x = 1
        val solution = system(
            mapOf("x" to 1, "y" to 1) to 3,
            mapOf("x" to 2, "y" to 2) to 6,
            mapOf("x" to 1) to 1,
        ).solve()
        assertEquals(2.fraction, solution.valueOf("y"))
    }

    @Test
    fun `contradictory equations fail`() {
        val system = system(mapOf("x" to 1) to 1, mapOf("x" to 1) to 2)
        assertFailsWith<IllegalStateException> { system.solve() }
    }

    @Test
    fun `a contradiction hidden behind elimination fails`() {
        // x + y = 1, x - y = 1, but x = 0
        val system = system(
            mapOf("x" to 1, "y" to 1) to 1,
            mapOf("x" to 1, "y" to -1) to 1,
            mapOf("x" to 1) to 0,
        )
        assertFailsWith<IllegalStateException> { system.solve() }
    }

    @Test
    @Timeout(2)
    fun `long chains solve quickly thanks to sparsity`() {
        // x0 = 0, x(i) = x(i-1) + 1; a dense solver would need ~n^3 = 8e9 operations
        val n = 2000
        val system = LinearSystem<String>()
        system.add(mapOf("x0" to 1), 0)
        for (i in 1 until n) system.add(mapOf("x$i" to 1, "x${i - 1}" to -1), 1)
        assertEquals((n - 1).fraction, system.solve().valueOf("x${n - 1}"))
    }
}
