package dev.game.app.ui

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import dev.game.core.FakeClock
import dev.game.core.game.FakeGame
import dev.game.core.game.MatchRecord
import dev.game.core.game.MatchResult
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class GameAppTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val seeds = ArrayDeque(listOf(11L, 22L))
    private val records = mutableListOf<MatchRecord>()

    private fun launch() {
        compose.setContent {
            GameApp(
                games = listOf(fakePlayable()),
                clock = FakeClock(),
                nextSeed = { seeds.removeFirst() },
                onRecord = { records += it },
            )
        }
        compose.onNodeWithText("Jogo de teste").performClick()
    }

    @Test
    fun `winning a match shows its result`() {
        launch()

        compose.onNodeWithText("Acertar").performClick()

        compose.onNodeWithText("Vitória").assertIsDisplayed()
        compose.onNodeWithText("Nível 1").assertIsDisplayed()
        compose.onNodeWithText("Seed: 11").assertIsDisplayed()
        assertEquals(listOf(MatchResult.Won), records.map { it.result })
    }

    @Test
    fun `again starts a new match with a new seed`() {
        launch()
        compose.onNodeWithText("Estourar").performClick()

        compose.onNodeWithText("De novo").performClick()

        val target = FakeGame().generate(level = 1, seed = 22L).target
        compose.onNodeWithText("Total 0 de $target").assertIsDisplayed()
        compose.onNodeWithText("Acertar").performClick()
        compose.onNodeWithText("Seed: 22").assertIsDisplayed()
        assertEquals(listOf(MatchResult.Lost, MatchResult.Won), records.map { it.result })
    }

    @Test
    fun `back on result returns home`() {
        launch()
        compose.onNodeWithText("Acertar").performClick()

        compose.onNodeWithText("Voltar").performClick()

        compose.onNodeWithText("Lógica").assertIsDisplayed()
        compose.onNodeWithText("Jogo de teste").assertIsDisplayed()
        compose.onNodeWithText("Vitória").assertDoesNotExist()
    }

    @Test
    fun `abandoning a match returns home`() {
        launch()

        compose.waitForIdle()
        compose.runOnUiThread { compose.activity.onBackPressedDispatcher.onBackPressed() }
        compose.onNodeWithText("Abandonar").performClick()

        compose.onNodeWithText("Lógica").assertIsDisplayed()
        compose.onNodeWithText("Abandonar a partida?").assertDoesNotExist()
        assertEquals(listOf(MatchResult.Abandoned), records.map { it.result })
    }
}
