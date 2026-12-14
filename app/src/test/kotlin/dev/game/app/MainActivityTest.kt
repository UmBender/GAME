package dev.game.app

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollToNode
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MainActivityTest {
    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    @Test
    fun `main activity lists hidden code under memory`() {
        compose.onNodeWithText("GAME").assertIsDisplayed()
        compose.onNodeWithText("Memória").assertIsDisplayed()
        compose.onNodeWithText("Senha oculta").assertIsDisplayed()
        compose.onNodeWithText("Nenhum jogo ainda").assertDoesNotExist()
    }

    @Test
    fun `main activity lists binary blitz under logic`() {
        // The memory group pushes the logic group below the default Robolectric screen.
        compose.onNode(hasScrollToNodeAction()).performScrollToNode(hasText("Blitz binário"))

        compose.onNodeWithText("Lógica").assertIsDisplayed()
        compose.onNodeWithText("Blitz binário").assertIsDisplayed()
    }

    @Test
    fun `main activity lists nim under logic`() {
        // The home list is longer than the default Robolectric screen; Lógica is asserted above.
        compose.onNode(hasScrollToNodeAction()).performScrollToNode(hasText("Nim contra o app"))

        compose.onNodeWithText("Nim contra o app").assertIsDisplayed()
    }

    @Test
    fun `main activity lists lamps under logic`() {
        // The home list is longer than the default Robolectric screen; Lógica is asserted above.
        compose.onNode(hasScrollToNodeAction()).performScrollToNode(hasText("Lâmpadas"))

        compose.onNodeWithText("Lâmpadas").assertIsDisplayed()
    }

    @Test
    fun `main activity lists lights out under logic`() {
        // The home list is longer than the default Robolectric screen; Lógica is asserted above.
        compose.onNode(hasScrollToNodeAction()).performScrollToNode(hasText("Apaga-luzes"))

        compose.onNodeWithText("Apaga-luzes").assertIsDisplayed()
    }

    @Test
    fun `main activity lists sliding puzzle under logic`() {
        // The home list is longer than the default Robolectric screen; Lógica is asserted above.
        compose.onNode(hasScrollToNodeAction()).performScrollToNode(hasText("Deslizante"))

        compose.onNodeWithText("Deslizante").assertIsDisplayed()
    }

    @Test
    fun `main activity lists minesweeper under logic`() {
        // The home list is longer than the default Robolectric screen; Lógica is asserted above.
        compose.onNode(hasScrollToNodeAction()).performScrollToNode(hasText("Campo minado"))

        compose.onNodeWithText("Campo minado").assertIsDisplayed()
    }

    @Test
    fun `main activity lists sums under logic`() {
        // The home list is longer than the default Robolectric screen; Lógica is asserted above.
        compose.onNode(hasScrollToNodeAction()).performScrollToNode(hasText("Somas de linha e coluna"))

        compose.onNodeWithText("Somas de linha e coluna").assertIsDisplayed()
    }

    @Test
    fun `main activity lists twenty four under logic`() {
        // The home list is longer than the default Robolectric screen; Lógica is asserted above.
        compose.onNode(hasScrollToNodeAction()).performScrollToNode(hasText("Jogo do 24"))

        compose.onNodeWithText("Jogo do 24").assertIsDisplayed()
    }

    @Test
    fun `main activity lists nonogram under logic`() {
        // The home list is longer than the default Robolectric screen; Lógica is asserted above.
        compose.onNode(hasScrollToNodeAction()).performScrollToNode(hasText("Nonograma"))

        compose.onNodeWithText("Nonograma").assertIsDisplayed()
    }

    @Test
    fun `main activity lists trios under logic`() {
        // The home list is longer than the default Robolectric screen; Lógica is asserted above.
        compose.onNode(hasScrollToNodeAction()).performScrollToNode(hasText("Trincas"))

        compose.onNodeWithText("Trincas").assertIsDisplayed()
    }

    @Test
    fun `main activity lists digit span under memory`() {
        compose.onNodeWithText("Memória").assertIsDisplayed()
        compose.onNodeWithText("Span de dígitos").assertIsDisplayed()
    }

    @Test
    fun `main activity lists dual n-back under memory`() {
        compose.onNodeWithText("Memória").assertIsDisplayed()
        compose.onNode(hasScrollToNodeAction()).performScrollToNode(hasText("Dual N-Back"))

        compose.onNodeWithText("Dual N-Back").assertIsDisplayed()
    }

    @Test
    fun `main activity lists visual pattern under memory`() {
        compose.onNodeWithText("Memória").assertIsDisplayed()
        compose.onNode(hasScrollToNodeAction()).performScrollToNode(hasText("Padrão visual"))

        compose.onNodeWithText("Padrão visual").assertIsDisplayed()
    }

    @Test
    fun `main activity lists hidden pairs under memory`() {
        compose.onNodeWithText("Memória").assertIsDisplayed()
        compose.onNode(hasScrollToNodeAction()).performScrollToNode(hasText("Pares ocultos"))

        compose.onNodeWithText("Pares ocultos").assertIsDisplayed()
    }

    @Test
    fun `main activity lists chimp test under memory`() {
        compose.onNodeWithText("Memória").assertIsDisplayed()
        compose.onNode(hasScrollToNodeAction()).performScrollToNode(hasText("Teste do chimpanzé"))

        compose.onNodeWithText("Teste do chimpanzé").assertIsDisplayed()
    }

    @Test
    fun `main activity lists latin blocks under logic`() {
        compose.onNode(hasScrollToNodeAction()).performScrollToNode(hasText("Lógica"))
        compose.onNodeWithText("Lógica").assertIsDisplayed()
        compose.onNode(hasScrollToNodeAction()).performScrollToNode(hasText("Quadrado latino"))

        compose.onNodeWithText("Quadrado latino").assertIsDisplayed()
    }

    @Test
    fun `main activity lists cages under logic`() {
        compose.onNode(hasScrollToNodeAction()).performScrollToNode(hasText("Lógica"))
        compose.onNodeWithText("Lógica").assertIsDisplayed()
        compose.onNode(hasScrollToNodeAction()).performScrollToNode(hasText("Gaiolas aritméticas"))

        compose.onNodeWithText("Gaiolas aritméticas").assertIsDisplayed()
    }

    @Test
    fun `legacy options of an installed game follow its level`() {
        assertEquals(mapOf("side" to 4), legacyOptionsOf("lights-out", level = 2))
    }

    @Test
    fun `legacy options above the max level use the max level`() {
        assertEquals(mapOf("side" to 7), legacyOptionsOf("lights-out", level = 99))
    }

    @Test
    fun `legacy options of an unknown game are empty`() {
        assertEquals(emptyMap<String, Int>(), legacyOptionsOf("gone", level = 1))
    }

    @Test
    fun `main activity lists bridges under logic`() {
        compose.onNode(hasScrollToNodeAction()).performScrollToNode(hasText("Pontes"))

        compose.onNodeWithText("Pontes").assertIsDisplayed()
    }

    @Test
    fun `main activity lists sliding robots under logic`() {
        // The home list is longer than the default Robolectric screen; Lógica is asserted above.
        compose.onNode(hasScrollToNodeAction()).performScrollToNode(hasText("Robôs deslizantes"))

        compose.onNodeWithText("Robôs deslizantes").assertIsDisplayed()
    }

    @Test
    fun `main activity lists transformed sequence under memory`() {
        compose.onNodeWithText("Memória").assertIsDisplayed()
        compose.onNode(hasScrollToNodeAction()).performScrollToNode(hasText("Sequência transformada"))

        compose.onNodeWithText("Sequência transformada").assertIsDisplayed()
    }

    @Test
    fun `main activity lists corner queen under logic`() {
        compose.onNode(hasScrollToNodeAction()).performScrollToNode(hasText("Rainha no canto"))

        compose.onNodeWithText("Rainha no canto").assertIsDisplayed()
    }

    @Test
    fun `main activity lists flash mines under memory`() {
        compose.onNodeWithText("Memória").assertIsDisplayed()
        compose.onNode(hasScrollToNodeAction()).performScrollToNode(hasText("Campo minado relâmpago"))

        compose.onNodeWithText("Campo minado relâmpago").assertIsDisplayed()
    }

    @Test
    fun `main activity lists blind maze under memory`() {
        compose.onNodeWithText("Memória").assertIsDisplayed()
        compose.onNode(hasScrollToNodeAction()).performScrollToNode(hasText("Labirinto invisível"))

        compose.onNodeWithText("Labirinto invisível").assertIsDisplayed()
    }

    @Test
    fun `main activity lists blind jugs under memory`() {
        compose.onNodeWithText("Memória").assertIsDisplayed()
        compose.onNode(hasScrollToNodeAction()).performScrollToNode(hasText("Jarras às cegas"))

        compose.onNodeWithText("Jarras às cegas").assertIsDisplayed()
    }

    @Test
    fun `main activity lists inequalities under logic`() {
        compose.onNode(hasScrollToNodeAction()).performScrollToNode(hasText("Desigualdades"))

        compose.onNodeWithText("Desigualdades").assertIsDisplayed()
    }

    @Test
    fun `main activity lists skyscrapers under logic`() {
        compose.onNode(hasScrollToNodeAction()).performScrollToNode(hasText("Arranha-céus"))

        compose.onNodeWithText("Arranha-céus").assertIsDisplayed()
    }

    @Test
    fun `main activity lists tents under logic`() {
        compose.onNode(hasScrollToNodeAction()).performScrollToNode(hasText("Barracas e árvores"))

        compose.onNodeWithText("Barracas e árvores").assertIsDisplayed()
    }

    @Test
    fun `main activity lists area rectangles under logic`() {
        compose.onNode(hasScrollToNodeAction()).performScrollToNode(hasText("Retângulos de área"))

        compose.onNodeWithText("Retângulos de área").assertIsDisplayed()
    }
}
