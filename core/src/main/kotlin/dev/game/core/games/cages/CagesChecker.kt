package dev.game.core.games.cages

import dev.game.core.grid.Grid
import dev.game.core.latin.LatinRules

/** The rules of the whole board: any grid that keeps them wins, not only the drawn solution. */
object CagesChecker {
    /** True when [values] is a full latin square of its side that meets every one of [cages]. */
    fun solves(
        values: Grid<Int?>,
        cages: List<Cage>,
    ): Boolean =
        values.cells.all { cell -> values[cell].let { it != null && it in 1..values.rows } } &&
            LatinRules.conflicts(values).isEmpty() &&
            wrongCages(values, cages).isEmpty()

    /** The [cages] that are full in [values] and miss their target. */
    fun wrongCages(
        values: Grid<Int?>,
        cages: List<Cage>,
    ): List<Cage> =
        cages.filter { cage ->
            val digits = cage.cells.mapNotNull { values[it] }
            digits.size == cage.cells.size && !CageChecker.meets(cage, digits)
        }
}
