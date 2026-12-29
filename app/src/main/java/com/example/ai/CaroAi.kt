package com.example.ai

import com.example.game.CaroBoard
import com.example.game.CaroRules
import com.example.model.CellState
import com.example.model.Difficulty
import com.example.model.Position
import kotlin.math.max
import kotlin.math.min
import kotlin.random.Random
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Trí tuệ nhân tạo cho Cờ Caro AI (hoàn toàn offline):
 * - Mọi mức độ: thắng được là thắng ngay; bàn trống đánh trung tâm.
 * - Dễ: chặn nước thắng ngay của đối thủ, còn lại chọn ngẫu nhiên gần các quân đã có.
 * - Vừa: chấm điểm từng ô ứng viên theo mẫu (2, 3, 4; mở/bị chặn), cân bằng công - thủ.
 * - Khó: Minimax với cắt tỉa Alpha-Beta, lặp sâu dần độ sâu 3–4, chỉ xét ô gần quân đã có,
 *   sắp xếp nước đi trước khi duyệt, giới hạn thời gian nghiêm ngặt 2 giây mỗi nước.
 */
class CaroAi(private val random: Random = Random.Default) {

  suspend fun chooseMove(
    board: CaroBoard,
    aiPlayer: CellState,
    difficulty: Difficulty,
    timeLimitMs: Long = HARD_TIME_LIMIT_MS,
  ): Position =
    withContext(Dispatchers.Default) {
      findBestMove(board.toIntArray(), aiPlayer.code, difficulty, timeLimitMs)
    }

  suspend fun suggestMove(board: CaroBoard, player: CellState): Position =
    withContext(Dispatchers.Default) {
      findBestMove(board.toIntArray(), player.code, Difficulty.HARD, HINT_TIME_LIMIT_MS)
    }

  /** Hàm đồng bộ thuần túy giúp viết unit test nhanh và chính xác. */
  fun findBestMove(
    cellsInput: IntArray,
    aiCode: Int,
    difficulty: Difficulty,
    timeLimitMs: Long = HARD_TIME_LIMIT_MS,
  ): Position {
    val cells = cellsInput.copyOf()
    val candidates = getCandidatePositions(cells, radius = 2)
    if (candidates.isEmpty()) {
      return Position(CaroRules.BOARD_SIZE / 2, CaroRules.BOARD_SIZE / 2)
    }

    // Mọi mức: thắng được là đánh thắng ngay.
    findImmediateWin(cells, candidates, aiCode)?.let {
      return it
    }

    return when (difficulty) {
      Difficulty.EASY -> findEasyMove(cells, candidates, aiCode)
      Difficulty.MEDIUM -> findMediumMove(cells, candidates, aiCode)
      Difficulty.HARD -> findHardMove(cells, candidates, aiCode, timeLimitMs)
    }
  }

  private fun findEasyMove(cells: IntArray, candidates: List<Position>, aiCode: Int): Position {
    val opponent = CaroRules.opponentCode(aiCode)
    // Chặn nước thắng ngay (ví dụ đối thủ đã có hàng 4 hở).
    findImmediateWin(cells, candidates, opponent)?.let {
      return it
    }

    val nearCandidates = getCandidatePositions(cells, radius = 1).ifEmpty { candidates }
    return nearCandidates[random.nextInt(nearCandidates.size)]
  }

  private fun findMediumMove(cells: IntArray, candidates: List<Position>, aiCode: Int): Position {
    val opponent = CaroRules.opponentCode(aiCode)
    // Chặn nước thắng ngay của đối thủ.
    findImmediateWin(cells, candidates, opponent)?.let {
      return it
    }

    var bestPos = candidates.first()
    var bestScore = Int.MIN_VALUE
    for (pos in candidates) {
      val score =
        PatternEvaluator.scoreCandidateMove(
          cells = cells,
          row = pos.row,
          col = pos.col,
          playerCode = aiCode,
          attackWeight = 1.10,
          defenseWeight = 1.02,
        )
      if (score > bestScore) {
        bestScore = score
        bestPos = pos
      }
    }
    return bestPos
  }

