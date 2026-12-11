package dev.game.core.games.lamps

import dev.game.core.Rng
import dev.game.core.game.Category
import dev.game.core.game.Game
import dev.game.core.game.GameInfo
import dev.game.core.game.GameOption
import dev.game.core.game.Outcome
import dev.game.core.game.resolveOptions
import dev.game.core.grid.Cell
import dev.game.core.grid.Grid

/** Light up (T30): place lamps so every white cell is lit and no lamp sees another. */
class LampsGame : Game<LampsParams, LampsState, LampsAction> {
    override val info: GameInfo =
        GameInfo(
            "lamps",
            "Lâmpadas",
            Category.LOGIC,
            maxLevel = LEVELS.size,
            options =
                listOf(
                    GameOption(
                        id = SIDE,
                        label = "Lado",
                        values = listOf(SMALL, MEDIUM, LARGE),
                        exposed = true,
                        fromLevel = { levelFor(it).side },
                    ),
                ),
        )

    override fun generate(
        level: Int,
        seed: Long,
    ): LampsParams = generate(level, seed, resolveOptions(info, level, emptyMap()))

    override fun generate(
        level: Int,
        seed: Long,
        options: Map<String, Int>,
    ): LampsParams {
        val rules = levelFor(level)
        val side = options[SIDE] ?: rules.side
        val rng = Rng(seed)
        val cells = List(side * side) { Cell(it / side, it % side) }
        val shuffled = shuffled(rng, cells)
        val wallCount = (cells.size + WALL_SHARE / 2) / WALL_SHARE
        val walls = shuffled.take(wallCount)
        val blank = Grid.of<LampsSquare>(side, side) { LampsSquare.White(LampsMark.EMPTY) }
        val bare = walls.fold(blank) { board, cell -> board.set(cell, LampsSquare.Wall(null)) }
        val solution = lightEverything(bare, shuffled(rng, shuffled.drop(wallCount)))
        val numberedCount = (wallCount * rules.numberedPercent + PERCENT / 2) / PERCENT
        val board =
            shuffled(rng, walls).take(numberedCount).fold(bare) { board, wall ->
                board.set(wall, LampsSquare.Wall(LampsRules.adjacentLamps(solution, wall)))
            }
        return LampsParams(level, seed, LampsRules.lamps(solution), LampsState(board, taps = 0, gaveUp = false))
    }

    override fun apply(
        state: LampsState,
        action: LampsAction,
    ): LampsState {
        require(outcome(state) == Outcome.Playing) { "the match is over" }
        return when (action) {
            is LampsAction.Tap -> {
                state.copy(board = cycle(state.board, action.cell), taps = state.taps + 1)
            }

            LampsAction.GiveUp -> {
                state.copy(gaveUp = true)
            }
        }
    }

    /** Lost once the player gave up (ADR-T11-1), won with any board that follows the rules. */
    override fun outcome(state: LampsState): Outcome =
        when {
            state.gaveUp -> Outcome.Lost
            LampsRules.solved(state.board) -> Outcome.Won
            else -> Outcome.Playing
        }

    override fun metrics(state: LampsState): Map<String, Int> =
        mapOf(
            "Lado" to state.board.rows,
            "Lâmpadas" to LampsRules.lamps(state.board).size,
            "Toques" to state.taps,
        )

    companion object {
        /** The id of the side option (ADR-T22-1). */
        const val SIDE = "side"

        private const val SMALL = 7
        private const val MEDIUM = 10
        private const val LARGE = 14

        /** One cell in [WALL_SHARE] is a wall. */
        private const val WALL_SHARE = 5
        private const val PERCENT = 100

        /** Level `n` is `LEVELS[n - 1]` (table in the T30 note). */
        private val LEVELS =
            listOf(
                LampsLevel(side = SMALL, numberedPercent = 100),
                LampsLevel(side = SMALL, numberedPercent = 80),
                LampsLevel(side = MEDIUM, numberedPercent = 60),
                LampsLevel(side = MEDIUM, numberedPercent = 45),
                LampsLevel(side = LARGE, numberedPercent = 30),
            )

        /** The row of [level], in `1..5`. */
        fun levelFor(level: Int): LampsLevel {
            require(level in 1..LEVELS.size) { "level must be in 1..${LEVELS.size}: $level" }
            return LEVELS[level - 1]
        }
    }
}

/** A Fisher–Yates shuffle of [cells] driven by [rng]. */
private fun shuffled(
    rng: Rng,
    cells: List<Cell>,
): List<Cell> {
    val result = cells.toMutableList()
    for (index in 0 until result.lastIndex) {
        val other = rng.nextInt(index, result.lastIndex)
        result[index] = result[other].also { result[other] = result[index] }
    }
    return result
}

/**
 * Puts a lamp on each cell of [order] still dark. No lamp sees a dark
 * cell, so there is never a conflict, and every white cell ends lit.
 */
private fun lightEverything(
    board: Grid<LampsSquare>,
    order: List<Cell>,
): Grid<LampsSquare> {
    val lit = mutableSetOf<Cell>()
    return order.fold(board) { current, cell ->
        if (cell in lit) {
            current
        } else {
            lit += LampsRules.sight(current, cell)
            current.set(cell, LampsSquare.White(LampsMark.LAMP))
        }
    }
}

/** [board] with the mark of the white [cell] moved on: empty, lamp, dot. */
private fun cycle(
    board: Grid<LampsSquare>,
    cell: Cell,
): Grid<LampsSquare> {
    val square = board[cell]
    require(square is LampsSquare.White) { "cell (${cell.row}, ${cell.col}) is a wall" }
    val next = LampsMark.entries[(square.mark.ordinal + 1) % LampsMark.entries.size]
    return board.set(cell, LampsSquare.White(next))
}
