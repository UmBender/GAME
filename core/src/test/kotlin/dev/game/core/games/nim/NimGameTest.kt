package dev.game.core.games.nim

import dev.game.core.FakeClock
import dev.game.core.game.Category
import dev.game.core.game.MatchResult
import dev.game.core.game.MatchSession
import dev.game.core.game.Outcome
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.collections.shouldBeOneOf
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

class NimGameTest {
    private val game = NimGame()

    /** A match from the literal [piles], with a fixed seed for the app's draws. */
    private fun paramsOf(vararg piles: Int): NimParams = NimParams(level = 1, seed = 0L, piles = piles.toList(), replySeed = 7L)

    private fun take(
        pile: Int,
        count: Int,
    ): NimAction = NimAction.Take(NimMove(pile, count))

    private fun play(
        state: NimState,
        vararg actions: NimAction,
    ): NimState = actions.fold(state) { current, action -> game.apply(current, action) }

    /** Takes everything from the only non-empty pile. */
    private fun takeTheRest(state: NimState): NimAction {
        val pile = state.piles.indexOfFirst { it > 0 }
        return take(pile, state.piles[pile])
    }

    /** The first move, in order, that leaves the xor nonzero. */
    private fun aMistake(piles: List<Int>): NimMove =
        piles.indices
            .flatMap { pile -> (1..piles[pile]).map { NimMove(pile, it) } }
            .first { NimRules.nimSum(NimRules.after(piles, it)) != 0 }

    @Test
    fun `game is a logic game named nim`() {
        game.info.id shouldBe "nim"
        game.info.name shouldBe "Nim contra o app"
        game.info.category shouldBe Category.LOGIC
        game.info.maxLevel shouldBe 6
    }

    @Test
    fun `levels go from three piles of seven to six piles of thirty one`() {
        val table = (1..game.info.maxLevel).map(NimGame::levelFor)

        table shouldBe
            listOf(
                NimLevel(piles = 3, maxSize = 7),
                NimLevel(piles = 4, maxSize = 7),
                NimLevel(piles = 4, maxSize = 15),
                NimLevel(piles = 5, maxSize = 15),
                NimLevel(piles = 5, maxSize = 31),
                NimLevel(piles = 6, maxSize = 31),
            )
    }

    @Test
    fun `generate rejects a level outside the game`() {
        shouldThrow<IllegalArgumentException> { game.generate(level = 0, seed = 1L) }
        shouldThrow<IllegalArgumentException> { game.generate(level = 7, seed = 1L) }
        shouldThrow<IllegalArgumentException> { NimGame.levelFor(7) }
    }

    @Test
    fun `player taking the last stick wins`() {
        val afterReply = play(paramsOf(1, 1, 2).initialState, take(2, 2), NimAction.Reply)
        afterReply.piles shouldBeOneOf listOf(listOf(0, 1, 0), listOf(1, 0, 0))
        game.outcome(afterReply) shouldBe Outcome.Playing

        val end = play(afterReply, takeTheRest(afterReply))

        end.piles shouldBe listOf(0, 0, 0)
        game.outcome(end) shouldBe Outcome.Won
    }

    @Test
    fun `app taking the last stick wins for the app`() {
        val start = paramsOf(1, 1, 2).initialState

        val beforeLast = play(start, take(2, 1), NimAction.Reply, take(1, 1))
        beforeLast.piles shouldBe listOf(0, 0, 1)
        game.outcome(beforeLast) shouldBe Outcome.Playing

        val end = play(beforeLast, NimAction.Reply)

        end.piles shouldBe listOf(0, 0, 0)
        end.lastReply shouldBe NimMove(pile = 2, count = 1)
        game.outcome(end) shouldBe Outcome.Lost
    }

    @Test
    fun `turns alternate between player and app`() {
        val start = paramsOf(3, 4, 5).initialState
        start.turn shouldBe Turn.PLAYER
        start.lastReply shouldBe null
        shouldThrow<IllegalArgumentException> { play(start, NimAction.Reply) }

        val appTurn = play(start, take(0, 2))
        appTurn.piles shouldBe listOf(1, 4, 5)
        appTurn.turn shouldBe Turn.APP
        shouldThrow<IllegalArgumentException> { play(appTurn, take(1, 1)) }

        val playerTurn = play(appTurn, NimAction.Reply)
        playerTurn.turn shouldBe Turn.PLAYER
        val reply = checkNotNull(playerTurn.lastReply)
        reply.count shouldBe 1
        playerTurn.piles shouldBe NimRules.after(appTurn.piles, reply)
        playerTurn.replySeed shouldBe play(appTurn, NimAction.Reply).replySeed
    }

    @Test
    fun `invalid move or action after the end is rejected`() {
        val start = paramsOf(3, 0, 5).initialState
        shouldThrow<IllegalArgumentException> { play(start, take(0, 0)) }
        shouldThrow<IllegalArgumentException> { play(start, take(0, 4)) }
        shouldThrow<IllegalArgumentException> { play(start, take(1, 1)) }
        shouldThrow<IllegalArgumentException> { play(start, take(3, 1)) }

        val won = play(paramsOf(0, 0, 2).initialState, take(2, 2))
        game.outcome(won) shouldBe Outcome.Won
        shouldThrow<IllegalArgumentException> { play(won, NimAction.Reply) }

        val lost = play(paramsOf(1, 1, 2).initialState, take(2, 1), NimAction.Reply, take(1, 1), NimAction.Reply)
        game.outcome(lost) shouldBe Outcome.Lost
        shouldThrow<IllegalArgumentException> { play(lost, take(0, 1)) }
    }

    @Test
    fun `record carries first mistake`() {
        val clock = FakeClock()
        val session = MatchSession(game, paramsOf(1, 1, 2), clock)

        session.play(take(2, 1))
        session.play(NimAction.Reply)
        clock.advance(4_000L)
        session.play(take(1, 1))
        session.play(NimAction.Reply)

        val record = session.record()
        record.result shouldBe MatchResult.Lost
        record.durationMillis shouldBe 4_000L
        record.metrics shouldBe mapOf("Pilhas" to 3, "Lances" to 2, "Primeiro erro" to 1)

        val later = MatchSession(game, paramsOf(1, 2, 3, 4), FakeClock())
        later.play(take(3, 4))
        later.play(NimAction.Reply)
        later.play(NimAction.Take(aMistake(later.state.piles)))
        later.state.firstMistakeAt shouldBe 2
        while (!later.isOver) {
            val action = if (later.state.turn == Turn.APP) NimAction.Reply else NimAction.Take(aMistake(later.state.piles))
            later.play(action)
        }
        later.record().result shouldBe MatchResult.Lost
        later.record().metrics["Primeiro erro"] shouldBe 2
    }

    @Test
    fun `record without mistakes has first mistake zero`() {
        val session = MatchSession(game, paramsOf(1, 1, 2), FakeClock())

        session.play(take(2, 2))
        session.play(NimAction.Reply)
        session.play(takeTheRest(session.state))

        val record = session.record()
        record.result shouldBe MatchResult.Won
        record.metrics shouldBe mapOf("Pilhas" to 3, "Lances" to 2, "Primeiro erro" to 0)
    }
}
