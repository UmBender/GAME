package dev.game.core.games.trios

import dev.game.core.game.Category
import dev.game.core.game.Outcome
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import org.junit.jupiter.api.Test

class TriosGameTest {
    private val game = TriosGame()

    private fun start(
        level: Int = 1,
        minutes: Int = 1,
    ): TriosState = game.generate(level, 7L, mapOf(TriosGame.MINUTES to minutes)).initialState

    /** The first three positions of the table that are, or are not, a trio. */
    private fun positions(
        state: TriosState,
        trio: Boolean,
    ): List<Int> {
        val table = state.deal.table
        for (i in table.indices) {
            for (j in i + 1 until table.size) {
                for (k in j + 1 until table.size) {
                    if (TrioChecker.isTrio(table[i], table[j], table[k]) == trio) return listOf(i, j, k)
                }
            }
        }
        error("no such positions")
    }

    private fun TriosState.pick(
        positions: List<Int>,
        atMillis: Long,
    ): TriosState = positions.fold(this) { state, index -> game.apply(state, TriosAction.Pick(index, atMillis)) }

    private fun TriosState.find(atMillis: Long = 1_000L): TriosState = pick(positions(this, trio = true), atMillis)

    private fun TriosState.miss(atMillis: Long = 1_000L): TriosState = pick(positions(this, trio = false), atMillis)

    private fun TriosState.times(
        count: Int,
        step: TriosState.() -> TriosState,
    ): TriosState = (1..count).fold(this) { state, _ -> state.step() }

    private fun TriosState.timeUp(): TriosState = game.apply(this, TriosAction.Tick(roundMillis))

    @Test
    fun `trios is a logic game of four levels with a visible minutes option`() {
        game.info.id shouldBe "trios"
        game.info.name shouldBe "Trincas"
        game.info.category shouldBe Category.LOGIC
        game.info.maxLevel shouldBe 4
        val option = game.info.options.single()
        option.id shouldBe "minutes"
        option.values shouldBe listOf(1, 2, 3)
        option.exposed shouldBe true
        (1..4).map(option.fromLevel) shouldBe listOf(1, 1, 1, 1)
        (1..4).map { TriosGame.levelRules(it) } shouldBe
            listOf(TriosLevel(3, 9, 4), TriosLevel(4, 12, 3), TriosLevel(4, 12, 4), TriosLevel(4, 12, 5))
    }

    @Test
    fun `generate rejects a level outside the game`() {
        shouldThrow<IllegalArgumentException> { game.generate(0, 1L) }
        shouldThrow<IllegalArgumentException> { game.generate(5, 1L) }
    }

    @Test
    fun `found trio is replaced from the deck`() {
        val state = start()
        val trio = positions(state, trio = true)

        val after = state.pick(trio, atMillis = 2_000L)

        after.found shouldBe 1
        after.mistakes shouldBe 0
        after.selected.shouldBeEmpty()
        after.deal shouldBe TriosDealer.replace(1, 7L, state.deal, trio.toSet(), exchange = 0)
        trio.forEach { after.deal.table[it] shouldNotBe state.deal.table[it] }
    }

    @Test
    fun `picking a selected card unselects it`() {
        val once = game.apply(start(), TriosAction.Pick(2, 10L))

        val twice = game.apply(once, TriosAction.Pick(2, 20L))

        once.selected shouldBe setOf(2)
        twice.selected.shouldBeEmpty()
    }

    @Test
    fun `wrong pick counts a mistake`() {
        val state = start()

        val after = state.miss()

        after.mistakes shouldBe 1
        after.found shouldBe 0
        after.selected.shouldBeEmpty()
        after.deal shouldBe state.deal
    }

    @Test
    fun `minutes option sets the round and the target`() {
        val long = start(level = 4, minutes = 3)

        long.roundMillis shouldBe 180_000L
        long.target shouldBe 15
        start(level = 2).target shouldBe 3
        game.outcome(game.apply(long, TriosAction.Tick(179_999L))) shouldBe Outcome.Playing
        game.outcome(game.apply(long, TriosAction.Tick(180_000L))) shouldNotBe Outcome.Playing
    }

    @Test
    fun `reaching the target with few mistakes wins`() {
        val played = start().times(4) { find() }.times(2) { miss() }

        game.outcome(played) shouldBe Outcome.Playing
        game.outcome(played.timeUp()) shouldBe Outcome.Won
        game.outcome(start().times(3) { find() }.timeUp()) shouldBe Outcome.Lost
    }

    @Test
    fun `too many mistakes lose`() {
        val played = start().times(5) { find() }.times(3) { miss() }

        game.outcome(played.timeUp()) shouldBe Outcome.Lost
    }

    @Test
    fun `action after the end is ignored`() {
        val state = start()
        val trio = positions(state, trio = true)

        val late = state.pick(trio, atMillis = 60_000L)
        val later = game.apply(late, TriosAction.GiveUp(70_000L))

        late.found shouldBe 0
        late.selected.shouldBeEmpty()
        later shouldBe late
    }

    @Test
    fun `giving up loses`() {
        val played = start().times(4) { find() }

        val gone = game.apply(played, TriosAction.GiveUp(5_000L))

        game.outcome(gone) shouldBe Outcome.Lost
    }

    @Test
    fun `record carries found mistakes and mean time`() {
        val played =
            start()
                .find(2_000L)
                .miss(3_000L)
                .find(9_000L)
                .timeUp()

        game.metrics(played) shouldBe mapOf("Acertos" to 2, "Erros" to 1, "Média (ms)" to 4_500)
        game.metrics(start()) shouldBe mapOf("Acertos" to 0, "Erros" to 0, "Média (ms)" to 0)
    }
}
