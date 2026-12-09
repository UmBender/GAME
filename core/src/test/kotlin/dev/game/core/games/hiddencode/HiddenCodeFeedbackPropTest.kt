package dev.game.core.games.hiddencode

import dev.game.core.PropConfig
import io.kotest.matchers.ints.shouldBeGreaterThanOrEqual
import io.kotest.matchers.ints.shouldBeLessThanOrEqual
import io.kotest.matchers.shouldBe
import io.kotest.property.Arb
import io.kotest.property.arbitrary.bind
import io.kotest.property.arbitrary.flatMap
import io.kotest.property.arbitrary.int
import io.kotest.property.arbitrary.list
import io.kotest.property.checkAll
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Test

class HiddenCodeFeedbackPropTest {
    /** A secret and a guess of the same length (3 to 6) over a small alphabet (2 to 10). */
    private val codes: Arb<Pair<List<Int>, List<Int>>> =
        Arb
            .bind(Arb.int(3, 6), Arb.int(2, 10)) { length, alphabet -> length to alphabet }
            .flatMap { (length, alphabet) ->
                val code = Arb.list(Arb.int(0, alphabet - 1), length..length)
                Arb.bind(code, code) { secret, guess -> secret to guess }
            }

    @Test
    fun `exact plus misplaced never exceeds the length for any codes`() {
        runBlocking {
            checkAll(PropConfig.config(), codes) { (secret, guess) ->
                val result = feedback(secret, guess)

                result.exact shouldBeGreaterThanOrEqual 0
                result.misplaced shouldBeGreaterThanOrEqual 0
                result.exact + result.misplaced shouldBeLessThanOrEqual secret.size
            }
        }
    }

    @Test
    fun `all exact only when the guess equals the secret for any codes`() {
        runBlocking {
            checkAll(PropConfig.config(), codes) { (secret, guess) ->
                (feedback(secret, guess).exact == secret.size) shouldBe (guess == secret)
                feedback(secret, secret) shouldBe Feedback(exact = secret.size, misplaced = 0)
            }
        }
    }

    @Test
    fun `feedback is symmetric for any codes`() {
        runBlocking {
            checkAll(PropConfig.config(), codes) { (secret, guess) ->
                feedback(secret, guess) shouldBe feedback(guess, secret)
            }
        }
    }
}
