package dev.game.core.grid

import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.string.shouldContain
import org.junit.jupiter.api.Test

class GridTest {
    /** 3 × 4 grid holding `10 * row + col`. */
    private val grid = Grid.of(rows = 3, cols = 4) { 10 * it.row + it.col }

    @Test
    fun `grid built from a function holds each cell's value`() {
        grid.rows shouldBe 3
        grid.cols shouldBe 4
        grid[Cell(0, 0)] shouldBe 0
        grid[Cell(1, 3)] shouldBe 13
        grid[Cell(2, 2)] shouldBe 22
        grid.cells shouldBe (0 until 3).flatMap { row -> (0 until 4).map { col -> Cell(row, col) } }
    }

    @Test
    fun `grid from rows keeps row major order`() {
        val rows = listOf(listOf("a", "b", "c"), listOf("d", "e", "f"))

        val built = Grid.fromRows(rows)

        built.rows shouldBe 2
        built.cols shouldBe 3
        built[Cell(1, 0)] shouldBe "d"
        built.toRows() shouldBe rows
        built.cells.map { built[it] } shouldBe listOf("a", "b", "c", "d", "e", "f")
    }

    @Test
    fun `grid rejects empty or ragged shapes`() {
        shouldThrow<IllegalArgumentException> { Grid.of(rows = 0, cols = 3) { 0 } }
        shouldThrow<IllegalArgumentException> { Grid.of(rows = 3, cols = 0) { 0 } }
        shouldThrow<IllegalArgumentException> { Grid.fromRows(emptyList<List<Int>>()) }
        shouldThrow<IllegalArgumentException> { Grid.fromRows(listOf(emptyList<Int>())) }
        shouldThrow<IllegalArgumentException> { Grid.fromRows(listOf(listOf(1, 2), listOf(3))) }
    }

    @Test
    fun `set returns a new grid and leaves the original unchanged`() {
        val changed = grid.set(Cell(1, 2), 99)

        changed[Cell(1, 2)] shouldBe 99
        grid[Cell(1, 2)] shouldBe 12
        changed.cells.filter { it != Cell(1, 2) }.forEach { changed[it] shouldBe grid[it] }
    }

    @Test
    fun `swap exchanges two cells`() {
        val swapped = grid.swap(Cell(0, 1), Cell(2, 3))

        swapped[Cell(0, 1)] shouldBe 23
        swapped[Cell(2, 3)] shouldBe 1
        grid[Cell(0, 1)] shouldBe 1
        grid.swap(Cell(1, 1), Cell(1, 1)) shouldBe grid
    }

    @Test
    fun `map transforms every cell keeping the shape`() {
        val mapped = grid.map { cell, value -> "${cell.row}:$value" }

        mapped.rows shouldBe 3
        mapped.cols shouldBe 4
        mapped[Cell(2, 1)] shouldBe "2:21"
        mapped.toRows().first() shouldBe listOf("0:0", "0:1", "0:2", "0:3")
    }

    @Test
    fun `neighbors4 of corner edge and center`() {
        grid.neighbors4(Cell(0, 0)) shouldBe listOf(Cell(0, 1), Cell(1, 0))
        grid.neighbors4(Cell(0, 2)) shouldBe listOf(Cell(0, 1), Cell(0, 3), Cell(1, 2))
        grid.neighbors4(Cell(1, 1)) shouldBe listOf(Cell(0, 1), Cell(1, 0), Cell(1, 2), Cell(2, 1))
        grid.neighbors4(Cell(2, 3)) shouldBe listOf(Cell(1, 3), Cell(2, 2))
    }

    @Test
    fun `neighbors8 of corner edge and center`() {
        grid.neighbors8(Cell(0, 0)) shouldBe listOf(Cell(0, 1), Cell(1, 0), Cell(1, 1))
        grid.neighbors8(Cell(2, 1)) shouldBe
            listOf(Cell(1, 0), Cell(1, 1), Cell(1, 2), Cell(2, 0), Cell(2, 2))
        grid.neighbors8(Cell(1, 2)) shouldBe
            listOf(
                Cell(0, 1),
                Cell(0, 2),
                Cell(0, 3),
                Cell(1, 1),
                Cell(1, 3),
                Cell(2, 1),
                Cell(2, 2),
                Cell(2, 3),
            )
    }

    @Test
    fun `neighbors of a single cell grid are empty`() {
        val single = Grid.of(rows = 1, cols = 1) { "x" }

        single.neighbors4(Cell(0, 0)).shouldBeEmpty()
        single.neighbors8(Cell(0, 0)).shouldBeEmpty()
    }

    @Test
    fun `contains tells whether a cell is inside`() {
        (Cell(0, 0) in grid) shouldBe true
        (Cell(2, 3) in grid) shouldBe true
        (Cell(3, 0) in grid) shouldBe false
        (Cell(0, 4) in grid) shouldBe false
        (Cell(-1, 0) in grid) shouldBe false
        (Cell(0, -1) in grid) shouldBe false
    }

    @Test
    fun `cell outside the grid fails with a clear error`() {
        val outside = Cell(3, 1)
        val failures =
            listOf(
                shouldThrow<IllegalArgumentException> { grid[outside] },
                shouldThrow<IllegalArgumentException> { grid.set(outside, 0) },
                shouldThrow<IllegalArgumentException> { grid.swap(Cell(0, 0), outside) },
                shouldThrow<IllegalArgumentException> { grid.swap(outside, Cell(0, 0)) },
                shouldThrow<IllegalArgumentException> { grid.neighbors4(outside) },
                shouldThrow<IllegalArgumentException> { grid.neighbors8(outside) },
            )

        failures.forEach { failure ->
            val message = failure.message.orEmpty()
            message shouldContain "(3, 1)"
            message shouldContain "3 × 4"
        }
    }

    @Test
    fun `grids with the same shape and cells are equal`() {
        val same = Grid.fromRows(listOf(listOf(0, 1, 2, 3), listOf(10, 11, 12, 13), listOf(20, 21, 22, 23)))
        val transposed = Grid.of(rows = 4, cols = 3) { 10 * it.col + it.row }
        val flat = Grid.of(rows = 1, cols = 12) { it.col }
        val other = Grid.of(rows = 1, cols = 12) { it.col + 1 }

        same shouldBe grid
        same.hashCode() shouldBe grid.hashCode()
        transposed shouldNotBe grid
        flat shouldNotBe other
        Grid.of(rows = 1, cols = 4) { it.col } shouldNotBe Grid.of(rows = 2, cols = 2) { 2 * it.row + it.col }
        grid.equals("not a grid") shouldBe false
    }

    @Test
    fun `grid text shows its rows`() {
        val small = Grid.fromRows(listOf(listOf(1, 2), listOf(3, 4)))

        small.toString() shouldBe "Grid(2 × 2, [[1, 2], [3, 4]])"
    }
}
