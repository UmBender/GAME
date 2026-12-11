package dev.game.core.games.minesweeper

import dev.game.core.PropConfig
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.ints.shouldBeLessThanOrEqual
import io.kotest.matchers.shouldBe
import io.kotest.property.Arb
import io.kotest.property.arbitrary.int
import io.kotest.property.arbitrary.long
import io.kotest.property.checkAll
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Test

class MinesGeneratorPropTest {
    private val game = MinesGame()
    private val boards = Arb.int(1, 3)

    private fun generate(
        seed: Long,
        board: Int,
    ): MinesParams = game.generate(1, seed, mapOf(MinesGame.BOARD to board))

    @Test
    fun `board fits the option and starts on a zero for any seed and board`() {
        runBlocking {
            checkAll(PropConfig.config(), Arb.long(), boards) { seed, board ->
                val params = generate(seed, board)
                val size = MinesSize.of(board)
                val field = params.initialState.board

                params.seed shouldBe seed
                field.rows shouldBe size.rows
                field.cols shouldBe size.cols
                field.mines shouldHaveSize size.mines
                field.count(params.initialState.start) shouldBe 0
                (params.initialState.start in field.mines).shouldBeFalse()
                (params.initialState.start in params.initialState.open).shouldBeTrue()
                params.initialState.flags shouldBe emptySet()
            }
        }
    }

    @Test
    fun `solver clears every safe cell without guessing for any seed and board`() {
        runBlocking {
            checkAll(PropConfig.config(), Arb.long(), boards) { seed, board ->
                val start = generate(seed, board).initialState

                MinesSolver.solve(start.board, start.open) shouldHaveSize start.board.safeCount
            }
        }
    }

    @Test
    fun `same seed yields same board for any seed and board`() {
        runBlocking {
            checkAll(PropConfig.config(), Arb.long(), boards) { seed, board ->
                generate(seed, board) shouldBe generate(seed, board)
            }
        }
    }

    @Test
    fun `generation stays within the attempt budget for any seed and board`() {
        runBlocking {
            checkAll(PropConfig.config(), Arb.long(), boards) { seed, board ->
                val params = generate(seed, board)

                params.layout.fallback.shouldBeFalse()
                params.layout.attempts shouldBeLessThanOrEqual MinesGenerator.ATTEMPT_BUDGET
            }
        }
    }
}
