package dev.game.app.ui.games.sliding

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import dev.game.app.R
import dev.game.app.ui.grid.GridBoard
import dev.game.app.ui.match.PlayableGame
import dev.game.core.games.sliding.SlidingAction
import dev.game.core.games.sliding.SlidingGame
import dev.game.core.games.sliding.SlidingParams
import dev.game.core.games.sliding.SlidingState

/** The sliding puzzle and its screen. */
val slidingPlayable: PlayableGame<SlidingParams, SlidingState, SlidingAction> =
    PlayableGame(SlidingGame(), icon = R.drawable.ic_game_sliding) { state, onAction -> SlidingScreen(state, onAction) }

/**
 * The move counter and the give-up button above the board of numbered
 * tiles; the empty cell has no tile and tells the screen reader it is
 * empty.
 */
@Composable
fun SlidingScreen(
    state: SlidingState,
    onAction: (SlidingAction) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.sliding_moves, state.moves),
                style = MaterialTheme.typography.titleMedium,
            )
            OutlinedButton(onClick = { onAction(SlidingAction.GiveUp) }) {
                Text(stringResource(R.string.sliding_give_up))
            }
        }
        GridBoard(
            grid = state.board,
            onTap = { onAction(SlidingAction.Tap(it)) },
            modifier = Modifier.fillMaxWidth(),
        ) { _, tile ->
            if (tile == 0) {
                val description = stringResource(R.string.sliding_empty)
                Box(modifier = Modifier.fillMaxSize().semantics { stateDescription = description })
            } else {
                Box(
                    modifier =
                        Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(TILE_CORNER.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = tile.toString(),
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        style = MaterialTheme.typography.titleLarge,
                    )
                }
            }
        }
    }
}

private const val TILE_CORNER = 6
