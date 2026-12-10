package com.example.games.baghbakri

import kotlin.math.abs

enum class PieceType {
    EMPTY,
    TIGER,
    GOAT
}

enum class PlayerSide {
    GOAT,
    TIGER
}

enum class BaghBakriMode {
    PASS_AND_PLAY,
    VS_AI
}

enum class GameWinner {
    TIGERS,
    GOATS
}

data class BoardMove(
    val from: Int?, // null for Phase 1 goat placement
    val to: Int,
    val capturedIndex: Int? = null
)

data class BaghBakriBoardState(
    val cells: List<PieceType> = initialCells(),
    val currentTurn: PlayerSide = PlayerSide.GOAT,
    val goatsToPlace: Int = TOTAL_GOATS,
    val goatsCaptured: Int = 0,
    val winner: GameWinner? = null
) {
    val isPlacementPhase: Boolean
        get() = goatsToPlace > 0

    companion object {
        const val GRID_SIZE = 5
        const val CELL_COUNT = GRID_SIZE * GRID_SIZE
        const val TOTAL_GOATS = 20
        const val CAPTURES_TO_WIN = 5

        fun initialCells(): List<PieceType> = List(CELL_COUNT) { index ->
            when (index) {
                0, 4, 20, 24 -> PieceType.TIGER
                else -> PieceType.EMPTY
            }
        }
    }
}

object BaghBakriEngine {

    private val orthogonalDirs = listOf(-1 to 0, 1 to 0, 0 to -1, 0 to 1)
    private val diagonalDirs = listOf(-1 to -1, -1 to 1, 1 to -1, 1 to 1)

    fun rowOf(index: Int): Int = index / BaghBakriBoardState.GRID_SIZE
    fun colOf(index: Int): Int = index % BaghBakriBoardState.GRID_SIZE
    fun indexOf(row: Int, col: Int): Int = row * BaghBakriBoardState.GRID_SIZE + col

    fun isInBounds(row: Int, col: Int): Boolean =
        row in 0 until BaghBakriBoardState.GRID_SIZE && col in 0 until BaghBakriBoardState.GRID_SIZE

    /**
     * In classic 5x5 Bagh-Chal / Bagh-Bakri, diagonal lines exist at all nodes where (row + col) is even.
     */
    fun hasDiagonalEdges(row: Int, col: Int): Boolean = (row + col) % 2 == 0

    fun getNeighbors(index: Int): List<Int> {
        val r = rowOf(index)
        val c = colOf(index)
        val dirs = if (hasDiagonalEdges(r, c)) orthogonalDirs + diagonalDirs else orthogonalDirs
        return buildList {
            for ((dr, dc) in dirs) {
                val nr = r + dr
                val nc = c + dc
                if (isInBounds(nr, nc)) {
                    add(indexOf(nr, nc))
                }
            }
        }
    }

    fun getValidMovesForPiece(state: BaghBakriBoardState, fromIndex: Int): List<BoardMove> {
        if (state.winner != null) return emptyList()
        val piece = state.cells.getOrNull(fromIndex) ?: return emptyList()

        return when (piece) {
            PieceType.GOAT -> {
                if (state.currentTurn != PlayerSide.GOAT || state.isPlacementPhase) {
                    emptyList()
                } else {
                    getNeighbors(fromIndex)
                        .filter { state.cells[it] == PieceType.EMPTY }
                        .map { target -> BoardMove(from = fromIndex, to = target) }
                }
            }

            PieceType.TIGER -> {
                if (state.currentTurn != PlayerSide.TIGER) {
                    emptyList()
                } else {
                    getTigerMovesFrom(state.cells, fromIndex)
                }
            }

            PieceType.EMPTY -> emptyList()
        }
    }

    fun getTigerMovesFrom(cells: List<PieceType>, fromIndex: Int): List<BoardMove> {
        val r = rowOf(fromIndex)
        val c = colOf(fromIndex)
        val dirs = if (hasDiagonalEdges(r, c)) orthogonalDirs + diagonalDirs else orthogonalDirs
        val moves = mutableListOf<BoardMove>()

        for ((dr, dc) in dirs) {
            val midR = r + dr
            val midC = c + dc
            if (!isInBounds(midR, midC)) continue
            val midIdx = indexOf(midR, midC)

            when (cells[midIdx]) {
                PieceType.EMPTY -> {
                    moves.add(BoardMove(from = fromIndex, to = midIdx))
                }

                PieceType.GOAT -> {
                    val landR = r + dr * 2
                    val landC = c + dc * 2
                    if (isInBounds(landR, landC)) {
                        val landIdx = indexOf(landR, landC)
                        if (cells[landIdx] == PieceType.EMPTY) {
                            moves.add(
                                BoardMove(
                                    from = fromIndex,
                                    to = landIdx,
                                    capturedIndex = midIdx
                                )
                            )
                        }
                    }
                }

                PieceType.TIGER -> Unit
            }
        }

        return moves
    }

