package dev.game.core.games.digitspan

import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

class DigitSpanCheckerTest {
    /** "3141" is `[3, 1, 4, 1]`. */
    private fun digits(text: String): List<Int> = text.map { it.digitToInt() }

    @Test
    fun `checker finds the first wrong position`() {
        // shown, mode, typed, first wrong position (1-based) or null
        val cases =
            listOf(
                Triple("3815", SpanMode.DIRECT, "3815") to null,
                Triple("3815", SpanMode.REVERSE, "5183") to null,
                Triple("3815", SpanMode.DIRECT, "3851") to 3,
                Triple("3815", SpanMode.DIRECT, "4815") to 1,
                Triple("3815", SpanMode.DIRECT, "381") to 4,
                Triple("3815", SpanMode.DIRECT, "38150") to 5,
                Triple("3815", SpanMode.DIRECT, "") to 1,
                Triple("3815", SpanMode.REVERSE, "3815") to 1,
                Triple("3815", SpanMode.REVERSE, "5138") to 3,
                Triple("121", SpanMode.REVERSE, "121") to null,
            )

        cases.forEach { (case, expected) ->
            val (shown, mode, typed) = case
            withClue("$shown $mode typed $typed") {
                DigitSpanChecker.firstError(mode.expected(digits(shown)), digits(typed)) shouldBe expected
            }
        }
    }

    @Test
    fun `mode orders the expected answer`() {
        SpanMode.DIRECT.expected(digits("123")) shouldBe digits("123")
        SpanMode.REVERSE.expected(digits("123")) shouldBe digits("321")
    }
}
