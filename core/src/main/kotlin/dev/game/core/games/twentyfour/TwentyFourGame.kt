package dev.game.core.games.twentyfour

import dev.game.core.game.Category
import dev.game.core.game.Game
import dev.game.core.game.GameInfo
import dev.game.core.game.GameOption
import dev.game.core.game.GameParams
import dev.game.core.game.Outcome

/** What the solutions of a round must be like. */
enum class SolutionRule { WITHOUT_DIVISION, ANY, ONLY_WITH_FRACTIONS }

/** The rounds of a level: numbers in `1..maxNumber` obeying [rule]. */
data class TwentyFourLevel(
    val maxNumber: Int,
    val rule: SolutionRule,
)

/** What the player does; [Combine.atMillis] counts from the start of the match (ADR-T15-1). */
sealed interface TwentyFourAction {
    data class Combine(
        val combination: Combination,
        val atMillis: Long,
    ) : TwentyFourAction

    data object Undo : TwentyFourAction

    data object Restart : TwentyFourAction

    data class Skip(
        val atMillis: Long,
    ) : TwentyFourAction

    data object GiveUp : TwentyFourAction
}

/**
 * A match: the [numbers] of the current round, the [cards] left of them and
 * the [history] of the earlier cards of this round.
 */
data class TwentyFourState(
    val level: Int,
    val seed: Long,
    val rounds: Int,
    val numbers: List<Int>,
    val cards: List<Fraction>,
    val history: List<List<Fraction>> = emptyList(),
    val solved: Int = 0,
    val skipped: Int = 0,
    val gaveUp: Boolean = false,
    val shownAtMillis: Long = 0L,
    val solvedMillis: Long = 0L,
) {
    /** The current round, from 0; equal to [rounds] when all were played. */
    val round: Int get() = solved + skipped

    /** The solved rounds that win: 80 % of [rounds], rounded up. */
    val target: Int get() = TODO()

    /** The last card is not 24: only undo, restart or skip help. */
    val wrong: Boolean get() = TODO()
}

data class TwentyFourParams(
    override val level: Int,
    override val seed: Long,
    val rounds: Int,
) : GameParams<TwentyFourState> {
    override val initialState: TwentyFourState get() = TODO()
}

/**
 * The 24 game: join two cards at a time until one is left, and make it 24,
 * round after round (T23).
 */
class TwentyFourGame : Game<TwentyFourParams, TwentyFourState, TwentyFourAction> {
    override val info: GameInfo =
        GameInfo(
            "twenty_four",
            "Jogo do 24",
            Category.LOGIC,
            maxLevel = LEVELS.size,
            options =
                listOf(
                    GameOption(
                        id = ROUNDS,
                        label = "Rodadas",
                        values = listOf(DEFAULT_ROUNDS, 10, 15),
                        exposed = true,
                        fromLevel = { DEFAULT_ROUNDS },
                    ),
                ),
        )

    override fun generate(
        level: Int,
        seed: Long,
    ): TwentyFourParams = TODO()

    override fun generate(
        level: Int,
        seed: Long,
        options: Map<String, Int>,
    ): TwentyFourParams = TODO()

    override fun apply(
        state: TwentyFourState,
        action: TwentyFourAction,
    ): TwentyFourState = TODO()

    override fun outcome(state: TwentyFourState): Outcome = TODO()

    override fun metrics(state: TwentyFourState): Map<String, Int> = TODO()

    companion object {
        /** The id of the option for the number of rounds (ADR-T22-1). */
        const val ROUNDS = "rounds"

        private const val DEFAULT_ROUNDS = 5

        /** Level `n` is `LEVELS[n - 1]` (table in the T23 note). */
        private val LEVELS =
            listOf(
                TwentyFourLevel(maxNumber = 6, rule = SolutionRule.WITHOUT_DIVISION),
                TwentyFourLevel(maxNumber = 9, rule = SolutionRule.WITHOUT_DIVISION),
                TwentyFourLevel(maxNumber = 9, rule = SolutionRule.ANY),
                TwentyFourLevel(maxNumber = 13, rule = SolutionRule.ANY),
                TwentyFourLevel(maxNumber = 13, rule = SolutionRule.ONLY_WITH_FRACTIONS),
            )

        /** The rounds of [level], in `1..5`. */
        fun levelFor(level: Int): TwentyFourLevel = TODO()

        /** The four numbers of [round] (from 0) of the match at [level] from [seed]. */
        fun roundAt(
            level: Int,
            seed: Long,
            round: Int,
        ): List<Int> = TODO()
    }
}
