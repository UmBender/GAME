package dev.game.app.ui.games.bridges

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.view.ViewGroup
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import dev.game.app.ui.match.MatchScreen
import dev.game.core.Clock
import dev.game.core.game.MatchRecord
import dev.game.core.game.MatchResult
import dev.game.core.game.Outcome
import dev.game.core.games.bridges.BridgesAction
import dev.game.core.games.bridges.BridgesGame
import dev.game.core.games.bridges.BridgesParams
import dev.game.core.games.bridges.BridgesState
import dev.game.core.games.bridges.Link
import dev.game.core.grid.Cell
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** The smallest common phone, as in the other game screen tests. */
@Config(qualifiers = "w360dp-h640dp")
@RunWith(AndroidJUnit4::class)
class BridgesScreenTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val clock = Clock { compose.mainClock.currentTime }
    private val records = mutableListOf<MatchRecord>()
    private val game = BridgesGame()
    private val actions = mutableListOf<BridgesAction>()

    private fun startMatch(level: Int): BridgesParams {
        compose.setContent {
            MatchScreen(
                playable = bridgesPlayable,
                level = level,
                seed = SEED,
                clock = clock,
                onFinished = { records += it },
            )
        }
        return game.generate(level, SEED)
    }

    private fun cellNode(cell: Cell) =
        compose.onNodeWithContentDescription("Linha ${cell.row + 1}, coluna ${cell.col + 1}")

    private fun tap(vararg cells: Cell) {
        cells.forEach {
            cellNode(it).performClick()
            compose.waitForIdle()
        }
    }

    private fun hasState(
        cell: Cell,
        state: String,
    ) {
        cellNode(cell).assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, state))
    }

    /** A cell strictly between the two ends of [link]. */
    private fun middle(link: Link) = Cell((link.a.row + link.b.row) / 2, (link.a.col + link.b.col) / 2)

    @Test
    fun `tapping two islands draws a bridge`() {
        val params = startMatch(level = 2)
        val link = params.solution.keys.first()
        compose.onNodeWithText("Toques: 0").assertIsDisplayed()

        tap(link.a, link.b)

        hasState(middle(link), "Ponte simples")
        compose.onNodeWithText("Toques: 1").assertIsDisplayed()

        tap(link.b, link.a)

        hasState(middle(link), "Ponte dupla")
        compose.onNodeWithText("Toques: 2").assertIsDisplayed()
    }

    /** Shows the screen alone over [state], collecting its actions. */
    private fun show(
        state: BridgesState,
        content: @Composable () -> Unit = {},
    ) {
        compose.setContent {
            Column {
                content()
                BridgesScreen(state) { actions += it }
            }
        }
    }

    @Test
    fun `island states follow its degree`() {
        val short = Cell(0, 0)
        val met = Cell(0, 2)
        val over = Cell(2, 0)
        val state =
            BridgesState(
                side = 7,
                islands = mapOf(short to 4, met to 1, over to 1),
                doubles = true,
                bridges = mapOf(Link(short, met) to 1, Link(short, over) to 2),
            )

        show(state)

        hasState(short, "Ilha 4, pontes: 3")
        hasState(met, "Ilha 1, completa")
        hasState(over, "Ilha 1, pontes: 2, a mais")
        hasState(Cell(0, 1), "Ponte simples")
        hasState(Cell(1, 0), "Ponte dupla")
    }

    /** Draws the screen and counts the separate strokes met going down [cell] or across it. */
    private fun strokes(
        cell: Cell,
        down: Boolean,
    ): Int {
        val bounds = cellNode(cell).fetchSemanticsNode().boundsInRoot
        val root = compose.activity.findViewById<ViewGroup>(android.R.id.content).getChildAt(0)
        val bitmap = Bitmap.createBitmap(root.width, root.height, Bitmap.Config.ARGB_8888)
        compose.runOnUiThread { root.draw(Canvas(bitmap)) }
        val range =
            if (down) bounds.top.toInt() until bounds.bottom.toInt() else bounds.left.toInt() until bounds.right.toInt()
        val inked =
            range.map {
                val x = if (down) bounds.center.x.toInt() else it
                val y = if (down) it else bounds.center.y.toInt()
                Color.alpha(bitmap.getPixel(x, y)) > Color.alpha(Color.BLACK) / 2
            }
        return inked.indices.count { inked[it] && (it == 0 || !inked[it - 1]) }
    }

    @Test
    @GraphicsMode(GraphicsMode.Mode.NATIVE)
    fun `a bridge is drawn as one line and a double bridge as two`() {
        val corner = Cell(0, 0)
        val right = Cell(0, 2)
        val below = Cell(2, 0)
        show(
            BridgesState(
                side = 7,
                islands = mapOf(corner to 3, right to 1, below to 2),
                doubles = true,
                bridges = mapOf(Link(corner, right) to 1, Link(corner, below) to 2),
            ),
        )

        assertEquals(1, strokes(Cell(0, 1), down = true))
        assertEquals(2, strokes(Cell(1, 0), down = false))
        assertEquals(0, strokes(Cell(1, 1), down = true))
    }

    @Test
    fun `selection is highlighted and can be undone`() {
        val first = Cell(0, 0)
        val aligned = Cell(0, 2)
        val apart = Cell(2, 4)
        show(BridgesState(side = 7, islands = mapOf(first to 1, aligned to 1, apart to 1), doubles = false))
        cellNode(first).assertIsNotSelected()

        tap(first)
        cellNode(first).assertIsSelected()

        tap(first)
        cellNode(first).assertIsNotSelected()

        // an island that cannot be joined takes the selection
        tap(first, apart)
        cellNode(first).assertIsNotSelected()
        cellNode(apart).assertIsSelected()
        assertEquals(emptyList<BridgesAction>(), actions)

        tap(apart, first, aligned)
        cellNode(first).assertIsNotSelected()
        cellNode(aligned).assertIsNotSelected()
        assertEquals(listOf<BridgesAction>(BridgesAction.Connect(first, aligned)), actions)
    }

    @Test
    fun `completing the puzzle wins`() {
        val params = startMatch(level = 1)

        params.solution.forEach { (link, count) -> repeat(count) { tap(link.a, link.b) } }

        assertEquals(listOf(MatchResult.Won), records.map { it.result })
        assertEquals(7, records.single().metrics["Lado"])
        assertEquals(params.islands.size, records.single().metrics["Ilhas"])
        assertEquals(params.solution.size, records.single().metrics["Toques"])
    }

    @Test
    fun `giving up loses and the reveal lists a solution`() {
        val params = game.generate(level = 2, seed = SEED)
        var reveal = ""
        show(params.initialState) {
            reveal = bridgesPlayable.reveal(params).orEmpty()
        }

        compose.onNodeWithText("Desistir").performClick()
        compose.waitForIdle()

        val order = compareBy<Link>({ it.a.row }, { it.a.col }, { it.b.row }, { it.b.col })
        val bridges =
            params.solution.keys.sortedWith(order).joinToString(", ") {
                val sign = if (params.solution.getValue(it) == 2) "=" else "-"
                "${it.a.row + 1}.${it.a.col + 1}$sign${it.b.row + 1}.${it.b.col + 1}"
            }
        assertEquals("Uma solução (linha.coluna; - simples, = dupla):\n$bridges", reveal)
        assertEquals(listOf<BridgesAction>(BridgesAction.GiveUp), actions)
        assertEquals(Outcome.Lost, game.outcome(game.apply(params.initialState, actions.single())))
    }

    private companion object {
        const val SEED = 2026L
    }
}
