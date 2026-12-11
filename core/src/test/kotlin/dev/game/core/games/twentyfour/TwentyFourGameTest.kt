package dev.game.core.games.twentyfour

import dev.game.core.game.Category
import dev.game.core.game.Outcome
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

class TwentyFourGameTest {
    private val game = TwentyFourGame()

    /** A first round of `4 6 1 1`, so that the moves are known. */
    private val known =
        TwentyFourState(
            level = 1,
            seed = SEED,
            rounds = 5,
            numbers = listOf(4, 6, 1, 1),
            cards = cards(4, 6, 1, 1),
        )

    private fun cards(vararg numbers: Int) = numbers.map { Fraction.of(it.toLong()) }

    private fun TwentyFourState.play(
        first: Int,
        operator: Operator,
        second: Int,
        atMillis: Long = 0L,
    ) = game.apply(this, TwentyFourAction.Combine(Combination(first, operator, second), atMillis))

    /** The state after solving the current round, ending at [atMillis]. */
    private fun TwentyFourState.solve(atMillis: Long = 0L) =
        TwentyFourSolver.solve(numbers).shouldNotBeNull().fold(this) { state, step ->
            game.apply(state, TwentyFourAction.Combine(step, atMillis))
        }

    private fun TwentyFourState.skip(atMillis: Long = 0L) = game.apply(this, TwentyFourAction.Skip(atMillis))

    private fun start(rounds: Int) = game.generate(1, SEED, mapOf(TwentyFourGame.ROUNDS to rounds)).initialState

    /** A whole match of [rounds] with [solved] rounds right and the others skipped. */
    private fun match(
        rounds: Int,
        solved: Int,
    ): TwentyFourState {
        var state = start(rounds)
        repeat(rounds) {
            game.outcome(state) shouldBe Outcome.Playing
            state = if (it < solved) state.solve() else state.skip()
        }
        return state
    }

    @Test
    fun `info describes the game and its rounds option`() {
        game.info.id shouldBe "twenty_four"
        game.info.name shouldBe "Jogo do 24"
        game.info.category shouldBe Category.LOGIC
        game.info.maxLevel shouldBe 5
        val option = game.info.options.single()
        option.id shouldBe TwentyFourGame.ROUNDS
        option.values shouldBe listOf(5, 10, 15)
        option.exposed shouldBe true
        (1..5).map(option.fromLevel) shouldBe List(5) { 5 }
    }

    @Test
    fun `generate rejects a level outside the game`() {
        shouldThrow<IllegalArgumentException> { game.generate(0, SEED) }
        shouldThrow<IllegalArgumentException> { game.generate(6, SEED) }
    }

    @Test
    fun `combining two cards leaves their result`() {
        known.play(1, Operator.SUBTRACT, 0).cards shouldBe cards(2, 1, 1)
        known.play(0, Operator.MULTIPLY, 2).cards shouldBe cards(4, 6, 1)
        known.play(3, Operator.ADD, 1).cards shouldBe cards(4, 1, 7)
        shouldThrow<IllegalArgumentException> { known.play(0, Operator.ADD, 0) }
        shouldThrow<IllegalArgumentException> { known.play(0, Operator.ADD, 4) }
    }

    @Test
    fun `dividing by zero leaves the state unchanged`() {
        val withZero = known.play(2, Operator.SUBTRACT, 3)
        withZero.cards shouldBe cards(4, 6, 0)

        withZero.play(0, Operator.DIVIDE, 2) shouldBe withZero
    }

    @Test
    fun `undo and restart bring cards back`() {
        val one = known.play(0, Operator.ADD, 1)
        val two = one.play(0, Operator.ADD, 1)

        game.apply(two, TwentyFourAction.Undo) shouldBe one
        game.apply(two, TwentyFourAction.Restart) shouldBe known
        game.apply(known, TwentyFourAction.Undo) shouldBe known
    }

    @Test
    fun `last card of twenty four solves the round`() {
        val next =
            known
                .play(0, Operator.MULTIPLY, 1)
                .play(0, Operator.MULTIPLY, 1)
                .play(0, Operator.MULTIPLY, 1)

        next.solved shouldBe 1
        next.round shouldBe 1
        next.numbers shouldBe TwentyFourGame.roundAt(1, SEED, 1)
        next.cards shouldBe next.numbers.map { Fraction.of(it.toLong()) }
        game.apply(next, TwentyFourAction.Undo) shouldBe next
    }

    @Test
    fun `last card not twenty four is marked wrong`() {
        val last =
            known
                .play(0, Operator.ADD, 1)
                .play(0, Operator.ADD, 1)
                .play(0, Operator.ADD, 1)

        last.cards shouldBe cards(12)
        last.wrong shouldBe true
        last.round shouldBe 0
        game.outcome(last) shouldBe Outcome.Playing
        game.apply(last, TwentyFourAction.Undo).wrong shouldBe false
        game.apply(last, TwentyFourAction.Restart) shouldBe known
    }

    @Test
    fun `skip moves on unsolved`() {
        val next = known.play(0, Operator.ADD, 1).skip()

        next.skipped shouldBe 1
        next.solved shouldBe 0
        next.round shouldBe 1
        next.numbers shouldBe TwentyFourGame.roundAt(1, SEED, 1)
        next.cards shouldBe next.numbers.map { Fraction.of(it.toLong()) }
    }

    @Test
    fun `giving up loses`() {
        game.outcome(game.apply(known, TwentyFourAction.GiveUp)) shouldBe Outcome.Lost
    }

    @Test
    fun `action after the end is rejected`() {
        val over = game.apply(known, TwentyFourAction.GiveUp)
        val played = match(rounds = 5, solved = 5)

        shouldThrow<IllegalArgumentException> { over.skip() }
        shouldThrow<IllegalArgumentException> { game.apply(played, TwentyFourAction.Restart) }
    }

    @Test
    fun `rounds option sets the number of rounds`() {
        for (rounds in listOf(5, 10, 15)) {
            start(rounds).rounds shouldBe rounds
            match(rounds, solved = rounds).round shouldBe rounds
        }
        game.generate(1, SEED).rounds shouldBe 5
    }

    @Test
    fun `solving eighty percent wins`() {
        for ((rounds, target) in listOf(5 to 4, 10 to 8, 15 to 12)) {
            start(rounds).target shouldBe target
            game.outcome(match(rounds, solved = target)) shouldBe Outcome.Won
        }
    }

    @Test
    fun `solving fewer loses`() {
        for ((rounds, target) in listOf(5 to 4, 10 to 8, 15 to 12)) {
            game.outcome(match(rounds, solved = target - 1)) shouldBe Outcome.Lost
        }
    }

    @Test
    fun `record carries solved skipped and mean time`() {
        // Solved in 1000 ms, skipped after 4000 ms more, solved in 2000 ms.
        val state = start(5).solve(atMillis = 1_000L).skip(atMillis = 5_000L).solve(atMillis = 7_000L)

        game.metrics(state) shouldBe mapOf("Acertos" to 2, "Pulos" to 1, "Média (ms)" to 1_500)
        game.metrics(start(5)) shouldBe mapOf("Acertos" to 0, "Pulos" to 0, "Média (ms)" to 0)
    }

    private companion object {
        const val SEED = 24L
    }
}
