package com.example.games.gillidanda

import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlin.math.abs

class GilliDandaViewModel : ViewModel() {

    private val soundEngine = GilliDandaSoundEngine()
    private val _uiState = MutableStateFlow(GilliDandaUiState())
    val uiState: StateFlow<GilliDandaUiState> = _uiState.asStateFlow()

    private var particleId = 1L
    private var trailAccumulator = 0f

    fun startGame(mode: GilliDandaMode) {
        trailAccumulator = 0f
        _uiState.update { current ->
            GilliDandaUiState(
                mode = mode,
                phase = GilliPhase.STEP1_TIP_UP,
                currentPlayer = 1,
                highScoreMeters = current.highScoreMeters,
                isSoundEnabled = current.isSoundEnabled,
                statusHint = if (mode == GilliDandaMode.PASS_AND_PLAY_2P) {
                    "Player 1 की बारी • Tap when meter hits green center to Tip-Up!"
                } else {
                    "Step 1: Tap when the meter hits the center to pop the Gilli up!"
                }
            )
        }
    }

    fun restartGame() {
        val mode = _uiState.value.mode ?: return
        startGame(mode)
    }

    fun openModePicker() {
        _uiState.update { it.copy(mode = null) }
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

    /**
     * Unified tap handler for mobile-friendly 2-step gameplay:
     * - In STEP1_TIP_UP: pops the Gilli into the air based on Timing/Power meter.
     * - In STEP2_MID_AIR_SMASH: swings the Danda at the spinning Gilli.
     */
    fun onActionTap() {
        val state = _uiState.value
        if (state.mode == null) return

        when (state.phase) {
            GilliPhase.STEP1_TIP_UP -> performTipUp(state)
            GilliPhase.STEP2_MID_AIR_SMASH -> performMidAirSmash(state)
            GilliPhase.TURN_RESULT -> advanceToNextTurn()
            else -> Unit
        }
    }

    private fun performTipUp(state: GilliDandaUiState) {
        // Center of meter (0.5f) is 1.0 perfect tip-up quality
        val quality = (1f - abs(state.powerMeterPos - 0.5f) * 2f).coerceIn(0.15f, 1f)
        // Peaks cleanly between y=155 and y=300 inside the visible village sky
        val popVy = -(460f + quality * 195f)
        val popVx = 32f

        if (state.isSoundEnabled) {
            soundEngine.playTipUpTap()
        }

        val puff = DustPuff(
            id = particleId++,
            x = GilliConstants.PIT_X,
            y = GilliConstants.GROUND_Y - 4f,
            radius = 18f,
            color = Color(0xFFE7C79B)
        )

        _uiState.update { current ->
            current.copy(
                phase = GilliPhase.STEP2_MID_AIR_SMASH,
                tipQuality = quality,
                targetRingScale = GilliConstants.RING_START_SCALE,
                gilliVx = popVx,
                gilliVy = popVy,
                gilliSpinDegPerSec = 520f + quality * 240f,
                dandaSwinging = true,
                dandaSwingProgress = 0f,
                particles = current.particles + puff,
                statusHint = "Step 2: Ring सुनहरे घेरे पर आते ही टैप करें • Tap to SMASH in mid-air!"
            )
        }
    }

    private fun performMidAirSmash(state: GilliDandaUiState) {
        val signedError = state.targetRingScale - GilliConstants.RING_SWEET_SPOT
        val absError = abs(signedError)

        val rating = when {
            absError <= 0.14f -> HitRating.PERFECT
            absError <= 0.34f -> HitRating.GOOD
            absError <= 0.58f -> if (signedError > 0f) HitRating.EARLY else HitRating.LATE
            else -> HitRating.MISS
        }

        if (rating == HitRating.MISS) {
            if (state.isSoundEnabled) soundEngine.playWindWhoosh()
            finishTurnWithDistance(
                meters = 0,
                rating = HitRating.MISS,
                settledX = state.gilliX,
                settledY = GilliConstants.GROUND_Y - 10f
            )
            return
        }

        val tipBoost = 0.80f + state.tipQuality * 0.25f
        val (baseVx, baseVy, soundPower) = when (rating) {
            HitRating.PERFECT -> Triple(1380f * tipBoost, -540f * tipBoost, 1.0f)
            HitRating.GOOD -> Triple(890f * tipBoost, -430f * tipBoost, 0.72f)
            HitRating.EARLY -> Triple(500f * tipBoost, -340f * tipBoost, 0.45f)
            HitRating.LATE -> Triple(430f * tipBoost, -240f * tipBoost, 0.42f)
            HitRating.MISS -> Triple(0f, 0f, 0f)
        }

        if (state.isSoundEnabled) {
            soundEngine.playWoodenWhack(soundPower)
        }

        val impactBurst = List(4) { idx ->
            DustPuff(
                id = particleId++,
                x = state.gilliX + (idx - 1.5f) * 14f,
                y = state.gilliY + (idx % 2) * 10f,
                radius = if (rating == HitRating.PERFECT) 24f else 15f,
                color = if (rating == HitRating.PERFECT) Color(0xFFFFD166) else Color(0xFFFFF3D6)
            )
        }

        _uiState.update { current ->
            current.copy(
                phase = GilliPhase.FLYING,
                gilliVx = baseVx,
                gilliVy = baseVy,
                gilliSpinDegPerSec = if (rating == HitRating.PERFECT) 1180f else 760f,
                dandaSwinging = true,
                dandaSwingProgress = 0f,
                lastHitRating = rating,
                particles = current.particles + impactBurst,
                statusHint = "${rating.labelEn} (${rating.labelHi})"
            )
        }
    }

    fun onFrameTick(deltaSec: Float) {
        val state = _uiState.value
        if (state.mode == null) return
        val dt = deltaSec.coerceIn(0.001f, 0.03f)

        // Age particles
        val nextParticles = state.particles
            .map { it.copy(ageSec = it.ageSec + dt) }
            .filter { it.ageSec < it.maxAgeSec }
            .toMutableList()

        // Advance Danda swing animation if active
        var nextSwinging = state.dandaSwinging
        var nextSwingProgress = state.dandaSwingProgress
        if (nextSwinging) {
            nextSwingProgress += dt * 4.8f
            if (nextSwingProgress >= 1f) {
                nextSwingProgress = 0f
                nextSwinging = false
            }
        }

        when (state.phase) {
            GilliPhase.STEP1_TIP_UP -> {
                val meterSpeed = 1.45f
                var nextPos = state.powerMeterPos + state.powerMeterDir * meterSpeed * dt
                var nextDir = state.powerMeterDir
                if (nextPos >= 1f) {
                    nextPos = 1f
                    nextDir = -1f
                } else if (nextPos <= 0f) {
                    nextPos = 0f
                    nextDir = 1f
                }
                _uiState.update {
                    it.copy(
                        powerMeterPos = nextPos,
                        powerMeterDir = nextDir,
                        dandaSwinging = nextSwinging,
                        dandaSwingProgress = nextSwingProgress,
                        particles = nextParticles
                    )
                }
            }

            GilliPhase.STEP2_MID_AIR_SMASH -> {
                val airGravity = 680f
                val ny = (state.gilliY + state.gilliVy * dt).coerceAtLeast(64f)
                val nvy = state.gilliVy + airGravity * dt
                val nx = state.gilliX + state.gilliVx * dt
                val nAngle = state.gilliAngleDeg + state.gilliSpinDegPerSec * dt

                // Ring shrinks steadily from 1.45 toward 0; hits bullseye (0.42) right near apex!
                val ringShrinkRate = 1.15f
                val nextRing = (state.targetRingScale - ringShrinkRate * dt).coerceAtLeast(0f)

                // If Gilli falls back to the ground before the player taps -> Strike Out!
                if (ny >= GilliConstants.GROUND_Y - 12f && nvy > 0f) {
                    if (state.isSoundEnabled) soundEngine.playGroundBounce(0.45f)
                    finishTurnWithDistance(
                        meters = 0,
                        rating = HitRating.MISS,
                        settledX = nx,
                        settledY = GilliConstants.GROUND_Y - 12f
                    )
                    return
                }

                _uiState.update {
                    it.copy(
                        gilliX = nx,
                        gilliY = ny,
                        gilliVy = nvy,
                        gilliAngleDeg = nAngle,
                        targetRingScale = nextRing,
                        dandaSwinging = nextSwinging,
                        dandaSwingProgress = nextSwingProgress,
                        particles = nextParticles
                    )
                }
            }

            GilliPhase.FLYING -> {
                var nx = state.gilliX + state.gilliVx * dt
                var ny = state.gilliY + state.gilliVy * dt
                var nvx = state.gilliVx * kotlin.math.exp((-0.14 * dt).toDouble()).toFloat()
                var nvy = state.gilliVy + GilliConstants.GRAVITY * dt
                var nSpin = state.gilliSpinDegPerSec
                val nAngle = state.gilliAngleDeg + nSpin * dt

                // Emit dust/spark flight trail particles
                trailAccumulator += dt
                if (trailAccumulator >= 0.035f && nvx > 160f) {
                    trailAccumulator = 0f
                    nextParticles.add(
                        DustPuff(
                            id = particleId++,
                            x = nx,
                            y = ny,
                            radius = if (state.lastHitRating == HitRating.PERFECT) 11f else 7f,
                            color = if (state.lastHitRating == HitRating.PERFECT) {
                                Color(0xFFFFE08A)
                            } else {
                                Color(0xFFF3DEC2)
                            },
                            maxAgeSec = 0.35f
                        )
                    )
                }

                // Ground collision & realistic earthy bounces
                val floorY = GilliConstants.GROUND_Y - 11f
                if (ny >= floorY) {
                    ny = floorY
                    if (abs(nvy) > 105f) {
                        val bounceIntensity = (abs(nvy) / 720f).coerceIn(0.15f, 1f)
                        if (state.isSoundEnabled) {
                            soundEngine.playGroundBounce(bounceIntensity)
                        }
                        nvy = -abs(nvy) * 0.46f
                        nvx *= 0.78f
                        nSpin *= 0.72f
                        nextParticles.add(
                            DustPuff(
                                id = particleId++,
                                x = nx,
                                y = GilliConstants.GROUND_Y - 2f,
                                radius = 14f + bounceIntensity * 16f,
                                color = Color(0xFFDAB483),
                                maxAgeSec = 0.5f
                            )
                        )
                    } else {
                        // Rolling & skidding across the earthy ground
                        nvy = 0f
                        nvx = (nvx - 420f * dt).coerceAtLeast(0f)
                        nSpin = nvx * 1.15f
                    }
                }

                // Smooth camera panning following the flying Gilli
                val desiredCamX = (nx - GilliConstants.VIEW_WIDTH * 0.30f).coerceAtLeast(0f)
                val nextCamX = state.cameraX + (desiredCamX - state.cameraX) * (1f - kotlin.math.exp((-8.0 * dt).toDouble()).toFloat())

                if (ny >= floorY && abs(nvy) < 1f && nvx < 14f) {
                    val distanceMeters = (((nx - GilliConstants.PIT_X).coerceAtLeast(0f)) / GilliConstants.WORLD_UNITS_PER_METER).toInt()
                    finishTurnWithDistance(
                        meters = distanceMeters,
                        rating = state.lastHitRating ?: HitRating.GOOD,
                        settledX = nx,
                        settledY = floorY,
                        cameraX = nextCamX
                    )
                    return
                }

                _uiState.update {
                    it.copy(
                        gilliX = nx,
                        gilliY = ny,
                        gilliVx = nvx,
                        gilliVy = nvy,
                        gilliAngleDeg = nAngle,
                        gilliSpinDegPerSec = nSpin,
                        cameraX = nextCamX,
                        dandaSwinging = nextSwinging,
                        dandaSwingProgress = nextSwingProgress,
                        particles = nextParticles
                    )
                }
            }

            GilliPhase.TURN_RESULT, GilliPhase.MATCH_OVER -> {
                if (nextParticles.size != state.particles.size || nextSwinging != state.dandaSwinging) {
                    _uiState.update {
                        it.copy(
                            particles = nextParticles,
                            dandaSwinging = nextSwinging,
                            dandaSwingProgress = nextSwingProgress
                        )
                    }
                }
            }
        }
    }

    private fun finishTurnWithDistance(
        meters: Int,
        rating: HitRating,
        settledX: Float,
        settledY: Float,
        cameraX: Float? = null
    ) {
        val current = _uiState.value
        val dandas = GilliDandaUiState.metersToDandas(meters)

        val nextP1Turns = if (current.currentPlayer == 1) current.p1TurnsUsed + 1 else current.p1TurnsUsed
        val nextP2Turns = if (current.currentPlayer == 2) current.p2TurnsUsed + 1 else current.p2TurnsUsed
        val nextP1Total = if (current.currentPlayer == 1) current.p1TotalMeters + meters else current.p1TotalMeters
        val nextP2Total = if (current.currentPlayer == 2) current.p2TotalMeters + meters else current.p2TotalMeters
        val nextBestSingle = maxOf(current.bestSingleHitMeters, meters)

        val isMatchFinished = when (current.mode) {
            GilliDandaMode.HIGH_SCORE_1P -> nextP1Turns >= GilliConstants.TURNS_PER_PLAYER
            GilliDandaMode.PASS_AND_PLAY_2P ->
                nextP1Turns >= GilliConstants.TURNS_PER_PLAYER && nextP2Turns >= GilliConstants.TURNS_PER_PLAYER
            null -> false
        }

        val nextHighScore = if (current.mode == GilliDandaMode.HIGH_SCORE_1P && isMatchFinished) {
            maxOf(current.highScoreMeters, nextP1Total)
        } else {
            current.highScoreMeters
        }
        val beatRecord = current.mode == GilliDandaMode.HIGH_SCORE_1P &&
            isMatchFinished &&
            nextP1Total > current.highScoreMeters &&
            nextP1Total > 0

        if (isMatchFinished && current.isSoundEnabled) {
            soundEngine.playWinChime()
        }

        val hintText = if (rating == HitRating.MISS) {
            "Strike Out! 0m (0 Danda) — Tap Next Turn!"
        } else {
            "दूरी: ${meters}m • $dandas Danda! (${rating.labelEn})"
        }

        _uiState.update {
            it.copy(
                phase = if (isMatchFinished) GilliPhase.MATCH_OVER else GilliPhase.TURN_RESULT,
                p1TurnsUsed = nextP1Turns,
                p2TurnsUsed = nextP2Turns,
                p1TotalMeters = nextP1Total,
                p2TotalMeters = nextP2Total,
                bestSingleHitMeters = nextBestSingle,
                highScoreMeters = nextHighScore,
                isNewHighScore = beatRecord,
                gilliX = settledX,
                gilliY = settledY,
                gilliVx = 0f,
                gilliVy = 0f,
                gilliSpinDegPerSec = 0f,
                cameraX = cameraX ?: it.cameraX,
                lastHitRating = rating,
                lastShotMeters = meters,
                lastShotDandas = dandas,
                statusHint = hintText
            )
        }
    }

    fun advanceToNextTurn() {
        val current = _uiState.value
        if (current.phase != GilliPhase.TURN_RESULT) return

        val nextPlayer = if (current.mode == GilliDandaMode.PASS_AND_PLAY_2P) {
            if (current.currentPlayer == 1) 2 else 1
        } else {
            1
        }

        val prompt = if (current.mode == GilliDandaMode.PASS_AND_PLAY_2P) {
            "Player $nextPlayer की बारी • Tap to Tip-Up the Gilli!"
        } else {
            "Next Turn! Tap when the meter hits the center to Tip-Up!"
        }

        _uiState.update {
            it.copy(
                phase = GilliPhase.STEP1_TIP_UP,
                currentPlayer = nextPlayer,
                powerMeterPos = 0.15f,
                powerMeterDir = 1f,
                tipQuality = 0f,
                targetRingScale = GilliConstants.RING_START_SCALE,
                gilliX = GilliConstants.PIT_X,
                gilliY = GilliConstants.GROUND_Y - 12f,
                gilliVx = 0f,
                gilliVy = 0f,
                gilliAngleDeg = -6f,
                gilliSpinDegPerSec = 0f,
                cameraX = 0f,
                particles = emptyList(),
                lastHitRating = null,
                statusHint = prompt
            )
        }
    }
}
