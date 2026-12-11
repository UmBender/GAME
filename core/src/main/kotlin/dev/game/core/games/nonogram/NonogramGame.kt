package dev.game.core.games.nonogram

import dev.game.core.Rng
import dev.game.core.game.Category
import dev.game.core.game.Game
import dev.game.core.game.GameInfo
import dev.game.core.game.GameOption
import dev.game.core.game.Outcome
import dev.game.core.grid.Grid

/** Nonogram: the player fills cells until every row and column shows the runs of its clue (T24). */
class NonogramGame : Game<NonogramParams, NonogramState, NonogramAction> {
    override val info: GameInfo =
        GameInfo(
            "nonogram",
            "Nonograma",
            Category.LOGIC,
            maxLevel = LEVELS.size,
            options =
                listOf(
                    GameOption(
                        id = SIDE,
                        label = "Lado",
                        values = SIDES,
                        exposed = true,
                        fromLevel = { levelFor(it).side },
                    ),
                ),
        )

    override fun generate(
        level: Int,
        seed: Long,
    ): NonogramParams = generate(level, seed, emptyMap())

    override fun generate(
        level: Int,
        seed: Long,
        options: Map<String, Int>,
    ): NonogramParams {
        val spec = levelFor(level)
        val side = options[SIDE] ?: spec.side
        require(side in SIDES) { "side must be one of $SIDES: $side" }
        return NonogramParams(level, seed, solution(side, side * side * spec.density / PERCENT, Rng(seed)))
    }

    override fun apply(
        state: NonogramState,
        action: NonogramAction,
    ): NonogramState {
        require(outcome(state) == Outcome.Playing) { "the match is over" }
        return when (action) {
            is NonogramAction.Tap -> {
                state.copy(
                    marks = state.marks.set(action.cell, next(state.marks[action.cell])),
                    taps = state.taps + 1,
                )
            }

            NonogramAction.GiveUp -> {
                state.copy(gaveUp = true)
            }
        }
    }

    /** Lost once the player gave up (ADR-T11-1), won once every clue is shown. */
    override fun outcome(state: NonogramState): Outcome =
        when {
            state.gaveUp -> Outcome.Lost
            NonogramRules.solves(state.marks, state.rowClues, state.colClues) -> Outcome.Won
            else -> Outcome.Playing
        }

    override fun metrics(state: NonogramState): Map<String, Int> =
        mapOf(
            "Lado" to state.marks.rows,
            "Toques" to state.taps,
        )

    private fun next(mark: Mark): Mark = Mark.entries[(mark.ordinal + 1) % Mark.entries.size]

    /** Draws [filled] cells of a [side] × [side] grid until no row or column is left empty. */
    private fun solution(
        side: Int,
        filled: Int,
        rng: Rng,
    ): Grid<Boolean> {
        while (true) {
            // Partial Fisher-Yates: the first `filled` positions are a uniform sample.
            val order = IntArray(side * side) { it }
            for (i in 0 until filled) {
                val j = rng.nextInt(i, order.lastIndex)
                order[i] = order[j].also { order[j] = order[i] }
            }
            val chosen = order.take(filled)
            val rows = chosen.mapTo(mutableSetOf()) { it / side }
            val cols = chosen.mapTo(mutableSetOf()) { it % side }
            if (rows.size == side && cols.size == side) {
                val set = chosen.toSet()
                return Grid.of(side, side) { it.row * side + it.col in set }
            }
        }
    }

    companion object {
        private const val SIDE = "side"
        private const val PERCENT = 100
        private val SIDES = listOf(5, 10, 15)

        /** Level `n` is `LEVELS[n - 1]` (table in the T24 note). */
        private val LEVELS =
            listOf(
                NonogramLevel(side = 5, density = 65),
                NonogramLevel(side = 5, density = 60),
                NonogramLevel(side = 10, density = 55),
                NonogramLevel(side = 10, density = 50),
                NonogramLevel(side = 15, density = 45),
            )

        /** The grid of [level], in `1..5`. */
        fun levelFor(level: Int): NonogramLevel {
            require(level in 1..LEVELS.size) { "level must be in 1..${LEVELS.size}: $level" }
            return LEVELS[level - 1]
        }
    }
}
