package com.example.ui.components

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.game.CaroBoard
import com.example.game.CaroRules
import com.example.model.CellState
import com.example.model.Position
import com.example.ui.theme.LocalCaroColors
import kotlin.math.min

@Stable
class BoardZoomState(
  val minScale: Float = 1f,
  val maxScale: Float = 2.6f,
) {
  var scale by mutableFloatStateOf(1f)
  var offset by mutableStateOf(Offset.Zero)

  fun zoomIn(boardSizePx: Float) {
    val next = (scale + 0.35f).coerceIn(minScale, maxScale)
    scale = next
    offset = clampOffset(offset, next, boardSizePx)
  }

  fun zoomOut(boardSizePx: Float) {
    val next = (scale - 0.35f).coerceIn(minScale, maxScale)
    scale = next
    offset = clampOffset(offset, next, boardSizePx)
  }

  fun reset() {
    scale = 1f
    offset = Offset.Zero
  }

  fun applyGesture(pan: Offset, zoom: Float, boardSizePx: Float) {
    val nextScale = (scale * zoom).coerceIn(minScale, maxScale)
    val nextOffset =
      if (nextScale <= 1.01f) {
        Offset.Zero
      } else {
        clampOffset(offset + pan, nextScale, boardSizePx)
      }
    scale = nextScale
    offset = nextOffset
  }

  fun toggleDoubleTapZoom(tap: Offset, boardSizePx: Float) {
    if (scale > 1.25f) {
      reset()
    } else {
      val targetScale = 1.9f
      val center = boardSizePx / 2f
      val desiredOffset = Offset((center - tap.x) * (targetScale - 1f), (center - tap.y) * (targetScale - 1f))
      scale = targetScale
      offset = clampOffset(desiredOffset, targetScale, boardSizePx)
    }
  }

  private fun clampOffset(raw: Offset, currentScale: Float, boardSizePx: Float): Offset {
    if (currentScale <= 1.01f || boardSizePx <= 0f) return Offset.Zero
    val maxPan = (boardSizePx * (currentScale - 1f)) / 2f + 24f
    return Offset(
      x = raw.x.coerceIn(-maxPan, maxPan),
      y = raw.y.coerceIn(-maxPan, maxPan),
    )
  }
}

@Composable
fun rememberBoardZoomState(): BoardZoomState = remember { BoardZoomState() }

private val STAR_POINTS =
  listOf(
    Position(3, 3),
    Position(3, 11),
    Position(7, 7),
    Position(11, 3),
    Position(11, 11),
  )

