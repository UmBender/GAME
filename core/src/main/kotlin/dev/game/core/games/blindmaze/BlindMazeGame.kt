package dev.game.core.games.blindmaze

import dev.game.core.Rng
import dev.game.core.game.Category
import dev.game.core.game.Game
import dev.game.core.game.GameInfo
import dev.game.core.game.GameOption
import dev.game.core.game.Outcome
import dev.game.core.game.resolveOptions
import dev.game.core.grid.Cell

/**
 * Labirinto invisível (T39): a perfect maze flashes briefly, then its interior
 * walls vanish while the player navigates from `(0, 0)` to `(side - 1, side - 1)`
 * from memory.
 */
class BlindMazeGame : Game<BlindMazeParams, BlindMazeState, BlindMazeAction> {
    override val info: GameInfo =
        GameInfo(
            id = "blind_maze",
            name = "Labirinto invisível",
            category = Category.MEMORY,
            maxLevel = MAX_LEVEL,
            options =
                listOf(
                    GameOption(
                        id = SIDE_OPTION,
                        label = "Lado",
                        values = SIDE_VALUES,
                        exposed = true,
                        fromLevel = ::sideFor,
                    ),
                ),
        )

    override fun generate(
        level: Int,
        seed: Long,
    ): BlindMazeParams = generate(level, seed, emptyMap())

    override fun generate(
        level: Int,
        seed: Long,
        options: Map<String, Int>,
    ): BlindMazeParams {
        requireLevel(level)
        val side = resolveOptions(info, level, options).getValue(SIDE_OPTION)
        val walls = carvePerfectMazeWalls(side, Rng(seed))
        return BlindMazeParams(
            level = level,
            seed = seed,
            side = side,
            walls = walls,
            displayMillis = displayMillisFor(level),
            bumpLimit = bumpLimitFor(level),
        )
    }

    override fun apply(
        state: BlindMazeState,
        action: BlindMazeAction,
    ): BlindMazeState {
        if (outcome(state) != Outcome.Playing) return state
        return when (action) {
            BlindMazeAction.GiveUp -> state.copy(gaveUp = true)
            is BlindMazeAction.Tap -> applyTap(state, action)
        }
    }

    override fun outcome(state: BlindMazeState): Outcome =
        when {
            state.gaveUp || state.bumps > state.bumpLimit -> Outcome.Lost
            state.current == state.exit -> Outcome.Won
            else -> Outcome.Playing
        }

    override fun metrics(state: BlindMazeState): Map<String, Int> =
        mapOf(
            "Lado" to state.side,
            "Passos" to state.steps,
            "Batidas" to state.bumps,
        )

    private fun applyTap(
        state: BlindMazeState,
        action: BlindMazeAction.Tap,
    ): BlindMazeState {
        require(action.cell.row in 0 until state.side && action.cell.col in 0 until state.side) {
            "cell out of bounds for ${state.side}x${state.side} board: ${action.cell}"
        }
        if (action.atMillis < state.displayMillis || !BlindMazeRules.isAdjacent(state.current, action.cell)) {
            return state
        }
        return if (BlindMazeRules.hasWall(state.walls, state.current, action.cell)) {
            val wall = MazeWall.between(state.current, action.cell)
            state.copy(
                revealedWalls = state.revealedWalls + wall,
                bumps = state.bumps + 1,
            )
        } else {
            state.copy(
                current = action.cell,
                steps = state.steps + 1,
            )
        }
    }

    companion object {
        const val SIDE_OPTION = "side"
        const val MAX_LEVEL = 5
        val SIDE_VALUES = listOf(5, 6, 7, 8)
        private val LEVEL_SIDES = listOf(5, 5, 6, 7, 8)
        private val LEVEL_DISPLAY_MILLIS = listOf(4500L, 4000L, 3500L, 3000L, 2500L)
        private val LEVEL_BUMP_LIMITS = listOf(5, 4, 3, 2, 1)

        /** Default maze side for [level] in `1..5`. */
        fun sideFor(level: Int): Int {
            requireLevel(level)
            return LEVEL_SIDES[level - 1]
        }

        /** Flash display duration in milliseconds for [level] in `1..5`. */
        fun displayMillisFor(level: Int): Long {
            requireLevel(level)
            return LEVEL_DISPLAY_MILLIS[level - 1]
        }

        /** Maximum allowed wall bumps before losing for [level] in `1..5`. */
        fun bumpLimitFor(level: Int): Int {
            requireLevel(level)
            return LEVEL_BUMP_LIMITS[level - 1]
        }

        private fun requireLevel(level: Int) {
            require(level in 1..MAX_LEVEL) { "level must be in 1..$MAX_LEVEL: $level" }
        }

        private fun carvePerfectMazeWalls(
            side: Int,
            rng: Rng,
        ): Set<MazeWall> {
            val carved = HashSet<MazeWall>()
            val visited = HashSet<Cell>()
            val stack = ArrayDeque<Cell>()
            val origin = Cell(0, 0)
            visited.add(origin)
            stack.addLast(origin)

            while (stack.isNotEmpty()) {
                val current = stack.last()
                val unvisited = BlindMazeRules.orthogonalNeighbors(current, side).filter { it !in visited }
                if (unvisited.isEmpty()) {
                    stack.removeLast()
                } else {
                    val next = unvisited[rng.nextInt(0, unvisited.lastIndex)]
                    carved.add(MazeWall.between(current, next))
                    visited.add(next)
                    stack.addLast(next)
                }
            }

            return allInteriorWalls(side) - carved
        }

        private fun allInteriorWalls(side: Int): Set<MazeWall> =
            buildSet {
                for (row in 0 until side) {
                    for (col in 0 until side) {
                        val cell = Cell(row, col)
                        if (row + 1 < side) add(MazeWall.between(cell, Cell(row + 1, col)))
                        if (col + 1 < side) add(MazeWall.between(cell, Cell(row, col + 1)))
                    }
                }
            }
    }
}
