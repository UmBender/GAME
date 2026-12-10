package dev.game.core.games.trios

/** The cards on the [table] and the ones still to be drawn, next first ([pile]). */
data class Deal(
    val table: List<TrioCard>,
    val pile: List<TrioCard>,
)

/** Deals the cards of a match; the table it leaves always holds a trio. */
object TriosDealer {
    /** Every card with [attributes] attributes, once; with 3 of them all cards are solid. */
    fun deck(attributes: Int): List<TrioCard> = TODO()

    /** The first table and pile of the match at [level] from [seed]. */
    fun deal(
        level: Int,
        seed: Long,
    ): Deal = TODO()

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
    ): Deal = TODO()
}
