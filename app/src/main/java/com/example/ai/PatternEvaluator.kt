package com.example.ai

import com.example.game.CaroRules
import kotlin.math.abs

/**
 * Bộ chấm điểm mẫu (pattern evaluator) cho Cờ Caro Việt Nam:
 * - Phân tích 4 hướng quanh một ô trống (ngang, dọc, chéo chính, chéo phụ).
 * - Xét cả trường hợp chuỗi liền mạch và chuỗi cách 1 ô trống (vd: XX_X, XXX_X).
 * - Tính đến luật "đúng 5 quân bị đối phương chặn cả hai đầu không thắng".
 */
object PatternEvaluator {
  const val SCORE_WIN = 100_000_000
  const val SCORE_OPEN_FOUR = 1_500_000
  const val SCORE_BLOCKED_FOUR_DOUBLE = 900_000
  const val SCORE_FOUR_AND_THREE = 800_000
  const val SCORE_DOUBLE_OPEN_THREE = 150_000
  const val SCORE_BLOCKED_FOUR = 18_000
  const val SCORE_OPEN_THREE = 12_000
  const val SCORE_BLOCKED_THREE = 1_200
  const val SCORE_OPEN_TWO = 450
  const val SCORE_BLOCKED_TWO = 60

  private data class LineStats(val length: Int, val openEnds: Int)

  /** Đánh giá giá trị của việc đặt quân [playerCode] vào ô trống ([row], [col]). */
  fun scoreMoveForPlayer(cells: IntArray, row: Int, col: Int, playerCode: Int): Int {
    val idx = CaroRules.indexOf(row, col)
    if (cells[idx] != CaroRules.EMPTY_CODE) return 0

    cells[idx] = playerCode
    var total = 0
    var openFours = 0
    var blockedFours = 0
    var openThrees = 0
    var immediateWin = false

    val opponent = CaroRules.opponentCode(playerCode)

    for (dir in CaroRules.DIRECTIONS) {
      val dr = dir[0]
      val dc = dir[1]
      val stats = analyzeLineAt(cells, row, col, dr, dc, playerCode, opponent)

      if (stats.length > 5 || (stats.length == 5 && stats.openEnds > 0)) {
        immediateWin = true
        break
      }

      val gapBonus = detectSplitThreat(cells, row, col, dr, dc, playerCode, opponent)

      when {
        stats.length == 4 && stats.openEnds == 2 -> {
          openFours++
          total += SCORE_OPEN_FOUR
        }
        stats.length == 4 && stats.openEnds == 1 -> {
          blockedFours++
          total += SCORE_BLOCKED_FOUR
        }
        stats.length == 3 && stats.openEnds == 2 -> {
          // Kiểm tra có đủ không gian tạo thành hàng 5 không.
          if (hasEnoughSpaceForFive(cells, row, col, dr, dc, opponent)) {
            openThrees++
            total += SCORE_OPEN_THREE
          } else {
            total += SCORE_BLOCKED_THREE
          }
        }
        stats.length == 3 && stats.openEnds == 1 -> {
          if (hasEnoughSpaceForFive(cells, row, col, dr, dc, opponent)) {
            total += SCORE_BLOCKED_THREE
          }
        }
        stats.length == 2 && stats.openEnds == 2 -> {
          if (hasEnoughSpaceForFive(cells, row, col, dr, dc, opponent)) {
            total += SCORE_OPEN_TWO
          }
        }
        stats.length == 2 && stats.openEnds == 1 -> {
          if (hasEnoughSpaceForFive(cells, row, col, dr, dc, opponent)) {
            total += SCORE_BLOCKED_TWO
          }
        }
      }

      if (gapBonus == GAP_FOUR) {
        blockedFours++
        total += SCORE_BLOCKED_FOUR
      } else if (gapBonus == GAP_OPEN_THREE) {
        openThrees++
        total += SCORE_OPEN_THREE - 2_000
      } else if (gapBonus == GAP_BLOCKED_THREE) {
        total += SCORE_BLOCKED_THREE / 2
      }
    }

    cells[idx] = CaroRules.EMPTY_CODE

    if (immediateWin) return SCORE_WIN
    if (openFours >= 1) return total
    if (blockedFours >= 2) total += SCORE_BLOCKED_FOUR_DOUBLE
    if (blockedFours >= 1 && openThrees >= 1) total += SCORE_FOUR_AND_THREE
    if (openThrees >= 2) total += SCORE_DOUBLE_OPEN_THREE

    return total
  }