  private fun findHardMove(
    cells: IntArray,
    candidates: List<Position>,
    aiCode: Int,
    timeLimitMs: Long,
  ): Position {
    val opponent = CaroRules.opponentCode(aiCode)
    val deadlineNanos = System.nanoTime() + timeLimitMs.coerceAtLeast(100L) * 1_000_000L

    // Nếu đối thủ có nước thắng ngay, bắt buộc phải chặn (chọn ô chặn có giá trị phản công cao nhất).
    val opponentWinningMoves = findAllImmediateWins(cells, candidates, opponent)
    if (opponentWinningMoves.isNotEmpty()) {
      return opponentWinningMoves.maxByOrNull { pos ->
        PatternEvaluator.scoreCandidateMove(cells, pos.row, pos.col, aiCode)
      } ?: opponentWinningMoves.first()
    }

    val orderedRoot =
      orderMoves(cells, candidates, aiCode, limit = ROOT_MAX_CANDIDATES)
    var bestMove = orderedRoot.first()

    // Nếu AI tạo được hàng 4 mở cả hai đầu (gần như chắc thắng) thì đi luôn.
    val immediateOpenFour =
      orderedRoot.firstOrNull { pos ->
        PatternEvaluator.scoreMoveForPlayer(cells, pos.row, pos.col, aiCode) >=
          PatternEvaluator.SCORE_OPEN_FOUR
      }
    if (immediateOpenFour != null) {
      return immediateOpenFour
    }

    val state = SearchState(aiCode = aiCode, deadlineNanos = deadlineNanos)

    // Lặp sâu dần từ độ sâu 2 -> 3 -> 4 (dừng ngay khi vượt 2 giây).
    val depths = intArrayOf(2, 3, 4)
    for (depth in depths) {
      if (state.isTimedOut()) break

      var depthBestMove = bestMove
      var depthBestScore = Int.MIN_VALUE
      var alpha = -INFINITY
      val beta = INFINITY
      var completedDepth = true

      val movesToSearch = if (depth == 2) orderedRoot else reorderWithFirst(orderedRoot, bestMove)

      for (move in movesToSearch) {
        if (state.isTimedOut()) {
          completedDepth = false
          break
        }
        val idx = CaroRules.indexOf(move.row, move.col)
        cells[idx] = aiCode

        val score =
          if (CaroRules.isWinAtFast(cells, move.row, move.col, aiCode)) {
            WIN_SCORE - 1
          } else {
            minimax(
              cells = cells,
              depth = depth - 1,
              alpha = alpha,
              beta = beta,
              isMaximizing = false,
              lastRow = move.row,
              lastCol = move.col,
              lastPlayer = aiCode,
              state = state,
              ply = 1,
            )
          }

        cells[idx] = CaroRules.EMPTY_CODE

        if (state.aborted) {
          completedDepth = false
          break
        }

        if (score > depthBestScore) {
          depthBestScore = score
          depthBestMove = move
        }
        alpha = max(alpha, depthBestScore)
        if (depthBestScore >= WIN_SCORE - 20) break
      }

      if (completedDepth) {
        bestMove = depthBestMove
        if (depthBestScore >= WIN_SCORE - 20) break
      }
    }

    return bestMove
  }

  private fun minimax(
    cells: IntArray,
    depth: Int,
    alpha: Int,
    beta: Int,
    isMaximizing: Boolean,
    lastRow: Int,
    lastCol: Int,
    lastPlayer: Int,
    state: SearchState,
    ply: Int,
  ): Int {
    if (state.checkTimeout()) return 0

    // Nút lá: đánh giá thế trận.
    if (depth == 0) {
      return PatternEvaluator.evaluateBoard(cells, state.aiCode)
    }

    val currentPlayer = if (isMaximizing) state.aiCode else CaroRules.opponentCode(state.aiCode)
    val candidates = getCandidatePositions(cells, radius = 2)
    if (candidates.isEmpty()) return 0

    // Cắt nhanh nếu người chơi hiện tại có nước thắng ngay.
    val quickWin = findImmediateWin(cells, candidates, currentPlayer)
    if (quickWin != null) {
      return if (isMaximizing) WIN_SCORE - ply else -(WIN_SCORE - ply)
    }

    val width = if (ply <= 1) PLY1_MAX_CANDIDATES else DEEP_MAX_CANDIDATES
    val orderedMoves = orderMoves(cells, candidates, currentPlayer, limit = width)

    var alphaVar = alpha
    var betaVar = beta

    if (isMaximizing) {
      var best = Int.MIN_VALUE
      for (move in orderedMoves) {
        val idx = CaroRules.indexOf(move.row, move.col)
        cells[idx] = currentPlayer
        val score =
          minimax(
            cells = cells,
            depth = depth - 1,
            alpha = alphaVar,
            beta = betaVar,
            isMaximizing = false,
            lastRow = move.row,
            lastCol = move.col,
            lastPlayer = currentPlayer,
            state = state,
            ply = ply + 1,
          )
        cells[idx] = CaroRules.EMPTY_CODE
        if (state.aborted) return 0
        best = max(best, score)
        alphaVar = max(alphaVar, best)
        if (betaVar <= alphaVar) break
      }
      return best
    } else {
      var best = Int.MAX_VALUE
      for (move in orderedMoves) {
        val idx = CaroRules.indexOf(move.row, move.col)
        cells[idx] = currentPlayer
        val score =
          minimax(
            cells = cells,
            depth = depth - 1,
            alpha = alphaVar,
            beta = betaVar,
            isMaximizing = true,
            lastRow = move.row,
            lastCol = move.col,
            lastPlayer = currentPlayer,
            state = state,
            ply = ply + 1,
          )
        cells[idx] = CaroRules.EMPTY_CODE
        if (state.aborted) return 0
        best = min(best, score)
        betaVar = min(betaVar, best)
        if (betaVar <= alphaVar) break
      }
      return best
    }
  }

