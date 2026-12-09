package dev.game.core.games.hiddencode

import dev.game.core.FakeClock
import dev.game.core.game.Category
import dev.game.core.game.MatchResult
import dev.game.core.game.MatchSession
import dev.game.core.game.Outcome
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

class HiddenCodeGameTest {
    private val game = HiddenCodeGame()

    /** Level 1: three of six symbols, no repeats. */
    private val params = game.generate(level = 1, seed = 42L)
    private val secret = params.secret

    /** Never the level-1 secret, which has no repeated symbol. */
    private val allFirst = List(secret.size) { secret.first() }

    private fun play(
        vararg guesses: List<Int>,
        state: HiddenCodeState = params.initialState,
    ): HiddenCodeState = guesses.fold(state) { current, guess -> game.apply(current, HiddenCodeGuess(guess)) }

    @Test
    fun `game is a memory game named hidden code`() {
        game.info.id shouldBe "hidden-code"
        game.info.name shouldBe "Senha oculta"
        game.info.category shouldBe Category.MEMORY
        game.info.maxLevel shouldBe 8
    }

    @Test
    fun `levels go from three of six without repeats to six of ten with repeats`() {
        val table = (1..game.info.maxLevel).map(HiddenCodeGame::rulesFor)

        table shouldBe
            listOf(
                CodeRules(length = 3, alphabet = 6, repeats = false),
                CodeRules(length = 4, alphabet = 6, repeats = false),
                CodeRules(length = 4, alphabet = 6, repeats = true),
                CodeRules(length = 4, alphabet = 8, repeats = true),
                CodeRules(length = 5, alphabet = 8, repeats = false),
                CodeRules(length = 5, alphabet = 8, repeats = true),
                CodeRules(length = 5, alphabet = 10, repeats = true),
                CodeRules(length = 6, alphabet = 10, repeats = true),
            )
        HiddenCodeGame.MAX_GUESSES shouldBe 10
    }

    @Test
    fun `levels with repeats can draw a repeated symbol`() {
        val secrets = (0L until 50L).map { seed -> game.generate(level = 8, seed = seed).secret }

        secrets.any { it.distinct().size < it.size } shouldBe true
    }

    @Test
    fun `generate rejects a level outside the game`() {
        shouldThrow<IllegalArgumentException> { game.generate(level = 0, seed = 1L) }
        shouldThrow<IllegalArgumentException> { game.generate(level = 9, seed = 1L) }
        shouldThrow<IllegalArgumentException> { HiddenCodeGame.rulesFor(9) }
    }

    @Test
    fun `guessing the secret wins`() {
        val end = play(allFirst, secret)

        game.outcome(end) shouldBe Outcome.Won
        end.last shouldBe LastGuess(secret, Feedback(exact = 3, misplaced = 0))
        end.guessesUsed shouldBe 2
    }

    @Test
    fun `wrong guess keeps playing with its feedback`() {
        val guess = secret.reversed()

        val state = play(guess)

        game.outcome(state) shouldBe Outcome.Playing
        state.last shouldBe LastGuess(guess, Feedback(exact = 1, misplaced = 2))
        state.guessesUsed shouldBe 1
        state.guessesLeft shouldBe 9
    }

    @Test
    fun `state keeps only the last guess`() {
        val first = secret.reversed()

        val state = play(first, allFirst)

        state shouldBe
            HiddenCodeState(
                secret = secret,
                rules = params.rules,
                guessesUsed = 2,
                last = LastGuess(allFirst, Feedback(exact = 1, misplaced = 0)),
            )
    }

    @Test
    fun `tenth wrong guess loses`() {
        val nine = play(*Array(9) { allFirst })
        game.outcome(nine) shouldBe Outcome.Playing
        nine.guessesLeft shouldBe 1

        val ten = play(allFirst, state = nine)

        game.outcome(ten) shouldBe Outcome.Lost
        ten.guessesLeft shouldBe 0
    }

    @Test
    fun `guess with the wrong length or an unknown symbol is rejected`() {
        shouldThrow<IllegalArgumentException> { play(secret + secret.first()) }
        shouldThrow<IllegalArgumentException> { play(secret.drop(1)) }
        shouldThrow<IllegalArgumentException> { play(listOf(0, 1, 6)) }
        shouldThrow<IllegalArgumentException> { play(listOf(-1, 1, 2)) }
    }

    @Test
    fun `guess after the match ended is rejected`() {
        val won = play(secret)
        val lost = play(*Array(10) { allFirst })

        shouldThrow<IllegalArgumentException> { play(secret, state = won) }
        shouldThrow<IllegalArgumentException> { play(secret, state = lost) }
    }

    @Test
    fun `record carries guesses`() {
        val clock = FakeClock()
        val session = MatchSession(game, params, clock)

        session.play(HiddenCodeGuess(allFirst))
        session.play(HiddenCodeGuess(secret.reversed()))
        clock.advance(30_000L)
        session.play(HiddenCodeGuess(secret))

        val record = session.record()
        record.result shouldBe MatchResult.Won
        record.durationMillis shouldBe 30_000L
        record.metrics shouldBe mapOf("Palpites" to 3, "Casas" to 3, "Símbolos" to 6)
    }
}