  /** Điểm tổng hợp tấn công + phòng thủ dùng để sắp xếp nước đi và cho AI mức Vừa. */
  fun scoreCandidateMove(
    cells: IntArray,
    row: Int,
    col: Int,
    playerCode: Int,
    attackWeight: Double = 1.12,
    defenseWeight: Double = 1.0,
  ): Int {
    val opponent = CaroRules.opponentCode(playerCode)
    val attack = scoreMoveForPlayer(cells, row, col, playerCode)
    if (attack >= SCORE_WIN) return SCORE_WIN + 1_000
    val defense = scoreMoveForPlayer(cells, row, col, opponent)
    if (defense >= SCORE_WIN) return SCORE_WIN

    val centerDist = abs(row - CaroRules.BOARD_SIZE / 2) + abs(col - CaroRules.BOARD_SIZE / 2)
    val centerBonus = (CaroRules.BOARD_SIZE - centerDist) * 4
    return (attack * attackWeight + defense * defenseWeight + centerBonus).toInt()
  }

  /** Đánh giá toàn bộ bàn cờ hiện tại theo góc nhìn của [maximizingPlayer]. */
  fun evaluateBoard(cells: IntArray, maximizingPlayer: Int): Int {
    val opponent = CaroRules.opponentCode(maximizingPlayer)
    val myScore = evaluateSide(cells, maximizingPlayer, opponent)
    val oppScore = evaluateSide(cells, opponent, maximizingPlayer)
    // Hơi ưu tiên phòng thủ nhẹ ở nút lá để tránh bỏ sót nước nguy hiểm của người chơi.
    return myScore - (oppScore * 1.18).toInt()
  }

  private fun evaluateSide(cells: IntArray, player: Int, opponent: Int): Int {
    var score = 0
    val n = CaroRules.BOARD_SIZE

    for (dir in CaroRules.DIRECTIONS) {
      val dr = dir[0]
      val dc = dir[1]

      for (r in 0 until n) {
        for (c in 0 until n) {
          if (cells[CaroRules.indexOf(r, c)] != player) continue
          val prevR = r - dr
          val prevC = c - dc
          // Chỉ tính từ ô đầu tiên của một đoạn liên tiếp để tránh đếm trùng.
          if (CaroRules.inBounds(prevR, prevC) && cells[CaroRules.indexOf(prevR, prevC)] == player) {
            continue
          }

          var len = 0
          var curR = r
          var curC = c
          while (CaroRules.inBounds(curR, curC) && cells[CaroRules.indexOf(curR, curC)] == player) {
            len++
            curR += dr
            curC += dc
          }

          val openStart =
            CaroRules.inBounds(prevR, prevC) && cells[CaroRules.indexOf(prevR, prevC)] == CaroRules.EMPTY_CODE
          val openEnd =
            CaroRules.inBounds(curR, curC) && cells[CaroRules.indexOf(curR, curC)] == CaroRules.EMPTY_CODE
          val openEnds = (if (openStart) 1 else 0) + (if (openEnd) 1 else 0)

          score +=
            when {
              len > 5 || (len == 5 && openEnds > 0) -> SCORE_WIN / 4
              len == 4 && openEnds == 2 -> SCORE_OPEN_FOUR / 3
              len == 4 && openEnds == 1 -> SCORE_BLOCKED_FOUR
              len == 3 && openEnds == 2 -> SCORE_OPEN_THREE
              len == 3 && openEnds == 1 -> SCORE_BLOCKED_THREE
              len == 2 && openEnds == 2 -> SCORE_OPEN_TWO
              len == 2 && openEnds == 1 -> SCORE_BLOCKED_TWO
              else -> 5
            }
        }
      }
    }
    return score
  }

