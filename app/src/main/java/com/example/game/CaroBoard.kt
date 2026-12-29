package com.example.game

import com.example.model.CellState
import com.example.model.GameResult
import com.example.model.Move
import com.example.model.Position

/** Bàn cờ bất biến ở lớp giao diện giúp Compose tối ưu tái vẽ và hoàn tác an toàn. */
data class CaroBoard(
  val cells: List<CellState> = List(CaroRules.CELL_COUNT) { CellState.EMPTY },
  val moveHistory: List<Move> = emptyList(),
) {
  val moveCount: Int
    get() = moveHistory.size

  val lastMove: Move?
    get() = moveHistory.lastOrNull()

  fun cellAt(row: Int, col: Int): CellState {
    if (!CaroRules.inBounds(row, col)) return CellState.EMPTY
    return cells[CaroRules.indexOf(row, col)]
  }

  fun isEmpty(position: Position): Boolean =
    CaroRules.inBounds(position.row, position.col) &&
      cells[CaroRules.indexOf(position.row, position.col)] == CellState.EMPTY

  fun isBoardEmpty(): Boolean = moveHistory.isEmpty()

  fun withMove(position: Position, player: CellState): CaroBoard {
    val idx = CaroRules.indexOf(position.row, position.col)
    if (!CaroRules.inBounds(position.row, position.col) || cells[idx] != CellState.EMPTY) {
      return this
    }
    val nextCells = cells.toMutableList()
    nextCells[idx] = player
    return CaroBoard(cells = nextCells, moveHistory = moveHistory + Move(position, player))
  }

  fun undoMoves(count: Int): CaroBoard {
    if (count <= 0 || moveHistory.isEmpty()) return this
    val removeCount = minOf(count, moveHistory.size)
    val nextCells = cells.toMutableList()
    for (i in moveHistory.size - removeCount until moveHistory.size) {
      val pos = moveHistory[i].position
      nextCells[CaroRules.indexOf(pos.row, pos.col)] = CellState.EMPTY
    }
    return CaroBoard(
      cells = nextCells,
      moveHistory = moveHistory.subList(0, moveHistory.size - removeCount),
    )
  }

  fun toIntArray(): IntArray = IntArray(CaroRules.CELL_COUNT) { cells[it].code }

  fun checkResultAfterMove(position: Position): GameResult {
    val arr = toIntArray()
    val win = CaroRules.checkWinAt(arr, position.row, position.col)
    if (win != null) return win
    return if (CaroRules.isBoardFull(arr)) GameResult.Draw else GameResult.InProgress
  }

  companion object {
    fun fromIntArray(arr: IntArray, moveHistory: List<Move> = emptyList()): CaroBoard =
      CaroBoard(cells = arr.map { CellState.fromCode(it) }, moveHistory = moveHistory)
  }
}
