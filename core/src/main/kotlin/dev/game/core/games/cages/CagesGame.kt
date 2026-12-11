package dev.game.core.games.cages

import dev.game.core.Rng
import dev.game.core.game.Category
import dev.game.core.game.Game
import dev.game.core.game.GameInfo
import dev.game.core.game.GameOption
import dev.game.core.game.Outcome
import dev.game.core.grid.Cell
import dev.game.core.latin.LatinRules
import dev.game.core.latin.LatinSquare

/** Arithmetic cages: a latin square cut into cages, each with a target and an operation (T26). */
class CagesGame : Game<CagesParams, CagesState, CagesAction> {
    override val info: GameInfo =
        GameInfo(
            "cages",
            "Gaiolas aritméticas",
            Category.LOGIC,
            maxLevel = LEVELS.size,
            options =
                listOf(
                    GameOption(
                        id = SIZE,
                        label = "Tamanho",
                        values = SIZES,
                        exposed = true,
                        fromLevel = { LEVELS[it - 1].size },
                    ),
                ),
        )

    override fun generate(
        level: Int,
        seed: Long,
    ): CagesParams = generate(level, seed, emptyMap())

    /** Cuts a random latin square of the `size` option into cages and draws an operation for each. */
    override fun generate(
        level: Int,
        seed: Long,
        options: Map<String, Int>,
    ): CagesParams {
        require(level in 1..LEVELS.size) { "level must be in 1..${LEVELS.size}: $level" }
        val rules = LEVELS[level - 1]
        val size = options[SIZE] ?: rules.size
        require(size in SIZES) { "size must be one of $SIZES: $size" }
        val rng = Rng(seed)
        val solution = LatinSquare.generate(size, rng)
        val cages =
            CagePartition
                .draw(size, rules.maxCage, rng)
                .map { cells -> cageOf(cells, cells.map { solution[it] }, rules.operations, rng) }
        return CagesParams(level, seed, cages, solution)
    }

    override fun apply(
        state: CagesState,
        action: CagesAction,
    ): CagesState {
        require(outcome(state) == Outcome.Playing) { "the match is over" }
        return when (action) {
            is CagesAction.Place -> place(state, action.cell, action.digit)
            is CagesAction.Note -> note(state, action.cell, action.digit)
            is CagesAction.Erase -> erase(state, action.cell)
            CagesAction.GiveUp -> state.copy(gaveUp = true)
        }
    }

    /** Lost once the player gave up (ADR-T11-1), won with any valid full grid. */
    override fun outcome(state: CagesState): Outcome =
        when {
            state.gaveUp -> Outcome.Lost
            CagesChecker.solves(state.values, state.cages) -> Outcome.Won
            else -> Outcome.Playing
        }

    override fun metrics(state: CagesState): Map<String, Int> =
        mapOf(
            "Tamanho" to state.size,
            "Jogadas" to state.moves,
            "Conflitos" to state.conflicts,
        )

    private fun place(
        state: CagesState,
        cell: Cell,
        digit: Int,
    ): CagesState {
        requireDigit(state, digit)
        if (state.values[cell] == digit) return state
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
        state: CagesState,
        cell: Cell,
        digit: Int,
    ): CagesState {
        requireDigit(state, digit)
        if (state.values[cell] != null) return state
        val marks = state.notes[cell]
        return state.copy(notes = state.notes.set(cell, if (digit in marks) marks - digit else marks + digit))
    }

    private fun erase(
        state: CagesState,
        cell: Cell,
    ): CagesState {
        val filled = state.values[cell] != null
        if (!filled && state.notes[cell].isEmpty()) return state
        return state.copy(
            values = state.values.set(cell, null),
            notes = state.notes.set(cell, emptySet()),
            moves = state.moves + if (filled) 1 else 0,
        )
    }

    private fun requireDigit(
        state: CagesState,
        digit: Int,
    ) {
        require(digit in 1..state.size) { "digit must be in 1..${state.size}: $digit" }
    }

    /** The default [size], the largest cage and the [operations] of a level (table in the T26 note). */
    private data class Level(
        val size: Int,
        val maxCage: Int,
        val operations: Set<CageOp>,
    )

    companion object {
        /** The id of the size option (ADR-T22-1). */
        const val SIZE = "size"

        private val SIZES = listOf(4, 5, 6, 7)

        private val SUMS = setOf(CageOp.ADD)
        private val SUMS_AND_DIFFERENCES = SUMS + CageOp.SUBTRACT
        private val WITH_PRODUCTS = SUMS_AND_DIFFERENCES + CageOp.MULTIPLY
        private val ALL = WITH_PRODUCTS + CageOp.DIVIDE

        /** Level `n` is `LEVELS[n - 1]`. */
        private val LEVELS =
            listOf(
                Level(size = 4, maxCage = 2, operations = SUMS),
                Level(size = 4, maxCage = 3, operations = SUMS_AND_DIFFERENCES),
                Level(size = 5, maxCage = 3, operations = WITH_PRODUCTS),
                Level(size = 6, maxCage = 3, operations = ALL),
                Level(size = 6, maxCage = 4, operations = ALL),
            )

        /** The cage of [cells] holding [digits], with one of [operations] that fits them drawn from [rng]. */
        private fun cageOf(
            cells: Set<Cell>,
            digits: List<Int>,
            operations: Set<CageOp>,
            rng: Rng,
        ): Cage {
            if (cells.size == 1) return Cage(cells, op = null, target = digits.single())
            val valid = operations.filter { fits(it, digits) }
            val op = valid[rng.nextInt(0, valid.size - 1)]
            return Cage(cells, op, target(op, digits))
        }

        /** − and ÷ take exactly two digits, and ÷ only an exact division. */
        private fun fits(
            op: CageOp,
            digits: List<Int>,
        ): Boolean =
            when (op) {
                CageOp.ADD, CageOp.MULTIPLY -> true
                CageOp.SUBTRACT -> digits.size == 2
                CageOp.DIVIDE -> digits.size == 2 && digits.max() % digits.min() == 0
            }

        private fun target(
            op: CageOp,
            digits: List<Int>,
        ): Int =
            when (op) {
                CageOp.ADD -> digits.sum()
                CageOp.SUBTRACT -> digits.max() - digits.min()
                CageOp.MULTIPLY -> digits.fold(1, Int::times)
                CageOp.DIVIDE -> digits.max() / digits.min()
            }
    }
}
