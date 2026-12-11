package dev.game.core.games.lightsout

import dev.game.core.Rng
import dev.game.core.game.Category
import dev.game.core.game.Game
import dev.game.core.game.GameInfo
import dev.game.core.game.GameOption
import dev.game.core.game.Outcome
import dev.game.core.game.resolveOptions
import dev.game.core.grid.Cell

/**
 * Lights out: a tap toggles a cell and its orthogonal neighbors, and the
 * goal is to turn every light off. The board is scrambled from dark, so
 * it always has a solution (T11).
 */
class LightsOutGame : Game<LightsOutParams, LightsOutState, LightsOutAction> {
    override val info: GameInfo =
        GameInfo(
            "lights-out",
            "Apaga-luzes",
            Category.LOGIC,
            maxLevel = LEVELS.size,
            options =
                listOf(
                    GameOption(
                        id = SIDE,
                        label = "Lado",
                        values = (3..7).toList(),
                        exposed = true,
                        fromLevel = { levelFor(it).side },
                    ),
                ),
        )

    /** Taps distinct cells drawn from [seed] on a dark board, drawing again while the result is dark. */
    override fun generate(
        level: Int,
        seed: Long,
    ): LightsOutParams = generate(level, seed, resolveOptions(info, level, emptyMap()))

    /** As [generate], on a board of the `side` option, scrambled by `min(K, side² − 1)` taps (T22). */
    override fun generate(
        level: Int,
        seed: Long,
        options: Map<String, Int>,
    ): LightsOutParams {
        val rules = levelFor(level)
        val side = options[SIDE] ?: rules.side
        val taps = minOf(rules.scramble, side * side - 1)
        val rng = Rng(seed)
        var params: LightsOutParams
        do {
            params = LightsOutParams(level, seed, side, distinctCells(rng, side, taps))
        } while (LightsOutRules.allOff(params.initialState.board))
        return params
    }

    override fun apply(
        state: LightsOutState,
        action: LightsOutAction,
    ): LightsOutState {
        require(outcome(state) == Outcome.Playing) { "the match is over" }
        return when (action) {
            is LightsOutAction.Tap -> {
                state.copy(board = LightsOutRules.tap(state.board, action.cell), taps = state.taps + 1)
            }

            LightsOutAction.GiveUp -> {
                state.copy(gaveUp = true)
            }
        }
    }

    /** Lost once the player gave up (ADR-T11-1), won with every light off. */
    override fun outcome(state: LightsOutState): Outcome =
        when {
            state.gaveUp -> Outcome.Lost
            LightsOutRules.allOff(state.board) -> Outcome.Won
            else -> Outcome.Playing
        }

    override fun metrics(state: LightsOutState): Map<String, Int> =
        mapOf(
            "Lado" to state.board.rows,
            "Toques" to state.taps,
            "Par" to state.par,
        )

    companion object {
        /** Level `n` is `LEVELS[n - 1]` (table in the T11 note). */
        private val LEVELS =
            listOf(
                LightsOutLevel(side = 3, scramble = 3),
                LightsOutLevel(side = 4, scramble = 5),
                LightsOutLevel(side = 5, scramble = 7),
                LightsOutLevel(side = 6, scramble = 9),
                LightsOutLevel(side = 7, scramble = 11),
            )

        /** The id of the side option (ADR-T22-1). */
        const val SIDE = "side"

        /** The board of [level], in `1..5`. */
        fun levelFor(level: Int): LightsOutLevel {
            require(level in 1..LEVELS.size) { "level must be in 1..${LEVELS.size}: $level" }
            return LEVELS[level - 1]
        }

        /** [count] distinct cells of a [side] × [side] grid: the first [count] of a partial Fisher–Yates shuffle. */
        private fun distinctCells(
            rng: Rng,
            side: Int,
            count: Int,
        ): List<Cell> {
            val cells = MutableList(side * side) { Cell(it / side, it % side) }
            for (index in 0 until count) {
                val other = rng.nextInt(index, cells.size - 1)
                cells[index] = cells[other].also { cells[other] = cells[index] }
            }
            return cells.take(count)
        }
    }
}
