package dev.game.app.ui.icon

import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import dev.game.app.installedGames
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.w3c.dom.Element
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory
import kotlin.math.pow

private const val ANDROID_NS = "http://schemas.android.com/apk/res/android"
private const val MIN_CONTRAST = 4.5
private val SIZE_ATTRS = listOf("width", "height", "viewportWidth", "viewportHeight")

/** One `ic_game_*.xml` vector, read from the sources: the background path first, the drawing after it. */
private class IconFile(
    val name: String,
) {
    private val root: Element =
        DocumentBuilderFactory
            .newInstance()
            .apply { isNamespaceAware = true }
            .newDocumentBuilder()
            .parse(File("src/main/res/drawable/$name.xml"))
            .documentElement

    private val paths: List<Element> =
        root.getElementsByTagName("path").let { nodes -> (0 until nodes.length).map { nodes.item(it) as Element } }

    fun attr(name: String): String = root.getAttributeNS(ANDROID_NS, name)

    val background: String get() = paths.first().getAttributeNS(ANDROID_NS, "fillColor").uppercase()

    val drawing: List<Element> get() = paths.drop(1)

    val drawingData: String get() = drawing.joinToString("|") { it.getAttributeNS(ANDROID_NS, "pathData") }
}

@RunWith(AndroidJUnit4::class)
class GameIconsTest {
    private val resources = ApplicationProvider.getApplicationContext<android.content.Context>().resources

    private val icons: Map<String, IconFile> =
        installedGames.associate { it.game.info.id to IconFile(resources.getResourceEntryName(it.icon)) }

    @Test
    fun `installed games have distinct icon drawables`() {
        val ids = installedGames.map { it.icon }

        assertEquals("one icon per game: $icons", ids.size, ids.toSet().size)
        icons.values.forEach { assertTrue("${it.name} is a game icon", it.name.startsWith("ic_game_")) }
    }

    @Test
    fun `installed game icons have distinct background colors`() {
        val colors = icons.mapValues { it.value.background }

        assertEquals("one color per game: $colors", colors.size, colors.values.toSet().size)
    }

    @Test
    fun `installed game icons have distinct drawings`() {
        val drawings = icons.mapValues { it.value.drawingData }

        drawings.forEach { (id, data) -> assertTrue("$id draws something", data.isNotBlank()) }
        assertEquals("one drawing per game", drawings.size, drawings.values.toSet().size)
    }

    @Test
    fun `every game icon is a 48 by 48 vector`() {
        icons.forEach { (id, icon) ->
            val size = SIZE_ATTRS.map { icon.attr(it).removeSuffix(".0") }
            assertEquals(id, listOf("48dp", "48dp", "48", "48"), size)
        }
    }

    @Test
    fun `every game icon draws white on a background with enough contrast`() {
        icons.forEach { (id, icon) ->
            icon.drawing.forEach { path ->
                listOf("fillColor", "strokeColor")
                    .map { path.getAttributeNS(ANDROID_NS, it).uppercase() }
                    .filter { it.isNotEmpty() }
                    .forEach { assertTrue("$id draws in white, not $it", it == "#FFFFFF" || it == "#FFFFFFFF") }
            }
            val contrast = contrastWithWhite(icon.background)
            assertTrue("$id: ${icon.background} has contrast $contrast with white", contrast >= MIN_CONTRAST)
        }
    }
}

/** WCAG contrast ratio between white and the opaque color [hex] (`#RRGGBB` or `#AARRGGBB`). */
private fun contrastWithWhite(hex: String): Double {
    val rgb = hex.removePrefix("#").takeLast(6)
    val luminance =
        (0 until 3)
            .map { rgb.substring(it * 2, it * 2 + 2).toInt(16) / 255.0 }
            .map { if (it <= 0.03928) it / 12.92 else ((it + 0.055) / 1.055).pow(2.4) }
            .let { (r, g, b) -> 0.2126 * r + 0.7152 * g + 0.0722 * b }
    return 1.05 / (luminance + 0.05)
}
