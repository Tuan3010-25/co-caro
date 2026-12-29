package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.ai.CaroAi
import com.example.data.StatsRepository
import com.example.game.CaroBoard
import com.example.model.CellState
import com.example.model.Difficulty
import com.example.model.GameResult
import com.example.model.Position
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class CaroViewModel(
  private val statsRepository: StatsRepository,
  private val ai: CaroAi = CaroAi(),
) : ViewModel() {

  private val _uiState =
    MutableStateFlow(CaroUiState(statsByDifficulty = statsRepository.loadAllStats()))
  val uiState: StateFlow<CaroUiState> = _uiState.asStateFlow()

  private var aiJob: Job? = null
  private var hintJob: Job? = null
  private var matchRecorded: Boolean = false

  fun selectDifficulty(difficulty: Difficulty) {
    _uiState.update { it.copy(selectedDifficulty = difficulty) }
  }

  fun selectHumanGoesFirst(goesFirst: Boolean) {
    _uiState.update { it.copy(humanGoesFirst = goesFirst) }
  }

  fun openStatsDialog() {
    _uiState.update { it.copy(showStatsDialog = true) }
  }

  fun dismissStatsDialog() {
    _uiState.update { it.copy(showStatsDialog = false) }
  }

  fun openRulesDialog() {
    _uiState.update { it.copy(showRulesDialog = true) }
  }

  fun dismissRulesDialog() {
    _uiState.update { it.copy(showRulesDialog = false) }
  }

  fun resetStats() {
    val cleared = statsRepository.resetAll()
    _uiState.update { it.copy(statsByDifficulty = cleared) }
  }

  fun dismissGameOverDialog() {
    _uiState.update { it.copy(showGameOverDialog = false) }
  }

  fun navigateHome() {
    _uiState.update {
      it.copy(
        currentScreen = AppScreen.HOME,
        showGameOverDialog = false,
      )
    }
  }

  fun continueActiveGame() {
    _uiState.update { it.copy(currentScreen = AppScreen.GAME) }
  }

  fun startNewGame(
    difficulty: Difficulty = _uiState.value.selectedDifficulty,
    humanGoesFirst: Boolean = _uiState.value.humanGoesFirst,
  ) {
    cancelBackgroundJobs()
    matchRecorded = false

    val humanPlayer = if (humanGoesFirst) CellState.X else CellState.O
    _uiState.update {
      it.copy(
        currentScreen = AppScreen.GAME,
        selectedDifficulty = difficulty,
        humanGoesFirst = humanGoesFirst,
        gameDifficulty = difficulty,
        humanPlayer = humanPlayer,
        currentTurn = CellState.X,
        board = CaroBoard(),
        hasActiveSession = true,
        gameResult = GameResult.InProgress,
        isAiThinking = false,
        isHintLoading = false,
        hintPosition = null,
        showGameOverDialog = false,
        statusMessage = null,
      )
    }

    if (!humanGoesFirst) {
      triggerAiTurn()
    }
  }

  fun restartCurrentGame() {
    val s = _uiState.value
    startNewGame(
      difficulty = s.gameDifficulty,
      humanGoesFirst = s.humanPlayer == CellState.X,
    )
  }

  fun onCellTapped(position: Position) {
    val state = _uiState.value
    // Chặn đánh khi máy đang nghĩ, đang tải gợi ý, chưa tới lượt, ván đã kết thúc, hoặc ô đã có quân.
    if (state.isAiThinking || state.isHintLoading) return
    if (state.gameResult !is GameResult.InProgress) return
    if (state.currentTurn != state.humanPlayer) return
    if (!state.board.isEmpty(position)) return

    cancelHintJob()
    val updatedBoard = state.board.withMove(position, state.humanPlayer)
    val result = updatedBoard.checkResultAfterMove(position)

    if (result !is GameResult.InProgress) {
      finishGame(updatedBoard, result)
      return
    }

    _uiState.update {
      it.copy(
        board = updatedBoard,
        currentTurn = it.aiPlayer,
        hintPosition = null,
        statusMessage = null,
      )
    }

    triggerAiTurn()
  }

  fun undoLastTurn() {
    val state = _uiState.value
    if (!state.canUndo) return

    cancelHintJob()
    val lastMove = state.board.lastMove ?: return
    val undoCount =
      if (lastMove.player == state.aiPlayer && state.board.moveCount >= 2) {
        2
      } else {
        1
      }

    val restoredBoard = state.board.undoMoves(undoCount)
    _uiState.update {
      it.copy(
        board = restoredBoard,
        currentTurn = it.humanPlayer,
        hintPosition = null,
        gameResult = GameResult.InProgress,
        showGameOverDialog = false,
        statusMessage = "Đã hoàn tác nước đi trước.",
      )
    }
  }

  fun requestHint() {
    val state = _uiState.value
    if (!state.canHint) return

    cancelHintJob()
    _uiState.update { it.copy(isHintLoading = true, statusMessage = null) }

    hintJob =
      viewModelScope.launch {
        val suggested = ai.suggestMove(state.board, state.humanPlayer)
        _uiState.update { current ->
          if (current.gameResult !is GameResult.InProgress || current.currentTurn != current.humanPlayer) {
            current.copy(isHintLoading = false)
          } else {
            current.copy(
              isHintLoading = false,
              hintPosition = suggested,
              statusMessage = "Gợi ý: đánh tại ô ${suggested.toCoordinateLabel()}.",
            )
          }
        }
      }
  }

  private fun triggerAiTurn() {
    cancelAiJob()
    _uiState.update { it.copy(isAiThinking = true, hintPosition = null, statusMessage = null) }

    val snapshot = _uiState.value
    val startTime = System.currentTimeMillis()
    aiJob =
      viewModelScope.launch {
        val move =
          ai.chooseMove(
            board = snapshot.board,
            aiPlayer = snapshot.aiPlayer,
            difficulty = snapshot.gameDifficulty,
          )
        // Tạo cảm giác tự nhiên ngắn (~220ms) cho mức Dễ/Vừa để người chơi kịp nhìn thấy nước vừa đánh.
        val elapsed = System.currentTimeMillis() - startTime
        val minThinkMs = 240L
        if (elapsed < minThinkMs) {
          delay(minThinkMs - elapsed)
        }

        val current = _uiState.value
        if (current.gameResult !is GameResult.InProgress || current.currentTurn != current.aiPlayer) {
          _uiState.update { it.copy(isAiThinking = false) }
          return@launch
        }

        val safeMove =
          if (current.board.isEmpty(move)) {
            move
          } else {
            findFallbackEmptyCell(current.board) ?: move
          }

        val updatedBoard = current.board.withMove(safeMove, current.aiPlayer)
        val result = updatedBoard.checkResultAfterMove(safeMove)

        if (result !is GameResult.InProgress) {
          finishGame(updatedBoard, result)
        } else {
          _uiState.update {
            it.copy(
              board = updatedBoard,
              currentTurn = it.humanPlayer,
              isAiThinking = false,
              statusMessage = "Máy vừa đánh ô ${safeMove.toCoordinateLabel()}.",
            )
          }
        }
      }
  }

  private fun finishGame(finalBoard: CaroBoard, result: GameResult) {
    val state = _uiState.value
    val updatedStats =
      if (!matchRecorded) {
        matchRecorded = true
        when (result) {
          is GameResult.Win ->
            if (result.winner == state.humanPlayer) {
              statsRepository.recordWin(state.gameDifficulty)
            } else {
              statsRepository.recordLoss(state.gameDifficulty)
            }
          GameResult.Draw -> statsRepository.recordDraw(state.gameDifficulty)
          GameResult.InProgress -> state.statsByDifficulty
        }
      } else {
        state.statsByDifficulty
      }

    _uiState.update {
      it.copy(
        board = finalBoard,
        gameResult = result,
        isAiThinking = false,
        isHintLoading = false,
        hintPosition = null,
        hasActiveSession = false,
        showGameOverDialog = true,
        statsByDifficulty = updatedStats,
        statusMessage = null,
      )
    }
  }

  private fun findFallbackEmptyCell(board: CaroBoard): Position? {
    for (r in 0 until com.example.game.CaroRules.BOARD_SIZE) {
      for (c in 0 until com.example.game.CaroRules.BOARD_SIZE) {
        val pos = Position(r, c)
        if (board.isEmpty(pos)) return pos
      }
    }
    return null
  }

  private fun cancelAiJob() {
    aiJob?.cancel()
    aiJob = null
  }

  private fun cancelHintJob() {
    hintJob?.cancel()
    hintJob = null
  }

  private fun cancelBackgroundJobs() {
    cancelAiJob()
    cancelHintJob()
  }

  override fun onCleared() {
    cancelBackgroundJobs()
    super.onCleared()
  }

  class Factory(private val statsRepository: StatsRepository) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
      require(modelClass.isAssignableFrom(CaroViewModel::class.java)) {
        "Unknown ViewModel class: ${modelClass.name}"
      }
      return CaroViewModel(statsRepository = statsRepository) as T
    }
  }
}
