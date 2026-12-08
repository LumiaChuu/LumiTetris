package com.lumify.app.game

import kotlin.random.Random

enum class PieceType(val cellId: Int) {
    I(1), O(2), T(3), S(4), Z(5), J(6), L(7);

    companion object {
        val ALL: List<PieceType> = listOf(I, O, T, S, Z, J, L)
    }
}

enum class TetrisStatus {
    READY, PLAYING, PAUSED, GAME_OVER
}

data class ActivePiece(
    val type: PieceType,
    val rotation: Int,
    val x: Int,
    val y: Int,
)

const val BOARD_COLS = 10
const val BOARD_ROWS = 20

object Tetris {
    private val SHAPES: Map<PieceType, List<List<Int>>> = mapOf(
        PieceType.I to listOf(
            listOf(0, 0, 0, 0),
            listOf(1, 1, 1, 1),
            listOf(0, 0, 0, 0),
            listOf(0, 0, 0, 0),
        ),
        PieceType.O to listOf(
            listOf(0, 0, 0, 0),
            listOf(0, 1, 1, 0),
            listOf(0, 1, 1, 0),
            listOf(0, 0, 0, 0),
        ),
        PieceType.T to listOf(
            listOf(0, 1, 0, 0),
            listOf(1, 1, 1, 0),
            listOf(0, 0, 0, 0),
            listOf(0, 0, 0, 0),
        ),
        PieceType.S to listOf(
            listOf(0, 1, 1, 0),
            listOf(1, 1, 0, 0),
            listOf(0, 0, 0, 0),
            listOf(0, 0, 0, 0),
        ),
        PieceType.Z to listOf(
            listOf(1, 1, 0, 0),
            listOf(1, 0, 1, 0),
            listOf(0, 0, 0, 0),
            listOf(0, 0, 0, 0),
        ),
        PieceType.J to listOf(
            listOf(1, 0, 0, 0),
            listOf(1, 1, 1, 0),
            listOf(0, 0, 0, 0),
            listOf(0, 0, 0, 0),
        ),
        PieceType.L to listOf(
            listOf(0, 0, 1, 0),
            listOf(1, 1, 1, 0),
            listOf(0, 0, 0, 0),
            listOf(0, 0, 0, 0),
        ),
    )

    fun shape(type: PieceType, rotation: Int): List<List<Int>> {
        var matrix = SHAPES[type] ?: SHAPES[PieceType.I]!!
        var r = rotation.coerceAtLeast(0).coerceAtMost(3)
        repeat(r) { matrix = rotateClockwise(matrix) }
        return matrix
    }

    fun cells(type: PieceType, rotation: Int, x: Int, y: Int): List<Pair<Int, Int>> {
        val matrix = shape(type, rotation)
        val result = mutableListOf<Pair<Int, Int>>()
        for (row in matrix.indices) {
            for (col in matrix[row].indices) {
                if (matrix[row][col] != 0) {
                    result.add(Pair(y + row, x + col))
                }
            }
        }
        return result
    }

    fun dropIntervalMs(level: Int): Int {
        val lvl = level.coerceAtLeast(1)
        val speed = Math.pow(0.8 - (lvl - 1) * 0.007, (lvl - 1).toDouble()).toFloat() * 1000f
        return maxOf(40, speed.roundToInt())
    }

    private fun rotateClockwise(matrix: List<List<Int>>): List<List<Int>> {
        val n = matrix.size
        return List(n) { row -> List(n) { col -> matrix[n - 1 - col][row] } }
    }
}

class TetrisGame {

    var board: MutableList<List<Int>> = List(BOARD_ROWS) { List(BOARD_COLS) { 0 } }.toMutableList()
    var active: ActivePiece? = null
    var queue: MutableList<PieceType> = mutableListOf()
    var hold: PieceType? = null
    var canHold = true
    var score = 0
    var lines = 0
    var level = 1
    var status: TetrisStatus = TetrisStatus.READY

    private val rng = Random

    init {
        newGame()
    }

    fun newGame() {
        board = List(BOARD_ROWS) { List(BOARD_COLS) { 0 } }.toMutableList()
        queue = mutableListOf()
        hold = null
        canHold = true
        score = 0
        lines = 0
        level = 1
        status = TetrisStatus.PLAYING
        refillQueue()
        spawnNext()
    }

