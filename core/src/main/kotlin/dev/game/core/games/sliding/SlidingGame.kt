package dev.game.core.games.sliding

import dev.game.core.Rng
import dev.game.core.game.Category
import dev.game.core.game.Game
import dev.game.core.game.GameInfo
import dev.game.core.game.GameOption
import dev.game.core.game.Outcome
import dev.game.core.grid.Cell
import dev.game.core.grid.neighbors4

/**
 * The sliding puzzle: a tap slides the tiles between it and the empty
 * cell, and the goal is row order. The board is scrambled from solved by
 * walking the empty cell, so it always has a solution (T12).
 */
class SlidingGame : Game<SlidingParams, SlidingState, SlidingAction> {
    override val info: GameInfo =
        GameInfo(
            "sliding",
            "Deslizante",
            Category.LOGIC,
            maxLevel = LEVELS.size,
            options =
                listOf(
                    GameOption(
                        id = "side",
                        label = "Lado",
                        values = (3..5).toList(),
                        fromLevel = { levelFor(it).side },
                    ),
                ),
        )

    /** Walks the empty cell with [seed], walking again while the result is solved. */
    override fun generate(
        level: Int,
        seed: Long,
    ): SlidingParams {
        val rules = levelFor(level)
        val rng = Rng(seed)
        var params: SlidingParams
        do {
            params = SlidingParams(level, seed, rules.side, walk(rng, rules.side, rules.scramble))
        } while (SlidingRules.isSolved(params.initialState.board))
        return params
    }

    /** A tap that slides counts one move; a tap that changes nothing leaves [state] as it is. */
    override fun apply(
        state: SlidingState,
        action: SlidingAction,
    ): SlidingState {
        require(outcome(state) == Outcome.Playing) { "the match is over" }
        return when (action) {
            is SlidingAction.Tap -> {
                val board = SlidingRules.slide(state.board, action.cell)
                if (board == state.board) state else state.copy(board = board, moves = state.moves + 1)
            }

            SlidingAction.GiveUp -> {
                state.copy(gaveUp = true)
            }
        }
    }

    /** Lost once the player gave up (ADR-T11-1), won once the board is sorted. */
    override fun outcome(state: SlidingState): Outcome =
        when {
            state.gaveUp -> Outcome.Lost
            SlidingRules.isSolved(state.board) -> Outcome.Won
            else -> Outcome.Playing
        }

    override fun metrics(state: SlidingState): Map<String, Int> =
        mapOf(
            "Lado" to state.board.rows,
            "Movimentos" to state.moves,
            "Embaralhamento" to state.scramble,
        )

    companion object {
        /** Level `n` is `LEVELS[n - 1]` (table in the T12 note). */
        private val LEVELS =
            listOf(
                SlidingLevel(side = 3, scramble = 10),
                SlidingLevel(side = 3, scramble = 20),
                SlidingLevel(side = 4, scramble = 30),
                SlidingLevel(side = 4, scramble = 50),
                SlidingLevel(side = 5, scramble = 60),
                SlidingLevel(side = 5, scramble = 90),
            )

        /** The board of [level], in `1..6`. */
        fun levelFor(level: Int): SlidingLevel {
            require(level in 1..LEVELS.size) { "level must be in 1..${LEVELS.size}: $level" }
            return LEVELS[level - 1]
        }

        /** [steps] cells the empty cell walks to from the bottom-right corner, never straight back. */
        private fun walk(
            rng: Rng,
            side: Int,
            steps: Int,
        ): List<Cell> {
            val board = SlidingRules.solved(side)
            val path = mutableListOf<Cell>()
            var before: Cell? = null
            var at = Cell(side - 1, side - 1)
            repeat(steps) {
                val options = board.neighbors4(at).filter { it != before }
                val next = options[rng.nextInt(0, options.size - 1)]
                path += next
                before = at
                at = next
            }
            return path
        }
    }
}
