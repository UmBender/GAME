package dev.game.core.games.pairs

import dev.game.core.game.GameParams
import dev.game.core.grid.Cell

/** One row of the level table: the board, how long it shows and the mistakes it forgives. */
data class PairsLevel(
    val pairs: Int,
    val rows: Int,
    val cols: Int,
    val peekMillis: Long,
    val allowedMistakes: Int,
)

/** The symbols of [cards], row by row on the board of [level]; each appears twice. */
data class PairsParams(
    override val level: Int,
    override val seed: Long,
    val cards: List<Int>,
) : GameParams<PairsState> {
    override val initialState: PairsState
        get() = TODO()
}

/**
 * A match: the [cards], the [matched] cells that stay open and the cells
 * [faceUp] in the current turn; two of those are a wrong pair waiting to
 * flip back. [flips] counts the cards the player turned.
 */
data class PairsState(
    val rows: Int,
    val cols: Int,
    val cards: List<Int>,
    val peekMillis: Long,
    val allowedMistakes: Int,
    val matched: Set<Cell> = emptySet(),
    val faceUp: List<Cell> = emptyList(),
    val mistakes: Int = 0,
    val flips: Int = 0,
    val gaveUp: Boolean = false,
) {
    /** The symbol of the card at [cell]. */
    fun symbolAt(cell: Cell): Int = TODO()
}

/** What happens in a match. */
sealed interface PairsAction {
    /** The player turns the card at [cell] up. */
    data class Flip(
        val cell: Cell,
    ) : PairsAction

    /** The wrong pair turns down again, [HiddenPairsGame.FLIP_BACK_MILLIS] after it showed. */
    data object FlipBack : PairsAction

    /** "Desistir". */
    data object GiveUp : PairsAction
}
