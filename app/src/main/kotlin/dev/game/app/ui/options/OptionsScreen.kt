package dev.game.app.ui.options

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.game.app.R
import dev.game.core.game.GameInfo
import dev.game.core.game.GameOption
import dev.game.core.game.resolveOptions

/** Test tag of the button that opens the options screen. */
const val OPTIONS_BUTTON_TAG = "options-button"

/** The "Opções" button, shown only when one of [options] is exposed. */
@Composable
fun OptionsButton(
    options: List<GameOption>,
    onClick: () -> Unit,
) {
    if (options.none { it.exposed }) return
    OutlinedButton(onClick = onClick, modifier = Modifier.testTag(OPTIONS_BUTTON_TAG)) {
        Text(stringResource(R.string.options_button))
    }
}

/** The exposed options of [info], each value tappable; a tap saves the new choice through [onChoose]. */
@Composable
fun OptionsScreen(
    info: GameInfo,
    level: Int,
    chosen: Map<String, Int>,
    onChoose: (Map<String, Int>) -> Unit,
    onBack: () -> Unit,
) {
    val exposed = info.options.filter { it.exposed }
    val current = resolveOptions(info, level, chosen)
    Surface(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.safeDrawingPadding().padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(text = info.name, style = MaterialTheme.typography.headlineSmall)
            exposed.forEach { option ->
                Text(text = option.label, style = MaterialTheme.typography.titleMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    option.values.forEach { value ->
                        val pick = {
                            onChoose(chosen.filterKeys { id -> exposed.any { it.id == id } } + (option.id to value))
                        }
                        if (current[option.id] == value) {
                            Button(onClick = pick) { Text(option.textOf(value)) }
                        } else {
                            OutlinedButton(onClick = pick) { Text(option.textOf(value)) }
                        }
                    }
                }
            }
            OutlinedButton(onClick = onBack) { Text(stringResource(R.string.options_back)) }
        }
    }
}
