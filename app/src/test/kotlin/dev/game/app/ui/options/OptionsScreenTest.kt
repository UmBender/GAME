package dev.game.app.ui.options

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import dev.game.core.game.Category
import dev.game.core.game.GameInfo
import dev.game.core.game.GameOption
import dev.game.core.game.resolveOptions
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class OptionsScreenTest {
    @get:Rule
    val compose = createComposeRule()

    private val side = GameOption("side", "Lado", listOf(3, 4, 5), exposed = true, fromLevel = { it + 2 })
    private val piles = GameOption("piles", "Pilhas", listOf(7, 8), fromLevel = { 7 })
    private val info = GameInfo("g", "Jogo", Category.LOGIC, maxLevel = 3, options = listOf(side, piles))

    @Test
    fun `options button appears only with an exposed option`() {
        var opened = 0
        var options by mutableStateOf(listOf(piles))
        compose.setContent { OptionsButton(options = options, onClick = { opened++ }) }
        compose.onNodeWithTag(OPTIONS_BUTTON_TAG).assertDoesNotExist()

        options = listOf(piles, side)
        compose.onNodeWithText("Opções").assertIsDisplayed().performClick()

        assertEquals(1, opened)
    }

    @Test
    fun `hidden option is never listed`() {
        compose.setContent { OptionsScreen(info = info, level = 1, chosen = emptyMap(), onChoose = {}, onBack = {}) }

        compose.onNodeWithText("Lado").assertIsDisplayed()
        compose.onNodeWithText("Pilhas").assertDoesNotExist()
        compose.onNodeWithText("7").assertDoesNotExist()
    }

    @Test
    fun `chosen value starts the next match with it`() {
        var chosen: Map<String, Int> = emptyMap()
        compose.setContent {
            OptionsScreen(info = info, level = 1, chosen = chosen, onChoose = { chosen = it }, onBack = {})
        }

        compose.onNodeWithText("5").performClick()

        assertEquals(mapOf("side" to 5), chosen)
        assertEquals(mapOf("side" to 5, "piles" to 7), resolveOptions(info, level = 1, chosen = chosen))
    }
}
