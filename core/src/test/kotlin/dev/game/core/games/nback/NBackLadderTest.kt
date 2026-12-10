package dev.game.core.games.nback

import dev.game.core.game.MatchRecord
import dev.game.core.game.MatchResult
import dev.game.core.progress.GameProgress
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

class NBackLadderTest {
    private fun next(
        level: Int,
        position: Int,
        digit: Int,
        result: MatchResult = MatchResult.Lost,
    ): GameProgress {
        val record =
            MatchRecord(
                gameId = "dual-n-back",
                level = level,
                seed = 1L,
                durationMillis = 0L,
                result = result,
                metrics =
                    mapOf(
                        "N" to level,
                        "Precisão da posição (%)" to position,
                        "Precisão do dígito (%)" to digit,
                    ),
            )
        return NBackLadder.next(GameProgress(level = level, best = level), record, maxLevel = 9)
    }

    @Test
    fun `mean of 80 percent or more goes up`() {
        next(3, 80, 80, MatchResult.Won) shouldBe GameProgress(level = 4, best = 4)
        next(3, 100, 60, MatchResult.Won) shouldBe GameProgress(level = 4, best = 4)
    }

    @Test
    fun `mean from 50 to below 80 percent stays`() {
        next(3, 80, 79) shouldBe GameProgress(level = 3, best = 3)
        next(3, 50, 50) shouldBe GameProgress(level = 3, best = 3)
        next(3, 0, 100) shouldBe GameProgress(level = 3, best = 3)
    }

    @Test
    fun `mean below 50 percent goes down at once and keeps the best`() {
        next(3, 50, 49) shouldBe GameProgress(level = 2, best = 3)
    }

    @Test
    fun `level stays between 1 and the maximum`() {
        next(1, 0, 0) shouldBe GameProgress(level = 1, best = 1)
        next(9, 100, 100, MatchResult.Won) shouldBe GameProgress(level = 9, best = 9)
    }

    @Test
    fun `abandoned match changes nothing`() {
        next(3, 0, 0, MatchResult.Abandoned) shouldBe GameProgress(level = 3, best = 3)
        next(3, 100, 100, MatchResult.Abandoned) shouldBe GameProgress(level = 3, best = 3)
    }
}
