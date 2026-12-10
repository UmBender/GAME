package dev.game.core.games.pairs

import dev.game.core.PropConfig
import dev.game.core.game.Outcome
import dev.game.core.grid.Cell
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe
import io.kotest.property.Arb
import io.kotest.property.arbitrary.int
import io.kotest.property.arbitrary.long
import io.kotest.property.checkAll
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Test

class PairsGeneratorPropTest {
    private val game = HiddenPairsGame()
    private val levels = Arb.int(1, game.info.maxLevel)

    private val pairs = listOf(6, 8, 10, 12, 15, 18)
    private val rows = listOf(3, 4, 4, 4, 5, 6)
    private val cols = listOf(4, 4, 5, 6, 6, 6)
    private val peeks = listOf(6000L, 7000L, 8000L, 8000L, 9000L, 10000L)
    private val allowed = listOf(6, 6, 6, 5, 5, 4)

    @Test
    fun `every symbol appears exactly twice for any seed and level`() {
        runBlocking {
            checkAll(PropConfig.config(), Arb.long(), levels) { seed, level ->
                val cards = game.generate(level, seed).cards

                val counts = cards.groupingBy { it }.eachCount()

                counts shouldBe (0 until pairs[level - 1]).associateWith { 2 }
            }
        }
    }

    @Test
    fun `layout and limits follow the level table for any seed and level`() {
        runBlocking {
            checkAll(PropConfig.config(), Arb.long(), levels) { seed, level ->
                val params = game.generate(level, seed)
                val state = params.initialState

                params.level shouldBe level
                params.seed shouldBe seed
                params.cards shouldHaveSize rows[level - 1] * cols[level - 1]
                state.rows shouldBe rows[level - 1]
                state.cols shouldBe cols[level - 1]
                state.cards shouldBe params.cards
                state.peekMillis shouldBe peeks[level - 1]
                state.allowedMistakes shouldBe allowed[level - 1]
                state.matched shouldBe emptySet()
                state.faceUp shouldBe emptyList()
                game.outcome(state) shouldBe Outcome.Playing
            }
        }
    }

    @Test
    fun `same seed yields same layout for any seed and level`() {
        runBlocking {
            checkAll(PropConfig.config(), Arb.long(), levels) { seed, level ->
                game.generate(level, seed) shouldBe game.generate(level, seed)
            }
        }
    }

    @Test
    fun `opening the pairs of the layout wins for any seed and level`() {
        runBlocking {
            checkAll(PropConfig.config(), Arb.long(), levels) { seed, level ->
                var state = game.generate(level, seed).initialState
                val cells = List(state.rows * state.cols) { Cell(it / state.cols, it % state.cols) }

                cells.sortedBy { state.symbolAt(it) }.forEach {
                    state = game.apply(state, PairsAction.Flip(it))
                }

                state.mistakes shouldBe 0
                game.outcome(state) shouldBe Outcome.Won
            }
        }
    }
}
