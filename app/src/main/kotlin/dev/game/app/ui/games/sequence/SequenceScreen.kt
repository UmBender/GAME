package dev.game.app.ui.games.sequence

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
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
import dev.game.core.games.sequence.SequenceAction
import dev.game.core.games.sequence.SequenceGame
import dev.game.core.games.sequence.SequenceParams
import dev.game.core.games.sequence.SequenceState
import dev.game.core.games.sequence.SequenceTransform
import dev.game.core.grid.Cell
import dev.game.core.grid.Grid

/** Transformed sequence game and its screen; reveals expected sequence on result (ADR-T10-1). */
val transformedSequencePlayable: PlayableGame<SequenceParams, SequenceState, SequenceAction> =
    PlayableGame(
        SequenceGame(),
        icon = R.drawable.ic_game_transformed_sequence,
        reveal = { params -> sequenceReveal(params) },
    ) { state, onAction -> SequenceScreen(state, onAction) }

/** Displays the transform prompt, round progress, give-up button, and the flashing grid. */
@Composable
fun SequenceScreen(
    state: SequenceState,
    onAction: (SequenceAction) -> Unit,
) {
    val clock = LocalMatchClock.current
    val phases = remember(state.roundIndex, state.sequence) { FlashPhases(state.currentFlash, clock) }
    val roundStartedAt = remember(phases) { clock.nowMillis() }
    var tapFeedback by remember(phases) { mutableStateOf<TapFeedback?>(null) }

    LaunchedEffect(tapFeedback) {
        val feedback = tapFeedback ?: return@LaunchedEffect
        while (clock.nowMillis() < feedback.untilMillis) {
            withFrameNanos { }
        }
        tapFeedback = null
    }

    FlashHost(phases) { phase, onInput ->
        val recalling = phase == FlashPhase.Recall
        val litCell = (phase as? FlashPhase.Memorize)?.visibleItem?.let { state.currentShown.getOrNull(it) }
        val tappedCell = tapFeedback?.cell

        Column(
            modifier = Modifier.verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Header(state, onAction)
            Text(
                text = stringResource(transformLabel(state.currentTransform)),
                style = MaterialTheme.typography.titleLarge,
            )
            GridBoard(
                grid = Grid.of(state.side, state.side) { lookAt(it, litCell, tappedCell) },
                onTap = { cell ->
                    if (onInput() == FlashInput.Accepted) {
                        val now = clock.nowMillis()
                        tapFeedback = TapFeedback(cell = cell, untilMillis = now + TAP_FEEDBACK_MILLIS)
                        onAction(SequenceAction.Tap(cell = cell, atMillis = now - roundStartedAt))
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = recalling,
            ) { _, look -> SequenceCell(look) }
        }
    }
}

@Composable
private fun Header(
    state: SequenceState,
    onAction: (SequenceAction) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column {
            Text(
                text = stringResource(R.string.sequence_round, state.roundIndex + 1, state.rounds),
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = stringResource(R.string.sequence_taps, state.enteredCount, state.currentShown.size),
                style = MaterialTheme.typography.bodyMedium,
            )
        }
        OutlinedButton(onClick = { onAction(SequenceAction.GiveUp) }) {
            Text(stringResource(R.string.sequence_give_up))
        }
    }
}

private data class TapFeedback(
    val cell: Cell,
    val untilMillis: Long,
)

private enum class CellLook(
    @param:StringRes val description: Int,
) {
    LIT(R.string.sequence_lit),
    TAPPED(R.string.sequence_tapped),
    DARK(R.string.sequence_dark),
}

private fun lookAt(
    cell: Cell,
    litCell: Cell?,
    tappedCell: Cell?,
): CellLook =
    when (cell) {
        litCell -> CellLook.LIT
        tappedCell -> CellLook.TAPPED
        else -> CellLook.DARK
    }

@Composable
private fun SequenceCell(look: CellLook) {
    val colors = MaterialTheme.colorScheme
    val fill =
        when (look) {
            CellLook.LIT -> colors.primary
            CellLook.TAPPED -> colors.tertiary
            CellLook.DARK -> colors.surfaceVariant
        }
    val description = stringResource(look.description)
    Box(
        modifier =
            Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(CELL_CORNER.dp))
                .background(fill)
                .semantics { stateDescription = description },
    )
}

@StringRes
private fun transformLabel(transform: SequenceTransform): Int =
    when (transform) {
        SequenceTransform.NONE -> R.string.sequence_transform_none
        SequenceTransform.REVERSE -> R.string.sequence_transform_reverse
        SequenceTransform.MIRROR_HORIZONTAL -> R.string.sequence_transform_mirror
        SequenceTransform.ROTATE_90_CW -> R.string.sequence_transform_rotate
        SequenceTransform.MIRROR_AND_REVERSE -> R.string.sequence_transform_mirror_reverse
    }

@Composable
private fun sequenceReveal(params: SequenceParams): String {
    val distinctTransforms = params.roundTransforms.distinct()
    return if (distinctTransforms.size == 1) {
        val transformText = stringResource(transformLabel(distinctTransforms.single()))
        val expectedText = formatSequence(params.expectedForRound(params.rounds - 1))
        stringResource(R.string.sequence_reveal_uniform, transformText, expectedText)
    } else {
        val roundLines =
            (0 until params.rounds).map { roundIndex ->
                val transformText = stringResource(transformLabel(params.roundTransforms[roundIndex]))
                val expectedText = formatSequence(params.expectedForRound(roundIndex))
                stringResource(R.string.sequence_reveal_round, roundIndex + 1, transformText, expectedText)
            }
        stringResource(R.string.sequence_reveal_mixed, roundLines.joinToString("\n"))
    }
}

private fun formatSequence(cells: List<Cell>): String =
    cells.joinToString(" → ") { "(${it.row + 1}, ${it.col + 1})" }

private const val CELL_CORNER = 6
private const val TAP_FEEDBACK_MILLIS = 200L
