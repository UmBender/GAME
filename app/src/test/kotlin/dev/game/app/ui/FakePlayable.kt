package dev.game.app.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import dev.game.app.ui.match.PlayableGame
import dev.game.core.game.FakeAction
import dev.game.core.game.FakeGame
import dev.game.core.game.GameInfo

/** The test-only [FakeGame] with buttons that win, lose or add one. */
fun fakePlayable(info: GameInfo = FakeGame().info): PlayableGame<*, *, *> =
    PlayableGame(FakeGame(info)) { state, onAction ->
        Column {
            Text("Total ${state.total} de ${state.target}")
            Button(onClick = { onAction(FakeAction(state.target - state.total)) }) { Text("Acertar") }
            Button(onClick = { onAction(FakeAction(state.target - state.total + 1)) }) { Text("Estourar") }
            Button(onClick = { onAction(FakeAction(1)) }) { Text("Somar 1") }
        }
    }
