package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.rounded.Balance
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.model.CellState
import com.example.model.Difficulty
import com.example.model.GameStats
import com.example.ui.components.PieceBadge
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalCaroColors
import com.example.viewmodel.CaroUiState

@Composable
fun HomeScreen(
  uiState: CaroUiState,
  onSelectDifficulty: (Difficulty) -> Unit,
  onSelectHumanFirst: (Boolean) -> Unit,
  onStartNewGame: () -> Unit,
  onContinueGame: () -> Unit,
  onOpenStats: () -> Unit,
  onOpenRules: () -> Unit,
  modifier: Modifier = Modifier,
) {
  BoxWithConstraints(
    modifier =
      modifier
        .fillMaxSize()
        .background(MaterialTheme.colorScheme.background)
        .windowInsetsPadding(WindowInsets.safeDrawing),
  ) {
    val isWideLayout = maxWidth >= 680.dp

    if (isWideLayout) {
      Row(
        modifier =
          Modifier.fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(24.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(
          modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
          verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
          HeroBannerCard()
          QuickMenuRow(onOpenStats = onOpenStats, onOpenRules = onOpenRules)
          CompactStatsStrip(
            difficulty = uiState.selectedDifficulty,
            stats = uiState.selectedDifficultyStats,
          )
          AuthorFooter()
        }

        Column(
          modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
          verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
          DifficultySelectorSection(
            selected = uiState.selectedDifficulty,
            statsByDifficulty = uiState.statsByDifficulty,
            onSelect = onSelectDifficulty,
          )
          TurnOrderSection(
            humanGoesFirst = uiState.humanGoesFirst,
            onSelectHumanFirst = onSelectHumanFirst,
          )
          StartButtonsSection(
            hasActiveSession = uiState.hasActiveSession,
            activeMoveCount = uiState.board.moveCount,
            onStartNewGame = onStartNewGame,
            onContinueGame = onContinueGame,
          )
        }
      }
    } else {
      Column(
        modifier =
          Modifier.fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 14.dp)
            .widthIn(max = 560.dp)
            .align(Alignment.TopCenter),
        verticalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        HeroBannerCard()
        DifficultySelectorSection(
          selected = uiState.selectedDifficulty,
          statsByDifficulty = uiState.statsByDifficulty,
          onSelect = onSelectDifficulty,
        )
        TurnOrderSection(
          humanGoesFirst = uiState.humanGoesFirst,
          onSelectHumanFirst = onSelectHumanFirst,
        )
        StartButtonsSection(
          hasActiveSession = uiState.hasActiveSession,
          activeMoveCount = uiState.board.moveCount,
          onStartNewGame = onStartNewGame,
          onContinueGame = onContinueGame,
        )
        QuickMenuRow(onOpenStats = onOpenStats, onOpenRules = onOpenRules)
        CompactStatsStrip(
          difficulty = uiState.selectedDifficulty,
          stats = uiState.selectedDifficultyStats,
        )
        AuthorFooter()
        Spacer(Modifier.height(4.dp))
      }
    }
  }
}

@Composable
private fun HeroBannerCard() {
  val colors = LocalCaroColors.current
  val previewPainter =
    if (LocalInspectionMode.current) {
      painterResource(R.drawable.img_caro_hero_1798524548320)
    } else {
      null
    }

  Surface(
    shape = RoundedCornerShape(24.dp),
    tonalElevation = 3.dp,
    shadowElevation = 4.dp,
    modifier = Modifier.fillMaxWidth(),
  ) {
    Box(
      modifier = Modifier.fillMaxWidth().aspectRatio(16f / 8.5f),
    ) {
      AsyncImage(
        model = R.drawable.img_caro_hero_1798524548320,
        contentDescription = stringResource(R.string.cd_hero_banner),
        placeholder = previewPainter,
        error = previewPainter,
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxSize(),
      )

      // Lớp phủ mờ ấm bên trái giúp chữ tiếng Việt sắc nét tuyệt đối
      Box(
        modifier =
          Modifier.fillMaxSize()
            .background(
              Brush.horizontalGradient(
                colorStops =
                  arrayOf(
                    0.0f to Color(0xFFF7F1E5).copy(alpha = 0.96f),
                    0.50f to Color(0xFFF7F1E5).copy(alpha = 0.86f),
                    0.82f to Color(0xFFF7F1E5).copy(alpha = 0.14f),
                    1.0f to Color.Transparent,
                  ),
              ),
            ),
      )

      Column(
        modifier =
          Modifier.align(Alignment.CenterStart)
            .fillMaxWidth(0.68f)
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Surface(
          shape = RoundedCornerShape(50),
          color = Color(0xFF1D4E89).copy(alpha = 0.12f),
        ) {
          Text(
            text = "OFFLINE • 15×15",
            fontFamily = JetBrainsMonoFamily,
            style = MaterialTheme.typography.labelSmall,
            color = Color(0xFF1D4E89),
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
          )
        }

        Text(
          text = stringResource(R.string.app_name),
          style = MaterialTheme.typography.displaySmall,
          color = Color(0xFF1E1A16),
        )

        Text(
          text = "Luật chặn hai đầu chuẩn Việt Nam. Sẵn sàng thử sức cùng 3 cấp độ AI.",
          style = MaterialTheme.typography.bodySmall,
          color = Color(0xFF4F463B),
        )

        Spacer(Modifier.height(2.dp))

        Row(
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          PieceBadge(piece = CellState.X, modifier = Modifier.size(26.dp))
          Text(
            text = "vs",
            style = MaterialTheme.typography.labelSmall,
            color = colors.boardCoordinate,
          )
          PieceBadge(piece = CellState.O, modifier = Modifier.size(26.dp))
        }
      }
    }
  }
}

