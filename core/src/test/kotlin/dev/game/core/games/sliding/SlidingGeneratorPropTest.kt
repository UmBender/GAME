package dev.game.core.games.sliding

import dev.game.core.PropConfig
import dev.game.core.game.Outcome
import dev.game.core.grid.Cell
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.property.Arb
import io.kotest.property.arbitrary.int
import io.kotest.property.arbitrary.long
import io.kotest.property.checkAll
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Test
import kotlin.math.abs

class SlidingGeneratorPropTest {
    private val game = SlidingGame()
    private val levels = Arb.int(1, game.info.maxLevel)

    @Test
    fun `path walks the empty cell without undoing a step for any seed and level`() {
        runBlocking {
            checkAll(PropConfig.config(), Arb.long(), levels) { seed, level ->
                val params = game.generate(level, seed)
                val rules = SlidingGame.levelFor(level)

                params.side shouldBe rules.side
                params.path shouldHaveSize rules.scramble
                var before: Cell? = null
                var at = Cell(rules.side - 1, rules.side - 1)
                params.path.forEach { step ->
                    (step.row in 0 until rules.side && step.col in 0 until rules.side).shouldBeTrue()
                    (abs(step.row - at.row) + abs(step.col - at.col)) shouldBe 1
                    step shouldNotBe before
                    before = at
                    at = step
                }
            }
        }
    }

    @Test
    fun `board fits the level is solvable and never starts solved for any seed and level`() {
        runBlocking {
            checkAll(PropConfig.config(), Arb.long(), levels) { seed, level ->
                val params = game.generate(level, seed)
                val rules = SlidingGame.levelFor(level)
                val start = params.initialState

                params.level shouldBe level
                params.seed shouldBe seed
                start.board.rows shouldBe rules.side
                start.board.cols shouldBe rules.side
                start.board.cells
                    .map { start.board[it] }
                    .sorted() shouldBe (0 until rules.side * rules.side).toList()
                SlidingRules.empty(start.board) shouldBe params.path.last()
                SlidingRules.isSolvable(start.board).shouldBeTrue()
                SlidingRules.isSolved(start.board).shouldBeFalse()
                start.moves shouldBe 0
                start.scramble shouldBe rules.scramble
                start.gaveUp.shouldBeFalse()
                game.outcome(start) shouldBe Outcome.Playing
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