    fun getAllLegalMoves(state: BaghBakriBoardState): List<BoardMove> {
        if (state.winner != null) return emptyList()
        return when (state.currentTurn) {
            PlayerSide.GOAT -> {
                if (state.isPlacementPhase) {
                    state.cells.indices
                        .filter { state.cells[it] == PieceType.EMPTY }
                        .map { idx -> BoardMove(from = null, to = idx) }
                } else {
                    state.cells.indices
                        .filter { state.cells[it] == PieceType.GOAT }
                        .flatMap { from -> getValidMovesForPiece(state, from) }
                }
            }

            PlayerSide.TIGER -> {
                state.cells.indices
                    .filter { state.cells[it] == PieceType.TIGER }
                    .flatMap { from -> getTigerMovesFrom(state.cells, from) }
            }
        }
    }

    fun countAllTigerMoves(cells: List<PieceType>): Int {
        var total = 0
        for (i in cells.indices) {
            if (cells[i] == PieceType.TIGER) {
                total += getTigerMovesFrom(cells, i).size
            }
        }
        return total
    }

    fun countAllGoatMoves(cells: List<PieceType>, goatsToPlace: Int): Int {
        if (goatsToPlace > 0) {
            return cells.count { it == PieceType.EMPTY }
        }
        var total = 0
        for (i in cells.indices) {
            if (cells[i] == PieceType.GOAT) {
                total += getNeighbors(i).count { cells[it] == PieceType.EMPTY }
            }
        }
        return total
    }

    fun applyMove(state: BaghBakriBoardState, move: BoardMove): BaghBakriBoardState {
        if (state.winner != null) return state

        val nextCells = state.cells.toMutableList()
        var nextGoatsToPlace = state.goatsToPlace
        var nextGoatsCaptured = state.goatsCaptured

        when (state.currentTurn) {
            PlayerSide.GOAT -> {
                if (move.from == null) {
                    if (!state.isPlacementPhase || nextCells[move.to] != PieceType.EMPTY) return state
                    nextCells[move.to] = PieceType.GOAT
                    nextGoatsToPlace -= 1
                } else {
                    if (state.isPlacementPhase) return state
                    if (nextCells[move.from] != PieceType.GOAT || nextCells[move.to] != PieceType.EMPTY) return state
                    nextCells[move.from] = PieceType.EMPTY
                    nextCells[move.to] = PieceType.GOAT
                }
            }

            PlayerSide.TIGER -> {
                val from = move.from ?: return state
                if (nextCells[from] != PieceType.TIGER || nextCells[move.to] != PieceType.EMPTY) return state
                nextCells[from] = PieceType.EMPTY
                nextCells[move.to] = PieceType.TIGER
                if (move.capturedIndex != null && nextCells[move.capturedIndex] == PieceType.GOAT) {
                    nextCells[move.capturedIndex] = PieceType.EMPTY
                    nextGoatsCaptured += 1
                }
            }
        }

        val nextTurn = if (state.currentTurn == PlayerSide.GOAT) PlayerSide.TIGER else PlayerSide.GOAT
        val winner = when {
            nextGoatsCaptured >= BaghBakriBoardState.CAPTURES_TO_WIN -> GameWinner.TIGERS
            countAllTigerMoves(nextCells) == 0 -> GameWinner.GOATS
            nextTurn == PlayerSide.GOAT && countAllGoatMoves(nextCells, nextGoatsToPlace) == 0 -> GameWinner.TIGERS
            else -> null
        }

        return BaghBakriBoardState(
            cells = nextCells,
            currentTurn = nextTurn,
            goatsToPlace = nextGoatsToPlace,
            goatsCaptured = nextGoatsCaptured,
            winner = winner
        )
    }

