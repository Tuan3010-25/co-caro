package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.SharedPrefsStatsRepository
import com.example.ui.components.GameOverDialog
import com.example.ui.components.RulesDialog
import com.example.ui.components.StatsDialog
import com.example.ui.screens.GameScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.theme.CoCaroTheme
import com.example.viewmodel.AppScreen
import com.example.viewmodel.CaroViewModel

class MainActivity : ComponentActivity() {
  private val viewModel: CaroViewModel by viewModels {
    CaroViewModel.Factory(SharedPrefsStatsRepository(applicationContext))
  }

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      CoCaroTheme {
        CoCaroApp(viewModel = viewModel)
      }
    }
  }
}

@Composable
fun CoCaroApp(viewModel: CaroViewModel) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()

  Surface(modifier = Modifier.fillMaxSize()) {
    Crossfade(
      targetState = uiState.currentScreen,
      animationSpec = tween(durationMillis = 220),
      label = "screenTransition",
    ) { screen ->
      when (screen) {
        AppScreen.HOME -> {
          HomeScreen(
            uiState = uiState,
            onSelectDifficulty = viewModel::selectDifficulty,
            onSelectHumanFirst = viewModel::selectHumanGoesFirst,
            onStartNewGame = { viewModel.startNewGame() },
            onContinueGame = viewModel::continueActiveGame,
            onOpenStats = viewModel::openStatsDialog,
            onOpenRules = viewModel::openRulesDialog,
          )
        }
        AppScreen.GAME -> {
          GameScreen(
            uiState = uiState,
            onCellTapped = viewModel::onCellTapped,
            onUndo = viewModel::undoLastTurn,
            onHint = viewModel::requestHint,
            onNewGame = viewModel::restartCurrentGame,
            onBackHome = viewModel::navigateHome,
          )
        }
      }
    }

    if (uiState.showStatsDialog) {
      StatsDialog(
        statsByDifficulty = uiState.statsByDifficulty,
        onResetStats = viewModel::resetStats,
        onDismiss = viewModel::dismissStatsDialog,
      )
    }

    if (uiState.showRulesDialog) {
      RulesDialog(onDismiss = viewModel::dismissRulesDialog)
    }

    if (uiState.showGameOverDialog) {
      GameOverDialog(
        gameResult = uiState.gameResult,
        humanPlayer = uiState.humanPlayer,
        difficulty = uiState.gameDifficulty,
        moveCount = uiState.board.moveCount,
        stats = uiState.currentGameStats,
        onPlayAgain = viewModel::restartCurrentGame,
        onBackHome = viewModel::navigateHome,
        onViewBoard = viewModel::dismissGameOverDialog,
      )
    }
  }
}
