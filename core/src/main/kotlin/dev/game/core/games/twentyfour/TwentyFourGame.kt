package dev.game.core.games.twentyfour

import dev.game.core.Rng
import dev.game.core.game.Category
import dev.game.core.game.Game
import dev.game.core.game.GameInfo
import dev.game.core.game.GameOption
import dev.game.core.game.GameParams
import dev.game.core.game.Outcome
import java.util.concurrent.ConcurrentHashMap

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
    val target: Int get() = (rounds * WIN_NUMERATOR + WIN_DENOMINATOR - 1) / WIN_DENOMINATOR

    /** The last card is not 24: only undo, restart or skip help. */
    val wrong: Boolean get() = cards.size == 1 && cards.single() != TwentyFourSolver.TARGET

    private companion object {
        const val WIN_NUMERATOR = 4
        const val WIN_DENOMINATOR = 5
    }
}

data class TwentyFourParams(
    override val level: Int,
    override val seed: Long,
    val rounds: Int,
) : GameParams<TwentyFourState> {
    override val initialState: TwentyFourState
        get() {
            val numbers = TwentyFourGame.roundAt(level, seed, 0)
            return TwentyFourState(level, seed, rounds, numbers, cardsOf(numbers))
        }
}

private fun cardsOf(numbers: List<Int>): List<Fraction> = numbers.map { Fraction.of(it.toLong()) }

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
                        values = listOf(DEFAULT_ROUNDS, MEDIUM_ROUNDS, LONG_ROUNDS),
                        exposed = true,
                        fromLevel = { DEFAULT_ROUNDS },
                    ),
                ),
        )

    override fun generate(
        level: Int,
        seed: Long,
    ): TwentyFourParams = generate(level, seed, emptyMap())

    override fun generate(
        level: Int,
        seed: Long,
        options: Map<String, Int>,
    ): TwentyFourParams {
        levelFor(level)
        return TwentyFourParams(level, seed, rounds = options[ROUNDS] ?: DEFAULT_ROUNDS)
    }

    override fun apply(
        state: TwentyFourState,
        action: TwentyFourAction,
    ): TwentyFourState {
        require(outcome(state) == Outcome.Playing) { "the match is over" }
        return when (action) {
            is TwentyFourAction.Combine -> {
                combined(state, action)
            }

            TwentyFourAction.Undo -> {
                if (state.history.isEmpty()) {
                    state
                } else {
                    state.copy(cards = state.history.last(), history = state.history.dropLast(1))
                }
            }

            TwentyFourAction.Restart -> {
                state.copy(cards = cardsOf(state.numbers), history = emptyList())
            }

            is TwentyFourAction.Skip -> {
                nextRound(state.copy(skipped = state.skipped + 1), action.atMillis)
            }

            TwentyFourAction.GiveUp -> {
                state.copy(gaveUp = true)
            }
        }
    }

    override fun outcome(state: TwentyFourState): Outcome =
        when {
            state.gaveUp -> Outcome.Lost
            state.round < state.rounds -> Outcome.Playing
            state.solved >= state.target -> Outcome.Won
            else -> Outcome.Lost
        }

    override fun metrics(state: TwentyFourState): Map<String, Int> =
        mapOf(
            "Acertos" to state.solved,
            "Pulos" to state.skipped,
            "Média (ms)" to if (state.solved == 0) 0 else (state.solvedMillis / state.solved).toInt(),
        )

    /** [state] after a move; a division by zero changes nothing, and a lone 24 solves the round. */
    private fun combined(
        state: TwentyFourState,
        action: TwentyFourAction.Combine,
    ): TwentyFourState {
        val cards = combine(state.cards, action.combination) ?: return state
        val next = state.copy(cards = cards, history = state.history + listOf(state.cards))
        return if (cards == listOf(TwentyFourSolver.TARGET)) solvedRound(next, action.atMillis) else next
    }

    private fun solvedRound(
        state: TwentyFourState,
        atMillis: Long,
    ): TwentyFourState {
        val solvedMillis = state.solvedMillis + atMillis - state.shownAtMillis
        return nextRound(state.copy(solved = state.solved + 1, solvedMillis = solvedMillis), atMillis)
    }

    /** Deals the round [state] now counts; after the last one the cards stay. */
    private fun nextRound(
        state: TwentyFourState,
        atMillis: Long,
    ): TwentyFourState {
        if (state.round == state.rounds) return state.copy(history = emptyList())
        val numbers = roundAt(state.level, state.seed, state.round)
        return state.copy(numbers = numbers, cards = cardsOf(numbers), history = emptyList(), shownAtMillis = atMillis)
    }

    companion object {
        /** The id of the option for the number of rounds (ADR-T22-1). */
        const val ROUNDS = "rounds"

        private const val DEFAULT_ROUNDS = 5
        private const val MEDIUM_ROUNDS = 10
        private const val LONG_ROUNDS = 15
        private const val CARDS = 4
        private const val MAX_DRAWS = 10_000

        /** What [obeys] said of each sorted hand: a search is slow and the hands are few. */
        private val verdicts = ConcurrentHashMap<Pair<List<Int>, SolutionRule>, Boolean>()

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
        fun levelFor(level: Int): TwentyFourLevel {
            require(level in 1..LEVELS.size) { "level $level outside 1..${LEVELS.size}" }
            return LEVELS[level - 1]
        }

        /** The four numbers of [round] (from 0) of the match at [level] from [seed]. */
        fun roundAt(
            level: Int,
            seed: Long,
            round: Int,
        ): List<Int> {
            val rules = levelFor(level)
            val rng = Rng(roundSeed(seed, round))
            val draws = generateSequence { List(CARDS) { rng.nextInt(1, rules.maxNumber) } }.take(MAX_DRAWS)
            // The order of the cards does not change what can be made of them.
            val numbers = draws.firstOrNull { verdicts.getOrPut(it.sorted() to rules.rule) { obeys(it, rules.rule) } }
            return checkNotNull(numbers) { "no round for level $level, seed $seed, round $round" }
        }

        /** The value number [round] (from 0) of the stream of [seed]. */
        private fun roundSeed(
            seed: Long,
            round: Int,
        ): Long {
            val rng = Rng(seed)
            repeat(round) { rng.nextLong() }
            return rng.nextLong()
        }

        private fun obeys(
            numbers: List<Int>,
            rule: SolutionRule,
        ): Boolean =
            when (rule) {
                SolutionRule.WITHOUT_DIVISION -> {
                    TwentyFourSolver.solve(numbers, Operator.entries.toSet() - Operator.DIVIDE) != null
                }

                SolutionRule.ANY -> {
                    TwentyFourSolver.solve(numbers) != null
                }

                SolutionRule.ONLY_WITH_FRACTIONS -> {
                    TwentyFourSolver.solve(numbers, integersOnly = true) == null &&
                        TwentyFourSolver.solve(numbers) != null
                }
            }
    }
}
