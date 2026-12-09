package dev.game.core.games.nim

import io.kotest.assertions.throwables.shouldThrow
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

class NimRulesTest {
    private val piles = listOf(3, 0, 5)

    @Test
    fun `valid move takes one to all sticks of a pile`() {
        // move, piles after it
        val cases =
            listOf(
                NimMove(pile = 0, count = 1) to listOf(2, 0, 5),
                NimMove(pile = 0, count = 3) to listOf(0, 0, 5),
                NimMove(pile = 2, count = 2) to listOf(3, 0, 3),
                NimMove(pile = 2, count = 5) to listOf(3, 0, 0),
            )

        cases.forEach { (move, after) ->
            withClue("$piles $move") {
                NimRules.isValid(piles, move) shouldBe true
                NimRules.after(piles, move) shouldBe after
            }
        }
    }

    @Test
    fun `move outside the piles or the sticks is invalid`() {
        val invalid =
            listOf(
                NimMove(pile = 0, count = 0),
                NimMove(pile = 0, count = 4),
                NimMove(pile = 0, count = -1),
                NimMove(pile = 1, count = 1),
                NimMove(pile = 3, count = 1),
                NimMove(pile = -1, count = 1),
            )

        invalid.forEach { move ->
            withClue("$piles $move") {
                NimRules.isValid(piles, move) shouldBe false
                shouldThrow<IllegalArgumentException> { NimRules.after(piles, move) }
            }
        }
    }

    @Test
    fun `nim sum is the xor of the piles`() {
        NimRules.nimSum(listOf(3, 4, 5)) shouldBe 2
        NimRules.nimSum(listOf(1, 2, 3)) shouldBe 0
        NimRules.nimSum(listOf(7)) shouldBe 7
        NimRules.nimSum(listOf(0, 0, 0)) shouldBe 0
        NimRules.nimSum(listOf(31, 16, 8, 4, 2, 1)) shouldBe 0
    }
}
