package dev.game.core.latin

import dev.game.core.PropConfig
import dev.game.core.Rng
import dev.game.core.grid.Cell
import dev.game.core.grid.Grid
import io.kotest.matchers.shouldBe
import io.kotest.property.Arb
import io.kotest.property.arbitrary.element
import io.kotest.property.arbitrary.int
import io.kotest.property.arbitrary.long
import io.kotest.property.checkAll
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Test

class LatinSquarePropTest {
    private val sizes = Arb.int(1, 9)
    private val shapes = Arb.element(BlockShape(2, 2), BlockShape(2, 3), BlockShape(3, 2), BlockShape(3, 3))

    private fun Grid<Int>.shouldBeLatin(size: Int) {
        val digits = (1..size).toList()
        listOf(rows, cols) shouldBe listOf(size, size)
        toRows().forEach { it.sorted() shouldBe digits }
        (0 until size).forEach { col -> toRows().map { it[col] }.sorted() shouldBe digits }
    }

    @Test
    fun `generated square is latin for any seed and size`() {
        runBlocking {
            checkAll(PropConfig.config(), Arb.long(), sizes) { seed, size ->
                LatinSquare.generate(size, Rng(seed)).shouldBeLatin(size)
            }
        }
    }

    @Test
    fun `generated square respects blocks for any seed and block shape`() {
        runBlocking {
            checkAll(PropConfig.config(), Arb.long(), shapes) { seed, shape ->
                val square = LatinSquare.generate(shape.size, Rng(seed), shape)

                square.shouldBeLatin(shape.size)
                square.cells
                    .groupBy { Cell(it.row / shape.rows, it.col / shape.cols) }
                    .values
                    .forEach { block -> block.map { square[it] }.sorted() shouldBe (1..shape.size).toList() }
            }
        }
    }

    @Test
    fun `same seed yields same square for any seed and size`() {
        runBlocking {
            checkAll(PropConfig.config(), Arb.long(), sizes, shapes) { seed, size, shape ->
                LatinSquare.generate(size, Rng(seed)) shouldBe LatinSquare.generate(size, Rng(seed))
                LatinSquare.generate(shape.size, Rng(seed), shape) shouldBe
                    LatinSquare.generate(shape.size, Rng(seed), shape)
            }
        }
    }
}
