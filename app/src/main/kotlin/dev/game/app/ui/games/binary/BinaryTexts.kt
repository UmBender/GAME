package dev.game.app.ui.games.binary

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import dev.game.app.R
import dev.game.core.games.binary.Base
import dev.game.core.games.binary.BinaryBlitzGame
import dev.game.core.games.binary.BinaryQuestion
import dev.game.core.games.binary.BitOp

/** The digits of [base], in capitals: "01", "0123456789" or "0123456789ABCDEF". */
internal fun keysFor(base: Base): List<Char> = ALL_DIGITS.take(base.radix).toList()

/** Whole seconds left at [elapsedMillis], rounded up so the round starts at 1:00. */
internal fun secondsLeftAt(
    elapsedMillis: Long,
    roundMillis: Long = BinaryBlitzGame.ROUND_MILLIS,
): Long {
    val left = (roundMillis - elapsedMillis).coerceAtLeast(0L)
    return (left + MILLIS_PER_SECOND - 1) / MILLIS_PER_SECOND
}

/** Minutes and seconds: 42 is "0:42". */
internal fun formatSeconds(seconds: Long): String =
    "%d:%02d".format(seconds / SECONDS_PER_MINUTE, seconds % SECONDS_PER_MINUTE)

/**
 * The question as the screen writes it. A conversion shows its value with
 * the base as a subscript ("0101₂"); an operation shows both operands in
 * its base ("10110010 AND 01101100") and a shift's amount in decimal.
 */
internal fun questionText(question: BinaryQuestion): String =
    when (question) {
        is BinaryQuestion.Conversion -> {
            val from = question.from
            from.format(question.value, digitsOf(from, question.bits)) + subscript(from.radix)
        }

        is BinaryQuestion.Operation -> {
            val digits = digitsOf(question.base, question.bits)
            val left = question.base.format(question.left, digits)
            val right = if (question.op.isShift) "${question.right}" else question.base.format(question.right, digits)
            "$left ${symbolOf(question.op)} $right"
        }
    }

/** What the question asks: "binário → decimal" or "resposta em binário". */
@Composable
internal fun promptText(question: BinaryQuestion): String =
    when (question) {
        is BinaryQuestion.Conversion -> {
            stringResource(R.string.binary_convert, baseName(question.from), baseName(question.to))
        }

        is BinaryQuestion.Operation -> {
            stringResource(R.string.binary_answer_in, baseName(question.base))
        }
    }

@Composable
private fun baseName(base: Base): String =
    stringResource(
        when (base) {
            Base.BINARY -> R.string.binary_base_binary
            Base.DECIMAL -> R.string.binary_base_decimal
            Base.HEX -> R.string.binary_base_hex
        },
    )

/** Operand width: every bit in binary, a digit per four bits in hexadecimal, no padding in decimal. */
private fun digitsOf(
    base: Base,
    bits: Int,
): Int =
    when (base) {
        Base.BINARY -> bits
        Base.HEX -> (bits + BITS_PER_HEX_DIGIT - 1) / BITS_PER_HEX_DIGIT
        Base.DECIMAL -> 1
    }

private fun symbolOf(op: BitOp): String =
    when (op) {
        BitOp.AND -> "AND"
        BitOp.OR -> "OR"
        BitOp.XOR -> "XOR"
        BitOp.SHL -> "<<"
        BitOp.SHR -> ">>"
    }

/** [radix] in subscript digits: 16 is "₁₆". */
private fun subscript(radix: Int): String = radix.toString().map { SUBSCRIPTS[it - '0'] }.joinToString("")

private const val ALL_DIGITS = "0123456789ABCDEF"
private const val SUBSCRIPTS = "₀₁₂₃₄₅₆₇₈₉"
private const val BITS_PER_HEX_DIGIT = 4
private const val MILLIS_PER_SECOND = 1_000L
private const val SECONDS_PER_MINUTE = 60L
