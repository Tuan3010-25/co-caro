package com.example.model

enum class CellState(val code: Int, val symbol: String) {
  EMPTY(0, ""),
  X(1, "X"),
  O(2, "O");

  fun opponent(): CellState =
    when (this) {
      X -> O
      O -> X
      EMPTY -> EMPTY
    }

  companion object {
    fun fromCode(code: Int): CellState =
      when (code) {
        1 -> X
        2 -> O
        else -> EMPTY
      }
  }
}

enum class Difficulty(
  val storageKey: String,
  val displayName: String,
  val shortDescription: String,
) {
  EASY(
    storageKey = "easy",
    displayName = "Dễ",
    shortDescription = "Chặn nước thắng ngay, còn lại đánh tự nhiên gần quân cũ.",
  ),
  MEDIUM(
    storageKey = "medium",
    displayName = "Vừa",
    shortDescription = "Chấm điểm mẫu hai, ba, bốn; cân bằng tấn công và phòng thủ.",
  ),
  HARD(
    storageKey = "hard",
    displayName = "Khó",
    shortDescription = "Minimax alpha-beta sâu 3–4 nước, tối đa 2 giây mỗi lượt.",
  ),
}

data class Position(val row: Int, val col: Int) {
  fun toCoordinateLabel(): String {
    val colChar = ('A' + col)
    val rowNum = row + 1
    return "$colChar$rowNum"
  }
}

data class Move(val position: Position, val player: CellState)

sealed interface GameResult {
  data object InProgress : GameResult

  data class Win(val winner: CellState, val winningLine: List<Position>) : GameResult

  data object Draw : GameResult
}

data class GameStats(val wins: Int = 0, val losses: Int = 0, val draws: Int = 0) {
  val total: Int
    get() = wins + losses + draws

  val winRatePercent: Int
    get() = if (total == 0) 0 else ((wins * 100f) / total).toInt()
}
