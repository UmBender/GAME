package dev.game.app.ui.games.nim

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import dev.game.app.R
import dev.game.app.ui.match.LocalMatchClock
import dev.game.app.ui.match.PlayableGame
import dev.game.core.games.nim.NimAction
import dev.game.core.games.nim.NimGame
import dev.game.core.games.nim.NimMove
import dev.game.core.games.nim.NimParams
import dev.game.core.games.nim.NimState
import dev.game.core.games.nim.Turn

/** Nim against the app and its screen. */
val nimPlayable: PlayableGame<NimParams, NimState, NimAction> =
    PlayableGame(NimGame(), icon = R.drawable.ic_game_nim) { state, onAction -> NimScreen(state, onAction) }

/** How long the app "thinks" before its reply shows, read from the match clock (ADR-T14-1). */
const val APP_REPLY_PAUSE_MILLIS = 800L

/**
 * One row of sticks per pile; tapping the k-th stick takes it and the
 * rest of its row. After the player's move the sticks are off until the
 * app replies, [APP_REPLY_PAUSE_MILLIS] later.
 */
@Composable
fun NimScreen(
    state: NimState,
    onAction: (NimAction) -> Unit,
) {
    val clock = LocalMatchClock.current
    val act by rememberUpdatedState(onAction)
    val playerTurn = state.turn == Turn.PLAYER

    // The app thinks for the pause, frame by frame on the match clock, then replies.
    if (!playerTurn && state.piles.any { it > 0 }) {
        LaunchedEffect(state) {
            val start = clock.nowMillis()
            while (clock.nowMillis() - start < APP_REPLY_PAUSE_MILLIS) {
                withFrameNanos { }
            }
            act(NimAction.Reply)
        }
    }

    Column(
        modifier = Modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        state.lastReply?.let { reply ->
            Text(
                text = stringResource(R.string.nim_app_took, reply.count, reply.pile + 1),
                style = MaterialTheme.typography.bodyLarge,
            )
        }
        Text(
            text = stringResource(if (playerTurn) R.string.nim_your_turn else R.string.nim_app_thinking),
            style = MaterialTheme.typography.titleMedium,
        )
        state.piles.forEachIndexed { pile, sticks ->
            PileRow(pile, sticks, enabled = playerTurn) { count -> act(NimAction.Take(NimMove(pile, count))) }
        }
    }
}

/** Pile [pile] (from 0) as its label and rows of sticks; stick k takes `sticks - k + 1`. */
@Composable
private fun PileRow(
    pile: Int,
    sticks: Int,
    enabled: Boolean,
    onTake: (count: Int) -> Unit,
) {
    val color = if (enabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
    Column(verticalArrangement = Arrangement.spacedBy(STICK_GAP.dp)) {
        Text(text = stringResource(R.string.nim_pile, pile + 1, sticks), style = MaterialTheme.typography.labelLarge)
        List(sticks) { it + 1 }.chunked(STICKS_PER_LINE).forEach { line ->
            Row(horizontalArrangement = Arrangement.spacedBy(STICK_GAP.dp)) {
                line.forEach { stick ->
                    val name = stringResource(R.string.nim_stick, pile + 1, stick)
                    Box(
                        modifier =
                            Modifier
                                .size(width = STICK_WIDTH.dp, height = STICK_HEIGHT.dp)
                                .clip(RoundedCornerShape(STICK_CORNER.dp))
                                .background(color)
                                .clickable(enabled = enabled) { onTake(sticks - stick + 1) }
                                .semantics { contentDescription = name },
                    )
                }
            }
        }
    }
}

private const val STICKS_PER_LINE = 12
private const val STICK_WIDTH = 20
private const val STICK_HEIGHT = 40
private const val STICK_GAP = 4
private const val STICK_CORNER = 4
