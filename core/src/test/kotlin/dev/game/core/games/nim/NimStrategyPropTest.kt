package dev.game.core.games.nim

import dev.game.core.PropConfig
import dev.game.core.Rng
import io.kotest.matchers.shouldBe
import io.kotest.property.Arb
import io.kotest.property.arbitrary.filter
import io.kotest.property.arbitrary.int
import io.kotest.property.arbitrary.list
import io.kotest.property.arbitrary.long
import io.kotest.property.arbitrary.map
import io.kotest.property.checkAll
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Test

class NimStrategyPropTest {
    /** Up to six piles of up to 31 sticks, as in the levels of the game. */
    private val sticks = Arb.int(0, MAX_STICKS)

    private val nonzeroXor = Arb.list(sticks, 1..MAX_PILES).filter { NimRules.nimSum(it) != 0 }

    /** Positions with sticks whose xor is zero: the last pile balances the others. */
    private val zeroXor =
        Arb
            .list(sticks, 1 until MAX_PILES)
            .map { others -> others + NimRules.nimSum(others) }
            .filter { piles -> piles.any { it > 0 } }

    /** Takes 1 to all sticks of a non-empty pile, both drawn by [rng]. */
    private fun randomMove(
        piles: List<Int>,
        rng: Rng,
    ): NimMove {
        val nonEmpty = piles.indices.filter { piles[it] > 0 }
        val pile = nonEmpty[rng.nextInt(0, nonEmpty.size - 1)]
        return NimMove(pile, rng.nextInt(1, piles[pile]))
    }

    @Test
    fun `reply from a nonzero xor leaves xor zero for any piles`() {
        runBlocking {
            checkAll(PropConfig.config(), nonzeroXor, Arb.long()) { piles, seed ->
                val move = NimStrategy.reply(piles, Rng(seed))

                NimRules.isValid(piles, move) shouldBe true
                NimRules.nimSum(NimRules.after(piles, move)) shouldBe 0
            }
        }
    }

    @Test
    fun `app never loses to a random player starting from xor zero for any piles`() {
        runBlocking {
            checkAll(PropConfig.config(), zeroXor, Arb.long(), Arb.long()) { start, playerSeed, appSeed ->
                val player = Rng(playerSeed)
                val app = Rng(appSeed)
                var piles = start
                var appTookLast = false

                while (piles.any { it > 0 }) {
                    piles = NimRules.after(piles, randomMove(piles, player))
                    if (piles.all { it == 0 }) break
                    piles = NimRules.after(piles, NimStrategy.reply(piles, app))
                    appTookLast = piles.all { it == 0 }
                }

                appTookLast shouldBe true
            }
        }
    }

    private companion object {
        const val MAX_STICKS = 31
        const val MAX_PILES = 6
    }
}
