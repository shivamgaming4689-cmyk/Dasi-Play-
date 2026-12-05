package com.example.model

import androidx.annotation.StringRes
import androidx.compose.ui.graphics.Color
import com.example.R
import com.example.ui.theme.BaghEmeraldStart
import com.example.ui.theme.GilliTerracottaStart
import com.example.ui.theme.KancheCobaltStart
import com.example.ui.theme.MarigoldPrimary
import com.example.ui.theme.PeacockSecondary
import com.example.ui.theme.RajaCrimsonStart
import com.example.ui.theme.TurmericDark

enum class CourtRole(
    @StringRes val titleRes: Int,
    @StringRes val hindiTitleRes: Int,
    @StringRes val descriptionRes: Int,
    val primaryColor: Color,
    val secondaryColor: Color
) {
    RAJA(
        titleRes = R.string.rmcs_role_raja,
        hindiTitleRes = R.string.rmcs_role_raja_hi,
        descriptionRes = R.string.rmcs_role_raja_desc,
        primaryColor = TurmericDark,
        secondaryColor = MarigoldPrimary
    ),
    MANTRI(
        titleRes = R.string.rmcs_role_mantri,
        hindiTitleRes = R.string.rmcs_role_mantri_hi,
        descriptionRes = R.string.rmcs_role_mantri_desc,
        primaryColor = PeacockSecondary,
        secondaryColor = KancheCobaltStart
    ),
    CHOR(
        titleRes = R.string.rmcs_role_chor,
        hindiTitleRes = R.string.rmcs_role_chor_hi,
        descriptionRes = R.string.rmcs_role_chor_desc,
        primaryColor = RajaCrimsonStart,
        secondaryColor = Color(0xFF7A0D18)
    ),
    SIPAHI(
        titleRes = R.string.rmcs_role_sipahi,
        hindiTitleRes = R.string.rmcs_role_sipahi_hi,
        descriptionRes = R.string.rmcs_role_sipahi_desc,
        primaryColor = BaghEmeraldStart,
        secondaryColor = GilliTerracottaStart
    )
}

data class BotPlayer(
    val id: String,
    val name: String,
    val role: CourtRole,
    val avatarColor: Color
)

sealed interface RajaMantriPhase {
    data object PickChit : RajaMantriPhase
    data object MantriGuessing : RajaMantriPhase
    data object BotMantriThinking : RajaMantriPhase
    data class RoundResolved(
        val userWasMantri: Boolean,
        val mantriGuessedCorrectly: Boolean,
        val mantriName: String,
        val guessedTargetName: String,
        val guessedTargetRole: CourtRole,
        val actualChorName: String,
        val coinsAwarded: Int
    ) : RajaMantriPhase
}

data class RajaMantriRoundState(
    val roundNumber: Int = 1,
    val selectedChitIndex: Int? = null,
    val userRole: CourtRole? = null,
    val bots: List<BotPlayer> = emptyList(),
    val phase: RajaMantriPhase = RajaMantriPhase.PickChit,
    val guessedBotId: String? = null
)
