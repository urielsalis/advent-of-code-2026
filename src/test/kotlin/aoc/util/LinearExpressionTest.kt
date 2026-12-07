package aoc.util

import kotlin.test.Test
import kotlin.test.assertEquals

class LinearExpressionTest {
    @Test
    fun `builds the equation it reads as`() {
        val equation = 2 * variable("a") - variable("b") + variable("c") eq 5
        assertEquals("2*a - b + c = 5", equation.toString())
    }

    @Test
    fun `cancelling terms are dropped`() {
        val equation = variable("a") + variable("b") - variable("a") eq 1
        assertEquals(setOf("b"), equation.variables)
    }
}
