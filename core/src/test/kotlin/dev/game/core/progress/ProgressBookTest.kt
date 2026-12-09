package dev.game.core.progress

import dev.game.core.game.Category
import dev.game.core.game.FakeAction
import dev.game.core.game.FakeGame
import dev.game.core.game.FakeParams
import dev.game.core.game.FakeState
import dev.game.core.game.Game
import dev.game.core.game.GameInfo
import dev.game.core.game.MatchRecord
import dev.game.core.game.MatchResult
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

class ProgressBookTest {
    private val fake = FakeGame()
    private val other = FakeGame(GameInfo("other", "Outro", Category.MEMORY, maxLevel = 3))

    private fun record(
        gameId: String,
        level: Int,
        result: MatchResult,
    ) = MatchRecord(gameId, level, seed = 5L, durationMillis = 900L, result = result, metrics = mapOf("Jogadas" to 2))

    @Test
    fun `unknown game starts at level one`() {
        ProgressBook().progressOf("fake") shouldBe GameProgress()
    }

    @Test
    fun `recording a match updates progress and history`() {
        val won = record("fake", 1, MatchResult.Won)
        val lost = record("fake", 2, MatchResult.Lost)

        val book = ProgressBook().record(won, fake).record(lost, fake)

        book.progressOf("fake") shouldBe GameProgress(level = 2, best = 2, lossStreak = 1)
        book.history shouldBe listOf(won, lost)
    }

    @Test
    fun `recording keeps other games untouched`() {
        val start = ProgressBook(progress = mapOf("other" to GameProgress(level = 3, best = 3)))

        val book = start.record(record("fake", 1, MatchResult.Won), fake)

        book.progressOf("other") shouldBe GameProgress(level = 3, best = 3)
        book.progress.keys shouldBe setOf("other", "fake")
    }

    @Test
    fun `recording uses the game's own level rule`() {
        val jump = LevelRule { progress, _, max -> GameProgress(level = max, best = maxOf(max, progress.best)) }
        val jumping =
            object : Game<FakeParams, FakeState, FakeAction> by other {
                override val levelRule: LevelRule = jump
            }

        val book = ProgressBook().record(record("other", 1, MatchResult.Lost), jumping)

        book.progressOf("other") shouldBe GameProgress(level = 3, best = 3)
    }

    @Test
    fun `recording rejects a record from another game`() {
        shouldThrow<IllegalArgumentException> {
            ProgressBook().record(record("other", 1, MatchResult.Won), fake)
        }
    }

    @Test
    fun `in memory storage returns what was saved`() {
        val initial = ProgressBook(progress = mapOf("fake" to GameProgress(level = 2, best = 2)))
        val storage = InMemoryProgressStorage(initial)
        val next = initial.record(record("fake", 2, MatchResult.Won), fake)

        val before = storage.load()
        storage.save(next)

        before shouldBe initial
        storage.load() shouldBe next
        InMemoryProgressStorage().load() shouldBe ProgressBook()
    }
}