    fun tick() {
        if (!moveBy(0, 1)) {
            lockPiece()
        }
    }

    fun moveBy(dx: Int, dy: Int): Boolean {
        val piece = active ?: return false
        val candidate = ActivePiece(piece.type, piece.rotation, piece.x + dx, piece.y + dy)
        if (collides(candidate)) return false
        active = candidate
        return true
    }

    fun rotate(dir: Int) {
        val piece = active ?: return
        val newRotation = (piece.rotation + dir).coerceIn(0, 3)
        val kicks = listOf(0 to 0, -1 to 0, 1 to 0, 0 to -1, -2 to 0, 2 to 0)
        for ((dx, dy) in kicks) {
            val candidate = ActivePiece(piece.type, newRotation, piece.x + dx, piece.y + dy)
            if (!collides(candidate)) {
                active = candidate
                return
            }
        }
    }

    fun softDrop(): Boolean {
        if (moveBy(0, 1)) {
            score += 1
            return true
        }
        lockPiece()
        return false
    }

    fun hardDrop(): Int {
        var dist = 0
        while (moveBy(0, 1)) {
            dist++
        }
        score += dist * 2
        lockPiece()
        return dist
    }

    fun holdPiece() {
        val piece = active ?: return
        if (!canHold) return
        val heldType = hold
        hold = piece.type
        canHold = false
        if (heldType == null) {
            spawnNext()
        } else {
            val spawned = spawnPiece(heldType)
            if (spawned == null) {
                status = TetrisStatus.GAME_OVER
            } else {
                active = spawned
            }
        }
    }

    fun ghostY(): Int {
        val piece = active ?: return 0
        var y = piece.y
        while (true) {
            val candidate = ActivePiece(piece.type, piece.rotation, piece.x, y + 1)
            if (collides(candidate)) return y
            y++
        }
    }

    fun lockPiece() {
        val piece = active ?: return
        for ((row, col) in Tetris.cells(piece.type, piece.rotation, piece.x, piece.y)) {
            board[row][col] = piece.type.cellId
        }
        clearLines()
        canHold = true
        if (!spawnNext()) {
            status = TetrisStatus.GAME_OVER
        }
    }

    private fun clearLines() {
        val kept = board.filter { row -> row.any { it != 0 } }
        val cleared = BOARD_ROWS - kept.size
        if (cleared > 0) {
            board = (List(cleared) { List(BOARD_COLS) { 0 } } + kept).toMutableList()
            score += when (cleared) {
                1 -> 100
                2 -> 300
                3 -> 500
                4 -> 800
                else -> 0
            } * level
            lines += cleared
            level = lines / 10 + 1
        }
    }

    private fun collides(piece: ActivePiece): Boolean {
        for ((row, col) in Tetris.cells(piece.type, piece.rotation, piece.x, piece.y)) {
            if (row < 0 || row >= BOARD_ROWS || col < 0 || col >= BOARD_COLS) return true
            if (board[row][col] != 0) return true
        }
        return false
    }

    private fun refillQueue() {
        queue.clear()
        queue.addAll(PieceType.ALL.shuffled(rng))
    }

    private fun spawnNext(): Boolean {
        if (queue.isEmpty()) refillQueue()
        val type = queue.removeAt(0)
        val spawned = spawnPiece(type)
        if (spawned == null) {
            active = null
            return false
        }
        active = spawned
        return true
    }

    private fun spawnPiece(type: PieceType): ActivePiece? {
        val matrix = Tetris.shape(type, 0)
        var minRow = Int.MAX_VALUE
        var maxRow = Int.MIN_VALUE
        var minCol = Int.MAX_VALUE
        var maxCol = Int.MIN_VALUE
        for (row in matrix.indices) {
            for (col in matrix[row].indices) {
                if (matrix[row][col] != 0) {
                    minRow = minOf(minRow, row)
                    maxRow = maxOf(maxRow, row)
                    minCol = minOf(minCol, col)
                    maxCol = maxOf(maxCol, col)
                }
            }
        }
        val width = (maxCol - minCol + 1).coerceAtLeast(1)
        val height = (maxRow - minRow + 1).coerceAtLeast(1)
        val x = (BOARD_COLS - width) / 2
        val y = maxOf(0, (BOARD_ROWS - height) / 2)
        val candidate = ActivePiece(type, 0, x, y)
        return if (collides(candidate)) null else candidate
    }
}
