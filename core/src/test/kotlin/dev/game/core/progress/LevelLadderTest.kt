package dev.game.core.progress

import dev.game.core.game.FakeAction
import dev.game.core.game.FakeGame
import dev.game.core.game.FakeParams
import dev.game.core.game.FakeState
import dev.game.core.game.Game
import dev.game.core.game.MatchRecord
import dev.game.core.game.MatchResult
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeSameInstanceAs
import org.junit.jupiter.api.Test

class LevelLadderTest {
    private val max = 5

    private fun next(
        progress: GameProgress,
        result: MatchResult,
    ): GameProgress = LevelLadder.next(progress, record(progress.level, result), max)

    private fun record(
        level: Int,
        result: MatchResult,
    ) = MatchRecord("fake", level, seed = 1L, durationMillis = 10L, result = result, metrics = emptyMap())

    @Test
    fun `win raises the level by one`() {
        next(GameProgress(level = 2, best = 2), MatchResult.Won) shouldBe GameProgress(level = 3, best = 3)
    }

    @Test
    fun `win at max level keeps the level`() {
        next(GameProgress(level = max, best = max), MatchResult.Won) shouldBe GameProgress(level = max, best = max)
    }

    @Test
    fun `best keeps the highest level reached`() {
        next(GameProgress(level = 2, best = 4), MatchResult.Won) shouldBe GameProgress(level = 3, best = 4)
        next(GameProgress(level = 4, best = 4), MatchResult.Won) shouldBe GameProgress(level = 5, best = 5)
    }

    @Test
    fun `one loss keeps the level and counts the streak`() {
        next(GameProgress(level = 3, best = 3), MatchResult.Lost) shouldBe
            GameProgress(level = 3, best = 3, lossStreak = 1)
    }

    @Test
    fun `two losses in a row lower the level by one`() {
        val once = next(GameProgress(level = 3, best = 4), MatchResult.Lost)

        next(once, MatchResult.Lost) shouldBe GameProgress(level = 2, best = 4, lossStreak = 0)
    }

    @Test
    fun `two losses at level one keep level one`() {
        val once = next(GameProgress(), MatchResult.Lost)

        next(once, MatchResult.Lost) shouldBe GameProgress(level = 1, best = 1, lossStreak = 0)
    }

    @Test
    fun `win resets the loss streak`() {
        next(GameProgress(level = 3, best = 3, lossStreak = 1), MatchResult.Won) shouldBe
            GameProgress(level = 4, best = 4, lossStreak = 0)
    }

    @Test
    fun `abandon keeps level`() {
        val progress = GameProgress(level = 3, best = 4, lossStreak = 1)

        next(progress, MatchResult.Abandoned) shouldBe progress
    }

    @Test
    fun `ladder brings a level above max back to max`() {
        next(GameProgress(level = 7, best = 7), MatchResult.Won) shouldBe GameProgress(level = max, best = 7)
        next(GameProgress(level = 7, best = 7), MatchResult.Lost) shouldBe
            GameProgress(level = max, best = 7, lossStreak = 1)
    }

    @Test
    fun `game progress rejects invalid values`() {
        shouldThrow<IllegalArgumentException> { GameProgress(level = 0, best = 1) }
        shouldThrow<IllegalArgumentException> { GameProgress(level = 3, best = 2) }
        shouldThrow<IllegalArgumentException> { GameProgress(level = 1, best = 1, lossStreak = -1) }
    }

    @Test
    fun `game progress starts at level one`() {
        GameProgress() shouldBe GameProgress(level = 1, best = 1, lossStreak = 0)
    }

    @Test
    fun `games use the ladder unless they override the rule`() {
        val stay = LevelRule { progress, _, _ -> progress }
        val custom =
            object : Game<FakeParams, FakeState, FakeAction> by FakeGame() {
                override val levelRule: LevelRule = stay
            }

        FakeGame().levelRule shouldBeSameInstanceAs LevelLadder
        custom.levelRule shouldBeSameInstanceAs stay
    }
}
