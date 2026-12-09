package dev.game.core.games.binary

import dev.game.core.game.Category
import dev.game.core.game.Game
import dev.game.core.game.GameInfo
import dev.game.core.game.GameParams
import dev.game.core.game.Outcome

/** What the player does; [atMillis] counts from the start of the round (ADR-T15-1). */
sealed interface BinaryAction {
    val atMillis: Long

    /** The answer field now reads [text]. */
    data class Type(
        val text: String,
        override val atMillis: Long,
    ) : BinaryAction

    /** Time passes with no key: the screen sends one when the round runs out. */
    data class Tick(
        override val atMillis: Long,
    ) : BinaryAction
}

/**
 * A round of the binary blitz: question number [index] (from 0) is on
 * screen since [shownAtMillis], with [typed] in the answer field; [nowMillis]
 * is the latest time an action brought.
 */
data class BinaryState(
    val level: Int,
    val seed: Long,
    val question: BinaryQuestion,
    val index: Int = 0,
    val typed: String = "",
    val shownAtMillis: Long = 0L,
    val nowMillis: Long = 0L,
    val correct: Int = 0,
    val answerMillis: Long = 0L,
    val slowestMillis: Long = 0L,
    val slowestNumber: Int = 0,
) {
    val remainingMillis: Long get() = TODO()
}

data class BinaryParams(
    override val level: Int,
    override val seed: Long,
) : GameParams<BinaryState> {
    override val initialState: BinaryState get() = TODO()
}

/**
 * A 60-second round of conversions and bitwise operations; an answer is
 * taken as soon as it is right, and the score is the number of right
 * answers (T15).
 */
class BinaryBlitzGame : Game<BinaryParams, BinaryState, BinaryAction> {
    override val info: GameInfo = GameInfo("binary-blitz", "Blitz binário", Category.LOGIC, maxLevel = 7)

    override fun generate(
        level: Int,
        seed: Long,
    ): BinaryParams = TODO()

    override fun apply(
        state: BinaryState,
        action: BinaryAction,
    ): BinaryState = TODO()

    override fun outcome(state: BinaryState): Outcome = TODO()

    override fun metrics(state: BinaryState): Map<String, Int> = TODO()

    companion object {
        /** Length of a round. */
        const val ROUND_MILLIS = 60_000L

        /** Right answers that win the round, at every level. */
        const val TARGET = 10

        /** Largest shift amount. */
        const val MAX_SHIFT = 3

        /** The rules of [level], in `1..7`. */
        fun levelRules(level: Int): LevelRules = TODO()

        /** Question number [index] (from 0) of the match at [level] from [seed]. */
        fun questionAt(
            level: Int,
            seed: Long,
            index: Int,
        ): BinaryQuestion = TODO()
    }
}
