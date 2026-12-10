package dev.game.core.latin

import dev.game.core.Rng
import dev.game.core.grid.Grid

/** Random latin squares: each of `1..N` once in every row and column (T25). */
object LatinSquare {
    /** A [size] × [size] latin square drawn from [rng]; with [blocks] (of the same size), each block is latin too. */
    fun generate(
        size: Int,
        rng: Rng,
        blocks: BlockShape? = null,
    ): Grid<Int> = TODO()
}
