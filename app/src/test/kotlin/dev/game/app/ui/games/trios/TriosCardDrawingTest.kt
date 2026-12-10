package dev.game.app.ui.games.trios

import android.graphics.Bitmap
import android.graphics.Canvas
import android.view.ViewGroup
import androidx.activity.ComponentActivity
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import dev.game.app.ui.match.LocalMatchClock
import dev.game.core.Clock
import dev.game.core.games.trios.Deal
import dev.game.core.games.trios.TrioCard
import dev.game.core.games.trios.TrioColor
import dev.game.core.games.trios.TrioFilling
import dev.game.core.games.trios.TrioShape
import dev.game.core.games.trios.TriosAction
import dev.game.core.games.trios.TriosState
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Draws the table for real (native graphics) and reads the pixels of the cards. */
@Config(qualifiers = "w360dp-h640dp")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@RunWith(AndroidJUnit4::class)
class TriosCardDrawingTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val actions = mutableListOf<TriosAction>()

    private fun show(table: List<TrioCard>) {
        compose.mainClock.autoAdvance = false
        val state = TriosState(level = 2, seed = 1L, deal = Deal(table, emptyList()))
        compose.setContent {
            CompositionLocalProvider(LocalMatchClock provides Clock { 0L }) { TriosScreen(state) { actions += it } }
        }
        compose.mainClock.advanceTimeByFrame()
    }

    /** How many pixels of [card]'s tile have exactly the color [argb]. */
    private fun inked(
        screen: Bitmap,
        card: TrioCard,
        argb: Long,
    ): Int {
        val bounds = compose.onNodeWithContentDescription(cardDescription(card)).fetchSemanticsNode().boundsInRoot
        return (bounds.top.toInt() until bounds.bottom.toInt()).sumOf { y ->
            (bounds.left.toInt() until bounds.right.toInt()).count { x -> screen.getPixel(x, y) == argb.toInt() }
        }
    }

    @Test
    fun `card draws its color and filling`() {
        val solid = TrioCard(TrioShape.SQUARE, TrioColor.BLUE, 2, TrioFilling.SOLID)
        val striped = solid.copy(filling = TrioFilling.STRIPED)
        val outline = solid.copy(filling = TrioFilling.OUTLINE)
        val circle = TrioCard(TrioShape.CIRCLE, TrioColor.ORANGE, 1)
        val triangle = TrioCard(TrioShape.TRIANGLE, TrioColor.BLACK, 3)
        show(listOf(solid, striped, outline, circle, triangle))
        val root = compose.activity.findViewById<ViewGroup>(android.R.id.content).getChildAt(0)
        val screen = Bitmap.createBitmap(root.width, root.height, Bitmap.Config.ARGB_8888)

        root.draw(Canvas(screen))

        val solidInk = inked(screen, solid, BLUE)
        val stripedInk = inked(screen, striped, BLUE)
        val outlineInk = inked(screen, outline, BLUE)
        assertTrue("$solidInk > $stripedInk > $outlineInk", solidInk > stripedInk && stripedInk > outlineInk)
        assertTrue(outlineInk > 0)
        assertTrue(inked(screen, circle, ORANGE) > 0)
        assertTrue(inked(screen, triangle, BLACK) > 0)
    }

    @Test
    fun `giving up button sends give up`() {
        show(listOf(TrioCard(TrioShape.CIRCLE, TrioColor.BLUE, 1)))

        compose.onNodeWithText("Desistir").performScrollTo()
        compose.mainClock.advanceTimeByFrame()
        compose.onNodeWithText("Desistir").performClick()
        compose.mainClock.advanceTimeByFrame()

        assertTrue(actions.single() is TriosAction.GiveUp)
    }

    private companion object {
        const val BLUE = 0xFF0057B8
        const val ORANGE = 0xFFE06C00
        const val BLACK = 0xFF111111
    }
}
