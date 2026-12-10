package dev.game.core.games.lamps

import dev.game.core.grid.Grid

/** A board drawn as rows: `.` empty, `L` lamp, `x` dot, `#` plain wall, `0`..`4` numbered wall. */
fun lampsBoard(vararg rows: String): Grid<LampsSquare> =
    Grid.fromRows(
        rows.map { row ->
            row.map { symbol ->
                when (symbol) {
                    '.' -> LampsSquare.White(LampsMark.EMPTY)
                    'L' -> LampsSquare.White(LampsMark.LAMP)
                    'x' -> LampsSquare.White(LampsMark.DOT)
                    '#' -> LampsSquare.Wall(null)
                    else -> LampsSquare.Wall(symbol.digitToInt())
                }
            }
        },
    )