@Composable
private fun DifficultySelectorSection(
  selected: Difficulty,
  statsByDifficulty: Map<Difficulty, GameStats>,
  onSelect: (Difficulty) -> Unit,
) {
  val colors = LocalCaroColors.current
  Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
    Text(
      text = "Chọn độ khó",
      style = MaterialTheme.typography.titleMedium,
      color = MaterialTheme.colorScheme.onBackground,
    )

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
      Difficulty.entries.forEach { diff ->
        val isSelected = diff == selected
        val stats = statsByDifficulty[diff] ?: GameStats()
        val accent =
          when (diff) {
            Difficulty.EASY -> colors.winAccent
            Difficulty.MEDIUM -> colors.oPiece
            Difficulty.HARD -> colors.xPiece
          }
        val softBg =
          when (diff) {
            Difficulty.EASY -> colors.winSoft
            Difficulty.MEDIUM -> colors.oSoft
            Difficulty.HARD -> colors.xSoft
          }
        val icon: ImageVector =
          when (diff) {
            Difficulty.EASY -> Icons.Rounded.Spa
            Difficulty.MEDIUM -> Icons.Rounded.Balance
            Difficulty.HARD -> Icons.Rounded.Psychology
          }

        val borderColor by
          animateColorAsState(
            targetValue = if (isSelected) accent else MaterialTheme.colorScheme.outlineVariant,
            label = "diffBorder",
          )
        val containerColor by
          animateColorAsState(
            targetValue = if (isSelected) softBg.copy(alpha = 0.72f) else MaterialTheme.colorScheme.surface,
            label = "diffContainer",
          )

        Surface(
          shape = RoundedCornerShape(18.dp),
          color = containerColor,
          border = BorderStroke(if (isSelected) 2.dp else 1.dp, borderColor),
          modifier =
            Modifier.fillMaxWidth()
              .heightIn(min = 64.dp)
              .clip(RoundedCornerShape(18.dp))
              .clickable { onSelect(diff) }
              .testTag("difficulty_${diff.storageKey}"),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Box(
              modifier =
                Modifier.size(42.dp)
                  .clip(RoundedCornerShape(12.dp))
                  .background(if (isSelected) accent else MaterialTheme.colorScheme.surfaceVariant),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = icon,
                contentDescription = diff.displayName,
                tint = if (isSelected) Color.White else accent,
                modifier = Modifier.size(22.dp),
              )
            }

            Column(modifier = Modifier.weight(1f)) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Text(
                  text = diff.displayName,
                  style = MaterialTheme.typography.titleMedium,
                  color = MaterialTheme.colorScheme.onSurface,
                )
                if (stats.total > 0) {
                  Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.8f),
                  ) {
                    Text(
                      text = "${stats.wins}T-${stats.draws}H-${stats.losses}B",
                      fontFamily = JetBrainsMonoFamily,
                      style = MaterialTheme.typography.labelSmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                      modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                    )
                  }
                }
              }
              Text(
                text = diff.shortDescription,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun TurnOrderSection(
  humanGoesFirst: Boolean,
  onSelectHumanFirst: (Boolean) -> Unit,
) {
  val colors = LocalCaroColors.current
  Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
    Text(
      text = "Chọn lượt đi",
      style = MaterialTheme.typography.titleMedium,
      color = MaterialTheme.colorScheme.onBackground,
    )

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      TurnChoiceCard(
        title = "Đi trước",
        subtitle = "Cầm quân X",
        piece = CellState.X,
        selected = humanGoesFirst,
        accent = colors.xPiece,
        softBg = colors.xSoft,
        onClick = { onSelectHumanFirst(true) },
        testTag = "turn_first_button",
        modifier = Modifier.weight(1f),
      )
      TurnChoiceCard(
        title = "Đi sau",
        subtitle = "Cầm quân O",
        piece = CellState.O,
        selected = !humanGoesFirst,
        accent = colors.oPiece,
        softBg = colors.oSoft,
        onClick = { onSelectHumanFirst(false) },
        testTag = "turn_second_button",
        modifier = Modifier.weight(1f),
      )
    }
  }
}