@Composable
fun CaroBoardCanvas(
  board: CaroBoard,
  winningLine: List<Position>,
  hintPosition: Position?,
  isInputEnabled: Boolean,
  zoomState: BoardZoomState,
  onCellTapped: (Position) -> Unit,
  modifier: Modifier = Modifier,
) {
  val colors = LocalCaroColors.current
  val density = LocalDensity.current
  val winningSet = remember(winningLine) { winningLine.toSet() }
  val lastMovePos = board.lastMove?.position

  val pulseTransition = rememberInfiniteTransition(label = "hintPulse")
  val hintPulse by
    pulseTransition.animateFloat(
      initialValue = 0.45f,
      targetValue = 1.0f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(durationMillis = 850, easing = FastOutSlowInEasing),
          repeatMode = RepeatMode.Reverse,
        ),
      label = "hintAlpha",
    )

  val boardCorner = RoundedCornerShape(18.dp)

  BoxWithConstraints(
    modifier = modifier,
    contentAlignment = Alignment.Center,
  ) {
    val sizeDp = min(maxWidth.value, maxHeight.value).dp
    val boardSizePx = with(density) { sizeDp.toPx() }
    val labelPaddingPx = boardSizePx * 0.058f
    val gridSidePx = boardSizePx - labelPaddingPx * 1.45f
    val cellSizePx = gridSidePx / CaroRules.BOARD_SIZE
    val gridLeftPx = labelPaddingPx
    val gridTopPx = labelPaddingPx

    Box(
      modifier =
        Modifier.size(sizeDp)
          .shadow(elevation = 8.dp, shape = boardCorner, clip = false)
          .clip(boardCorner)
          .background(
            brush =
              Brush.linearGradient(
                colors = listOf(colors.boardSurface, colors.boardSurfaceEnd),
              ),
          )
          .border(width = 1.5.dp, color = colors.boardBorder.copy(alpha = 0.55f), shape = boardCorner)
          .testTag("caro_board")
          .semantics {
            contentDescription =
              "Bàn cờ Caro 15 nhân 15, đã đánh ${board.moveCount} nước. Chạm để đặt quân, kéo và chụm hai ngón để phóng to thu nhỏ."
          }
          .pointerInput(boardSizePx) {
            detectTransformGestures { _, pan, zoom, _ ->
              zoomState.applyGesture(pan = pan, zoom = zoom, boardSizePx = boardSizePx)
            }
          }
          .pointerInput(boardSizePx, isInputEnabled, zoomState.scale, zoomState.offset) {
            detectTapGestures(
              onDoubleTap = { tap ->
                zoomState.toggleDoubleTapZoom(tap = tap, boardSizePx = boardSizePx)
              },
              onTap = { tap ->
                if (!isInputEnabled) return@detectTapGestures
                val centerX = boardSizePx / 2f
                val centerY = boardSizePx / 2f
                val s = zoomState.scale
                val ox = zoomState.offset.x
                val oy = zoomState.offset.y

                val boardX = (tap.x - centerX - ox) / s + centerX
                val boardY = (tap.y - centerY - oy) / s + centerY

                val col = ((boardX - gridLeftPx) / cellSizePx).toInt()
                val row = ((boardY - gridTopPx) / cellSizePx).toInt()
                if (CaroRules.inBounds(row, col)) {
                  onCellTapped(Position(row, col))
                }
              },
            )
          },
    ) {
      Canvas(
        modifier =
          Modifier.fillMaxSize()
            .graphicsLayer {
              scaleX = zoomState.scale
              scaleY = zoomState.scale
              translationX = zoomState.offset.x
              translationY = zoomState.offset.y
            },
      ) {
        val labelPaint =
          Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = colors.boardCoordinate.toArgb()
            textAlign = Paint.Align.CENTER
            textSize = (cellSizePx * 0.42f).coerceIn(10f, 34f)
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
          }

        // Vẽ tọa độ A..O (ngang) và 1..15 (dọc)
        for (i in 0 until CaroRules.BOARD_SIZE) {
          val colLabel = ('A' + i).toString()
          val xCenter = gridLeftPx + i * cellSizePx + cellSizePx / 2f
          drawContext.canvas.nativeCanvas.drawText(
            colLabel,
            xCenter,
            gridTopPx - cellSizePx * 0.28f,
            labelPaint,
          )

          val rowLabel = (i + 1).toString()
          val yCenter = gridTopPx + i * cellSizePx + cellSizePx / 2f + labelPaint.textSize * 0.34f
          drawContext.canvas.nativeCanvas.drawText(
            rowLabel,
            gridLeftPx - cellSizePx * 0.56f,
            yCenter,
            labelPaint,
          )
        }

        // Tô nền ô nước vừa đánh & ô thuộc đường thắng
        if (lastMovePos != null && lastMovePos !in winningSet) {
          val topLeft =
            Offset(
              x = gridLeftPx + lastMovePos.col * cellSizePx,
              y = gridTopPx + lastMovePos.row * cellSizePx,
            )
          drawRect(
            color = colors.lastMoveSoft,
            topLeft = topLeft,
            size = Size(cellSizePx, cellSizePx),
          )
        }

        for (pos in winningSet) {
          val topLeft =
            Offset(
              x = gridLeftPx + pos.col * cellSizePx,
              y = gridTopPx + pos.row * cellSizePx,
            )
          drawRect(
            color = colors.winSoft,
            topLeft = topLeft,
            size = Size(cellSizePx, cellSizePx),
          )
        }

        // Lưới 15x15 ô
        val gridBottomPx = gridTopPx + gridSidePx
        val gridRightPx = gridLeftPx + gridSidePx
        val lineStroke = (cellSizePx * 0.04f).coerceAtLeast(1f)
        for (i in 0..CaroRules.BOARD_SIZE) {
          val x = gridLeftPx + i * cellSizePx
          val y = gridTopPx + i * cellSizePx
          val isEdge = (i == 0 || i == CaroRules.BOARD_SIZE)
          val strokeW = if (isEdge) lineStroke * 2.2f else lineStroke
          val color = if (isEdge) colors.boardBorder else colors.boardGrid

          drawLine(
            color = color,
            start = Offset(x, gridTopPx),
            end = Offset(x, gridBottomPx),
            strokeWidth = strokeW,
          )
          drawLine(
            color = color,
            start = Offset(gridLeftPx, y),
            end = Offset(gridRightPx, y),
            strokeWidth = strokeW,
          )
        }

        // Điểm sao truyền thống (hoshi)
        for (sp in STAR_POINTS) {
          if (board.cellAt(sp.row, sp.col) == CellState.EMPTY) {
            drawCircle(
              color = colors.boardStarPoint.copy(alpha = 0.55f),
              radius = cellSizePx * 0.11f,
              center =
                Offset(
                  x = gridLeftPx + sp.col * cellSizePx + cellSizePx / 2f,
                  y = gridTopPx + sp.row * cellSizePx + cellSizePx / 2f,
                ),
            )
          }
        }

        // Khung nhấn mạnh nước vừa đánh
        if (lastMovePos != null) {
          drawCornerTicks(
            left = gridLeftPx + lastMovePos.col * cellSizePx,
            top = gridTopPx + lastMovePos.row * cellSizePx,
            cellSize = cellSizePx,
            color = if (lastMovePos in winningSet) colors.winAccent else colors.lastMoveAccent,
          )
        }

        // Vòng gợi ý nước đi
        if (hintPosition != null && board.isEmpty(hintPosition)) {
          val center =
            Offset(
              x = gridLeftPx + hintPosition.col * cellSizePx + cellSizePx / 2f,
              y = gridTopPx + hintPosition.row * cellSizePx + cellSizePx / 2f,
            )
          drawRoundRect(
            color = colors.winAccent.copy(alpha = 0.18f * hintPulse),
            topLeft =
              Offset(
                gridLeftPx + hintPosition.col * cellSizePx + 1f,
                gridTopPx + hintPosition.row * cellSizePx + 1f,
              ),
            size = Size(cellSizePx - 2f, cellSizePx - 2f),
            cornerRadius = CornerRadius(cellSizePx * 0.18f),
          )
          drawCircle(
            color = colors.winAccent.copy(alpha = hintPulse),
            radius = cellSizePx * 0.34f,
            center = center,
            style =
              Stroke(
                width = (cellSizePx * 0.10f).coerceAtLeast(2f),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 5f), 0f),
              ),
          )
          drawCircle(
            color = colors.winAccent.copy(alpha = hintPulse),
            radius = cellSizePx * 0.09f,
            center = center,
          )
        }

        // Vẽ các quân X và O
        for (r in 0 until CaroRules.BOARD_SIZE) {
          for (c in 0 until CaroRules.BOARD_SIZE) {
            val state = board.cellAt(r, c)
            if (state == CellState.EMPTY) continue
            val center =
              Offset(
                x = gridLeftPx + c * cellSizePx + cellSizePx / 2f,
                y = gridTopPx + r * cellSizePx + cellSizePx / 2f,
              )
            when (state) {
              CellState.X -> drawXMark(center, cellSizePx, colors.xPiece)
              CellState.O -> drawOMark(center, cellSizePx, colors.oPiece)
              CellState.EMPTY -> Unit
            }
          }
        }

        // Vẽ đường thẳng sáng nối chuỗi quân chiến thắng
        if (winningLine.size >= 2) {
          val first = winningLine.first()
          val last = winningLine.last()
          val start =
            Offset(
              x = gridLeftPx + first.col * cellSizePx + cellSizePx / 2f,
              y = gridTopPx + first.row * cellSizePx + cellSizePx / 2f,
            )
          val end =
            Offset(
              x = gridLeftPx + last.col * cellSizePx + cellSizePx / 2f,
              y = gridTopPx + last.row * cellSizePx + cellSizePx / 2f,
            )
          drawLine(
            color = colors.winAccent.copy(alpha = 0.28f),
            start = start,
            end = end,
            strokeWidth = cellSizePx * 0.42f,
            cap = StrokeCap.Round,
          )
          drawLine(
            color = colors.winAccent,
            start = start,
            end = end,
            strokeWidth = cellSizePx * 0.14f,
            cap = StrokeCap.Round,
          )
        }
      }
    }
  }
}

