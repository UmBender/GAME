package dev.game.app.ui.match

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.game.app.R
import dev.game.app.ui.icon.GameIcon
import dev.game.app.ui.options.OptionsButton
import dev.game.core.Clock
import dev.game.core.game.GameParams
import dev.game.core.game.MatchRecord
import dev.game.core.game.MatchSession
import dev.game.core.game.resolveOptions

/**
 * A match of [playable] at [level] from [seed], timed by [clock], which the
 * game content reads as [LocalMatchClock] (ADR-T15-1). Back asks before
 * abandoning; [onFinished] gets the record once it is won, lost or
 * abandoned. The match [options] and [onOptions] are two more inputs of
 * the same screen (T22), hence the long parameter list.
 */
@Suppress("LongParameterList")
@Composable
fun <P : GameParams<S>, S, A> MatchScreen(
    playable: PlayableGame<P, S, A>,
    level: Int,
    seed: Long,
    clock: Clock,
    onFinished: (MatchRecord) -> Unit,
    options: Map<String, Int> = resolveOptions(playable.game.info, level, emptyMap()),
    onOptions: () -> Unit = {},
) {
    val session =
        remember(playable, level, seed, options) {
            MatchSession(playable.game, playable.game.generate(level, seed, options), clock)
        }
    var state by remember(session) { mutableStateOf(session.state) }
    var askingToAbandon by remember(session) { mutableStateOf(false) }

    BackHandler(enabled = !session.isOver) { askingToAbandon = true }

    Surface(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.safeDrawingPadding().padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                GameIcon(playable.icon)
                Text(text = playable.game.info.name, style = MaterialTheme.typography.headlineSmall)
                OptionsButton(options = playable.game.info.options, onClick = onOptions)
            }
            Text(text = stringResource(R.string.level, level), style = MaterialTheme.typography.titleMedium)
            CompositionLocalProvider(LocalMatchClock provides clock) {
                playable.content(state) { action ->
                    if (!session.isOver) {
                        state = session.play(action)
                        if (session.isOver) onFinished(session.record().copy(options = options))
                    }
                }
            }
        }
    }

    if (askingToAbandon) {
        AbandonDialog(
            onConfirm = {
                askingToAbandon = false
                session.abandon()
                onFinished(session.record().copy(options = options))
            },
            onDismiss = { askingToAbandon = false },
        )
    }
}

@Composable
private fun AbandonDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.abandon_title)) },
        text = { Text(stringResource(R.string.abandon_text)) },
        confirmButton = { TextButton(onClick = onConfirm) { Text(stringResource(R.string.abandon_confirm)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.abandon_cancel)) } },
    )
}
