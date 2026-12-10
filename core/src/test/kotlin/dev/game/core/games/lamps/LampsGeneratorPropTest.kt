package dev.game.core.games.lamps

import dev.game.core.PropConfig
import dev.game.core.game.Outcome
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.shouldBe
import io.kotest.property.Arb
import io.kotest.property.arbitrary.element
import io.kotest.property.arbitrary.int
import io.kotest.property.arbitrary.long
import io.kotest.property.checkAll
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Test

class LampsGeneratorPropTest {
    private val game = LampsGame()
    private val levels = Arb.int(1, 5)
    private val sides = Arb.element(7, 10, 14)

    private fun generate(
        level: Int,
        seed: Long,
        side: Int,
    ) = game.generate(level, seed, mapOf(LampsGame.SIDE to side))

    @Test
    fun `answer lights every cell without conflict for any seed level and side`() {
        runBlocking {
            checkAll(PropConfig.config(), Arb.long(), levels, sides) { seed, level, side ->
                val params = generate(level, seed, side)
                val start = params.initialState.board
                val solved =
                    start.map { cell, square ->
                        if (cell in params.answer) LampsSquare.White(LampsMark.LAMP) else square
                    }
                val white = start.cells.filter { start[it] is LampsSquare.White }

                params.level shouldBe level
                params.seed shouldBe seed
                start.rows shouldBe side
                start.cols shouldBe side
                params.answer.all { start[it] is LampsSquare.White } shouldBe true
                white.all { start[it] == LampsSquare.White(LampsMark.EMPTY) } shouldBe true
                LampsRules.lit(solved) shouldBe white.toSet()
                LampsRules.conflicts(solved).shouldBeEmpty()
                start.cells.forEach { cell ->
                    val number = (start[cell] as? LampsSquare.Wall)?.number
                    if (number != null) LampsRules.adjacentLamps(solved, cell) shouldBe number
                }
                LampsRules.solved(solved) shouldBe true
                game.outcome(params.initialState) shouldBe Outcome.Playing
            }
        }
    }

    @Test
    fun `shown numbers follow the level for any seed level and side`() {
        // Walls are a fifth of the cells; numbered walls are the level's share of them, rounded half up.
        val walls = mapOf(7 to 10, 10 to 20, 14 to 39)
        val numbered =
            mapOf(
                7 to listOf(10, 8, 6, 5, 3),
                10 to listOf(20, 16, 12, 9, 6),
                14 to listOf(39, 31, 23, 18, 12),
            )
        runBlocking {
            checkAll(PropConfig.config(), Arb.long(), levels, sides) { seed, level, side ->
                val board = generate(level, seed, side).initialState.board
                val squares = board.cells.map { board[it] }.filterIsInstance<LampsSquare.Wall>()

                squares.size shouldBe walls.getValue(side)
                squares.count { it.number != null } shouldBe numbered.getValue(side)[level - 1]
            }
        }
    }

    @Test
    fun `same seed yields same puzzle for any seed level and side`() {
        runBlocking {
            checkAll(PropConfig.config(), Arb.long(), levels, sides) { seed, level, side ->
                generate(level, seed, side) shouldBe generate(level, seed, side)
            }
        }
    }
}
