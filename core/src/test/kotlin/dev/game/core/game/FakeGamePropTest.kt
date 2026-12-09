package dev.game.core.game

import dev.game.core.PropConfig
import io.kotest.matchers.ints.shouldBeInRange
import io.kotest.matchers.shouldBe
import io.kotest.property.Arb
import io.kotest.property.arbitrary.int
import io.kotest.property.arbitrary.long
import io.kotest.property.checkAll
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Test

class FakeGamePropTest {
    private val game = FakeGame()
    private val levels = Arb.int(1, game.info.maxLevel)

    @Test
    fun `canonical solution wins for any seed and level`() {
        runBlocking {
            checkAll(PropConfig.config(), Arb.long(), levels) { seed, level ->
                val params = game.generate(level, seed)

                val end = FakeGame.solution(params).fold(params.initialState, game::apply)

                game.outcome(end) shouldBe Outcome.Won
            }
        }
    }

    @Test
    fun `target stays within level bounds for any seed and level`() {
        runBlocking {
            checkAll(PropConfig.config(), Arb.long(), levels) { seed, level ->
                val params = game.generate(level, seed)

                params.target shouldBeInRange level..level * 10
                game.outcome(params.initialState) shouldBe Outcome.Playing
            }
        }
    }

    @Test
    fun `same seed yields same params for any seed and level`() {
        runBlocking {
            checkAll(PropConfig.config(), Arb.long(), levels) { seed, level ->
                game.generate(level, seed) shouldBe game.generate(level, seed)
            }
        }
    }

    @Test
    fun `apply is pure for any state and action`() {
        runBlocking {
            checkAll(
                PropConfig.config(),
                Arb.int(1, 100),
                Arb.int(0, 100),
                Arb.int(0, 50),
                Arb.int(1, 20),
            ) { target, total, moves, amount ->
                val state = FakeState(target, total, moves)

                val next = game.apply(state, FakeAction(amount))

                next shouldBe game.apply(state, FakeAction(amount))
                next shouldBe FakeState(target, total + amount, moves + 1)
            }
        }
    }
}
