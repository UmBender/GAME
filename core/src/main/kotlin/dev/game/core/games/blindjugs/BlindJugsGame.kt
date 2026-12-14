package dev.game.core.games.blindjugs

import dev.game.core.game.Category
import dev.game.core.game.Game
import dev.game.core.game.GameInfo
import dev.game.core.game.GameOption
import dev.game.core.game.Outcome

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
    ): BlindJugsParams = TODO("T40 step 5")

    override fun apply(
        state: BlindJugsState,
        action: BlindJugsAction,
    ): BlindJugsState = TODO("T40 step 5")

    override fun outcome(state: BlindJugsState): Outcome = TODO("T40 step 5")

    override fun metrics(state: BlindJugsState): Map<String, Int> = TODO("T40 step 5")

    companion object {
        const val JUG_COUNT_OPTION = "jugCount"
        const val MAX_LEVEL = 5
        const val MIN_CAPACITY = 3
        const val MAX_CAPACITY = 12
        val JUG_COUNT_VALUES = listOf(2, 3)

        private val LEVEL_JUG_COUNTS = listOf(2, 2, 2, 3, 3)

        /** Hidden jug count for [level] in `1..5`. */
        fun jugCountFor(level: Int): Int {
            require(level in 1..MAX_LEVEL) { "level must be in 1..$MAX_LEVEL: $level" }
            return LEVEL_JUG_COUNTS[level - 1]
        }

        /** Required BFS minimum step range for [level] in `1..5`. */
        fun minStepsRangeFor(level: Int): IntRange = TODO("T40 step 5")

        /** Maximum allowed operations for [level] given [minMoves]. */
        fun moveLimitFor(
            level: Int,
            minMoves: Int,
        ): Int = TODO("T40 step 5")
    }
}