@Composable
private fun TurnChoiceCard(
  title: String,
  subtitle: String,
  piece: CellState,
  selected: Boolean,
  accent: Color,
  softBg: Color,
  onClick: () -> Unit,
  testTag: String,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = if (selected) softBg else MaterialTheme.colorScheme.surface,
    border =
      BorderStroke(
        width = if (selected) 2.dp else 1.dp,
        color = if (selected) accent else MaterialTheme.colorScheme.outlineVariant,
      ),
    modifier =
      modifier
        .heightIn(min = 60.dp)
        .clip(RoundedCornerShape(16.dp))
        .clickable(onClick = onClick)
        .testTag(testTag),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      PieceBadge(piece = piece, modifier = Modifier.size(34.dp))
      Column {
        Text(
          text = title,
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = subtitle,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}

@Composable
private fun StartButtonsSection(
  hasActiveSession: Boolean,
  activeMoveCount: Int,
  onStartNewGame: () -> Unit,
  onContinueGame: () -> Unit,
) {
  Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
    Button(
      onClick = onStartNewGame,
      shape = RoundedCornerShape(18.dp),
      colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
      modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp).testTag("start_game_button"),
    ) {
      Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(24.dp))
      Spacer(Modifier.width(8.dp))
      Text(
        text = stringResource(R.string.btn_start_game),
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
      )
    }

    if (hasActiveSession) {
      FilledTonalButton(
        onClick = onContinueGame,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp).testTag("continue_game_button"),
      ) {
        Icon(Icons.Rounded.Restore, contentDescription = null, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(8.dp))
        Text(
          text = "${stringResource(R.string.btn_continue_game)} ($activeMoveCount nước)",
          style = MaterialTheme.typography.labelLarge,
        )
      }
    }
  }
}

@Composable
private fun QuickMenuRow(
  onOpenStats: () -> Unit,
  onOpenRules: () -> Unit,
) {
  val colors = LocalCaroColors.current
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    Surface(
      shape = RoundedCornerShape(16.dp),
      color = MaterialTheme.colorScheme.surface,
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
      modifier =
        Modifier.weight(1f)
          .heightIn(min = 54.dp)
          .clip(RoundedCornerShape(16.dp))
          .clickable(onClick = onOpenStats)
          .testTag("open_stats_button"),
    ) {
      Row(
        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
      ) {
        Icon(
          imageVector = Icons.Outlined.BarChart,
          contentDescription = null,
          tint = colors.oPiece,
          modifier = Modifier.size(20.dp),
        )
        Spacer(Modifier.width(8.dp))
        Text(
          text = stringResource(R.string.btn_stats),
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.onSurface,
        )
      }
    }

    Surface(
      shape = RoundedCornerShape(16.dp),
      color = MaterialTheme.colorScheme.surface,
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
      modifier =
        Modifier.weight(1f)
          .heightIn(min = 54.dp)
          .clip(RoundedCornerShape(16.dp))
          .clickable(onClick = onOpenRules)
          .testTag("open_rules_button"),
    ) {
      Row(
        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
      ) {
        Icon(
          imageVector = Icons.Outlined.MenuBook,
          contentDescription = null,
          tint = colors.winAccent,
          modifier = Modifier.size(20.dp),
        )
        Spacer(Modifier.width(8.dp))
        Text(
          text = stringResource(R.string.btn_rules),
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.onSurface,
        )
      }
    }
  }
}

@Composable
private fun CompactStatsStrip(difficulty: Difficulty, stats: GameStats) {
  val colors = LocalCaroColors.current
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Text(
        text = "Mức ${difficulty.displayName}",
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
          text = "Thắng ${stats.wins}",
          fontFamily = JetBrainsMonoFamily,
          style = MaterialTheme.typography.labelSmall,
          color = colors.winAccent,
        )
        Text(
          text = "Hòa ${stats.draws}",
          fontFamily = JetBrainsMonoFamily,
          style = MaterialTheme.typography.labelSmall,
          color = colors.lastMoveAccent,
        )
        Text(
          text = "Thua ${stats.losses}",
          fontFamily = JetBrainsMonoFamily,
          style = MaterialTheme.typography.labelSmall,
          color = colors.xPiece,
        )
      }
    }
  }
}

@Composable
private fun AuthorFooter() {
  Text(
    text = stringResource(R.string.author_credit),
    style = MaterialTheme.typography.bodySmall,
    color = MaterialTheme.colorScheme.onSurfaceVariant,
    textAlign = TextAlign.Center,
    modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
  )
}
