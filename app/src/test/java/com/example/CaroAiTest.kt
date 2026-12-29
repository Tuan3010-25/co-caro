package com.example

import com.example.ai.CaroAi
import com.example.game.CaroRules
import com.example.model.CellState
import com.example.model.Difficulty
import com.example.model.Position
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CaroAiTest {

  private fun emptyBoard(): IntArray = IntArray(CaroRules.CELL_COUNT)

  private fun IntArray.place(row: Int, col: Int, state: CellState) {
    this[CaroRules.indexOf(row, col)] = state.code
  }

  @Test
  fun emptyBoard_opensAtCenter() {
    val ai = CaroAi(Random(42))
    val move = ai.findBestMove(emptyBoard(), CellState.X.code, Difficulty.HARD)
    assertEquals(Position(7, 7), move)
  }

  @Test
  fun allDifficulties_blockOpponentOpenFourImmediately() {
    val ai = CaroAi(Random(7))
    for (difficulty in Difficulty.entries) {
      val b = emptyBoard()
      // Người chơi X có 4 quân ngang liên tiếp hở một đầu tại (7, 9), đầu trái đã bị O chặn ở (7, 4).
      b.place(7, 4, CellState.O)
      for (c in 5..8) b.place(7, c, CellState.X)
      // Thêm một vài quân O rải rác để sát thực tế
      b.place(5, 5, CellState.O)
      b.place(9, 7, CellState.O)

      val move = ai.findBestMove(b, CellState.O.code, difficulty)
      assertEquals(
        "Mức ${difficulty.displayName} phải chặn nước bốn tại (7,9)",
        Position(7, 9),
        move,
      )
    }
  }

  @Test
  fun allDifficulties_blockSplitFourGap() {
    val ai = CaroAi(Random(11))
    for (difficulty in Difficulty.entries) {
      val b = emptyBoard()
      // X có mẫu XX_XX theo hàng dọc tại cột 7: (5,7), (6,7), _, (8,7), (9,7)
      b.place(5, 7, CellState.X)
      b.place(6, 7, CellState.X)
      b.place(8, 7, CellState.X)
      b.place(9, 7, CellState.X)

      val move = ai.findBestMove(b, CellState.O.code, difficulty)
      assertEquals(
        "Mức ${difficulty.displayName} phải chặn ô giữa của mẫu XX_XX",
        Position(7, 7),
        move,
      )
    }
  }

  @Test
  fun allDifficulties_takeImmediateWinOverBlocking() {
    val ai = CaroAi(Random(99))
    for (difficulty in Difficulty.entries) {
      val b = emptyBoard()
      // Máy O có thể thắng ngay tại (6, 9)
      for (c in 5..8) b.place(6, c, CellState.O)
      // Đồng thời người chơi X cũng có 4 quân ở hàng khác
      for (c in 5..8) b.place(9, c, CellState.X)

      val move = ai.findBestMove(b, CellState.O.code, difficulty)
      assertTrue(
        "Mức ${difficulty.displayName} phải ưu tiên nước thắng ngay",
        move == Position(6, 4) || move == Position(6, 9),
      )
    }
  }

  @Test
  fun hardAi_doesNotPlayMoveThatOnlyMakesExactFiveBlockedBothEnds() {
    val ai = CaroAi(Random(15))
    val b = emptyBoard()
    // Nếu O đánh vào (7, 9) sẽ tạo đúng 5 quân bị X chặn 2 đầu ở (7, 4) và (7, 10) -> chưa thắng!
    b.place(7, 4, CellState.X)
    for (c in 5..8) b.place(7, c, CellState.O)
    b.place(7, 10, CellState.X)

    // Trong khi đó X đang có 4 quân hở tại (10, 8)
    for (c in 4..7) b.place(10, c, CellState.X)

    val move = ai.findBestMove(b, CellState.O.code, Difficulty.HARD)
    assertTrue(
      "AI không được tưởng nhầm nước bị chặn 2 đầu là nước thắng",
      move == Position(10, 3) || move == Position(10, 8),
    )
  }

  @Test
  fun hardAi_respectsTwoSecondBudgetAndReturnsEmptyCell() {
    val ai = CaroAi(Random(21))
    val b = emptyBoard()
    b.place(7, 7, CellState.X)
    b.place(7, 8, CellState.O)
    b.place(8, 7, CellState.X)
    b.place(6, 6, CellState.O)
    b.place(8, 8, CellState.X)
    b.place(6, 8, CellState.O)
    b.place(9, 6, CellState.X)

    val startNs = System.nanoTime()
    val move = ai.findBestMove(b, CellState.O.code, Difficulty.HARD, timeLimitMs = 2000L)
    val elapsedMs = (System.nanoTime() - startNs) / 1_000_000L

    assertEquals(CaroRules.EMPTY_CODE, b[CaroRules.indexOf(move.row, move.col)])
    assertTrue("AI mức Khó phải xong trong giới hạn 2 giây (+ sai số nhỏ), thực tế: ${elapsedMs}ms", elapsedMs < 2400L)
  }
}
