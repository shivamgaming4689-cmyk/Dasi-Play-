package com.example.games.baghbakri

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.hypot
import kotlin.math.roundToInt

private val TerracottaCenter = Color(0xFFA94D28)
private val TerracottaMid = Color(0xFF87371A)
private val TerracottaEdge = Color(0xFF62240E)
private val ClayRimGold = Color(0xFFE3A857)
private val ChalkWhite = Color(0xFFFFF8EE)
private val ChalkDustGlow = Color(0x44FFF8EE)
private val ValidMoveGreen = Color(0xFF2EE56B)
private val ValidMoveGreenAura = Color(0x662EE56B)
private val CaptureRingGold = Color(0xFFFFD166)
private val TigerMedallionStart = Color(0xFFFFB703)
private val TigerMedallionEnd = Color(0xFFD62828)
private val GoatMedallionStart = Color(0xFFFFFDF7)
private val GoatMedallionEnd = Color(0xFFCEEBD6)
private val GoatRimGreen = Color(0xFF1F7A4D)

private data class MudSpeckle(val xFrac: Float, val yFrac: Float, val radiusDp: Float, val alpha: Float)

@Composable
fun BaghBakriBoardCanvas(
    board: BaghBakriBoardState,
    selectedIndex: Int?,
    validMoves: List<BoardMove>,
    lastMoveFrom: Int?,
    lastMoveTo: Int?,
    showPlacementHints: Boolean,
    onNodeTapped: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val validTargetsMap = remember(validMoves) {
        validMoves.associateBy { it.to }
    }

    val pulseTransition = rememberInfiniteTransition(label = "bb_board_pulse")
    val glowPulse by pulseTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.18f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 850, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bb_valid_dot_pulse"
    )

    // Deterministic organic terracotta floor speckles
    val speckles = remember {
        List(48) { i ->
            val seed1 = ((i * 37 + 13) % 97) / 97f
            val seed2 = ((i * 61 + 29) % 89) / 89f
            MudSpeckle(
                xFrac = seed1,
                yFrac = seed2,
                radiusDp = 1.2f + (i % 3) * 0.7f,
                alpha = if (i % 2 == 0) 0.08f else 0.05f
            )
        }
    }

    Surface(
        shape = RoundedCornerShape(26.dp),
        shadowElevation = 10.dp,
        border = BorderStroke(3.dp, ClayRimGold),
        color = TerracottaEdge,
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .testTag("bagh_bakri_board")
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(23.dp))
                .pointerInput(board, selectedIndex, validMoves, showPlacementHints) {
                    detectTapGestures { tapOffset ->
                        val paddingPx = size.width * BOARD_PADDING_FRACTION
                        val gridSpan = size.width - (paddingPx * 2f)
                        val stepPx = gridSpan / 4f
                        val hitRadiusPx = stepPx * 0.46f

                        var closestIndex = -1
                        var bestDist = Float.MAX_VALUE

                        for (idx in 0 until BaghBakriBoardState.CELL_COUNT) {
                            val r = BaghBakriEngine.rowOf(idx)
                            val c = BaghBakriEngine.colOf(idx)
                            val nodeX = paddingPx + c * stepPx
                            val nodeY = paddingPx + r * stepPx
                            val dist = hypot(tapOffset.x - nodeX, tapOffset.y - nodeY)
                            if (dist < bestDist && dist <= hitRadiusPx) {
                                bestDist = dist
                                closestIndex = idx
                            }
                        }

                        if (closestIndex != -1) {
                            onNodeTapped(closestIndex)
                        }
                    }
                }
        ) {
            val boardWidthPx = constraints.maxWidth.toFloat()
            val paddingPx = boardWidthPx * BOARD_PADDING_FRACTION
            val gridSpanPx = boardWidthPx - paddingPx * 2f
            val stepPx = gridSpanPx / 4f
            val tokenSizeDp = (maxWidth * 0.145f).coerceIn(38.dp, 58.dp)

            // Terracotta mud floor + chalk lines + glowing valid move dots
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val pad = w * BOARD_PADDING_FRACTION
                val span = w - pad * 2f
                val step = span / 4f

                // 1. Warm terracotta mud floor radial gradient
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(TerracottaCenter, TerracottaMid, TerracottaEdge),
                        center = Offset(w * 0.48f, h * 0.45f),
                        radius = w * 0.78f
                    )
                )

                // 2. Subtle clay floor texture speckles & outer folk chalk frame
                speckles.forEach { s ->
                    drawCircle(
                        color = if (s.alpha > 0.06f) Color.Black.copy(alpha = s.alpha) else ChalkWhite.copy(alpha = s.alpha),
                        radius = s.radiusDp.dp.toPx(),
                        center = Offset(w * s.xFrac, h * s.yFrac)
                    )
                }

                // Decorative thin chalk border around the mud floor
                val frameInset = pad * 0.36f
                drawRoundRect(
                    color = ChalkWhite.copy(alpha = 0.28f),
                    topLeft = Offset(frameInset, frameInset),
                    size = androidx.compose.ui.geometry.Size(w - frameInset * 2, h - frameInset * 2),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(16.dp.toPx(), 16.dp.toPx()),
                    style = Stroke(width = 1.5.dp.toPx())
                )

                fun nodeOffset(r: Int, c: Int): Offset = Offset(pad + c * step, pad + r * step)

                fun drawChalkLine(start: Offset, end: Offset) {
                    // Powdery chalk under-glow
                    drawLine(
                        color = ChalkDustGlow,
                        start = start,
                        end = end,
                        strokeWidth = 6.5.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                    // Crisp white chalk stroke
                    drawLine(
                        color = ChalkWhite.copy(alpha = 0.9f),
                        start = start,
                        end = end,
                        strokeWidth = 2.6.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }

                // 3. Horizontal and vertical 5x5 chalk lines
                for (i in 0..4) {
                    drawChalkLine(nodeOffset(i, 0), nodeOffset(i, 4))
                    drawChalkLine(nodeOffset(0, i), nodeOffset(4, i))
                }

                // 4. Classic Bagh-Bakri diagonal lines: two main diagonals + inner diamond
                drawChalkLine(nodeOffset(0, 0), nodeOffset(4, 4))
                drawChalkLine(nodeOffset(0, 4), nodeOffset(4, 0))
                drawChalkLine(nodeOffset(0, 2), nodeOffset(2, 4))
                drawChalkLine(nodeOffset(2, 4), nodeOffset(4, 2))
                drawChalkLine(nodeOffset(4, 2), nodeOffset(2, 0))
                drawChalkLine(nodeOffset(2, 0), nodeOffset(0, 2))

                // 5. Intersection chalk dots, last-move highlight, and glowing green valid move dots
                for (idx in 0 until BaghBakriBoardState.CELL_COUNT) {
                    val r = BaghBakriEngine.rowOf(idx)
                    val c = BaghBakriEngine.colOf(idx)
                    val center = nodeOffset(r, c)

                    // Base chalk intersection bead
                    drawCircle(
                        color = ChalkWhite.copy(alpha = 0.88f),
                        radius = 4.2.dp.toPx(),
                        center = center
                    )

                    // Subtle highlight for last move origin/destination
                    if (idx == lastMoveFrom || idx == lastMoveTo) {
                        drawCircle(
                            color = CaptureRingGold.copy(alpha = 0.35f),
                            radius = 19.dp.toPx(),
                            center = center,
                            style = Stroke(width = 2.dp.toPx())
                        )
                    }

                    // Glowing green dot for valid move/capture targets of selected piece
                    val validMove = validTargetsMap[idx]
                    if (validMove != null) {
                        val auraRadius = 15.dp.toPx() * glowPulse
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(ValidMoveGreenAura, Color.Transparent),
                                center = center,
                                radius = auraRadius
                            ),
                            radius = auraRadius,
                            center = center
                        )
                        if (validMove.capturedIndex != null) {
                            drawCircle(
                                color = CaptureRingGold,
                                radius = 11.5.dp.toPx(),
                                center = center,
                                style = Stroke(width = 2.2.dp.toPx())
                            )
                        }
                        drawCircle(
                            color = ValidMoveGreen,
                            radius = 7.8.dp.toPx(),
                            center = center
                        )
                        drawCircle(
                            color = Color.White.copy(alpha = 0.85f),
                            radius = 2.6.dp.toPx(),
                            center = Offset(center.x - 2.dp.toPx(), center.y - 2.dp.toPx())
                        )
                    } else if (showPlacementHints && board.cells[idx] == PieceType.EMPTY) {
                        // Gentle glowing green placement guide dots during Phase 1 Goat placement
                        drawCircle(
                            color = ValidMoveGreen.copy(alpha = 0.26f),
                            radius = 9.5.dp.toPx() * (0.94f + (glowPulse - 0.85f) * 0.25f),
                            center = center
                        )
                        drawCircle(
                            color = ValidMoveGreen.copy(alpha = 0.82f),
                            radius = 4.8.dp.toPx(),
                            center = center
                        )
                    }
                }
            }

            // Crisp 🐅 & 🐐 token medallions positioned directly over occupied nodes
            for (idx in 0 until BaghBakriBoardState.CELL_COUNT) {
                val piece = board.cells[idx]
                if (piece == PieceType.EMPTY) continue

                val r = BaghBakriEngine.rowOf(idx)
                val c = BaghBakriEngine.colOf(idx)
                val nodeXPx = paddingPx + c * stepPx
                val nodeYPx = paddingPx + r * stepPx
                val isSelected = selectedIndex == idx
                val tokenPx = with(androidx.compose.ui.platform.LocalDensity.current) {
                    tokenSizeDp.toPx()
                }

                PieceTokenMedallion(
                    piece = piece,
                    isSelected = isSelected,
                    pulseScale = if (isSelected) glowPulse else 1f,
                    modifier = Modifier
                        .offset {
                            IntOffset(
                                x = (nodeXPx - tokenPx / 2f).roundToInt(),
                                y = (nodeYPx - tokenPx / 2f).roundToInt()
                            )
                        }
                        .size(tokenSizeDp)
                )
            }
        }
    }
}

