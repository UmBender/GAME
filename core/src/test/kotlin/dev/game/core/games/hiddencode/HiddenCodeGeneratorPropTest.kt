package dev.game.core.games.hiddencode

import dev.game.core.PropConfig
import dev.game.core.game.Outcome
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.ints.shouldBeInRange
import io.kotest.matchers.shouldBe
import io.kotest.property.Arb
import io.kotest.property.arbitrary.int
import io.kotest.property.arbitrary.long
import io.kotest.property.checkAll
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Test

class HiddenCodeGeneratorPropTest {
    private val game = HiddenCodeGame()
    private val levels = Arb.int(1, game.info.maxLevel)

    @Test
    fun `secret has the level length and symbols for any seed and level`() {
        runBlocking {
            checkAll(PropConfig.config(), Arb.long(), levels) { seed, level ->
                val params = game.generate(level, seed)
                val rules = HiddenCodeGame.rulesFor(level)

                params.rules shouldBe rules
                params.secret shouldHaveSize rules.length
                params.secret.forEach { it shouldBeInRange (0 until rules.alphabet) }
                params.initialState shouldBe HiddenCodeState(params.secret, rules)
                params.initialState.guessesLeft shouldBe HiddenCodeGame.MAX_GUESSES
                game.outcome(params.initialState) shouldBe Outcome.Playing
            }
        }
    }

    @Test
    fun `secret has no repeated symbol when the level forbids it for any seed`() {
        val noRepeats = (1..game.info.maxLevel).filter { !HiddenCodeGame.rulesFor(it).repeats }
        runBlocking {
            checkAll(PropConfig.config(), Arb.long(), Arb.int(0, noRepeats.size - 1)) { seed, index ->
                val secret = game.generate(noRepeats[index], seed).secret

                secret.distinct() shouldBe secret
            }
        }
    }

    @Test
    fun `same seed yields same params for any seed and level`() {
        runBlocking {
            checkAll(PropConfig.config(), Arb.long(), levels) { seed, level ->
                game.generate(level, seed) shouldBe game.generate(level, seed)
            }
        }
    }

    @Test
    fun `guessing the secret wins at once for any seed and level`() {
        runBlocking {
            checkAll(PropConfig.config(), Arb.long(), levels) { seed, level ->
                val params = game.generate(level, seed)

                val end = game.apply(params.initialState, HiddenCodeGuess(params.secret))

                game.outcome(end) shouldBe Outcome.Won
                end.guessesUsed shouldBe 1
            }
        }
    }
}
