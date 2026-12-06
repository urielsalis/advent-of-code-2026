package aoc.util

/** Rectangular snapshot of the input rows. Cell objects themselves are not deep-copied. */
class Grid<T> private constructor(rows: List<List<T>>, val width: Int) {
    constructor(rows: List<List<T>>) : this(rows, rows.firstOrNull()?.size ?: 0)

    private val cells = rows.map { it.toList() }
    val height: Int = cells.size

    init {
        require(cells.all { it.size == width }) { "Grid rows must have equal widths" }
    }

    operator fun get(point: Point): T = cells[point.row][point.col]

    fun getOrNull(point: Point): T? = if (point in this) get(point) else null

    operator fun contains(point: Point): Boolean = point.row in 0 until height && point.col in 0 until width

    fun positions(): Sequence<Point> = sequence {
        for (row in 0 until height) {
            for (col in 0 until width) yield(Point(row, col))
        }
    }

    /** First position holding [value] in row-major order; throws [NoSuchElementException] if absent. */
    fun positionOf(value: T): Point = positions().first { get(it) == value }

    /** In-bounds adjacent points in NORTH, EAST, SOUTH, WEST order. */
    fun neighbors4(point: Point): List<Point> = neighbors(point, Direction.entries.map { it.delta })

    /** In-bounds adjacent points, including diagonals, in row-major order. */
    fun neighbors8(point: Point): List<Point> = neighbors(point, diagonalDeltas)

    /** Swaps rows and columns, preserving dimensions even for zero-width or zero-height grids. */
    fun transpose(): Grid<T> = Grid(List(width) { col -> List(height) { row -> cells[row][col] } }, height)

    /** Returns a new grid rotated 90 degrees clockwise. */
    fun rotateClockwise(): Grid<T> =
        Grid(List(width) { row -> List(height) { col -> cells[height - 1 - col][row] } }, height)

    /** Returns a new grid rotated 90 degrees counterclockwise. */
    fun rotateCounterClockwise(): Grid<T> =
        Grid(List(width) { row -> List(height) { col -> cells[col][width - 1 - row] } }, height)

    /** Mirrors left to right, reversing the columns of each row. */
    fun flipHorizontal(): Grid<T> = Grid(cells.map { it.reversed() }, width)

    /** Mirrors top to bottom, reversing the order of rows. */
    fun flipVertical(): Grid<T> = Grid(cells.reversed(), width)

    /** All 8 rotations and reflections: each quarter turn, unflipped and flipped. */
    fun orientations(): List<Grid<T>> = generateSequence(this) { it.rotateClockwise() }
        .take(4)
        .flatMap { listOf(it, it.flipHorizontal()) }
        .toList()

    private fun neighbors(point: Point, deltas: List<Point>): List<Point> = deltas.mapNotNull { delta ->
        val row = point.row.toLong() + delta.row
        val col = point.col.toLong() + delta.col
        if (row in 0L until height.toLong() && col in 0L until width.toLong()) {
            Point(row.toInt(), col.toInt())
        } else {
            null
        }
    }

    private companion object {
        val diagonalDeltas = (-1..1).flatMap { row ->
            (-1..1).mapNotNull { col -> if (row == 0 && col == 0) null else Point(row, col) }
        }
    }
}

/** Preserves whitespace and empty rows; rejects ragged input. */
fun parseCharGrid(lines: List<String>): Grid<Char> = Grid(lines.map { it.toList() })
