package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Handshake
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SentimentDissatisfied
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.model.CellState
import com.example.model.Difficulty
import com.example.model.GameResult
import com.example.model.GameStats
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalCaroColors

@Composable
fun StatsDialog(
  statsByDifficulty: Map<Difficulty, GameStats>,
  onResetStats: () -> Unit,
  onDismiss: () -> Unit,
) {
  val colors = LocalCaroColors.current
  var confirmReset by remember { mutableStateOf(false) }

  val totalWins = statsByDifficulty.values.sumOf { it.wins }
  val totalLosses = statsByDifficulty.values.sumOf { it.losses }
  val totalDraws = statsByDifficulty.values.sumOf { it.draws }
  val overall = GameStats(totalWins, totalLosses, totalDraws)

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    Surface(
      modifier = Modifier.fillMaxWidth(0.92f).padding(vertical = 24.dp),
      shape = RoundedCornerShape(26.dp),
      color = MaterialTheme.colorScheme.surface,
      tonalElevation = 6.dp,
    ) {
      Column(
        modifier = Modifier.padding(20.dp).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Box(
              modifier =
                Modifier.size(40.dp)
                  .clip(RoundedCornerShape(12.dp))
                  .background(colors.oSoft),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = Icons.Outlined.BarChart,
                contentDescription = null,
                tint = colors.oPiece,
                modifier = Modifier.size(22.dp),
              )
            }
            Column {
              Text(
                text = "Thống kê thành tích",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = "Tổng cộng ${overall.total} ván • Tỉ lệ thắng ${overall.winRatePercent}%",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
          IconButton(
            onClick = onDismiss,
            modifier = Modifier.testTag("stats_close_button"),
          ) {
            Icon(
              imageVector = Icons.Outlined.Close,
              contentDescription = stringResource(R.string.btn_close),
              modifier = Modifier.size(22.dp),
            )
          }
        }

        // Tổng hợp nhanh 3 ô
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          StatTile(
            label = "Thắng",
            value = overall.wins.toString(),
            accent = colors.winAccent,
            container = colors.winSoft,
            modifier = Modifier.weight(1f),
          )
          StatTile(
            label = "Thua",
            value = overall.losses.toString(),
            accent = colors.xPiece,
            container = colors.xSoft,
            modifier = Modifier.weight(1f),
          )
          StatTile(
            label = "Hòa",
            value = overall.draws.toString(),
            accent = colors.lastMoveAccent,
            container = colors.lastMoveSoft,
            modifier = Modifier.weight(1f),
          )
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

        if (overall.total == 0) {
          Column(
            modifier =
              Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
                .padding(horizontal = 16.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Text(
              text = "Chưa có dữ liệu ván đấu",
              style = MaterialTheme.typography.titleSmall,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = "Hãy hoàn thành ván đầu tiên để xem thống kê theo từng mức độ Dễ, Vừa và Khó.",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              textAlign = TextAlign.Center,
            )
          }
        } else {
          Difficulty.entries.forEach { diff ->
            val st = statsByDifficulty[diff] ?: GameStats()
            DifficultyStatsRow(difficulty = diff, stats = st)
          }
        }

        if (confirmReset) {
          Surface(
            shape = RoundedCornerShape(14.dp),
            color = colors.xSoft,
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(
              modifier = Modifier.padding(12.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Text(
                text = "Bạn chắc chắn muốn xóa toàn bộ thống kê?",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
              ) {
                TextButton(
                  onClick = { confirmReset = false },
                  modifier = Modifier.heightIn(min = 48.dp),
                ) {
                  Text("Hủy")
                }
                Spacer(Modifier.width(8.dp))
                Button(
                  onClick = {
                    confirmReset = false
                    onResetStats()
                  },
                  colors = ButtonDefaults.buttonColors(containerColor = colors.xPiece),
                  modifier = Modifier.heightIn(min = 48.dp).testTag("stats_confirm_reset"),
                ) {
                  Text("Xóa ngay")
                }
              }
            }
          }
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          if (overall.total > 0 && !confirmReset) {
            TextButton(
              onClick = { confirmReset = true },
              colors = ButtonDefaults.textButtonColors(contentColor = colors.xPiece),
              modifier = Modifier.heightIn(min = 48.dp).testTag("stats_reset_button"),
            ) {
              Icon(
                imageVector = Icons.Outlined.DeleteOutline,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
              )
              Spacer(Modifier.width(6.dp))
              Text(stringResource(R.string.btn_reset_stats))
            }
          } else {
            Spacer(Modifier.width(4.dp))
          }

          Button(
            onClick = onDismiss,
            modifier = Modifier.heightIn(min = 48.dp),
          ) {
            Text(stringResource(R.string.btn_close))
          }
        }
      }
    }
  }
}

@Composable
private fun StatTile(
  label: String,
  value: String,
  accent: Color,
  container: Color,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier =
      modifier
        .clip(RoundedCornerShape(14.dp))
        .background(container)
        .padding(vertical = 12.dp, horizontal = 8.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Text(
      text = value,
      fontFamily = JetBrainsMonoFamily,
      fontWeight = FontWeight.Bold,
      style = MaterialTheme.typography.headlineSmall,
      color = accent,
    )
    Text(
      text = label,
      style = MaterialTheme.typography.labelMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
  }
}

@Composable
private fun DifficultyStatsRow(difficulty: Difficulty, stats: GameStats) {
  val colors = LocalCaroColors.current
  Column(
    modifier =
      Modifier.fillMaxWidth()
        .clip(RoundedCornerShape(16.dp))
        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
        .padding(14.dp),
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = "Mức ${difficulty.displayName}",
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Text(
        text = if (stats.total == 0) "Chưa đấu" else "${stats.total} ván • ${stats.winRatePercent}% thắng",
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }

    // Thanh tỉ lệ thắng / hòa / thua
    if (stats.total > 0) {
      Row(
        modifier =
          Modifier.fillMaxWidth()
            .height(8.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
      ) {
        if (stats.wins > 0) {
          Box(
            modifier =
              Modifier.weight(stats.wins.toFloat())
                .height(8.dp)
                .background(colors.winAccent),
          )
        }
        if (stats.draws > 0) {
          Box(
            modifier =
              Modifier.weight(stats.draws.toFloat())
                .height(8.dp)
                .background(colors.lastMoveAccent),
          )
        }
        if (stats.losses > 0) {
          Box(
            modifier =
              Modifier.weight(stats.losses.toFloat())
                .height(8.dp)
                .background(colors.xPiece),
          )
        }
      }
    }

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Text("Thắng: ${stats.wins}", style = MaterialTheme.typography.labelSmall, color = colors.winAccent)
      Text("Hòa: ${stats.draws}", style = MaterialTheme.typography.labelSmall, color = colors.lastMoveAccent)
      Text("Thua: ${stats.losses}", style = MaterialTheme.typography.labelSmall, color = colors.xPiece)
    }
  }
}

@Composable
fun RulesDialog(onDismiss: () -> Unit) {
  val colors = LocalCaroColors.current
  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    Surface(
      modifier = Modifier.fillMaxWidth(0.92f).padding(vertical = 24.dp),
      shape = RoundedCornerShape(26.dp),
      color = MaterialTheme.colorScheme.surface,
      tonalElevation = 6.dp,
    ) {
      Column(
        modifier = Modifier.padding(20.dp).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Box(
              modifier =
                Modifier.size(40.dp)
                  .clip(RoundedCornerShape(12.dp))
                  .background(colors.winSoft),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = Icons.Outlined.MenuBook,
                contentDescription = null,
                tint = colors.winAccent,
                modifier = Modifier.size(22.dp),
              )
            }
            Text(
              text = "Luật chơi Cờ Caro",
              style = MaterialTheme.typography.titleLarge,
              color = MaterialTheme.colorScheme.onSurface,
            )
          }
          IconButton(
            onClick = onDismiss,
            modifier = Modifier.testTag("rules_close_button"),
          ) {
            Icon(
              imageVector = Icons.Outlined.Close,
              contentDescription = stringResource(R.string.btn_close),
              modifier = Modifier.size(22.dp),
            )
          }
        }

        RuleBullet(
          title = "Bàn cờ 15×15",
          body = "Người chơi và máy thay phiên nhau đánh quân X và O. Bên đi trước cầm quân X.",
        )
        RuleBullet(
          title = "Điều kiện thắng",
          body = "Có từ 5 quân liên tiếp trở lên theo hàng ngang, cột dọc hoặc đường chéo.",
        )
        RuleBullet(
          title = "Luật chặn hai đầu",
          body = "Trường hợp ĐÚNG 5 quân liên tiếp nhưng bị đối phương chặn cả hai đầu thì KHÔNG tính thắng. Nếu từ 6 quân trở lên thì vẫn thắng.",
        )

        // Minh họa trực quan 3 tình huống
        Column(
          modifier =
            Modifier.fillMaxWidth()
              .clip(RoundedCornerShape(16.dp))
              .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
              .padding(12.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          PatternDiagramRow(
            pieces = listOf(CellState.EMPTY, CellState.X, CellState.X, CellState.X, CellState.X, CellState.X, CellState.EMPTY),
            isWin = true,
            caption = "5 quân thoáng → THẮNG",
          )
          PatternDiagramRow(
            pieces = listOf(CellState.O, CellState.X, CellState.X, CellState.X, CellState.X, CellState.X, CellState.O),
            isWin = false,
            caption = "Đúng 5 quân chặn 2 đầu → CHƯA THẮNG",
          )
          PatternDiagramRow(
            pieces = listOf(CellState.O, CellState.X, CellState.X, CellState.X, CellState.X, CellState.X, CellState.X, CellState.O),
            isWin = true,
            caption = "6 quân chặn 2 đầu → VẪN THẮNG",
          )
        }

        RuleBullet(
          title = "Hòa cờ & thao tác",
          body = "Khi bàn cờ đầy 225 ô mà không ai thắng thì hòa. Chụm 2 ngón hoặc chạm đúp để phóng to/thu nhỏ và kéo để di chuyển bàn cờ.",
        )

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

        Text(
          text = stringResource(R.string.author_credit),
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          textAlign = TextAlign.Center,
          modifier = Modifier.fillMaxWidth(),
        )

        Button(
          onClick = onDismiss,
          modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
        ) {
          Text("Đã hiểu")
        }
      }
    }
  }
}

