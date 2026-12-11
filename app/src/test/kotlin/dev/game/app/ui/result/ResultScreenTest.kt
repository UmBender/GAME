package dev.game.app.ui.result

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import dev.game.app.R
import dev.game.app.ui.icon.hasGameIcon
import dev.game.core.game.GameOption
import dev.game.core.game.MatchRecord
import dev.game.core.game.MatchResult
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ResultScreenTest {
    @get:Rule
    val compose = createComposeRule()

    private val won =
        MatchRecord(
            gameId = "fake",
            level = 3,
            seed = 12_345L,
            durationMillis = 65_400L,
            result = MatchResult.Won,
            metrics = mapOf("Jogadas" to 4),
        )

    @Test
    fun `result shows outcome, level and seed`() {
        compose.setContent { ResultScreen(record = won, gameName = "Jogo de teste", onAgain = {}, onBack = {}) }

        compose.onNodeWithText("Jogo de teste").assertIsDisplayed()
        compose.onNodeWithText("Vitória").assertIsDisplayed()
        compose.onNodeWithText("Nível 3").assertIsDisplayed()
        compose.onNodeWithText("Duração: 1:05").assertIsDisplayed()
        compose.onNodeWithText("Jogadas: 4").assertIsDisplayed()
        compose.onNodeWithText("Seed: 12345").assertIsDisplayed()
        compose.onNodeWithText("De novo").assertIsDisplayed()
        compose.onNodeWithText("Voltar").assertIsDisplayed()
    }

    @Test
    fun `result shows defeat`() {
        val lost = won.copy(result = MatchResult.Lost, durationMillis = 3_600_000L)

        compose.setContent { ResultScreen(record = lost, gameName = "Jogo de teste", onAgain = {}, onBack = {}) }

        compose.onNodeWithText("Derrota").assertIsDisplayed()
        compose.onNodeWithText("Duração: 60:00").assertIsDisplayed()
        compose.onNodeWithText("Vitória").assertDoesNotExist()
    }

    @Test
    fun `result buttons trigger again and back`() {
        val clicks = mutableListOf<String>()
        compose.setContent {
            ResultScreen(
                record = won,
                gameName = "Jogo de teste",
                onAgain = { clicks += "again" },
                onBack = { clicks += "back" },
            )
        }

        compose.onNodeWithText("De novo").performClick()
        compose.onNodeWithText("Voltar").performClick()

        assertEquals(listOf("again", "back"), clicks)
    }

    @Test
    fun `result shows level change`() {
        compose.setContent {
            ResultScreen(
                record = won,
                gameName = "Jogo de teste",
                levelChange = LevelChange(from = 3, to = 4),
                onAgain = {},
                onBack = {},
            )
        }

        compose.onNodeWithText("Nível 3 → 4").assertIsDisplayed()
        compose.onNodeWithText("Nível mantido").assertDoesNotExist()
    }

    @Test
    fun `result shows kept level`() {
        compose.setContent {
            ResultScreen(
                record = won,
                gameName = "Jogo de teste",
                levelChange = LevelChange(from = 3, to = 3),
                onAgain = {},
                onBack = {},
            )
        }

        compose.onNodeWithText("Nível mantido").assertIsDisplayed()
        compose.onNodeWithText("Nível 3").assertIsDisplayed()
    }

    @Test
    fun `result shows the revealed text`() {
        val lost = won.copy(result = MatchResult.Lost)

        compose.setContent {
            ResultScreen(
                record = lost,
                gameName = "Jogo de teste",
                reveal = "Senha: 3 1 4",
                onAgain = {},
                onBack = {},
            )
        }

        compose.onNodeWithText("Derrota").assertIsDisplayed()
        compose.onNodeWithText("Senha: 3 1 4").assertIsDisplayed()
    }

    @Test
    fun `header shows the game icon`() {
        compose.setContent {
            ResultScreen(
                record = won,
                gameName = "Jogo de teste",
                gameIcon = R.drawable.ic_game_nim,
                onAgain = {},
                onBack = {},
            )
        }

        compose.onNode(hasGameIcon(R.drawable.ic_game_nim)).assertIsDisplayed()
    }

    @Test
    fun `result shows the match options next to the seed`() {
        val options =
            listOf(
                GameOption("side", "Lado", listOf(3, 4, 5), exposed = true, fromLevel = { 3 }),
                GameOption("field", "Campo", listOf(1, 2), mapOf(1 to "9 × 9, 10 minas"), fromLevel = { 1 }),
            )
        val record = won.copy(options = mapOf("side" to 5, "field" to 1))

        compose.setContent {
            ResultScreen(record = record, gameName = "Jogo de teste", options = options, onAgain = {}, onBack = {})
        }

        compose.onNodeWithText("Seed: 12345").assertIsDisplayed()
        compose.onNodeWithText("Lado: 5").assertIsDisplayed()
        compose.onNodeWithText("Campo: 9 × 9, 10 minas").assertIsDisplayed()
    }
}
