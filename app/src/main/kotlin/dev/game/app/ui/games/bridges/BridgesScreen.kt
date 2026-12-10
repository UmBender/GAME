package dev.game.app.ui.games.bridges

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.game.app.R
import dev.game.app.ui.grid.GridBoard
import dev.game.app.ui.match.PlayableGame
import dev.game.core.games.bridges.BridgesAction
import dev.game.core.games.bridges.BridgesGame
import dev.game.core.games.bridges.BridgesParams
import dev.game.core.games.bridges.BridgesRules
import dev.game.core.games.bridges.BridgesState
import dev.game.core.games.bridges.Link
import dev.game.core.grid.Cell
import dev.game.core.grid.Grid

/** Bridges and its screen; the result screen lists one solution. */
val bridgesPlayable: PlayableGame<BridgesParams, BridgesState, BridgesAction> =
    PlayableGame(
        BridgesGame(),
        icon = R.drawable.ic_game_bridges,
        reveal = { params -> bridgesSolution(params) },
    ) { state, onAction -> BridgesScreen(state, onAction) }

/** The tap counter and the give-up button above the islands and their bridges. */
@Composable
fun BridgesScreen(
    state: BridgesState,
    onAction: (BridgesAction) -> Unit,
) {
    var selected by remember(state.islands) { mutableStateOf<Cell?>(null) }
    val crossed =
        state.bridges
            .flatMap { (link, count) ->
                val bridge = Crossing(BridgesRules.isHorizontal(link), count)
                BridgesRules.between(link).map { it to bridge }
            }.toMap()
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.bridges_counter, state.taps),
                style = MaterialTheme.typography.titleMedium,
            )
            OutlinedButton(onClick = { onAction(BridgesAction.GiveUp) }) {
                Text(stringResource(R.string.bridges_give_up))
            }
        }
        GridBoard(
            grid = Grid.of(state.side, state.side) { it },
            onTap = { cell ->
                if (cell in state.islands) {
                    val from = selected
                    val joins =
                        from != null &&
                            BridgesRules.canBridge(state.islands.keys, state.bridges, Link.of(from, cell))
                    if (from != null && joins) onAction(BridgesAction.Connect(from, cell))
                    selected = cell.takeUnless { joins || it == from }
                }
            },
            modifier = Modifier.fillMaxWidth(),
        ) { cell, _ ->
            val number = state.islands[cell]
            if (number != null) {
                Island(number, BridgesRules.degree(state.bridges, cell), cell == selected)
            } else {
                crossed[cell]?.let { BridgeSegment(it) }
            }
        }
    }
}

/** The bridges over a cell: their direction and how many. */
private data class Crossing(
    val horizontal: Boolean,
    val count: Int,
)

/** A numbered circle: faded once met, in the error color with bridges to spare. */
@Composable
private fun Island(
    number: Int,
    degree: Int,
    isSelected: Boolean,
) {
    val description =
        when {
            degree > number -> stringResource(R.string.bridges_island_over, number, degree)
            degree == number -> stringResource(R.string.bridges_island_met, number)
            else -> stringResource(R.string.bridges_island, number, degree)
        }
    val colors = MaterialTheme.colorScheme
    val (background, content) =
        when {
            isSelected -> colors.primary to colors.onPrimary
            degree > number -> colors.error to colors.onError
            else -> colors.primaryContainer to colors.onPrimaryContainer
        }
    Box(
        modifier =
            Modifier
                .fillMaxSize()
                .alpha(if (degree == number && !isSelected) MET_ALPHA else 1f)
                .clip(CircleShape)
                .background(background)
                .semantics {
                    stateDescription = description
                    selected = isSelected
                },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = number.toString(),
            color = content,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
        )
    }
}

/** One or two lines across the cell, long enough to reach the neighbouring islands. */
@Composable
private fun BridgeSegment(bridge: Crossing) {
    val description =
        stringResource(if (bridge.count == 1) R.string.bridges_single else R.string.bridges_double)
    val color = MaterialTheme.colorScheme.onSurface
    Box(
        modifier =
            Modifier
                .fillMaxSize()
                .semantics { stateDescription = description }
                .drawBehind {
                    // past both paddings of the board's gap, up to the next cell's content
                    val reach = REACH.dp.toPx()
                    val spread = SPREAD.dp.toPx()
                    val offsets = if (bridge.count == 1) listOf(0f) else listOf(-spread, spread)
                    offsets.forEach { offset ->
                        val (start, end) =
                            if (bridge.horizontal) {
                                val y = center.y + offset
                                Offset(-reach, y) to Offset(size.width + reach, y)
                            } else {
                                val x = center.x + offset
                                Offset(x, -reach) to Offset(x, size.height + reach)
                            }
                        drawLine(color, start, end, strokeWidth = STROKE.dp.toPx())
                    }
                },
    )
}

/** The solution of [params] as a list of bridges, by the line and column of their ends. */
@Composable
private fun bridgesSolution(params: BridgesParams): String {
    val bridges =
        params.solution.entries
            .sortedWith(compareBy({ it.key.a.row }, { it.key.a.col }, { it.key.b.row }, { it.key.b.col }))
            .joinToString(", ") { (link, count) ->
                val sign = if (count == 1) "-" else "="
                "${link.a.row + 1}.${link.a.col + 1}$sign${link.b.row + 1}.${link.b.col + 1}"
            }
    return stringResource(R.string.bridges_reveal, bridges)
}

private const val MET_ALPHA = 0.38f
private const val REACH = 4
private const val SPREAD = 3
private const val STROKE = 2
