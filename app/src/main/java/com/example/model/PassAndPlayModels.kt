package com.example.model

import androidx.compose.ui.graphics.Color

fun CourtRole.passAndPlayBasePoints(): Int = when (this) {
    CourtRole.RAJA -> 1000
    CourtRole.MANTRI -> 800
    CourtRole.SIPAHI -> 500
    CourtRole.CHOR -> 0
}

data class PassAndPlayPlayer(
    val index: Int,
    val name: String,
    val avatarColor: Color,
    val totalScore: Int = 0,
    val lastRoundPoints: Int = 0,
    val currentRole: CourtRole? = null,
    val pickedChitIndex: Int? = null
)

sealed interface PassAndPlayPhase {
    data object NameSetup : PassAndPlayPhase

    data class SecretChitPicking(
        val currentPlayerIndex: Int = 0,
        val isShowingRole: Boolean = false
    ) : PassAndPlayPhase

    data object CenterTableGuess : PassAndPlayPhase

    data class RoundResult(
        val mantriPlayerIndex: Int,
        val guessedPlayerIndex: Int,
        val actualChorPlayerIndex: Int,
        val mantriGuessedCorrectly: Boolean
    ) : PassAndPlayPhase

    data object MatchOver : PassAndPlayPhase
}

data class PassAndPlayState(
    val roundNumber: Int = 1,
    val totalRounds: Int = TOTAL_ROUNDS,
    val nameInputs: List<String> = listOf("Player 1", "Player 2", "Player 3", "Player 4"),
    val players: List<PassAndPlayPlayer> = emptyList(),
    val chitRoles: List<CourtRole> = emptyList(),
    val phase: PassAndPlayPhase = PassAndPlayPhase.NameSetup
) {
    companion object {
        const val TOTAL_ROUNDS = 5
    }
}
