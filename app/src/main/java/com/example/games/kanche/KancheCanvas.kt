package com.example.games.kanche

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

private val MudCenter = Color(0xFFC58B55)
private val MudMid = Color(0xFFA66B3B)
private val MudEdge = Color(0xFF7D4A24)
private val MudBorderRim = Color(0xFFE2B070)
private val ChalkLineColor = Color(0xFFFFF9F0)
private val ChalkGlowColor = Color(0x40FFF9F0)
private val PowerLowGreen = Color(0xFF2EE56B)
private val PowerMidGold = Color(0xFFFFD166)
private val PowerHighRed = Color(0xFFE63946)

private data class SandGrain(val x: Float, val y: Float, val r: Float, val isLight: Boolean)

@Composable
fun KancheCanvas(
    marbles: List<Marble>,
    bursts: List<KnockoutBurst>,
    canAim: Boolean,
    strikerOnBaseline: Boolean,
    onMoveStrikerBaseline: (Float) -> Unit,
    onShoot: (pullDx: Float, pullDy: Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val latestMarbles by rememberUpdatedState(marbles)
    val latestCanAim by rememberUpdatedState(canAim)
    val latestOnBaseline by rememberUpdatedState(strikerOnBaseline)
    val latestOnShoot by rememberUpdatedState(onShoot)
    val latestMoveBaseline by rememberUpdatedState(onMoveStrikerBaseline)

    var isDraggingStriker by remember { mutableStateOf(false) }
    var dragFingerWorld by remember { mutableStateOf(Offset.Zero) }

    // Deterministic earthy mud/sand grain texture
    val grains = remember {
        List(110) { i ->
            val sx = ((i * 83 + 17) % 997) / 997f * KancheConstants.WORLD_WIDTH
            val sy = ((i * 127 + 41) % 991) / 991f * KancheConstants.WORLD_HEIGHT
            val r = 1.6f + (i % 4) * 1.1f
            SandGrain(sx, sy, r, isLight = i % 3 == 0)
        }
    }

    Surface(
        shape = RoundedCornerShape(24.dp),
        shadowElevation = 10.dp,
        border = BorderStroke(3.dp, MudBorderRim),
        color = MudEdge,
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(KancheConstants.WORLD_WIDTH / KancheConstants.WORLD_HEIGHT)
            .testTag("kanche_canvas")
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(21.dp))
                .pointerInput(Unit) {
                    detectTapGestures { tapPx ->
                        if (!latestCanAim || !latestOnBaseline) return@detectTapGestures
                        val scale = size.width / KancheConstants.WORLD_WIDTH
                        val wx = tapPx.x / scale
                        val wy = tapPx.y / scale
                        if (kotlin.math.abs(wy - KancheConstants.SHOOTER_LINE_Y) < 95f) {
                            latestMoveBaseline(wx)
                        }
                    }
                }
                .pointerInput(Unit) {
                    detectDragGestures(
                        onDragStart = { startPx ->
                            if (!latestCanAim) return@detectDragGestures
                            val scale = size.width / KancheConstants.WORLD_WIDTH
                            val wx = startPx.x / scale
                            val wy = startPx.y / scale
                            val striker = latestMarbles.firstOrNull { it.isStriker } ?: return@detectDragGestures
                            val dist = hypot(wx - striker.x, wy - striker.y)
                            if (dist <= 135f) {
                                isDraggingStriker = true
                                dragFingerWorld = Offset(wx, wy)
                            }
                        },
                        onDrag = { change, _ ->
                            if (!isDraggingStriker) return@detectDragGestures
                            change.consume()
                            val scale = size.width / KancheConstants.WORLD_WIDTH
                            dragFingerWorld = Offset(
                                change.position.x / scale,
                                change.position.y / scale
                            )
                        },
                        onDragEnd = {
                            if (!isDraggingStriker) return@detectDragGestures
                            isDraggingStriker = false
                            val striker = latestMarbles.firstOrNull { it.isStriker } ?: return@detectDragGestures
                            val pullDx = striker.x - dragFingerWorld.x
                            val pullDy = striker.y - dragFingerWorld.y
                            latestOnShoot(pullDx, pullDy)
                        },
                        onDragCancel = {
                            isDraggingStriker = false
                        }
                    )
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val scale = size.width / KancheConstants.WORLD_WIDTH

                fun toPx(wx: Float, wy: Float): Offset = Offset(wx * scale, wy * scale)

                // 1. Earthy mud/sand ground (मिट्टी का मैदान) with warm vignette
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(MudCenter, MudMid, MudEdge),
                        center = Offset(size.width * 0.5f, size.height * 0.42f),
                        radius = size.height * 0.68f
                    )
                )

                // Subtle sand/mud grain pebbles
                grains.forEach { g ->
                    drawCircle(
                        color = if (g.isLight) {
                            Color(0xFFFFEBD2).copy(alpha = 0.14f)
                        } else {
                            Color(0xFF42210B).copy(alpha = 0.16f)
                        },
                        radius = g.r * scale,
                        center = toPx(g.x, g.y)
                    )
                }

                // Soft inner ground boundary frame
                val marginPx = KancheConstants.WALL_MARGIN * scale
                drawRoundRect(
                    color = Color(0xFF4A250E).copy(alpha = 0.35f),
                    topLeft = Offset(marginPx, marginPx),
                    size = Size(size.width - marginPx * 2f, size.height - marginPx * 2f),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(18.dp.toPx(), 18.dp.toPx()),
                    style = Stroke(width = 3.dp.toPx())
                )

                // 2. Center Chalk Circle (खड़िया का घेरा) in upper half
                val circleCenter = toPx(KancheConstants.CIRCLE_CENTER_X, KancheConstants.CIRCLE_CENTER_Y)
                val circleRadiusPx = KancheConstants.CIRCLE_RADIUS * scale

                // Slightly darker pressed earth inside the ring
                drawCircle(
                    color = Color(0xFF6B3B19).copy(alpha = 0.22f),
                    radius = circleRadiusPx,
                    center = circleCenter
                )
                // Powdery chalk under-glow
                drawCircle(
                    color = ChalkGlowColor,
                    radius = circleRadiusPx,
                    center = circleCenter,
                    style = Stroke(width = 11f * scale)
                )
                // Crisp hand-drawn chalk circle
                drawCircle(
                    color = ChalkLineColor.copy(alpha = 0.9f),
                    radius = circleRadiusPx,
                    center = circleCenter,
                    style = Stroke(
                        width = 4.5f * scale,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(22f * scale, 6f * scale), 0f)
                    )
                )

                // 3. Bottom Shooter Line (पील / निशाना रेखा)
                val shooterStart = toPx(KancheConstants.SHOOTER_MIN_X, KancheConstants.SHOOTER_LINE_Y)
                val shooterEnd = toPx(KancheConstants.SHOOTER_MAX_X, KancheConstants.SHOOTER_LINE_Y)
                drawLine(
                    color = ChalkGlowColor,
                    start = shooterStart,
                    end = shooterEnd,
                    strokeWidth = 9f * scale,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = ChalkLineColor.copy(alpha = 0.85f),
                    start = shooterStart,
                    end = shooterEnd,
                    strokeWidth = 3.8f * scale,
                    cap = StrokeCap.Round,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(18f * scale, 10f * scale), 0f)
                )

                // 4. Aiming Slingshot Trajectory & Power Meter (when dragging striker)
                val striker = marbles.firstOrNull { it.isStriker }
                if (isDraggingStriker && canAim && striker != null) {
                    val pullDx = striker.x - dragFingerWorld.x
                    val pullDy = striker.y - dragFingerWorld.y
                    val pullDist = hypot(pullDx, pullDy)
                    if (pullDist > KancheConstants.MIN_PULL_DISTANCE) {
                        val clampedPull = pullDist.coerceAtMost(KancheConstants.MAX_PULL_DISTANCE)
                        val powerFrac = clampedPull / KancheConstants.MAX_PULL_DISTANCE
                        val dirX = pullDx / pullDist
                        val dirY = pullDy / pullDist
                        val powerColor = when {
                            powerFrac < 0.45f -> PowerLowGreen
                            powerFrac < 0.78f -> PowerMidGold
                            else -> PowerHighRed
                        }

                        val strikerPx = toPx(striker.x, striker.y)
                        val pullBackPx = toPx(
                            striker.x - dirX * clampedPull,
                            striker.y - dirY * clampedPull
                        )

                        // Elastic pull cord behind striker
                        drawLine(
                            color = powerColor.copy(alpha = 0.85f),
                            start = strikerPx,
                            end = pullBackPx,
                            strokeWidth = 5f * scale,
                            cap = StrokeCap.Round
                        )
                        drawCircle(
                            color = powerColor,
                            radius = 12f * scale,
                            center = pullBackPx
                        )

                        // Dotted forward aim trajectory guide line
                        val guideLength = 180f + powerFrac * 520f
                        val guideEndPx = toPx(
                            striker.x + dirX * guideLength,
                            striker.y + dirY * guideLength
                        )
                        drawLine(
                            color = Color.White.copy(alpha = 0.92f),
                            start = strikerPx,
                            end = guideEndPx,
                            strokeWidth = 4.5f * scale,
                            cap = StrokeCap.Round,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f * scale, 14f * scale), 0f)
                        )

                        // Curved radial power meter ring around the striker
                        val meterRadius = (striker.radius + 22f) * scale
                        val aimAngleDeg = Math.toDegrees(atan2(dirY.toDouble(), dirX.toDouble())).toFloat()
                        drawArc(
                            color = Color.Black.copy(alpha = 0.35f),
                            startAngle = aimAngleDeg - 55f,
                            sweepAngle = 110f,
                            useCenter = false,
                            topLeft = Offset(strikerPx.x - meterRadius, strikerPx.y - meterRadius),
                            size = Size(meterRadius * 2f, meterRadius * 2f),
                            style = Stroke(width = 8f * scale, cap = StrokeCap.Round)
                        )
                        drawArc(
                            color = powerColor,
                            startAngle = aimAngleDeg - 55f,
                            sweepAngle = 110f * powerFrac,
                            useCenter = false,
                            topLeft = Offset(strikerPx.x - meterRadius, strikerPx.y - meterRadius),
                            size = Size(meterRadius * 2f, meterRadius * 2f),
                            style = Stroke(width = 8f * scale, cap = StrokeCap.Round)
                        )
                    }
                }

                // 5. Knockout sparkle bursts
                bursts.forEach { burst ->
                    val progress = (burst.ageSec / 0.65f).coerceIn(0f, 1f)
                    val alpha = (1f - progress)
                    val center = toPx(burst.x, burst.y)
                    val radius = (30f + progress * 75f) * scale
                    drawCircle(
                        color = burst.color.copy(alpha = alpha * 0.85f),
                        radius = radius,
                        center = center,
                        style = Stroke(width = (6f * (1f - progress) + 1.5f) * scale)
                    )
                    for (ray in 0 until 8) {
                        val a = ray * (Math.PI / 4.0)
                        val starX = center.x + (cos(a) * radius).toFloat()
                        val starY = center.y + (sin(a) * radius).toFloat()
                        drawCircle(
                            color = Color(0xFFFFF3B0).copy(alpha = alpha),
                            radius = (5f * (1f - progress * 0.6f)) * scale,
                            center = Offset(starX, starY)
                        )
                    }
                }

                // 6. Glossy 3D Glass Marbles (कंचे) with cat's-eye swirls & specular shine
                marbles.forEach { marble ->
                    if (!marble.isCollected) {
                        drawGlossyGlassMarble(
                            marble = marble,
                            scale = scale,
                            highlightReadyStriker = marble.isStriker && canAim && !isDraggingStriker
                        )
                    }
                }
            }
        }
    }
}