private fun DrawScope.drawXMark(center: Offset, cellSize: Float, color: Color) {
  val half = cellSize * 0.285f
  val strokeWidth = (cellSize * 0.155f).coerceAtLeast(2.4f)
  val shadowOffset = cellSize * 0.03f

  // Bóng đổ nhẹ tạo chiều sâu bàn cờ
  drawLine(
    color = color.copy(alpha = 0.18f),
    start = Offset(center.x - half + shadowOffset, center.y - half + shadowOffset),
    end = Offset(center.x + half + shadowOffset, center.y + half + shadowOffset),
    strokeWidth = strokeWidth,
    cap = StrokeCap.Round,
  )
  drawLine(
    color = color.copy(alpha = 0.18f),
    start = Offset(center.x + half + shadowOffset, center.y - half + shadowOffset),
    end = Offset(center.x - half + shadowOffset, center.y + half + shadowOffset),
    strokeWidth = strokeWidth,
    cap = StrokeCap.Round,
  )

  drawLine(
    color = color,
    start = Offset(center.x - half, center.y - half),
    end = Offset(center.x + half, center.y + half),
    strokeWidth = strokeWidth,
    cap = StrokeCap.Round,
  )
  drawLine(
    color = color,
    start = Offset(center.x + half, center.y - half),
    end = Offset(center.x - half, center.y + half),
    strokeWidth = strokeWidth,
    cap = StrokeCap.Round,
  )
}

