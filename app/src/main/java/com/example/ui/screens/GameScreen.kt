package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.outlined.CenterFocusWeak
import androidx.compose.material.icons.outlined.ZoomIn
import androidx.compose.material.icons.outlined.ZoomOut
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.CellState
import com.example.model.GameResult
import com.example.model.Position
import com.example.ui.components.BoardZoomState
import com.example.ui.components.CaroBoardCanvas
import com.example.ui.components.PieceBadge
import com.example.ui.components.rememberBoardZoomState
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalCaroColors
import com.example.viewmodel.CaroUiState
import kotlin.math.min
import kotlin.math.roundToInt

@Composable
fun GameScreen(
  uiState: CaroUiState,
  onCellTapped: (Position) -> Unit,
  onUndo: () -> Unit,
  onHint: () -> Unit,
  onNewGame: () -> Unit,
  onBackHome: () -> Unit,
  modifier: Modifier = Modifier,
) {
  BackHandler { onBackHome() }

  val zoomState = rememberBoardZoomState()
  val isInputEnabled =
    !uiState.isAiThinking &&
      !uiState.isHintLoading &&
      uiState.currentTurn == uiState.humanPlayer &&
      uiState.gameResult is GameResult.InProgress

  BoxWithConstraints(
    modifier =
      modifier
        .fillMaxSize()
        .background(MaterialTheme.colorScheme.background)
        .windowInsetsPadding(WindowInsets.safeDrawing),
  ) {
    val isLandscape = maxWidth > maxHeight && maxWidth >= 600.dp

    if (isLandscape) {
      val boardBudgetPx =
        with(LocalDensity.current) {
          min((maxHeight - 24.dp).toPx(), (maxWidth * 0.62f).toPx())
        }
      Row(
        modifier = Modifier.fillMaxSize().padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        CaroBoardCanvas(
          board = uiState.board,
          winningLine = uiState.winningLine,
          hintPosition = uiState.hintPosition,
          isInputEnabled = isInputEnabled,
          zoomState = zoomState,
          onCellTapped = onCellTapped,
          modifier = Modifier.weight(1.35f).fillMaxHeight(),
        )

        Column(
          modifier = Modifier.weight(0.95f).fillMaxHeight(),
          verticalArrangement = Arrangement.SpaceBetween,
        ) {
          Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            GameTopHeader(uiState = uiState, onBackHome = onBackHome)
            TurnStatusCard(uiState = uiState)
            ZoomControlBar(
              zoomState = zoomState,
              boardSizePx = boardBudgetPx,
              lastMoveLabel = uiState.board.lastMove?.position?.toCoordinateLabel(),
              moveCount = uiState.board.moveCount,
            )
          }

          Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            StatusFeedbackStrip(message = uiState.statusMessage)
            if (uiState.gameResult !is GameResult.InProgress) {
              GameFinishedBanner(onPlayAgain = onNewGame, onBackHome = onBackHome)
            } else {
              GameActionButtons(
                canUndo = uiState.canUndo,
                canHint = uiState.canHint,
                isAiThinking = uiState.isAiThinking,
                onUndo = onUndo,
                onHint = onHint,
                onNewGame = {
                  zoomState.reset()
                  onNewGame()
                },
              )
            }
          }
        }
      }
    } else {
      val boardBudgetPx = with(LocalDensity.current) { (maxWidth - 20.dp).toPx() }
      Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.SpaceBetween,
      ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          GameTopHeader(uiState = uiState, onBackHome = onBackHome)
          TurnStatusCard(uiState = uiState)
        }

        Box(
          modifier = Modifier.weight(1f).fillMaxWidth().padding(vertical = 8.dp),
          contentAlignment = Alignment.Center,
        ) {
          CaroBoardCanvas(
            board = uiState.board,
            winningLine = uiState.winningLine,
            hintPosition = uiState.hintPosition,
            isInputEnabled = isInputEnabled,
            zoomState = zoomState,
            onCellTapped = onCellTapped,
            modifier = Modifier.fillMaxSize(),
          )
        }

        Column(
          modifier = Modifier.fillMaxWidth().navigationBarsPadding(),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          StatusFeedbackStrip(message = uiState.statusMessage)
          ZoomControlBar(
            zoomState = zoomState,
            boardSizePx = boardBudgetPx,
            lastMoveLabel = uiState.board.lastMove?.position?.toCoordinateLabel(),
            moveCount = uiState.board.moveCount,
          )
          if (uiState.gameResult !is GameResult.InProgress) {
            GameFinishedBanner(onPlayAgain = onNewGame, onBackHome = onBackHome)
          } else {
            GameActionButtons(
              canUndo = uiState.canUndo,
              canHint = uiState.canHint,
              isAiThinking = uiState.isAiThinking,
              onUndo = onUndo,
              onHint = onHint,
              onNewGame = {
                zoomState.reset()
                onNewGame()
              },
            )
          }
        }
      }
    }
  }
}

