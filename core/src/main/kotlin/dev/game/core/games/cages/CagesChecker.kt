package dev.game.core.games.cages

import dev.game.core.grid.Grid

/** The rules of the whole board: any grid that keeps them wins, not only the drawn solution. */
object CagesChecker {
    /** True when [values] is a full latin square of its side that meets every one of [cages]. */
    fun solves(
        values: Grid<Int?>,
        cages: List<Cage>,
    ): Boolean = TODO()

    /** The [cages] that are full in [values] and miss their target. */
    fun wrongCages(
        values: Grid<Int?>,
        cages: List<Cage>,
    ): List<Cage> = TODO()
}
