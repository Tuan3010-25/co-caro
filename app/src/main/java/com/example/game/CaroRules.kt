package com.example.game

import com.example.model.CellState
import com.example.model.GameResult
import com.example.model.Position

/**
 * Luật chơi Cờ Caro Việt Nam (bàn 15x15):
 * - Thắng khi có từ 5 quân liên tiếp trở lên theo hàng ngang, cột dọc hoặc 2 đường chéo.
 * - Ngoại lệ: ĐÚNG 5 quân liên tiếp bị đối phương chặn cả hai đầu thì KHÔNG tính là thắng.
 * - Nếu 6 quân liên tiếp trở lên thì vẫn thắng dù bị chặn hai đầu.
 * - Biên bàn cờ KHÔNG được coi là quân đối phương chặn.
 */
object CaroRules {
  const val BOARD_SIZE = 15
  const val CELL_COUNT = BOARD_SIZE * BOARD_SIZE
  const val EMPTY_CODE = 0

  val DIRECTIONS: Array<IntArray> =
    arrayOf(
      intArrayOf(0, 1), // Ngang
      intArrayOf(1, 0), // Dọc
      intArrayOf(1, 1), // Chéo chính
      intArrayOf(1, -1), // Chéo phụ
    )

  fun indexOf(row: Int, col: Int): Int = row * BOARD_SIZE + col

  fun inBounds(row: Int, col: Int): Boolean = row in 0 until BOARD_SIZE && col in 0 until BOARD_SIZE

  fun opponentCode(playerCode: Int): Int =
    when (playerCode) {
      CellState.X.code -> CellState.O.code
      CellState.O.code -> CellState.X.code
      else -> EMPTY_CODE
    }

  /** Kiểm tra xem nước vừa đánh tại (row, col) có tạo thành chiến thắng hợp lệ hay không. */
  fun checkWinAt(cells: IntArray, row: Int, col: Int): GameResult.Win? {
    val playerCode = cells[indexOf(row, col)]
    if (playerCode == EMPTY_CODE) return null
    val opponent = opponentCode(playerCode)

    for (dir in DIRECTIONS) {
      val dr = dir[0]
      val dc = dir[1]

      var startR = row
      var startC = col
      while (inBounds(startR - dr, startC - dc) && cells[indexOf(startR - dr, startC - dc)] == playerCode) {
        startR -= dr
        startC -= dc
      }

      var endR = row
      var endC = col
      while (inBounds(endR + dr, endC + dc) && cells[indexOf(endR + dr, endC + dc)] == playerCode) {
        endR += dr
        endC += dc
      }

      val count = maxOf(kotlin.math.abs(endR - startR), kotlin.math.abs(endC - startC)) + 1
      if (count >= 5) {
        val blockedStart =
          inBounds(startR - dr, startC - dc) && cells[indexOf(startR - dr, startC - dc)] == opponent
        val blockedEnd =
          inBounds(endR + dr, endC + dc) && cells[indexOf(endR + dr, endC + dc)] == opponent

        // Luật chặn hai đầu: đúng 5 quân bị chặn bởi quân đối phương ở cả hai đầu => chưa thắng.
        val isExactFiveBlockedBothEnds = (count == 5) && blockedStart && blockedEnd
        if (!isExactFiveBlockedBothEnds) {
          val line = ArrayList<Position>(count)
          var r = startR
          var c = startC
          repeat(count) {
            line.add(Position(r, c))
            r += dr
            c += dc
          }
          return GameResult.Win(CellState.fromCode(playerCode), line)
        }
      }
    }
    return null
  }

  /** Phiên bản nhanh trả về boolean phục vụ AI duyệt cây alpha-beta. */
  fun isWinningMove(cells: IntArray, row: Int, col: Int, playerCode: Int): Boolean {
    val idx = indexOf(row, col)
    if (cells[idx] != EMPTY_CODE) return false
    cells[idx] = playerCode
    val won = isWinAtFast(cells, row, col, playerCode)
    cells[idx] = EMPTY_CODE
    return won
  }

  fun isWinAtFast(cells: IntArray, row: Int, col: Int, playerCode: Int): Boolean {
    val opponent = opponentCode(playerCode)
    for (dir in DIRECTIONS) {
      val dr = dir[0]
      val dc = dir[1]

      var startR = row
      var startC = col
      var count = 1

      var r = row - dr
      var c = col - dc
      while (inBounds(r, c) && cells[indexOf(r, c)] == playerCode) {
        startR = r
        startC = c
        count++
        r -= dr
        c -= dc
      }

      var endR = row
      var endC = col
      r = row + dr
      c = col + dc
      while (inBounds(r, c) && cells[indexOf(r, c)] == playerCode) {
        endR = r
        endC = c
        count++
        r += dr
        c += dc
      }

      if (count > 5) return true
      if (count == 5) {
        val blockedStart =
          inBounds(startR - dr, startC - dc) && cells[indexOf(startR - dr, startC - dc)] == opponent
        val blockedEnd =
          inBounds(endR + dr, endC + dc) && cells[indexOf(endR + dr, endC + dc)] == opponent
        if (!(blockedStart && blockedEnd)) return true
      }
    }
    return false
  }

  /** Quét toàn bộ bàn cờ để kiểm tra trạng thái Thắng / Hòa / Đang chơi. */
  fun evaluateGameResult(cells: IntArray): GameResult {
    var hasEmpty = false
    for (r in 0 until BOARD_SIZE) {
      for (c in 0 until BOARD_SIZE) {
        val code = cells[indexOf(r, c)]
        if (code == EMPTY_CODE) {
          hasEmpty = true
        } else {
          val win = checkWinAt(cells, r, c)
          if (win != null) return win
        }
      }
    }
    return if (hasEmpty) GameResult.InProgress else GameResult.Draw
  }

  fun isBoardFull(cells: IntArray): Boolean = cells.none { it == EMPTY_CODE }
}