  private fun analyzeLineAt(
    cells: IntArray,
    row: Int,
    col: Int,
    dr: Int,
    dc: Int,
    player: Int,
    opponent: Int,
  ): LineStats {
    var startR = row
    var startC = col
    while (
      CaroRules.inBounds(startR - dr, startC - dc) &&
        cells[CaroRules.indexOf(startR - dr, startC - dc)] == player
    ) {
      startR -= dr
      startC -= dc
    }

    var endR = row
    var endC = col
    while (
      CaroRules.inBounds(endR + dr, endC + dc) &&
        cells[CaroRules.indexOf(endR + dr, endC + dc)] == player
    ) {
      endR += dr
      endC += dc
    }

    val length = maxOf(abs(endR - startR), abs(endC - startC)) + 1

    // Xác định đầu còn mở theo luật Caro Việt Nam:
    // Bị quân đối phương chặn => không mở. Biên bàn cờ không phải quân đối phương nên chỉ tính
    // là "open" cho việc tạo nước 5 khi ô đó còn trống trong bàn cờ; riêng trường hợp đúng 5 quân,
    // nếu không bị đối phương chặn cả hai đầu thì vẫn thắng.
    val beforeR = startR - dr
    val beforeC = startC - dc
    val afterR = endR + dr
    val afterC = endC + dc

    val openEnds =
      if (length == 5) {
        val blockedBefore =
          CaroRules.inBounds(beforeR, beforeC) && cells[CaroRules.indexOf(beforeR, beforeC)] == opponent
        val blockedAfter =
          CaroRules.inBounds(afterR, afterC) && cells[CaroRules.indexOf(afterR, afterC)] == opponent
        (if (!blockedBefore) 1 else 0) + (if (!blockedAfter) 1 else 0)
      } else {
        val freeBefore =
          CaroRules.inBounds(beforeR, beforeC) &&
            cells[CaroRules.indexOf(beforeR, beforeC)] == CaroRules.EMPTY_CODE
        val freeAfter =
          CaroRules.inBounds(afterR, afterC) &&
            cells[CaroRules.indexOf(afterR, afterC)] == CaroRules.EMPTY_CODE
        (if (freeBefore) 1 else 0) + (if (freeAfter) 1 else 0)
      }

    return LineStats(length, openEnds)
  }

  private fun hasEnoughSpaceForFive(
    cells: IntArray,
    row: Int,
    col: Int,
    dr: Int,
    dc: Int,
    opponent: Int,
  ): Boolean {
    var span = 1
    var r = row - dr
    var c = col - dc
    while (CaroRules.inBounds(r, c) && cells[CaroRules.indexOf(r, c)] != opponent && span < 6) {
      span++
      r -= dr
      c -= dc
    }
    r = row + dr
    c = col + dc
    while (CaroRules.inBounds(r, c) && cells[CaroRules.indexOf(r, c)] != opponent && span < 6) {
      span++
      r += dr
      c += dc
    }
    return span >= 5
  }

  private const val GAP_NONE = 0
  private const val GAP_BLOCKED_THREE = 1
  private const val GAP_OPEN_THREE = 2
  private const val GAP_FOUR = 3

  /** Phát hiện mẫu cách 1 ô trống như XXX_X, XX_XX, XX_X để không bỏ sót nước công/thủ tinh tế. */
  private fun detectSplitThreat(
    cells: IntArray,
    row: Int,
    col: Int,
    dr: Int,
    dc: Int,
    player: Int,
    opponent: Int,
  ): Int {
    var best = GAP_NONE
    // Quét cửa sổ 5 ô trượt qua (row, col)
    for (offset in -4..0) {
      val sR = row + offset * dr
      val sC = col + offset * dc
      val eR = sR + 4 * dr
      val eC = sC + 4 * dc
      if (!CaroRules.inBounds(sR, sC) || !CaroRules.inBounds(eR, eC)) continue

      var playerCount = 0
      var emptyCount = 0
      var blocked = false
      for (k in 0..4) {
        val code = cells[CaroRules.indexOf(sR + k * dr, sC + k * dc)]
        when (code) {
          player -> playerCount++
          CaroRules.EMPTY_CODE -> emptyCount++
          else -> {
            blocked = true
            break
          }
        }
      }
      if (blocked) continue

      if (playerCount == 4 && emptyCount == 1) {
        // Kiểm tra thêm hai đầu ngoài cửa sổ 5 ô: nếu quân đối phương chặn cả hai đầu thì
        // ngay cả khi lấp ô trống tạo đúng 5 cũng không thắng!
        val beforeR = sR - dr
        val beforeC = sC - dc
        val afterR = eR + dr
        val afterC = eC + dc
        val blockedBefore =
          CaroRules.inBounds(beforeR, beforeC) && cells[CaroRules.indexOf(beforeR, beforeC)] == opponent
        val blockedAfter =
          CaroRules.inBounds(afterR, afterC) && cells[CaroRules.indexOf(afterR, afterC)] == opponent
        if (!(blockedBefore && blockedAfter)) {
          return GAP_FOUR
        }
      } else if (playerCount == 3 && emptyCount == 2) {
        val beforeR = sR - dr
        val beforeC = sC - dc
        val afterR = eR + dr
        val afterC = eC + dc
        val openBefore =
          CaroRules.inBounds(beforeR, beforeC) &&
            cells[CaroRules.indexOf(beforeR, beforeC)] == CaroRules.EMPTY_CODE
        val openAfter =
          CaroRules.inBounds(afterR, afterC) &&
            cells[CaroRules.indexOf(afterR, afterC)] == CaroRules.EMPTY_CODE
        best = maxOf(best, if (openBefore && openAfter) GAP_OPEN_THREE else GAP_BLOCKED_THREE)
      }
    }
    return best
  }
}
