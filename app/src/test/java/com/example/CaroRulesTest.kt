package com.example

import com.example.game.CaroRules
import com.example.model.CellState
import com.example.model.GameResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CaroRulesTest {

  private fun emptyBoard(): IntArray = IntArray(CaroRules.CELL_COUNT)

  private fun IntArray.place(row: Int, col: Int, state: CellState) {
    this[CaroRules.indexOf(row, col)] = state.code
  }

  @Test
  fun horizontalFiveOpen_isWin() {
    val b = emptyBoard()
    for (c in 5..9) b.place(7, c, CellState.X)

    val result = CaroRules.checkWinAt(b, 7, 7)
    assertNotNull(result)
    assertEquals(CellState.X, result!!.winner)
    assertEquals(5, result.winningLine.size)
  }

  @Test
  fun verticalFiveBlockedOneEnd_isWin() {
    val b = emptyBoard()
    b.place(2, 6, CellState.O)
    for (r in 3..7) b.place(r, 6, CellState.X)

    val result = CaroRules.checkWinAt(b, 5, 6)
    assertNotNull(result)
    assertEquals(CellState.X, result!!.winner)
    assertEquals(5, result.winningLine.size)
  }

  @Test
  fun diagonalFiveMain_isWin() {
    val b = emptyBoard()
    for (i in 0..4) b.place(4 + i, 4 + i, CellState.O)

    val result = CaroRules.checkWinAt(b, 6, 6)
    assertNotNull(result)
    assertEquals(CellState.O, result!!.winner)
    assertEquals(5, result.winningLine.size)
  }

  @Test
  fun diagonalFiveAnti_isWin() {
    val b = emptyBoard()
    for (i in 0..4) b.place(4 + i, 10 - i, CellState.X)

    val result = CaroRules.checkWinAt(b, 6, 8)
    assertNotNull(result)
    assertEquals(CellState.X, result!!.winner)
  }

  @Test
  fun exactFiveBlockedBothEndsByOpponent_isNotWin() {
    val b = emptyBoard()
    b.place(7, 4, CellState.O)
    for (c in 5..9) b.place(7, c, CellState.X)
    b.place(7, 10, CellState.O)

    val result = CaroRules.checkWinAt(b, 7, 7)
    assertNull(result)
    assertEquals(GameResult.InProgress, CaroRules.evaluateGameResult(b))
  }

  @Test
  fun exactFiveAtBoardEdgeBlockedInnerEnd_isStillWin() {
    val b = emptyBoard()
    for (c in 0..4) b.place(7, c, CellState.X)
    b.place(7, 5, CellState.O)

    val result = CaroRules.checkWinAt(b, 7, 2)
    assertNotNull(result)
    assertEquals(CellState.X, result!!.winner)
  }

  @Test
  fun sixInARowBlockedBothEnds_isWin() {
    val b = emptyBoard()
    b.place(7, 3, CellState.O)
    for (c in 4..9) b.place(7, c, CellState.X)
    b.place(7, 10, CellState.O)

    val result = CaroRules.checkWinAt(b, 7, 6)
    assertNotNull(result)
    assertEquals(CellState.X, result!!.winner)
    assertEquals(6, result.winningLine.size)
  }

  @Test
  fun fullBoardWithoutFive_isDraw() {
    val b = emptyBoard()
    // Mẫu lặp 4x4 đã kiểm chứng toán học: chuỗi liên tiếp tối đa = 3 theo mọi hướng ngang/dọc/chéo.
    val tile =
      arrayOf(
        booleanArrayOf(true, true, false, false),
        booleanArrayOf(false, false, true, true),
        booleanArrayOf(true, false, false, true),
        booleanArrayOf(false, true, true, false),
      )
    for (r in 0 until CaroRules.BOARD_SIZE) {
      for (c in 0 until CaroRules.BOARD_SIZE) {
        val pattern = if (tile[r % 4][c % 4]) CellState.X else CellState.O
        b.place(r, c, pattern)
      }
    }

    assertTrue(CaroRules.isBoardFull(b))
    assertEquals(GameResult.Draw, CaroRules.evaluateGameResult(b))
  }
}
