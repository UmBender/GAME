package dev.game.core.games.latinblocks

import dev.game.core.Rng
import dev.game.core.game.Category
import dev.game.core.game.Game
import dev.game.core.game.GameInfo
import dev.game.core.game.GameOption
import dev.game.core.game.Outcome
import dev.game.core.grid.Cell
import dev.game.core.latin.BlockShape
import dev.game.core.latin.LatinRules
import dev.game.core.latin.LatinSquare

/** Latin square with blocks: complete the grid so rows, columns and blocks hold `1..N` once (T25). */
class LatinBlocksGame : Game<LatinBlocksParams, LatinBlocksState, LatinBlocksAction> {
    override val info: GameInfo =
        GameInfo(
            "latin_blocks",
            "Quadrado latino",
            Category.LOGIC,
            maxLevel = SIZES_BY_LEVEL.size,
            options =
                listOf(
                    GameOption(
                        id = SIZE,
                        label = "Tamanho",
                        values = SIZES_BY_LEVEL.distinct(),
                        exposed = true,
                        fromLevel = { SIZES_BY_LEVEL[it - 1] },
                    ),
                ),
        )

    override fun generate(
        level: Int,
        seed: Long,
    ): LatinBlocksParams = generate(level, seed, emptyMap())

    /** Keeps the level's fraction of a random latin square of the `size` option as givens. */
    override fun generate(
        level: Int,
        seed: Long,
        options: Map<String, Int>,
    ): LatinBlocksParams {
        requireLevel(level)
        val size = options[SIZE] ?: SIZES_BY_LEVEL[level - 1]
        val blocks = blocksFor(size)
        val rng = Rng(seed)
        val solution = LatinSquare.generate(size, rng, blocks)
        val given = distinctCells(rng, solution.cells, givenCount(level, size))
        val givens = solution.map { cell, digit -> digit.takeIf { cell in given } }
        return LatinBlocksParams(level, seed, blocks, solution, givens)
    }

    override fun apply(
        state: LatinBlocksState,
        action: LatinBlocksAction,
    ): LatinBlocksState {
        require(outcome(state) == Outcome.Playing) { "the match is over" }
        return when (action) {
            is LatinBlocksAction.Place -> place(state, action.cell, action.digit)
            is LatinBlocksAction.Note -> note(state, action.cell, action.digit)
            is LatinBlocksAction.Erase -> erase(state, action.cell)
            LatinBlocksAction.GiveUp -> state.copy(gaveUp = true)
        }
    }

    /** Lost once the player gave up (ADR-T11-1), won with any valid full grid. */
    override fun outcome(state: LatinBlocksState): Outcome =
        when {
            state.gaveUp -> Outcome.Lost
            LatinBlocksRules.solves(state.givens, state.values, state.blocks) -> Outcome.Won
            else -> Outcome.Playing
        }

    override fun metrics(state: LatinBlocksState): Map<String, Int> =
        mapOf(
            "Tamanho" to state.blocks.size,
            "Jogadas" to state.moves,
            "Conflitos" to state.conflicts,
        )

    private fun place(
        state: LatinBlocksState,
        cell: Cell,
        digit: Int,
    ): LatinBlocksState {
        requireDigit(state, digit)
        if (state.givens[cell] != null || state.values[cell] == digit) return state
        val values = state.values.set(cell, digit)
        val repeated = cell in LatinRules.conflicts(values, state.blocks)
        return state.copy(
            values = values,
            notes = state.notes.set(cell, emptySet()),
            moves = state.moves + 1,
            conflicts = state.conflicts + if (repeated) 1 else 0,
        )
    }

    private fun note(
        state: LatinBlocksState,
        cell: Cell,
        digit: Int,
    ): LatinBlocksState {
        requireDigit(state, digit)
        // A given is always filled, so this also leaves the givens alone.
        if (state.values[cell] != null) return state
        val marks = state.notes[cell]
        return state.copy(notes = state.notes.set(cell, if (digit in marks) marks - digit else marks + digit))
    }

    private fun erase(
        state: LatinBlocksState,
        cell: Cell,
    ): LatinBlocksState {
        val filled = state.values[cell] != null
        if (state.givens[cell] != null || (!filled && state.notes[cell].isEmpty())) return state
        return state.copy(
            values = state.values.set(cell, null),
            notes = state.notes.set(cell, emptySet()),
            moves = state.moves + if (filled) 1 else 0,
        )
    }

    private fun requireDigit(
        state: LatinBlocksState,
        digit: Int,
    ) {
        require(digit in 1..state.blocks.size) { "digit must be in 1..${state.blocks.size}: $digit" }
    }

    companion object {
        /** The id of the size option (ADR-T22-1). */
        const val SIZE = "size"

        /** The default size of level `n` is `SIZES_BY_LEVEL[n - 1]`. */
        private val SIZES_BY_LEVEL = listOf(4, 6, 9, 9, 9)

        /** The percent of given cells of level `n` is `GIVEN_PERCENTS[n - 1]` (table in the T25 note). */
        private val GIVEN_PERCENTS = listOf(60, 50, 45, 38, 32)

        private val BLOCKS = listOf(BlockShape(2, 2), BlockShape(2, 3), BlockShape(3, 3)).associateBy { it.size }

        /** The block shape of a board of [size] 4, 6 or 9. */
        fun blocksFor(size: Int): BlockShape =
            requireNotNull(BLOCKS[size]) { "size must be one of ${BLOCKS.keys}: $size" }

        /** How many cells of a [size] × [size] board are given at [level]. */
        fun givenCount(
            level: Int,
            size: Int,
        ): Int {
            requireLevel(level)
            return size * size * GIVEN_PERCENTS[level - 1] / PERCENT
        }

        private const val PERCENT = 100

        private fun requireLevel(level: Int) {
            require(level in 1..SIZES_BY_LEVEL.size) { "level must be in 1..${SIZES_BY_LEVEL.size}: $level" }
        }

        /** [count] distinct cells of [all]: the first [count] of a partial Fisher–Yates shuffle. */
        private fun distinctCells(
            rng: Rng,
            all: List<Cell>,
            count: Int,
        ): Set<Cell> {
            val cells = all.toMutableList()
            for (index in 0 until count) {
                val other = rng.nextInt(index, cells.size - 1)
                cells[index] = cells[other].also { cells[other] = cells[index] }
            }
            return cells.take(count).toSet()
        }
    }
}