private fun DrawScope.drawOMark(center: Offset, cellSize: Float, color: Color) {
  val radius = cellSize * 0.295f
  val strokeWidth = (cellSize * 0.15f).coerceAtLeast(2.4f)
  val shadowOffset = cellSize * 0.03f

  drawCircle(
    color = color.copy(alpha = 0.18f),
    radius = radius,
    center = Offset(center.x + shadowOffset, center.y + shadowOffset),
    style = Stroke(width = strokeWidth),
  )
  drawCircle(
    color = color,
    radius = radius,
    center = center,
    style = Stroke(width = strokeWidth),
  )
}

private fun DrawScope.drawCornerTicks(
  left: Float,
  top: Float,
  cellSize: Float,
  color: Color,
) {
  val pad = cellSize * 0.06f
  val len = cellSize * 0.24f
  val right = left + cellSize
  val bottom = top + cellSize
  val stroke = (cellSize * 0.09f).coerceAtLeast(2f)

  // Top-left
  drawLine(color, Offset(left + pad, top + pad), Offset(left + pad + len, top + pad), stroke, StrokeCap.Round)
  drawLine(color, Offset(left + pad, top + pad), Offset(left + pad, top + pad + len), stroke, StrokeCap.Round)
  // Top-right
  drawLine(color, Offset(right - pad, top + pad), Offset(right - pad - len, top + pad), stroke, StrokeCap.Round)
  drawLine(color, Offset(right - pad, top + pad), Offset(right - pad, top + pad + len), stroke, StrokeCap.Round)
  // Bottom-left
  drawLine(color, Offset(left + pad, bottom - pad), Offset(left + pad + len, bottom - pad), stroke, StrokeCap.Round)
  drawLine(color, Offset(left + pad, bottom - pad), Offset(left + pad, bottom - pad - len), stroke, StrokeCap.Round)
  // Bottom-right
  drawLine(color, Offset(right - pad, bottom - pad), Offset(right - pad - len, bottom - pad), stroke, StrokeCap.Round)
  drawLine(color, Offset(right - pad, bottom - pad), Offset(right - pad, bottom - pad - len), stroke, StrokeCap.Round)
}

@Composable
fun PieceBadge(
  piece: CellState,
  modifier: Modifier = Modifier,
) {
  val colors = LocalCaroColors.current
  val color = if (piece == CellState.X) colors.xPiece else colors.oPiece
  val bg = if (piece == CellState.X) colors.xSoft else colors.oSoft
  Box(
    modifier =
      modifier
        .clip(RoundedCornerShape(10.dp))
        .background(bg)
        .border(1.dp, color.copy(alpha = 0.28f), RoundedCornerShape(10.dp)),
    contentAlignment = Alignment.Center,
  ) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val s = min(size.width, size.height)
      val c = Offset(size.width / 2f, size.height / 2f)
      if (piece == CellState.X) {
        drawXMark(c, s * 0.92f, color)
      } else if (piece == CellState.O) {
        drawOMark(c, s * 0.92f, color)
      }
    }
  }
}
