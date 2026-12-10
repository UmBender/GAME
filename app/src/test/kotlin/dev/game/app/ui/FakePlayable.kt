package dev.game.app.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import dev.game.app.R
import dev.game.app.ui.match.PlayableGame
import dev.game.core.game.FakeAction
import dev.game.core.game.FakeGame
import dev.game.core.game.GameInfo

/** Icon of [fakePlayable]: any drawable of the app, not a game icon. */
val FAKE_ICON = R.drawable.ic_launcher_foreground

/** The test-only [FakeGame] with buttons that win, lose or add one; the result reveals the target. */
fun fakePlayable(info: GameInfo = FakeGame().info): PlayableGame<*, *, *> =
    PlayableGame(FakeGame(info), icon = FAKE_ICON, reveal = { params -> "Alvo: ${params.target}" }) { state, onAction ->
        Column {
            Text("Total ${state.total} de ${state.target}")
            Button(onClick = { onAction(FakeAction(state.target - state.total)) }) { Text("Acertar") }
            Button(onClick = { onAction(FakeAction(state.target - state.total + 1)) }) { Text("Estourar") }
            Button(onClick = { onAction(FakeAction(1)) }) { Text("Somar 1") }
        }
    }