@Composable
private fun GameTopHeader(
  uiState: CaroUiState,
  onBackHome: () -> Unit,
) {
  val colors = LocalCaroColors.current
  Row(
    modifier = Modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      IconButton(
        onClick = onBackHome,
        modifier = Modifier.testTag("game_back_button"),
      ) {
        Icon(
          imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
          contentDescription = stringResource(R.string.cd_back),
          modifier = Modifier.size(24.dp),
        )
      }
      Column {
        Text(
          text = stringResource(R.string.app_name),
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onBackground,
        )
        Text(
          text = "Mức ${uiState.gameDifficulty.displayName} • Bạn (${uiState.humanPlayer.symbol}) vs Máy (${uiState.aiPlayer.symbol})",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }

    Surface(
      shape = RoundedCornerShape(50),
      color =
        when (uiState.gameDifficulty) {
          com.example.model.Difficulty.EASY -> colors.winSoft
          com.example.model.Difficulty.MEDIUM -> colors.oSoft
          com.example.model.Difficulty.HARD -> colors.xSoft
        },
    ) {
      Text(
        text = uiState.gameDifficulty.displayName,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.Bold,
        color =
          when (uiState.gameDifficulty) {
            com.example.model.Difficulty.EASY -> colors.winAccent
            com.example.model.Difficulty.MEDIUM -> colors.oPiece
            com.example.model.Difficulty.HARD -> colors.xPiece
          },
        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
      )
    }
  }
}

@Composable
private fun TurnStatusCard(uiState: CaroUiState) {
  val colors = LocalCaroColors.current

  val isHumanTurn = uiState.currentTurn == uiState.humanPlayer && uiState.gameResult is GameResult.InProgress
  val (label, bg, fg, showSpinner) =
    when {
      uiState.gameResult is GameResult.Win && uiState.gameResult.winner == uiState.humanPlayer ->
        StatusVisual("Bạn thắng!", colors.winSoft, colors.winAccent, false)
      uiState.gameResult is GameResult.Win ->
        StatusVisual("Bạn thua!", colors.xSoft, colors.xPiece, false)
      uiState.gameResult is GameResult.Draw ->
        StatusVisual("Hòa cờ!", colors.lastMoveSoft, colors.lastMoveAccent, false)
      uiState.isAiThinking ->
        StatusVisual(stringResource(R.string.ai_thinking), colors.oSoft, colors.oPiece, true)
      uiState.isHintLoading ->
        StatusVisual("Đang tìm gợi ý...", colors.winSoft, colors.winAccent, true)
      isHumanTurn -> {
        val pieceColor = if (uiState.humanPlayer == CellState.X) colors.xPiece else colors.oPiece
        val pieceBg = if (uiState.humanPlayer == CellState.X) colors.xSoft else colors.oSoft
        StatusVisual("Lượt của bạn (${uiState.humanPlayer.symbol})", pieceBg, pieceColor, false)
      }
      else ->
        StatusVisual("Lượt của máy (${uiState.aiPlayer.symbol})", colors.oSoft, colors.oPiece, false)
    }

  Surface(
    shape = RoundedCornerShape(16.dp),
    color = bg,
    border = BorderStroke(1.dp, fg.copy(alpha = 0.25f)),
    modifier = Modifier.fillMaxWidth().testTag("turn_status_card"),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        if (showSpinner) {
          CircularProgressIndicator(
            color = fg,
            strokeWidth = 2.5.dp,
            modifier = Modifier.size(22.dp),
          )
        } else if (uiState.gameResult is GameResult.InProgress) {
          PieceBadge(piece = uiState.currentTurn, modifier = Modifier.size(28.dp))
        }
        Text(
          text = label,
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
          color = fg,
        )
      }

      Text(
        text = "Nước #${uiState.board.moveCount}",
        fontFamily = JetBrainsMonoFamily,
        style = MaterialTheme.typography.labelSmall,
        color = fg.copy(alpha = 0.85f),
      )
    }
  }
}

private data class StatusVisual(
  val text: String,
  val background: Color,
  val foreground: Color,
  val showSpinner: Boolean,
)

