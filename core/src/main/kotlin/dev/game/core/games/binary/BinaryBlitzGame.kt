package dev.game.core.games.binary

import dev.game.core.Rng
import dev.game.core.game.Category
import dev.game.core.game.Game
import dev.game.core.game.GameInfo
import dev.game.core.game.GameOption
import dev.game.core.game.GameParams
import dev.game.core.game.Outcome
import dev.game.core.game.resolveOptions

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
    val minutes: Int = 1,
) {
    /** The length of the round: [minutes] minutes. */
    val roundMillis: Long get() = minutes * BinaryBlitzGame.ROUND_MILLIS

    /** The right answers that win: ten per minute. */
    val target: Int get() = minutes * BinaryBlitzGame.TARGET

    val remainingMillis: Long get() = (roundMillis - nowMillis).coerceAtLeast(0L)
}

data class BinaryParams(
    override val level: Int,
    override val seed: Long,
    val minutes: Int = 1,
) : GameParams<BinaryState> {
    /** The length of the round: [minutes] minutes. */
    val roundMillis: Long get() = minutes * BinaryBlitzGame.ROUND_MILLIS

    /** The right answers that win: ten per minute. */
    val target: Int get() = minutes * BinaryBlitzGame.TARGET

    override val initialState: BinaryState
        get() = BinaryState(level, seed, BinaryBlitzGame.questionAt(level, seed, index = 0), minutes = minutes)
}

/**
 * A 60-second round of conversions and bitwise operations; an answer is
 * taken as soon as it is right, and the score is the number of right
 * answers (T15).
 */
class BinaryBlitzGame : Game<BinaryParams, BinaryState, BinaryAction> {
    override val info: GameInfo =
        GameInfo(
            "binary-blitz",
            "Blitz binário",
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
    ): BinaryParams = generate(level, seed, resolveOptions(info, level, emptyMap()))

    override fun generate(
        level: Int,
        seed: Long,
        options: Map<String, Int>,
    ): BinaryParams {
        levelRules(level)
        return BinaryParams(level, seed, minutes = options[MINUTES] ?: 1)
    }

    override fun apply(
        state: BinaryState,
        action: BinaryAction,
    ): BinaryState {
        require(outcome(state) == Outcome.Playing) { "the round is over" }
        val now = maxOf(state.nowMillis, action.atMillis)
        val timed = state.copy(nowMillis = now)
        val question = state.question
        return when {
            action !is BinaryAction.Type || now >= state.roundMillis -> timed
            !BinaryChecker.accepts(question.answer, question.answerBase, action.text) -> timed.copy(typed = action.text)
            else -> timed.answered(took = now - state.shownAtMillis)
        }
    }

    /** The state after a right answer that [took] that long: the next question, empty field. */
    private fun BinaryState.answered(took: Long): BinaryState {
        val next = index + 1
        val slowest = took > slowestMillis
        return copy(
            index = next,
            question = questionAt(level, seed, next),
            typed = "",
            shownAtMillis = nowMillis,
            correct = correct + 1,
            answerMillis = answerMillis + took,
            slowestMillis = if (slowest) took else slowestMillis,
            slowestNumber = if (slowest) next else slowestNumber,
        )
    }

    override fun outcome(state: BinaryState): Outcome =
        when {
            state.nowMillis < state.roundMillis -> Outcome.Playing
            state.correct >= state.target -> Outcome.Won
            else -> Outcome.Lost
        }

    override fun metrics(state: BinaryState): Map<String, Int> =
        mapOf(
            "Acertos" to state.correct,
            "Média (ms)" to if (state.correct == 0) 0 else (state.answerMillis / state.correct).toInt(),
            "Mais lenta (ms)" to state.slowestMillis.toInt(),
            "Mais lenta (nº)" to state.slowestNumber,
        )

    companion object {
        /** Length of a round. */
        const val ROUND_MILLIS = 60_000L

        /** The id of the duration option, in minutes (ADR-T22-1). */
        const val MINUTES = "minutes"

        /** The longest match the [MINUTES] option offers. */
        private const val MAX_MINUTES = 3

        /** Right answers that win the round, at every level. */
        const val TARGET = 10

        /** Largest shift amount. */
        const val MAX_SHIFT = 3

        private val BITWISE = listOf(BitOp.AND, BitOp.OR, BitOp.XOR)
        private val SHIFTS = listOf(BitOp.SHL, BitOp.SHR)

        /** Level `n` is `LEVELS[n - 1]` (table in the T15 note). */
        private val LEVELS =
            listOf(
                LevelRules(listOf(QuestionKind.Convert(Base.BINARY, Base.DECIMAL)), bits = 4),
                LevelRules(listOf(QuestionKind.Convert(Base.DECIMAL, Base.BINARY)), bits = 4),
                LevelRules(
                    listOf(QuestionKind.Convert(Base.HEX, Base.DECIMAL), QuestionKind.Convert(Base.DECIMAL, Base.HEX)),
                    bits = 8,
                ),
                LevelRules(BITWISE.map { QuestionKind.Operate(it, Base.BINARY) }, bits = 8),
                LevelRules(SHIFTS.map { QuestionKind.Operate(it, Base.BINARY) }, bits = 8),
                LevelRules((BITWISE + SHIFTS).map { QuestionKind.Operate(it, Base.BINARY) }, bits = 8),
                LevelRules((BITWISE + SHIFTS).map { QuestionKind.Operate(it, Base.HEX) }, bits = 16),
            )

        /** The rules of [level], in `1..7`. */
        fun levelRules(level: Int): LevelRules {
            require(level in 1..LEVELS.size) { "level must be in 1..${LEVELS.size}: $level" }
            return LEVELS[level - 1]
        }

        /** Question number [index] (from 0) of the match at [level] from [seed]. */
        fun questionAt(
            level: Int,
            seed: Long,
            index: Int,
        ): BinaryQuestion {
            require(index >= 0) { "question numbers start at 0: $index" }
            val rules = levelRules(level)
            val rng = Rng(questionSeed(seed, index))
            val largest = (1 shl rules.bits) - 1
            return when (val kind = rules.kinds[rng.nextInt(0, rules.kinds.size - 1)]) {
                is QuestionKind.Convert -> {
                    BinaryQuestion.Conversion(rng.nextInt(0, largest), kind.from, kind.to, rules.bits)
                }

                is QuestionKind.Operate -> {
                    val left = rng.nextInt(0, largest)
                    val right = if (kind.op.isShift) rng.nextInt(1, MAX_SHIFT) else rng.nextInt(0, largest)
                    BinaryQuestion.Operation(kind.op, left, right, kind.base, rules.bits)
                }
            }
        }

        /** The seed of question [index]: the [index]-th value of the match seed's sequence. */
        private fun questionSeed(
            seed: Long,
            index: Int,
        ): Long {
            val rng = Rng(seed)
            repeat(index) { rng.nextLong() }
            return rng.nextLong()
        }
    }
}
