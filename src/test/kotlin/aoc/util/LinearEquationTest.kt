package aoc.util

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class LinearEquationTest {
    private fun equation(vararg terms: Pair<String, Int>, constant: Int) =
        LinearEquation.of(terms.associate { (v, c) -> v to c.fraction }, constant.fraction)

    @Test
    fun `of drops zero coefficients`() {
        val eq = equation("x" to 2, "y" to 0, constant = 4)
        assertEquals(setOf("x"), eq.variables)
    }

    @Test
    fun `coefficientOf returns the stored coefficient`() {
        assertEquals(3.fraction, equation("x" to 3, constant = 0).coefficientOf("x"))
    }

    @Test
    fun `coefficientOf an absent variable is zero`() {
        assertEquals(Fraction.ZERO, equation("x" to 3, constant = 0).coefficientOf("y"))
    }

    @Test
    fun `scaledBy multiplies every term and the constant`() {
        val eq = equation("x" to 2, "y" to -4, constant = 6).scaledBy(Fraction.of(1, 2))
        assertEquals(1.fraction, eq.coefficientOf("x"))
        assertEquals((-2).fraction, eq.coefficientOf("y"))
        assertEquals(3.fraction, eq.constant)
    }

    @Test
    fun `plus merges shared and distinct variables`() {
        val sum = equation("x" to 1, "y" to 2, constant = 3) + equation("y" to 1, "z" to 5, constant = 1)
        assertEquals(1.fraction, sum.coefficientOf("x"))
        assertEquals(3.fraction, sum.coefficientOf("y"))
        assertEquals(5.fraction, sum.coefficientOf("z"))
        assertEquals(4.fraction, sum.constant)
    }

    @Test
    fun `plus drops variables that cancel out`() {
        val sum = equation("x" to 1, "y" to 2, constant = 3) + equation("x" to -1, constant = 1)
        assertEquals(setOf("y"), sum.variables)
    }

    @Test
    fun `solvedFor makes the variable's coefficient one`() {
        val solved = equation("x" to -2, "y" to 4, constant = 6).solvedFor("x")
        assertEquals("x - 2*y = -3", solved.toString())
    }

    @Test
    fun `substituting removes the variable`() {
        // (x + y = 10) with x - y = 2 substituted in leaves 2y = 8
        val result = equation("x" to 1, "y" to 1, constant = 10)
            .substituting("x", equation("x" to 1, "y" to -1, constant = 2))
        assertEquals("2*y = 8", result.toString())
    }

    @Test
    fun `no terms with a nonzero constant is a contradiction`() {
        assertTrue(equation(constant = 5).isContradiction)
    }

    @Test
    fun `no terms with a zero constant is redundant, not a contradiction`() {
        assertFalse(equation(constant = 0).isContradiction)
    }

    @Test
    fun `an equation with terms is never a contradiction`() {
        assertFalse(equation("x" to 1, constant = 5).isContradiction)
    }

    @Test
    fun `toString reads like the equation`() {
        val scaled = equation("x" to 2, "y" to -4, "z" to 1, constant = 6).scaledBy(Fraction.of(1, 2))
        assertEquals("x - 2*y + 1/2*z = 3", scaled.toString())
        assertEquals("-x = -1", equation("x" to -1, constant = -1).toString())
        assertEquals("0 = 5", equation(constant = 5).toString())
    }
}