private fun DrawScope.drawGlossyGlassMarble(
    marble: Marble,
    scale: Float,
    highlightReadyStriker: Boolean
) {
    val cx = marble.x * scale
    val cy = marble.y * scale
    val r = marble.radius * scale
    val center = Offset(cx, cy)

    // Ready pulse ring around Striker marble to invite slingshot drag
    if (highlightReadyStriker) {
        drawCircle(
            color = Color(0xFFFFD166).copy(alpha = 0.42f),
            radius = r * 1.32f,
            center = center,
            style = Stroke(width = 3.5f * scale)
        )
    }

    // 1. Warm earthy drop shadow offset down-right
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color.Black.copy(alpha = 0.44f), Color.Transparent),
            center = Offset(cx + r * 0.22f, cy + r * 0.28f),
            radius = r * 1.18f
        ),
        radius = r * 1.18f,
        center = Offset(cx + r * 0.22f, cy + r * 0.28f)
    )

    // 2. Translucent 3D glass sphere body
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                marble.style.glassBase.copy(alpha = 0.92f),
                marble.style.glassBase,
                marble.style.glassRim
            ),
            center = Offset(cx - r * 0.28f, cy - r * 0.28f),
            radius = r * 1.25f
        ),
        radius = r,
        center = center
    )

    // 3. Inner colorful cat's-eye ribbon swirl (rotates realistically as marble rolls!)
    val deg = Math.toDegrees(marble.angleRad.toDouble()).toFloat()
    rotate(degrees = deg, pivot = center) {
        val swirl1 = Path().apply {
            moveTo(cx - r * 0.72f, cy - r * 0.12f)
            cubicTo(
                cx - r * 0.25f, cy - r * 0.62f,
                cx + r * 0.25f, cy + r * 0.62f,
                cx + r * 0.72f, cy + r * 0.12f
            )
            cubicTo(
                cx + r * 0.28f, cy + r * 0.22f,
                cx - r * 0.28f, cy - r * 0.22f,
                cx - r * 0.72f, cy - r * 0.12f
            )
            close()
        }
        drawPath(path = swirl1, color = marble.style.swirlPrimary.copy(alpha = 0.88f))

        val swirl2 = Path().apply {
            moveTo(cx - r * 0.60f, cy + r * 0.24f)
            cubicTo(
                cx - r * 0.12f, cy - r * 0.28f,
                cx + r * 0.18f, cy + r * 0.45f,
                cx + r * 0.62f, cy - r * 0.18f
            )
            cubicTo(
                cx + r * 0.22f, cy + r * 0.08f,
                cx - r * 0.18f, cy - r * 0.02f,
                cx - r * 0.60f, cy + r * 0.24f
            )
            close()
        }
        drawPath(path = swirl2, color = marble.style.swirlSecondary.copy(alpha = 0.82f))
    }

    // 4. Lower internal caustic refraction glow
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color.White.copy(alpha = 0.32f), Color.Transparent),
            center = Offset(cx + r * 0.30f, cy + r * 0.34f),
            radius = r * 0.55f
        ),
        radius = r * 0.55f,
        center = Offset(cx + r * 0.30f, cy + r * 0.34f)
    )

    // 5. Crisp upper-left white glass specular highlight + secondary pinpoint glint
    drawCircle(
        color = Color.White.copy(alpha = 0.86f),
        radius = r * 0.24f,
        center = Offset(cx - r * 0.32f, cy - r * 0.34f)
    )
    drawCircle(
        color = Color.White.copy(alpha = 0.65f),
        radius = r * 0.10f,
        center = Offset(cx - r * 0.12f, cy - r * 0.52f)
    )

    // 6. Subtle glass outer rim (golden edge for the Striker अंटा!)
    drawCircle(
        color = if (marble.isStriker) {
            Color(0xFFFFD166).copy(alpha = 0.9f)
        } else {
            Color.White.copy(alpha = 0.38f)
        },
        radius = r,
        center = center,
        style = Stroke(width = (if (marble.isStriker) 3.2f else 1.8f) * scale)
    )
}
