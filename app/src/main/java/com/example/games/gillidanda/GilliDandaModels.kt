package com.example.games.gillidanda

import androidx.compose.ui.graphics.Color

enum class GilliDandaMode {
    HIGH_SCORE_1P,
    PASS_AND_PLAY_2P
}

enum class GilliPhase {
    STEP1_TIP_UP,
    STEP2_MID_AIR_SMASH,
    FLYING,
    TURN_RESULT,
    MATCH_OVER
}

enum class HitRating(val labelEn: String, val labelHi: String) {
    PERFECT("PERFECT SMASH!", "गजब शॉट!"),
    GOOD("GOOD HIT!", "बढ़िया शॉट!"),
    EARLY("EARLY HIT", "जल्दी मारा"),
    LATE("LATE HIT", "देर से मारा"),
    MISS("STRIKE OUT!", "चूक गए!")
}

data class DustPuff(
    val id: Long,
    val x: Float,
    val y: Float,
    val radius: Float,
    val color: Color,
    val ageSec: Float = 0f,
    val maxAgeSec: Float = 0.55f
)

data class GilliDandaUiState(
    val mode: GilliDandaMode? = null, // null shows Mode Selection
    val phase: GilliPhase = GilliPhase.STEP1_TIP_UP,
    val currentPlayer: Int = 1, // 1 or 2
    val p1TurnsUsed: Int = 0,
    val p2TurnsUsed: Int = 0,
    val p1TotalMeters: Int = 0,
    val p2TotalMeters: Int = 0,
    val bestSingleHitMeters: Int = 0,
    val highScoreMeters: Int = 0,
    val isNewHighScore: Boolean = false,
    // Step 1: Oscillating timing/power meter (0f..1f, 0.5f is bullseye)
    val powerMeterPos: Float = 0.5f,
    val powerMeterDir: Float = 1f,
    val tipQuality: Float = 0f,
    // Step 2: Shrinking sweet-spot ring (starts at 1.45f, bullseye is 0.42f, shrinks to 0f)
    val targetRingScale: Float = 1.45f,
    // Gilli projectile state in world coordinates
    val gilliX: Float = GilliConstants.PIT_X,
    val gilliY: Float = GilliConstants.GROUND_Y - 12f,
    val gilliVx: Float = 0f,
    val gilliVy: Float = 0f,
    val gilliAngleDeg: Float = -6f,
    val gilliSpinDegPerSec: Float = 0f,
    // Danda swing animation
    val dandaSwingProgress: Float = 0f,
    val dandaSwinging: Boolean = false,
    // Camera panning offset (world units)
    val cameraX: Float = 0f,
    // Visual particles & turn result
    val particles: List<DustPuff> = emptyList(),
    val lastHitRating: HitRating? = null,
    val lastShotMeters: Int = 0,
    val lastShotDandas: Int = 0,
    val statusHint: String = "मीटर बीच में आने पर टैप करें • Tap to Tip-Up the Gilli!",
    val isSoundEnabled: Boolean = true,
    val showRulesDialog: Boolean = false
) {
    val activeTurnsLeft: Int
        get() = GilliConstants.TURNS_PER_PLAYER - if (currentPlayer == 1) p1TurnsUsed else p2TurnsUsed

    val liveFlightMeters: Int
        get() = (((gilliX - GilliConstants.PIT_X).coerceAtLeast(0f)) / GilliConstants.WORLD_UNITS_PER_METER).toInt()

    val liveFlightDandas: Int
        get() = metersToDandas(liveFlightMeters)

    companion object {
        fun metersToDandas(meters: Int): Int = (meters * 1.54f).toInt()
    }
}

object GilliConstants {
    const val VIEW_WIDTH = 1000f
    const val VIEW_HEIGHT = 640f
    const val GROUND_Y = 485f
    const val PIT_X = 180f

    const val WORLD_UNITS_PER_METER = 26f
    const val GRAVITY = 1020f
    const val TURNS_PER_PLAYER = 3

    // Sweet-spot ring shrinks from 1.45 down to 0.0; bullseye is 0.42
    const val RING_START_SCALE = 1.45f
    const val RING_SWEET_SPOT = 0.42f
}
