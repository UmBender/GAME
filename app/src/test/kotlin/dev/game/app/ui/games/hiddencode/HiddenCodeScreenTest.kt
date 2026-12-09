package dev.game.app.ui.games.hiddencode

import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import dev.game.app.ui.GameApp
import dev.game.app.ui.match.MatchScreen
import dev.game.core.FakeClock
import dev.game.core.game.MatchRecord
import dev.game.core.game.MatchResult
import dev.game.core.games.hiddencode.HiddenCodeGame
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/** The smallest common phone: the Robolectric default (320 x 470 dp) is smaller than any target. */
@Config(qualifiers = "w360dp-h640dp")
@RunWith(AndroidJUnit4::class)
class HiddenCodeScreenTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val seed = 42L
    private val records = mutableListOf<MatchRecord>()

    /** The level-1 secret: three of six symbols, none repeated. */
    private val secret = HiddenCodeGame().generate(level = 1, seed = seed).secret

    /** The level of the match on screen; changing it starts a new match. */
    private var level by mutableIntStateOf(1)

    private fun startMatch(firstLevel: Int = 1) {
        level = firstLevel
        compose.setContent {
            MatchScreen(
                playable = hiddenCodePlayable,
                level = this.level,
                seed = seed,
                clock = FakeClock(),
                onFinished = { records += it },
            )
        }
    }

    /** The key of symbol [symbol]: digits 1 to 9, then 0. */
    private fun key(symbol: Int): String = "${(symbol + 1) % 10}"

    /** The code as the screen writes it: "1 2 3". */
    private fun shown(code: List<Int>): String = code.joinToString(" ") { key(it) }

    private fun type(code: List<Int>) {
        code.forEach { compose.onNodeWithText(key(it)).performClick() }
    }

    private fun guess(code: List<Int>) {
        type(code)
        compose.onNodeWithText("Enviar").performClick()
    }

    @Test
    fun `only last guess is shown`() {
        startMatch()
        val first = listOf(0, 0, 0)
        val second = listOf(1, 1, 1)
        compose.onNodeWithText("Nenhum palpite ainda").assertIsDisplayed()

        guess(first)
        compose.onNodeWithText(shown(first)).assertIsDisplayed()
        guess(second)

        compose.onNodeWithText(shown(second)).assertIsDisplayed()
        compose.onNodeWithText(shown(first)).assertDoesNotExist()
        compose.onAllNodesWithText("No lugar:", substring = true).assertCountEquals(1)
        compose.onNodeWithText("Nenhum palpite ainda").assertDoesNotExist()
    }

    @Test
    fun `last guess shows its feedback`() {
        startMatch()

        guess(secret.reversed())

        compose.onNodeWithText(shown(secret.reversed())).assertIsDisplayed()
        compose.onNodeWithText("No lugar: 1 · Fora do lugar: 2").assertIsDisplayed()
    }

    @Test
    fun `screen shows the rules of the level`() {
        startMatch(firstLevel = 1)
        compose.onNodeWithText("3 casas · 6 símbolos · sem repetição").assertIsDisplayed()

        level = 8
        compose.onNodeWithText("6 casas · 10 símbolos · com repetição").assertIsDisplayed()
    }

    @Test
    fun `keypad has one key per symbol of the level`() {
        startMatch(firstLevel = 1)
        (0 until 6).forEach { compose.onNodeWithText(key(it)).assertIsDisplayed() }
        compose.onNodeWithText(key(6)).assertDoesNotExist()
        compose.onNodeWithText(key(9)).assertDoesNotExist()

        level = 8
        (0 until 10).forEach { compose.onNodeWithText(key(it)).assertIsDisplayed() }
    }

    @Test
    fun `send is enabled only with a full code`() {
        startMatch()
        compose.onNodeWithText("_ _ _").assertIsDisplayed()
        compose.onNodeWithText("Enviar").assertIsNotEnabled()

        type(listOf(2, 4))
        compose.onNodeWithText("3 5 _").assertIsDisplayed()
        compose.onNodeWithText("Enviar").assertIsNotEnabled()

        type(listOf(0, 1))
        compose.onNodeWithText("3 5 1").assertIsDisplayed()
        compose.onNodeWithText("Enviar").assertIsEnabled()
    }

    @Test
    fun `erase removes the last symbol`() {
        startMatch()
        type(listOf(2, 4))

        compose.onNodeWithText("Apagar").performClick()

        compose.onNodeWithText("3 _ _").assertIsDisplayed()
        compose.onNodeWithText("Enviar").assertIsNotEnabled()
    }

    @Test
    fun `remaining guesses count down`() {
        startMatch()
        compose.onNodeWithText("Palpites restantes: 10").assertIsDisplayed()

        guess(listOf(0, 0, 0))

        compose.onNodeWithText("Palpites restantes: 9").assertIsDisplayed()
        compose.onNodeWithText("_ _ _").assertIsDisplayed()
    }

    @Test
    fun `guessing the secret wins the match`() {
        startMatch()
        guess(listOf(secret.first(), secret.first(), secret.first()))

        guess(secret)

        assertEquals(listOf(MatchResult.Won), records.map { it.result })
        assertEquals(mapOf("Palpites" to 2, "Casas" to 3, "Símbolos" to 6), records.single().metrics)
    }

    @Test
    fun `lost match reveals the secret on the result`() {
        compose.setContent {
            GameApp(games = listOf(hiddenCodePlayable), clock = FakeClock(), nextSeed = { seed })
        }
        compose.onNodeWithText("Senha oculta").performClick()
        val never = listOf(secret.first(), secret.first(), secret.first())

        repeat(HiddenCodeGame.MAX_GUESSES) { guess(never) }

        compose.onNodeWithText("Derrota").assertIsDisplayed()
        compose.onNodeWithText("Senha: ${shown(secret)}").assertIsDisplayed()
    }
}
