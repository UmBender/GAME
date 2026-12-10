package dev.game.app.ui.options

import androidx.compose.runtime.Composable
import dev.game.core.game.GameInfo
import dev.game.core.game.GameOption

/** Test tag of the button that opens the options screen. */
const val OPTIONS_BUTTON_TAG = "options-button"

/** The "Opções" button, shown only when one of [options] is exposed. */
@Composable
fun OptionsButton(
    options: List<GameOption>,
    onClick: () -> Unit,
) {
    TODO()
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
    TODO()
}
