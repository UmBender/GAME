package dev.game.app.ui.games.nback

import androidx.activity.ComponentActivity
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import dev.game.app.ui.match.MatchScreen
import dev.game.core.Clock
import dev.game.core.game.MatchRecord
import dev.game.core.games.nback.NBackGame
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/** The smallest common phone, as in the other game screen tests. */
@Config(qualifiers = "w360dp-h640dp")
@RunWith(AndroidJUnit4::class)
class NBackScreenTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    /** The match clock follows the test's frame clock (ADR-T15-1). */
    private val clock = Clock { compose.mainClock.currentTime }
    private val records = mutableListOf<MatchRecord>()

    /** Level 1: 21 steps. */
    private val stimuli = NBackGame().generate(level = 1, seed = SEED).stimuli

    private fun startMatch() {
        compose.mainClock.autoAdvance = false
        compose.setContent {
            MatchScreen(
                playable = nBackPlayable,
                level = 1,
                seed = SEED,
                clock = clock,
                onFinished = { records += it },
            )
        }
        compose.mainClock.advanceTimeByFrame()
    }

    private fun advance(millis: Long) {
        compose.mainClock.advanceTimeBy(millis)
        compose.mainClock.advanceTimeByFrame()
    }

    private fun assertCell(
        position: Int,
        state: String,
    ) {
        compose
            .onNodeWithContentDescription("Linha ${position / 3 + 1}, coluna ${position % 3 + 1}")
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, state))
    }

    private fun assertLit(step: Int) {
        val stimulus = stimuli[step]
        assertCell(stimulus.position, "Acesa, dígito ${stimulus.digit}")
        (0..8).filter { it != stimulus.position }.forEach { assertCell(it, "Apagada") }
    }

    private fun assertDark() = (0..8).forEach { assertCell(it, "Apagada") }

    private fun assertButton(
        text: String,
        state: String,
    ) {
        compose.onNodeWithText(text).assert(
            SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, state),
        )
    }

    private fun tap(text: String) {
        compose.onNodeWithText(text).performClick()
        compose.mainClock.advanceTimeByFrame()
    }

    @Test
    fun `steps advance with the clock`() {
        startMatch()

        compose.onNodeWithText("N = 1").assertIsDisplayed()
        compose.onNodeWithText("Passo 1 de 21").assertIsDisplayed()
        assertLit(0)

        advance(600)
        assertDark()

        advance(2000)
        compose.onNodeWithText("Passo 2 de 21").assertIsDisplayed()
        assertLit(1)
    }

    @Test
    fun `pressed button stays marked until the next step`() {
        startMatch()

        compose.onNodeWithText("Posição").assertIsDisplayed()
        assertButton("Posição", "Não marcado")
        tap("Posição")

        assertButton("Posição", "Marcado")
        assertButton("Dígito", "Não marcado")

        advance(2600)
        assertButton("Posição", "Não marcado")
    }

    @Test
    fun `match ends after the last step`() {
        startMatch()

        advance(52_000)
        assertEquals(emptyList<MatchRecord>(), records)

        advance(600)
        compose.waitForIdle()

        assertEquals(1, records.size)
        assertEquals(0, records.single().metrics["Precisão da posição (%)"])
    }

    private companion object {
        const val SEED = 7L
    }
}
