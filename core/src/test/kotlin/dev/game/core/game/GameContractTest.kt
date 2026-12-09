package dev.game.core.game

import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

class GameContractTest {
    private val game = FakeGame()

    @Test
    fun `generate with same level and seed yields same params`() {
        val first = game.generate(level = 3, seed = 42L)
        val second = game.generate(level = 3, seed = 42L)

        first shouldBe second
    }

    @Test
    fun `generate keeps level and seed in the params`() {
        val params = game.generate(level = 2, seed = 7L)

        params.level shouldBe 2
        params.seed shouldBe 7L
        params.initialState shouldBe FakeState(target = params.target, total = 0, moves = 0)
    }

    @Test
    fun `generate rejects level outside one to max`() {
        shouldThrow<IllegalArgumentException> { game.generate(level = 0, seed = 1L) }
        shouldThrow<IllegalArgumentException> { game.generate(level = game.info.maxLevel + 1, seed = 1L) }
    }

    @Test
    fun `apply is pure for the same state and action`() {
        val state = FakeState(target = 10, total = 3, moves = 1)

        val first = game.apply(state, FakeAction(2))
        val second = game.apply(state, FakeAction(2))

        first shouldBe second
        first shouldBe FakeState(target = 10, total = 5, moves = 2)
        state shouldBe FakeState(target = 10, total = 3, moves = 1)
    }

    @Test
    fun `outcome is playing until the target is reached`() {
        game.outcome(FakeState(target = 10, total = 0, moves = 0)) shouldBe Outcome.Playing
        game.outcome(FakeState(target = 10, total = 9, moves = 3)) shouldBe Outcome.Playing
    }

    @Test
    fun `outcome is won when the target is reached`() {
        game.outcome(FakeState(target = 10, total = 10, moves = 2)) shouldBe Outcome.Won
    }

    @Test
    fun `outcome is lost when the target is overshot`() {
        game.outcome(FakeState(target = 10, total = 11, moves = 2)) shouldBe Outcome.Lost
    }

    @Test
    fun `fake action rejects amounts below one`() {
        shouldThrow<IllegalArgumentException> { FakeAction(0) }
    }

    @Test
    fun `metrics report the number of moves`() {
        game.metrics(FakeState(target = 10, total = 4, moves = 3)) shouldBe mapOf("Jogadas" to 3)
    }
}
