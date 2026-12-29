package com.example.viewmodel

import com.example.game.CaroBoard
import com.example.model.CellState
import com.example.model.Difficulty
import com.example.model.GameResult
import com.example.model.GameStats
import com.example.model.Position

enum class AppScreen {
  HOME,
  GAME,
}

data class CaroUiState(
  val currentScreen: AppScreen = AppScreen.HOME,
  val selectedDifficulty: Difficulty = Difficulty.MEDIUM,
  val humanGoesFirst: Boolean = true,
  val board: CaroBoard = CaroBoard(),
  val hasActiveSession: Boolean = false,
  val gameDifficulty: Difficulty = Difficulty.MEDIUM,
  val humanPlayer: CellState = CellState.X,
  val currentTurn: CellState = CellState.X,
  val gameResult: GameResult = GameResult.InProgress,
  val isAiThinking: Boolean = false,
  val isHintLoading: Boolean = false,
  val hintPosition: Position? = null,
  val showGameOverDialog: Boolean = false,
  val showStatsDialog: Boolean = false,
  val showRulesDialog: Boolean = false,
  val statsByDifficulty: Map<Difficulty, GameStats> =
    Difficulty.entries.associateWith { GameStats() },
  val statusMessage: String? = null,
) {
  val aiPlayer: CellState
    get() = humanPlayer.opponent()

  val canUndo: Boolean
    get() =
      !isAiThinking &&
        gameResult is GameResult.InProgress &&
        board.moveHistory.any { it.player == humanPlayer }

  val canHint: Boolean
    get() =
      !isAiThinking &&
        !isHintLoading &&
        gameResult is GameResult.InProgress &&
        currentTurn == humanPlayer

  val winningLine: List<Position>
    get() = (gameResult as? GameResult.Win)?.winningLine ?: emptyList()

  val selectedDifficultyStats: GameStats
    get() = statsByDifficulty[selectedDifficulty] ?: GameStats()

  val currentGameStats: GameStats
    get() = statsByDifficulty[gameDifficulty] ?: GameStats()
}
