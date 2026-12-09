package dev.game.core.grid

/** The orthogonal neighbors of [cell] inside the grid, in row-major order (ADR-T05-1). */
fun Grid<*>.neighbors4(cell: Cell): List<Cell> = around(cell).filter { it.row == cell.row || it.col == cell.col }

/** The orthogonal and diagonal neighbors of [cell] inside the grid, in row-major order (ADR-T05-1). */
fun Grid<*>.neighbors8(cell: Cell): List<Cell> = around(cell)

/** The cells one step away from [cell] in any direction, inside the grid, in row-major order. */
private fun Grid<*>.around(cell: Cell): List<Cell> {
    requireInside(cell)
    return (cell.row - 1..cell.row + 1)
        .flatMap { row -> (cell.col - 1..cell.col + 1).map { col -> Cell(row, col) } }
        .filter { it != cell && it in this }
}
