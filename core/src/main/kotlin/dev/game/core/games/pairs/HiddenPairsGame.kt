package dev.game.core.games.pairs

import dev.game.core.Rng
import dev.game.core.game.Category
import dev.game.core.game.Game
import dev.game.core.game.GameInfo
import dev.game.core.game.GameOption
import dev.game.core.game.Outcome
import dev.game.core.grid.Cell

/** Hidden pairs: every card shows for a while, then the pairs are found from memory (T31). */
class HiddenPairsGame : Game<PairsParams, PairsState, PairsAction> {
    override val info: GameInfo =
        GameInfo(
            "hidden_pairs",
            "Pares ocultos",
            Category.MEMORY,
            maxLevel = LEVELS.size,
            options =
                listOf(
                    GameOption(
                        id = "pairs",
                        label = "Pares",
                        values = LEVELS.map { it.pairs },
                        fromLevel = { levelRow(it).pairs },
                    ),
                ),
        )

    /** Two of each symbol, shuffled over the board with a Fisher–Yates shuffle of the seed. */
    override fun generate(
        level: Int,
        seed: Long,
    ): PairsParams {
        val cards = MutableList(levelRow(level).pairs * 2) { it / 2 }
        val rng = Rng(seed)
        for (index in cards.lastIndex downTo 1) {
            val other = rng.nextInt(0, index)
            cards[index] = cards[other].also { cards[other] = cards[index] }
        }
        return PairsParams(level, seed, cards)
    }

    override fun apply(
        state: PairsState,
        action: PairsAction,
    ): PairsState {
        require(outcome(state) == Outcome.Playing) { "the match is over" }
        return when (action) {
            is PairsAction.Flip -> flip(state, action.cell)
            PairsAction.FlipBack -> if (state.faceUp.size == 2) state.copy(faceUp = emptyList()) else state
            PairsAction.GiveUp -> state.copy(gaveUp = true)
        }
    }

    /** An open card, or any card while a wrong pair shows, does not turn. */
    private fun flip(
        state: PairsState,
        cell: Cell,
    ): PairsState {
        val symbol = state.symbolAt(cell)
        if (state.faceUp.size == 2 || cell in state.faceUp || cell in state.matched) return state
        val turned = state.copy(flips = state.flips + 1)
        val first = state.faceUp.singleOrNull()
        return when {
            first == null -> turned.copy(faceUp = listOf(cell))
            state.symbolAt(first) == symbol -> turned.copy(matched = state.matched + first + cell, faceUp = emptyList())
            else -> turned.copy(faceUp = listOf(first, cell), mistakes = state.mistakes + 1)
        }
    }

    override fun outcome(state: PairsState): Outcome =
        when {
            state.gaveUp || state.mistakes > state.allowedMistakes -> Outcome.Lost
            state.matched.size == state.cards.size -> Outcome.Won
            else -> Outcome.Playing
        }

    override fun metrics(state: PairsState): Map<String, Int> =
        mapOf(
            "Pares" to state.cards.size / 2,
            "Erros" to state.mistakes,
            "Viradas" to state.flips,
        )

    companion object {
        /** How long a wrong pair stays visible. */
        const val FLIP_BACK_MILLIS = 800L

        private val LEVELS =
            listOf(
                PairsLevel(pairs = 6, rows = 3, cols = 4, peekMillis = 6000, allowedMistakes = 6),
                PairsLevel(pairs = 8, rows = 4, cols = 4, peekMillis = 7000, allowedMistakes = 6),
                PairsLevel(pairs = 10, rows = 4, cols = 5, peekMillis = 8000, allowedMistakes = 6),
                PairsLevel(pairs = 12, rows = 4, cols = 6, peekMillis = 8000, allowedMistakes = 5),
                PairsLevel(pairs = 15, rows = 5, cols = 6, peekMillis = 9000, allowedMistakes = 5),
                PairsLevel(pairs = 18, rows = 6, cols = 6, peekMillis = 10000, allowedMistakes = 4),
            )

        /** The row of the level table for [level]. */
        fun levelRow(level: Int): PairsLevel {
            require(level in 1..LEVELS.size) { "level must be in 1..${LEVELS.size}: $level" }
            return LEVELS[level - 1]
        }
    }
}
