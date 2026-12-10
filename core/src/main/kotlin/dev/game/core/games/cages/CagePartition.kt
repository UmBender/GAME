package dev.game.core.games.cages

import dev.game.core.Rng
import dev.game.core.grid.Cell
import dev.game.core.grid.Grid
import dev.game.core.grid.neighbors4

/** Random cuts of a square board into orthogonally connected cages. */
internal object CagePartition {
    /**
     * The cells of a [size] × [size] board split into connected groups of up
     * to [maxCage] cells, with at most 10 % of the cells left alone. Cuts
     * are drawn from [rng] until one meets that limit.
     */
    fun draw(
        size: Int,
        maxCage: Int,
        rng: Rng,
    ): List<Set<Cell>> {
        val board = Grid.of(size, size) { }
        val maxSingles = size * size / CELLS_PER_SINGLE
        return generateSequence { cut(board, maxCage, rng) }
            .first { cages -> cages.count { it.size == 1 } <= maxSingles }
    }

    private fun cut(
        board: Grid<Unit>,
        maxCage: Int,
        rng: Rng,
    ): List<Set<Cell>> {
        val free = board.cells.toMutableSet()
        val cages = mutableListOf<MutableSet<Cell>>()
        while (free.isNotEmpty()) {
            // Starting at the most enclosed cell leaves few cells stranded.
            val exits = free.associateWith { cell -> board.neighbors4(cell).count { it in free } }
            val fewest = exits.values.min()
            val start = pick(exits.filterValues { it == fewest }.keys.toList(), rng)
            cages.add(grow(board, free, start, rng.nextInt(2, maxCage), rng))
        }
        absorbSingles(board, cages, maxCage)
        return cages
    }

    /** A cage from [start] that takes [free] neighbors until it has [target] cells or none is left. */
    private fun grow(
        board: Grid<Unit>,
        free: MutableSet<Cell>,
        start: Cell,
        target: Int,
        rng: Rng,
    ): MutableSet<Cell> {
        val cage = mutableSetOf(start)
        free.remove(start)
        while (cage.size < target) {
            val frontier = cage.flatMap { board.neighbors4(it) }.distinct().filter { it in free }
            if (frontier.isEmpty()) break
            val next = pick(frontier, rng)
            cage.add(next)
            free.remove(next)
        }
        return cage
    }

    /** Joins each one-cell cage to a neighbor cage that still has room, when there is one. */
    private fun absorbSingles(
        board: Grid<Unit>,
        cages: MutableList<MutableSet<Cell>>,
        maxCage: Int,
    ) {
        cages.filter { it.size == 1 }.forEach { single ->
            val cell = single.first()
            val neighbors = board.neighbors4(cell)
            val host = cages.firstOrNull { it.size < maxCage && neighbors.any(it::contains) }
            if (host != null) {
                cages.remove(single)
                host.add(cell)
            }
        }
    }

    private fun pick(
        cells: List<Cell>,
        rng: Rng,
    ): Cell = cells[rng.nextInt(0, cells.size - 1)]

    private const val CELLS_PER_SINGLE = 10
}
