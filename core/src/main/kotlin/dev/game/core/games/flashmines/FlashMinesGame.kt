package dev.game.core.games.flashmines

import dev.game.core.Rng
import dev.game.core.game.Category
import dev.game.core.game.Game
import dev.game.core.game.GameInfo
import dev.game.core.game.GameOption
import dev.game.core.game.Outcome
import dev.game.core.game.resolveOptions
import dev.game.core.grid.Cell

/**
 * Campo minado relâmpago (T38): mines flash briefly, then vanish while the
 * player crosses orthogonally from row 0 to the bottom row from memory.
 */
class FlashMinesGame : Game<FlashMinesParams, FlashMinesState, FlashMinesAction> {
    override val info: GameInfo =
        GameInfo(
            id = "flash_mines",
            name = "Campo minado relâmpago",
            category = Category.MEMORY,
            maxLevel = MAX_LEVEL,
            options =
                listOf(
                    GameOption(
                        id = SIDE_OPTION,
                        label = "Lado",
                        values = SIDE_VALUES,
                        exposed = true,
                        fromLevel = ::sideFor,
                    ),
                ),
        )

    override fun generate(
        level: Int,
        seed: Long,
    ): FlashMinesParams = generate(level, seed, emptyMap())

    override fun generate(
        level: Int,
        seed: Long,
        options: Map<String, Int>,
    ): FlashMinesParams {
        requireLevel(level)
        val side = resolveOptions(info, level, options).getValue(SIDE_OPTION)
        val targetMines = mineCountFor(level, side)
        val displayMillis = displayMillisFor(level)
        val rng = Rng(seed)
        val allCells = (0 until side).flatMap { row -> (0 until side).map { col -> Cell(row, col) } }

        repeat(MAX_GENERATION_ATTEMPTS) {
            val start = Cell(0, rng.nextInt(0, side - 1))
            val candidates = allCells.filter { it != start }
            val mines = pickDistinct(candidates, targetMines, rng)
            if (FlashMinesRules.hasSafePath(side, start, mines)) {
                return FlashMinesParams(
                    level = level,
                    seed = seed,
                    side = side,
                    start = start,
                    mines = mines,
                    displayMillis = displayMillis,
                )
            }
        }

        // Deterministic fallback if random sampling hit the attempt cap: keep a direct downward lane safe.
        val start = Cell(0, rng.nextInt(0, side - 1))
        val safeLane = (0 until side).map { row -> Cell(row, start.col) }.toSet()
        val mines = pickDistinct(allCells.filter { it !in safeLane }, targetMines, rng)
        return FlashMinesParams(
            level = level,
            seed = seed,
            side = side,
            start = start,
            mines = mines,
            displayMillis = displayMillis,
        )
    }

    override fun apply(
        state: FlashMinesState,
        action: FlashMinesAction,
    ): FlashMinesState {
        if (outcome(state) != Outcome.Playing) return state
        return when (action) {
            FlashMinesAction.GiveUp -> state.copy(gaveUp = true)
            is FlashMinesAction.Tap -> applyTap(state, action)
        }
    }

    override fun outcome(state: FlashMinesState): Outcome =
        when {
            state.gaveUp || state.steppedMine != null -> Outcome.Lost
            state.current.row == state.side - 1 -> Outcome.Won
            else -> Outcome.Playing
        }

    override fun metrics(state: FlashMinesState): Map<String, Int> =
        mapOf(
            "Lado" to state.side,
            "Passos" to state.steps,
            "Minas" to state.mines.size,
        )

    private fun applyTap(
        state: FlashMinesState,
        action: FlashMinesAction.Tap,
    ): FlashMinesState {
        require(action.cell.row in 0 until state.side && action.cell.col in 0 until state.side) {
            "cell out of bounds for ${state.side}x${state.side} board: ${action.cell}"
        }
        if (action.atMillis < state.displayMillis) return state
        if (!FlashMinesRules.isAdjacent(state.current, action.cell)) return state
        if (action.cell in state.mines) {
            return state.copy(steps = state.steps + 1, steppedMine = action.cell)
        }
        return state.copy(
            current = action.cell,
            visited = state.visited + action.cell,
            steps = state.steps + 1,
        )
    }

    companion object {
        const val SIDE_OPTION = "side"
        const val MAX_LEVEL = 5
        val SIDE_VALUES = listOf(5, 6, 7)
        private val LEVEL_SIDES = listOf(5, 5, 6, 6, 7)
        private val LEVEL_DENSITIES = listOf(22, 26, 30, 34, 38)
        private val LEVEL_DISPLAY_MILLIS = listOf(3000L, 2600L, 2300L, 2000L, 1700L)
        private const val PERCENT_BASE = 100
        private const val MAX_GENERATION_ATTEMPTS = 256

        /** Default board side for [level] in `1..5`. */
        fun sideFor(level: Int): Int {
            requireLevel(level)
            return LEVEL_SIDES[level - 1]
        }

        /** Mine density percentage for [level] in `1..5`. */
        fun densityPercentFor(level: Int): Int {
            requireLevel(level)
            return LEVEL_DENSITIES[level - 1]
        }

        /** Flash display duration in milliseconds for [level] in `1..5`. */
        fun displayMillisFor(level: Int): Long {
            requireLevel(level)
            return LEVEL_DISPLAY_MILLIS[level - 1]
        }

        /** Number of mines for [level] and board [side], leaving room for a safe path. */
        fun mineCountFor(
            level: Int,
            side: Int,
        ): Int {
            requireLevel(level)
            require(side >= 1) { "side must be positive: $side" }
            val byDensity = side * side * densityPercentFor(level) / PERCENT_BASE
            return minOf(byDensity, side * side - side)
        }

        private fun requireLevel(level: Int) {
            require(level in 1..MAX_LEVEL) { "level must be in 1..$MAX_LEVEL: $level" }
        }

        private fun pickDistinct(
            candidates: List<Cell>,
            count: Int,
            rng: Rng,
        ): Set<Cell> {
            val pool = candidates.toMutableList()
            for (index in 0 until count) {
                val chosen = rng.nextInt(index, pool.lastIndex)
                pool[index] = pool[chosen].also { pool[chosen] = pool[index] }
            }
            return pool.take(count).toSet()
        }
    }
}
