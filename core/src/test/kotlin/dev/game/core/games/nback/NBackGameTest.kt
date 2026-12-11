package dev.game.core.games.nback

import dev.game.core.FakeClock
import dev.game.core.game.Category
import dev.game.core.game.MatchResult
import dev.game.core.game.MatchSession
import dev.game.core.game.Outcome
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

class NBackGameTest {
    private val game = NBackGame()
    private val params = game.generate(level = 1, seed = 7L)

    /** 21 steps of 2500 ms. */
    private val total = 52_500L

    private fun targets(value: (Stimulus) -> Int): List<Int> =
        (1 until params.stimuli.size).filter { value(params.stimuli[it]) == value(params.stimuli[it - 1]) }

    private fun press(
        channel: NBackChannel,
        step: Int,
    ) = NBackAction.Press(channel, step * 2500L + 100)

    /** The state after pressing the given steps of each channel and letting the match end. */
    private fun play(
        positionSteps: List<Int>,
        digitSteps: List<Int>,
    ): NBackState {
        val presses =
            positionSteps.map { press(NBackChannel.POSITION, it) } +
                digitSteps.map { press(NBackChannel.DIGIT, it) }
        val played = presses.sortedBy { it.atMillis }.fold(params.initialState, game::apply)
        return game.apply(played, NBackAction.Tick(total))
    }

    @Test
    fun `info is dual n back under memory with nine levels`() {
        game.info.id shouldBe "dual-n-back"
        game.info.name shouldBe "Dual N-Back"
        game.info.category shouldBe Category.MEMORY
        game.info.maxLevel shouldBe 9
    }

    @Test
    fun `tap counts for current step`() {
        var state = game.apply(params.initialState, NBackAction.Press(NBackChannel.POSITION, 2499))
        state = game.apply(state, NBackAction.Press(NBackChannel.DIGIT, 2500))
        state = game.apply(state, NBackAction.Press(NBackChannel.POSITION, 7400))

        state.positionPresses shouldBe setOf(0, 2)
        state.digitPresses shouldBe setOf(1)
        state.step shouldBe 2
    }

    @Test
    fun `tick moves the current step and the match ends after the last one`() {
        val last = game.apply(params.initialState, NBackAction.Tick(total - 1))

        last.step shouldBe 20
        game.outcome(last) shouldBe Outcome.Playing

        val over = game.apply(last, NBackAction.Tick(total))

        over.step shouldBe 20
        (game.outcome(over) != Outcome.Playing) shouldBe true
    }

    @Test
    fun `tap after the last step is not counted`() {
        val state = game.apply(params.initialState, NBackAction.Press(NBackChannel.DIGIT, total))

        state.digitPresses shouldBe emptySet()
        (game.outcome(state) != Outcome.Playing) shouldBe true
    }

    @Test
    fun `match is won from 80 percent`() {
        game.outcome(play(targets { it.position }, targets { it.digit })) shouldBe Outcome.Won
    }

    @Test
    fun `match is lost below 80 percent`() {
        game.outcome(play(targets { it.position }, emptyList())) shouldBe Outcome.Lost
    }

    @Test
    fun `record carries accuracy per channel`() {
        val clock = FakeClock()
        val session = MatchSession(game, params, clock)
        targets { it.position }.forEach { session.play(press(NBackChannel.POSITION, it)) }
        clock.advance(total)
        session.play(NBackAction.Tick(total))

        val record = session.record()

        record.result shouldBe MatchResult.Lost
        record.durationMillis shouldBe total
        record.metrics shouldBe
            mapOf(
                "N" to 1,
                "Precisão da posição (%)" to 100,
                "Precisão do dígito (%)" to 0,
            )
    }

    @Test
    fun `game uses its own ladder`() {
        game.levelRule shouldBe NBackLadder
    }
}
