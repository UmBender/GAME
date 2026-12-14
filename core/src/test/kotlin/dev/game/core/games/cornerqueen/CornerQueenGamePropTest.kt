package dev.game.core.games.cornerqueen

import dev.game.core.PropConfig
import dev.game.core.game.Outcome
import io.kotest.matchers.shouldBe
import io.kotest.property.Arb
import io.kotest.property.arbitrary.int
import io.kotest.property.arbitrary.long
import io.kotest.property.checkAll
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Test

class CornerQueenGamePropTest {
    private val game = CornerQueenGame()
    private val levelArb = Arb.int(1, game.info.maxLevel)

    @Test
    fun `always moving to a cold position wins for any seed and level`() {
        runBlocking {
            checkAll(PropConfig.config(), levelArb, Arb.long()) { level, seed ->
                var state = game.generate(level, seed).initialState

                while (game.outcome(state) == Outcome.Playing) {
                    val action =
                        if (state.turn == Turn.PLAYER) {
                            CornerQueenAction.Move(CornerQueenStrategy.reply(state.queen))
                        } else {
                            CornerQueenAction.Reply
                        }
                    state = game.apply(state, action)
                }

                game.outcome(state) shouldBe Outcome.Won
                state.firstMistakeAt shouldBe 0
            }
        }
    }
}
