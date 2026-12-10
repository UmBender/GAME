package dev.game.app.ui.match

import androidx.activity.ComponentActivity
import androidx.compose.material3.Text
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import dev.game.app.ui.FAKE_ICON
import dev.game.app.ui.fakePlayable
import dev.game.app.ui.icon.hasGameIcon
import dev.game.core.FakeClock
import dev.game.core.game.FakeGame
import dev.game.core.game.MatchRecord
import dev.game.core.game.MatchResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MatchScreenTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val seed = 8L
    private val target = FakeGame().generate(level = 2, seed = seed).target
    private val clock = FakeClock()
    private val records = mutableListOf<MatchRecord>()

    private fun startMatch() {
        compose.setContent {
            MatchScreen(
                playable = fakePlayable(),
                level = 2,
                seed = seed,
                clock = clock,
                onFinished = { records += it },
            )
        }
    }

    private fun pressBack() {
        compose.runOnUiThread { compose.activity.onBackPressedDispatcher.onBackPressed() }
    }

    @Test
    fun `back during match asks and records abandon`() {
        startMatch()
        compose.onNodeWithText("Somar 1").performClick()
        clock.advance(4_000L)

        pressBack()

        compose.onNodeWithText("Abandonar a partida?").assertIsDisplayed()
        assertTrue("nothing is recorded before confirming", records.isEmpty())
        compose.onNodeWithText("Abandonar").performClick()
        assertEquals(1, records.size)
        val record = records.single()
        assertEquals(MatchResult.Abandoned, record.result)
        assertEquals(2, record.level)
        assertEquals(seed, record.seed)
        assertEquals(4_000L, record.durationMillis)
        assertEquals(mapOf("Jogadas" to 1), record.metrics)
    }

    @Test
    fun `back then continue keeps the match going`() {
        startMatch()

        pressBack()
        compose.onNodeWithText("Continuar").performClick()

        compose.onNodeWithText("Abandonar a partida?").assertDoesNotExist()
        compose.onNodeWithText("Somar 1").performClick()
        compose.onNodeWithText("Total 1 de $target").assertIsDisplayed()
        assertTrue(records.isEmpty())
    }

    @Test
    fun `finishing the match reports its record`() {
        startMatch()
        compose.onNodeWithText("Jogo de teste").assertIsDisplayed()
        compose.onNodeWithText("Nível 2").assertIsDisplayed()
        clock.advance(1_200L)

        compose.onNodeWithText("Estourar").performClick()

        assertEquals(1, records.size)
        assertEquals(MatchResult.Lost, records.single().result)
        assertEquals(1_200L, records.single().durationMillis)
    }

    @Test
    fun `game content reads the match clock`() {
        val matchClock = FakeClock(startMillis = 1_234L)
        val playable =
            PlayableGame(FakeGame(), icon = FAKE_ICON) { _, _ ->
                Text("Relógio ${LocalMatchClock.current.nowMillis()}")
            }

        compose.setContent {
            MatchScreen(playable = playable, level = 1, seed = seed, clock = matchClock, onFinished = {})
        }

        compose.onNodeWithText("Relógio 1234").assertIsDisplayed()
    }

    @Test
    fun `header shows the game icon`() {
        startMatch()

        compose.onNode(hasGameIcon(FAKE_ICON)).assertIsDisplayed()
    }
}
