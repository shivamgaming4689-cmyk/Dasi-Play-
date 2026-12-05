package com.example.model

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.ui.graphics.Color

sealed interface GameStatus {
    data object Playable : GameStatus
    data object ComingSoon : GameStatus
}

data class GameCardPalette(
    val gradientStart: Color,
    val gradientEnd: Color,
    val accentGlow: Color
)

data class VillageGame(
    val id: String,
    @StringRes val titleRes: Int,
    @StringRes val taglineRes: Int,
    @StringRes val imageContentDescriptionRes: Int,
    @DrawableRes val artworkRes: Int,
    val status: GameStatus,
    val palette: GameCardPalette
)
