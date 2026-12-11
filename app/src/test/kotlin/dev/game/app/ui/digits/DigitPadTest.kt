package dev.game.app.ui.digits

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@Config(qualifiers = "w360dp-h640dp")
@RunWith(AndroidJUnit4::class)
class DigitPadTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val events = mutableListOf<String>()

    private fun tapDigit(digit: Int) {
        compose.onNodeWithContentDescription("Dígito $digit").performClick()
        compose.waitForIdle()
    }

    private fun tap(text: String) {
        compose.onNodeWithText(text).performClick()
        compose.waitForIdle()
    }

    @Test
    fun `note mode switches what a digit does`() {
        compose.setContent {
            DigitPad(
                digits = 9,
                onDigit = { events += "digit $it" },
                onNote = { events += "note $it" },
                onErase = { events += "erase" },
            )
        }

        tapDigit(9)
        tap("Notas")
        tapDigit(2)
        tap("Notas")
        tapDigit(3)
        tap("Apagar")

        assertEquals(listOf("digit 9", "note 2", "digit 3", "erase"), events)
    }
}
