package dev.game.app.ui.games.chimp

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import dev.game.app.R
import dev.game.app.ui.flash.FlashHost
import dev.game.app.ui.grid.GridBoard
import dev.game.app.ui.match.LocalMatchClock
import dev.game.app.ui.match.PlayableGame
import dev.game.core.flash.FlashInput
import dev.game.core.flash.FlashPhase
import dev.game.core.flash.FlashPhases
import dev.game.core.games.chimp.ChimpGame
import dev.game.core.games.chimp.ChimpParams
import dev.game.core.games.chimp.ChimpState
import dev.game.core.games.chimp.ChimpTap

/** The chimp test and its screen. */
val chimpPlayable: PlayableGame<ChimpParams, ChimpState, ChimpTap> =
    PlayableGame(ChimpGame()) { state, onAction -> ChimpScreen(state, onAction) }

/**
 * The board of numbers while memorizing; after the 1, the numbers not yet
 * tapped are covered (ADR-T04-1, ADR-T07-1). Only the tap on the 1 ends
 * memorizing; every tap goes to the game with the time since the board
 * first showed.
 */
@Composable
fun ChimpScreen(
    state: ChimpState,
    onTap: (ChimpTap) -> Unit,
) {
    val clock = LocalMatchClock.current
    val phases = remember(state.board) { FlashPhases(ChimpGame.FLASH, clock) }
    val shownAt = remember(phases) { clock.nowMillis() }
    val covered = MaterialTheme.colorScheme.primary
    val coveredDescription = stringResource(R.string.chimp_covered)

    FlashHost(phases) { phase, onInput ->
        val memorizing = phase is FlashPhase.Memorize
        GridBoard(
            grid = state.board,
            onTap = { cell ->
                if (memorizing && state.board[cell] == 1) check(onInput() == FlashInput.EndsMemorize)
                onTap(ChimpTap(cell, clock.nowMillis() - shownAt))
            },
            modifier = Modifier.fillMaxWidth(),
        ) { _, number ->
            when {
                number == null -> Unit

                memorizing || number <= state.reached -> {
                    Text(text = "$number", style = MaterialTheme.typography.headlineMedium)
                }

                else -> {
                    Box(
                        modifier =
                            Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(COVER_CORNER.dp))
                                .background(covered)
                                .semantics { stateDescription = coveredDescription },
                    )
                }
            }
        }
    }
}

private const val COVER_CORNER = 6
