package days

import aoc.Puzzle
import aoc.PuzzleInput
import com.microsoft.z3.BoolExpr
import com.microsoft.z3.Context
import com.microsoft.z3.RatNum
import com.microsoft.z3.Status

class Day07 : Puzzle {
    private val at = Regex("""(\w+) is at (\S+)""")
    private val relative = Regex("""(\w+) is (\S+) from (\w+)""")
    private val between = Regex("""(\w+) is between (\w+) and (\w+)""")

    private val axes = listOf("row", "col")

    private fun Context.variable(name: String, axis: String) = mkRealConst("$name.$axis")

    /** One equation per axis, using that axis's part of "row,col". */
    private fun Context.perAxis(
        coordinates: String,
        equation: (axis: String, value: RatNum) -> BoolExpr,
    ): List<BoolExpr> {
        return axes.zip(coordinates.split(',')) { axis, value -> equation(axis, mkReal(value.toInt())) }
    }

    private fun perAxis(equation: (axis: String) -> BoolExpr) = axes.map(equation)

    private fun Context.toConstraints(line: String): List<BoolExpr> {
        val atMatch = at.matchEntire(line)
        val relativeMatch = relative.matchEntire(line)
        val betweenMatch = between.matchEntire(line)
        return when {
            atMatch != null -> {
                val (name, position) = atMatch.destructured
                // (name) = (row, col)
                perAxis(position) { axis, value -> mkEq(variable(name, axis), value) }
            }

            relativeMatch != null -> {
                val (name, delta, other) = relativeMatch.destructured
                // (name) = (other) + (rowDelta, colDelta)
                perAxis(delta) { axis, offset -> mkEq(variable(name, axis), mkAdd(variable(other, axis), offset)) }
            }

            betweenMatch != null -> {
                val (name, first, second) = betweenMatch.destructured
                // 2 * (name) = (first) + (second)
                perAxis { axis ->
                    mkEq(
                        mkMul(mkReal(2), variable(name, axis)),
                        mkAdd(variable(first, axis), variable(second, axis))
                    )
                }
            }

            else -> error("Unrecognised fact: $line")
        }
    }

    private fun locate(input: List<String>, id: String): String = Context().use { ctx ->
        val solver = ctx.mkSolver()
        input.flatMap { ctx.toConstraints(it) }.forEach { solver.add(it) }
        check(solver.check() == Status.SATISFIABLE) { "Facts are contradictory" }
        axes.joinToString(",") { axis -> "${solver.model.eval(ctx.variable(id, axis), false)}" }
    }

    override fun part1(input: PuzzleInput) = locate(input.lines, "SHOVEL")

    override fun part2(input: PuzzleInput) = locate(input.lines, "X")
}
