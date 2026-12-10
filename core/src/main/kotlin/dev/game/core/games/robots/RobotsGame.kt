package dev.game.core.games.robots

import dev.game.core.game.Category
import dev.game.core.game.Game
import dev.game.core.game.GameInfo
import dev.game.core.game.Outcome

/**
 * Sliding robots: robots move in straight lines until something stops them,
 * and robot 0 has to stop on the target (T29).
 */
class RobotsGame : Game<RobotsParams, RobotsState, RobotsAction> {
    override val info: GameInfo =
        GameInfo("sliding_robots", "Robôs deslizantes", Category.LOGIC, maxLevel = LEVELS.size)

    override fun generate(
        level: Int,
        seed: Long,
    ): RobotsParams = TODO()

    override fun apply(
        state: RobotsState,
        action: RobotsAction,
    ): RobotsState = TODO()

    override fun outcome(state: RobotsState): Outcome = TODO()

    override fun metrics(state: RobotsState): Map<String, Int> = TODO()

    companion object {
        /** Level `n` is `LEVELS[n - 1]` (table in the T29 note). */
        private val LEVELS =
            listOf(
                RobotsLevel(robots = 1, par = 2..3),
                RobotsLevel(robots = 2, par = 3..4),
                RobotsLevel(robots = 2, par = 5..6),
                RobotsLevel(robots = 3, par = 5..6),
                RobotsLevel(robots = 3, par = 7..8),
            )

        /** The rules of [level], in `1..5`. */
        fun levelFor(level: Int): RobotsLevel {
            require(level in 1..LEVELS.size) { "level must be in 1..${LEVELS.size}: $level" }
            return LEVELS[level - 1]
        }
    }
}
