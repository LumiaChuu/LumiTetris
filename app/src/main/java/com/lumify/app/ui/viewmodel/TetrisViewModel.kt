package com.lumify.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lumify.app.game.ActivePiece
import com.lumify.app.game.PieceType
import com.lumify.app.game.Tetris
import com.lumify.app.game.TetrisGame
import com.lumify.app.game.TetrisStatus
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class TetrisUiState(
    val board: List<List<Int>>,
    val active: ActivePiece?,
    val ghostY: Int,
    val next: List<PieceType>,
    val hold: PieceType?,
    val canHold: Boolean,
    val score: Int,
    val lines: Int,
    val level: Int,
    val status: TetrisStatus,
)

class TetrisViewModel : ViewModel() {

    private val game = TetrisGame()

    private val _state = MutableStateFlow(gameToUiState())
    val state: StateFlow<TetrisUiState> = _state.asStateFlow()

    private var loopJob: Job? = null

    init {
        startLoop()
    }

    private fun gameToUiState(): TetrisUiState {
        val g = game
        return TetrisUiState(
            board = g.board,
            active = g.active,
            ghostY = g.active?.let { g.ghostY() } ?: 0,
            next = g.queue.take(3).toList(),
            hold = g.hold,
            canHold = g.canHold,
            score = g.score,
            lines = g.lines,
            level = g.level,
            status = g.status,
        )
    }

    private fun startLoop() {
        loopJob?.cancel()
        loopJob = viewModelScope.launch {
            while (true) {
                delay(Tetris.dropIntervalMs(game.level))
                if (game.status != TetrisStatus.PLAYING) break
                game.tick()
                _state.value = gameToUiState()
                if (game.status != TetrisStatus.PLAYING) break
            }
        }
    }

    private fun stopLoop() {
        loopJob?.cancel()
        loopJob = null
    }

    fun moveBy(dx: Int, dy: Int) {
        game.moveBy(dx, dy)
        _state.value = gameToUiState()
    }

    fun rotate(dir: Int) {
        game.rotate(dir)
        _state.value = gameToUiState()
    }

    fun softDrop() {
        game.softDrop()
        _state.value = gameToUiState()
    }

    fun hardDrop() {
        game.hardDrop()
        _state.value = gameToUiState()
    }

    fun holdPiece() {
        game.holdPiece()
        _state.value = gameToUiState()
    }

    fun togglePause() {
        when (game.status) {
            TetrisStatus.PLAYING -> {
                game.status = TetrisStatus.PAUSED
                stopLoop()
            }
            TetrisStatus.PAUSED -> {
                game.status = TetrisStatus.PLAYING
                startLoop()
            }
            else -> {
            }
        }
        _state.value = gameToUiState()
    }

    fun restart() {
        game.newGame()
        startLoop()
        _state.value = gameToUiState()
    }
}
