package dev.game.core.games.trios

import dev.game.core.Rng

/** The cards on the [table] and the ones still to be drawn, next first ([pile]). */
data class Deal(
    val table: List<TrioCard>,
    val pile: List<TrioCard>,
)

/** Deals the cards of a match; the table it leaves always holds a trio. */
object TriosDealer {
    /** Every card with [attributes] attributes, once; with 3 of them all cards are solid. */
    fun deck(attributes: Int): List<TrioCard> {
        val fillings = if (attributes == ALL_ATTRIBUTES) TrioFilling.entries else listOf(TrioFilling.SOLID)
        return TrioShape.entries.flatMap { shape ->
            TrioColor.entries.flatMap { color ->
                (1..TRIO_SIZE).flatMap { count -> fillings.map { TrioCard(shape, color, count, it) } }
            }
        }
    }

    /** The first table and pile of the match at [level] from [seed]. */
    fun deal(
        level: Int,
        seed: Long,
    ): Deal {
        val rules = TriosGame.levelRules(level)
        val deck = deck(rules.attributes)
        val rng = Rng(seed)
        val shuffled = rng.shuffled(deck)
        val table = shuffled.take(rules.tableSize).toMutableList()
        val pile = shuffled.drop(rules.tableSize).toMutableList()
        ensureTrio(deck, table, pile, last = table.lastIndex, rng)
        return Deal(table, pile)
    }

    /**
     * [deal] after the trio at [positions] was found: new cards take their
     * places. [exchange] is the number (from 0) of this replacement.
     */
    fun replace(
        level: Int,
        seed: Long,
        deal: Deal,
        positions: Set<Int>,
        exchange: Int,
    ): Deal {
        val deck = deck(TriosGame.levelRules(level).attributes)
        val rng = Rng(Rng(seed).nextLong() + exchange)
        val table = deal.table.toMutableList()
        val pile = deal.pile.toMutableList()
        if (pile.size < TRIO_SIZE) {
            val staying = table.filterIndexed { index, _ -> index !in positions }
            pile += rng.shuffled(deck - staying.toSet() - pile.toSet())
        }
        val places = positions.sorted()
        places.forEach { table[it] = pile.removeAt(0) }
        ensureTrio(deck, table, pile, last = places.last(), rng)
        return Deal(table, pile)
    }

    /**
     * No luck: when [table] holds no trio, the card at [last] trades places with
     * the first card of [pile] that makes one. The discarded cards join the pile
     * if none there does; the third card of a pair on the table is among them.
     */
    private fun ensureTrio(
        deck: List<TrioCard>,
        table: MutableList<TrioCard>,
        pile: MutableList<TrioCard>,
        last: Int,
        rng: Rng,
    ) {
        if (holdsTrio(table)) return
        val others = table.filterIndexed { index, _ -> index != last }
        val makesTrio = { card: TrioCard -> holdsTrio(others + card) }
        if (pile.none(makesTrio)) pile += rng.shuffled(deck - table.toSet() - pile.toSet())
        val index = pile.indexOfFirst(makesTrio)
        table[last] = pile[index].also { pile[index] = table[last] }
    }

    private fun holdsTrio(cards: List<TrioCard>): Boolean =
        cards.indices.any { i ->
            (i + 1 until cards.size).any { j ->
                (j + 1 until cards.size).any { TrioChecker.isTrio(cards[i], cards[j], cards[it]) }
            }
        }

    /** A Fisher–Yates shuffle of [cards]. */
    private fun Rng.shuffled(cards: List<TrioCard>): List<TrioCard> {
        val shuffled = cards.toMutableList()
        for (index in 0 until shuffled.lastIndex) {
            val other = nextInt(index, shuffled.lastIndex)
            shuffled[index] = shuffled[other].also { shuffled[other] = shuffled[index] }
        }
        return shuffled
    }

    private const val ALL_ATTRIBUTES = 4
    private const val TRIO_SIZE = 3
}
