package dev.game.core.games.chimp

import dev.game.core.PropConfig
import dev.game.core.game.Outcome
import io.kotest.matchers.collections.shouldBeUnique
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import io.kotest.property.Arb
import io.kotest.property.arbitrary.int
import io.kotest.property.arbitrary.long
import io.kotest.property.checkAll
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Test

class ChimpGeneratorPropTest {
    private val game = ChimpGame()
    private val levels = Arb.int(1, game.info.maxLevel)

    @Test
    fun `board holds one to n on distinct cells for any seed and level`() {
        runBlocking {
            checkAll(PropConfig.config(), Arb.long(), levels) { seed, level ->
                val params = game.generate(level, seed)
                val count = level + 3
                val start = params.initialState

                params.level shouldBe level
                params.seed shouldBe seed
                params.positions shouldHaveSize count
                params.positions.shouldBeUnique()
                start.board.rows shouldBe ChimpGame.ROWS
                start.board.cols shouldBe ChimpGame.COLS
                start.count shouldBe count
                val numbers = start.board.cells.mapNotNull { start.board[it] }
                numbers.sorted() shouldBe (1..count).toList()
                params.positions.forEachIndexed { index, cell -> start.board[cell] shouldBe index + 1 }
                start.reached shouldBe 0
                start.missed.shouldBeNull()
                game.outcome(start) shouldBe Outcome.Playing
            }
        }
    }

    @Test
    fun `canonical taps win for any seed and level`() {
        runBlocking {
            checkAll(PropConfig.config(), Arb.long(), levels) { seed, level ->
                val params = game.generate(level, seed)

                val end =
                    params.positions.foldIndexed(params.initialState) { index, state, cell ->
                        game.outcome(state) shouldBe Outcome.Playing
                        game.apply(state, ChimpTap(cell, atMillis = index * 100L))
                    }

                game.outcome(end) shouldBe Outcome.Won
                end.reached shouldBe level + 3
            }
        }
    }

    @Test
    fun `same seed yields same board for any seed and level`() {
        runBlocking {
            checkAll(PropConfig.config(), Arb.long(), levels) { seed, level ->
                game.generate(level, seed) shouldBe game.generate(level, seed)
            }
        }
    }
}
