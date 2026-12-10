package com.example.games.kanche

import androidx.compose.ui.graphics.Color

enum class KancheMode {
    CHALLENGE_1P,
    PASS_AND_PLAY_2P
}

enum class KancheMatchOutcome {
    CHALLENGE_WON,
    CHALLENGE_OUT_OF_SHOTS,
    PLAYER_1_WINS,
    PLAYER_2_WINS,
    TIE
}

data class MarbleStyle(
    val glassBase: Color,
    val glassRim: Color,
    val swirlPrimary: Color,
    val swirlSecondary: Color
)

data class Marble(
    val id: Int,
    val x: Float,
    val y: Float,
    val vx: Float = 0f,
    val vy: Float = 0f,
    val radius: Float,
    val mass: Float,
    val isStriker: Boolean = false,
    val angleRad: Float = 0f,
    val style: MarbleStyle,
    val isCollected: Boolean = false
)

data class KnockoutBurst(
    val id: Long,
    val x: Float,
    val y: Float,
    val color: Color,
    val ageSec: Float = 0f
)

data class CollisionEvent(
    val intensity: Float, // 0f..1f scaled by relative impact speed
    val isWall: Boolean = false
)

object KancheConstants {
    const val WORLD_WIDTH = 1000f
    const val WORLD_HEIGHT = 1400f
    const val WALL_MARGIN = 34f

    const val CIRCLE_CENTER_X = 500f
    const val CIRCLE_CENTER_Y = 470f
    const val CIRCLE_RADIUS = 215f

    const val SHOOTER_LINE_Y = 1165f
    const val SHOOTER_MIN_X = 145f
    const val SHOOTER_MAX_X = 855f

    const val TARGET_RADIUS = 30f
    const val TARGET_MASS = 1.0f
    const val STRIKER_RADIUS = 40f
    const val STRIKER_MASS = 1.9f

    const val MAX_PULL_DISTANCE = 265f
    const val MIN_PULL_DISTANCE = 22f
    const val MAX_LAUNCH_SPEED = 1880f

    const val CHALLENGE_INITIAL_SHOTS = 10
    const val TARGET_MARBLE_COUNT = 9

    val strikerStyle = MarbleStyle(
        glassBase = Color(0xFF1A5E63),
        glassRim = Color(0xFF0A2E33),
        swirlPrimary = Color(0xFFFFD166),
        swirlSecondary = Color(0xFFFF6B35)
    )

    val targetStyles = listOf(
        MarbleStyle(Color(0xFF1D6FA5), Color(0xFF0D3559), Color(0xFF72EFDD), Color(0xFFFFE066)),
        MarbleStyle(Color(0xFF1B8A5A), Color(0xFF0B462C), Color(0xFFB7F4C8), Color(0xFFFFB703)),
        MarbleStyle(Color(0xFFC1121F), Color(0xFF660708), Color(0xFFFFB703), Color(0xFFFFD6A5)),
        MarbleStyle(Color(0xFFD97706), Color(0xFF78350F), Color(0xFFFFF3B0), Color(0xFFE63946)),
        MarbleStyle(Color(0xFF6D28D9), Color(0xFF3B0764), Color(0xFFF472B6), Color(0xFFBAE6FD)),
        MarbleStyle(Color(0xFF0081A7), Color(0xFF003B4F), Color(0xFF90E0EF), Color(0xFFFDFCDC)),
        MarbleStyle(Color(0xFFD62828), Color(0xFF7F1D1D), Color(0xFF80ED99), Color(0xFFFFF8EE)),
        MarbleStyle(Color(0xFF2A9D8F), Color(0xFF134E4A), Color(0xFFE9C46A), Color(0xFFF4A261)),
        MarbleStyle(Color(0xFF3A5A98), Color(0xFF1E2F54), Color(0xFFFF9F1C), Color(0xFFA8DADC))
    )
}
