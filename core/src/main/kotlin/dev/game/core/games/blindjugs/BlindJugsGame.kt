package dev.game.core.games.blindjugs

import dev.game.core.Rng
import dev.game.core.game.Category
import dev.game.core.game.Game
import dev.game.core.game.GameInfo
import dev.game.core.game.GameOption
import dev.game.core.game.Outcome
import dev.game.core.game.resolveOptions

/**
 * Jarras às cegas (T40): measure a target volume with 2 or 3 jugs whose
 * current volumes stay hidden while the player tracks fills, empties, and pours
 * in working memory.
 */
class BlindJugsGame : Game<BlindJugsParams, BlindJugsState, BlindJugsAction> {
    override val info: GameInfo =
        GameInfo(
            id = "blind_jugs",
            name = "Jarras às cegas",
            category = Category.MEMORY,
            maxLevel = MAX_LEVEL,
            options =
                listOf(
                    GameOption(
                        id = JUG_COUNT_OPTION,
                        label = "Jarras",
                        values = JUG_COUNT_VALUES,
                        exposed = false,
                        fromLevel = ::jugCountFor,
                    ),
                ),
        )

    override fun generate(
        level: Int,
        seed: Long,
    ): BlindJugsParams = generate(level, seed, emptyMap())

    override fun generate(
        level: Int,
        seed: Long,
        options: Map<String, Int>,
    ): BlindJugsParams {
        requireLevel(level)
        val jugCount = resolveOptions(info, level, options).getValue(JUG_COUNT_OPTION)
        val minRange = minStepsRangeFor(level)
        val rng = Rng(seed)

        while (true) {
            val capacities = drawDistinctCapacities(jugCount, rng)
            val reachable = BlindJugsRules.reachableTargets(capacities)
            val candidates = reachable.filterValues { it in minRange }.keys.sorted()
            if (candidates.isNotEmpty()) {
                val target = candidates[rng.nextInt(0, candidates.lastIndex)]
                val minMoves = reachable.getValue(target)
                return BlindJugsParams(
                    level = level,
                    seed = seed,
                    capacities = capacities,
                    target = target,
                    minMoves = minMoves,
                    moveLimit = moveLimitFor(level, minMoves),
                )
            }
        }
    }

    override fun apply(
        state: BlindJugsState,
        action: BlindJugsAction,
    ): BlindJugsState {
        if (outcome(state) != Outcome.Playing) return state
        return when (action) {
            is BlindJugsAction.Fill -> {
                advanceMove(state, BlindJugsRules.fill(state.volumes, state.capacities, action.index))
            }

            is BlindJugsAction.Empty -> {
                advanceMove(state, BlindJugsRules.empty(state.volumes, action.index))
            }

            is BlindJugsAction.Pour -> {
                val nextVolumes = BlindJugsRules.pour(state.volumes, state.capacities, action.from, action.to)
                if (action.from == action.to) state else advanceMove(state, nextVolumes)
            }

            is BlindJugsAction.Declare -> {
                require(action.index in state.capacities.indices)
                val won = state.volumes[action.index] == state.target
                state.copy(declaredJug = action.index, volumesRevealed = !won)
            }

            BlindJugsAction.GiveUp -> {
                state.copy(gaveUp = true, volumesRevealed = true)
            }
        }
    }

    override fun outcome(state: BlindJugsState): Outcome =
        when {
            state.gaveUp || state.moves > state.moveLimit -> {
                Outcome.Lost
            }

            state.declaredJug != null -> {
                if (state.volumes[state.declaredJug] == state.target) Outcome.Won else Outcome.Lost
            }

            else -> {
                Outcome.Playing
            }
        }

    override fun metrics(state: BlindJugsState): Map<String, Int> =
        mapOf(
            "Alvo" to state.target,
            "Jogadas" to state.moves,
            "Mínimo" to state.minMoves,
        )

    private fun advanceMove(
        state: BlindJugsState,
        nextVolumes: List<Int>,
    ): BlindJugsState {
        val nextMoves = state.moves + 1
        return state.copy(
            volumes = nextVolumes,
            moves = nextMoves,
            volumesRevealed = nextMoves > state.moveLimit,
        )
    }

    private fun drawDistinctCapacities(
        jugCount: Int,
        rng: Rng,
    ): List<Int> {
        val pool = (MIN_CAPACITY..MAX_CAPACITY).toMutableList()
        repeat(jugCount) { i ->
            val j = rng.nextInt(i, pool.lastIndex)
            val tmp = pool[i]
            pool[i] = pool[j]
            pool[j] = tmp
        }
        return pool.take(jugCount)
    }

    companion object {
        const val JUG_COUNT_OPTION = "jugCount"
        const val MAX_LEVEL = 5
        const val MIN_CAPACITY = 3
        const val MAX_CAPACITY = 12

        @JvmField
        val JUG_COUNT_VALUES = listOf(2, 3)

        private val LEVEL_JUG_COUNTS = listOf(2, 2, 2, 3, 3)
        private val LEVEL_MIN_STEPS = listOf(2..3, 4..5, 6..7, 4..5, 6..8)
        private val LEVEL_MOVE_SLACK = listOf(4, 4, 4, 5, 5)

        private fun requireLevel(level: Int) {
            require(level in 1..MAX_LEVEL) { "level must be in 1..$MAX_LEVEL: $level" }
        }

        /** Hidden jug count for [level] in `1..5`. */
        fun jugCountFor(level: Int): Int {
            requireLevel(level)
            return LEVEL_JUG_COUNTS[level - 1]
        }

        /** Required BFS minimum step range for [level] in `1..5`. */
        fun minStepsRangeFor(level: Int): IntRange {
            requireLevel(level)
            return LEVEL_MIN_STEPS[level - 1]
        }

        /** Maximum allowed operations for [level] given [minMoves]. */
        fun moveLimitFor(
            level: Int,
            minMoves: Int,
        ): Int {
            requireLevel(level)
            return minMoves + LEVEL_MOVE_SLACK[level - 1]
        }
    }
}
