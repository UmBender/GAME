package dev.game.core.games.cornerqueen

import dev.game.core.FakeClock
import dev.game.core.game.Category
import dev.game.core.game.MatchResult
import dev.game.core.game.MatchSession
import dev.game.core.game.Outcome
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

class CornerQueenGameTest {
    private val game = CornerQueenGame()

    private fun paramsOf(
        side: Int = 8,
        start: QueenPos,
        level: Int = 1,
    ): CornerQueenParams =
        CornerQueenParams(
            level = level,
            seed = 0L,
            side = side,
            start = start,
            showHint = level <= 2,
        )

    private fun play(
        state: CornerQueenState,
        vararg actions: CornerQueenAction,
    ): CornerQueenState = actions.fold(state) { current, action -> game.apply(current, action) }

    @Test
    fun `game is a logic game named corner queen with hidden side option`() {
        game.info.id shouldBe "corner_queen"
        game.info.name shouldBe "Rainha no canto"
        game.info.category shouldBe Category.LOGIC
        game.info.maxLevel shouldBe 5
        val option = game.info.options.single()
        option.id shouldBe "side"
        option.exposed shouldBe false
        option.values shouldBe listOf(8, 12, 16, 20, 25)
        (1..5).map(CornerQueenGame::levelFor) shouldBe listOf(8, 12, 16, 20, 25)
        game.generate(level = 1, seed = 42L, options = mapOf("side" to 25)).side shouldBe 8
        game.generate(level = 3, seed = 42L).showHint shouldBe false
    }

    @Test
    fun `generate rejects a level outside the game`() {
        shouldThrow<IllegalArgumentException> { game.generate(level = 0, seed = 1L) }
        shouldThrow<IllegalArgumentException> { game.generate(level = 6, seed = 1L) }
        shouldThrow<IllegalArgumentException> { game.generate(level = 6, seed = 1L, options = emptyMap()) }
        shouldThrow<IllegalArgumentException> { CornerQueenGame.levelFor(6) }
    }

    @Test
    fun `only left down and diagonal moves are allowed`() {
        val start = paramsOf(start = QueenPos(3, 3)).initialState
        shouldThrow<IllegalArgumentException> { play(start, CornerQueenAction.Reply) }
        shouldThrow<IllegalArgumentException> { play(start, CornerQueenAction.Move(QueenPos(3, 3))) }
        shouldThrow<IllegalArgumentException> { play(start, CornerQueenAction.Move(QueenPos(4, 3))) }
        shouldThrow<IllegalArgumentException> { play(start, CornerQueenAction.Move(QueenPos(3, 4))) }
        shouldThrow<IllegalArgumentException> { play(start, CornerQueenAction.Move(QueenPos(1, 2))) }

        val afterLeft = play(start, CornerQueenAction.Move(QueenPos(2, 3)))
        afterLeft.queen shouldBe QueenPos(2, 3)
        afterLeft.turn shouldBe Turn.APP
        shouldThrow<IllegalArgumentException> { play(afterLeft, CornerQueenAction.Move(QueenPos(1, 3))) }

        val afterReply = play(afterLeft, CornerQueenAction.Reply)
        afterReply.turn shouldBe Turn.PLAYER

        val afterDown = play(paramsOf(start = QueenPos(2, 3)).initialState, CornerQueenAction.Move(QueenPos(2, 1)))
        afterDown.queen shouldBe QueenPos(2, 1)

        val afterDiag = play(paramsOf(start = QueenPos(2, 3)).initialState, CornerQueenAction.Move(QueenPos(1, 2)))
        afterDiag.queen shouldBe QueenPos(1, 2)
    }

    @Test
    fun `app always leaves a cold position after a mistake`() {
        val start = paramsOf(start = QueenPos(3, 4)).initialState

        val afterMistake = play(start, CornerQueenAction.Move(QueenPos(2, 4)))
        CornerQueenTheory.isCold(afterMistake.queen) shouldBe false

        val afterReply = play(afterMistake, CornerQueenAction.Reply)
        CornerQueenTheory.isCold(afterReply.queen) shouldBe true
        afterReply.lastReply shouldBe afterReply.queen
    }

    @Test
    fun `reaching the corner wins`() {
        val won = play(paramsOf(start = QueenPos(2, 2)).initialState, CornerQueenAction.Move(QueenPos(0, 0)))
        game.outcome(won) shouldBe Outcome.Won
        shouldThrow<IllegalArgumentException> { play(won, CornerQueenAction.Reply) }

        val appWon =
            play(
                paramsOf(start = QueenPos(3, 3)).initialState,
                CornerQueenAction.Move(QueenPos(1, 1)),
                CornerQueenAction.Reply,
            )
        appWon.queen shouldBe QueenPos(0, 0)
        game.outcome(appWon) shouldBe Outcome.Lost
        shouldThrow<IllegalArgumentException> { play(appWon, CornerQueenAction.Move(QueenPos(0, 0))) }
    }

    @Test
    fun `giving up loses`() {
        val start = paramsOf(start = QueenPos(3, 3)).initialState

        val gaveUp = play(start, CornerQueenAction.GiveUp)

        game.outcome(gaveUp) shouldBe Outcome.Lost
        shouldThrow<IllegalArgumentException> { play(gaveUp, CornerQueenAction.Move(QueenPos(0, 0))) }
    }

    @Test
    fun `record carries side moves and first mistake`() {
        val clock = FakeClock()
        val session = MatchSession(game, paramsOf(side = 12, start = QueenPos(3, 4), level = 2), clock)

        // Move 1: optimal to cold (1, 2)
        session.play(CornerQueenAction.Move(QueenPos(1, 2)))
        session.play(CornerQueenAction.Reply) // steps left to (0, 2)
        clock.advance(2_000L)
        // Move 2: mistake to hot (0, 1) instead of (0, 0), then app replies to (0, 0)
        session.play(CornerQueenAction.Move(QueenPos(0, 1)))
        session.play(CornerQueenAction.Reply)

        val record = session.record()
        record.result shouldBe MatchResult.Lost
        record.durationMillis shouldBe 2_000L
        record.metrics shouldBe mapOf("Lado" to 12, "Lances" to 2, "Primeiro erro" to 2)
        session.state.firstMistake shouldBe
            CornerQueenMistake(
                from = QueenPos(0, 2),
                played = QueenPos(0, 1),
                best = QueenPos(0, 0),
            )

        val twoMistakes = MatchSession(game, paramsOf(side = 8, start = QueenPos(4, 5)), FakeClock())
        twoMistakes.play(CornerQueenAction.Move(QueenPos(4, 3))) // mistake 1
        twoMistakes.play(CornerQueenAction.Reply) // (2, 1)? Wait: from (4,3) cold is (4,7) no, (5,3) no, diagonal (2,1)? (4-2,3-2)=(2,1) cold!
        twoMistakes.play(CornerQueenAction.Move(QueenPos(1, 1))) // mistake 2
        twoMistakes.state.firstMistakeAt shouldBe 1

        val perfect = MatchSession(game, paramsOf(side = 8, start = QueenPos(1, 3)), FakeClock())
        perfect.play(CornerQueenAction.Move(QueenPos(1, 2)))
        perfect.play(CornerQueenAction.Reply)
        perfect.play(CornerQueenAction.Move(QueenPos(0, 0)))
        val perfectRecord = perfect.record()
        perfectRecord.result shouldBe MatchResult.Won
        perfectRecord.metrics shouldBe mapOf("Lado" to 8, "Lances" to 2, "Primeiro erro" to 0)
        perfect.state.firstMistake shouldBe null
    }
}
