package dev.game.app.ui.games.trios

import dev.game.core.games.trios.TrioCard
import dev.game.core.games.trios.TrioColor
import dev.game.core.games.trios.TrioFilling
import dev.game.core.games.trios.TrioShape

/** What the screen reader says of [card], such as "2 quadrados azuis listrados". */
fun cardDescription(card: TrioCard): String {
    val many = card.count > 1

    fun agree(
        one: String,
        several: String,
    ) = if (many) several else one

    val shape =
        when (card.shape) {
            TrioShape.CIRCLE -> agree("círculo", "círculos")
            TrioShape.SQUARE -> agree("quadrado", "quadrados")
            TrioShape.TRIANGLE -> agree("triângulo", "triângulos")
        }
    val color =
        when (card.color) {
            TrioColor.BLUE -> agree("azul", "azuis")
            TrioColor.ORANGE -> "laranja"
            TrioColor.BLACK -> agree("preto", "pretos")
        }
    val filling =
        when (card.filling) {
            TrioFilling.OUTLINE -> "em contorno"
            TrioFilling.STRIPED -> agree("listrado", "listrados")
            TrioFilling.SOLID -> agree("cheio", "cheios")
        }
    return "${card.count} $shape $color $filling"
}
