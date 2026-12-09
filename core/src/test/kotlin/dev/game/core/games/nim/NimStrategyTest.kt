package dev.game.core.games.nim

import dev.game.core.Rng
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

class NimStrategyTest {
    @Test
    fun `strategy zeroes the xor`() {
        // piles, the reply: the first pile, in order, that can zero the xor
        val cases =
            listOf(
                listOf(3, 4, 5) to NimMove(pile = 0, count = 2),
                listOf(1, 1, 2) to NimMove(pile = 2, count = 2),
                listOf(6, 5, 0) to NimMove(pile = 0, count = 1),
                listOf(1, 1, 1) to NimMove(pile = 0, count = 1),
                listOf(0, 0, 5) to NimMove(pile = 2, count = 5),
                listOf(7) to NimMove(pile = 0, count = 7),
                listOf(1, 6, 7, 3) to NimMove(pile = 1, count = 1),
                listOf(2, 9, 12) to NimMove(pile = 2, count = 1),
                listOf(31, 1, 1, 1, 1, 1) to NimMove(pile = 0, count = 30),
            )

        cases.forEach { (piles, reply) ->
            withClue("$piles") {
                val move = NimStrategy.reply(piles, Rng(1L))

                move shouldBe reply
                NimRules.nimSum(NimRules.after(piles, move)) shouldBe 0
            }
        }
    }

    @Test
    fun `strategy takes one from a drawn pile when the xor is zero`() {
        val piles = listOf(0, 4, 4)

        val moves = (0L until 50L).map { seed -> NimStrategy.reply(piles, Rng(seed)) }

        moves.map { it.count }.toSet() shouldBe setOf(1)
        moves.map { it.pile }.toSet() shouldBe setOf(1, 2)
        NimStrategy.reply(piles, Rng(9L)) shouldBe NimStrategy.reply(piles, Rng(9L))
    }

    @Test
    fun `strategy rejects empty piles`() {
        shouldThrow<IllegalArgumentException> { NimStrategy.reply(listOf(0, 0, 0), Rng(1L)) }
        shouldThrow<IllegalArgumentException> { NimStrategy.reply(emptyList(), Rng(1L)) }
    }
}
