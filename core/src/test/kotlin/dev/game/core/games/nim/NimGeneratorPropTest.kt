package dev.game.core.games.nim

import dev.game.core.PropConfig
import dev.game.core.Rng
import dev.game.core.game.Outcome
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.ints.shouldBeInRange
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.property.Arb
import io.kotest.property.arbitrary.int
import io.kotest.property.arbitrary.long
import io.kotest.property.checkAll
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Test

class NimGeneratorPropTest {
    private val game = NimGame()
    private val levels = Arb.int(1, game.info.maxLevel)

    @Test
    fun `piles fit the level and their xor is not zero for any seed and level`() {
        runBlocking {
            checkAll(PropConfig.config(), Arb.long(), levels) { seed, level ->
                val params = game.generate(level, seed)
                val rules = NimGame.levelFor(level)

                params.level shouldBe level
                params.seed shouldBe seed
                params.piles shouldHaveSize rules.piles
                params.piles.forEach { it shouldBeInRange (1..rules.maxSize) }
                NimRules.nimSum(params.piles) shouldNotBe 0
                params.initialState.piles shouldBe params.piles
                params.initialState.turn shouldBe Turn.PLAYER
                game.outcome(params.initialState) shouldBe Outcome.Playing
            }
        }
    }

    @Test
    fun `same seed yields same piles for any seed and level`() {
        runBlocking {
            checkAll(PropConfig.config(), Arb.long(), levels) { seed, level ->
                game.generate(level, seed) shouldBe game.generate(level, seed)
            }
        }
    }

    @Test
    fun `player following the strategy wins for any seed and level`() {
        runBlocking {
            checkAll(PropConfig.config(), Arb.long(), levels) { seed, level ->
                val params = game.generate(level, seed)
                // The player's own draws never matter: from a nonzero xor the strategy is fixed.
                val unused = Rng(seed)
                var state = params.initialState

                while (game.outcome(state) == Outcome.Playing) {
                    val action =
                        when (state.turn) {
                            Turn.PLAYER -> NimAction.Take(NimStrategy.reply(state.piles, unused))
                            Turn.APP -> NimAction.Reply
                        }
                    state = game.apply(state, action)
                }

                game.outcome(state) shouldBe Outcome.Won
                state.firstMistakeAt shouldBe 0
            }
        }
    }
}