@Composable
private fun RuleBullet(title: String, body: String) {
  Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
    Text(
      text = "• $title",
      style = MaterialTheme.typography.titleSmall,
      color = MaterialTheme.colorScheme.onSurface,
    )
    Text(
      text = body,
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
  }
}

@Composable
private fun PatternDiagramRow(
  pieces: List<CellState>,
  isWin: Boolean,
  caption: String,
) {
  val colors = LocalCaroColors.current
  val statusColor = if (isWin) colors.winAccent else colors.xPiece
  Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
        pieces.forEach { piece ->
          Box(
            modifier =
              Modifier.size(24.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(colors.boardSurface)
                .border(1.dp, colors.boardGrid, RoundedCornerShape(6.dp)),
            contentAlignment = Alignment.Center,
          ) {
            if (piece != CellState.EMPTY) {
              Canvas(modifier = Modifier.size(16.dp)) {
                val c = Offset(size.width / 2f, size.height / 2f)
                if (piece == CellState.X) {
                  val h = size.minDimension * 0.34f
                  drawLine(colors.xPiece, Offset(c.x - h, c.y - h), Offset(c.x + h, c.y + h), 3.2f, StrokeCap.Round)
                  drawLine(colors.xPiece, Offset(c.x + h, c.y - h), Offset(c.x - h, c.y + h), 3.2f, StrokeCap.Round)
                } else {
                  drawCircle(colors.oPiece, size.minDimension * 0.35f, c, style = Stroke(3.2f))
                }
              }
            }
          }
        }
      }

      Icon(
        imageVector = if (isWin) Icons.Rounded.CheckCircle else Icons.Rounded.Close,
        contentDescription = caption,
        tint = statusColor,
        modifier = Modifier.size(20.dp),
      )
    }
    Text(
      text = caption,
      style = MaterialTheme.typography.labelMedium,
      color = statusColor,
      fontWeight = FontWeight.SemiBold,
    )
  }
}