@Composable
private fun StatusFeedbackStrip(message: String?) {
  AnimatedVisibility(visible = !message.isNullOrBlank()) {
    Surface(
      shape = RoundedCornerShape(12.dp),
      color = MaterialTheme.colorScheme.surfaceVariant,
      modifier = Modifier.fillMaxWidth(),
    ) {
      Text(
        text = message.orEmpty(),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
private fun ZoomControlBar(
  zoomState: BoardZoomState,
  boardSizePx: Float,
  lastMoveLabel: String?,
  moveCount: Int,
) {
  Surface(
    shape = RoundedCornerShape(14.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Text(
        text =
          if (lastMoveLabel != null) {
            "Vừa đi: $lastMoveLabel • ${(zoomState.scale * 100).roundToInt()}%"
          } else {
            "Chạm ô để đánh • ${(zoomState.scale * 100).roundToInt()}%"
          },
        fontFamily = JetBrainsMonoFamily,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.weight(1f).padding(start = 4.dp),
      )

      Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(
          onClick = { zoomState.zoomOut(boardSizePx) },
          enabled = zoomState.scale > zoomState.minScale + 0.01f,
          modifier = Modifier.testTag("zoom_out_button"),
        ) {
          Icon(
            imageVector = Icons.Outlined.ZoomOut,
            contentDescription = stringResource(R.string.cd_zoom_out),
            modifier = Modifier.size(22.dp),
          )
        }
        IconButton(
          onClick = { zoomState.reset() },
          enabled = zoomState.scale > zoomState.minScale + 0.01f || moveCount > 0,
          modifier = Modifier.testTag("zoom_reset_button"),
        ) {
          Icon(
            imageVector = Icons.Outlined.CenterFocusWeak,
            contentDescription = stringResource(R.string.cd_zoom_reset),
            modifier = Modifier.size(20.dp),
          )
        }
        IconButton(
          onClick = { zoomState.zoomIn(boardSizePx) },
          enabled = zoomState.scale < zoomState.maxScale - 0.01f,
          modifier = Modifier.testTag("zoom_in_button"),
        ) {
          Icon(
            imageVector = Icons.Outlined.ZoomIn,
            contentDescription = stringResource(R.string.cd_zoom_in),
            modifier = Modifier.size(22.dp),
          )
        }
      }
    }
  }
}

@Composable
private fun GameActionButtons(
  canUndo: Boolean,
  canHint: Boolean,
  isAiThinking: Boolean,
  onUndo: () -> Unit,
  onHint: () -> Unit,
  onNewGame: () -> Unit,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    ActionPillButton(
      label = stringResource(R.string.btn_undo),
      icon = Icons.AutoMirrored.Rounded.Undo,
      enabled = canUndo,
      onClick = onUndo,
      testTag = "undo_button",
      modifier = Modifier.weight(1f),
    )
    ActionPillButton(
      label = stringResource(R.string.btn_hint),
      icon = Icons.Rounded.Lightbulb,
      enabled = canHint,
      onClick = onHint,
      testTag = "hint_button",
      modifier = Modifier.weight(1f),
    )
    Button(
      onClick = onNewGame,
      enabled = !isAiThinking,
      shape = RoundedCornerShape(16.dp),
      modifier = Modifier.weight(1f).heightIn(min = 50.dp).testTag("new_game_button"),
    ) {
      Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
      Spacer(Modifier.width(4.dp))
      Text(
        text = stringResource(R.string.btn_new_game),
        style = MaterialTheme.typography.labelLarge,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
private fun ActionPillButton(
  label: String,
  icon: ImageVector,
  enabled: Boolean,
  onClick: () -> Unit,
  testTag: String,
  modifier: Modifier = Modifier,
) {
  FilledTonalButton(
    onClick = onClick,
    enabled = enabled,
    shape = RoundedCornerShape(16.dp),
    modifier = modifier.heightIn(min = 50.dp).testTag(testTag),
  ) {
    Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
    Spacer(Modifier.width(4.dp))
    Text(
      text = label,
      style = MaterialTheme.typography.labelLarge,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

@Composable
private fun GameFinishedBanner(
  onPlayAgain: () -> Unit,
  onBackHome: () -> Unit,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    OutlinedButton(
      onClick = onBackHome,
      shape = RoundedCornerShape(16.dp),
      modifier = Modifier.weight(1f).heightIn(min = 50.dp).testTag("finished_home_button"),
    ) {
      Text(stringResource(R.string.btn_back_home))
    }
    Button(
      onClick = onPlayAgain,
      shape = RoundedCornerShape(16.dp),
      modifier = Modifier.weight(1f).heightIn(min = 50.dp).testTag("finished_play_again_button"),
    ) {
      Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
      Spacer(Modifier.width(6.dp))
      Text(stringResource(R.string.btn_play_again))
    }
  }
}
