package dev.game.app

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollToNode
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class HomeFlowTest {
    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    @Test
    fun appLaunchesOnHome() {
        compose.onNodeWithText("GAME").assertIsDisplayed()
        compose.onNodeWithText("Memória").assertIsDisplayed()
        compose.onNodeWithText("Senha oculta").assertIsDisplayed()
        compose.onNodeWithText("Span de dígitos").assertIsDisplayed()
        compose.onNode(hasScrollToNodeAction()).performScrollToNode(hasText("Teste do chimpanzé"))
        compose.onNodeWithText("Teste do chimpanzé").assertIsDisplayed()
        compose.onNode(hasScrollToNodeAction()).performScrollToNode(hasText("Blitz binário"))
        compose.onNodeWithText("Lógica").assertIsDisplayed()
        compose.onNodeWithText("Blitz binário").assertIsDisplayed()
        compose.onNode(hasScrollToNodeAction()).performScrollToNode(hasText("Nim contra o app"))
        compose.onNodeWithText("Nim contra o app").assertIsDisplayed()
        compose.onNode(hasScrollToNodeAction()).performScrollToNode(hasText("Apaga-luzes"))
        compose.onNodeWithText("Apaga-luzes").assertIsDisplayed()
        compose.onNode(hasScrollToNodeAction()).performScrollToNode(hasText("Deslizante"))
        compose.onNodeWithText("Deslizante").assertIsDisplayed()
        compose.onNodeWithText("Nenhum jogo ainda").assertDoesNotExist()
    }
}
