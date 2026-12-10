package dev.game.app.ui.games.cages

import androidx.activity.ComponentActivity
import androidx.compose.material3.Text
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import dev.game.core.games.cages.Cage
import dev.game.core.games.cages.CageOp
import dev.game.core.games.cages.CagesAction
import dev.game.core.games.cages.CagesGame
import dev.game.core.games.cages.CagesState
import dev.game.core.grid.Cell
import dev.game.core.grid.Grid
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/** The smallest common phone, as in the other game screen tests. */
@Config(qualifiers = "w360dp-h640dp")
@RunWith(AndroidJUnit4::class)
class CagesScreenTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    /** A hand-made 4 × 4 board with every operation and one single cell. */
    private val cages =
        listOf(
            cage(CageOp.DIVIDE, 2, Cell(0, 0), Cell(0, 1)),
            cage(CageOp.SUBTRACT, 1, Cell(0, 2), Cell(0, 3)),
            cage(CageOp.ADD, 5, Cell(1, 0), Cell(2, 0)),
            cage(CageOp.MULTIPLY, 8, Cell(1, 1), Cell(1, 2), Cell(1, 3)),
            cage(CageOp.ADD, 10, Cell(2, 1), Cell(2, 2), Cell(3, 1), Cell(3, 2)),
            cage(CageOp.SUBTRACT, 2, Cell(2, 3), Cell(3, 3)),
            cage(null, 4, Cell(3, 0)),
        )
    private val start =
        CagesState(
            cages = cages,
            values = Grid.of(4, 4) { null },
            notes = Grid.of(4, 4) { emptySet() },
        )

    private fun cage(
        op: CageOp?,
        target: Int,
        vararg cells: Cell,
    ) = Cage(cells.toSet(), op, target)

    private fun show(
        state: CagesState,
        onAction: (CagesAction) -> Unit = {},
    ) {
        compose.setContent { CagesScreen(state, onAction) }
    }

    /** The node of a grid cell, found by its "Linha L, coluna C" description (from 1). */
    private fun cellNode(cell: Cell) =
        compose.onNodeWithContentDescription("Linha ${cell.row + 1}, coluna ${cell.col + 1}")

    private fun hasState(
        cell: Cell,
        state: String,
    ) {
        cellNode(cell).assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, state))
    }

    @Test
    fun `cage label shows target and operation`() {
        show(start)

        val labels =
            mapOf(
                Cell(0, 0) to "2÷",
                Cell(0, 2) to "1−",
                Cell(1, 0) to "5+",
                Cell(1, 1) to "8×",
                Cell(2, 1) to "10+",
                Cell(2, 3) to "2−",
                Cell(3, 0) to "4",
            )
        labels.forEach { (cell, label) -> cellNode(cell).assert(hasText(label)) }
        // Only the first cell of a cage carries its label.
        cellNode(Cell(0, 1)).assert(hasText("2÷").not())
        cellNode(Cell(2, 0)).assert(hasText("5+").not())
    }

    @Test
    fun `wrong full cage is highlighted`() {
        // 1 and 3 miss 2÷; 4 and 3 reach 1−; the 5+ cage is only half filled.
        val values =
            start.values
                .set(Cell(0, 0), 1)
                .set(Cell(0, 1), 3)
                .set(Cell(0, 2), 4)
                .set(Cell(0, 3), 3)
                .set(Cell(1, 0), 2)

        show(start.copy(values = values))

        hasState(Cell(0, 0), "Valor 1, gaiola errada")
        hasState(Cell(0, 1), "Valor 3, repetido, gaiola errada")
        hasState(Cell(0, 2), "Valor 4")
        hasState(Cell(0, 3), "Valor 3, repetido")
        hasState(Cell(1, 0), "Valor 2")
        hasState(Cell(2, 0), "Vazia")
    }

    @Test
    fun `selecting a cell and a digit places it`() {
        val actions = mutableListOf<CagesAction>()
        show(start) { actions += it }
        compose.onNodeWithText("Jogadas: 0").assertIsDisplayed()

        cellNode(Cell(1, 2)).performClick()
        compose.onNodeWithContentDescription("Dígito 4").performClick()
        compose.waitForIdle()

        assertEquals(listOf(CagesAction.Place(Cell(1, 2), 4)), actions)
    }

    @Test
    fun `give up button reports giving up`() {
        val actions = mutableListOf<CagesAction>()
        show(start) { actions += it }

        compose.onNodeWithText("Desistir").performClick()
        compose.waitForIdle()

        assertEquals(listOf(CagesAction.GiveUp), actions)
    }

    @Test
    fun `noted cell lists its pencil marks`() {
        show(start.copy(notes = start.notes.set(Cell(1, 2), setOf(4, 1, 3, 2))))

        hasState(Cell(1, 2), "Notas 1, 2, 3, 4")
        cellNode(Cell(1, 2)).assert(hasText("1 2 3\n4"))
    }

    @Test
    fun `notes toggle and erase act on the selected cell`() {
        val actions = mutableListOf<CagesAction>()
        show(start) { actions += it }

        cellNode(Cell(1, 2)).performClick()
        compose.onNodeWithText("Notas").performClick()
        compose.onNodeWithContentDescription("Dígito 3").performClick()
        compose.onNodeWithText("Apagar").performClick()
        compose.waitForIdle()

        assertEquals(listOf(CagesAction.Note(Cell(1, 2), 3), CagesAction.Erase(Cell(1, 2))), actions)
    }

    @Test
    fun `reveal shows the solution`() {
        val params = CagesGame().generate(level = 1, seed = 7L)
        compose.setContent { Text(cagesPlayable.reveal(params).orEmpty()) }

        val rows = params.solution.toRows().joinToString("\n") { it.joinToString(" ") }
        compose.onNodeWithText("Gabarito:\n$rows").assertIsDisplayed()
    }
}
