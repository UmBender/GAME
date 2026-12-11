package dev.game.core.games.binary

import dev.game.core.FakeClock
import dev.game.core.game.Category
import dev.game.core.game.MatchResult
import dev.game.core.game.MatchSession
import dev.game.core.game.Outcome
import dev.game.core.games.binary.BinaryAction.Tick
import dev.game.core.games.binary.BinaryAction.Type
import dev.game.core.games.binary.BitOp.AND
import dev.game.core.games.binary.BitOp.OR
import dev.game.core.games.binary.BitOp.SHL
import dev.game.core.games.binary.BitOp.SHR
import dev.game.core.games.binary.BitOp.XOR
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

class BinaryBlitzGameTest {
    private val game = BinaryBlitzGame()
    private val params = game.generate(level = 1, seed = 7L)
    private val round = BinaryBlitzGame.ROUND_MILLIS

    private fun play(
        vararg actions: BinaryAction,
        state: BinaryState = params.initialState,
    ): BinaryState = actions.fold(state) { current, action -> game.apply(current, action) }

    /** Answers [count] questions right, one every [gapMillis], starting at [fromMillis]. */
    private fun answerRight(
        count: Int,
        state: BinaryState = params.initialState,
        fromMillis: Long = 0L,
        gapMillis: Long = 1_000L,
    ): BinaryState =
        (1..count).fold(state) { current, n ->
            game.apply(current, Type(current.question.canonicalAnswer(), fromMillis + n * gapMillis))
        }

    /** A text that is never the answer: one more than it, in the asked base. */
    private fun wrong(question: BinaryQuestion): String = question.answerBase.format(question.answer + 1)

    @Test
    fun `game is a logic game named binary blitz`() {
        game.info.id shouldBe "binary-blitz"
        game.info.name shouldBe "Blitz binário"
        game.info.category shouldBe Category.LOGIC
        game.info.maxLevel shouldBe 7
    }

    @Test
    fun `levels go from four-bit binary to sixteen-bit operations`() {
        val bitwise = listOf(AND, OR, XOR)
        val shifts = listOf(SHL, SHR)
        val table = (1..game.info.maxLevel).map(BinaryBlitzGame::levelRules)

        table shouldBe
            listOf(
                LevelRules(listOf(QuestionKind.Convert(Base.BINARY, Base.DECIMAL)), bits = 4),
                LevelRules(listOf(QuestionKind.Convert(Base.DECIMAL, Base.BINARY)), bits = 4),
                LevelRules(
                    listOf(QuestionKind.Convert(Base.HEX, Base.DECIMAL), QuestionKind.Convert(Base.DECIMAL, Base.HEX)),
                    bits = 8,
                ),
                LevelRules(bitwise.map { QuestionKind.Operate(it, Base.BINARY) }, bits = 8),
                LevelRules(shifts.map { QuestionKind.Operate(it, Base.BINARY) }, bits = 8),
                LevelRules((bitwise + shifts).map { QuestionKind.Operate(it, Base.BINARY) }, bits = 8),
                LevelRules((bitwise + shifts).map { QuestionKind.Operate(it, Base.HEX) }, bits = 16),
            )
        BinaryBlitzGame.ROUND_MILLIS shouldBe 60_000L
        BinaryBlitzGame.TARGET shouldBe 10
    }

    @Test
    fun `operations compute their answer`() {
        BinaryQuestion.Operation(AND, 0b1100, 0b1010, Base.BINARY, bits = 4).answer shouldBe 0b1000
        BinaryQuestion.Operation(OR, 0b1100, 0b1010, Base.BINARY, bits = 4).answer shouldBe 0b1110
        BinaryQuestion.Operation(XOR, 0b1100, 0b1010, Base.BINARY, bits = 4).answer shouldBe 0b0110
        BinaryQuestion.Operation(SHL, 0b11111111, 3, Base.BINARY, bits = 8).answer shouldBe 0b11111111000
        BinaryQuestion.Operation(SHR, 0b10110010, 2, Base.BINARY, bits = 8).answer shouldBe 0b101100
        BinaryQuestion.Conversion(0xA5, Base.HEX, Base.DECIMAL, bits = 8).answer shouldBe 0xA5
        BinaryQuestion.Conversion(0xA5, Base.HEX, Base.DECIMAL, bits = 8).canonicalAnswer() shouldBe "165"
        BinaryQuestion.Conversion(9, Base.DECIMAL, Base.BINARY, bits = 4).canonicalAnswer() shouldBe "1001"
    }