    /**
     * Smart rule-based AI for both Tiger and Goat sides.
     */
    fun chooseBestAiMove(state: BaghBakriBoardState): BoardMove? {
        val legalMoves = getAllLegalMoves(state)
        if (legalMoves.isEmpty()) return null

        return when (state.currentTurn) {
            PlayerSide.TIGER -> chooseBestTigerMove(state, legalMoves)
            PlayerSide.GOAT -> chooseBestGoatMove(state, legalMoves)
        }
    }

    private fun chooseBestTigerMove(
        state: BaghBakriBoardState,
        legalMoves: List<BoardMove>
    ): BoardMove {
        var bestScore = Int.MIN_VALUE
        val bestMoves = mutableListOf<BoardMove>()

        for (move in legalMoves) {
            val after = applyMove(state, move)
            var score = 0

            if (after.winner == GameWinner.TIGERS) {
                score += 100_000
            }
            if (move.capturedIndex != null) {
                score += 4_500
            }

            val tigerMobility = countAllTigerMoves(after.cells)
            score += tigerMobility * 35

            // Count follow-up capture threats across all tigers
            val followUpCaptures = after.cells.indices
                .filter { after.cells[it] == PieceType.TIGER }
                .sumOf { idx -> getTigerMovesFrom(after.cells, idx).count { it.capturedIndex != null } }
            score += followUpCaptures * 180

            // Favor high-connectivity diagonal hubs and central squares
            val toR = rowOf(move.to)
            val toC = colOf(move.to)
            if (hasDiagonalEdges(toR, toC)) score += 60
            val distFromCenter = abs(toR - 2) + abs(toC - 2)
            score += (4 - distFromCenter) * 28

            // Penalize tigers that become completely immobilized
            val immobilizedTigers = after.cells.indices
                .count { after.cells[it] == PieceType.TIGER && getTigerMovesFrom(after.cells, it).isEmpty() }
            score -= immobilizedTigers * 420

            if (score > bestScore) {
                bestScore = score
                bestMoves.clear()
                bestMoves.add(move)
            } else if (score == bestScore) {
                bestMoves.add(move)
            }
        }

        return bestMoves.random()
    }

    private fun chooseBestGoatMove(
        state: BaghBakriBoardState,
        legalMoves: List<BoardMove>
    ): BoardMove {
        val currentThreatenedCaptures = countAvailableTigerCaptures(state.cells)
        val currentTigerMobility = countAllTigerMoves(state.cells)

        var bestScore = Int.MIN_VALUE
        val bestMoves = mutableListOf<BoardMove>()

        for (move in legalMoves) {
            val after = applyMove(state, move)
            var score = 0

            if (after.winner == GameWinner.GOATS) {
                score += 100_000
            }

            val nextThreatenedCaptures = countAvailableTigerCaptures(after.cells)
            val nextTigerMobility = countAllTigerMoves(after.cells)

            // Crucial: strongly avoid exposing goats to capture; reward blocking existing capture threats
            score -= nextThreatenedCaptures * 2_200
            if (nextThreatenedCaptures < currentThreatenedCaptures) {
                score += (currentThreatenedCaptures - nextThreatenedCaptures) * 1_600
            }

            // Reward reducing tiger mobility & trapping tigers
            score += (currentTigerMobility - nextTigerMobility) * 140
            val trappedTigers = after.cells.indices
                .count { after.cells[it] == PieceType.TIGER && getTigerMovesFrom(after.cells, it).isEmpty() }
            score += trappedTigers * 650

            // Favor safe edges/corners early during placement & friendly neighbors
            val toR = rowOf(move.to)
            val toC = colOf(move.to)
            val isEdge = toR == 0 || toR == 4 || toC == 0 || toC == 4
            if (state.isPlacementPhase && isEdge) {
                score += 95
            }
            val friendlyNeighbors = getNeighbors(move.to).count { after.cells[it] == PieceType.GOAT }
            score += friendlyNeighbors * 35

            if (score > bestScore) {
                bestScore = score
                bestMoves.clear()
                bestMoves.add(move)
            } else if (score == bestScore) {
                bestMoves.add(move)
            }
        }

        return bestMoves.random()
    }

    private fun countAvailableTigerCaptures(cells: List<PieceType>): Int {
        var captures = 0
        for (i in cells.indices) {
            if (cells[i] == PieceType.TIGER) {
                captures += getTigerMovesFrom(cells, i).count { it.capturedIndex != null }
            }
        }
        return captures
    }
}
