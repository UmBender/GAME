// Rotating the device recreated MainActivity and sent an open match back to
// the home screen; rotating must keep the match on display (T35).
package dev.game.app.regressions

import android.content.res.Configuration
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import dev.game.app.MainActivity
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(qualifiers = "sw800dp-w800dp-h1280dp-port")
class T35RotationKeepsMatchRegressionTest {
    @get:Rule
    val compose = createEmptyComposeRule()

    @Test
    fun `rotating a tablet keeps the open match`() {
        val controller = Robolectric.buildActivity(MainActivity::class.java).setup()
        compose.onNodeWithText("Senha oculta").performClick()
        compose.onNodeWithText("Nível 1").assertIsDisplayed()

        val landscape =
            Configuration(controller.get().resources.configuration).apply {
                orientation = Configuration.ORIENTATION_LANDSCAPE
                screenWidthDp = 1280
                screenHeightDp = 800
            }
        controller.configurationChange(landscape)
        compose.waitForIdle()

        compose.onNodeWithText("Nível 1").assertIsDisplayed()
        compose.onNodeWithText("GAME").assertDoesNotExist()
    }
}
