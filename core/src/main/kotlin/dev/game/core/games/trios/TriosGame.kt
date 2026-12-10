package dev.game.core.games.trios

import dev.game.core.game.Category
import dev.game.core.game.Game
import dev.game.core.game.GameInfo
import dev.game.core.game.GameOption
import dev.game.core.game.GameParams
import dev.game.core.game.Outcome
import dev.game.core.game.resolveOptions

/** The numbers of a level (table in the T27 note). */
data class TriosLevel(
    val attributes: Int,
    val tableSize: Int,
    val targetPerMinute: Int,
)

/** What the player does; [atMillis] counts from the start of the round (ADR-T15-1). */
sealed interface TriosAction {
    val atMillis: Long

    /** Selects, or unselects, the card at table position [index]. */
    data class Pick(
        val index: Int,
        override val atMillis: Long,
    ) : TriosAction

    /** Time passes: the screen sends one when the round runs out. */
    data class Tick(
        override val atMillis: Long,
    ) : TriosAction

    data class GiveUp(
        override val atMillis: Long,
    ) : TriosAction
}

/** A round of trios; [lastFoundMillis] is when the latest trio was found. */
data class TriosState(
    val level: Int,
    val seed: Long,
    val deal: Deal,
    val minutes: Int = 1,
    val selected: Set<Int> = emptySet(),
    val found: Int = 0,
    val mistakes: Int = 0,
    val nowMillis: Long = 0L,
    val lastFoundMillis: Long = 0L,
    val gaveUp: Boolean = false,
) {
    /** The length of the round: [minutes] minutes. */
    val roundMillis: Long get() = minutes * TriosGame.MINUTE_MILLIS

    /** The trios that win: the level's target per minute. */
    val target: Int get() = minutes * TriosGame.levelRules(level).targetPerMinute
}

data class TriosParams(
    override val level: Int,
    override val seed: Long,
    val minutes: Int = 1,
) : GameParams<TriosState> {
    override val initialState: TriosState
        get() = TriosState(level, seed, TriosDealer.deal(level, seed), minutes = minutes)
}

/** Find as many trios on the table as the target asks before time runs out (T27). */
class TriosGame : Game<TriosParams, TriosState, TriosAction> {
    override val info: GameInfo =
        GameInfo(
            "trios",
            "Trincas",
            Category.LOGIC,
            maxLevel = LEVELS.size,
            options =
                listOf(
                    GameOption(
                        id = MINUTES,
                        label = "Duração",
                        values = (1..MAX_MINUTES).toList(),
                        valueTexts = mapOf(1 to "1 minuto", 2 to "2 minutos", MAX_MINUTES to "$MAX_MINUTES minutos"),
                        exposed = true,
                        fromLevel = { 1 },
                    ),
                ),
        )

    override fun generate(
        level: Int,
        seed: Long,
    ): TriosParams = generate(level, seed, resolveOptions(info, level, emptyMap()))

    override fun generate(
        level: Int,
        seed: Long,
        options: Map<String, Int>,
    ): TriosParams = TODO()

    override fun apply(
        state: TriosState,
        action: TriosAction,
    ): TriosState = TODO()

    override fun outcome(state: TriosState): Outcome = TODO()

    override fun metrics(state: TriosState): Map<String, Int> = TODO()

    companion object {
        /** The id of the duration option, in minutes (ADR-T22-1). */
        const val MINUTES = "minutes"

        const val MINUTE_MILLIS = 60_000L

        /** The longest match the [MINUTES] option offers. */
        private const val MAX_MINUTES = 3

        /** Level `n` is `LEVELS[n - 1]`. */
        private val LEVELS =
            listOf(
                TriosLevel(attributes = 3, tableSize = 9, targetPerMinute = 4),
                TriosLevel(attributes = 4, tableSize = 12, targetPerMinute = 3),
                TriosLevel(attributes = 4, tableSize = 12, targetPerMinute = 4),
                TriosLevel(attributes = 4, tableSize = 12, targetPerMinute = 5),
            )

        /** The rules of [level], in `1..4`. */
        fun levelRules(level: Int): TriosLevel {
            require(level in 1..LEVELS.size) { "level must be in 1..${LEVELS.size}: $level" }
            return LEVELS[level - 1]
        }
    }
}
