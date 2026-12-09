package dev.game.core.games.binary

/** A bitwise operation; shifts take a small amount as their right operand. */
enum class BitOp {
    AND,
    OR,
    XOR,
    SHL,
    SHR,
    ;

    val isShift: Boolean get() = TODO()
}

/** A question of the round: its [answer] is typed in [answerBase]. */
sealed interface BinaryQuestion {
    val answer: Int
    val answerBase: Base

    /** The answer as the checker writes it: no leading zeros, capitals. */
    fun canonicalAnswer(): String = TODO()

    /** Write [value] (of [bits] bits), given in [from], in [to]. */
    data class Conversion(
        val value: Int,
        val from: Base,
        val to: Base,
        val bits: Int,
    ) : BinaryQuestion {
        override val answer: Int get() = TODO()
        override val answerBase: Base get() = TODO()
    }

    /** `left op right`, operands of [bits] bits shown and answered in [base]. */
    data class Operation(
        val op: BitOp,
        val left: Int,
        val right: Int,
        val base: Base,
        val bits: Int,
    ) : BinaryQuestion {
        override val answer: Int get() = TODO()
        override val answerBase: Base get() = TODO()
    }
}

/** A kind of question a level draws from. */
sealed interface QuestionKind {
    data class Convert(
        val from: Base,
        val to: Base,
    ) : QuestionKind

    data class Operate(
        val op: BitOp,
        val base: Base,
    ) : QuestionKind
}

/** What a level asks: questions of these [kinds], operands of [bits] bits. */
data class LevelRules(
    val kinds: List<QuestionKind>,
    val bits: Int,
)
