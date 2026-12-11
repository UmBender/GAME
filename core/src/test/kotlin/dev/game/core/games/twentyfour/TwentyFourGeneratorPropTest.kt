package dev.game.core.games.twentyfour

import dev.game.core.PropConfig
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.ints.shouldBeInRange
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.property.Arb
import io.kotest.property.arbitrary.int
import io.kotest.property.arbitrary.long
import io.kotest.property.checkAll
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Test

class TwentyFourGeneratorPropTest {
    private val game = TwentyFourGame()
    private val levels = Arb.int(1, game.info.maxLevel)
    private val rounds = Arb.int(0, 14)
    private val noDivision = setOf(Operator.ADD, Operator.SUBTRACT, Operator.MULTIPLY)
    private val maxNumbers = listOf(6, 9, 9, 13, 13)

    @Test
    fun `numbers fit the level range for any seed level and round`() {
        runBlocking {
            checkAll(PropConfig.config(), Arb.long(), levels, rounds) { seed, level, round ->
                val numbers = TwentyFourGame.roundAt(level, seed, round)

                numbers shouldHaveSize 4
                numbers.forEach { it shouldBeInRange (1..maxNumbers[level - 1]) }
            }
        }
    }

    @Test
    fun `every round has a solution meeting the level rule for any seed level and round`() {
        runBlocking {
            checkAll(PropConfig.config(), Arb.long(), levels, rounds) { seed, level, round ->
                val numbers = TwentyFourGame.roundAt(level, seed, round)
                val operators = if (level <= 2) noDivision else Operator.entries.toSet()

                val steps = TwentyFourSolver.solve(numbers, operators).shouldNotBeNull()

                steps.all { it.operator in operators } shouldBe true
                replay(numbers, steps) shouldBe listOf(Fraction.of(24))
                if (level == 5) reachesInIntegers(numbers.map { it.toLong() }) shouldBe false
            }
        }
    }

    @Test
    fun `same seed yields same round for any seed level and round`() {
        runBlocking {
            checkAll(PropConfig.config(), Arb.long(), levels, rounds) { seed, level, round ->
                TwentyFourGame.roundAt(level, seed, round) shouldBe TwentyFourGame.roundAt(level, seed, round)
                game.generate(level, seed) shouldBe game.generate(level, seed)
            }
        }
    }

    @Test
    fun `the canonical solution solves the round in the game`() {
        runBlocking {
            checkAll(PropConfig.config(), Arb.long(), levels) { seed, level ->
                var state = game.generate(level, seed).initialState
                state.numbers shouldBe TwentyFourGame.roundAt(level, seed, 0)

                TwentyFourSolver.solve(state.numbers).shouldNotBeNull().forEach {
                    state = game.apply(state, TwentyFourAction.Combine(it, atMillis = 0L))
                }

                state.solved shouldBe 1
                state.numbers shouldBe TwentyFourGame.roundAt(level, seed, 1)
            }
        }
    }

    /** A brute force of its own, with exact divisions only: can [cards] reach 24 without a fraction? */
    private fun reachesInIntegers(cards: List<Long>): Boolean {
        if (cards.size == 1) return cards[0] == 24L
        return cards.indices.any { i ->
            cards.indices.any { j ->
                i != j &&
                    results(cards[i], cards[j]).any { result ->
                        reachesInIntegers(cards.filterIndexed { k, _ -> k != i && k != j } + result)
                    }
            }
        }
    }

    private fun results(
        a: Long,
        b: Long,
    ): List<Long> = listOfNotNull(a + b, a - b, a * b, if (b != 0L && a % b == 0L) a / b else null)
}
