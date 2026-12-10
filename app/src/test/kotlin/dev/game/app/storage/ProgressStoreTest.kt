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
            """{"version":2,"progress":{"fake":{"level":2,"best":3,"lossStreak":1}},""" +
                """"history":[{"gameId":"fake","level":2,"seed":-7,"durationMillis":1500,""" +
                """"result":"Won","metrics":{"Jogadas":3},"options":{}}],"chosen":{}}"""
        val previous =
            """{"version":1,"progress":{"fake":{"level":2,"best":3,"lossStreak":1}},""" +
                """"history":[{"gameId":"fake","level":2,"seed":-7,"durationMillis":1500,""" +
                """"result":"Won","metrics":{"Jogadas":3}}]}"""

        ProgressStore(file).save(small)

        assertEquals(text, file.readText())
        file.writeText(text)
        assertEquals(small, ProgressStore(file).load())
        file.writeText(previous)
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
        for (text in listOf("""{"version":3,"progress":{},"history":[]}""", """{"progress":{},"history":[]}""")) {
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

    @Test
    fun `record keeps its options across save and load`() {
        val withOptions =
            ProgressBook(
                history =
                    listOf(
                        MatchRecord(
                            "fake",
                            2,
                            4L,
                            10L,
                            MatchResult.Won,
                            emptyMap(),
                            mapOf(
                                "side" to 5,
                                "minutes" to 2,
                            ),
                        ),
                    ),
            )

        ProgressStore(file).save(withOptions)

        assertEquals(withOptions, ProgressStore(file).load())
    }

    @Test
    fun `previous version file loads with options derived from the level`() {
        file.writeText(
            """{"version":1,"progress":{},"history":[""" +
                """{"gameId":"fake","level":2,"seed":1,"durationMillis":5,"result":"Won","metrics":{}},""" +
                """{"gameId":"gone","level":3,"seed":2,"durationMillis":6,"result":"Lost","metrics":{}}]}""",
        )
        val store =
            ProgressStore(file) { gameId, level -> if (gameId == "fake") mapOf("side" to level + 2) else emptyMap() }

        val history = store.load().history

        assertEquals(listOf(mapOf("side" to 4), emptyMap()), history.map { it.options })
        assertEquals(listOf("fake", "gone"), history.map { it.gameId })
    }

    @Test
    fun `chosen options survive save and load`() {
        val chosen = book.choose("fake", mapOf("side" to 6)).choose("span", mapOf("minutes" to 3))

        ProgressStore(file).save(chosen)

        assertEquals(mapOf("side" to 6), ProgressStore(file).load().chosenOf("fake"))
        assertEquals(chosen, ProgressStore(file).load())
    }
}
