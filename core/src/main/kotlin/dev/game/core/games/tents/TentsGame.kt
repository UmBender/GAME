package dev.game.core.games.tents

import dev.game.core.Rng
import dev.game.core.game.Category
import dev.game.core.game.Game
import dev.game.core.game.GameInfo
import dev.game.core.game.GameOption
import dev.game.core.game.Outcome
import dev.game.core.grid.Cell
import dev.game.core.grid.Grid
import dev.game.core.grid.neighbors4
import dev.game.core.grid.neighbors8

/** Tents and Trees: place tents next to trees with no touching tents and matching border totals (T44). */
class TentsGame : Game<TentsParams, TentsState, TentsAction> {
    override val info: GameInfo =
        GameInfo(
            id = "tents",
            name = "Barracas e árvores",
            category = Category.LOGIC,
            maxLevel = LEVELS.size,
            options =
                listOf(
                    GameOption(
                        id = SIDE,
                        label = "Lado",
                        values = SIDES,
                        exposed = true,
                        fromLevel = { LEVELS[it - 1].side },
                    ),
                ),
        )

    override fun generate(
        level: Int,
        seed: Long,
    ): TentsParams = generate(level, seed, emptyMap())

    override fun generate(
        level: Int,
        seed: Long,
        options: Map<String, Int>,
    ): TentsParams {
        val spec = levelSpec(level)
        val side = options[SIDE] ?: spec.side
        requireValidSide(side)
        val rng = Rng(seed)
        val (trees, solution) = generateLayout(side, targetTents(level, side), rng)
        val fullRowTargets = (0 until side).map { r -> solution.count { it.row == r } }
        val fullColTargets = (0 until side).map { c -> solution.count { it.col == c } }
        val revealed = distinctSample(rng, (0 until 2 * side).toList(), clueCount(level, side)).toSet()
        val rowTargets = fullRowTargets.mapIndexed { r, target -> target.takeIf { r in revealed } }
        val colTargets = fullColTargets.mapIndexed { c, target -> target.takeIf { side + c in revealed } }
        return TentsParams(
            level = level,
            seed = seed,
            trees = trees,
            rowTargets = rowTargets,
            colTargets = colTargets,
            solution = solution,
        )
    }

    override fun apply(
        state: TentsState,
        action: TentsAction,
    ): TentsState {
        require(outcome(state) == Outcome.Playing) { "the match is over" }
        return when (action) {
            is TentsAction.Tap -> tap(state, action.cell)
            TentsAction.GiveUp -> state.copy(gaveUp = true)
        }
    }

    override fun outcome(state: TentsState): Outcome =
        when {
            state.gaveUp -> Outcome.Lost
            TentsRules.solves(state.trees, state.marks, state.rowTargets, state.colTargets) -> Outcome.Won
            else -> Outcome.Playing
        }

    override fun metrics(state: TentsState): Map<String, Int> =
        mapOf(
            "Lado" to state.side,
            "Jogadas" to state.moves,
            "Barracas" to state.tentCount,
        )

    private fun tap(
        state: TentsState,
        cell: Cell,
    ): TentsState {
        if (state.trees[cell]) return state
        val nextMark =
            when (state.marks[cell]) {
                CellMark.EMPTY -> CellMark.TENT
                CellMark.TENT -> CellMark.GRASS
                CellMark.GRASS -> CellMark.EMPTY
            }
        return state.copy(
            marks = state.marks.set(cell, nextMark),
            moves = state.moves + 1,
        )
    }

    private data class TentsLevel(
        val side: Int,
        val tentPercent: Int,
        val cluePercent: Int,
    )

    companion object {
        /** The id of the grid side option (ADR-T22-1). */
        const val SIDE = "side"

        private const val PERCENT_DENOMINATOR = 100
        private const val MIX_STEPS = 8
        private val SIDES = listOf(6, 8, 10)
        private val LEVELS =
            listOf(
                TentsLevel(side = 6, tentPercent = 14, cluePercent = 100),
                TentsLevel(side = 6, tentPercent = 20, cluePercent = 100),
                TentsLevel(side = 8, tentPercent = 17, cluePercent = 100),
                TentsLevel(side = 8, tentPercent = 18, cluePercent = 85),
                TentsLevel(side = 10, tentPercent = 18, cluePercent = 80),
            )

        /** Number of tents/trees placed on a [side] × [side] board at [level]. */
        fun targetTents(
            level: Int,
            side: Int,
        ): Int {
            requireValidSide(side)
            return side * side * levelSpec(level).tentPercent / PERCENT_DENOMINATOR
        }

        /** Number of border clues revealed on a [side] × [side] board at [level]. */
        fun clueCount(
            level: Int,
            side: Int,
        ): Int {
            requireValidSide(side)
            return 2 * side * levelSpec(level).cluePercent / PERCENT_DENOMINATOR
        }

        private fun levelSpec(level: Int): TentsLevel {
            require(level in 1..LEVELS.size) { "level must be in 1..${LEVELS.size}: $level" }
            return LEVELS[level - 1]
        }

        private fun requireValidSide(side: Int) {
            require(side in SIDES) { "side must be one of $SIDES: $side" }
        }

        private fun generateLayout(
            side: Int,
            target: Int,
            rng: Rng,
        ): Pair<Grid<Boolean>, Set<Cell>> {
            val board = Grid.of(side, side) { false }
            val evenAnchors =
                (0 until side step 2).flatMap { r ->
                    (0 until side step 2).map { c -> Cell(r, c) }
                }
            val pairs =
                distinctSample(rng, evenAnchors, target)
                    .map { tent ->
                        val tree =
                            if (rng.nextInt(0, 1) == 0) {
                                Cell(tent.row + 1, tent.col)
                            } else {
                                Cell(tent.row, tent.col + 1)
                            }
                        tent to tree
                    }.toMutableList()
            val tents = pairs.mapTo(mutableSetOf()) { it.first }
            val trees = pairs.mapTo(mutableSetOf()) { it.second }
            val allCells = board.cells
            repeat(target * MIX_STEPS) {
                val index = rng.nextInt(0, pairs.lastIndex)
                val (oldTent, oldTree) = pairs[index]
                tents.remove(oldTent)
                trees.remove(oldTree)
                val validTents =
                    allCells.filter { cell ->
                        cell !in tents &&
                            cell !in trees &&
                            board.neighbors8(cell).none { it in tents } &&
                            board.neighbors4(cell).any { it !in tents && it !in trees }
                    }
                val newTent = validTents[rng.nextInt(0, validTents.lastIndex)]
                val freeNeighbors = board.neighbors4(newTent).filter { it !in tents && it !in trees }
                val newTree = freeNeighbors[rng.nextInt(0, freeNeighbors.lastIndex)]
                pairs[index] = newTent to newTree
                tents.add(newTent)
                trees.add(newTree)
            }
            return Grid.of(side, side) { it in trees } to tents.toSet()
        }

        private fun <T> distinctSample(
            rng: Rng,
            items: List<T>,
            count: Int,
        ): List<T> {
            val pool = items.toMutableList()
            for (index in 0 until count) {
                val other = rng.nextInt(index, pool.lastIndex)
                pool[index] = pool[other].also { pool[other] = pool[index] }
            }
            return pool.take(count)
        }
    }
}
