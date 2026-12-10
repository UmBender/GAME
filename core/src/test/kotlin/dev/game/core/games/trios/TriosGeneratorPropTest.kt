package dev.game.core.games.trios

import dev.game.core.PropConfig
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe
import io.kotest.property.Arb
import io.kotest.property.arbitrary.int
import io.kotest.property.arbitrary.list
import io.kotest.property.arbitrary.long
import io.kotest.property.checkAll
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Test

class TriosGeneratorPropTest {
    private val game = TriosGame()
    private val levels = Arb.int(1, 4)

    /** Every trio on the table, as sets of positions. */
    private fun triosOn(table: List<TrioCard>): List<Set<Int>> =
        buildList {
            for (i in table.indices) {
                for (j in i + 1 until table.size) {
                    for (k in j + 1 until table.size) {
                        if (TrioChecker.isTrio(table[i], table[j], table[k])) add(setOf(i, j, k))
                    }
                }
            }
        }

    @Test
    fun `deck holds every card once for any seed and level`() {
        runBlocking {
            checkAll(PropConfig.config(), Arb.long(), levels) { seed, level ->
                val rules = TriosGame.levelRules(level)
                val size = if (level == 1) 27 else 81
                val deck = TriosDealer.deck(rules.attributes)

                val deal = game.generate(level, seed).initialState.deal

                deck.toSet() shouldHaveSize size
                deck shouldHaveSize size
                deal.table shouldHaveSize if (level == 1) 9 else 12
                (deal.table + deal.pile) shouldContainExactlyInAnyOrder deck
                if (level == 1) deck.all { it.filling == TrioFilling.SOLID } shouldBe true
            }
        }
    }

    @Test
    fun `same seed yields same table for any seed and level`() {
        runBlocking {
            checkAll(PropConfig.config(), Arb.long(), levels) { seed, level ->
                game.generate(level, seed).initialState shouldBe TriosGame().generate(level, seed).initialState
            }
        }
    }

    @Test
    fun `table always holds a trio after any found trios for any seed and level`() {
        runBlocking {
            // More found trios than the 23 that empty the largest pile, so refills are covered.
            checkAll(
                PropConfig.config(),
                Arb.long(),
                levels,
                Arb.list(Arb.int(0, 1_000), 0..40),
            ) { seed, level, picks ->
                val rules = TriosGame.levelRules(level)
                var deal = TriosDealer.deal(level, seed)
                triosOn(deal.table).isNotEmpty() shouldBe true

                picks.forEachIndexed { exchange, pick ->
                    val trios = triosOn(deal.table)
                    val positions = trios[pick % trios.size]
                    val next = TriosDealer.replace(level, seed, deal, positions, exchange)

                    next.table shouldHaveSize rules.tableSize
                    next.table.toSet() shouldHaveSize rules.tableSize
                    deal.table.indices
                        .filter { it !in positions }
                        .forEach { next.table[it] shouldBe deal.table[it] }
                    next.pile.toSet() shouldHaveSize next.pile.size
                    next.pile.none { it in next.table } shouldBe true
                    triosOn(next.table).isNotEmpty() shouldBe true
                    deal = next
                }
            }
        }
    }
}
