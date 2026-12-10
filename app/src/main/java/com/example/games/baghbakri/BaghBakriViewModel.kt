package com.example.games.baghbakri

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class BaghBakriUiState(
    val mode: BaghBakriMode? = null, // null shows Start Mode Selection overlay
    val humanSideInAiMode: PlayerSide = PlayerSide.GOAT,
    val board: BaghBakriBoardState = BaghBakriBoardState(),
    val selectedIndex: Int? = null,
    val validMovesForSelection: List<BoardMove> = emptyList(),
    val lastMoveFrom: Int? = null,
    val lastMoveTo: Int? = null,
    val isAiThinking: Boolean = false,
    val isSoundEnabled: Boolean = true,
    val showRulesDialog: Boolean = false
)

class BaghBakriViewModel : ViewModel() {

    private val soundEngine = BaghBakriSoundEngine()
    private val _uiState = MutableStateFlow(BaghBakriUiState())
    val uiState: StateFlow<BaghBakriUiState> = _uiState.asStateFlow()

    private var aiJob: Job? = null

    fun selectHumanSideForAi(side: PlayerSide) {
        _uiState.update { it.copy(humanSideInAiMode = side) }
    }

    fun startGame(mode: BaghBakriMode) {
        aiJob?.cancel()
        val chosenSide = _uiState.value.humanSideInAiMode
        val freshBoard = BaghBakriBoardState()

        _uiState.update { current ->
            current.copy(
                mode = mode,
                board = freshBoard,
                selectedIndex = null,
                validMovesForSelection = emptyList(),
                lastMoveFrom = null,
                lastMoveTo = null,
                isAiThinking = false
            )
        }

        if (mode == BaghBakriMode.VS_AI && chosenSide == PlayerSide.TIGER) {
            // Goats move first, so AI Goat makes the opening placement
            scheduleAiMove()
        }
    }

    fun openModePicker() {
        aiJob?.cancel()
        _uiState.update { current ->
            current.copy(
                mode = null,
                selectedIndex = null,
                validMovesForSelection = emptyList(),
                isAiThinking = false
            )
        }
    }

    fun restartGame() {
        val currentMode = _uiState.value.mode ?: return
        startGame(currentMode)
    }

    fun toggleSound() {
        _uiState.update { it.copy(isSoundEnabled = !it.isSoundEnabled) }
    }

    fun openRulesDialog() {
        _uiState.update { it.copy(showRulesDialog = true) }
    }

    fun dismissRulesDialog() {
        _uiState.update { it.copy(showRulesDialog = false) }
    }

    fun onNodeTapped(index: Int) {
        val state = _uiState.value
        val mode = state.mode ?: return
        val board = state.board
        if (board.winner != null || state.isAiThinking) return
        if (mode == BaghBakriMode.VS_AI && board.currentTurn != state.humanSideInAiMode) return

        val tappedPiece = board.cells.getOrNull(index) ?: return

        // Phase 1 Goat Placement: tap any empty intersection to place a Goat
        if (board.currentTurn == PlayerSide.GOAT && board.isPlacementPhase) {
            if (tappedPiece == PieceType.EMPTY) {
                executeMove(BoardMove(from = null, to = index))
            }
            return
        }

        // Check if user tapped a valid destination for the currently selected piece
        val matchingMove = state.validMovesForSelection.find { it.to == index }
        if (matchingMove != null) {
            executeMove(matchingMove)
            return
        }

        // Otherwise select/deselect one of the active side's pieces
        val isOwnPiece = (board.currentTurn == PlayerSide.TIGER && tappedPiece == PieceType.TIGER) ||
            (board.currentTurn == PlayerSide.GOAT && tappedPiece == PieceType.GOAT)

        if (isOwnPiece) {
            if (state.selectedIndex == index) {
                _uiState.update {
                    it.copy(selectedIndex = null, validMovesForSelection = emptyList())
                }
            } else {
                val moves = BaghBakriEngine.getValidMovesForPiece(board, index)
                _uiState.update {
                    it.copy(selectedIndex = index, validMovesForSelection = moves)
                }
            }
        } else {
            _uiState.update {
                it.copy(selectedIndex = null, validMovesForSelection = emptyList())
            }
        }
    }

    private fun executeMove(move: BoardMove) {
        val current = _uiState.value
        val nextBoard = BaghBakriEngine.applyMove(current.board, move)
        if (nextBoard == current.board) return

        if (current.isSoundEnabled) {
            when {
                nextBoard.winner != null -> soundEngine.playWinChime()
                move.capturedIndex != null -> soundEngine.playCaptureSound()
                else -> soundEngine.playMoveTap()
            }
        }

        _uiState.update {
            it.copy(
                board = nextBoard,
                selectedIndex = null,
                validMovesForSelection = emptyList(),
                lastMoveFrom = move.from,
                lastMoveTo = move.to,
                isAiThinking = false
            )
        }

        if (
            nextBoard.winner == null &&
            current.mode == BaghBakriMode.VS_AI &&
            nextBoard.currentTurn != current.humanSideInAiMode
        ) {
            scheduleAiMove()
        }
    }

    private fun scheduleAiMove() {
        aiJob?.cancel()
        aiJob = viewModelScope.launch {
            _uiState.update { it.copy(isAiThinking = true) }
            delay(500L)
            val snapshot = _uiState.value
            if (snapshot.mode != BaghBakriMode.VS_AI || snapshot.board.winner != null) {
                _uiState.update { it.copy(isAiThinking = false) }
                return@launch
            }
            val aiMove = BaghBakriEngine.chooseBestAiMove(snapshot.board)
            if (aiMove != null) {
                executeMove(aiMove)
            } else {
                _uiState.update { it.copy(isAiThinking = false) }
            }
        }
    }
}
