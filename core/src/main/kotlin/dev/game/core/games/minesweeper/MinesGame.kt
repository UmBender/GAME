package dev.game.core.games.minesweeper

import dev.game.core.game.Category
import dev.game.core.game.Game
import dev.game.core.game.GameInfo
import dev.game.core.game.GameOption
import dev.game.core.game.Outcome
import dev.game.core.game.resolveOptions
import dev.game.core.grid.Cell

/** Minesweeper that never needs a guess (T34, ADR-T34-1). */
class MinesGame : Game<MinesParams, MinesState, MinesAction> {
    override val info: GameInfo =
        GameInfo(
            "minesweeper",
            "Campo minado",
            Category.LOGIC,
            maxLevel = 1,
            options =
                listOf(
                    GameOption(
                        id = BOARD,
                        label = "Campo",
                        values = MinesSize.OPTIONS,
                        valueTexts =
                            MinesSize.OPTIONS.associateWith { value ->
                                MinesSize.of(value).let { "${it.rows} × ${it.cols}, ${it.mines} minas" }
                            },
                        exposed = true,
                        fromLevel = { 1 },
                    ),
                ),
        )

    override fun generate(
        level: Int,
        seed: Long,
    ): MinesParams = generate(level, seed, resolveOptions(info, level, emptyMap()))

    override fun generate(
        level: Int,
        seed: Long,
        options: Map<String, Int>,
    ): MinesParams {
        val board = options[BOARD] ?: 1
        return MinesParams(level, seed, board, MinesGenerator.generate(MinesSize.of(board), seed))
    }

    override fun apply(
        state: MinesState,
        action: MinesAction,
    ): MinesState {
        require(outcome(state) == Outcome.Playing) { "the match is over" }
        return when (action) {
            is MinesAction.Open -> open(state, action.cell)
            is MinesAction.Flag -> flag(state, action.cell)
            is MinesAction.Chord -> chord(state, action.cell)
            MinesAction.GiveUp -> state.copy(gaveUp = true)
        }
    }

    override fun outcome(state: MinesState): Outcome =
        when {
            state.exploded != null || state.gaveUp -> Outcome.Lost
            state.open.size == state.board.safeCount -> Outcome.Won
            else -> Outcome.Playing
        }

    override fun metrics(state: MinesState): Map<String, Int> =
        mapOf("Campo" to state.boardOption, "Aberturas" to state.openings, "Bandeiras" to state.flags.size)

    private fun open(
        state: MinesState,
        cell: Cell,
    ): MinesState =
        if (cell in state.open || cell in state.flags) {
            state
        } else {
            uncover(state, listOf(cell)).copy(openings = state.openings + 1)
        }

    private fun flag(
        state: MinesState,
        cell: Cell,
    ): MinesState =
        when {
            cell in state.open -> state
            cell in state.flags -> state.copy(flags = state.flags - cell)
            else -> state.copy(flags = state.flags + cell)
        }

    private fun chord(
        state: MinesState,
        cell: Cell,
    ): MinesState {
        val count = state.board.count(cell)
        val around = state.board.neighbours(cell)
        if (cell !in state.open || count == 0 || around.count { it in state.flags } != count) return state
        val closed = around.filter { it !in state.open && it !in state.flags }
        return if (closed.isEmpty()) state else uncover(state, closed).copy(openings = state.openings + 1)
    }

    /** Opens [cells]: the first mine among them explodes, otherwise each one is revealed. */
    private fun uncover(
        state: MinesState,
        cells: List<Cell>,
    ): MinesState {
        cells.firstOrNull { it in state.board.mines }?.let { return state.copy(exploded = it) }
        val open = cells.fold(state.open) { acc, cell -> MinesRules.reveal(state.board, cell, acc) }
        return state.copy(open = open, flags = state.flags - open)
    }

    companion object {
        const val BOARD = "board"
    }
}