@Composable
private fun PieceTokenMedallion(
    piece: PieceType,
    isSelected: Boolean,
    pulseScale: Float,
    modifier: Modifier = Modifier
) {
    val isTiger = piece == PieceType.TIGER
    val emoji = if (isTiger) "🐅" else "🐐"
    val pieceDesc = if (isTiger) "Tiger piece" else "Goat piece"
    val bgBrush = if (isTiger) {
        Brush.radialGradient(colors = listOf(TigerMedallionStart, TigerMedallionEnd))
    } else {
        Brush.radialGradient(colors = listOf(GoatMedallionStart, GoatMedallionEnd))
    }
    val rimColor = when {
        isSelected -> ValidMoveGreen
        isTiger -> CaptureRingGold
        else -> GoatRimGreen
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .semantics { contentDescription = pieceDesc }
    ) {
        if (isSelected) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
                    .background(ValidMoveGreen.copy(alpha = 0.34f))
                    .border(2.5.dp, ValidMoveGreen, CircleShape)
            )
        }

        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxSize(if (isSelected) 0.86f * (0.96f + (pulseScale - 0.85f) * 0.12f) else 0.88f)
                .shadow(elevation = if (isSelected) 9.dp else 5.dp, shape = CircleShape)
                .clip(CircleShape)
                .background(bgBrush)
                .border(
                    width = if (isSelected) 2.5.dp else 2.dp,
                    color = rimColor,
                    shape = CircleShape
                )
        ) {
            Text(
                text = emoji,
                fontSize = if (isTiger) 21.sp else 20.sp
            )
        }
    }
}

private const val BOARD_PADDING_FRACTION = 0.115f
