package dev.game.core.grid

import dev.game.core.PropConfig
import io.kotest.matchers.collections.shouldContainAll
import io.kotest.matchers.collections.shouldContainAllInAnyOrder
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.shouldBe
import io.kotest.property.Arb
import io.kotest.property.arbitrary.bind
import io.kotest.property.arbitrary.flatMap
import io.kotest.property.arbitrary.int
import io.kotest.property.arbitrary.list
import io.kotest.property.arbitrary.map
import io.kotest.property.checkAll
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Test

class GridPropTest {
    /** A grid of 1 to 8 rows and columns holding digits. */
    private val grids: Arb<Grid<Int>> =
        Arb.bind(Arb.int(1, 8), Arb.int(1, 8)) { rows, cols -> rows to cols }.flatMap { (rows, cols) ->
            Arb.list(Arb.int(0, 9), rows * cols..rows * cols).map { values ->
                Grid.of(rows, cols) { values[it.row * cols + it.col] }
            }
        }

    private fun cellOf(grid: Grid<*>): Arb<Cell> =
        Arb.bind(Arb.int(0, grid.rows - 1), Arb.int(0, grid.cols - 1), ::Cell)

    /** A grid and two cells inside it. */
    private val gridAndCells: Arb<Triple<Grid<Int>, Cell, Cell>> =
        grids.flatMap { grid -> Arb.bind(cellOf(grid), cellOf(grid)) { a, b -> Triple(grid, a, b) } }

    /** The cells at most one step away in each direction, inside the grid, without [cell]. */
    private fun around(
        grid: Grid<*>,
        cell: Cell,
    ): List<Cell> =
        (-1..1)
            .flatMap { dr -> (-1..1).map { dc -> Cell(cell.row + dr, cell.col + dc) } }
            .filter { it != cell && it.row in 0 until grid.rows && it.col in 0 until grid.cols }

    @Test
    fun `swap twice is identity`() {
        runBlocking {
            checkAll(PropConfig.config(), gridAndCells) { (grid, a, b) ->
                grid.swap(a, b).swap(a, b) shouldBe grid
                grid.swap(a, b).swap(b, a) shouldBe grid
            }
        }
    }

    @Test
    fun `neighbors stay inside the grid`() {
        runBlocking {
            checkAll(PropConfig.config(), gridAndCells) { (grid, cell, _) ->
                for (neighbors in listOf(grid.neighbors4(cell), grid.neighbors8(cell))) {
                    neighbors.all { it in grid } shouldBe true
                    neighbors shouldNotContain cell
                    neighbors.distinct() shouldBe neighbors
                    neighbors.sortedWith(compareBy(Cell::row, Cell::col)) shouldBe neighbors
                }
            }
        }
    }

    @Test
    fun `neighbors4 is a subset of neighbors8`() {
        runBlocking {
            checkAll(PropConfig.config(), gridAndCells) { (grid, cell, _) ->
                val four = grid.neighbors4(cell)
                val eight = grid.neighbors8(cell)

                eight shouldContainAll four
                four.toSet() shouldBe around(grid, cell).filter { it.row == cell.row || it.col == cell.col }.toSet()
                eight.toSet() shouldBe around(grid, cell).toSet()
            }
        }
    }

    @Test
    fun `neighborhood is symmetric`() {
        runBlocking {
            checkAll(PropConfig.config(), gridAndCells) { (grid, a, b) ->
                (b in grid.neighbors4(a)) shouldBe (a in grid.neighbors4(b))
                (b in grid.neighbors8(a)) shouldBe (a in grid.neighbors8(b))
            }
        }
    }

    @Test
    fun `set changes only the given cell`() {
        runBlocking {
            checkAll(PropConfig.config(), gridAndCells, Arb.int(10, 99)) { (grid, cell, _), value ->
                val changed = grid.set(cell, value)

                changed[cell] shouldBe value
                changed.cells shouldContainAllInAnyOrder grid.cells
                grid.cells.filter { it != cell }.all { changed[it] == grid[it] } shouldBe true
            }
        }
    }
}
