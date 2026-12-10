package com.example.games.gillidanda

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlin.math.abs
import kotlin.math.sin

private val SkyTop = Color(0xFFFFC971)
private val SkyMid = Color(0xFFFFE5A8)
private val SkyHorizon = Color(0xFFFFF6DF)
private val SunCore = Color(0xFFFFF3B0)
private val SunGlow = Color(0x66FFAA33)
private val DistantHill = Color(0xFFD69F5C)
private val HutWall = Color(0xFFC26A3E)
private val HutRoof = Color(0xFF8C3B19)
private val HutDoor = Color(0xFF4D210E)
private val TreeTrunk = Color(0xFF6B3E26)
private val TreeLeafDark = Color(0xFF2B7A3D)
private val TreeLeafLight = Color(0xFF48A856)
private val GrassEdge = Color(0xFF5FA03B)
private val SoilTop = Color(0xFFC98A4E)
private val SoilBottom = Color(0xFF945828)
private val PitShadow = Color(0xFF4B2810)
private val WoodLight = Color(0xFFE0A96D)
private val WoodDark = Color(0xFF8C5324)
private val FlagRed = Color(0xFFD62828)
private val FlagGold = Color(0xFFFFD166)
private val SweetGreen = Color(0xFF2EE56B)
private val BorderSandGold = Color(0xFFE0A458)

private val markerDistancesMeters = listOf(10, 25, 50, 75, 100, 125, 150, 175, 200, 250)