  private fun findImmediateWin(
    cells: IntArray,
    candidates: List<Position>,
    playerCode: Int,
  ): Position? {
    for (pos in candidates) {
      if (CaroRules.isWinningMove(cells, pos.row, pos.col, playerCode)) {
        return pos
      }
    }
    return null
  }

  private fun findAllImmediateWins(
    cells: IntArray,
    candidates: List<Position>,
    playerCode: Int,
  ): List<Position> =
    candidates.filter { pos -> CaroRules.isWinningMove(cells, pos.row, pos.col, playerCode) }

  private fun orderMoves(
    cells: IntArray,
    candidates: List<Position>,
    playerCode: Int,
    limit: Int,
  ): List<Position> =
    candidates
      .map { pos ->
        pos to
          PatternEvaluator.scoreCandidateMove(
            cells = cells,
            row = pos.row,
            col = pos.col,
            playerCode = playerCode,
          )
      }
      .sortedByDescending { it.second }
      .take(limit)
      .map { it.first }

  private fun reorderWithFirst(moves: List<Position>, first: Position): List<Position> {
    if (moves.isEmpty() || moves.first() == first) return moves
    val list = ArrayList<Position>(moves.size)
    list.add(first)
    for (m in moves) {
      if (m != first) list.add(m)
    }
    return list
  }

  /** Chỉ trả về các ô trống nằm gần ít nhất 1 quân đã đánh (bán kính Chebyshev = [radius]). */
  fun getCandidatePositions(cells: IntArray, radius: Int = 2): List<Position> {
    val n = CaroRules.BOARD_SIZE
    val visited = BooleanArray(CaroRules.CELL_COUNT)
    var hasAnyStone = false
    val result = ArrayList<Position>(48)

    for (r in 0 until n) {
      for (c in 0 until n) {
        if (cells[CaroRules.indexOf(r, c)] != CaroRules.EMPTY_CODE) {
          hasAnyStone = true
          val rMin = max(0, r - radius)
          val rMax = min(n - 1, r + radius)
          val cMin = max(0, c - radius)
          val cMax = min(n - 1, c + radius)
          for (nr in rMin..rMax) {
            for (nc in cMin..cMax) {
              val nIdx = CaroRules.indexOf(nr, nc)
              if (!visited[nIdx] && cells[nIdx] == CaroRules.EMPTY_CODE) {
                visited[nIdx] = true
                result.add(Position(nr, nc))
              }
            }
          }
        }
      }
    }

    if (!hasAnyStone) return emptyList()
    return result
  }

  private class SearchState(val aiCode: Int, private val deadlineNanos: Long) {
    var aborted: Boolean = false
      private set

    private var nodes: Int = 0

    fun isTimedOut(): Boolean {
      if (aborted) return true
      if (Thread.currentThread().isInterrupted || System.nanoTime() >= deadlineNanos) {
        aborted = true
        return true
      }
      return false
    }

    fun checkTimeout(): Boolean {
      nodes++
      if (aborted) return true
      if ((nodes and 63) == 0 && (Thread.currentThread().isInterrupted || System.nanoTime() >= deadlineNanos)) {
        aborted = true
        return true
      }
      return false
    }
  }

  companion object {
    const val HARD_TIME_LIMIT_MS = 2_000L
    const val HINT_TIME_LIMIT_MS = 650L
    private const val INFINITY = 2_000_000_000
    private const val WIN_SCORE = 500_000_000
    private const val ROOT_MAX_CANDIDATES = 14
    private const val PLY1_MAX_CANDIDATES = 10
    private const val DEEP_MAX_CANDIDATES = 8
  }
}
