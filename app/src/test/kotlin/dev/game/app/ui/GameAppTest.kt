package dev.game.app.ui

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import dev.game.app.ui.icon.hasGameIcon
import dev.game.app.ui.match.PlayableGame
import dev.game.core.FakeClock
import dev.game.core.game.FakeGame
import dev.game.core.game.GameOption
import dev.game.core.game.MatchRecord
import dev.game.core.game.MatchResult
import dev.game.core.progress.GameProgress
import dev.game.core.progress.InMemoryProgressStorage
import dev.game.core.progress.ProgressBook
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

    private val storage = InMemoryProgressStorage()

    private fun launch(playable: PlayableGame<*, *, *> = fakePlayable()) {
        compose.setContent {
            GameApp(
                games = listOf(playable),
                clock = FakeClock(),
                nextSeed = { seeds.removeFirst() },
                storage = storage,
                onRecord = { records += it },
            )
        }
        compose.onNodeWithText("Jogo de teste").performClick()
    }

    @Test
    fun `options chosen during a match are saved and start a new match`() {
        val side = GameOption("side", "Lado", listOf(3, 4, 5), exposed = true, fromLevel = { 3 })
        launch(fakePlayable(FakeGame().info.copy(options = listOf(side))))

        compose.onNodeWithText("Opções").performClick()
        compose.onNodeWithText("5").performClick()
        compose.onNodeWithText("Voltar").performClick()

        assertEquals(mapOf("side" to 5), storage.load().chosenOf("fake"))
        val target = FakeGame().generate(level = 1, seed = 22L).target
        compose.onNodeWithText("Total 0 de $target").assertIsDisplayed()
        assertEquals(emptyList<MatchRecord>(), records)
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
    fun `result shows what the game reveals`() {
        launch()

        compose.onNodeWithText("Estourar").performClick()

        val target = FakeGame().generate(level = 1, seed = 11L).target
        compose.onNodeWithText("Derrota").assertIsDisplayed()
        compose.onNodeWithText("Alvo: $target").assertIsDisplayed()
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

    private fun pressBack() {
        compose.waitForIdle()
        compose.runOnUiThread { compose.activity.onBackPressedDispatcher.onBackPressed() }
    }

    private fun saveProgress(progress: GameProgress) {
        storage.save(ProgressBook(progress = mapOf("fake" to progress)))
    }

    @Test
    fun `match starts at the saved level`() {
        saveProgress(GameProgress(level = 3, best = 4))

        launch()

        val target = FakeGame().generate(level = 3, seed = 11L).target
        compose.onNodeWithText("Nível 3").assertIsDisplayed()
        compose.onNodeWithText("Total 0 de $target").assertIsDisplayed()
    }

    @Test
    fun `saved level above max starts at max`() {
        saveProgress(GameProgress(level = 9, best = 9))

        launch()

        compose.onNodeWithText("Nível 5").assertIsDisplayed()
    }

    @Test
    fun `winning raises the level of the next match`() {
        launch()
        compose.onNodeWithText("Acertar").performClick()

        compose.onNodeWithText("Nível 1 → 2").assertIsDisplayed()
        compose.onNodeWithText("De novo").performClick()

        val target = FakeGame().generate(level = 2, seed = 22L).target
        compose.onNodeWithText("Nível 2").assertIsDisplayed()
        compose.onNodeWithText("Total 0 de $target").assertIsDisplayed()
    }

    @Test
    fun `finished match is saved to storage`() {
        launch()

        compose.onNodeWithText("Acertar").performClick()

        val saved = storage.load()
        assertEquals(records, saved.history)
        assertEquals(GameProgress(level = 2, best = 2), saved.progressOf("fake"))
    }

    @Test
    fun `abandoned match is saved without changing the level`() {
        saveProgress(GameProgress(level = 3, best = 3, lossStreak = 1))
        launch()

        pressBack()
        compose.onNodeWithText("Abandonar").performClick()

        val saved = storage.load()
        assertEquals(listOf(MatchResult.Abandoned), saved.history.map { it.result })
        assertEquals(GameProgress(level = 3, best = 3, lossStreak = 1), saved.progressOf("fake"))
        compose.onNodeWithText("Nível 3 · recorde 3").assertIsDisplayed()
    }

    @Test
    fun `home shows the icon of each installed game`() {
        compose.setContent {
            GameApp(
                games = listOf(fakePlayable()),
                clock = FakeClock(),
                nextSeed = { seeds.removeFirst() },
                storage = storage,
            )
        }

        compose.onNode(hasGameIcon(FAKE_ICON)).assertIsDisplayed()
    }

    @Test
    fun `result screen shows the icon of the game played`() {
        launch()

        compose.onNodeWithText("Acertar").performClick()

        compose.onNodeWithText("Vitória").assertIsDisplayed()
        compose.onNode(hasGameIcon(FAKE_ICON)).assertIsDisplayed()
    }
}
