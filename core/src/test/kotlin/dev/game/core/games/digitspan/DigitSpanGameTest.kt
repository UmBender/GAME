package dev.game.core.games.digitspan

import dev.game.core.FakeClock
import dev.game.core.game.Category
import dev.game.core.game.MatchResult
import dev.game.core.game.MatchSession
import dev.game.core.game.Outcome
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

class DigitSpanGameTest {
    private val game = DigitSpanGame()
    private val params = game.generate(level = 1, seed = 5L)
    private val answer = DigitSpanGame.answerOf(params)

    /** The first match at [level] in reverse mode. */
    private fun firstReverse(level: Int): DigitSpanParams =
        (0L until 100L).map { game.generate(level, seed = it) }.first { it.mode == SpanMode.REVERSE }

    /** The answer with its second digit changed. */
    private val wrongAtTwo = answer.toMutableList().also { it[1] = (it[1] + 1) % 10 }

    @Test
    fun `game is a memory game named digit span`() {
        game.info.id shouldBe "digit-span"
        game.info.name shouldBe "Span de dígitos"
        game.info.category shouldBe Category.MEMORY
        game.info.maxLevel shouldBe 10
    }

    @Test
    fun `lit time falls from one second to half a second`() {
        (1..10).map(DigitSpanGame::litMillis) shouldBe
            listOf(1_000L, 944L, 888L, 833L, 777L, 722L, 666L, 611L, 555L, 500L)
        DigitSpanGame.GAP_MILLIS shouldBe 250L
    }

    @Test
    fun `levels from five draw both modes`() {
        (5..10).forEach { level ->
            val modes = (0L until 40L).map { seed -> game.generate(level, seed).mode }.toSet()

            modes shouldBe setOf(SpanMode.DIRECT, SpanMode.REVERSE)
        }
    }

    @Test
    fun `generate rejects a level outside the game`() {
        shouldThrow<IllegalArgumentException> { game.generate(level = 0, seed = 1L) }
        shouldThrow<IllegalArgumentException> { game.generate(level = 11, seed = 1L) }
        shouldThrow<IllegalArgumentException> { DigitSpanGame.litMillis(11) }
    }

    @Test
    fun `right answer wins`() {
        val reverse = firstReverse(level = 6)

        game.outcome(game.apply(params.initialState, SpanAnswer(answer))) shouldBe Outcome.Won
        game.outcome(game.apply(reverse.initialState, SpanAnswer(reverse.digits.reversed()))) shouldBe Outcome.Won
        DigitSpanGame.answerOf(reverse) shouldBe reverse.digits.reversed()
    }

    @Test
    fun `wrong answer loses`() {
        val end = game.apply(params.initialState, SpanAnswer(wrongAtTwo))

        game.outcome(end) shouldBe Outcome.Lost
        end.answer shouldBe wrongAtTwo
    }

    @Test
    fun `answer of the wrong length or after the end is rejected`() {
        val ended = game.apply(params.initialState, SpanAnswer(answer))

        shouldThrow<IllegalArgumentException> { game.apply(params.initialState, SpanAnswer(answer.dropLast(1))) }
        shouldThrow<IllegalArgumentException> { game.apply(params.initialState, SpanAnswer(answer + 1)) }
        shouldThrow<IllegalArgumentException> {
            game.apply(params.initialState, SpanAnswer(listOf(10) + answer.drop(1)))
        }
        shouldThrow<IllegalArgumentException> { game.apply(ended, SpanAnswer(answer)) }
    }

    @Test
    fun `record carries span and mode`() {
        val reverse = firstReverse(level = 7)
        val won = MatchSession(game, reverse, FakeClock())
        val lost = MatchSession(game, params, FakeClock())

        won.play(SpanAnswer(DigitSpanGame.answerOf(reverse)))
        lost.play(SpanAnswer(wrongAtTwo))

        won.record().result shouldBe MatchResult.Won
        won.record().metrics shouldBe mapOf("Dígitos" to 9, "Inverso" to 1, "Erro na posição" to 0)
        lost.record().result shouldBe MatchResult.Lost
        lost.record().metrics shouldBe mapOf("Dígitos" to 3, "Inverso" to 0, "Erro na posição" to 2)
    }
}