@Composable
fun GameOverDialog(
  gameResult: GameResult,
  humanPlayer: CellState,
  difficulty: Difficulty,
  moveCount: Int,
  stats: GameStats,
  onPlayAgain: () -> Unit,
  onBackHome: () -> Unit,
  onViewBoard: () -> Unit,
) {
  val colors = LocalCaroColors.current
  val isWin = gameResult is GameResult.Win && gameResult.winner == humanPlayer
  val isLoss = gameResult is GameResult.Win && gameResult.winner != humanPlayer

  val title =
    when {
      isWin -> "Bạn thắng!"
      isLoss -> "Bạn thua!"
      else -> "Hòa cờ!"
    }
  val subtitle =
    when {
      isWin -> "Chúc mừng! Bạn đã tạo đường chiến thắng sau $moveCount nước đi."
      isLoss -> "Máy đã giành chiến thắng ở mức ${difficulty.displayName} sau $moveCount nước."
      else -> "Bàn cờ 15×15 đã kín sau $moveCount nước đi mà chưa phân thắng bại."
    }
  val accent =
    when {
      isWin -> colors.winAccent
      isLoss -> colors.xPiece
      else -> colors.lastMoveAccent
    }
  val container =
    when {
      isWin -> colors.winSoft
      isLoss -> colors.xSoft
      else -> colors.lastMoveSoft
    }
  val icon =
    when {
      isWin -> Icons.Rounded.EmojiEvents
      isLoss -> Icons.Rounded.SentimentDissatisfied
      else -> Icons.Rounded.Handshake
    }

  Dialog(
    onDismissRequest = onViewBoard,
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    Surface(
      modifier = Modifier.fillMaxWidth(0.88f),
      shape = RoundedCornerShape(28.dp),
      color = MaterialTheme.colorScheme.surface,
      tonalElevation = 8.dp,
    ) {
      Column(
        modifier = Modifier.padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Box(
          modifier =
            Modifier.size(72.dp)
              .clip(CircleShape)
              .background(container),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = icon,
            contentDescription = title,
            tint = accent,
            modifier = Modifier.size(40.dp),
          )
        }

        Text(
          text = title,
          style = MaterialTheme.typography.headlineMedium,
          color = accent,
        )

        Text(
          text = subtitle,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          textAlign = TextAlign.Center,
        )

        Row(
          modifier =
            Modifier.fillMaxWidth()
              .clip(RoundedCornerShape(14.dp))
              .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
              .padding(vertical = 10.dp, horizontal = 12.dp),
          horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
          Text("Thắng: ${stats.wins}", style = MaterialTheme.typography.labelMedium, color = colors.winAccent, fontWeight = FontWeight.Bold)
          Text("Hòa: ${stats.draws}", style = MaterialTheme.typography.labelMedium, color = colors.lastMoveAccent, fontWeight = FontWeight.Bold)
          Text("Thua: ${stats.losses}", style = MaterialTheme.typography.labelMedium, color = colors.xPiece, fontWeight = FontWeight.Bold)
        }

        Spacer(Modifier.height(4.dp))

        Button(
          onClick = onPlayAgain,
          modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp).testTag("dialog_play_again_button"),
        ) {
          Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(8.dp))
          Text(stringResource(R.string.btn_play_again))
        }

        OutlinedButton(
          onClick = onBackHome,
          modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("dialog_home_button"),
        ) {
          Icon(Icons.Rounded.Home, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(8.dp))
          Text(stringResource(R.string.btn_back_home))
        }

        TextButton(
          onClick = onViewBoard,
          modifier = Modifier.heightIn(min = 48.dp).testTag("dialog_view_board_button"),
        ) {
          Icon(Icons.Rounded.Visibility, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(6.dp))
          Text(stringResource(R.string.btn_view_board))
        }
      }
    }
  }
}
