package com.lumify.app.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.matchParentSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lumify.app.game.Board_COLS
import com.lumify.app.game.Board_ROWS
import com.lumify.app.game.PieceType
import com.lumify.app.game.Tetris
import com.lumify.app.game.TetrisStatus
import com.lumify.app.ui.viewmodel.TetrisUiState
import com.lumify.app.ui.viewmodel.TetrisViewModel

@Composable
fun TetrisScreen(viewModel: TetrisViewModel = viewModel()) {
    val state by viewModel.state.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0.05f, 0.06f, 0.12f))
            .padding(12.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            StatCard(label = "Skor", value = state.score.toString())
            StatCard(label = "Level", value = state.level.toString())
            StatCard(label = "Baris", value = state.lines.toString())
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.Top,
        ) {
            HoldPanel(
                hold = state.hold,
                enabled = state.canHold && state.status == TetrisStatus.PLAYING,
                onHold = { viewModel.holdPiece() },
            )
            Spacer(modifier = Modifier.width(8.dp))
            Box(modifier = Modifier.size(width = 260.dp, height = 520.dp)) {
                BoardCanvas(state = state, modifier = Modifier.fillMaxSize())
                if (state.status != TetrisStatus.PLAYING) {
                    Box(
                        modifier = Modifier.matchParentSize().background(Color(0.0f, 0.0f, 0.0f, 0.7f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = when (state.status) {
                                    TetrisStatus.READY -> "TETRIS"
                                    TetrisStatus.PAUSED -> "JEDA"
                                    TetrisStatus.GAME_OVER -> "GAME OVER"
                                    TetrisStatus.PLAYING -> "TETRIS"
                                },
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color(0.95f, 0.95f, 0.97f),
                            )
                            if (state.status == TetrisStatus.GAME_OVER) {
                                Text(
                                    text = "Skor: ${state.score}",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = Color(0.95f, 0.95f, 0.97f),
                                )
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            NextPanel(next = state.next)
        }

        Spacer(modifier = Modifier.height(12.dp))

        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ControlButton(
                    label = "HOLD",
                    enabled = state.canHold && state.status == TetrisStatus.PLAYING,
                    onClick = { viewModel.holdPiece() },
                    modifier = Modifier.weight(1f),
                )
                ControlButton(
                    label = "ROT -",
                    enabled = state.status == TetrisStatus.PLAYING,
                    onClick = { viewModel.rotate(-1) },
                    modifier = Modifier.weight(1f),
                )
                ControlButton(
                    label = "ROT +",
                    enabled = state.status == TetrisStatus.PLAYING,
                    onClick = { viewModel.rotate(1) },
                    modifier = Modifier.weight(1f),
                )
                ControlButton(
                    label = "DROP",
                    enabled = state.status == TetrisStatus.PLAYING,
                    onClick = { viewModel.hardDrop() },
                    modifier = Modifier.weight(1f),
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ControlButton(
                    label = "LEFT",
                    enabled = state.status == TetrisStatus.PLAYING,
                    onClick = { viewModel.moveBy(-1, 0) },
                    modifier = Modifier.weight(1f),
                )
                ControlButton(
                    label = "DOWN",
                    enabled = state.status == TetrisStatus.PLAYING,
                    onClick = { viewModel.softDrop() },
                    modifier = Modifier.weight(1f),
                )
                ControlButton(
                    label = "RIGHT",
                    enabled = state.status == TetrisStatus.PLAYING,
                    onClick = { viewModel.moveBy(1, 0) },
                    modifier = Modifier.weight(1f),
                )
                ControlButton(
                    label = if (state.status == TetrisStatus.PAUSED) "RESUME" else "PAUSE",
                    enabled = state.status == TetrisStatus.PLAYING || state.status == TetrisStatus.PAUSED,
                    onClick = { viewModel.togglePause() },
                    modifier = Modifier.weight(1f),
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ControlButton(
                    label = "RESTART",
                    enabled = true,
                    onClick = { viewModel.restart() },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun StatCard(label: String, value: String) {
    Column(
        modifier = Modifier
            .background(Color(0.10f, 0.13f, 0.24f), RoundedCornerShape(8.dp))
            .padding(horizontal = 14.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color(0.72f, 0.76f, 0.88f),
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            color = Color(0.95f, 0.95f, 0.97f),
        )
    }
}

@Composable
private fun HoldPanel(
    hold: PieceType?,
    enabled: Boolean,
    onHold: () -> Unit,
) {
    Column(
        modifier = Modifier
            .background(Color(0.10f, 0.13f, 0.24f), RoundedCornerShape(8.dp))
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = "HOLD",
            style = MaterialTheme.typography.titleSmall,
            color = Color(0.72f, 0.76f, 0.88f),
        )
        Spacer(modifier = Modifier.height(6.dp))
        if (hold != null) {
            PiecePreview(piece = hold)
        }
        Spacer(modifier = Modifier.height(8.dp))
        Button(
            onClick = onHold,
            enabled = enabled,
            modifier = Modifier.width(64.dp),
        ) {
            Text(text = "Hold", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
private fun NextPanel(next: List<PieceType>) {
    Column(
        modifier = Modifier
            .background(Color(0.10f, 0.13f, 0.24f), RoundedCornerShape(8.dp))
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = "NEXT",
            style = MaterialTheme.typography.titleSmall,
            color = Color(0.72f, 0.76f, 0.88f),
        )
        Spacer(modifier = Modifier.height(6.dp))
        next.take(3).forEach { type ->
            PiecePreview(piece = type)
            Spacer(modifier = Modifier.height(6.dp))
        }
    }
}

@Composable
private fun PiecePreview(piece: PieceType) {
    val matrix = Tetris.shape(piece, 0)
    Column {
        repeat(4) { row ->
            Row {
                repeat(4) { col ->
                    Box(
                        modifier = Modifier
                            .size(width = 16.dp, height = 16.dp)
                            .background(
                                color = colorForCell(matrix[row][col]),
                                shape = RoundedCornerShape(3.dp),
                            ),
                    )
                }
            }
        }
    }
}

@Composable
private fun ControlButton(
    label: String,
    onClick: () -> Unit,
    enabled: Boolean = true,
    modifier: Modifier = Modifier,
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp),
    ) {
        Text(text = label, style = MaterialTheme.typography.labelMedium)
    }
}

@Composable
private fun BoardCanvas(
    state: TetrisUiState,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val cellW = size.width / BOARD_COLS.toFloat()
        val cellH = size.height / BOARD_ROWS.toFloat()

        drawRect(
            color = Color(0.06f, 0.08f, 0.16f),
            topLeft = Offset(0f, 0f),
            size = size,
        )

        state.board.forEachIndexed { row, boardRow ->
            boardRow.forEachIndexed { col, cell ->
                if (cell != 0) {
                    drawRect(
                        color = colorForCell(cell),
                        topLeft = Offset(col * cellW, row * cellH),
                        size = Size(cellW, cellH),
                    )
                }
            }
        }

        state.active?.let { piece ->
            val ghostCells = Tetris.cells(piece.type, piece.rotation, piece.x, state.ghostY)
            ghostCells.forEach { cell ->
                val row = cell.first
                val col = cell.second
                if (state.board[row][col] == 0) {
                    drawRect(
                        color = colorForCell(piece.type).copy(alpha = 0.2f),
                        topLeft = Offset(col * cellW, row * cellH),
                        size = Size(cellW, cellH),
                    )
                }
            }
            Tetris.cells(piece.type, piece.rotation, piece.x, piece.y).forEach { cell ->
                val row = cell.first
                val col = cell.second
                drawRect(
                    color = colorForCell(piece.type),
                    topLeft = Offset(col * cellW, row * cellH),
                    size = Size(cellW, cellH),
                )
            }
        }
    }
}

private fun colorForCell(cell: Int): Color {
    return when (cell) {
        1 -> Color(0.13f, 0.83f, 0.93f)
        2 -> Color(1.0f, 0.82f, 0.40f)
        3 -> Color(0.72f, 0.53f, 1.0f)
        4 -> Color(0.41f, 0.94f, 0.68f)
        5 -> Color(1.0f, 0.32f, 0.32f)
        6 -> Color(0.56f, 0.79f, 0.98f)
        7 -> Color(1.0f, 0.54f, 0.40f)
        else -> Color(0f, 0f, 0f)
    }
}
