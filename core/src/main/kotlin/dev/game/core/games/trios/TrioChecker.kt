package dev.game.core.games.trios

/** Three cards are a trio when each attribute is all the same or all different. */
object TrioChecker {
    fun isTrio(
        first: TrioCard,
        second: TrioCard,
        third: TrioCard,
    ): Boolean {
        val cards = listOf(first, second, third)
        return ATTRIBUTES.all { attribute -> cards.map(attribute).toSet().size != 2 }
    }

    private val ATTRIBUTES: List<(TrioCard) -> Any> =
        listOf({ it.shape }, { it.color }, { it.count }, { it.filling })
}
