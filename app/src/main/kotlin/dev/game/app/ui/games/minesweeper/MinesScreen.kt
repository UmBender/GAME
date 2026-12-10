package dev.game.app.ui.games.minesweeper

import androidx.compose.runtime.Composable
import dev.game.app.R
import dev.game.app.ui.match.PlayableGame
import dev.game.core.games.minesweeper.MinesAction
import dev.game.core.games.minesweeper.MinesGame
import dev.game.core.games.minesweeper.MinesParams
import dev.game.core.games.minesweeper.MinesState

/** Minesweeper and its screen. */
val minesweeperPlayable: PlayableGame<MinesParams, MinesState, MinesAction> =
    PlayableGame(
        MinesGame(),
        icon = R.drawable.ic_game_minesweeper,
    ) { state, onAction -> MinesScreen(state, onAction) }

/** The field, scrolling both ways, with the mines left counter (T34). */
@Composable
fun MinesScreen(
    state: MinesState,
    onAction: (MinesAction) -> Unit,
): Unit = TODO()
