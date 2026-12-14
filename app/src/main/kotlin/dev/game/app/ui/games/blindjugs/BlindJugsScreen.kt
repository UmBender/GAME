package dev.game.app.ui.games.blindjugs

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.game.app.R
import dev.game.app.ui.match.PlayableGame
import dev.game.core.games.blindjugs.BlindJugsAction
import dev.game.core.games.blindjugs.BlindJugsGame
import dev.game.core.games.blindjugs.BlindJugsParams
import dev.game.core.games.blindjugs.BlindJugsRules
import dev.game.core.games.blindjugs.BlindJugsState
import dev.game.core.games.blindjugs.BlindJugsStep

private const val SECTION_SPACING_DP = 12
private const val CARD_SPACING_DP = 8
private const val CARD_PADDING_DP = 12
private const val CARD_RADIUS_DP = 12
private const val SELECTED_BORDER_DP = 2
private const val UNSELECTED_BORDER_DP = 1

/** Blind jugs game and its screen; reveals the shortest BFS solution on result (ADR-T10-1). */
val blindJugsPlayable: PlayableGame<BlindJugsParams, BlindJugsState, BlindJugsAction> =
    PlayableGame(
        BlindJugsGame(),
        icon = R.drawable.ic_game_blind_jugs,
        reveal = { params -> blindJugsReveal(params) },
    ) { state, onAction -> BlindJugsScreen(state, onAction) }

/** Displays the target volume, hidden-volume jug cards, and fill/empty/pour/declare controls. */
@Composable
fun BlindJugsScreen(
    state: BlindJugsState,
    onAction: (BlindJugsAction) -> Unit,
) {
    val finished = state.gaveUp || state.moves > state.moveLimit || state.declaredJug != null
    var selectedJug by remember(state.capacities, state.target) { mutableStateOf<Int?>(null) }

    Column(
        modifier = Modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(SECTION_SPACING_DP.dp),
    ) {
        Header(
            state = state,
            finished = finished,
            onGiveUp = { onAction(BlindJugsAction.GiveUp) },
        )
        Text(
            text = stringResource(R.string.blind_jugs_instruction),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Column(verticalArrangement = Arrangement.spacedBy(CARD_SPACING_DP.dp)) {
            state.capacities.forEachIndexed { index, capacity ->
                JugCard(
                    index = index,
                    capacity = capacity,
                    volume = state.volumes[index],
                    volumeRevealed = state.volumesRevealed,
                    selected = selectedJug == index,
                    enabled = !finished,
                    onClick = {
                        val current = selectedJug
                        selectedJug =
                            when (current) {
                                null -> index
                                index -> null
                                else -> {
                                    onAction(BlindJugsAction.Pour(from = current, to = index))
                                    null
                                }
                            }
                    },
                )
            }
        }
        ActionButtons(
            hasSelection = selectedJug != null,
            enabled = !finished,
            onFill = { selectedJug?.let { onAction(BlindJugsAction.Fill(it)) } },
            onEmpty = { selectedJug?.let { onAction(BlindJugsAction.Empty(it)) } },
            onDeclare = { selectedJug?.let { onAction(BlindJugsAction.Declare(it)) } },
        )
    }
}

@Composable
private fun Header(
    state: BlindJugsState,
    finished: Boolean,
    onGiveUp: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = stringResource(R.string.blind_jugs_target, state.target),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = stringResource(R.string.blind_jugs_moves, state.moves, state.moveLimit),
                style = MaterialTheme.typography.bodyMedium,
            )
            Text(
                text = stringResource(R.string.blind_jugs_minimum, state.minMoves),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        OutlinedButton(onClick = onGiveUp, enabled = !finished) {
            Text(stringResource(R.string.blind_jugs_give_up))
        }
    }
}

@Composable
private fun JugCard(
    index: Int,
    capacity: Int,
    volume: Int,
    volumeRevealed: Boolean,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val selectedText =
        stringResource(
            if (selected) R.string.blind_jugs_jug_selected else R.string.blind_jugs_jug_unselected,
        )
    val cardDescription = stringResource(R.string.blind_jugs_jug_description, index + 1, capacity)
    val containerColor =
        if (selected) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceVariant
        }
    val borderColor =
        if (selected) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.outlineVariant
        }
    val borderWidth = if (selected) SELECTED_BORDER_DP.dp else UNSELECTED_BORDER_DP.dp

    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(CARD_RADIUS_DP.dp),
        color = containerColor,
        border = BorderStroke(borderWidth, borderColor),
        modifier =
            Modifier
                .fillMaxWidth()
                .semantics {
                    contentDescription = cardDescription
                    stateDescription = selectedText
                },
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(CARD_PADDING_DP.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = stringResource(R.string.blind_jugs_jug_title, index + 1),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = stringResource(R.string.blind_jugs_jug_capacity, capacity),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            Text(
                text =
                    if (volumeRevealed) {
                        stringResource(R.string.blind_jugs_jug_volume_shown, volume)
                    } else {
                        stringResource(R.string.blind_jugs_jug_volume_hidden)
                    },
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
            )
        }
    }
}

@Composable
private fun ActionButtons(
    hasSelection: Boolean,
    enabled: Boolean,
    onFill: () -> Unit,
    onEmpty: () -> Unit,
    onDeclare: () -> Unit,
) {
    val active = enabled && hasSelection
    Column(verticalArrangement = Arrangement.spacedBy(CARD_SPACING_DP.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(CARD_SPACING_DP.dp),
        ) {
            OutlinedButton(
                onClick = onFill,
                enabled = active,
                modifier = Modifier.weight(1f),
            ) {
                Text(stringResource(R.string.blind_jugs_fill))
            }
            OutlinedButton(
                onClick = onEmpty,
                enabled = active,
                modifier = Modifier.weight(1f),
            ) {
                Text(stringResource(R.string.blind_jugs_empty))
            }
        }
        Button(
            onClick = onDeclare,
            enabled = active,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(stringResource(R.string.blind_jugs_declare))
        }
    }
}

@Composable
internal fun blindJugsReveal(params: BlindJugsParams): String? {
    val path = BlindJugsRules.shortestPath(params.capacities, params.target) ?: return null
    val stepLabels =
        path.map { step ->
            when (step) {
                is BlindJugsStep.Fill -> stringResource(R.string.blind_jugs_step_fill, step.index + 1)
                is BlindJugsStep.Empty -> stringResource(R.string.blind_jugs_step_empty, step.index + 1)
                is BlindJugsStep.Pour ->
                    stringResource(R.string.blind_jugs_step_pour, step.from + 1, step.to + 1)
            }
        }
    return stringResource(
        R.string.blind_jugs_reveal,
        params.target,
        params.minMoves,
        stepLabels.joinToString(", "),
    )
}
