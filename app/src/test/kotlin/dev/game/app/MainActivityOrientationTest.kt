package dev.game.app

import android.content.pm.ActivityInfo
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
class MainActivityOrientationTest {
    @Test
    @Config(qualifiers = "sw360dp-w360dp-h640dp-port")
    fun `phone stands upright`() {
        val activity = Robolectric.buildActivity(MainActivity::class.java).setup().get()

        assertEquals(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT, activity.requestedOrientation)
    }

    @Test
    @Config(qualifiers = "sw800dp-w800dp-h1280dp-port")
    fun `tablet rotates freely`() {
        val activity = Robolectric.buildActivity(MainActivity::class.java).setup().get()

        assertEquals(ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED, activity.requestedOrientation)
    }

    @Test
    fun `orientation for 599dp is portrait`() {
        assertEquals(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT, orientationFor(smallestWidthDp = 599))
    }

    @Test
    fun `orientation for 600dp is unspecified`() {
        assertEquals(ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED, orientationFor(smallestWidthDp = 600))
    }
}
