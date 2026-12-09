package dev.game.core.games.hiddencode

import io.kotest.assertions.throwables.shouldThrow
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

class HiddenCodeFeedbackTest {
    /** "1122" is the code `[1, 1, 2, 2]`: one symbol per digit. */
    private fun code(digits: String): List<Int> = digits.map { it.digitToInt() }

    @Test
    fun `feedback counts exact and misplaced symbols`() {
        // secret, guess, exact, misplaced
        val cases =
            listOf(
                Triple("1234", "1234", Feedback(exact = 4, misplaced = 0)),
                Triple("1234", "5678", Feedback(exact = 0, misplaced = 0)),
                Triple("1234", "4321", Feedback(exact = 0, misplaced = 4)),
                Triple("1122", "1212", Feedback(exact = 2, misplaced = 2)),
                Triple("1111", "1234", Feedback(exact = 1, misplaced = 0)),
                Triple("1234", "1111", Feedback(exact = 1, misplaced = 0)),
                Triple("1122", "2211", Feedback(exact = 0, misplaced = 4)),
                Triple("1123", "3111", Feedback(exact = 1, misplaced = 2)),
                Triple("1222", "2111", Feedback(exact = 0, misplaced = 2)),
                Triple("1223", "1322", Feedback(exact = 2, misplaced = 2)),
                Triple("123", "312", Feedback(exact = 0, misplaced = 3)),
                Triple("120", "021", Feedback(exact = 1, misplaced = 2)),
                Triple("000000", "000009", Feedback(exact = 5, misplaced = 0)),
                Triple("012345", "543210", Feedback(exact = 0, misplaced = 6)),
            )

        cases.forEach { (secret, guess, expected) ->
            withClue("$secret vs $guess") {
                feedback(code(secret), code(guess)) shouldBe expected
            }
        }
    }

    @Test
    fun `feedback rejects codes of different lengths`() {
        shouldThrow<IllegalArgumentException> { feedback(code("123"), code("1234")) }
        shouldThrow<IllegalArgumentException> { feedback(code("1234"), code("123")) }
    }
}
