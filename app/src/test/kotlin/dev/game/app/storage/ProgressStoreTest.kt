package dev.game.app.storage

import androidx.test.ext.junit.runners.AndroidJUnit4
import dev.game.core.game.MatchRecord
import dev.game.core.game.MatchResult
import dev.game.core.progress.GameProgress
import dev.game.core.progress.ProgressBook
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import java.io.File

@RunWith(AndroidJUnit4::class)
class ProgressStoreTest {
    @get:Rule
    val folder = TemporaryFolder()

    private val file: File get() = File(folder.root, "progress.json")
    private val badFile: File get() = File(folder.root, "progress.json.bad")

    private val book =
        ProgressBook(
            progress =
                mapOf(
                    "fake" to GameProgress(level = 2, best = 3, lossStreak = 1),
                    "span" to GameProgress(level = 7, best = 9),
                ),
            history =
                listOf(
                    MatchRecord("fake", 2, -7L, 1_500L, MatchResult.Won, mapOf("Jogadas" to 3)),
                    MatchRecord("span", 9, Long.MAX_VALUE, 0L, MatchResult.Lost, mapOf("Dígitos é" to 9, "Erros" to 0)),
                    MatchRecord("fake", 3, 0L, 61_000L, MatchResult.Abandoned, emptyMap()),
                ),
        )

    @Test
    fun `missing file loads defaults`() {
        assertEquals(ProgressBook(), ProgressStore(file).load())
        assertFalse(badFile.exists())
    }

    @Test
    fun `saved book loads back equal`() {
        ProgressStore(file).save(book)

        assertEquals(book, ProgressStore(file).load())
    }

    @Test
    fun `stored format is versioned json`() {
        val small =
            ProgressBook(
                progress = mapOf("fake" to GameProgress(level = 2, best = 3, lossStreak = 1)),
                history = listOf(MatchRecord("fake", 2, -7L, 1_500L, MatchResult.Won, mapOf("Jogadas" to 3))),
            )
        val text =
            """{"version":1,"progress":{"fake":{"level":2,"best":3,"lossStreak":1}},""" +
                """"history":[{"gameId":"fake","level":2,"seed":-7,"durationMillis":1500,""" +
                """"result":"Won","metrics":{"Jogadas":3}}]}"""

        ProgressStore(file).save(small)

        assertEquals(text, file.readText())
        file.writeText(text)
        assertEquals(small, ProgressStore(file).load())
    }

    @Test
    fun `corrupt data falls back to defaults`() {
        for (garbage in listOf("not json {", "", "[]", """{"version":1,"progress":7}""")) {
            file.writeText(garbage)

            assertEquals(garbage, ProgressBook(), ProgressStore(file).load())
        }
    }

    @Test
    fun `unknown version falls back to defaults`() {
        for (text in listOf("""{"version":2,"progress":{},"history":[]}""", """{"progress":{},"history":[]}""")) {
            file.writeText(text)

            assertEquals(text, ProgressBook(), ProgressStore(file).load())
        }
    }

    @Test
    fun `invalid values fall back to defaults`() {
        val record = """{"gameId":"fake","level":1,"seed":1,"durationMillis":1,"result":"Won","metrics":{}}"""
        val negative = record.replace("\"durationMillis\":1", "\"durationMillis\":-1")
        val invalid =
            listOf(
                """{"version":1,"progress":{"fake":{"level":0,"best":1,"lossStreak":0}},"history":[]}""",
                """{"version":1,"progress":{"fake":{"level":3,"best":2,"lossStreak":0}},"history":[]}""",
                """{"version":1,"progress":{},"history":[${record.replace("Won", "Draw")}]}""",
                """{"version":1,"progress":{},"history":[$negative]}""",
            )
        for (text in invalid) {
            file.writeText(text)

            assertEquals(text, ProgressBook(), ProgressStore(file).load())
        }
    }

    @Test
    fun `bad file is kept aside before falling back`() {
        file.writeText("half written {\"version\":1,")

        ProgressStore(file).load()

        assertEquals("half written {\"version\":1,", badFile.readText())
    }

    @Test
    fun `saving after a fallback replaces the bad data`() {
        file.writeText("garbage")
        val store = ProgressStore(file)
        store.load()

        store.save(book)

        assertEquals(book, ProgressStore(file).load())
        assertEquals("garbage", badFile.readText())
    }
}
