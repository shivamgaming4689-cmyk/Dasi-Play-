package com.example.viewmodel

import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.model.BotPlayer
import com.example.model.CourtRole
import com.example.model.GameCardPalette
import com.example.model.GameStatus
import com.example.model.PassAndPlayPhase
import com.example.model.PassAndPlayPlayer
import com.example.model.PassAndPlayState
import com.example.model.RajaMantriPhase
import com.example.model.RajaMantriRoundState
import com.example.model.VillageGame
import com.example.ui.theme.BaghAccentGlow
import com.example.ui.theme.BaghEmeraldEnd
import com.example.ui.theme.BaghEmeraldStart
import com.example.ui.theme.GilliAccentGlow
import com.example.ui.theme.GilliTerracottaEnd
import com.example.ui.theme.GilliTerracottaStart
import com.example.ui.theme.KancheAccentGlow
import com.example.ui.theme.KancheCobaltEnd
import com.example.ui.theme.KancheCobaltStart
import com.example.ui.theme.RajaAccentGlow
import com.example.ui.theme.RajaCrimsonEnd
import com.example.ui.theme.RajaCrimsonStart
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AppScreen {
    HUB,
    RAJA_MANTRI_MODE_SELECT,
    RAJA_MANTRI_BOTS,
    RAJA_MANTRI_PASS_AND_PLAY,
    BAGH_BAKRI,
    KANCHE,
    GILLI_DANDA
}

data class DesiPlayUiState(
    val currentScreen: AppScreen = AppScreen.HUB,
    val coins: Int = 500,
    val games: List<VillageGame> = defaultVillageGames(),
    val loadingGame: VillageGame? = null,
    val showCoinsDialog: Boolean = false,
    val lastTappedGameId: String? = null,
    val clickPulseNonce: Int = 0,
    val rajaMantriState: RajaMantriRoundState = RajaMantriRoundState(),
    val passAndPlayState: PassAndPlayState = PassAndPlayState()
)

class DesiPlayViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(DesiPlayUiState())
    val uiState: StateFlow<DesiPlayUiState> = _uiState.asStateFlow()

    private var botTurnJob: Job? = null

    fun onPlayNowClicked(game: VillageGame) {
        if (game.status !is GameStatus.Playable) return
        if (game.id == GAME_ID_RAJA_MANTRI) {
            botTurnJob?.cancel()
            _uiState.update { current ->
                current.copy(
                    currentScreen = AppScreen.RAJA_MANTRI_MODE_SELECT,
                    loadingGame = null,
                    lastTappedGameId = game.id,
                    clickPulseNonce = current.clickPulseNonce + 1
                )
            }
        } else if (game.id == GAME_ID_BAGH_CHAL) {
            botTurnJob?.cancel()
            _uiState.update { current ->
                current.copy(
                    currentScreen = AppScreen.BAGH_BAKRI,
                    loadingGame = null,
                    lastTappedGameId = game.id,
                    clickPulseNonce = current.clickPulseNonce + 1
                )
            }
        } else if (game.id == GAME_ID_KANCHE) {
            botTurnJob?.cancel()
            _uiState.update { current ->
                current.copy(
                    currentScreen = AppScreen.KANCHE,
                    loadingGame = null,
                    lastTappedGameId = game.id,
                    clickPulseNonce = current.clickPulseNonce + 1
                )
            }
        } else if (game.id == GAME_ID_GILLI_DANDA) {
            botTurnJob?.cancel()
            _uiState.update { current ->
                current.copy(
                    currentScreen = AppScreen.GILLI_DANDA,
                    loadingGame = null,
                    lastTappedGameId = game.id,
                    clickPulseNonce = current.clickPulseNonce + 1
                )
            }
        } else {
            _uiState.update { current ->
                current.copy(
                    loadingGame = game,
                    lastTappedGameId = game.id,
                    clickPulseNonce = current.clickPulseNonce + 1
                )
            }
        }
    }

    fun onSelectBotsMode() {
        botTurnJob?.cancel()
        _uiState.update { current ->
            current.copy(
                currentScreen = AppScreen.RAJA_MANTRI_BOTS,
                rajaMantriState = RajaMantriRoundState(roundNumber = 1)
            )
        }
    }

    fun onSelectPassAndPlayMode() {
        botTurnJob?.cancel()
        _uiState.update { current ->
            current.copy(
                currentScreen = AppScreen.RAJA_MANTRI_PASS_AND_PLAY,
                passAndPlayState = PassAndPlayState(
                    nameInputs = current.passAndPlayState.nameInputs
                )
            )
        }
    }

    fun onComingSoonClicked(game: VillageGame) {
        _uiState.update { current ->
            current.copy(
                lastTappedGameId = game.id,
                clickPulseNonce = current.clickPulseNonce + 1
            )
        }
    }

    fun dismissLoadingDialog() {
        _uiState.update { it.copy(loadingGame = null) }
    }

    fun onCoinsBadgeClicked() {
        _uiState.update { it.copy(showCoinsDialog = true) }
    }

    fun dismissCoinsDialog() {
        _uiState.update { it.copy(showCoinsDialog = false) }
    }

    fun onBackToHome() {
        botTurnJob?.cancel()
        _uiState.update { current ->
            current.copy(currentScreen = AppScreen.HUB)
        }
    }

    // --- Existing Play vs Bots Gameplay (Intact) ---

    fun onChitSelected(chitIndex: Int) {
        val currentRound = _uiState.value.rajaMantriState
        if (currentRound.phase !is RajaMantriPhase.PickChit) return

        val shuffledRoles = CourtRole.entries.shuffled()
        val userRole = shuffledRoles[0]
        val botSpecs = listOf(
            Triple("bot_chintu", "Chintu", Color(0xFFD94F2A)),
            Triple("bot_munni", "Munni", Color(0xFF0E7C7B)),
            Triple("bot_babloo", "Babloo", Color(0xFF6A4C93))
        )
        val bots = botSpecs.mapIndexed { index, (id, name, color) ->
            BotPlayer(
                id = id,
                name = name,
                role = shuffledRoles[index + 1],
                avatarColor = color
            )
        }

        val nextPhase = if (userRole == CourtRole.MANTRI) {
            RajaMantriPhase.MantriGuessing
        } else {
            RajaMantriPhase.BotMantriThinking
        }

        _uiState.update { state ->
            state.copy(
                rajaMantriState = state.rajaMantriState.copy(
                    selectedChitIndex = chitIndex,
                    userRole = userRole,
                    bots = bots,
                    phase = nextPhase,
                    guessedBotId = null
                )
            )
        }

        if (nextPhase == RajaMantriPhase.BotMantriThinking) {
            runBotMantriTurn(userRole = userRole, bots = bots)
        }
    }

    fun onBotGuessed(botId: String) {
        val state = _uiState.value
        val round = state.rajaMantriState
        if (round.phase !is RajaMantriPhase.MantriGuessing) return

        val guessedBot = round.bots.find { it.id == botId } ?: return
        val actualChorBot = round.bots.find { it.role == CourtRole.CHOR } ?: return
        val isCorrect = guessedBot.role == CourtRole.CHOR
        val reward = if (isCorrect) MANTRI_REWARD_COINS else 0

        _uiState.update { current ->
            current.copy(
                coins = current.coins + reward,
                rajaMantriState = current.rajaMantriState.copy(
                    guessedBotId = botId,
                    phase = RajaMantriPhase.RoundResolved(
                        userWasMantri = true,
                        mantriGuessedCorrectly = isCorrect,
                        mantriName = "You",
                        guessedTargetName = guessedBot.name,
                        guessedTargetRole = guessedBot.role,
                        actualChorName = actualChorBot.name,
                        coinsAwarded = reward
                    )
                )
            )
        }
    }

    fun onPlayNextRound() {
        botTurnJob?.cancel()
        _uiState.update { current ->
            current.copy(
                rajaMantriState = RajaMantriRoundState(
                    roundNumber = current.rajaMantriState.roundNumber + 1
                )
            )
        }
    }

    private fun runBotMantriTurn(
        userRole: CourtRole,
        bots: List<BotPlayer>
    ) {
        botTurnJob?.cancel()
        botTurnJob = viewModelScope.launch {
            delay(1150L)
            val mantriBot = bots.firstOrNull { it.role == CourtRole.MANTRI } ?: return@launch

            data class Suspect(val id: String?, val name: String, val role: CourtRole)
            val suspects = buildList {
                if (userRole == CourtRole.CHOR || userRole == CourtRole.SIPAHI) {
                    add(Suspect(id = null, name = "You", role = userRole))
                }
                bots.filter { it.role == CourtRole.CHOR || it.role == CourtRole.SIPAHI }
                    .forEach { bot ->
                        add(Suspect(id = bot.id, name = bot.name, role = bot.role))
                    }
            }

            val chosenSuspect = suspects.random()
            val actualChorName = if (userRole == CourtRole.CHOR) {
                "You"
            } else {
                bots.first { it.role == CourtRole.CHOR }.name
            }

            _uiState.update { current ->
                if (current.rajaMantriState.phase !is RajaMantriPhase.BotMantriThinking) {
                    current
                } else {
                    current.copy(
                        rajaMantriState = current.rajaMantriState.copy(
                            guessedBotId = chosenSuspect.id,
                            phase = RajaMantriPhase.RoundResolved(
                                userWasMantri = false,
                                mantriGuessedCorrectly = chosenSuspect.role == CourtRole.CHOR,
                                mantriName = mantriBot.name,
                                guessedTargetName = chosenSuspect.name,
                                guessedTargetRole = chosenSuspect.role,
                                actualChorName = actualChorName,
                                coinsAwarded = 0
                            )
                        )
                    )
                }
            }
        }
    }

    // --- 4 Friends Pass & Play Gameplay ---

    fun onPassAndPlayNameChanged(playerIndex: Int, newName: String) {
        if (playerIndex !in 0..3) return
        val sanitized = newName.take(18)
        _uiState.update { current ->
            val updatedInputs = current.passAndPlayState.nameInputs.toMutableList()
            updatedInputs[playerIndex] = sanitized
            current.copy(
                passAndPlayState = current.passAndPlayState.copy(nameInputs = updatedInputs)
            )
        }
    }

    fun onStartPassAndPlayMatch() {
        val colors = listOf(
            Color(0xFFC1121F),
            Color(0xFF0A7E78),
            Color(0xFFD97706),
            Color(0xFF6A4C93)
        )
        _uiState.update { current ->
            val resolvedPlayers = current.passAndPlayState.nameInputs.mapIndexed { idx, raw ->
                val cleanName = raw.trim().ifEmpty { "Player ${idx + 1}" }
                PassAndPlayPlayer(
                    index = idx,
                    name = cleanName,
                    avatarColor = colors[idx],
                    totalScore = 0,
                    lastRoundPoints = 0,
                    currentRole = null,
                    pickedChitIndex = null
                )
            }
            current.copy(
                passAndPlayState = current.passAndPlayState.copy(
                    roundNumber = 1,
                    players = resolvedPlayers,
                    chitRoles = CourtRole.entries.shuffled(),
                    phase = PassAndPlayPhase.SecretChitPicking(
                        currentPlayerIndex = 0,
                        isShowingRole = false
                    )
                )
            )
        }
    }

    fun onPassAndPlayChitTapped(chitIndex: Int) {
        val state = _uiState.value.passAndPlayState
        val pickingPhase = state.phase as? PassAndPlayPhase.SecretChitPicking ?: return
        if (pickingPhase.isShowingRole) return
        if (chitIndex !in state.chitRoles.indices) return
        if (state.players.any { it.pickedChitIndex == chitIndex }) return

        val assignedRole = state.chitRoles[chitIndex]
        val updatedPlayers = state.players.map { player ->
            if (player.index == pickingPhase.currentPlayerIndex) {
                player.copy(
                    currentRole = assignedRole,
                    pickedChitIndex = chitIndex
                )
            } else {
                player
            }
        }

        _uiState.update { current ->
            current.copy(
                passAndPlayState = current.passAndPlayState.copy(
                    players = updatedPlayers,
                    phase = pickingPhase.copy(isShowingRole = true)
                )
            )
        }
    }

    fun onPassAndPlayHideAndPass() {
        val state = _uiState.value.passAndPlayState
        val pickingPhase = state.phase as? PassAndPlayPhase.SecretChitPicking ?: return
        if (!pickingPhase.isShowingRole) return

        val nextPhase = if (pickingPhase.currentPlayerIndex < state.players.lastIndex) {
            PassAndPlayPhase.SecretChitPicking(
                currentPlayerIndex = pickingPhase.currentPlayerIndex + 1,
                isShowingRole = false
            )
        } else {
            PassAndPlayPhase.CenterTableGuess
        }

        _uiState.update { current ->
            current.copy(
                passAndPlayState = current.passAndPlayState.copy(phase = nextPhase)
            )
        }
    }

    fun onPassAndPlayGuessChor(guessedPlayerIndex: Int) {
        val state = _uiState.value.passAndPlayState
        if (state.phase !is PassAndPlayPhase.CenterTableGuess) return

        val guessedPlayer = state.players.find { it.index == guessedPlayerIndex } ?: return
        // Only hidden players (Chor or Sipahi) are valid guesses
        if (guessedPlayer.currentRole != CourtRole.CHOR && guessedPlayer.currentRole != CourtRole.SIPAHI) {
            return
        }

        val mantriPlayer = state.players.firstOrNull { it.currentRole == CourtRole.MANTRI } ?: return
        val chorPlayer = state.players.firstOrNull { it.currentRole == CourtRole.CHOR } ?: return
        val isCorrect = guessedPlayer.currentRole == CourtRole.CHOR

        val scoredPlayers = state.players.map { player ->
            val roundPoints = when (player.currentRole) {
                CourtRole.RAJA -> 1000
                CourtRole.SIPAHI -> 500
                CourtRole.MANTRI -> if (isCorrect) 800 else 0
                CourtRole.CHOR -> if (isCorrect) 0 else 800
                null -> 0
            }
            player.copy(
                lastRoundPoints = roundPoints,
                totalScore = player.totalScore + roundPoints
            )
        }

        _uiState.update { current ->
            current.copy(
                passAndPlayState = current.passAndPlayState.copy(
                    players = scoredPlayers,
                    phase = PassAndPlayPhase.RoundResult(
                        mantriPlayerIndex = mantriPlayer.index,
                        guessedPlayerIndex = guessedPlayer.index,
                        actualChorPlayerIndex = chorPlayer.index,
                        mantriGuessedCorrectly = isCorrect
                    )
                )
            )
        }
    }

    fun onPassAndPlayNextRoundOrFinish() {
        val state = _uiState.value.passAndPlayState
        if (state.phase !is PassAndPlayPhase.RoundResult) return

        if (state.roundNumber >= state.totalRounds) {
            _uiState.update { current ->
                current.copy(
                    passAndPlayState = current.passAndPlayState.copy(
                        phase = PassAndPlayPhase.MatchOver
                    )
                )
            }
        } else {
            val resetForRound = state.players.map { player ->
                player.copy(
                    currentRole = null,
                    pickedChitIndex = null,
                    lastRoundPoints = 0
                )
            }
            _uiState.update { current ->
                current.copy(
                    passAndPlayState = current.passAndPlayState.copy(
                        roundNumber = state.roundNumber + 1,
                        players = resetForRound,
                        chitRoles = CourtRole.entries.shuffled(),
                        phase = PassAndPlayPhase.SecretChitPicking(
                            currentPlayerIndex = 0,
                            isShowingRole = false
                        )
                    )
                )
            }
        }
    }

    fun onPassAndPlayChangeNames() {
        _uiState.update { current ->
            current.copy(
                passAndPlayState = PassAndPlayState(
                    nameInputs = current.passAndPlayState.nameInputs
                )
            )
        }
    }

    companion object {
        const val GAME_ID_RAJA_MANTRI = "raja_mantri"
        const val GAME_ID_BAGH_CHAL = "bagh_chal"
        const val GAME_ID_KANCHE = "kanche"
        const val GAME_ID_GILLI_DANDA = "gilli_danda"
        const val MANTRI_REWARD_COINS = 100
    }
}

