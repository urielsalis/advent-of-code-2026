package aoc.util

import kotlin.math.abs

/** Row increases southward; column increases eastward. Arithmetic rejects Int overflow. */
data class Point(val row: Int, val col: Int) {
    operator fun plus(other: Point): Point =
        Point(Math.addExact(row, other.row), Math.addExact(col, other.col))

    operator fun minus(other: Point): Point =
        Point(Math.subtractExact(row, other.row), Math.subtractExact(col, other.col))

    fun manhattanDistanceTo(other: Point): Long =
        abs(row.toLong() - other.row) + abs(col.toLong() - other.col)
}

/** Cartesian integer coordinates. Arithmetic rejects Int overflow; Manhattan distances use Long. */
data class Point3D(val x: Int, val y: Int, val z: Int) {
    operator fun plus(other: Point3D): Point3D = Point3D(
        Math.addExact(x, other.x), Math.addExact(y, other.y), Math.addExact(z, other.z)
    )

    operator fun minus(other: Point3D): Point3D = Point3D(
        Math.subtractExact(x, other.x), Math.subtractExact(y, other.y), Math.subtractExact(z, other.z)
    )

    fun manhattanDistanceTo(other: Point3D): Long =
        abs(x.toLong() - other.x) + abs(y.toLong() - other.y) + abs(z.toLong() - other.z)
}

enum class Direction(val delta: Point) {
    NORTH(Point(-1, 0)),
    EAST(Point(0, 1)),
    SOUTH(Point(1, 0)),
    WEST(Point(0, -1));

    fun left(): Direction = entries[(ordinal + entries.size - 1) % entries.size]
    fun right(): Direction = entries[(ordinal + 1) % entries.size]
    fun opposite(): Direction = entries[(ordinal + 2) % entries.size]
}
