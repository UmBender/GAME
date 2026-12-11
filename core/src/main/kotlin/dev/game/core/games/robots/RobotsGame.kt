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
    ): RobotsParams = RobotsGenerator.generate(level, seed)

    override fun apply(
        state: RobotsState,
        action: RobotsAction,
    ): RobotsState {
        require(outcome(state) == Outcome.Playing) { "the match is over" }
        return when (action) {
            is RobotsAction.Move -> move(state, action)
            RobotsAction.Undo -> undo(state)
            RobotsAction.Restart -> state.copy(robots = state.start, history = emptyList())
            RobotsAction.GiveUp -> state.copy(gaveUp = true)
        }
    }

    override fun outcome(state: RobotsState): Outcome =
        when {
            state.gaveUp -> Outcome.Lost
            state.robots.first() == state.target -> Outcome.Won
            else -> Outcome.Playing
        }

    override fun metrics(state: RobotsState): Map<String, Int> =
        mapOf("Movimentos" to state.moves, "Caminho" to state.history.size, "Par" to state.par)

    /** A move that does not displace the robot changes nothing. */
    private fun move(
        state: RobotsState,
        action: RobotsAction.Move,
    ): RobotsState {
        val stop = RobotsRules.slide(state.board, state.robots, action.robot, action.direction)
        if (stop == state.robots[action.robot]) return state
        return state.copy(
            robots = state.robots.mapIndexed { index, cell -> if (index == action.robot) stop else cell },
            history = state.history.plusElement(state.robots),
            moves = state.moves + 1,
        )
    }

    private fun undo(state: RobotsState): RobotsState {
        val previous = state.history.lastOrNull() ?: return state
        return state.copy(robots = previous, history = state.history.dropLast(1))
    }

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