private fun defaultVillageGames(): List<VillageGame> = listOf(
    VillageGame(
        id = DesiPlayViewModel.GAME_ID_RAJA_MANTRI,
        titleRes = R.string.game_raja_mantri_title,
        taglineRes = R.string.game_raja_mantri_tagline,
        imageContentDescriptionRes = R.string.game_raja_mantri_cd,
        artworkRes = R.drawable.img_raja_mantri_1796402835476,
        status = GameStatus.Playable,
        palette = GameCardPalette(
            gradientStart = RajaCrimsonStart,
            gradientEnd = RajaCrimsonEnd,
            accentGlow = RajaAccentGlow
        )
    ),
    VillageGame(
        id = "bagh_chal",
        titleRes = R.string.game_bagh_chal_title,
        taglineRes = R.string.game_bagh_chal_tagline,
        imageContentDescriptionRes = R.string.game_bagh_chal_cd,
        artworkRes = R.drawable.img_bagh_chal_1796402835112,
        status = GameStatus.Playable,
        palette = GameCardPalette(
            gradientStart = BaghEmeraldStart,
            gradientEnd = BaghEmeraldEnd,
            accentGlow = BaghAccentGlow
        )
    ),
    VillageGame(
        id = DesiPlayViewModel.GAME_ID_KANCHE,
        titleRes = R.string.game_kanche_title,
        taglineRes = R.string.game_kanche_tagline,
        imageContentDescriptionRes = R.string.game_kanche_cd,
        artworkRes = R.drawable.img_kanche_1796402835879,
        status = GameStatus.Playable,
        palette = GameCardPalette(
            gradientStart = KancheCobaltStart,
            gradientEnd = KancheCobaltEnd,
            accentGlow = KancheAccentGlow
        )
    ),
    VillageGame(
        id = DesiPlayViewModel.GAME_ID_GILLI_DANDA,
        titleRes = R.string.game_gilli_danda_title,
        taglineRes = R.string.game_gilli_danda_tagline,
        imageContentDescriptionRes = R.string.game_gilli_danda_cd,
        artworkRes = R.drawable.img_gilli_danda_1796402848468,
        status = GameStatus.Playable,
        palette = GameCardPalette(
            gradientStart = GilliTerracottaStart,
            gradientEnd = GilliTerracottaEnd,
            accentGlow = GilliAccentGlow
        )
    )
)
