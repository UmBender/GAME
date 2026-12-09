package dev.game.app

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class HomeScreenTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun `home shows empty game list`() {
        compose.setContent { HomeScreen() }

        compose.onNodeWithText("GAME").assertIsDisplayed()
        compose.onNodeWithText("Nenhum jogo ainda").assertIsDisplayed()
    }
}
