package dev.game.core.games.cages

import kotlin.math.abs

/** Whether the digits of one cage reach its target. */
object CageChecker {
    /** True when [values], one for each cell of [cage] in any order, give its target. */
    fun meets(
        cage: Cage,
        values: List<Int>,
    ): Boolean =
        when (cage.op) {
            null -> values.singleOrNull() == cage.target
            CageOp.ADD -> values.sum() == cage.target
            CageOp.SUBTRACT -> values.size == 2 && abs(values[0] - values[1]) == cage.target
            CageOp.MULTIPLY -> values.fold(1, Int::times) == cage.target
            CageOp.DIVIDE -> values.size == 2 && values.max() == values.min() * cage.target
        }
}