    @Test
    fun `generate rejects a level outside the game`() {
        shouldThrow<IllegalArgumentException> { game.generate(level = 0, seed = 1L) }
        shouldThrow<IllegalArgumentException> { game.generate(level = 8, seed = 1L) }
        shouldThrow<IllegalArgumentException> { BinaryBlitzGame.questionAt(level = 8, seed = 1L, index = 0) }
    }

    @Test
    fun `round ends at duration`() {
        val almost = play(Tick(round - 1))
        game.outcome(almost) shouldBe Outcome.Playing
        almost.remainingMillis shouldBe 1L

        val over = play(Tick(round), state = almost)

        game.outcome(over) shouldBe Outcome.Lost
        over.remainingMillis shouldBe 0L
    }

    @Test
    fun `reaching target wins`() {
        val ten = answerRight(BinaryBlitzGame.TARGET)
        game.outcome(ten) shouldBe Outcome.Playing

        game.outcome(play(Tick(round), state = ten)) shouldBe Outcome.Won
    }

    @Test
    fun `missing the target loses`() {
        val nine = answerRight(BinaryBlitzGame.TARGET - 1)

        game.outcome(play(Tick(round), state = nine)) shouldBe Outcome.Lost
    }

    @Test
    fun `correct answer moves to the next question`() {
        val first = params.initialState.question
        val typedPart = play(Type(wrong(first), 500L))

        val next = play(Type(first.canonicalAnswer(), 2_000L), state = typedPart)

        next.correct shouldBe 1
        next.index shouldBe 1
        next.question shouldBe BinaryBlitzGame.questionAt(level = 1, seed = 7L, index = 1)
        next.typed shouldBe ""
        next.shownAtMillis shouldBe 2_000L
    }

    @Test
    fun `wrong answer keeps the question and the typed text`() {
        val question = params.initialState.question

        val state = play(Type(wrong(question), 800L))

        state.question shouldBe question
        state.index shouldBe 0
        state.typed shouldBe wrong(question)
        state.correct shouldBe 0
        state.nowMillis shouldBe 800L
    }

    @Test
    fun `answer after the round is ignored`() {
        val nine = answerRight(BinaryBlitzGame.TARGET - 1)

        val late = play(Type(nine.question.canonicalAnswer(), round), state = nine)

        late.correct shouldBe BinaryBlitzGame.TARGET - 1
        game.outcome(late) shouldBe Outcome.Lost
        shouldThrow<IllegalArgumentException> { play(Tick(round + 1), state = late) }
    }

    @Test
    fun `record carries correct and mean time`() {
        val clock = FakeClock()
        val session = MatchSession(game, params, clock)
        val firstQuestion = session.state.question

        session.play(Type(firstQuestion.canonicalAnswer(), 2_000L))
        session.play(Type(wrong(session.state.question), 3_000L))
        session.play(Type(session.state.question.canonicalAnswer(), 7_000L))
        session.play(Type(session.state.question.canonicalAnswer(), 10_000L))
        clock.advance(round)
        session.play(Tick(round))

        val record = session.record()
        record.result shouldBe MatchResult.Lost
        record.durationMillis shouldBe round
        record.metrics shouldBe
            mapOf(
                "Acertos" to 3,
                "Média (ms)" to 3_333,
                "Mais lenta (ms)" to 5_000,
                "Mais lenta (nº)" to 2,
            )
    }

    @Test
    fun `record without correct answers has zero times`() {
        val end = play(Tick(round))

        game.metrics(end) shouldBe
            mapOf("Acertos" to 0, "Média (ms)" to 0, "Mais lenta (ms)" to 0, "Mais lenta (nº)" to 0)
    }

    @Test
    fun `minutes option scales the round and the target`() {
        val params = BinaryBlitzGame().generate(level = 1, seed = 5L, options = mapOf("minutes" to 3))

        params.roundMillis shouldBe 180_000L
        params.target shouldBe 30
        params.initialState.remainingMillis shouldBe 180_000L
    }
}
