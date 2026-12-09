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
import dev.game.app.ui.result.ResultScreen
import dev.game.core.Clock
import dev.game.core.game.GameRegistry
import dev.game.core.game.MatchRecord
import dev.game.core.game.MatchResult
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

    data class Result(
        val record: MatchRecord,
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
    var screen: Screen by remember { mutableStateOf(Screen.Home) }

    fun start(gameId: String) {
        screen = Screen.Match(gameId, TODO(), nextSeed())
    }

    when (val current = screen) {
        Screen.Home -> {
            HomeScreen(registry, onGameClick = { start(it.id) })
        }

        is Screen.Match -> {
            key(current) {
                MatchScreen(
                    playable = playables.getValue(current.gameId),
                    level = current.level,
                    seed = current.seed,
                    clock = clock,
                    onFinished = { record ->
                        onRecord(record)
                        screen = if (record.result == MatchResult.Abandoned) Screen.Home else Screen.Result(record)
                    },
                )
            }
        }

        is Screen.Result -> {
            ResultScreen(
                record = current.record,
                gameName =
                    playables
                        .getValue(current.record.gameId)
                        .game.info.name,
                onAgain = { start(current.record.gameId) },
                onBack = { screen = Screen.Home },
            )
        }
    }
}
