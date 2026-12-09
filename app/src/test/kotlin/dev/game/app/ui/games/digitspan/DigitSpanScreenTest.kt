package dev.game.app.ui.games.digitspan

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import dev.game.app.ui.match.MatchScreen
import dev.game.core.Clock
import dev.game.core.game.MatchRecord
import dev.game.core.game.MatchResult
import dev.game.core.games.digitspan.DigitSpanGame
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/** The smallest common phone, as in the hidden code screen test (T10). */
@Config(qualifiers = "w360dp-h640dp")
@RunWith(AndroidJUnit4::class)
class DigitSpanScreenTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    /** The match clock follows the test's frame clock (ADR-T04-1, ADR-T15-1). */
    private val clock = Clock { compose.mainClock.currentTime }
    private val records = mutableListOf<MatchRecord>()

    /** Level 1: three digits, each lit 1 s with 250 ms dark between them. */
    private val params = DigitSpanGame().generate(level = 1, seed = SEED)
    private val digits = params.digits
    private val memorizeMillis = 3 * 1_000L + 2 * DigitSpanGame.GAP_MILLIS

    private fun startMatch() {
        compose.mainClock.autoAdvance = false
        compose.setContent {
            MatchScreen(
                playable = digitSpanPlayable,
                level = 1,
                seed = SEED,
                clock = clock,
                onFinished = { records += it },
            )
        }
        frame()
    }

    private fun frame() {
        compose.mainClock.advanceTimeByFrame()
    }

    private fun advance(millis: Long) {
        compose.mainClock.advanceTimeBy(millis)
        frame()
    }

    private fun waitForRecall() {
        advance(memorizeMillis + FRAME_SLACK)
    }

    /** The keypad key of [digit]; the lit digit has the same text but no click. */
    private fun key(digit: Int): SemanticsNodeInteraction = compose.onNode(hasText("$digit") and hasClickAction())

    private fun lit(digit: Int): SemanticsNodeInteraction = compose.onNode(hasText("$digit") and !hasClickAction())

    private fun type(entry: List<Int>) {
        entry.forEach {
            key(it).performClick()
            frame()
        }
    }

    @Test
    fun `full correct entry wins`() {
        startMatch()
        compose.onNodeWithText("Digite na mesma ordem").assertIsDisplayed()
        waitForRecall()

        type(digits)

        assertEquals(listOf(MatchResult.Won), records.map { it.result })
    }

    @Test
    fun `keypad disabled while digits show`() {
        startMatch()

        (0..9).forEach { key(it).assertIsNotEnabled() }
        waitForRecall()

        (0..9).forEach { key(it).assertIsEnabled() }
    }

    @Test
    fun `digits show one at a time`() {
        startMatch()
        lit(digits[0]).assertIsDisplayed()
        lit(digits[1]).assertDoesNotExist()

        advance(1_000L)
        lit(digits[0]).assertDoesNotExist()
        lit(digits[1]).assertDoesNotExist()

        advance(DigitSpanGame.GAP_MILLIS)
        lit(digits[1]).assertIsDisplayed()
        lit(digits[0]).assertDoesNotExist()

        waitForRecall()
        digits.forEach { lit(it).assertDoesNotExist() }
    }

    @Test
    fun `wrong entry loses at its first wrong digit`() {
        startMatch()
        waitForRecall()
        val wrong = listOf(digits[0], (digits[1] + 1) % 10, digits[2])

        type(wrong)

        assertEquals(listOf(MatchResult.Lost), records.map { it.result })
        assertEquals(2, records.single().metrics["Erro na posição"])
    }

    @Test
    fun `erase removes the last digit`() {
        startMatch()
        waitForRecall()
        compose.onNodeWithText("_ _ _").assertIsDisplayed()

        type(digits.take(2))
        compose.onNodeWithText("${digits[0]} ${digits[1]} _").assertIsDisplayed()
        compose.onNodeWithText("Apagar").performClick()
        frame()

        compose.onNodeWithText("${digits[0]} _ _").assertIsDisplayed()
        assertEquals(emptyList<MatchRecord>(), records)
    }

    private companion object {
        const val SEED = 5L
        const val FRAME_SLACK = 50L
    }
}