@Composable
fun GilliDandaCanvas(
    uiState: GilliDandaUiState,
    onCanvasTap: () -> Unit,
    modifier: Modifier = Modifier
) {
    val labelPaint = remember {
        Paint().apply {
            isAntiAlias = true
            color = android.graphics.Color.parseColor("#2B170E")
            textAlign = Paint.Align.CENTER
            typeface = Typeface.DEFAULT_BOLD
        }
    }

    Surface(
        shape = RoundedCornerShape(24.dp),
        shadowElevation = 10.dp,
        border = BorderStroke(3.dp, BorderSandGold),
        color = SoilBottom,
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(GilliConstants.VIEW_WIDTH / GilliConstants.VIEW_HEIGHT)
            .testTag("gilli_danda_canvas")
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(21.dp))
                .pointerInput(uiState.phase) {
                    detectTapGestures {
                        onCanvasTap()
                    }
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val scaleX = size.width / GilliConstants.VIEW_WIDTH
                val scaleY = size.height / GilliConstants.VIEW_HEIGHT
                val camX = uiState.cameraX

                fun sx(worldX: Float): Float = (worldX - camX) * scaleX
                fun sy(worldY: Float): Float = worldY * scaleY

                val groundPxY = sy(GilliConstants.GROUND_Y)

                // 1. Vibrant sunny Indian village sky
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(SkyTop, SkyMid, SkyHorizon),
                        startY = 0f,
                        endY = groundPxY
                    ),
                    size = Size(size.width, groundPxY)
                )

                // Warm sun & soft golden halo
                val sunCenter = Offset(size.width * 0.80f, size.height * 0.19f)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(SunGlow, Color.Transparent),
                        center = sunCenter,
                        radius = 115f * scaleX
                    ),
                    radius = 115f * scaleX,
                    center = sunCenter
                )
                drawCircle(
                    color = SunCore,
                    radius = 44f * scaleX,
                    center = sunCenter
                )

                // Soft drifting clouds (slow 0.12x parallax)
                drawVillageClouds(camX = camX, scaleX = scaleX, scaleY = scaleY)

                // Distant village hills, huts & banyan/neem trees (0.35x parallax)
                drawVillageHorizon(camX = camX, groundPxY = groundPxY, scaleX = scaleX, scaleY = scaleY)

                // 2. Warm earthy village ground (गांव का मैदान)
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(SoilTop, SoilBottom),
                        startY = groundPxY,
                        endY = size.height
                    ),
                    topLeft = Offset(0f, groundPxY),
                    size = Size(size.width, size.height - groundPxY)
                )

                // Sunlit grassy horizon trim
                drawRect(
                    color = GrassEdge,
                    topLeft = Offset(0f, groundPxY - 7f * scaleY),
                    size = Size(size.width, 10f * scaleY)
                )

                // Scrolling earthy soil streaks & pebbles
                val tileSpacing = 120f
                val firstTile = ((camX / tileSpacing).toInt() - 1).coerceAtLeast(0)
                for (t in firstTile..(firstTile + 11)) {
                    val wx = t * tileSpacing + 40f
                    val px = sx(wx)
                    drawOval(
                        color = Color(0xFF7B441C).copy(alpha = 0.28f),
                        topLeft = Offset(px, groundPxY + (22f + (t % 3) * 28f) * scaleY),
                        size = Size((28f + (t % 4) * 10f) * scaleX, 6f * scaleY)
                    )
                }

                // 3. Distance Marker Stones & Festive Flags (10m, 25m, 50m, 100m+)
                labelPaint.textSize = 24f * scaleX
                markerDistancesMeters.forEach { meters ->
                    val markerWorldX = GilliConstants.PIT_X + meters * GilliConstants.WORLD_UNITS_PER_METER
                    val mx = sx(markerWorldX)
                    if (mx > -80f * scaleX && mx < size.width + 80f * scaleX) {
                        drawDistanceMarkerFlag(
                            px = mx,
                            groundY = groundPxY,
                            meters = meters,
                            scaleX = scaleX,
                            scaleY = scaleY,
                            textPaint = labelPaint
                        )
                    }
                }

                // 4. Oval Pit (गड्ढा / Guchchi) at the left side
                val pitPxX = sx(GilliConstants.PIT_X)
                if (pitPxX > -120f * scaleX) {
                    // Chalk ring highlight around pit
                    drawOval(
                        color = Color(0xFFFFF5E4).copy(alpha = 0.72f),
                        topLeft = Offset(pitPxX - 44f * scaleX, groundPxY - 12f * scaleY),
                        size = Size(88f * scaleX, 26f * scaleY),
                        style = Stroke(width = 3f * scaleX)
                    )
                    // Deep shaded hollow
                    drawOval(
                        color = PitShadow,
                        topLeft = Offset(pitPxX - 38f * scaleX, groundPxY - 8f * scaleY),
                        size = Size(76f * scaleX, 20f * scaleY)
                    )
                }

                // 5. Dust puffs & flight trail particles
                uiState.particles.forEach { p ->
                    val progress = (p.ageSec / p.maxAgeSec).coerceIn(0f, 1f)
                    val alpha = (1f - progress) * 0.8f
                    val px = sx(p.x)
                    val py = sy(p.y) - progress * 18f * scaleY
                    drawCircle(
                        color = p.color.copy(alpha = alpha),
                        radius = (p.radius * (0.7f + progress * 0.9f)) * scaleX,
                        center = Offset(px, py)
                    )
                }

                // 6. Gilli ground shadow (shrinks when soaring high)
                val gilliPxX = sx(uiState.gilliX)
                val gilliPxY = sy(uiState.gilliY)
                val altitude = (GilliConstants.GROUND_Y - uiState.gilliY).coerceAtLeast(0f)
                val shadowFactor = (1f - altitude / 420f).coerceIn(0.25f, 1f)
                drawOval(
                    color = Color.Black.copy(alpha = 0.28f * shadowFactor),
                    topLeft = Offset(gilliPxX - 28f * shadowFactor * scaleX, groundPxY - 4f * scaleY),
                    size = Size(56f * shadowFactor * scaleX, 11f * shadowFactor * scaleY)
                )

                // 7. Wooden Danda (डंडा) near the pit
                if (pitPxX > -220f * scaleX) {
                    drawWoodenDanda(
                        pitPxX = pitPxX,
                        groundPxY = groundPxY,
                        phase = uiState.phase,
                        swinging = uiState.dandaSwinging,
                        swingProgress = uiState.dandaSwingProgress,
                        scaleX = scaleX,
                        scaleY = scaleY
                    )
                }

                // 8. Tapered Wooden Gilli (गिल्ली)
                drawTaperedGilli(
                    cx = gilliPxX,
                    cy = gilliPxY,
                    angleDeg = uiState.gilliAngleDeg,
                    scale = scaleX
                )

                // 9. Step 1: Oscillating Timing/Power Meter above the pit
                if (uiState.phase == GilliPhase.STEP1_TIP_UP) {
                    drawTipUpPowerMeter(
                        meterPos = uiState.powerMeterPos,
                        scaleX = scaleX,
                        scaleY = scaleY
                    )
                }

                // 10. Step 2: Shrinking Sweet-Spot Target Ring around mid-air Gilli
                if (uiState.phase == GilliPhase.STEP2_MID_AIR_SMASH) {
                    drawSweetSpotTargetRing(
                        cx = gilliPxX,
                        cy = gilliPxY,
                        ringScale = uiState.targetRingScale,
                        scale = scaleX
                    )
                }
            }

            // Live Flying Distance Pill Overlay
            if (uiState.phase == GilliPhase.FLYING || uiState.phase == GilliPhase.TURN_RESULT) {
                val displayMeters = if (uiState.phase == GilliPhase.FLYING) {
                    uiState.liveFlightMeters
                } else {
                    uiState.lastShotMeters
                }
                val displayDandas = GilliDandaUiState.metersToDandas(displayMeters)

                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color(0xDD2B170E),
                    border = BorderStroke(1.5.dp, FlagGold),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp)
                        .testTag("gd_live_distance_pill")
                ) {
                    Text(
                        text = "${displayMeters}m • $displayDandas Danda",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = FlagGold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            // Hit Rating Callout Badge during flight
            uiState.lastHitRating?.let { rating ->
                if (uiState.phase == GilliPhase.FLYING || uiState.phase == GilliPhase.TURN_RESULT) {
                    val badgeColor = when (rating) {
                        HitRating.PERFECT -> Color(0xFF15803D)
                        HitRating.GOOD -> Color(0xFFD97706)
                        HitRating.EARLY, HitRating.LATE -> Color(0xFFB34118)
                        HitRating.MISS -> Color(0xFFC1121F)
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = badgeColor,
                        border = BorderStroke(1.5.dp, FlagGold),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(10.dp)
                            .testTag("gd_hit_rating_pill")
                    ) {
                        Text(
                            text = "${rating.labelEn} • ${rating.labelHi}",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }
    }
}

private fun DrawScope.drawVillageClouds(camX: Float, scaleX: Float, scaleY: Float) {
    val cloudSpan = 1400f
    val parallaxX = (camX * 0.12f) % cloudSpan
    val positions = listOf(140f to 95f, 520f to 135f, 890f to 82f, 1260f to 120f)
    positions.forEach { (baseX, baseY) ->
        var wx = baseX - parallaxX
        if (wx < -180f) wx += cloudSpan
        val cx = wx * scaleX
        val cy = baseY * scaleY
        val cloudColor = Color.White.copy(alpha = 0.65f)
        drawCircle(cloudColor, 26f * scaleX, Offset(cx, cy))
        drawCircle(cloudColor, 34f * scaleX, Offset(cx + 26f * scaleX, cy - 8f * scaleY))
        drawCircle(cloudColor, 24f * scaleX, Offset(cx + 56f * scaleX, cy))
    }
}

private fun DrawScope.drawVillageHorizon(
    camX: Float,
    groundPxY: Float,
    scaleX: Float,
    scaleY: Float
) {
    val span = 1200f
    val parallaxX = (camX * 0.35f) % span

    // Soft distant hills
    for (rep in -1..1) {
        val ox = (rep * span - parallaxX) * scaleX
        drawOval(
            color = DistantHill.copy(alpha = 0.55f),
            topLeft = Offset(ox + 40f * scaleX, groundPxY - 82f * scaleY),
            size = Size(520f * scaleX, 160f * scaleY)
        )
        drawOval(
            color = DistantHill.copy(alpha = 0.48f),
            topLeft = Offset(ox + 600f * scaleX, groundPxY - 96f * scaleY),
            size = Size(560f * scaleX, 185f * scaleY)
        )

        // Traditional mud huts (गांव की झोपड़ियां)
        drawMudHut(ox + 180f * scaleX, groundPxY, scaleX, scaleY)
        drawMudHut(ox + 760f * scaleX, groundPxY, scaleX * 0.9f, scaleY * 0.9f)

        // Lush village neem/banyan trees
        drawVillageTree(ox + 390f * scaleX, groundPxY, scaleX, scaleY)
        drawVillageTree(ox + 950f * scaleX, groundPxY, scaleX * 1.1f, scaleY * 1.1f)
    }
}

private fun DrawScope.drawMudHut(x: Float, groundY: Float, sx: Float, sy: Float) {
    val w = 104f * sx
    val h = 62f * sy
    drawRect(
        color = HutWall,
        topLeft = Offset(x, groundY - h),
        size = Size(w, h)
    )
    val roof = Path().apply {
        moveTo(x - 14f * sx, groundY - h)
        lineTo(x + w / 2f, groundY - h - 46f * sy)
        lineTo(x + w + 14f * sx, groundY - h)
        close()
    }
    drawPath(roof, HutRoof)
    // Arched hut doorway
    drawRoundRect(
        color = HutDoor,
        topLeft = Offset(x + w * 0.38f, groundY - 34f * sy),
        size = Size(24f * sx, 34f * sy),
        cornerRadius = CornerRadius(12f * sx, 12f * sy)
    )
}

private fun DrawScope.drawVillageTree(x: Float, groundY: Float, sx: Float, sy: Float) {
    drawRect(
        color = TreeTrunk,
        topLeft = Offset(x - 9f * sx, groundY - 70f * sy),
        size = Size(18f * sx, 70f * sy)
    )
    drawCircle(TreeLeafDark, 42f * sx, Offset(x - 24f * sx, groundY - 82f * sy))
    drawCircle(TreeLeafDark, 44f * sx, Offset(x + 24f * sx, groundY - 80f * sy))
    drawCircle(TreeLeafLight, 48f * sx, Offset(x, groundY - 104f * sy))
}

private fun DrawScope.drawDistanceMarkerFlag(
    px: Float,
    groundY: Float,
    meters: Int,
    scaleX: Float,
    scaleY: Float,
    textPaint: Paint
) {
    // Stone base
    drawRoundRect(
        color = Color(0xFFE7D8C9),
        topLeft = Offset(px - 22f * scaleX, groundY - 14f * scaleY),
        size = Size(44f * scaleX, 18f * scaleY),
        cornerRadius = CornerRadius(6f * scaleX, 6f * scaleY)
    )
    // Wooden flag pole
    val poleTopY = groundY - 76f * scaleY
    drawLine(
        color = WoodDark,
        start = Offset(px, groundY - 12f * scaleY),
        end = Offset(px, poleTopY),
        strokeWidth = 4f * scaleX,
        cap = StrokeCap.Round
    )
    // Pennant flag
    val pennant = Path().apply {
        moveTo(px, poleTopY)
        lineTo(px + 42f * scaleX, poleTopY + 14f * scaleY)
        lineTo(px, poleTopY + 28f * scaleY)
        close()
    }
    drawPath(pennant, if (meters >= 100) FlagGold else FlagRed)

    // Distance milestone text (10m, 25m, 50m, 100m...)
    drawContext.canvas.nativeCanvas.drawText(
        "${meters}m",
        px,
        groundY + 28f * scaleY,
        textPaint
    )
}

private fun DrawScope.drawTaperedGilli(
    cx: Float,
    cy: Float,
    angleDeg: Float,
    scale: Float
) {
    val halfLen = 34f * scale
    val halfThick = 8.5f * scale

    rotate(degrees = angleDeg, pivot = Offset(cx, cy)) {
        // Double-tapered authentic Gilli silhouette
        val gilliPath = Path().apply {
            moveTo(cx - halfLen, cy)
            lineTo(cx - halfLen * 0.56f, cy - halfThick)
            lineTo(cx + halfLen * 0.56f, cy - halfThick)
            lineTo(cx + halfLen, cy)
            lineTo(cx + halfLen * 0.56f, cy + halfThick)
            lineTo(cx - halfLen * 0.56f, cy + halfThick)
            close()
        }
        drawPath(
            path = gilliPath,
            brush = Brush.verticalGradient(
                colors = listOf(WoodLight, WoodDark),
                startY = cy - halfThick,
                endY = cy + halfThick
            )
        )
        // Festive folk paint bands around the center of the Gilli
        drawRect(
            color = FlagRed,
            topLeft = Offset(cx - 12f * scale, cy - halfThick),
            size = Size(8f * scale, halfThick * 2f)
        )
        drawRect(
            color = FlagGold,
            topLeft = Offset(cx - 4f * scale, cy - halfThick),
            size = Size(8f * scale, halfThick * 2f)
        )
        drawRect(
            color = Color(0xFF15803D),
            topLeft = Offset(cx + 4f * scale, cy - halfThick),
            size = Size(8f * scale, halfThick * 2f)
        )
        drawPath(
            path = gilliPath,
            color = Color(0xFF3E1F0D),
            style = Stroke(width = 2f * scale)
        )
    }
}

private fun DrawScope.drawWoodenDanda(
    pitPxX: Float,
    groundPxY: Float,
    phase: GilliPhase,
    swinging: Boolean,
    swingProgress: Float,
    scaleX: Float,
    scaleY: Float
) {
    val pivot = Offset(pitPxX - 58f * scaleX, groundPxY - 58f * scaleY)
    val baseAngle = when {
        swinging && phase == GilliPhase.STEP2_MID_AIR_SMASH -> {
            // Quick downward poke for tip-up
            -15f + sin(swingProgress * Math.PI).toFloat() * 42f
        }
        swinging && (phase == GilliPhase.FLYING || phase == GilliPhase.TURN_RESULT) -> {
            // Full powerful horizontal/upward smash sweep!
            -75f + swingProgress * 155f
        }
        phase == GilliPhase.STEP2_MID_AIR_SMASH -> -68f // Cocked back ready to smash!
        else -> -28f // Resting ready at pit
    }

    // Golden swing arc swoosh during mid-air smash
    if (swinging && phase == GilliPhase.FLYING) {
        drawArc(
            color = FlagGold.copy(alpha = (1f - swingProgress) * 0.7f),
            startAngle = -75f,
            sweepAngle = 140f * swingProgress,
            useCenter = false,
            topLeft = Offset(pivot.x - 115f * scaleX, pivot.y - 115f * scaleY),
            size = Size(230f * scaleX, 230f * scaleY),
            style = Stroke(width = 12f * scaleX, cap = StrokeCap.Round)
        )
    }

    rotate(degrees = baseAngle, pivot = pivot) {
        val len = 132f * scaleX
        val thickness = 14f * scaleY
        drawRoundRect(
            brush = Brush.horizontalGradient(
                colors = listOf(WoodDark, WoodLight, Color(0xFFB56E34)),
                startX = pivot.x,
                endX = pivot.x + len
            ),
            topLeft = Offset(pivot.x, pivot.y - thickness / 2f),
            size = Size(len, thickness),
            cornerRadius = CornerRadius(7f * scaleX, 7f * scaleY)
        )
        // Painted village grip rings on Danda
        drawRect(
            color = FlagRed,
            topLeft = Offset(pivot.x + 18f * scaleX, pivot.y - thickness / 2f),
            size = Size(10f * scaleX, thickness)
        )
        drawRect(
            color = FlagGold,
            topLeft = Offset(pivot.x + 32f * scaleX, pivot.y - thickness / 2f),
            size = Size(8f * scaleX, thickness)
        )
    }
}

private fun DrawScope.drawTipUpPowerMeter(
    meterPos: Float,
    scaleX: Float,
    scaleY: Float
) {
    val barW = 360f * scaleX
    val barH = 26f * scaleY
    val left = (size.width - barW) / 2f
    val top = 56f * scaleY

    // Dark pill track
    drawRoundRect(
        color = Color(0xCC2B170E),
        topLeft = Offset(left - 6f * scaleX, top - 6f * scaleY),
        size = Size(barW + 12f * scaleX, barH + 12f * scaleY),
        cornerRadius = CornerRadius(20f * scaleX, 20f * scaleY)
    )

    // Color zones: Red edges -> Gold good -> Bright Green center sweet spot
    drawRoundRect(
        brush = Brush.horizontalGradient(
            colorStops = arrayOf(
                0.00f to FlagRed,
                0.24f to Color(0xFFF59E0B),
                0.42f to SweetGreen,
                0.58f to SweetGreen,
                0.76f to Color(0xFFF59E0B),
                1.00f to FlagRed
            ),
            startX = left,
            endX = left + barW
        ),
        topLeft = Offset(left, top),
        size = Size(barW, barH),
        cornerRadius = CornerRadius(14f * scaleX, 14f * scaleY)
    )

    // Center bullseye notch
    val centerLineX = left + barW / 2f
    drawLine(
        color = Color.White.copy(alpha = 0.85f),
        start = Offset(centerLineX, top - 4f * scaleY),
        end = Offset(centerLineX, top + barH + 4f * scaleY),
        strokeWidth = 3f * scaleX
    )

    // Moving white pointer needle
    val needleX = left + meterPos * barW
    drawRoundRect(
        color = Color.White,
        topLeft = Offset(needleX - 6f * scaleX, top - 8f * scaleY),
        size = Size(12f * scaleX, barH + 16f * scaleY),
        cornerRadius = CornerRadius(6f * scaleX, 6f * scaleY)
    )
    drawRoundRect(
        color = Color(0xFF2B170E),
        topLeft = Offset(needleX - 6f * scaleX, top - 8f * scaleY),
        size = Size(12f * scaleX, barH + 16f * scaleY),
        cornerRadius = CornerRadius(6f * scaleX, 6f * scaleY),
        style = Stroke(width = 2.5f * scaleX)
    )
}

private fun DrawScope.drawSweetSpotTargetRing(
    cx: Float,
    cy: Float,
    ringScale: Float,
    scale: Float
) {
    val baseRadius = 96f * scale
    val sweetRadius = baseRadius * GilliConstants.RING_SWEET_SPOT
    val shrinkingRadius = (baseRadius * ringScale).coerceAtLeast(10f * scale)
    val error = abs(ringScale - GilliConstants.RING_SWEET_SPOT)
    val isPerfectZone = error <= 0.14f
    val isGoodZone = error <= 0.34f

    val ringColor = when {
        isPerfectZone -> SweetGreen
        isGoodZone -> FlagGold
        else -> Color.White
    }

    // Sweet-spot bullseye target ring
    drawCircle(
        color = if (isPerfectZone) SweetGreen.copy(alpha = 0.28f) else FlagGold.copy(alpha = 0.16f),
        radius = sweetRadius,
        center = Offset(cx, cy)
    )
    drawCircle(
        color = if (isPerfectZone) SweetGreen else FlagGold,
        radius = sweetRadius,
        center = Offset(cx, cy),
        style = Stroke(width = 5f * scale)
    )

    // Outer shrinking timing ring
    drawCircle(
        color = ringColor,
        radius = shrinkingRadius,
        center = Offset(cx, cy),
        style = Stroke(width = 6f * scale)
    )
}
