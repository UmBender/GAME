package dev.game.app.ui.result

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.game.app.R
import dev.game.app.ui.icon.GameIcon
import dev.game.core.game.GameOption
import dev.game.core.game.MatchRecord
import dev.game.core.game.MatchResult

/**
 * The outcome of a finished match, with buttons to play again or go back
 * home. [reveal] is what the game shows about the match (ADR-T10-1);
 * [gameIcon] sits beside [gameName] (ADR-T21-1). The
 * parameter list is long on purpose: a screen takes its content and
 * callbacks as parameters, the Compose way.
 */
@Suppress("LongParameterList")
@Composable
fun ResultScreen(
    record: MatchRecord,
    gameName: String,
    levelChange: LevelChange? = null,
    reveal: String? = null,
    @DrawableRes gameIcon: Int? = null,
    options: List<GameOption> = emptyList(),
    onAgain: () -> Unit,
    onBack: () -> Unit,
) {
    Surface(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.safeDrawingPadding().verticalScroll(rememberScrollState()).padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                if (gameIcon != null) GameIcon(gameIcon)
                Text(text = gameName, style = MaterialTheme.typography.titleMedium)
            }
            Text(text = stringResource(record.result.label), style = MaterialTheme.typography.headlineLarge)
            if (reveal != null) {
                Text(text = reveal, style = MaterialTheme.typography.titleLarge)
            }
            Text(text = stringResource(R.string.level, record.level))
            if (levelChange != null) {
                Text(
                    text =
                        if (levelChange.from == levelChange.to) {
                            stringResource(R.string.result_level_kept)
                        } else {
                            stringResource(R.string.result_level_change, levelChange.from, levelChange.to)
                        },
                    style = MaterialTheme.typography.titleMedium,
                )
            }
            Text(text = stringResource(R.string.result_duration, formatDuration(record.durationMillis)))
            record.metrics.forEach { (name, value) ->
                Text(text = stringResource(R.string.result_metric, name, value))
            }
            Text(
                text = stringResource(R.string.result_seed, record.seed),
                style = MaterialTheme.typography.bodySmall,
            )
            options.filter { it.id in record.options }.forEach { option ->
                Text(
                    text =
                        stringResource(
                            R.string.option_value,
                            option.label,
                            option.textOf(record.options.getValue(option.id)),
                        ),
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(onClick = onAgain) { Text(stringResource(R.string.result_again)) }
                OutlinedButton(onClick = onBack) { Text(stringResource(R.string.result_back)) }
            }
        }
    }
}

/** Minutes and seconds, rounded down: 65 400 ms is "1:05". */
internal fun formatDuration(millis: Long): String {
    val seconds = millis / MILLIS_PER_SECOND
    return "%d:%02d".format(seconds / SECONDS_PER_MINUTE, seconds % SECONDS_PER_MINUTE)
}

private const val MILLIS_PER_SECOND = 1_000L
private const val SECONDS_PER_MINUTE = 60L

private val MatchResult.label: Int
    get() =
        when (this) {
            MatchResult.Won -> R.string.result_won
            MatchResult.Lost -> R.string.result_lost
            MatchResult.Abandoned -> R.string.result_abandoned
        }

@Preview
@Composable
private fun ResultScreenPreview() {
    val record =
        MatchRecord(
            gameId = "fake",
            level = 3,
            seed = 12_345L,
            durationMillis = 65_400L,
            result = MatchResult.Won,
            metrics = mapOf("Jogadas" to PREVIEW_MOVES),
        )
    MaterialTheme {
        ResultScreen(record, "Jogo de teste", LevelChange(from = 3, to = 4), onAgain = {}, onBack = {})
    }
}

private const val PREVIEW_MOVES = 4
