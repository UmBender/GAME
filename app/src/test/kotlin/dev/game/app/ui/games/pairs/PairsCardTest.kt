package dev.game.app.ui.games.pairs

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Draws the cards for real, which needs Robolectric's native graphics. */
@Config(qualifiers = "w360dp-h640dp")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@RunWith(AndroidJUnit4::class)
class PairsCardTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun `every symbol and the back of a card look different`() {
        // The 18 symbols of the largest board, then the face down card.
        val faces: List<Int?> = List(18) { it } + null
        compose.setContent {
            Column {
                faces.chunked(5).forEach { row ->
                    Row {
                        row.forEach { symbol ->
                            Box(Modifier.size(52.dp).testTag("card $symbol")) { PairsCard(symbol) }
                        }
                    }
                }
            }
        }

        val drawings =
            faces.map { symbol ->
                val pixels = compose.onNodeWithTag("card $symbol").captureToImage().toPixelMap()
                pixels.buffer.toList()
            }

        assertEquals(faces.size, drawings.toSet().size)
    }
}
