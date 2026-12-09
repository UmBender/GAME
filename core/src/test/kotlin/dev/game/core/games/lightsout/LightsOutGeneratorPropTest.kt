package dev.game.core.games.lightsout

import dev.game.core.PropConfig
import dev.game.core.game.Outcome
import dev.game.core.grid.Cell
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.collections.shouldBeUnique
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe
import io.kotest.property.Arb
import io.kotest.property.arbitrary.int
import io.kotest.property.arbitrary.long
import io.kotest.property.checkAll
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Test

class LightsOutGeneratorPropTest {
    private val game = LightsOutGame()
    private val levels = Arb.int(1, game.info.maxLevel)

    @Test
    fun `board fits the level and never starts solved for any seed and level`() {
        runBlocking {
            checkAll(PropConfig.config(), Arb.long(), levels) { seed, level ->
                val params = game.generate(level, seed)
                val rules = LightsOutGame.levelFor(level)
                val start = params.initialState

                params.level shouldBe level
                params.seed shouldBe seed
                params.scramble shouldHaveSize rules.scramble
                params.scramble.shouldBeUnique()
                params.scramble.forEach { cell ->
                    (cell.row in 0 until rules.side && cell.col in 0 until rules.side).shouldBeTrue()
                }
                start.board.rows shouldBe rules.side
                start.board.cols shouldBe rules.side
                start.taps shouldBe 0
                start.par shouldBe rules.scramble
                start.gaveUp.shouldBeFalse()
                LightsOutRules.allOff(start.board).shouldBeFalse()
                game.outcome(start) shouldBe Outcome.Playing
            }
        }
    }

    @Test
    fun `tapping the scramble again solves the board for any seed and level`() {
        runBlocking {
            checkAll(PropConfig.config(), Arb.long(), levels) { seed, level ->
                val params = game.generate(level, seed)

                // By the rules, not by the game: on some sides a part of the scramble already clears the board.
                val end =
                    params.scramble.fold(params.initialState.board) { board, cell: Cell ->
                        LightsOutRules.tap(board, cell)
                    }

                LightsOutRules.allOff(end).shouldBeTrue()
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
