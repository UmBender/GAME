package dev.game.core.games.tents

import dev.game.core.game.GameParams
import dev.game.core.grid.Cell
import dev.game.core.grid.Grid

/** Player mark on a cell that does not contain a tree. */
enum class CellMark {
    EMPTY,
    TENT,
    GRASS,
}

/** Whether a border clue's tent count is below, equal to or above its target. */
enum class ClueStatus {
    OPEN,
    SATISFIED,
    VIOLATED,
}

/** Player actions in a Tents and Trees match (ADR-T11-1). */
sealed interface TentsAction {
    /** Cycles the mark on [cell] if it does not hold a tree. */
    data class Tap(
        val cell: Cell,
    ) : TentsAction

    /** Ends the match as a loss. */
    data object GiveUp : TentsAction
}

/**
 * A Tents and Trees match state: fixed [trees], current player [marks],
 * border [rowTargets] and [colTargets] (`null` when hidden), completed
 * non-tree [moves], and whether the player [gaveUp].
 */
data class TentsState(
    val trees: Grid<Boolean>,
    val marks: Grid<CellMark>,
    val rowTargets: List<Int?>,
    val colTargets: List<Int?>,
    val moves: Int = 0,
    val gaveUp: Boolean = false,
) {
    init {
        require(trees.rows == trees.cols) { "board must be square: ${trees.rows} × ${trees.cols}" }
        require(marks.rows == trees.rows && marks.cols == trees.cols) {
            "marks size ${marks.rows} × ${marks.cols} must match trees ${trees.rows} × ${trees.cols}"
        }
        require(rowTargets.size == trees.rows) { "rowTargets size ${rowTargets.size} must match ${trees.rows}" }
        require(colTargets.size == trees.cols) { "colTargets size ${colTargets.size} must match ${trees.cols}" }
    }

    /** Side length of the square board. */
    val side: Int get() = trees.rows

    /** Number of trees on the board. */
    val treeCount: Int get() = trees.cells.count { trees[it] }

    /** Number of tents currently placed by the player. */
    val tentCount: Int get() = marks.cells.count { marks[it] == CellMark.TENT }
}

/** Generated puzzle parameters: [trees], revealed [rowTargets]/[colTargets], and generator [solution]. */
data class TentsParams(
    override val level: Int,
    override val seed: Long,
    val trees: Grid<Boolean>,
    val rowTargets: List<Int?>,
    val colTargets: List<Int?>,
    val solution: Set<Cell>,
) : GameParams<TentsState> {
    override val initialState: TentsState
        get() =
            TentsState(
                trees = trees,
                marks = trees.map { _, _ -> CellMark.EMPTY },
                rowTargets = rowTargets,
                colTargets = colTargets,
            )
}
