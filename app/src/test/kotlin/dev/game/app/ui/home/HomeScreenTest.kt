package dev.game.app.ui.home

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import dev.game.app.R
import dev.game.app.ui.GameApp
import dev.game.app.ui.fakePlayable
import dev.game.app.ui.icon.hasGameIcon
import dev.game.core.FakeClock
import dev.game.core.game.Category
import dev.game.core.game.FakeGame
import dev.game.core.game.GameInfo
import dev.game.core.game.GameRegistry
import dev.game.core.progress.GameProgress
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class HomeScreenTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun `home shows empty game list`() {
        compose.setContent { HomeScreen(GameRegistry(emptyList())) }

        compose.onNodeWithText("GAME").assertIsDisplayed()
        compose.onNodeWithText("Nenhum jogo ainda").assertIsDisplayed()
    }

    @Test
    fun `home groups games by category`() {
        val registry =
            GameRegistry(
                listOf(
                    FakeGame(GameInfo("sums", "Somas", Category.LOGIC, maxLevel = 3)),
                    FakeGame(GameInfo("pairs", "Pares", Category.MEMORY, maxLevel = 3)),
                    FakeGame(GameInfo("span", "Span", Category.MEMORY, maxLevel = 3)),
                ),
            )

        compose.setContent { HomeScreen(registry) }

        val order = listOf("Memória", "Pares", "Span", "Lógica", "Somas")
        val tops =
            order.map { text ->
                compose.onNodeWithText(text).assertIsDisplayed()
                compose.onNodeWithText(text).getUnclippedBoundsInRoot().top
            }
        assertEquals(tops.sorted(), tops)
        assertTrue("each row sits below the previous one", tops.zipWithNext().all { (a, b) -> a < b })
        compose.onNodeWithText("Nenhum jogo ainda").assertDoesNotExist()
    }

    @Test
    fun `tapping a game opens its match`() {
        val seed = 31L
        val target = FakeGame().generate(level = 1, seed = seed).target
        compose.setContent {
            GameApp(
                games = listOf(fakePlayable()),
                clock = FakeClock(),
                nextSeed = { seed },
            )
        }

        compose.onNodeWithText("Jogo de teste").performClick()

        compose.onNodeWithText("Nível 1").assertIsDisplayed()
        compose.onNodeWithText("Total 0 de $target").assertIsDisplayed()
        compose.onNodeWithText("Lógica").assertDoesNotExist()
    }

    @Test
    fun `home shows level and best per game`() {
        val registry =
            GameRegistry(
                listOf(
                    FakeGame(GameInfo("pairs", "Pares", Category.MEMORY, maxLevel = 9)),
                    FakeGame(GameInfo("sums", "Somas", Category.LOGIC, maxLevel = 9)),
                ),
            )
        val progress = mapOf("pairs" to GameProgress(level = 3, best = 5))

        compose.setContent { HomeScreen(registry, progressOf = { progress[it] ?: GameProgress() }) }

        compose.onNodeWithText("Nível 3 · recorde 5").assertIsDisplayed()
        compose.onNodeWithText("Nível 1 · recorde 1").assertIsDisplayed()
    }

    private val iconRegistry =
        GameRegistry(
            listOf(
                FakeGame(GameInfo("sums", "Somas", Category.LOGIC, maxLevel = 3)),
                FakeGame(GameInfo("pairs", "Pares", Category.MEMORY, maxLevel = 3)),
            ),
        )
    private val icons = mapOf("sums" to R.drawable.ic_game_nim, "pairs" to R.drawable.ic_game_sliding)

    @Test
    fun `game card shows the game icon`() {
        compose.setContent { HomeScreen(iconRegistry, iconOf = icons::get) }

        icons.forEach { (_, icon) -> compose.onNode(hasGameIcon(icon)).assertIsDisplayed() }
        // The card merges its children: read the name's own node, not the card's.
        val icon =
            compose
                .onNode(
                    hasGameIcon(R.drawable.ic_game_nim),
                    useUnmergedTree = true,
                ).getUnclippedBoundsInRoot()
        val name = compose.onNodeWithText("Somas", useUnmergedTree = true).getUnclippedBoundsInRoot()
        assertTrue("icon sits left of the name", icon.right <= name.left)
        assertTrue("icon and name share the row", icon.top < name.bottom && name.top < icon.bottom)
    }

    @Test
    fun `game icon has no content description`() {
        compose.setContent { HomeScreen(iconRegistry, iconOf = icons::get) }

        compose
            .onNode(hasGameIcon(R.drawable.ic_game_nim))
            .assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.ContentDescription))
    }
}
