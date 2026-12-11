package dev.game.core.games.bridges

import dev.game.core.Rng
import dev.game.core.game.Category
import dev.game.core.game.Game
import dev.game.core.game.GameInfo
import dev.game.core.game.GameOption
import dev.game.core.game.Outcome

/**
 * Bridges: the player joins numbered islands with straight bridges until
 * every number is met and all islands are connected (T28).
 */
class BridgesGame : Game<BridgesParams, BridgesState, BridgesAction> {
    override val info: GameInfo =
        GameInfo(
            "bridges",
            "Pontes",
            Category.LOGIC,
            maxLevel = LEVELS.size,
            options =
                listOf(
                    GameOption(
                        id = "side",
                        label = "Lado",
                        values = SIDES,
                        exposed = true,
                        fromLevel = { levelFor(it).side },
                    ),
                ),
        )

    override fun generate(
        level: Int,
        seed: Long,
    ): BridgesParams = generate(level, seed, emptyMap())

    /** Grows a board of the option's side (or the level's) with [seed]. */
    override fun generate(
        level: Int,
        seed: Long,
        options: Map<String, Int>,
    ): BridgesParams {
        val rules = levelFor(level)
        val side = options["side"] ?: rules.side
        val solution = BridgesGenerator(Rng(seed), rules, side).solution(islandTarget(level, side))
        val islands =
            solution.keys
                .flatMap { listOf(it.a, it.b) }
                .distinct()
                .associateWith { BridgesRules.degree(solution, it) }
        return BridgesParams(level, seed, side, islands, solution)
    }

    /** A connection the rules refuse leaves the state as it was, without a tap. */
    override fun apply(
        state: BridgesState,
        action: BridgesAction,
    ): BridgesState {
        require(outcome(state) == Outcome.Playing) { "the match is over" }
        return when (action) {
            is BridgesAction.Connect -> connect(state, Link.of(action.first, action.second))
            BridgesAction.GiveUp -> state.copy(gaveUp = true)
        }
    }

    private fun connect(
        state: BridgesState,
        link: Link,
    ): BridgesState =
        if (BridgesRules.canBridge(state.islands.keys, state.bridges, link)) {
            state.copy(
                bridges = BridgesRules.cycle(state.bridges, link, state.doubles),
                taps = state.taps + 1,
            )
        } else {
            state
        }

    /** Lost once the player gave up (ADR-T11-1), won once the bridges solve the board. */
    override fun outcome(state: BridgesState): Outcome =
        when {
            state.gaveUp -> Outcome.Lost
            BridgesRules.solves(state.islands, state.bridges) -> Outcome.Won
            else -> Outcome.Playing
        }

    override fun metrics(state: BridgesState): Map<String, Int> =
        mapOf(
            "Lado" to state.side,
            "Ilhas" to state.islands.size,
            "Toques" to state.taps,
        )

    companion object {
        /** The sides the option offers. */
        private val SIDES = (7..13 step 2).toList()

        /** Level `n` is `LEVELS[n - 1]` (table in the T28 note). */
        private val LEVELS =
            listOf(
                BridgesLevel(side = 7, islandPercent = 12, doubles = false, extraPercent = 0),
                BridgesLevel(side = 7, islandPercent = 15, doubles = true, extraPercent = 0),
                BridgesLevel(side = 9, islandPercent = 18, doubles = true, extraPercent = 10),
                BridgesLevel(side = 11, islandPercent = 20, doubles = true, extraPercent = 20),
                BridgesLevel(side = 13, islandPercent = 22, doubles = true, extraPercent = 30),
            )

        /** The rules of [level], in `1..5`. */
        fun levelFor(level: Int): BridgesLevel {
            require(level in 1..LEVELS.size) { "level must be in 1..${LEVELS.size}: $level" }
            return LEVELS[level - 1]
        }

        /** How many islands a board of [side] aims for at [level]. */
        fun islandTarget(
            level: Int,
            side: Int,
        ): Int = side * side * levelFor(level).islandPercent / PERCENT

        private const val PERCENT = 100
    }
}
