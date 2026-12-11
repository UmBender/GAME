package dev.game.app.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import dev.game.app.ui.home.HomeScreen
import dev.game.app.ui.match.MatchScreen
import dev.game.app.ui.match.PlayableGame
import dev.game.app.ui.options.OptionsScreen
import dev.game.app.ui.result.LevelChange
import dev.game.app.ui.result.ResultScreen
import dev.game.core.Clock
import dev.game.core.game.GameRegistry
import dev.game.core.game.MatchRecord
import dev.game.core.game.MatchResult
import dev.game.core.game.resolveOptions
import dev.game.core.progress.InMemoryProgressStorage
import dev.game.core.progress.ProgressStorage

/** The screen on display. */
private sealed interface Screen {
    data object Home : Screen

    data class Match(
        val gameId: String,
        val level: Int,
        val seed: Long,
    ) : Screen

    data class Options(
        val gameId: String,
        val level: Int,
    ) : Screen

    data class Result(
        val record: MatchRecord,
        val levelChange: LevelChange,
    ) : Screen
}

/**
 * Navigation between home, match and result (ADR-T02-1, ADR-T03-2). Matches
 * start at the level saved in [storage] with [nextSeed]; every finished
 * match is saved there and goes to [onRecord].
 */
@Composable
fun GameApp(
    games: List<PlayableGame<*, *, *>>,
    clock: Clock,
    nextSeed: () -> Long,
    storage: ProgressStorage = InMemoryProgressStorage(),
    onRecord: (MatchRecord) -> Unit = {},
) {
    val registry = remember(games) { GameRegistry(games.map { it.game }) }
    val playables = remember(games) { games.associateBy { it.game.info.id } }
    var book by remember(storage) { mutableStateOf(storage.load()) }
    var screen: Screen by remember { mutableStateOf(Screen.Home) }

    fun start(gameId: String) {
        val maxLevel =
            playables
                .getValue(gameId)
                .game.info.maxLevel
        screen = Screen.Match(gameId, book.progressOf(gameId).level.coerceAtMost(maxLevel), nextSeed())
    }

    fun finish(record: MatchRecord) {
        book = book.record(record, playables.getValue(record.gameId).game)
        storage.save(book)
        onRecord(record)
        screen =
            if (record.result == MatchResult.Abandoned) {
                Screen.Home
            } else {
                Screen.Result(record, LevelChange(from = record.level, to = book.progressOf(record.gameId).level))
            }
    }

    when (val current = screen) {
        Screen.Home -> {
            HomeScreen(
                registry,
                progressOf = book::progressOf,
                iconOf = { playables[it]?.icon },
                onGameClick = { start(it.id) },
            )
        }

        is Screen.Match -> {
            val info = playables.getValue(current.gameId).game.info
            key(current) {
                MatchScreen(
                    playable = playables.getValue(current.gameId),
                    level = current.level,
                    seed = current.seed,
                    clock = clock,
                    onFinished = ::finish,
                    options = resolveOptions(info, current.level, book.chosenOf(current.gameId)),
                    onOptions = { screen = Screen.Options(current.gameId, current.level) },
                )
            }
        }

        is Screen.Options -> {
            OptionsScreen(
                info = playables.getValue(current.gameId).game.info,
                level = current.level,
                chosen = book.chosenOf(current.gameId),
                onChoose = { chosen ->
                    book = book.choose(current.gameId, chosen)
                    storage.save(book)
                },
                onBack = { start(current.gameId) },
            )
        }

        is Screen.Result -> {
            val playable = playables.getValue(current.record.gameId)
            ResultScreen(
                record = current.record,
                gameName = playable.game.info.name,
                levelChange = current.levelChange,
                reveal = playable.revealOf(current.record),
                gameIcon = playable.icon,
                options = playable.game.info.options,
                onAgain = { start(current.record.gameId) },
                onBack = { screen = Screen.Home },
            )
        }
    }
}
