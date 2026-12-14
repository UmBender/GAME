package dev.game.core.games.skyscrapers

import dev.game.core.Rng
import dev.game.core.game.Category
import dev.game.core.game.Game
import dev.game.core.game.GameInfo
import dev.game.core.game.GameOption
import dev.game.core.game.Outcome
import dev.game.core.grid.Cell
import dev.game.core.latin.LatinRules
import dev.game.core.latin.LatinSquare

/** Skyscrapers: a latin square with building visibility clues along all four borders (T43). */
class SkyscrapersGame : Game<SkyscrapersParams, SkyscrapersState, SkyscrapersAction> {
    override val info: GameInfo =
        GameInfo(
            "skyscrapers",
            "Arranha-céus",
            Category.LOGIC,
            maxLevel = SIZES_BY_LEVEL.size,
            options =
                listOf(
                    GameOption(
                        id = SIZE,
                        label = "Tamanho",
                        values = SIZES,
                        exposed = true,
                        fromLevel = { SIZES_BY_LEVEL[it - 1] },
                    ),
                ),
        )

    override fun generate(
        level: Int,
        seed: Long,
    ): SkyscrapersParams = generate(level, seed, emptyMap())

    override fun generate(
        level: Int,
        seed: Long,
        options: Map<String, Int>,
    ): SkyscrapersParams {
        requireLevel(level)
        val size = options[SIZE] ?: SIZES_BY_LEVEL[level - 1]
        requireSize(size)
        val rng = Rng(seed)
        val solution = LatinSquare.generate(size, rng)
        val givenCells = distinctSample(rng, solution.cells, givenCount(level, size)).toSet()
        val givens = solution.map { cell, digit -> digit.takeIf { cell in givenCells } }
        val all = SkyscrapersRules.allClues(solution)
        val allPositions = ClueSide.entries.flatMap { side -> (0 until size).map { CluePosition(side, it) } }
        val kept = distinctSample(rng, allPositions, clueCount(level, size)).toSet()
        val clues =
            BorderClues(
                top = all.top.mapIndexed { index, clue -> clue.takeIf { CluePosition(ClueSide.TOP, index) in kept } },
                bottom =
                    all.bottom.mapIndexed { index, clue ->
                        clue.takeIf { CluePosition(ClueSide.BOTTOM, index) in kept }
                    },
                left = all.left.mapIndexed { index, clue -> clue.takeIf { CluePosition(ClueSide.LEFT, index) in kept } },
                right =
                    all.right.mapIndexed { index, clue ->
                        clue.takeIf { CluePosition(ClueSide.RIGHT, index) in kept }
                    },
            )
        return SkyscrapersParams(
            level = level,
            seed = seed,
            givens = givens,
            clues = clues,
            solution = solution,
        )
    }

    override fun apply(
        state: SkyscrapersState,
        action: SkyscrapersAction,
    ): SkyscrapersState {
        require(outcome(state) == Outcome.Playing) { "the match is over" }
        return when (action) {
            is SkyscrapersAction.Place -> place(state, action.cell, action.digit)
            is SkyscrapersAction.Note -> note(state, action.cell, action.digit)
            is SkyscrapersAction.Erase -> erase(state, action.cell)
            SkyscrapersAction.GiveUp -> state.copy(gaveUp = true)
        }
    }

    override fun outcome(state: SkyscrapersState): Outcome =
        when {
            state.gaveUp -> Outcome.Lost
            SkyscrapersRules.solves(state.givens, state.values, state.clues) -> Outcome.Won
            else -> Outcome.Playing
        }

    override fun metrics(state: SkyscrapersState): Map<String, Int> =
        mapOf(
            "Tamanho" to state.size,
            "Jogadas" to state.moves,
            "Conflitos" to state.conflicts,
        )

    private fun place(
        state: SkyscrapersState,
        cell: Cell,
        digit: Int,
    ): SkyscrapersState {
        requireDigit(state, digit)
        if (state.givens[cell] != null || state.values[cell] == digit) return state
        val values = state.values.set(cell, digit)
        val repeated = cell in LatinRules.conflicts(values)
        return state.copy(
            values = values,
            notes = state.notes.set(cell, emptySet()),
            moves = state.moves + 1,
            conflicts = state.conflicts + if (repeated) 1 else 0,
        )
    }

    private fun note(
        state: SkyscrapersState,
        cell: Cell,
        digit: Int,
    ): SkyscrapersState {
        requireDigit(state, digit)
        if (state.values[cell] != null) return state
        val marks = state.notes[cell]
        val updated = if (digit in marks) marks - digit else marks + digit
        return state.copy(notes = state.notes.set(cell, updated))
    }

    private fun erase(
        state: SkyscrapersState,
        cell: Cell,
    ): SkyscrapersState {
        val filled = state.values[cell] != null
        if (state.givens[cell] != null || (!filled && state.notes[cell].isEmpty())) return state
        return state.copy(
            values = state.values.set(cell, null),
            notes = state.notes.set(cell, emptySet()),
            moves = state.moves + if (filled) 1 else 0,
        )
    }

    private fun requireDigit(
        state: SkyscrapersState,
        digit: Int,
    ) {
        require(digit in 1..state.size) { "digit must be in 1..${state.size}: $digit" }
    }

    companion object {
        /** The id of the size option (ADR-T22-1). */
        const val SIZE = "size"

        private val SIZES = listOf(4, 5, 6)
        private val SIZES_BY_LEVEL = listOf(4, 4, 5, 5, 6)
        private val GIVEN_PERCENTS = listOf(20, 0, 0, 0, 0)
        private val CLUE_PERCENTS = listOf(100, 100, 85, 70, 55)
        private const val CLUE_SIDES = 4
        private const val PERCENT = 100

        /** How many cells of a [size] × [size] board are given at [level]. */
        fun givenCount(
            level: Int,
            size: Int,
        ): Int {
            requireLevel(level)
            requireSize(size)
            return size * size * GIVEN_PERCENTS[level - 1] / PERCENT
        }

        /** How many border clues of a [size] × [size] board are revealed at [level]. */
        fun clueCount(
            level: Int,
            size: Int,
        ): Int {
            requireLevel(level)
            requireSize(size)
            return CLUE_SIDES * size * CLUE_PERCENTS[level - 1] / PERCENT
        }

        private fun requireLevel(level: Int) {
            require(level in 1..SIZES_BY_LEVEL.size) { "level must be in 1..${SIZES_BY_LEVEL.size}: $level" }
        }

        private fun requireSize(size: Int) {
            require(size in SIZES) { "size must be one of $SIZES: $size" }
        }

        private fun <T> distinctSample(
            rng: Rng,
            items: List<T>,
            count: Int,
        ): List<T> {
            val pool = items.toMutableList()
            for (index in 0 until count) {
                val other = rng.nextInt(index, pool.size - 1)
                pool[index] = pool[other].also { pool[other] = pool[index] }
            }
            return pool.take(count)
        }
    }
}
