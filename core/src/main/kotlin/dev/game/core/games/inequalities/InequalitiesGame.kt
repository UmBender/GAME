package dev.game.core.games.inequalities

import dev.game.core.Rng
import dev.game.core.game.Category
import dev.game.core.game.Game
import dev.game.core.game.GameInfo
import dev.game.core.game.GameOption
import dev.game.core.game.Outcome
import dev.game.core.grid.Cell
import dev.game.core.grid.Grid
import dev.game.core.latin.LatinRules
import dev.game.core.latin.LatinSquare

/** Futoshiki / inequalities: a latin square with `<` and `>` clues between adjacent cells (T42). */
class InequalitiesGame : Game<InequalitiesParams, InequalitiesState, InequalitiesAction> {
    override val info: GameInfo =
        GameInfo(
            "inequalities",
            "Desigualdades",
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
    ): InequalitiesParams = generate(level, seed, emptyMap())

    override fun generate(
        level: Int,
        seed: Long,
        options: Map<String, Int>,
    ): InequalitiesParams {
        requireLevel(level)
        val size = options[SIZE] ?: SIZES_BY_LEVEL[level - 1]
        requireSize(size)
        val rng = Rng(seed)
        val solution = LatinSquare.generate(size, rng)
        val givenCells = distinctSample(rng, solution.cells, givenCount(level, size)).toSet()
        val givens = solution.map { cell, digit -> digit.takeIf { cell in givenCells } }
        val clues = distinctSample(rng, allClues(solution), clueCount(level, size))
        return InequalitiesParams(
            level = level,
            seed = seed,
            givens = givens,
            clues = clues,
            solution = solution,
        )
    }

    override fun apply(
        state: InequalitiesState,
        action: InequalitiesAction,
    ): InequalitiesState {
        require(outcome(state) == Outcome.Playing) { "the match is over" }
        return when (action) {
            is InequalitiesAction.Place -> place(state, action.cell, action.digit)
            is InequalitiesAction.Note -> note(state, action.cell, action.digit)
            is InequalitiesAction.Erase -> erase(state, action.cell)
            InequalitiesAction.GiveUp -> state.copy(gaveUp = true)
        }
    }

    override fun outcome(state: InequalitiesState): Outcome =
        when {
            state.gaveUp -> Outcome.Lost
            InequalitiesRules.solves(state.givens, state.values, state.clues) -> Outcome.Won
            else -> Outcome.Playing
        }

    override fun metrics(state: InequalitiesState): Map<String, Int> =
        mapOf(
            "Tamanho" to state.size,
            "Jogadas" to state.moves,
            "Conflitos" to state.conflicts,
        )

    private fun place(
        state: InequalitiesState,
        cell: Cell,
        digit: Int,
    ): InequalitiesState {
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
        state: InequalitiesState,
        cell: Cell,
        digit: Int,
    ): InequalitiesState {
        requireDigit(state, digit)
        if (state.values[cell] != null) return state
        val marks = state.notes[cell]
        val updated = if (digit in marks) marks - digit else marks + digit
        return state.copy(notes = state.notes.set(cell, updated))
    }

    private fun erase(
        state: InequalitiesState,
        cell: Cell,
    ): InequalitiesState {
        val filled = state.values[cell] != null
        if (state.givens[cell] != null || (!filled && state.notes[cell].isEmpty())) return state
        return state.copy(
            values = state.values.set(cell, null),
            notes = state.notes.set(cell, emptySet()),
            moves = state.moves + if (filled) 1 else 0,
        )
    }

    private fun requireDigit(
        state: InequalitiesState,
        digit: Int,
    ) {
        require(digit in 1..state.size) { "digit must be in 1..${state.size}: $digit" }
    }

    companion object {
        /** The id of the size option (ADR-T22-1). */
        const val SIZE = "size"

        private val SIZES = listOf(4, 5, 6, 7)
        private val SIZES_BY_LEVEL = listOf(4, 5, 5, 6, 7)
        private val GIVEN_PERCENTS = listOf(30, 22, 15, 10, 5)
        private val CLUE_PERCENTS = listOf(50, 42, 35, 30, 25)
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

        /** How many inequality clues of a [size] × [size] board are revealed at [level]. */
        fun clueCount(
            level: Int,
            size: Int,
        ): Int {
            requireLevel(level)
            requireSize(size)
            return 2 * size * (size - 1) * CLUE_PERCENTS[level - 1] / PERCENT
        }

        private fun requireLevel(level: Int) {
            require(level in 1..SIZES_BY_LEVEL.size) { "level must be in 1..${SIZES_BY_LEVEL.size}: $level" }
        }

        private fun requireSize(size: Int) {
            require(size in SIZES) { "size must be one of $SIZES: $size" }
        }

        private fun allClues(solution: Grid<Int>): List<InequalityClue> {
            val horizontal =
                (0 until solution.rows).flatMap { row ->
                    (0 until solution.cols - 1).map { col ->
                        orderedClue(solution, Cell(row, col), Cell(row, col + 1))
                    }
                }
            val vertical =
                (0 until solution.rows - 1).flatMap { row ->
                    (0 until solution.cols).map { col ->
                        orderedClue(solution, Cell(row, col), Cell(row + 1, col))
                    }
                }
            return horizontal + vertical
        }

        private fun orderedClue(
            solution: Grid<Int>,
            first: Cell,
            second: Cell,
        ): InequalityClue =
            if (solution[first] < solution[second]) {
                InequalityClue(smaller = first, larger = second)
            } else {
                InequalityClue(smaller = second, larger = first)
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
